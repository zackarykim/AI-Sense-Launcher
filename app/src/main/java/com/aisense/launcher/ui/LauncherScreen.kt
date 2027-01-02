package com.aisense.launcher.ui

import android.Manifest
import android.app.role.RoleManager
import android.app.WallpaperManager
import android.appwidget.AppWidgetManager
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import android.provider.ContactsContract
import android.view.HapticFeedbackConstants
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.*
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectDragGesturesAfterLongPress
import androidx.compose.ui.input.pointer.positionChange
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.unit.IntOffset
import kotlin.math.roundToInt
import androidx.compose.ui.viewinterop.AndroidView
import androidx.room.withTransaction
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.rememberAsyncImagePainter
import com.aisense.launcher.BuildConfig
import com.aisense.launcher.AiSenseLauncherApp
import com.aisense.launcher.MainActivity
import com.aisense.launcher.data.persistence.*
import com.aisense.launcher.data.update.UpdateCheckResult
import com.aisense.launcher.data.update.UpdateManifest
import com.aisense.launcher.data.update.UpdateRepository
import com.aisense.launcher.data.weather.WeatherState
import com.aisense.launcher.data.weather.weatherKindFromCode
import com.aisense.launcher.ui.clock.SenseFlipClock
import com.aisense.launcher.ui.dock.RosieDock
import com.aisense.launcher.ui.drawer.AppEntry
import com.aisense.launcher.ui.drawer.loadLaunchableApps
import com.aisense.launcher.ui.drawer.SenseAppDrawer
import com.aisense.launcher.ui.personalize.PersonalizeSheet
import com.aisense.launcher.ui.personalize.ProceduralWallpaper
import com.aisense.launcher.ui.theme.SenseColors
import com.aisense.launcher.ui.weather.WeatherUnlockOverlay
import com.aisense.launcher.ui.weather.WeatherForecastSheet
import com.aisense.launcher.ui.weather.CityPickerDialog
import com.aisense.launcher.ui.workspace.LeapWorkspace
import com.aisense.launcher.ui.workspace.WidgetGridPage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.flow.first
import java.util.UUID

@Composable
@OptIn(ExperimentalFoundationApi::class)
fun LauncherScreen(activity: MainActivity, unlockTick: Long) {
    val context = LocalContext.current
    val app = context.applicationContext as AiSenseLauncherApp
    val scope = rememberCoroutineScope()
    val view = LocalView.current

    val settings by app.settings.settings.collectAsStateWithLifecycle(initialValue = LauncherSettings())
    val workspaceItems by app.database.workspaceDao().observeItems().collectAsStateWithLifecycle(initialValue = emptyList())
    val scenes by app.database.sceneDao().observeScenes().collectAsStateWithLifecycle(initialValue = emptyList())
    val hidden by app.database.hiddenAppsDao().observeHidden().collectAsStateWithLifecycle(initialValue = emptyList())
    val badgeCounts by com.aisense.launcher.service.MediaNotificationListener.badgeCounts.collectAsStateWithLifecycle(initialValue = emptyMap())

    var apps by remember { mutableStateOf<List<AppEntry>>(emptyList()) }
    var allApps by remember { mutableStateOf<List<AppEntry>>(emptyList()) }
    var drawerOpen by remember { mutableStateOf(false) }
    var drawerPeekDy by remember { mutableFloatStateOf(0f) }
    var personalizeOpen by remember { mutableStateOf(false) }
    var personalizeInitialTab by remember { mutableIntStateOf(0) }
    var quickMenuOpen by remember { mutableStateOf(false) }
    var widgetActionItem by remember { mutableStateOf<WorkspaceItemEntity?>(null) }
    var forceDragWidgetId by remember { mutableStateOf<String?>(null) }
    var resizeWidgetItem by remember { mutableStateOf<WorkspaceItemEntity?>(null) }
    var dockPhoneChooserOpen by remember { mutableStateOf(false) }
    var dockPhoneMenuOpen by remember { mutableStateOf(false) }
    var drawerMenuApp by remember { mutableStateOf<com.aisense.launcher.ui.drawer.AppEntry?>(null) }
    var dockPhoneBounds by remember { mutableStateOf<androidx.compose.ui.geometry.Rect?>(null) }
    var dockPhoneDropTarget by remember { mutableStateOf(false) }
    data class PendingPlacement(val type: String, val title: String, val packageName: String? = null, val componentName: String? = null, val widgetType: String? = null, val spanX: Int = 1, val spanY: Int = 1, val appWidgetId: Int? = null, val appWidgetProvider: String? = null, val shortcutIntent: String? = null)
    var pendingPlacement by remember { mutableStateOf<PendingPlacement?>(null) }
    val pendingWidget by app.pendingWidgetPlacement.collectAsState(initial = null)
    LaunchedEffect(pendingWidget?.appWidgetId) {
        val w = pendingWidget ?: return@LaunchedEffect
        pendingPlacement = PendingPlacement(
            type = "android_widget",
            title = w.title,
            spanX = w.spanX,
            spanY = w.spanY,
            appWidgetId = w.appWidgetId,
            appWidgetProvider = w.provider
        )
        app.pendingWidgetPlacement.value = null
    }
    var showLeap by remember { mutableStateOf(false) }
    var weather by remember { mutableStateOf(WeatherState()) }
    var weatherRefreshing by remember { mutableStateOf(false) }
    var weatherOverlayKind by remember { mutableStateOf<com.aisense.launcher.data.weather.WeatherKind?>(null) }
    var weatherOverlayNonce by remember { mutableLongStateOf(0L) }
    var showForecastSheet by remember { mutableStateOf(false) }
    var showCityPicker by remember { mutableStateOf(false) }
    var openFolderItem by remember { mutableStateOf<WorkspaceItemEntity?>(null) }
    var contextMenuItem by remember { mutableStateOf<WorkspaceItemEntity?>(null) }
    var pendingFolderDrop by remember { mutableStateOf<Triple<WorkspaceItemEntity, WorkspaceItemEntity, Pair<Int,Int>>?>(null) }
    var pendingFolderName by remember { mutableStateOf("Folder") }

    // Drag-and-drop state (drawer app -> home screen, or home icon move/remove)
    var drawerDragApp by remember { mutableStateOf<AppEntry?>(null) }
    var drawerDragPos by remember { mutableStateOf(Offset.Zero) }
    var drawerDragStartPos by remember { mutableStateOf(Offset.Zero) }
    var drawerDragActive by remember { mutableStateOf(false) }
    var homeDragItem by remember { mutableStateOf<WorkspaceItemEntity?>(null) }
    var homeDragPos by remember { mutableStateOf(Offset.Zero) }
    var homeDragActive by remember { mutableStateOf(false) }
    var homeDragStartPos by remember { mutableStateOf(Offset.Zero) }
    var homeDragMoved by remember { mutableStateOf(false) }
    // Folder member drag-out (long-press a folder member, drag to home grid)
    var folderDragMember by remember { mutableStateOf<com.aisense.launcher.data.model.FolderMember?>(null) }
    var folderDragSourceFolderId by remember { mutableStateOf<String?>(null) }
    var folderDragPos by remember { mutableStateOf(Offset.Zero) }
    var folderDragStartPos by remember { mutableStateOf(Offset.Zero) }
    var folderDragActive by remember { mutableStateOf(false) }
    var folderDragMoved by remember { mutableStateOf(false) }
    var dragTargetCell by remember { mutableStateOf<Pair<Int, Int>?>(null) }
    var dragOverRemove by remember { mutableStateOf(false) }
    var dragOverAppInfo by remember { mutableStateOf(false) }
    var dragOverUninstall by remember { mutableStateOf(false) }
    var workspaceBounds by remember { mutableStateOf(androidx.compose.ui.geometry.Rect.Zero) }
    val glideX = remember { androidx.compose.animation.core.Animatable(0f) }
    val glideY = remember { androidx.compose.animation.core.Animatable(0f) }
    var glideBackActive by remember { mutableStateOf(false) }

    val updateRepo = remember { UpdateRepository(context) }
    var updateCheck by remember { mutableStateOf<UpdateCheckResult?>(null) }
    var updateChecking by remember { mutableStateOf(false) }
    var updateDownloadProgress by remember { mutableIntStateOf(-1) }
    var updateStatus by remember { mutableStateOf("") }

    val pageCount = settings.pageCount.coerceIn(1, 7)
    val pagerState = rememberPagerState(initialPage = 3, pageCount = { pageCount })
    var homeApplied by remember { mutableStateOf(false) }
    LaunchedEffect(pageCount) {
        val home = app.settings.getDefaultHomePage().coerceIn(0, (pageCount - 1).coerceAtLeast(0))
        if (home != pagerState.currentPage) pagerState.scrollToPage(home)
        homeApplied = true
    }
    LaunchedEffect(pageCount, pagerState.currentPage) {
        val max = (pageCount - 1).coerceAtLeast(0)
        if (pagerState.currentPage > max) pagerState.scrollToPage(max)
    }
    val density = LocalDensity.current
    val statusBarTopPx = with(density) { WindowInsets.statusBars.asPaddingValues().calculateTopPadding().toPx() }

    var isDefaultHome by remember { mutableStateOf(isDefaultHomeApp(context)) }
    var notificationAccessGranted by remember { mutableStateOf(com.aisense.launcher.service.MediaNotificationListener.isAccessEnabled(context)) }
    var locationPermissionGranted by remember { mutableStateOf(hasLocationPermission(context)) }
    var contactsPermissionGranted by remember { mutableStateOf(hasRuntimePermission(context, Manifest.permission.READ_CONTACTS)) }
    var calendarPermissionGranted by remember { mutableStateOf(hasRuntimePermission(context, Manifest.permission.READ_CALENDAR)) }
    var defaultHomePromptDismissed by remember { mutableStateOf(false) }
    val roleRequestLauncher = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) {
        isDefaultHome = isDefaultHomeApp(context)
    }
    fun refreshPermissionStatuses() {
        notificationAccessGranted = com.aisense.launcher.service.MediaNotificationListener.isAccessEnabled(context)
        locationPermissionGranted = hasLocationPermission(context)
        contactsPermissionGranted = hasRuntimePermission(context, Manifest.permission.READ_CONTACTS)
        calendarPermissionGranted = hasRuntimePermission(context, Manifest.permission.READ_CALENDAR)
    }
    var pendingImportJson by remember { mutableStateOf<String?>(null) }
    var pendingImportPreview by remember { mutableStateOf<com.aisense.launcher.data.persistence.LayoutBackupPreview?>(null) }
    val exportLayoutLauncher = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/json")) { uri ->
        if (uri != null) {
            scope.launch {
                try {
                    val scenes = withContext(Dispatchers.IO) { app.database.sceneDao().getAll() }
                    val sceneItems = withContext(Dispatchers.IO) { scenes.associate { it.id to app.database.sceneDao().itemsForScene(it.id) } }
                    val json = com.aisense.launcher.data.persistence.LayoutBackupManager.exportJson(context, settings, workspaceItems, scenes, sceneItems)
                    withContext(Dispatchers.IO) {
                        context.contentResolver.openOutputStream(uri)?.use { it.write(json.toByteArray()) } ?: error("Unable to open file")
                    }
                    Toast.makeText(context, "Layout exported", Toast.LENGTH_SHORT).show()
                } catch (_: Exception) {
                    Toast.makeText(context, "Export failed", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }
    val importLayoutLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            scope.launch {
                try {
                    val json = withContext(Dispatchers.IO) {
                        context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() } ?: error("Unable to open file")
                    }
                    val preview = com.aisense.launcher.data.persistence.LayoutBackupManager.parsePreview(json).getOrThrow()
                    pendingImportJson = json
                    pendingImportPreview = preview
                } catch (e: Exception) {
                    Toast.makeText(context, "Invalid backup: ${e.message ?: "could not read file"}", Toast.LENGTH_LONG).show()
                }
            }
        }
    }
    val shortcutPickLauncher = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        if (result.resultCode == android.app.Activity.RESULT_OK) {
            val data = result.data
            val shortcutIntent: Intent? = data?.getParcelableExtra(Intent.EXTRA_SHORTCUT_INTENT)
            val name = data?.getStringExtra(Intent.EXTRA_SHORTCUT_NAME) ?: "Shortcut"
            if (shortcutIntent != null) {
                pendingPlacement = PendingPlacement(
                    type = "shortcut",
                    title = name,
                    shortcutIntent = shortcutIntent.toUri(0),
                    spanX = 1,
                    spanY = 1
                )
            } else {
                Toast.makeText(context, "Shortcut not supported", Toast.LENGTH_SHORT).show()
            }
        }
    }
    val lifecycleOwner = androidx.lifecycle.compose.LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = androidx.lifecycle.LifecycleEventObserver { _, event ->
            if (event == androidx.lifecycle.Lifecycle.Event.ON_RESUME) {
                isDefaultHome = isDefaultHomeApp(context)
                refreshPermissionStatuses()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }
    LaunchedEffect(personalizeOpen) {
        if (personalizeOpen) refreshPermissionStatuses()
    }

    // Permissions
    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { /* refresh weather after grant */
        refreshPermissionStatuses()
        scope.launch { weather = loadWeather(app, settings) }
    }

    var locationPermissionRequested by remember { mutableStateOf(false) }
    var contactsPermissionRequested by remember { mutableStateOf(false) }
    var calendarPermissionRequested by remember { mutableStateOf(false) }
    var pendingPanelPermission by remember { mutableStateOf<String?>(null) }
    val panelPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) {
        val pending = pendingPanelPermission
        refreshPermissionStatuses()
        val activity = context as? android.app.Activity
        when (pending) {
            "location" -> {
                locationPermissionRequested = true
                if (!hasLocationPermission(context)) {
                    val showRationale = activity?.let {
                        androidx.core.app.ActivityCompat.shouldShowRequestPermissionRationale(it, Manifest.permission.ACCESS_FINE_LOCATION) ||
                            androidx.core.app.ActivityCompat.shouldShowRequestPermissionRationale(it, Manifest.permission.ACCESS_COARSE_LOCATION)
                    } == true
                    if (!showRationale) openAppSettings(context)
                } else {
                    scope.launch { weather = loadWeather(app, settings) }
                }
            }
            "contacts" -> {
                contactsPermissionRequested = true
                if (!hasRuntimePermission(context, Manifest.permission.READ_CONTACTS)) {
                    val showRationale = activity?.let { androidx.core.app.ActivityCompat.shouldShowRequestPermissionRationale(it, Manifest.permission.READ_CONTACTS) } == true
                    if (!showRationale) openAppSettings(context)
                }
            }
            "calendar" -> {
                calendarPermissionRequested = true
                if (!hasRuntimePermission(context, Manifest.permission.READ_CALENDAR)) {
                    val showRationale = activity?.let { androidx.core.app.ActivityCompat.shouldShowRequestPermissionRationale(it, Manifest.permission.READ_CALENDAR) } == true
                    if (!showRationale) openAppSettings(context)
                }
            }
        }
        pendingPanelPermission = null
    }

    LaunchedEffect(Unit) {
        val needed = mutableListOf<String>()
        if (ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            needed += Manifest.permission.ACCESS_COARSE_LOCATION
            needed += Manifest.permission.ACCESS_FINE_LOCATION
        }
        if (ContextCompat.checkSelfPermission(context, Manifest.permission.READ_CONTACTS) != PackageManager.PERMISSION_GRANTED) {
            needed += Manifest.permission.READ_CONTACTS
        }
        if (needed.isNotEmpty()) permissionLauncher.launch(needed.toTypedArray())
    }

    // Load apps
    LaunchedEffect(hidden) {
        val loaded = withContext(Dispatchers.IO) { loadLaunchableApps(context, emptySet()) }
        allApps = loaded
        apps = loaded.filter { it.componentName !in hidden.toSet() }
    }

    // Weather fetch
    LaunchedEffect(settings.manualCity, settings.useManualCity) {
        weather = loadWeather(app, settings)
    }

    // Restore cached update result
    LaunchedEffect(settings.updateLastJson) {
        if (settings.updateLastJson.isNotBlank() && updateCheck == null) {
            runCatching {
                val manifest = kotlinx.serialization.json.Json { ignoreUnknownKeys = true }.decodeFromString(UpdateManifest.serializer(), settings.updateLastJson)
                updateCheck = com.aisense.launcher.data.update.UpdateLogic.compare(BuildConfig.VERSION_CODE, manifest)
            }
        }
    }

    // Auto-check for updates (throttled, non-blocking)
    LaunchedEffect(settings.autoUpdateCheck, settings.updateLastCheck) {
        if (!settings.autoUpdateCheck) return@LaunchedEffect
        val now = System.currentTimeMillis()
        if (now - settings.updateLastCheck < UpdateRepository.CHECK_INTERVAL_MS) return@LaunchedEffect
        updateChecking = true
        val result = withContext(Dispatchers.IO) { updateRepo.checkForUpdate(BuildConfig.VERSION_CODE) }
        updateChecking = false
        if (result.manifest != null) {
            updateCheck = result
            val json = kotlinx.serialization.json.Json { ignoreUnknownKeys = true; encodeDefaults = true }
            app.settings.set(SettingsKeys.UPDATE_LAST_CHECK, now)
            app.settings.set(SettingsKeys.UPDATE_LAST_JSON, json.encodeToString(UpdateManifest.serializer(), result.manifest))
        } else {
            app.settings.set(SettingsKeys.UPDATE_LAST_CHECK, now)
            updateStatus = result.error ?: "Unable to check for updates"
        }
    }

    // Unlock weather animation
    LaunchedEffect(unlockTick) {
        if (unlockTick > 0L) {
            if (settings.clockRollback) {
                haptic(view, settings.haptics)
            }
            if (settings.unlockWeather) {
                val kind = weatherKindFromCode(weather.weatherCode, weather.isDay)
                weatherOverlayKind = kind
                weatherOverlayNonce = unlockTick
            }
        }
    }

    // Seed default scene/items on first run
    LaunchedEffect(Unit) {
        withContext(Dispatchers.IO) {
            val db = app.database
            if (db.sceneDao().getAll().isEmpty()) {
                val classic = SceneEntity(id = "scene_classic", name = "Sense Classic", isActive = true, wallpaperName = "sense_night")
                val work = SceneEntity(id = "scene_work", name = "Work", isActive = false, wallpaperName = "carbon_fiber")
                val clean = SceneEntity(id = "scene_clean", name = "Clean", isActive = false, wallpaperName = "sense_grass")
                db.sceneDao().upsert(classic); db.sceneDao().upsert(work); db.sceneDao().upsert(clean)

                val defaults = defaultWorkspaceItems(context)
                db.workspaceDao().upsertAll(defaults)
                // snapshot classic
                db.sceneDao().upsertSceneItems(defaults.map { it.toSceneItem("scene_classic") })
                // work scene gets quick settings + clock + first 2 app shortcuts
                val workItems = defaults.filter { it.senseWidgetType == "clock_weather" || it.senseWidgetType == "quick_settings" || it.type == "app" }
                    .take(6)
                    .map { it.copy(id = UUID.randomUUID().toString()).toSceneItem("scene_work") }
                db.sceneDao().upsertSceneItems(workItems)
                // clean scene gets just clock
                val cleanItems = defaults.filter { it.senseWidgetType == "clock_weather" }
                    .map { it.copy(id = UUID.randomUUID().toString()).toSceneItem("scene_clean") }
                db.sceneDao().upsertSceneItems(cleanItems)
            }
        }
    }

    BackHandler(enabled = pendingPlacement != null || dockPhoneMenuOpen || dockPhoneChooserOpen || quickMenuOpen || openFolderItem != null || drawerOpen || personalizeOpen || showLeap) {
        when {
            pendingPlacement != null -> {
                val p = pendingPlacement
                if (p?.type == "android_widget" && p.appWidgetId != null) {
                    try { activity.appWidgetHost.deleteAppWidgetId(p.appWidgetId) } catch (_: Exception) {}
                }
                pendingPlacement = null
            }
            dockPhoneMenuOpen -> dockPhoneMenuOpen = false
            dockPhoneChooserOpen -> dockPhoneChooserOpen = false
            quickMenuOpen -> quickMenuOpen = false
            openFolderItem != null -> openFolderItem = null
            showLeap -> showLeap = false
            personalizeOpen -> personalizeOpen = false
            drawerOpen -> drawerOpen = false
        }
    }

    Box(modifier = Modifier.fillMaxSize().background(Color.Black)) {
        // Wallpaper (subtle parallax tied to pager swipe; static when reduced motion)
        val wallpaperReduceMotion = android.provider.Settings.Global.getFloat(
            context.contentResolver, android.provider.Settings.Global.ANIMATOR_DURATION_SCALE, 1f
        ) == 0f
        ProceduralWallpaper(
            name = settings.wallpaperName,
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    val offset = (pagerState.currentPage + pagerState.currentPageOffsetFraction).coerceIn(0f, 6f)
                    val totalTravel = size.width * 0.08f
                    translationX = if (wallpaperReduceMotion) 0f
                    else -((offset / 6f) * totalTravel) + (totalTravel / 2f)
                    // Overscan so no gutters at either edge across all 7 pages.
                    scaleX = 1.10f
                    scaleY = 1.10f
                },
            systemUri = if (settings.wallpaperType == "system") settings.wallpaperUri else null
        )
        val wallpaperDimAlpha = when (settings.wallpaperDim) {
            "low" -> 0.12f
            "medium" -> 0.24f
            "high" -> 0.38f
            else -> 0f
        }
        if (wallpaperDimAlpha > 0f) {
            Box(Modifier.fillMaxSize().background(Color.Black.copy(alpha = wallpaperDimAlpha)))
        }

        // Readability vignettes (no full-screen haze / no tint).
        Box(
            Modifier
                .fillMaxWidth()
                .height(120.dp)
                .align(Alignment.TopCenter)
                .background(
                    Brush.verticalGradient(
                        listOf(Color.Black.copy(alpha = 0.26f), Color.Transparent)
                    )
                )
        )
        Box(
            Modifier
                .fillMaxWidth()
                .height(220.dp)
                .align(Alignment.BottomCenter)
                .background(
                    Brush.verticalGradient(
                        listOf(Color.Transparent, Color.Black.copy(alpha = 0.30f))
                    )
                )
        )

        // Workspace pager
        val pagerOffset = (pagerState.currentPage + pagerState.currentPageOffsetFraction).coerceIn(0f, 6f)
        if (!homeApplied) {
            Box(Modifier.fillMaxSize().background(Color.Black))
        }
        Box(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(drawerOpen, showLeap, personalizeOpen, quickMenuOpen) {
                    if (drawerOpen || showLeap || personalizeOpen || quickMenuOpen) return@pointerInput
                    val threshold = with(density) { 24.dp.toPx() }
                    val openThreshold = with(density) { 120.dp.toPx() }
                    awaitEachGesture {
                        awaitFirstDown(requireUnconsumed = false)
                        var totalDx = 0f
                        var totalDy = 0f
                        var decided = false
                        var isUpward = false
                        var isDownward = false
                        while (true) {
                            val event = awaitPointerEvent()
                            val change = event.changes.firstOrNull() ?: break
                            if (!change.pressed) break
                            val delta = change.positionChange()
                            totalDx += delta.x
                            totalDy += delta.y
                            if (!decided && (kotlin.math.abs(totalDx) > threshold || kotlin.math.abs(totalDy) > threshold)) {
                                decided = true
                                isUpward = totalDy < -threshold && kotlin.math.abs(totalDy) > kotlin.math.abs(totalDx) * 1.5f
                                isDownward = totalDy > threshold && kotlin.math.abs(totalDy) > kotlin.math.abs(totalDx) * 1.5f
                            }
                            if (decided && isUpward) {
                                drawerPeekDy = totalDy.coerceAtMost(0f)
                                change.consume()
                            } else if (decided && isDownward) {
                                change.consume()
                            }
                        }
                        if (decided && isUpward) {
                            if (settings.gestureSwipeUpDrawer && kotlin.math.abs(totalDy) >= openThreshold) {
                                drawerOpen = true
                            }
                            drawerPeekDy = 0f
                        } else if (decided && isDownward && totalDy > threshold) {
                            if (settings.gestureSwipeDownNotifications) {
                                expandNotificationsShade(context)
                            }
                            drawerPeekDy = 0f
                        } else {
                            drawerPeekDy = 0f
                        }
                    }
                }
        ) {
            HorizontalPager(
                state = pagerState,
                modifier = Modifier
                    .fillMaxSize()
                    .onGloballyPositioned { workspaceBounds = it.boundsInRoot() },
                beyondViewportPageCount = 1,
                userScrollEnabled = !showLeap && !drawerOpen && !drawerDragActive && !homeDragActive && !folderDragActive
            ) { page ->
                val pageItems = workspaceItems.filter { it.page == page }
                WidgetGridPage(
                    page = page,
                    items = pageItems,
                    settings = settings,
                    weather = weather,
                    unlockTick = unlockTick,
                    clockRollback = settings.clockRollback,
                    appWidgetHost = activity.appWidgetHost,
                    appWidgetManager = activity.appWidgetManager,
                    badgeCounts = badgeCounts,
                    onLaunchApp = { pkg, comp, bounds -> activity.launchApp(pkg, comp, bounds) },
                    onLaunchShortcut = { item ->
                        try {
                            val uri = item.shortcutIntent
                            if (!uri.isNullOrBlank()) {
                                val intent = Intent.parseUri(uri!!, 0).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                context.startActivity(intent)
                            } else {
                                Toast.makeText(context, "Shortcut unavailable", Toast.LENGTH_SHORT).show()
                            }
                        } catch (_: Exception) {
                            Toast.makeText(context, "Shortcut unavailable", Toast.LENGTH_SHORT).show()
                        }
                    },
                    onRemoveItem = { item ->
                        if (settings.homeLocked) {
                            Toast.makeText(context, "Home screen is locked", Toast.LENGTH_SHORT).show()
                        } else {
                            scope.launch(Dispatchers.IO) {
                                if (item.appWidgetId != null) {
                                    try { activity.appWidgetHost.deleteAppWidgetId(item.appWidgetId) } catch (_: Exception) {}
                                }
                                app.database.workspaceDao().deleteById(item.id)
                            }
                        }
                    },
                    onWeatherTap = {
                        val kind = weatherKindFromCode(weather.weatherCode, weather.isDay)
                        weatherOverlayKind = kind
                        weatherOverlayNonce = System.currentTimeMillis()
                    },
                    onTemperatureTap = { showForecastSheet = true },
                    onCityTap = { showCityPicker = true },
                    onRefreshWeather = {
                        scope.launch {
                            if (weatherRefreshing) return@launch
                            weatherRefreshing = true
                            val before = weather
                            val updated = loadWeather(app, settings)
                            weather = if (updated.error != null && before.isLoaded) {
                                before.copy(error = updated.error)
                            } else {
                                updated
                            }
                            weatherRefreshing = false
                            if (updated.error != null && !settings.useManualCity) {
                                Toast.makeText(context, "Location unavailable. Set a manual city in Personalize > Settings.", Toast.LENGTH_LONG).show()
                            } else if (updated.error != null) {
                                Toast.makeText(context, "Weather update failed. Check city or network.", Toast.LENGTH_SHORT).show()
                            }
                        }
                    },
                    weatherRefreshing = weatherRefreshing,
                    onFolderOpen = { openFolderItem = it },
                    onLongPressEmpty = { if (!homeDragActive && !drawerDragActive && !folderDragActive) quickMenuOpen = true },
                    onPinchIn = { if (settings.gesturePinchLeap) showLeap = true },
                    onMoveItem = { item, newPage, newCellY ->
                        scope.launch(Dispatchers.IO) {
                            app.database.workspaceDao().upsert(item.copy(page = newPage, cellY = newCellY))
                        }
                    },
                    onStartHomeIconDrag = { item, startPos ->
                        if (glideBackActive) return@WidgetGridPage
                        view.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS)
                        homeDragItem = item
                        homeDragPos = startPos
                        homeDragStartPos = startPos
                        homeDragMoved = false
                        homeDragActive = true
                        dragTargetCell = null
                        dragOverRemove = false
                        dragOverAppInfo = false
                    },
                    onHomeDrag = { pos ->
                        homeDragPos = pos
                        val dx = pos.x - homeDragStartPos.x
                        val dy = pos.y - homeDragStartPos.y
                        if (kotlin.math.abs(dx) > 18f || kotlin.math.abs(dy) > 18f) homeDragMoved = true
                        val overDockPhone = homeDragMoved && homeDragItem?.type == "app" && (dockPhoneBounds?.contains(pos) == true)
                        dockPhoneDropTarget = overDockPhone
                        if (overDockPhone) {
                            dragTargetCell = null
                        } else {
                            val b = workspaceBounds
                            if (b.width > 0f) {
                                val densityVal = context.resources.displayMetrics.density
                                val gridTop = b.top + statusBarTopPx + 8f * densityVal
                                val gridLeft = b.left + 8f * densityVal
                                val gridW = (b.width - 16f * densityVal).coerceAtLeast(1f)
                                val gridH = (b.height - (statusBarTopPx + 8f * densityVal) - 120f * densityVal).coerceAtLeast(1f)
                                val col = ((pos.x - gridLeft) / (gridW / settings.gridCols)).toInt().coerceIn(0, settings.gridCols - 1)
                                val row = ((pos.y - gridTop) / (gridH / settings.gridRows)).toInt().coerceIn(0, settings.gridRows - 1)
                                dragTargetCell = col to row
                            }
                        }
                    },
                    onHomeLongPressTap = { item ->
                        contextMenuItem = item
                    },
                    onHomeDragEnd = {
                        val draggedItem = homeDragItem
                        val target = dragTargetCell
                        val wasTap = !homeDragMoved && !dragOverRemove && !dragOverAppInfo
                        var shouldGlideBack = false
                        if (draggedItem != null) {
                            if (wasTap) {
                                contextMenuItem = draggedItem
                            } else when {
                                dockPhoneDropTarget && draggedItem.type == "app" && !draggedItem.packageName.isNullOrBlank() -> {
                                    scope.launch { app.settings.setDockPhoneAction("app", draggedItem.packageName ?: "", draggedItem.componentName ?: "") }
                                    Toast.makeText(context, "Dock shortcut set to ${draggedItem.title}", Toast.LENGTH_SHORT).show()
                                }
                                dragOverRemove -> {
                                    scope.launch(Dispatchers.IO) {
                                        if (draggedItem.appWidgetId != null) {
                                            try { activity.appWidgetHost.deleteAppWidgetId(draggedItem.appWidgetId) } catch (_: Exception) {}
                                        }
                                        app.database.workspaceDao().deleteById(draggedItem.id)
                                    }
                                    Toast.makeText(context, "Removed ${draggedItem.title}", Toast.LENGTH_SHORT).show()
                                }
                                dragOverAppInfo -> {
                                    val pkg = draggedItem.packageName
                                    if (!pkg.isNullOrBlank()) {
                                        openAppInfoOrUninstall(context, pkg)
                                    } else if (draggedItem.type == "folder") {
                                        Toast.makeText(context, "Folder", Toast.LENGTH_SHORT).show()
                                    } else {
                                        Toast.makeText(context, "No app info available", Toast.LENGTH_SHORT).show()
                                    }
                                }
                                target != null -> {
                                    val (col, row) = target
                                    val spanX = draggedItem.spanX.coerceAtLeast(1)
                                    val spanY = draggedItem.spanY.coerceAtLeast(1)
                                    val maxCol = (settings.gridCols - spanX).coerceAtLeast(0)
                                    val maxRow = (settings.gridRows - spanY).coerceAtLeast(0)
                                    val placeCol = col.coerceIn(0, maxCol)
                                    val placeRow = row.coerceIn(0, maxRow)
                                    fun overlaps(aX:Int,aY:Int,aSX:Int,aSY:Int,bX:Int,bY:Int,bSX:Int,bSY:Int): Boolean {
                                        val r1 = aX until (aX + aSX); val r2 = bX until (bX + bSX)
                                        val q1 = aY until (aY + aSY); val q2 = bY until (bY + bSY)
                                        return r1.any { it in r2 } && q1.any { it in q2 }
                                    }
                                    val overlapsList = workspaceItems.filter { it.page == pagerState.currentPage && it.id != draggedItem.id && overlaps(placeCol, placeRow, spanX, spanY, it.cellX, it.cellY, it.spanX.coerceAtLeast(1), it.spanY.coerceAtLeast(1)) }
                                    val exact = overlapsList.firstOrNull { col >= it.cellX && col < it.cellX + it.spanX.coerceAtLeast(1) && row >= it.cellY && row < it.cellY + it.spanY.coerceAtLeast(1) }
                                    when {
                                        exact != null && exact.type == "app" && draggedItem.type == "app" && overlapsList.size == 1 -> {
                                            pendingFolderName = "Folder"
                                            pendingFolderDrop = Triple(draggedItem, exact, placeCol to placeRow)
                                            // dialog handles; clear drag without glide
                                        }
                                        exact != null && exact.type == "folder" && draggedItem.type == "app" && overlapsList.size == 1 -> {
                                            scope.launch(Dispatchers.IO) {
                                                val members = com.aisense.launcher.data.model.decodeFolderMembers(exact.componentName).toMutableList()
                                                members.add(com.aisense.launcher.data.model.FolderMember(draggedItem.title, draggedItem.packageName ?: "", draggedItem.componentName ?: ""))
                                                app.database.workspaceDao().upsert(exact.copy(componentName = com.aisense.launcher.data.model.encodeFolderMembers(members)))
                                                app.database.workspaceDao().deleteById(draggedItem.id)
                                            }
                                        }
                                        overlapsList.size == 1 -> {
                                            val existing = overlapsList.first()
                                            scope.launch(Dispatchers.IO) {
                                                app.database.workspaceDao().upsert(existing.copy(page = draggedItem.page, cellX = draggedItem.cellX, cellY = draggedItem.cellY))
                                                app.database.workspaceDao().upsert(draggedItem.copy(page = pagerState.currentPage, cellX = placeCol, cellY = placeRow))
                                            }
                                        }
                                        overlapsList.isEmpty() -> {
                                            scope.launch(Dispatchers.IO) {
                                                app.database.workspaceDao().upsert(draggedItem.copy(page = pagerState.currentPage, cellX = placeCol, cellY = placeRow))
                                            }
                                        }
                                        else -> {
                                            shouldGlideBack = true
                                        }
                                    }
                                }
                                else -> {
                                    shouldGlideBack = true
                                }
                            }
                        }
                        if (shouldGlideBack && draggedItem != null) {
                            val from = homeDragPos
                            val to = homeDragStartPos
                            dragTargetCell = null
                            dragOverRemove = false
                            dragOverAppInfo = false
                            dragOverUninstall = false
                            glideBackActive = true
                            val reduceMotion = android.provider.Settings.Global.getFloat(context.contentResolver, android.provider.Settings.Global.ANIMATOR_DURATION_SCALE, 1f) == 0f
                            scope.launch {
                                glideX.snapTo(from.x)
                                glideY.snapTo(from.y)
                                if (!reduceMotion) {
                                    scope.launch { glideX.animateTo(to.x, animationSpec = androidx.compose.animation.core.tween(240, easing = androidx.compose.animation.core.EaseOutCubic)) }
                                    glideY.animateTo(to.y, animationSpec = androidx.compose.animation.core.tween(240, easing = androidx.compose.animation.core.EaseOutCubic))
                                } else {
                                    glideX.snapTo(to.x)
                                    glideY.snapTo(to.y)
                                }
                                homeDragItem = null
                                homeDragActive = false
dockPhoneDropTarget = false
                                dragTargetCell = null
                                dragOverRemove = false
                                dragOverAppInfo = false
                                dragOverUninstall = false
                                glideBackActive = false
                            }
                        } else {
                            homeDragItem = null
                            homeDragActive = false
dockPhoneDropTarget = false
                            dragTargetCell = null
                            dragOverRemove = false
                            dragOverAppInfo = false
                            dragOverUninstall = false
                        }
                    },
                    onHomeDragCancel = {
                        val draggedItem = homeDragItem
                        if (draggedItem != null) {
                            val from = homeDragPos
                            val to = homeDragStartPos
                            dragTargetCell = null
                            dragOverRemove = false
                            dragOverAppInfo = false
                            dragOverUninstall = false
                            glideBackActive = true
                            val reduceMotion = android.provider.Settings.Global.getFloat(context.contentResolver, android.provider.Settings.Global.ANIMATOR_DURATION_SCALE, 1f) == 0f
                            scope.launch {
                                glideX.snapTo(from.x)
                                glideY.snapTo(from.y)
                                if (!reduceMotion) {
                                    scope.launch { glideX.animateTo(to.x, animationSpec = androidx.compose.animation.core.tween(240, easing = androidx.compose.animation.core.EaseOutCubic)) }
                                    glideY.animateTo(to.y, animationSpec = androidx.compose.animation.core.tween(240, easing = androidx.compose.animation.core.EaseOutCubic))
                                } else {
                                    glideX.snapTo(to.x)
                                    glideY.snapTo(to.y)
                                }
                                homeDragItem = null
                                homeDragActive = false
dockPhoneDropTarget = false
                                dragTargetCell = null
                                dragOverRemove = false
                                dragOverAppInfo = false
                                dragOverUninstall = false
                                glideBackActive = false
                            }
                        } else {
                            homeDragItem = null
                            homeDragActive = false
dockPhoneDropTarget = false
                            dragTargetCell = null
                            dragOverRemove = false
                            dragOverAppInfo = false
                            dragOverUninstall = false
                        }
                    },
                    onAppWidgetLongPress = { item ->
                        if (settings.homeLocked) Toast.makeText(context, "Home screen is locked", Toast.LENGTH_SHORT).show()
                        else widgetActionItem = item
                    },
                    forceDragItemId = forceDragWidgetId,
                    onForceDragConsumed = { forceDragWidgetId = null },
                    homeLocked = settings.homeLocked,
                    onBlockedEdit = { Toast.makeText(context, "Home screen is locked", Toast.LENGTH_SHORT).show() },
                    resizeItemId = resizeWidgetItem?.id,
                    onResizeSpanY = { item, newSpanY ->
                        if (settings.homeLocked) {
                            Toast.makeText(context, "Home screen is locked", Toast.LENGTH_SHORT).show()
                        } else {
                        val pageItems = workspaceItems.filter { it.page == item.page && it.id != item.id }
                        val collides = pageItems.any { other ->
                            val r1 = item.cellX until (item.cellX + item.spanX.coerceAtLeast(1))
                            val r2 = other.cellX until (other.cellX + other.spanX.coerceAtLeast(1))
                            val q1 = item.cellY until (item.cellY + newSpanY)
                            val q2 = other.cellY until (other.cellY + other.spanY.coerceAtLeast(1))
                            r1.any { it in r2 } && q1.any { it in q2 }
                        }
                        val inBounds = (item.cellY + newSpanY) <= settings.gridRows
                        if (!collides && inBounds) {
                            val updated = item.copy(spanY = newSpanY)
                            resizeWidgetItem = updated
                            scope.launch(Dispatchers.IO) { app.database.workspaceDao().upsert(updated) }
                            val wid = item.appWidgetId
                            if (wid != null) {
                                try {
                                    val options = android.os.Bundle()
                                    options.putInt(AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH, updated.spanX.coerceAtLeast(1) * 100)
                                    options.putInt(AppWidgetManager.OPTION_APPWIDGET_MAX_WIDTH, updated.spanX.coerceAtLeast(1) * 100)
                                    options.putInt(AppWidgetManager.OPTION_APPWIDGET_MIN_HEIGHT, newSpanY * 100)
                                    options.putInt(AppWidgetManager.OPTION_APPWIDGET_MAX_HEIGHT, newSpanY * 100)
                                    activity.appWidgetManager.updateAppWidgetOptions(wid, options)
                                    activity.appWidgetHost.appWidgetIds
                                } catch (_: Exception) {}
                            }
                        }
                        }
                    },
                    onResizeSpan = { item, newSpanX, newSpanY ->
                        if (settings.homeLocked) {
                            Toast.makeText(context, "Home screen is locked", Toast.LENGTH_SHORT).show()
                        } else {
                        val pageItems = workspaceItems.filter { it.page == item.page && it.id != item.id }
                        val collides = pageItems.any { other ->
                            val r1 = item.cellX until (item.cellX + newSpanX)
                            val r2 = other.cellX until (other.cellX + other.spanX.coerceAtLeast(1))
                            val q1 = item.cellY until (item.cellY + newSpanY)
                            val q2 = other.cellY until (other.cellY + other.spanY.coerceAtLeast(1))
                            r1.any { it in r2 } && q1.any { it in q2 }
                        }
                        val inBounds = (item.cellX + newSpanX) <= settings.gridCols && (item.cellY + newSpanY) <= settings.gridRows
                        if (!collides && inBounds) {
                            val updated = item.copy(spanX = newSpanX, spanY = newSpanY)
                            resizeWidgetItem = updated
                            scope.launch(Dispatchers.IO) { app.database.workspaceDao().upsert(updated) }
                            val wid = item.appWidgetId
                            if (wid != null) {
                                try {
                                    val options = android.os.Bundle()
                                    options.putInt(AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH, newSpanX * 100)
                                    options.putInt(AppWidgetManager.OPTION_APPWIDGET_MAX_WIDTH, newSpanX * 100)
                                    options.putInt(AppWidgetManager.OPTION_APPWIDGET_MIN_HEIGHT, newSpanY * 100)
                                    options.putInt(AppWidgetManager.OPTION_APPWIDGET_MAX_HEIGHT, newSpanY * 100)
                                    activity.appWidgetManager.updateAppWidgetOptions(wid, options)
                                } catch (_: Exception) {}
                            }
                        }
                        }
                    },
                    draggingItemId = if (homeDragActive) homeDragItem?.id else null,
                    dragTargetCell = if ((drawerDragActive || homeDragActive || folderDragActive) && page == pagerState.currentPage) dragTargetCell else null,
                    modifier = Modifier.fillMaxSize()
                )
            }

            // Top status bar scrim for readability
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(80.dp)
                    .background(
                        Brush.verticalGradient(
                            listOf(Color(0x55000000), Color.Transparent)
                        )
                    )
            )

            // Edge overscroll glow intentionally removed for the clean Sense look.
        }

        // Leap overview
        val leapReduceMotion = android.provider.Settings.Global.getFloat(
            context.contentResolver, android.provider.Settings.Global.ANIMATOR_DURATION_SCALE, 1f
        ) == 0f
        AnimatedVisibility(
            visible = showLeap,
            enter = if (leapReduceMotion) fadeIn(tween(0)) + scaleIn(initialScale = 1f, animationSpec = tween(0))
            else fadeIn(tween(180)) + scaleIn(initialScale = 1.08f, animationSpec = tween(180, easing = androidx.compose.animation.core.EaseOutCubic)),
            exit = if (leapReduceMotion) fadeOut(tween(0)) + scaleOut(targetScale = 1f, animationSpec = tween(0))
            else fadeOut(tween(140)) + scaleOut(targetScale = 1.08f, animationSpec = tween(140, easing = androidx.compose.animation.core.EaseOutCubic))
        ) {
            LeapWorkspace(
                currentPage = pagerState.currentPage,
                pageCount = pageCount,
                defaultHomePage = settings.defaultHomePage.coerceIn(0, (pageCount - 1).coerceAtLeast(0)),
                canAddPage = pageCount < 7,
                canRemovePage = pageCount > 1,
                onSelectPage = { page ->
                    scope.launch {
                        pagerState.scrollToPage(page.coerceIn(0, (pageCount - 1).coerceAtLeast(0)))
                        showLeap = false
                    }
                },
                onSwapPages = { a, b ->
                    scope.launch {
                        val oldDefault = app.settings.getDefaultHomePage()
                        val newDefault = when (oldDefault) {
                            a -> b
                            b -> a
                            else -> oldDefault
                        }
                        withContext(Dispatchers.IO) {
                            swapPagesInDb(app.database, a, b)
                        }
                        if (newDefault != oldDefault) {
                            app.settings.setDefaultHomePage(newDefault.coerceIn(0, (pageCount - 1).coerceAtLeast(0)))
                        }
                    }
                },
                onAddPage = {
                    scope.launch { app.settings.setPageCount((pageCount + 1).coerceAtMost(7)) }
                },
                onRemovePage = { page ->
                    val itemsOnPage = workspaceItems.filter { it.page == page }
                    if (itemsOnPage.isNotEmpty()) {
                        Toast.makeText(context, "Panel not empty. Move or remove items first.", Toast.LENGTH_SHORT).show()
                    } else {
                        scope.launch {
                            val removed = page.coerceIn(0, (pageCount - 1).coerceAtLeast(0))
                            val newCount = (pageCount - 1).coerceAtLeast(1)
                            val oldDefault = app.settings.getDefaultHomePage()
                            val adjustedDefault = when {
                                oldDefault == removed -> (removed - 1).coerceIn(0, (newCount - 1).coerceAtLeast(0))
                                oldDefault > removed -> (oldDefault - 1).coerceIn(0, (newCount - 1).coerceAtLeast(0))
                                else -> oldDefault.coerceIn(0, (newCount - 1).coerceAtLeast(0))
                            }
                            withContext(Dispatchers.IO) {
                                val db = app.database
                                val all = db.workspaceDao().getAll()
                                // shift pages above removed page down by 1 (keeps items; removed page already empty)
                                all.filter { it.page > removed }.forEach { item ->
                                    db.workspaceDao().upsert(item.copy(page = item.page - 1))
                                }
                            }
                            app.settings.setPageCount(newCount)
                            app.settings.setDefaultHomePage(adjustedDefault)
                            val target = (removed - 1).coerceIn(0, (newCount - 1).coerceAtLeast(0))
                            pagerState.scrollToPage(target)
                            showLeap = false
                        }
                    }
                },
                onSetDefaultHomePage = { page ->
                    scope.launch { app.settings.setDefaultHomePage(page.coerceIn(0, (pageCount - 1).coerceAtLeast(0))) }
                },
                onDismiss = { showLeap = false }
            ) { page ->
                val pageItems = workspaceItems.filter { it.page == page }
                WidgetGridPage(
                    page = page,
                    items = pageItems,
                    settings = settings,
                    weather = weather,
                    unlockTick = unlockTick,
                    clockRollback = settings.clockRollback,
                    appWidgetHost = activity.appWidgetHost,
                    appWidgetManager = activity.appWidgetManager,
                    badgeCounts = badgeCounts,
                    onLaunchApp = { _, _, _ -> },
                    onLaunchShortcut = { _ -> },
                    onRemoveItem = { _ -> },
                    onWeatherTap = {},
                    onTemperatureTap = {},
                    onCityTap = {},
                    onRefreshWeather = {},
                    onLongPressEmpty = {},
                    onPinchIn = {},
                    modifier = Modifier.fillMaxSize()
                )
            }
        }

        // Dock
        val dockCustomIsApp = settings.dockPhoneAction == "app" && settings.dockPhonePackage.isNotBlank()
        val dockCustomLabel = remember(settings.dockPhoneAction, settings.dockPhonePackage, settings.dockPhoneComponent) {
            if (!dockCustomIsApp) "Phone"
            else resolveDockAppLabel(context, settings.dockPhonePackage, settings.dockPhoneComponent)
        }
        val dockCustomIcon = remember(settings.dockPhoneAction, settings.dockPhonePackage, settings.dockPhoneComponent) {
            if (!dockCustomIsApp) null
            else resolveDockAppIcon(context, settings.dockPhonePackage, settings.dockPhoneComponent)
        }
        Box(modifier = Modifier.align(Alignment.BottomCenter)) {
            RosieDock(
                pagerState = pagerState,
                pageCount = pageCount,
                drawerOpen = drawerOpen,
                onAllAppsClick = {
                    haptic(view, settings.haptics)
                    drawerOpen = !drawerOpen
                },
                onPhoneClick = {
                    haptic(view, settings.haptics)
                    launchDockPhoneAction(context, activity, settings)
                },
                onPhoneLongClick = {
                    haptic(view, settings.haptics)
                    dockPhoneMenuOpen = true
                },
                onPersonalizeClick = {
                    haptic(view, settings.haptics)
                    quickMenuOpen = true
                },
                phoneDropHighlighted = dockPhoneDropTarget,
                onPhoneBoundsChanged = { dockPhoneBounds = it },
                phoneLabel = dockCustomLabel,
                phoneIcon = dockCustomIcon,
                phoneIsCustomApp = dockCustomIsApp
            )
        }

        // App drawer overlay (kept mounted during active drawer drag so gesture continues)
        val drawerPeeking = !drawerOpen && drawerPeekDy < -1f
        AnimatedVisibility(
            visible = drawerOpen || drawerPeeking || (drawerDragActive && drawerDragApp != null),
            enter = if (drawerPeeking) fadeIn(tween(0)) else slideInVertically(initialOffsetY = { it }) + fadeIn(),
            exit = if (drawerPeeking) fadeOut(tween(0)) else slideOutVertically(targetOffsetY = { it }) + fadeOut()
        ) {
            SenseAppDrawer(
                apps = apps,
                paginated = settings.drawerPaginated,
                showIconFrames = settings.iconFrames,
                showIconLabels = settings.showIconLabels,
                badgeCounts = badgeCounts,
                hapticsEnabled = settings.haptics,
                onToggleLayout = {
                    scope.launch { app.settings.set(SettingsKeys.DRAWER_PAGINATED, !settings.drawerPaginated) }
                },
                onAppClick = { entry, bounds ->
                    activity.launchApp(entry.packageName, entry.componentName, bounds)
                    drawerOpen = false
                },
                onAppLongPress = { entry ->
                    view.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS)
                    drawerMenuApp = entry
                },
                onPhoneClick = {
                    haptic(view, settings.haptics)
                    launchDockPhoneAction(context, activity, settings)
                },
                onPhoneLongClick = {
                    haptic(view, settings.haptics)
                    dockPhoneMenuOpen = true
                },
                onPersonalizeClick = {
                    haptic(view, settings.haptics)
                    quickMenuOpen = true
                },
                phoneLabel = dockCustomLabel,
                phoneIcon = dockCustomIcon,
                phoneIsCustomApp = dockCustomIsApp,
                onAppDragStart = { entry, startPos ->
                    if (glideBackActive) return@SenseAppDrawer
                    if (settings.homeLocked) {
                        Toast.makeText(context, "Home screen is locked", Toast.LENGTH_SHORT).show()
                        return@SenseAppDrawer
                    }
                    drawerMenuApp = null
                    drawerDragApp = entry
                    drawerDragPos = startPos
                    drawerDragStartPos = startPos
                    drawerDragActive = true
                    dragTargetCell = null
                    drawerOpen = false // dismissed visually; kept mounted via visibility condition
                },
                onAppDrag = { pos ->
                    drawerDragPos = pos
                    val moved = kotlin.math.abs(drawerDragPos.x - drawerDragStartPos.x) > 18f || kotlin.math.abs(drawerDragPos.y - drawerDragStartPos.y) > 18f
                    val overDockPhone = moved && (dockPhoneBounds?.contains(pos) == true)
                    dockPhoneDropTarget = overDockPhone
                    if (overDockPhone) {
                        dragTargetCell = null
                    } else {
                        val b = workspaceBounds
                        if (b.width > 0f) {
                            val densityVal = context.resources.displayMetrics.density
                            val statusTopPx = statusBarTopPx
                            val gridTop = b.top + statusTopPx + 8f * densityVal
                            val gridLeft = b.left + 8f * densityVal
                            val gridW = (b.width - 16f * densityVal).coerceAtLeast(1f)
                            val gridH = (b.height - (statusTopPx + 8f * densityVal) - 120f * densityVal).coerceAtLeast(1f)
                            val col = ((pos.x - gridLeft) / (gridW / settings.gridCols)).toInt().coerceIn(0, settings.gridCols - 1)
                            val row = ((pos.y - gridTop) / (gridH / settings.gridRows)).toInt().coerceIn(0, settings.gridRows - 1)
                            dragTargetCell = col to row
                        }
                    }
                },
                onAppDragEnd = {
                    val dragged = drawerDragApp
                    val target = dragTargetCell
                    var shouldGlideBack = false
                    if (dragged != null) {
                        when {
                            dockPhoneDropTarget -> {
                                scope.launch { app.settings.setDockPhoneAction("app", dragged.packageName, dragged.componentName) }
                                Toast.makeText(context, "Dock shortcut set to ${dragged.label}", Toast.LENGTH_SHORT).show()
                            }
                            dragOverRemove -> {
                                // Drawer drag onto remove is a cancel (not a home-item removal) — glide back.
                                shouldGlideBack = true
                                Toast.makeText(context, "Drag cancelled", Toast.LENGTH_SHORT).show()
                            }
                            dragOverAppInfo -> {
                                openAppInfoOrUninstall(context, dragged.packageName)
                            }
                            target != null -> {
                                val (col, row) = target
                                fun overlaps(aX:Int,aY:Int,aSX:Int,aSY:Int,bX:Int,bY:Int,bSX:Int,bSY:Int): Boolean {
                                    val r1 = aX until (aX + aSX); val r2 = bX until (bX + bSX)
                                    val q1 = aY until (aY + aSY); val q2 = bY until (bY + bSY)
                                    return r1.any { it in r2 } && q1.any { it in q2 }
                                }
                                val overlapsList = workspaceItems.filter { it.page == pagerState.currentPage && overlaps(col, row, 1, 1, it.cellX, it.cellY, it.spanX.coerceAtLeast(1), it.spanY.coerceAtLeast(1)) }
                                val existing = overlapsList.firstOrNull()
                                when {
                                    existing != null && existing.type == "app" && overlapsList.size == 1 -> {
                                        val draggedItem = WorkspaceItemEntity(
                                            id = UUID.randomUUID().toString(),
                                            page = pagerState.currentPage,
                                            type = "app",
                                            title = dragged.label,
                                            packageName = dragged.packageName,
                                            componentName = dragged.componentName,
                                            cellX = col,
                                            cellY = row,
                                            spanX = 1,
                                            spanY = 1
                                        )
                                        pendingFolderName = "Folder"
                                        pendingFolderDrop = Triple(draggedItem, existing, col to row)
                                    }
                                    existing != null && existing.type == "folder" && overlapsList.size == 1 -> {
                                        scope.launch(Dispatchers.IO) {
                                            val members = com.aisense.launcher.data.model.decodeFolderMembers(existing.componentName).toMutableList()
                                            members.add(com.aisense.launcher.data.model.FolderMember(dragged.label, dragged.packageName, dragged.componentName))
                                            app.database.workspaceDao().upsert(existing.copy(componentName = com.aisense.launcher.data.model.encodeFolderMembers(members)))
                                        }
                                        Toast.makeText(context, "Added ${dragged.label} to folder", Toast.LENGTH_SHORT).show()
                                    }
                                    overlapsList.size == 1 && existing != null -> {
                                        // occupied by one item: move existing to first empty 1x1 cell, place dragged here (parity swap/make-room)
                                        fun cellOccupied(c:Int,r2:Int, ignoreId:String?): Boolean = workspaceItems.any { o ->
                                            if (o.page != pagerState.currentPage) return@any false
                                            if (ignoreId != null && o.id == ignoreId) return@any false
                                            c >= o.cellX && c < o.cellX + o.spanX.coerceAtLeast(1) && r2 >= o.cellY && r2 < o.cellY + o.spanY.coerceAtLeast(1)
                                        }
                                        val empty = (0 until settings.gridRows).asSequence().flatMap { r -> (0 until settings.gridCols).asSequence().map { c -> c to r } }
                                            .firstOrNull { (c, r2) -> !cellOccupied(c,r2, existing.id) && !(c == col && r2 == row) }
                                        if (empty != null) {
                                            scope.launch(Dispatchers.IO) {
                                                app.database.workspaceDao().upsert(existing.copy(cellX = empty.first, cellY = empty.second))
                                                app.database.workspaceDao().upsert(
                                                    WorkspaceItemEntity(
                                                        id = UUID.randomUUID().toString(),
                                                        page = pagerState.currentPage,
                                                        type = "app",
                                                        title = dragged.label,
                                                        packageName = dragged.packageName,
                                                        componentName = dragged.componentName,
                                                        cellX = col,
                                                        cellY = row,
                                                        spanX = 1,
                                                        spanY = 1
                                                    )
                                                )
                                            }
                                            Toast.makeText(context, "Placed ${dragged.label}", Toast.LENGTH_SHORT).show()
                                        } else {
                                            shouldGlideBack = true
                                        }
                                    }
                                    overlapsList.isEmpty() -> {
                                        scope.launch(Dispatchers.IO) {
                                            app.database.workspaceDao().upsert(
                                                WorkspaceItemEntity(
                                                    id = UUID.randomUUID().toString(),
                                                    page = pagerState.currentPage,
                                                    type = "app",
                                                    title = dragged.label,
                                                    packageName = dragged.packageName,
                                                    componentName = dragged.componentName,
                                                    cellX = col,
                                                    cellY = row,
                                                    spanX = 1,
                                                    spanY = 1
                                                )
                                            )
                                        }
                                        Toast.makeText(context, "Placed ${dragged.label}", Toast.LENGTH_SHORT).show()
                                    }
                                    else -> {
                                        shouldGlideBack = true
                                    }
                                }
                            }
                            else -> {
                                shouldGlideBack = true
                            }
                        }
                    } else {
                        shouldGlideBack = false
                    }
                    if (shouldGlideBack && dragged != null) {
                        val from = drawerDragPos
                        val to = drawerDragStartPos
                        dragTargetCell = null
                        dragOverRemove = false
                        dragOverAppInfo = false
                        dragOverUninstall = false
                        glideBackActive = true
                        val reduceMotion = android.provider.Settings.Global.getFloat(context.contentResolver, android.provider.Settings.Global.ANIMATOR_DURATION_SCALE, 1f) == 0f
                        scope.launch {
                            glideX.snapTo(from.x)
                            glideY.snapTo(from.y)
                            if (!reduceMotion) {
                                scope.launch { glideX.animateTo(to.x, animationSpec = androidx.compose.animation.core.tween(240, easing = androidx.compose.animation.core.EaseOutCubic)) }
                                glideY.animateTo(to.y, animationSpec = androidx.compose.animation.core.tween(240, easing = androidx.compose.animation.core.EaseOutCubic))
                            } else {
                                glideX.snapTo(to.x)
                                glideY.snapTo(to.y)
                            }
                            drawerDragApp = null
                            drawerDragActive = false
dockPhoneDropTarget = false
                            dragTargetCell = null
                            dragOverRemove = false
                            dragOverAppInfo = false
                            dragOverUninstall = false
                            glideBackActive = false
                        }
                    } else {
                        drawerDragApp = null
                        drawerDragActive = false
dockPhoneDropTarget = false
                        dragTargetCell = null
                        dragOverRemove = false
                        dragOverAppInfo = false
                        dragOverUninstall = false
                    }
                },
                onAppDragCancel = {
                    val dragged = drawerDragApp
                    if (dragged != null) {
                        val from = drawerDragPos
                        val to = drawerDragStartPos
                        dragTargetCell = null
                        dragOverRemove = false
                        dragOverAppInfo = false
                        dragOverUninstall = false
                        glideBackActive = true
                        val reduceMotion = android.provider.Settings.Global.getFloat(context.contentResolver, android.provider.Settings.Global.ANIMATOR_DURATION_SCALE, 1f) == 0f
                        scope.launch {
                            glideX.snapTo(from.x)
                            glideY.snapTo(from.y)
                            if (!reduceMotion) {
                                scope.launch { glideX.animateTo(to.x, animationSpec = androidx.compose.animation.core.tween(240, easing = androidx.compose.animation.core.EaseOutCubic)) }
                                glideY.animateTo(to.y, animationSpec = androidx.compose.animation.core.tween(240, easing = androidx.compose.animation.core.EaseOutCubic))
                            } else {
                                glideX.snapTo(to.x)
                                glideY.snapTo(to.y)
                            }
                            drawerDragApp = null
                            drawerDragActive = false
dockPhoneDropTarget = false
                            dragTargetCell = null
                            dragOverRemove = false
                            dragOverAppInfo = false
                            dragOverUninstall = false
                            glideBackActive = false
                        }
                    } else {
                        drawerDragApp = null
                        drawerDragActive = false
dockPhoneDropTarget = false
                        dragTargetCell = null
                        dragOverRemove = false
                        dragOverAppInfo = false
                        dragOverUninstall = false
                    }
                },
                onClose = { drawerOpen = false; drawerPeekDy = 0f },
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        if (drawerDragActive) alpha = 0f
                        if (drawerPeeking) translationY = (size.height + drawerPeekDy).coerceAtLeast(0f)
                    }
            )
        }

        // App widget action sheet
        val actionWidget = widgetActionItem
        if (actionWidget != null && (actionWidget.type == "widget" || actionWidget.type == "sense_widget")) {
            val widgetId = actionWidget.appWidgetId
            val info = remember(widgetId) { widgetId?.let { activity.appWidgetManager.getAppWidgetInfo(it) } }
            val provider = info?.provider
            val pkg = provider?.packageName
            val resizeMode = info?.resizeMode ?: 0
            val canResize = actionWidget.type == "sense_widget" || resizeMode != 0
            Box(Modifier.fillMaxSize().background(Color(0x88000000)).clickable { widgetActionItem = null }, contentAlignment = Alignment.Center) {
                Box(
                    modifier = Modifier
                        .padding(24.dp)
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(Brush.verticalGradient(listOf(Color(0xEE2B2F36), Color(0xF2181B20), Color(0xF2101215))))
                        .border(1.dp, Color(0x66FFFFFF), RoundedCornerShape(16.dp))
                        .clickable(enabled = false) {}
                ) {
                    Box(Modifier.fillMaxWidth().height(1.dp).align(Alignment.TopCenter).background(Color(0x22FFFFFF)))
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text("Widget options", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(4.dp))
                        Box(Modifier.width(84.dp).height(2.dp).background(Color(0xFF7DBA2F)))
                        Spacer(Modifier.height(10.dp))
                        ActionSheetRow("Move (long-press to drag)") {
                            forceDragWidgetId = actionWidget.id
                            widgetActionItem = null
                            Toast.makeText(context, "Move armed: long-press the widget, then drag to reposition.", Toast.LENGTH_SHORT).show()
                        }
                        Box(Modifier.fillMaxWidth().height(1.dp).background(Color(0x22FFFFFF)))
                        if (canResize) {
                            ActionSheetRow("Resize") {
                                resizeWidgetItem = actionWidget
                                widgetActionItem = null
                            }
                            Box(Modifier.fillMaxWidth().height(1.dp).background(Color(0x22FFFFFF)))
                        }
                        if (!pkg.isNullOrBlank()) {
                            ActionSheetRow("App info") {
                                openAppInfoOrUninstall(context, pkg)
                                widgetActionItem = null
                            }
                            Box(Modifier.fillMaxWidth().height(1.dp).background(Color(0x22FFFFFF)))
                        }
                        ActionSheetRow("Remove", danger = true) {
                            val id = actionWidget.appWidgetId
                            scope.launch(Dispatchers.IO) {
                                app.database.workspaceDao().deleteById(actionWidget.id)
                            }
                            if (id != null) {
                                try { activity.appWidgetHost.deleteAppWidgetId(id) } catch (_: Exception) {}
                            }
                            widgetActionItem = null
                        }
                        Box(Modifier.fillMaxWidth().height(1.dp).background(Color(0x22FFFFFF)))
                        ActionSheetRow("Cancel") { widgetActionItem = null }
                    }
                }
            }
        }

        // Resize widget dialog
        val resizing = resizeWidgetItem
        if (resizing != null && (resizing.type == "widget" || resizing.type == "sense_widget")) {
            val widgetId = resizing.appWidgetId
            val info = remember(widgetId) { widgetId?.let { activity.appWidgetManager.getAppWidgetInfo(it) } }
            val cellWdp = (360 / settings.gridCols).coerceAtLeast(60)
            val cellHdp = 100
            val minW = if (resizing.type == "sense_widget") 1 else ((info?.minWidth ?: cellWdp) + cellWdp - 1) / cellWdp
            val minH = if (resizing.type == "sense_widget") 1 else ((info?.minHeight ?: cellHdp) + cellHdp - 1) / cellHdp
            val maxW = settings.gridCols
            val maxH = settings.gridRows
            var spanX by remember(resizing.id) { mutableIntStateOf(resizing.spanX.coerceIn(minW.coerceAtLeast(1), maxW)) }
            var spanY by remember(resizing.id) { mutableIntStateOf(resizing.spanY.coerceIn(minH.coerceAtLeast(1), maxH)) }
            val pageItems = workspaceItems.filter { it.page == resizing.page && it.id != resizing.id }
            fun collides(nx: Int, ny: Int): Boolean {
                val r1 = resizing.cellX until (resizing.cellX + nx)
                val q1 = resizing.cellY until (resizing.cellY + ny)
                return pageItems.any { other ->
                    val r2 = other.cellX until (other.cellX + other.spanX.coerceAtLeast(1))
                    val q2 = other.cellY until (other.cellY + other.spanY.coerceAtLeast(1))
                    r1.any { it in r2 } && q1.any { it in q2 }
                }
            }
            val canApply = !collides(spanX, spanY) && (resizing.cellX + spanX) <= settings.gridCols && (resizing.cellY + spanY) <= settings.gridRows
            Box(Modifier.fillMaxSize().background(Color(0x33000000)).clickable { resizeWidgetItem = null }, contentAlignment = Alignment.BottomCenter) {
                Box(
                    modifier = Modifier
                        .padding(24.dp)
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(Brush.verticalGradient(listOf(Color(0xEE2B2F36), Color(0xF2181B20), Color(0xF2101215))))
                        .border(1.dp, Color(0x66FFFFFF), RoundedCornerShape(16.dp))
                        .clickable(enabled = false) {}
                ) {
                    Box(Modifier.fillMaxWidth().height(1.dp).align(Alignment.TopCenter).background(Color(0x22FFFFFF)))
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Resize widget", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(4.dp))
                        Box(Modifier.width(84.dp).height(2.dp).background(Color(0xFF7DBA2F)))
                        Spacer(Modifier.height(10.dp))
                        Text("Size: ${spanX} x ${spanY} cells (min ${minW.coerceAtLeast(1)}x${minH.coerceAtLeast(1)}, max ${maxW}x${maxH})", color = Color(0xFFCCCCCC), fontSize = 12.sp)
                        Spacer(Modifier.height(4.dp))
                        Text("2D grid: width and height apply to placement and widget size.", color = Color(0xFFB8D7B8), fontSize = 11.sp)
                        Spacer(Modifier.height(12.dp))
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("Width*", color = Color.White, modifier = Modifier.width(60.dp))
                            TextButton(onClick = { spanX = (spanX - 1).coerceIn(minW.coerceAtLeast(1), maxW) }) { Text("-", color = SenseColors.SenseGreen) }
                            Text("$spanX", color = Color.White)
                            TextButton(onClick = { spanX = (spanX + 1).coerceIn(minW.coerceAtLeast(1), maxW) }) { Text("+", color = SenseColors.SenseGreen) }
                        }
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("Height", color = Color.White, modifier = Modifier.width(60.dp))
                            TextButton(onClick = { spanY = (spanY - 1).coerceIn(minH.coerceAtLeast(1), maxH) }) { Text("-", color = SenseColors.SenseGreen) }
                            Text("$spanY", color = Color.White)
                            TextButton(onClick = { spanY = (spanY + 1).coerceIn(minH.coerceAtLeast(1), maxH) }) { Text("+", color = SenseColors.SenseGreen) }
                        }
                        if (!canApply) {
                            Spacer(Modifier.height(6.dp))
                            Text("Cannot apply: collision or out of bounds.", color = Color(0xFFFFB3A7), fontSize = 12.sp)
                        }
                        Spacer(Modifier.height(12.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            TextButton(onClick = { resizeWidgetItem = null }) { Text("Cancel", color = Color(0xFFD8DDE3)) }
                            TextButton(onClick = {
                                if (!canApply) return@TextButton
                                scope.launch(Dispatchers.IO) {
                                    app.database.workspaceDao().upsert(resizing.copy(spanX = spanX, spanY = spanY))
                                }
                                if (widgetId != null) {
                                    try {
                                        val options = android.os.Bundle()
                                        options.putInt(AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH, spanX * cellWdp)
                                        options.putInt(AppWidgetManager.OPTION_APPWIDGET_MAX_WIDTH, spanX * cellWdp)
                                        options.putInt(AppWidgetManager.OPTION_APPWIDGET_MIN_HEIGHT, spanY * cellHdp)
                                        options.putInt(AppWidgetManager.OPTION_APPWIDGET_MAX_HEIGHT, spanY * cellHdp)
                                        activity.appWidgetManager.updateAppWidgetOptions(widgetId, options)
                                    } catch (_: Exception) {}
                                }
                                resizeWidgetItem = null
                            }) { Text("Apply", color = if (canApply) Color(0xFFA6D84A) else Color(0xFF777777)) }
                        }
                    }
                }
            }
        }

        if (dockPhoneMenuOpen) {
            val assignedAppLabel = remember(settings.dockPhoneAction, settings.dockPhonePackage, settings.dockPhoneComponent) {
                if (settings.dockPhoneAction != "app") null
                else {
                    val pkg = settings.dockPhonePackage
                    val comp = settings.dockPhoneComponent
                    try {
                        val cn = android.content.ComponentName(pkg, comp)
                        val ri = context.packageManager.resolveActivity(Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER).setComponent(cn), 0)
                        ri?.loadLabel(context.packageManager)?.toString() ?: context.packageManager.getApplicationLabel(context.packageManager.getApplicationInfo(pkg, 0)).toString()
                    } catch (_: Exception) { pkg.ifBlank { "App" } }
                }
            }
            val primaryLabel = when (settings.dockPhoneAction) {
                "contacts" -> "Open Contacts"
                "messages" -> "Open Messages"
                "app" -> "Open ${assignedAppLabel ?: "app"}"
                else -> "Call"
            }
            val isAppAction = settings.dockPhoneAction == "app" && settings.dockPhonePackage.isNotBlank()
            Box(Modifier.fillMaxSize().background(Color(0x88000000)).clickable { dockPhoneMenuOpen = false }, contentAlignment = Alignment.Center) {
                Column(
                    modifier = Modifier.padding(28.dp).fillMaxWidth().clip(RoundedCornerShape(16.dp))
                        .background(Brush.verticalGradient(listOf(Color(0xF03A3E44), Color(0xF01A1D21))))
                        .border(1.dp, Color(0x55FFFFFF), RoundedCornerShape(16.dp))
                        .clickable(enabled = false) {}
                        .padding(14.dp)
                ) {
                    Text("Phone", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    Text("Quick actions", color = Color(0xFFB8BDC5), fontSize = 12.sp)
                    Spacer(Modifier.height(8.dp))
                    ActionSheetRow(primaryLabel) {
                        dockPhoneMenuOpen = false
                        launchDockPhoneAction(context, activity, settings)
                    }
                    ActionSheetRow("Change dock app") {
                        dockPhoneMenuOpen = false
                        dockPhoneChooserOpen = true
                    }
                    if (isAppAction) {
                        ActionSheetRow("App info") {
                            val pkg = settings.dockPhonePackage
                            dockPhoneMenuOpen = false
                            try {
                                val intent = Intent(android.provider.Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                                    data = android.net.Uri.fromParts("package", pkg, null)
                                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                }
                                context.startActivity(intent)
                            } catch (_: Exception) {
                                Toast.makeText(context, "Unable to open app info", Toast.LENGTH_SHORT).show()
                            }
                        }
                    }
                    ActionSheetRow("Remove/reset to default", danger = settings.dockPhoneAction != "phone") {
                        scope.launch { app.settings.setDockPhoneAction("phone") }
                        dockPhoneMenuOpen = false
                        Toast.makeText(context, "Dock Phone reset to default", Toast.LENGTH_SHORT).show()
                    }
                    Spacer(Modifier.height(6.dp))
                    TextButton(onClick = { dockPhoneMenuOpen = false }) { Text("Cancel", color = Color(0xFFCCCCCC)) }
                }
            }
        }

        if (dockPhoneChooserOpen) {
            val customLabel = remember(settings.dockPhoneAction, settings.dockPhonePackage, settings.dockPhoneComponent) {
                if (settings.dockPhoneAction != "app") null
                else {
                    val pkg = settings.dockPhonePackage
                    val comp = settings.dockPhoneComponent
                    try {
                        val cn = android.content.ComponentName(pkg, comp)
                        val ri = context.packageManager.resolveActivity(Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER).setComponent(cn), 0)
                        ri?.loadLabel(context.packageManager)?.toString() ?: context.packageManager.getApplicationLabel(context.packageManager.getApplicationInfo(pkg, 0)).toString()
                    } catch (_: Exception) { pkg.ifBlank { "Custom app" } }
                }
            }
            Box(Modifier.fillMaxSize().background(Color(0x88000000)).clickable { dockPhoneChooserOpen = false }, contentAlignment = Alignment.Center) {
                Column(
                    modifier = Modifier.padding(28.dp).fillMaxWidth().clip(RoundedCornerShape(16.dp))
                        .background(Brush.verticalGradient(listOf(Color(0xF03A3E44), Color(0xF01A1D21))))
                        .border(1.dp, Color(0x55FFFFFF), RoundedCornerShape(16.dp))
                        .clickable(enabled = false) {}
                        .padding(14.dp)
                ) {
                    Text("Phone button", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(8.dp))
                    if (settings.dockPhoneAction == "app") {
                        Row(
                            modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(10.dp)).padding(horizontal = 10.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(Modifier.weight(1f)) {
                                Text(customLabel ?: "Custom app", color = Color.White, fontSize = 15.sp)
                                Text("Assigned by drag-and-drop", color = Color(0xFFBBBBBB), fontSize = 11.sp)
                            }
                            Text("Selected", color = SenseColors.SenseGreen, fontSize = 12.sp)
                        }
                    }
                    listOf(
                        Triple("phone", "Phone", "Dialer"),
                        Triple("contacts", "Contacts", "Open contacts"),
                        Triple("messages", "Messages", "Open messages")
                    ).forEach { (action, label, desc) ->
                        Row(
                            modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(10.dp)).clickable {
                                scope.launch { app.settings.setDockPhoneAction(action) }
                                dockPhoneChooserOpen = false
                            }.padding(horizontal = 10.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(Modifier.weight(1f)) {
                                Text(label, color = Color.White, fontSize = 15.sp)
                                Text(desc, color = Color(0xFFBBBBBB), fontSize = 11.sp)
                            }
                            if (settings.dockPhoneAction == action) Text("Selected", color = SenseColors.SenseGreen, fontSize = 12.sp)
                        }
                    }
                    if (settings.dockPhoneAction == "app") {
                        Spacer(Modifier.height(4.dp))
                        ActionSheetRow("Reset to Phone (default)") {
                            scope.launch { app.settings.setDockPhoneAction("phone") }
                            dockPhoneChooserOpen = false
                        }
                    }
                    Spacer(Modifier.height(6.dp))
                    TextButton(onClick = { dockPhoneChooserOpen = false }) { Text("Cancel", color = Color(0xFFCCCCCC)) }
                }
            }
        }

        val drawerMenu = drawerMenuApp
        if (drawerMenu != null) {
            Box(Modifier.fillMaxSize().background(Color(0x88000000)).clickable { drawerMenuApp = null }, contentAlignment = Alignment.Center) {
                Column(
                    modifier = Modifier.padding(28.dp).fillMaxWidth().clip(RoundedCornerShape(16.dp))
                        .background(Brush.verticalGradient(listOf(Color(0xF03A3E44), Color(0xF01A1D21))))
                        .border(1.dp, Color(0x55FFFFFF), RoundedCornerShape(16.dp))
                        .clickable(enabled = false) {}
                        .padding(14.dp)
                ) {
                    Text(drawerMenu.label, color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(8.dp))
                    ActionSheetRow("Add to home") {
                        val entry = drawerMenu
                        drawerMenuApp = null
                        if (settings.homeLocked) {
                            Toast.makeText(context, "Home screen is locked", Toast.LENGTH_SHORT).show()
                        } else {
                            drawerOpen = false
                            pendingPlacement = PendingPlacement(
                            type = "app",
                            title = entry.label,
                            packageName = entry.packageName,
                            componentName = entry.componentName,
                            spanX = 1,
                            spanY = 1
                            )
                        }
                    }
                    ActionSheetRow("Hide app") {
                        val entry = drawerMenu
                        drawerMenuApp = null
                        scope.launch(Dispatchers.IO) { app.database.hiddenAppsDao().hide(HiddenAppEntity(entry.componentName)) }
                        Toast.makeText(context, "Hidden ${entry.label}", Toast.LENGTH_SHORT).show()
                    }
                    ActionSheetRow("App info") {
                        openAppInfoOrUninstall(context, drawerMenu.packageName)
                        drawerMenuApp = null
                    }
                    val canUninstall = try {
                        val ai = context.packageManager.getApplicationInfo(drawerMenu.packageName, 0)
                        (ai.flags and android.content.pm.ApplicationInfo.FLAG_SYSTEM) == 0
                    } catch (_: Exception) { false }
                    if (canUninstall) {
                        ActionSheetRow("Uninstall", danger = true) {
                            try {
                                context.startActivity(Intent(Intent.ACTION_DELETE, Uri.fromParts("package", drawerMenu.packageName, null)).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
                            } catch (_: Exception) {
                                openAppInfoOrUninstall(context, drawerMenu.packageName)
                            }
                            drawerMenuApp = null
                        }
                    }
                    Spacer(Modifier.height(6.dp))
                    TextButton(onClick = { drawerMenuApp = null }) { Text("Cancel", color = Color(0xFFCCCCCC)) }
                }
            }
        }

        // Add-to-Home quick menu (Sense-styled)
        AnimatedVisibility(
            visible = quickMenuOpen,
            enter = fadeIn(animationSpec = tween(160, easing = androidx.compose.animation.core.EaseOutCubic)) +
                scaleIn(initialScale = 0.92f, animationSpec = tween(160, easing = androidx.compose.animation.core.EaseOutCubic)),
            exit = fadeOut(animationSpec = tween(130)) + scaleOut(targetScale = 0.96f, animationSpec = tween(130))
        ) {
            Box(
                Modifier
                    .fillMaxSize()
                    .background(Color(0x88000000))
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    ) { quickMenuOpen = false },
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .padding(horizontal = 24.dp)
                        .fillMaxWidth(0.82f)
                        .widthIn(max = 360.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(Brush.verticalGradient(listOf(Color(0xEE2B2F36), Color(0xF2181B20), Color(0xF2101215))))
                        .border(1.dp, Color(0x66FFFFFF), RoundedCornerShape(16.dp))
                        .clickable(enabled = false) {}
                ) {
                    // Inner top highlight
                    Box(
                        Modifier
                            .fillMaxWidth()
                            .height(1.dp)
                            .align(Alignment.TopCenter)
                            .background(Color(0x22FFFFFF))
                    )
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 18.dp, bottom = 10.dp)
                    ) {
                        Text(
                            "Add to home",
                            color = Color.White,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 18.dp)
                        )
                        Spacer(Modifier.height(4.dp))
                        Box(
                            Modifier
                                .padding(horizontal = 18.dp)
                                .width(96.dp)
                                .height(2.dp)
                                .background(Color(0xFF7DBA2F))
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            "Personalize your home screen",
                            color = Color(0xFFB8BDC5),
                            fontSize = 12.sp,
                            modifier = Modifier.padding(horizontal = 18.dp)
                        )
                        Spacer(Modifier.height(14.dp))
                        val actions = listOf(
                            QuickMenuAction("Widgets", "Add Sense or Android widgets", 2, "widgets"),
                            QuickMenuAction("Wallpaper", "Change wallpaper style", 1, "wallpaper"),
                            QuickMenuAction("Scene", "Switch or save a scene", 0, "scene"),
                            QuickMenuAction("Settings", "Home layout and behavior", 3, "settings")
                        )
                        actions.forEachIndexed { index, action ->
                            val interaction = remember { MutableInteractionSource() }
                            val pressed by interaction.collectIsPressedAsState()
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 52.dp)
                                    .background(if (pressed) Color(0x14FFFFFF) else Color.Transparent)
                                    .clickable(
                                        interactionSource = interaction,
                                        indication = null
                                    ) {
                                        quickMenuOpen = false
                                        personalizeInitialTab = action.tabIndex
                                        personalizeOpen = true
                                    }
                                    .padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    Modifier
                                        .size(34.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(Brush.verticalGradient(listOf(Color(0xFF5A5F66), Color(0xFF2F343A))))
                                        .border(1.dp, Color(0x44FFFFFF), RoundedCornerShape(8.dp)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    QuickMenuGlyph(name = action.glyph, tint = Color(0xFFF2F4F7), modifier = Modifier.size(18.dp))
                                }
                                Spacer(Modifier.width(12.dp))
                                Column(Modifier.weight(1f)) {
                                    Text(action.label, color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                                    Text(action.subtitle, color = Color(0xFFB0B6BE), fontSize = 11.sp)
                                }
                            }
                            if (index != actions.lastIndex) {
                                Box(
                                    Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 12.dp)
                                        .height(1.dp)
                                        .background(Color(0x22FFFFFF))
                                )
                            }
                        }
                        Spacer(Modifier.height(8.dp))
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 18.dp, vertical = 4.dp),
                            horizontalArrangement = Arrangement.End
                        ) {
                            Text(
                                text = "Cancel",
                                color = Color(0xFFD8DDE3),
                                fontSize = 12.sp,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable { quickMenuOpen = false }
                                    .padding(horizontal = 8.dp, vertical = 6.dp)
                            )
                        }
                    }
                }
            }
        }

        // Personalize sheet
        AnimatedVisibility(
            visible = personalizeOpen,
            enter = slideInVertically(initialOffsetY = { it / 2 }) + fadeIn(),
            exit = slideOutVertically(targetOffsetY = { it / 2 }) + fadeOut()
        ) {
            PersonalizeSheet(
                initialTab = personalizeInitialTab,
                settings = settings,
                scenes = scenes,
                apps = allApps,
                hiddenComponentNames = hidden,
                updateCheck = updateCheck,
                updateChecking = updateChecking,
                updateDownloadProgress = updateDownloadProgress,
                updateStatus = updateStatus,
                installedVersionName = BuildConfig.VERSION_NAME,
                installedVersionCode = BuildConfig.VERSION_CODE,
                onDismiss = { personalizeOpen = false },
                onApplyScene = { scene ->
                    scope.launch(Dispatchers.IO) { applyScene(app.database, scene) }
                    scope.launch {
                        app.settings.setWallpaper(scene.wallpaperType, scene.wallpaperName, scene.wallpaperUri)
                    }
                },
                onSaveScene = { name ->
                    scope.launch(Dispatchers.IO) { saveCurrentAsScene(app.database, settings, name) }
                },
                onDeleteScene = { scene ->
                    scope.launch(Dispatchers.IO) { app.database.sceneDao().delete(scene.id) }
                },
                onRenameScene = { scene, name ->
                    scope.launch(Dispatchers.IO) { app.database.sceneDao().upsert(scene.copy(name = name)) }
                },
                onSetWallpaper = { type, name, uri ->
                    scope.launch { app.settings.setWallpaper(type, name, uri) }
                },
                onPickSystemWallpaper = {
                    val intent = Intent(Intent.ACTION_SET_WALLPAPER)
                    try { context.startActivity(Intent.createChooser(intent, "Choose wallpaper")) } catch (_: Exception) {}
                },
                onSetWallpaperDim = { dim ->
                    scope.launch { app.settings.setWallpaperDim(dim) }
                },
                onAddAppToHome = { entry ->
                    if (settings.homeLocked) {
                        Toast.makeText(context, "Home screen is locked", Toast.LENGTH_SHORT).show()
                    } else {
                        personalizeOpen = false
                        pendingPlacement = PendingPlacement(
                        type = "app",
                        title = entry.label,
                        packageName = entry.packageName,
                        componentName = entry.componentName,
                        spanX = 1,
                        spanY = 1
                        )
                    }
                },
                onAddSenseWidget = { type, spanX, spanY ->
                    if (settings.homeLocked) {
                        Toast.makeText(context, "Home screen is locked", Toast.LENGTH_SHORT).show()
                    } else {
                        personalizeOpen = false
                        pendingPlacement = PendingPlacement(
                        type = "sense_widget",
                        title = type.replace('_', ' ').replaceFirstChar { if (it.isLowerCase()) it.titlecase() else it.toString() },
                        widgetType = type,
                        spanX = spanX,
                        spanY = spanY
                        )
                    }
                },
                onAddAndroidWidget = {
                    if (settings.homeLocked) {
                        Toast.makeText(context, "Home screen is locked", Toast.LENGTH_SHORT).show()
                    } else {
                        personalizeOpen = false
                        activity.startWidgetPick()
                    }
                },
                onAddFolder = { name ->
                    if (settings.homeLocked) {
                        Toast.makeText(context, "Home screen is locked", Toast.LENGTH_SHORT).show()
                    } else {
                        personalizeOpen = false
                        pendingPlacement = PendingPlacement(type = "folder", title = name.ifBlank { "Folder" }, spanX = 1, spanY = 1)
                    }
                },
                onAddAndroidShortcut = {
                    if (settings.homeLocked) {
                        Toast.makeText(context, "Home screen is locked", Toast.LENGTH_SHORT).show()
                    } else {
                        try {
                            val intent = Intent(Intent.ACTION_CREATE_SHORTCUT)
                            shortcutPickLauncher.launch(intent)
                            personalizeOpen = false
                        } catch (_: Exception) {
                            Toast.makeText(context, "Shortcut picker not available", Toast.LENGTH_SHORT).show()
                        }
                    }
                },
                onSetGrid = { cols, rows -> scope.launch { app.settings.setGrid(cols, rows) } },
                onToggleUnlockWeather = { scope.launch { app.settings.set(SettingsKeys.UNLOCK_WEATHER, !settings.unlockWeather) } },
                onToggleClockRollback = { scope.launch { app.settings.set(SettingsKeys.CLOCK_ROLLBACK, !settings.clockRollback) } },
                onToggleSquircle = { scope.launch { app.settings.set(SettingsKeys.ICON_SQUIRCLE, !settings.iconSquircle) } },
                onToggleHaptics = { scope.launch { app.settings.set(SettingsKeys.HAPTICS, !settings.haptics) } },
                onToggleHomeLocked = { scope.launch { app.settings.set(SettingsKeys.HOME_LOCKED, !settings.homeLocked) } },
                onToggleSwipeUpDrawer = { scope.launch { app.settings.set(SettingsKeys.GESTURE_SWIPE_UP_DRAWER, !settings.gestureSwipeUpDrawer) } },
                onToggleSwipeDownNotifications = { scope.launch { app.settings.set(SettingsKeys.GESTURE_SWIPE_DOWN_NOTIFICATIONS, !settings.gestureSwipeDownNotifications) } },
                onTogglePinchLeap = { scope.launch { app.settings.set(SettingsKeys.GESTURE_PINCH_LEAP, !settings.gesturePinchLeap) } },
                onManualCity = { city ->
                    scope.launch {
                        app.settings.set(SettingsKeys.MANUAL_CITY, city)
                        app.settings.set(SettingsKeys.USE_MANUAL_CITY, true)
                        weather = loadWeather(app, settings)
                    }
                },
                onUseDeviceLocation = {
                    scope.launch {
                        app.settings.set(SettingsKeys.USE_MANUAL_CITY, false)
                        weather = loadWeather(app, settings)
                    }
                },
                onSetTempUnit = { unit -> scope.launch { app.settings.set(SettingsKeys.TEMP_UNIT, if (unit == "C") "C" else "F") } },
                onToggleAutoUpdateCheck = { scope.launch { app.settings.set(SettingsKeys.AUTO_UPDATE_CHECK, !settings.autoUpdateCheck) } },
                onToggleIconFrames = { scope.launch { app.settings.set(SettingsKeys.ICON_FRAMES, !settings.iconFrames) } },
                onToggleShowIconLabels = { scope.launch { app.settings.set(SettingsKeys.SHOW_ICON_LABELS, !settings.showIconLabels) } },
                notificationAccessGranted = notificationAccessGranted,
                onRequestNotificationAccess = { com.aisense.launcher.service.MediaNotificationListener.openAccessSettings(context) },
                locationGranted = locationPermissionGranted,
                contactsGranted = contactsPermissionGranted,
                calendarGranted = calendarPermissionGranted,
                locationPermanentlyDenied = isPermissionPermanentlyDenied(context, Manifest.permission.ACCESS_FINE_LOCATION, locationPermissionRequested) &&
                    isPermissionPermanentlyDenied(context, Manifest.permission.ACCESS_COARSE_LOCATION, locationPermissionRequested),
                contactsPermanentlyDenied = isPermissionPermanentlyDenied(context, Manifest.permission.READ_CONTACTS, contactsPermissionRequested),
                calendarPermanentlyDenied = isPermissionPermanentlyDenied(context, Manifest.permission.READ_CALENDAR, calendarPermissionRequested),
                onRequestLocationPermission = {
                    pendingPanelPermission = "location"
                    panelPermissionLauncher.launch(arrayOf(Manifest.permission.ACCESS_COARSE_LOCATION, Manifest.permission.ACCESS_FINE_LOCATION))
                },
                onRequestContactsPermission = {
                    pendingPanelPermission = "contacts"
                    panelPermissionLauncher.launch(arrayOf(Manifest.permission.READ_CONTACTS))
                },
                onRequestCalendarPermission = {
                    pendingPanelPermission = "calendar"
                    panelPermissionLauncher.launch(arrayOf(Manifest.permission.READ_CALENDAR))
                },
                onOpenAppSettings = { openAppSettings(context) },
                onRequestDefaultHome = { requestDefaultHome(context, roleRequestLauncher) },
                isDefaultHome = isDefaultHome,
                onUnhideApp = { comp ->
                    scope.launch(Dispatchers.IO) { app.database.hiddenAppsDao().unhide(comp) }
                },
                onHideApp = { comp ->
                    scope.launch(Dispatchers.IO) { app.database.hiddenAppsDao().hide(HiddenAppEntity(comp)) }
                },
                onSetDefaultHomePage = { page -> scope.launch { app.settings.setDefaultHomePage(page) } },
                onExportLayout = { exportLayoutLauncher.launch("ai-sense-launcher-backup.json") },
                onImportLayout = { importLayoutLauncher.launch(arrayOf("application/json", "text/plain", "*/*")) },
                currentPage = pagerState.currentPage,
                onCheckForUpdates = {
                    scope.launch {
                        updateChecking = true
                        updateStatus = ""
                        val result = withContext(Dispatchers.IO) { updateRepo.checkForUpdate(BuildConfig.VERSION_CODE) }
                        updateChecking = false
                        if (result.manifest != null) {
                            updateCheck = result
                            val json = kotlinx.serialization.json.Json { ignoreUnknownKeys = true; encodeDefaults = true }
                            app.settings.set(SettingsKeys.UPDATE_LAST_CHECK, System.currentTimeMillis())
                            app.settings.set(SettingsKeys.UPDATE_LAST_JSON, json.encodeToString(UpdateManifest.serializer(), result.manifest))
                            updateStatus = if (result.updateAvailable) "Update available" else "You're up to date"
                        } else {
                            updateStatus = result.error ?: "Unable to check for updates"
                        }
                    }
                },
                onDownloadAndInstallUpdate = {
                    val manifest = updateCheck?.manifest
                    if (manifest == null) {
                        updateStatus = "No update available"
                    } else {
                    scope.launch {
                        if (!updateRepo.canRequestPackageInstalls()) {
                            updateStatus = "Allow install from this source, then tap Download & install again."
                            updateRepo.openUnknownAppSourcesSettings()
                            return@launch
                        }
                        updateDownloadProgress = 0
                        updateStatus = "Downloading update..."
                        val dl = updateRepo.downloadApk(manifest) { p -> updateDownloadProgress = p }
                        dl.onSuccess { file ->
                            updateStatus = "Starting installer..."
                            updateDownloadProgress = 100
                            runCatching { updateRepo.launchInstaller(file) }
                                .onFailure { updateStatus = it.message ?: "Could not launch installer" }
                        }.onFailure {
                            updateDownloadProgress = -1
                            updateStatus = it.message ?: "Download failed"
                        }
                    }
                    }
                }
            )
        }

        // Default home prompt
        if (!isDefaultHome && !defaultHomePromptDismissed) {
            Box(
                Modifier.fillMaxSize().background(Color(0x66000000)),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    modifier = Modifier
                        .padding(24.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(Brush.verticalGradient(listOf(Color(0xFF3A3E44), Color(0xFF1A1D21))))
                        .border(1.dp, Color(0x55FFFFFF), RoundedCornerShape(14.dp))
                        .padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("Set AI Sense Launcher as your default home app?", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
                    Spacer(Modifier.height(8.dp))
                    Text("Get the full AI Sense home experience.", color = Color(0xFFCCCCCC), fontSize = 13.sp)
                    Spacer(Modifier.height(16.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Box(
                            Modifier.clip(RoundedCornerShape(10.dp))
                                .background(Brush.verticalGradient(listOf(Color(0xFFB4E46A), SenseColors.SenseGreenDark)))
                                .clickable { requestDefaultHome(context, roleRequestLauncher) }
                                .padding(horizontal = 18.dp, vertical = 10.dp)
                        ) { Text("Set Default", color = Color(0xFF102000), fontWeight = FontWeight.Bold) }
                        Box(
                            Modifier.clip(RoundedCornerShape(10.dp))
                                .background(Color(0xFF3A3F46))
                                .clickable { defaultHomePromptDismissed = true }
                                .padding(horizontal = 18.dp, vertical = 10.dp)
                        ) { Text("Later", color = Color.White) }
                    }
                }
            }
        }

        // Manual placement mode overlay
        val placing = pendingPlacement
        if (placing != null) {
            val statusTop = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
            val gridTopDp = statusTop + 8.dp
            val gridBottomPad = 120.dp
            val gridSidePad = 8.dp
            Box(Modifier.fillMaxSize()) {
                // dim outside grid hint
                Column(
                    Modifier
                        .align(Alignment.TopCenter)
                        .padding(top = statusTop + 4.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0xDD1F2328))
                        .border(1.dp, Color(0x66FFFFFF), RoundedCornerShape(12.dp))
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("Place ${placing.title}", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    Text("Tap a free cell to place. Use arrows to change page.", color = Color(0xFFCCCCCC), fontSize = 11.sp)
                    Spacer(Modifier.height(6.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                        Box(Modifier.clip(RoundedCornerShape(8.dp)).background(Color(0xFF3A3F46)).clickable { scope.launch { pagerState.animateScrollToPage((pagerState.currentPage - 1).coerceAtLeast(0)) } }.padding(horizontal = 12.dp, vertical = 8.dp)) {
                            Text("Prev", color = Color.White, fontSize = 12.sp)
                        }
                        Text("${pagerState.currentPage + 1}/${pageCount}", color = Color(0xFFDDDDDD), fontSize = 12.sp)
                        Box(Modifier.clip(RoundedCornerShape(8.dp)).background(Color(0xFF3A3F46)).clickable { scope.launch { pagerState.animateScrollToPage((pagerState.currentPage + 1).coerceAtMost((pageCount - 1).coerceAtLeast(0))) } }.padding(horizontal = 12.dp, vertical = 8.dp)) {
                            Text("Next", color = Color.White, fontSize = 12.sp)
                        }
                        Box(Modifier.clip(RoundedCornerShape(8.dp)).background(Color(0xFF5A2A2A)).clickable {
                            val p = pendingPlacement
                            if (p?.type == "android_widget" && p.appWidgetId != null) {
                                try { activity.appWidgetHost.deleteAppWidgetId(p.appWidgetId) } catch (_: Exception) {}
                            }
                            pendingPlacement = null
                        }.padding(horizontal = 12.dp, vertical = 8.dp)) {
                            Text("Cancel", color = Color.White, fontSize = 12.sp)
                        }
                    }
                }

                // Grid cell tap targets for current page
                val b = workspaceBounds
                if (b.width > 0f && b.height > 0f) {
                    val densityVal = LocalDensity.current
                    val left = with(densityVal) { (b.left.toDp()) }
                    val top = with(densityVal) { b.top.toDp() + gridTopDp }
                    val width = with(densityVal) { b.width.toDp() - gridSidePad * 2 }
                    val height = with(densityVal) { b.height.toDp() - gridTopDp - gridBottomPad }
                    val cellW = width / settings.gridCols
                    val cellH = height / settings.gridRows
                    val pageItems = workspaceItems.filter { it.page == pagerState.currentPage }
                    fun occupied(c:Int,r:Int,spanX:Int,spanY:Int): Boolean = pageItems.any { other ->
                        val r1 = c until (c + spanX); val r2 = other.cellX until (other.cellX + other.spanX.coerceAtLeast(1))
                        val q1 = r until (r + spanY); val q2 = other.cellY until (other.cellY + other.spanY.coerceAtLeast(1))
                        r1.any { it in r2 } && q1.any { it in q2 }
                    }
                    Box(Modifier.offset(x = with(densityVal) { b.left.toDp() } + gridSidePad, y = top).size(width, height)) {
                        for (r in 0 until settings.gridRows) {
                            for (c in 0 until settings.gridCols) {
                                val inBounds = (c + placing.spanX <= settings.gridCols) && (r + placing.spanY <= settings.gridRows)
                                val canPlace = inBounds && !occupied(c, r, placing.spanX, placing.spanY)
                                Box(
                                    Modifier
                                        .offset(x = cellW * c, y = cellH * r)
                                        .size(cellW, cellH)
                                        .padding(3.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(if (canPlace) Color(0x334CAF50) else Color(0x22FF5555))
                                        .border(1.dp, if (canPlace) Color(0x8855CC66) else Color(0x55FF7777), RoundedCornerShape(8.dp))
                                        .clickable {
                                            if (!inBounds) {
                                                Toast.makeText(context, "Out of bounds for this widget size", Toast.LENGTH_SHORT).show()
                                                return@clickable
                                            }
                                            if (!canPlace) {
                                                Toast.makeText(context, "Cell is occupied", Toast.LENGTH_SHORT).show()
                                                return@clickable
                                            }
                                            val p = placing
                                            scope.launch(Dispatchers.IO) {
                                                if (p.type == "app") {
                                                    val exists = app.database.workspaceDao().getAll().any { it.page == pagerState.currentPage && it.type == "app" && (it.componentName == p.componentName || (it.packageName == p.packageName && it.componentName.isNullOrBlank())) }
                                                    if (exists) {
                                                        withContext(Dispatchers.Main) { Toast.makeText(context, "Already on this page", Toast.LENGTH_SHORT).show() }
                                                        return@launch
                                                    }
                                                }
                                                withContext(Dispatchers.Main) { pendingPlacement = null }
                                                when (p.type) {
                                                    "app" -> app.database.workspaceDao().upsert(
                                                        WorkspaceItemEntity(
                                                            id = UUID.randomUUID().toString(),
                                                            page = pagerState.currentPage,
                                                            type = "app",
                                                            title = p.title,
                                                            packageName = p.packageName,
                                                            componentName = p.componentName,
                                                            cellX = c,
                                                            cellY = r,
                                                            spanX = p.spanX,
                                                            spanY = p.spanY
                                                        )
                                                    )
                                                    "sense_widget" -> app.database.workspaceDao().upsert(
                                                        WorkspaceItemEntity(
                                                            id = UUID.randomUUID().toString(),
                                                            page = pagerState.currentPage,
                                                            type = "sense_widget",
                                                            title = p.title,
                                                            senseWidgetType = p.widgetType,
                                                            cellX = c,
                                                            cellY = r,
                                                            spanX = p.spanX,
                                                            spanY = p.spanY
                                                        )
                                                    )
                                                    "android_widget" -> app.database.workspaceDao().upsert(
                                                        WorkspaceItemEntity(
                                                            id = UUID.randomUUID().toString(),
                                                            page = pagerState.currentPage,
                                                            type = "widget",
                                                            title = p.title,
                                                            packageName = p.appWidgetProvider?.substringBefore('/'),
                                                            componentName = p.appWidgetProvider,
                                                            appWidgetId = p.appWidgetId,
                                                            cellX = c,
                                                            cellY = r,
                                                            spanX = p.spanX,
                                                            spanY = p.spanY
                                                        )
                                                    )
                                                    "folder" -> app.database.workspaceDao().upsert(
                                                        WorkspaceItemEntity(
                                                            id = UUID.randomUUID().toString(),
                                                            page = pagerState.currentPage,
                                                            type = "folder",
                                                            title = p.title.ifBlank { "Folder" },
                                                            componentName = "[]",
                                                            cellX = c,
                                                            cellY = r,
                                                            spanX = 1,
                                                            spanY = 1
                                                        )
                                                    )
                                                    "shortcut" -> app.database.workspaceDao().upsert(
                                                        WorkspaceItemEntity(
                                                            id = UUID.randomUUID().toString(),
                                                            page = pagerState.currentPage,
                                                            type = "shortcut",
                                                            title = p.title,
                                                            shortcutIntent = p.shortcutIntent,
                                                            cellX = c,
                                                            cellY = r,
                                                            spanX = 1,
                                                            spanY = 1
                                                        )
                                                    )
                                                }
                                                withContext(Dispatchers.Main) { Toast.makeText(context, "Placed ${p.title}", Toast.LENGTH_SHORT).show() }
                                            }
                                        },
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (canPlace) Text("+", color = Color(0xAAFFFFFF), fontSize = 16.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }
        }

        // Drag-and-drop overlay (drawer app -> home, or home icon move/remove)
        if (drawerDragActive || homeDragActive || folderDragActive) {
            val statusTop = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
            val gridTop = with(density) { (statusTop + 8.dp).toPx() }
            val gridBottomPad = with(density) { 120.dp.toPx() }
            val gridLeftPad = with(density) { 8.dp.toPx() }
            val gridRightPad = with(density) { 8.dp.toPx() }

            fun computeTargetCell(pos: Offset): Pair<Int, Int>? {
                val bounds = workspaceBounds
                if (bounds.width <= 0f || bounds.height <= 0f) return null
                val localX = (pos.x - bounds.left - gridLeftPad).coerceAtLeast(0f)
                val localY = (pos.y - bounds.top - gridTop).coerceAtLeast(0f)
                val gridW = (bounds.width - gridLeftPad - gridRightPad).coerceAtLeast(1f)
                val gridH = (bounds.height - gridTop - gridBottomPad).coerceAtLeast(1f)
                val col = (localX / (gridW / settings.gridCols)).toInt().coerceIn(0, settings.gridCols - 1)
                val row = (localY / (gridH / settings.gridRows)).toInt().coerceIn(0, settings.gridRows - 1)
                return col to row
            }

            // Edge auto-advance while holding near left/right edge (44dp, 350ms)
            val edgeHoverDir = remember(drawerDragPos, homeDragPos, folderDragPos, drawerDragActive, homeDragActive, folderDragActive) {
                val pos = when { drawerDragActive -> drawerDragPos; folderDragActive -> folderDragPos; else -> homeDragPos }
                val w = workspaceBounds.width
                val edgePx = with(density) { 44.dp.toPx() }
                when {
                    w <= 0f -> 0
                    pos.x < workspaceBounds.left + edgePx -> -1
                    pos.x > workspaceBounds.right - edgePx -> 1
                    else -> 0
                }
            }
            LaunchedEffect(edgeHoverDir, drawerDragActive, homeDragActive, folderDragActive, pagerState.currentPage) {
                if ((drawerDragActive || homeDragActive || folderDragActive) && edgeHoverDir != 0) {
                    kotlinx.coroutines.delay(350)
                    val pos = when { drawerDragActive -> drawerDragPos; folderDragActive -> folderDragPos; else -> homeDragPos }
                    val w = workspaceBounds.width
                    val edgePx = with(density) { 44.dp.toPx() }
                    val stillDir = when {
                        w <= 0f -> 0
                        pos.x < workspaceBounds.left + edgePx -> -1
                        pos.x > workspaceBounds.right - edgePx -> 1
                        else -> 0
                    }
                    if (stillDir == edgeHoverDir) {
                        val target = (pagerState.currentPage + stillDir).coerceIn(0, (pageCount - 1).coerceAtLeast(0))
                        if (target != pagerState.currentPage) pagerState.animateScrollToPage(target)
                    }
                }
            }

            // Top action bar while dragging
            run {
                val barHeight = statusTop + 72.dp
                val barHeightPx = with(density) { barHeight.toPx() }
                val pos = when { drawerDragActive -> drawerDragPos; folderDragActive -> folderDragPos; else -> homeDragPos }
                val moved = when {
                    homeDragActive -> homeDragMoved
                    folderDragActive -> folderDragMoved
                    else -> (kotlin.math.abs(drawerDragPos.x - drawerDragStartPos.x) > 18f || kotlin.math.abs(drawerDragPos.y - drawerDragStartPos.y) > 18f)
                }
                val overRemove = moved && pos.y <= barHeightPx && pos.x < workspaceBounds.left + workspaceBounds.width * 0.45f
                val overInfo = moved && pos.y <= barHeightPx && pos.x >= workspaceBounds.left + workspaceBounds.width * 0.45f
                LaunchedEffect(overRemove, overInfo) {
                    dragOverRemove = overRemove
                    dragOverAppInfo = overInfo
                    dragOverUninstall = false
                }
                if (moved) Box(
                    Modifier
                        .fillMaxWidth()
                        .height(barHeight)
                        .align(Alignment.TopCenter)
                        .background(
                            Brush.verticalGradient(
                                listOf(Color(0xFF4A4D52), Color(0xFF2A2D32), Color(0xFF17191D))
                            )
                        )
                ) {
                    Row(Modifier.fillMaxSize()) {
                        Box(
                            Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .background(if (dragOverRemove) Color(0xCC7A1E1E) else Color.Transparent)
                                .then(
                                    if (dragOverRemove) Modifier.border(1.dp, Color(0x88FF6B6B)) else Modifier
                                ),
                            contentAlignment = Alignment.BottomCenter
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier.padding(bottom = 10.dp)
                            ) {
                                androidx.compose.foundation.Canvas(Modifier.size(20.dp)) {
                                    val c = if (dragOverRemove) Color(0xFFFFFFFF) else Color(0xFFE35B5B)
                                    val s = size
                                    // lid
                                    drawLine(c, Offset(s.width * 0.15f, s.height * 0.28f), Offset(s.width * 0.85f, s.height * 0.28f), strokeWidth = s.width * 0.08f)
                                    drawLine(c, Offset(s.width * 0.38f, s.height * 0.16f), Offset(s.width * 0.62f, s.height * 0.16f), strokeWidth = s.width * 0.08f)
                                    // can body
                                    drawRoundRect(
                                        color = c,
                                        topLeft = Offset(s.width * 0.22f, s.height * 0.32f),
                                        size = androidx.compose.ui.geometry.Size(s.width * 0.56f, s.height * 0.58f),
                                        cornerRadius = androidx.compose.ui.geometry.CornerRadius(s.width * 0.06f),
                                        style = androidx.compose.ui.graphics.drawscope.Stroke(width = s.width * 0.08f)
                                    )
                                    // inner lines
                                    drawLine(c, Offset(s.width * 0.40f, s.height * 0.44f), Offset(s.width * 0.40f, s.height * 0.78f), strokeWidth = s.width * 0.06f)
                                    drawLine(c, Offset(s.width * 0.60f, s.height * 0.44f), Offset(s.width * 0.60f, s.height * 0.78f), strokeWidth = s.width * 0.06f)
                                }
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    text = if (dragOverRemove) "Release to remove" else "Remove",
                                    color = if (dragOverRemove) Color(0xFFFFFFFF) else Color(0xFFF2F2F2),
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                        Box(
                            Modifier
                                .width(1.dp)
                                .fillMaxHeight()
                                .background(Color(0x55FFFFFF))
                        )
                        Box(
                            Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .background(if (dragOverAppInfo) Color(0xCC1A3F66) else Color.Transparent)
                                .then(
                                    if (dragOverAppInfo) Modifier.border(1.dp, Color(0x8864B5F6)) else Modifier
                                ),
                            contentAlignment = Alignment.BottomCenter
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier.padding(bottom = 10.dp)
                            ) {
                                androidx.compose.foundation.Canvas(Modifier.size(20.dp)) {
                                    val c = if (dragOverAppInfo) Color(0xFFFFFFFF) else Color(0xFF7FC0FF)
                                    drawCircle(
                                        color = c,
                                        radius = size.minDimension * 0.46f,
                                        style = androidx.compose.ui.graphics.drawscope.Stroke(width = size.minDimension * 0.10f)
                                    )
                                    // "i" dot and stem
                                    drawCircle(
                                        color = c,
                                        radius = size.minDimension * 0.07f,
                                        center = Offset(size.width * 0.5f, size.height * 0.34f)
                                    )
                                    drawRoundRect(
                                        color = c,
                                        topLeft = Offset(size.width * 0.43f, size.height * 0.48f),
                                        size = androidx.compose.ui.geometry.Size(size.width * 0.14f, size.height * 0.30f),
                                        cornerRadius = androidx.compose.ui.geometry.CornerRadius(size.width * 0.04f)
                                    )
                                }
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    text = if (dragOverAppInfo) "App info / Uninstall" else "App info",
                                    color = if (dragOverAppInfo) Color(0xFFFFFFFF) else Color(0xFFF2F2F2),
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                    // Bottom divider
                    Box(
                        Modifier
                            .align(Alignment.BottomCenter)
                            .fillMaxWidth()
                            .height(1.dp)
                            .background(Color(0x88000000))
                    )
                }
            }

            // Visual-only overlay (drawer drag tracked by drawer gesture; home/folder drag by grid/folder gesture)
            Box(Modifier.fillMaxSize()) {
                // Floating icon being dragged (glides back on invalid drop/cancel)
                val pos = when {
                    glideBackActive -> Offset(glideX.value, glideY.value)
                    drawerDragActive -> drawerDragPos
                    folderDragActive -> folderDragPos
                    else -> homeDragPos
                }
                val label = drawerDragApp?.label ?: homeDragItem?.title ?: folderDragMember?.title ?: ""
                val iconDrawable = remember(drawerDragApp?.componentName, homeDragItem?.componentName, folderDragMember?.componentName, folderDragMember?.packageName) {
                    val pkg = drawerDragApp?.packageName ?: homeDragItem?.packageName ?: folderDragMember?.packageName
                    val comp = drawerDragApp?.componentName ?: homeDragItem?.componentName ?: folderDragMember?.componentName
                    try {
                        if (comp != null) {
                            val cn = android.content.ComponentName.unflattenFromString(comp)
                            if (cn != null) context.packageManager.getActivityIcon(cn) else context.packageManager.getApplicationIcon(pkg ?: "")
                        } else if (pkg != null) context.packageManager.getApplicationIcon(pkg) else null
                    } catch (_: Exception) { null }
                }
                if (pos != Offset.Zero) {
                    Box(
                        Modifier
                            .offset { IntOffset((pos.x - with(density) { 36.dp.toPx() }).roundToInt(), (pos.y - with(density) { 36.dp.toPx() }).roundToInt()) }
                            .size(72.dp)
                            .graphicsLayer {
                                scaleX = 1.08f
                                scaleY = 1.08f
                                alpha = 0.96f
                                shadowElevation = 14.dp.toPx()
                                shape = RoundedCornerShape(14.dp)
                                clip = true
                            }
                            .background(Color(0xCC2A2E34))
                            .border(1.dp, Color(0x99A6D84A), RoundedCornerShape(14.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        if (iconDrawable != null) {
                            AndroidView(factory = { ctx -> android.widget.ImageView(ctx).apply { setImageDrawable(iconDrawable); scaleType = android.widget.ImageView.ScaleType.FIT_CENTER } }, modifier = Modifier.size(58.dp))
                        } else {
                            Text(label.take(1), color = Color.White, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        // Layout import confirmation
        val importPreview = pendingImportPreview
        val importJson = pendingImportJson
        if (importPreview != null && importJson != null) {
            androidx.compose.material3.AlertDialog(
                onDismissRequest = { pendingImportPreview = null; pendingImportJson = null },
                title = { Text("Restore layout backup?") },
                text = {
                    Text("This will replace the current home layout.\n\nItems: ${importPreview.workspaceItemCount}\nScenes: ${importPreview.sceneCount}\nPages: ${importPreview.pageCount}\nDock: ${importPreview.dockAction}")
                },
                confirmButton = {
                    TextButton(onClick = {
                        val json = importJson
                        pendingImportPreview = null
                        pendingImportJson = null
                        scope.launch {
                            try {
                                withContext(Dispatchers.IO) {
                                    com.aisense.launcher.data.persistence.LayoutBackupManager.importJson(context, app.database, app, json).getOrThrow()
                                }
                                Toast.makeText(context, "Layout restored", Toast.LENGTH_SHORT).show()
                            } catch (e: Exception) {
                                Toast.makeText(context, "Restore failed: ${e.message ?: "invalid backup"}", Toast.LENGTH_LONG).show()
                            }
                        }
                    }) { Text("Restore") }
                },
                dismissButton = {
                    TextButton(onClick = { pendingImportPreview = null; pendingImportJson = null }) { Text("Cancel") }
                }
            )
        }

        // Folder creation prompt
        val pendingDrop = pendingFolderDrop
        if (pendingDrop != null) {
            val (draggedItem, existing, target) = pendingDrop
            BackHandler { pendingFolderDrop = null }
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0x99000000))
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    ) { pendingFolderDrop = null },
                contentAlignment = Alignment.Center
            ) {
                Column(
                    modifier = Modifier
                        .padding(horizontal = 24.dp)
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(
                            Brush.verticalGradient(
                                listOf(Color(0xEE2B2F36), Color(0xF2181B20), Color(0xF2101215))
                            )
                        )
                        .border(1.dp, Color(0x66FFFFFF), RoundedCornerShape(16.dp))
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null
                        ) { /* consume clicks inside panel */ }
                ) {
                    Box(Modifier.fillMaxWidth().height(1.dp).background(Color(0x22FFFFFF)))
                    Column(Modifier.padding(16.dp)) {
                        Text("Create folder", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(4.dp))
                        Box(Modifier.width(96.dp).height(2.dp).background(Color(0xFF7DBA2F)))
                        Spacer(Modifier.height(12.dp))
                        Text(
                            "Name the folder for ${draggedItem.title} and ${existing.title}",
                            color = Color(0xFFC8CDD4),
                            fontSize = 13.sp
                        )
                        Spacer(Modifier.height(8.dp))
                        OutlinedTextField(
                            value = pendingFolderName,
                            onValueChange = { pendingFolderName = it },
                            singleLine = true,
                            label = { Text("Folder name") },
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth(),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White,
                                focusedBorderColor = SenseColors.SenseGreen,
                                unfocusedBorderColor = Color(0xFF666666),
                                focusedLabelColor = SenseColors.SenseGreen,
                                unfocusedLabelColor = Color(0xFFAAAAAA),
                                cursorColor = SenseColors.SenseGreen
                            )
                        )
                        Spacer(Modifier.height(16.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.End,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .heightIn(min = 44.dp)
                                    .clickable(
                                        interactionSource = remember { MutableInteractionSource() },
                                        indication = null
                                    ) { pendingFolderDrop = null }
                                    .padding(horizontal = 12.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    "Cancel",
                                    color = Color(0xFFD8DDE3),
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                            Spacer(Modifier.width(8.dp))
                            Box(
                                modifier = Modifier
                                    .heightIn(min = 44.dp)
                                    .clickable(
                                        interactionSource = remember { MutableInteractionSource() },
                                        indication = null
                                    ) {
                                        val name = pendingFolderName.ifBlank { "Folder" }
                                        val (col, row) = target
                                        scope.launch(Dispatchers.IO) {
                                            val folderMembers = listOf(
                                                com.aisense.launcher.data.model.FolderMember(existing.title, existing.packageName ?: "", existing.componentName ?: ""),
                                                com.aisense.launcher.data.model.FolderMember(draggedItem.title, draggedItem.packageName ?: "", draggedItem.componentName ?: "")
                                            )
                                            val folder = existing.copy(
                                                type = "folder",
                                                title = name,
                                                packageName = null,
                                                componentName = com.aisense.launcher.data.model.encodeFolderMembers(folderMembers),
                                                appWidgetId = null,
                                                senseWidgetType = null,
                                                spanX = 1,
                                                spanY = 1
                                            )
                                            app.database.workspaceDao().upsert(folder)
                                            app.database.workspaceDao().deleteById(draggedItem.id)
                                        }
                                        pendingFolderDrop = null
                                    }
                                    .padding(horizontal = 12.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    "Create",
                                    color = Color(0xFFA6D84A),
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }
                }
            }
        }

        // Folder popup (Sense-styled, animated)
        var lastFolderItem by remember { mutableStateOf<WorkspaceItemEntity?>(null) }
        if (openFolderItem != null) lastFolderItem = openFolderItem
        val folder = openFolderItem ?: lastFolderItem
        androidx.compose.animation.AnimatedVisibility(
            visible = openFolderItem != null && folder != null,
            enter = fadeIn(animationSpec = tween(180, easing = androidx.compose.animation.core.EaseOutCubic)) +
                scaleIn(initialScale = 0.88f, animationSpec = tween(180, easing = androidx.compose.animation.core.EaseOutCubic)),
            exit = fadeOut(animationSpec = tween(140)) +
                scaleOut(targetScale = 0.92f, animationSpec = tween(140))
        ) {
            val currentFolder = openFolderItem ?: lastFolderItem
            if (currentFolder != null) {
                val members = com.aisense.launcher.data.model.decodeFolderMembers(currentFolder.componentName)
                var arrangeMode by remember(currentFolder.id) { mutableStateOf(false) }
                var memberMenu by remember(currentFolder.id) { mutableStateOf<com.aisense.launcher.data.model.FolderMember?>(null) }
                val draggingOutThisFolder = folderDragActive && folderDragSourceFolderId == currentFolder.id
                // Empty folder: close and remove entry.
                LaunchedEffect(currentFolder.id, members.size, openFolderItem?.id, draggingOutThisFolder) {
                    if (!draggingOutThisFolder && openFolderItem?.id == currentFolder.id && members.isEmpty()) {
                        app.database.workspaceDao().deleteById(currentFolder.id)
                        openFolderItem = null
                    }
                }

                fun removeMemberFromFolder(m: com.aisense.launcher.data.model.FolderMember) {
                    scope.launch(Dispatchers.IO) {
                        val latest = app.database.workspaceDao().getById(currentFolder.id) ?: return@launch
                        val list = com.aisense.launcher.data.model.decodeFolderMembers(latest.componentName).toMutableList()
                        val idx = list.indexOfFirst { it.packageName == m.packageName && it.componentName == m.componentName && it.title == m.title }
                        if (idx < 0) return@launch
                        // remove rule: move shortcut back to home (current page first free 2D cell); if no free cell, keep in folder
                        val page = pagerState.currentPage
                        val pageItems = app.database.workspaceDao().getAll().filter { it.page == page }
                        fun occupied(c: Int, r: Int): Boolean = pageItems.any { c >= it.cellX && c < it.cellX + it.spanX.coerceAtLeast(1) && r >= it.cellY && r < it.cellY + it.spanY.coerceAtLeast(1) }
                        val empty = (0 until settings.gridRows).asSequence().flatMap { r -> (0 until settings.gridCols).asSequence().map { c -> c to r } }
                            .firstOrNull { (c, r) -> !occupied(c, r) }
                        if (empty == null) {
                            withContext(Dispatchers.Main) { Toast.makeText(context, "No free space", Toast.LENGTH_SHORT).show() }
                            return@launch
                        }
                        list.removeAt(idx)
                        app.database.workspaceDao().upsert(
                            WorkspaceItemEntity(
                                id = UUID.randomUUID().toString(),
                                page = page,
                                type = "app",
                                title = m.title,
                                packageName = m.packageName,
                                componentName = m.componentName,
                                cellX = empty.first,
                                cellY = empty.second,
                                spanX = 1,
                                spanY = 1
                            )
                        )
                        if (list.isEmpty()) {
                            app.database.workspaceDao().deleteById(latest.id)
                            withContext(Dispatchers.Main) { openFolderItem = null }
                        } else {
                            val newEntity = latest.copy(componentName = com.aisense.launcher.data.model.encodeFolderMembers(list))
                            app.database.workspaceDao().upsert(newEntity)
                            withContext(Dispatchers.Main) { openFolderItem = newEntity }
                        }
                    }
                }
                Box(
                    Modifier
                        .fillMaxSize()
                        .graphicsLayer { alpha = if (draggingOutThisFolder) 0f else 1f }
                        .background(Color(0x99000000))
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            enabled = !draggingOutThisFolder
                        ) { openFolderItem = null },
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        modifier = Modifier
                            .padding(24.dp)
                            .fillMaxWidth(0.9f)
                            .clip(RoundedCornerShape(14.dp))
                            .background(
                                Brush.verticalGradient(
                                    listOf(Color(0xEE2B2F36), Color(0xF2181B20), Color(0xF2101215))
                                )
                            )
                            .border(1.dp, Color(0x66FFFFFF), RoundedCornerShape(14.dp))
                            .clickable(enabled = false) {}
                    ) {
                        Box(Modifier.fillMaxWidth().height(1.dp).background(Color(0x22FFFFFF)))
                        Column(Modifier.padding(18.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth().heightIn(min = 44.dp)
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Column(modifier = Modifier.width(androidx.compose.foundation.layout.IntrinsicSize.Max)) {
                                    Text(
                                        currentFolder.title.ifBlank { "Folder" },
                                        color = Color.White,
                                        fontSize = 20.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Spacer(Modifier.height(4.dp))
                                    Box(
                                        Modifier
                                            .fillMaxWidth()
                                            .widthIn(max = 120.dp)
                                            .height(2.dp)
                                            .background(Color(0xFF7DBA2F))
                                    )
                                }
                            }
                            TextButton(
                                onClick = { arrangeMode = !arrangeMode },
                                modifier = Modifier.heightIn(min = 44.dp),
                                contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 12.dp, vertical = 4.dp)
                            ) { Text(if (arrangeMode) "Done" else "Arrange", color = Color(0xFFA6D84A), fontSize = 12.sp) }
                            TextButton(
                                onClick = {
                                    contextMenuItem = currentFolder
                                    openFolderItem = null
                                },
                                modifier = Modifier.heightIn(min = 44.dp),
                                contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 12.dp, vertical = 4.dp)
                            ) { Text("Rename", color = Color(0xFFA6D84A), fontSize = 12.sp) }
                        }
                        Spacer(Modifier.height(12.dp))
                        if (members.isEmpty()) {
                            Text("Empty folder", color = Color(0xFFCCCCCC), fontSize = 13.sp)
                        } else {
                            val cols = 4
                            members.chunked(cols).forEachIndexed { rowIndex, rowMembers ->
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    rowMembers.forEachIndexed { colIndex, m ->
                                        val index = rowIndex * cols + colIndex
                                        val icon = remember(m.packageName, m.componentName) {
                                            try {
                                                val cn = android.content.ComponentName.unflattenFromString(m.componentName)
                                                if (cn != null) context.packageManager.getActivityIcon(cn) else context.packageManager.getApplicationIcon(m.packageName)
                                            } catch (_: Exception) {
                                                try { context.packageManager.getApplicationIcon(m.packageName) } catch (_: Exception) { null }
                                            }
                                        }
                                        var memberItemRoot by remember(m.packageName, m.componentName, m.title) { mutableStateOf(Offset.Zero) }
                                        Column(
                                            modifier = Modifier
                                                .weight(1f)
                                                .onGloballyPositioned { memberItemRoot = it.boundsInRoot().topLeft }
                                                .pointerInput(currentFolder.id, m.packageName, m.componentName, m.title, arrangeMode, settings.homeLocked) {
                                                    if (arrangeMode) return@pointerInput
                                                    val dragDeadZonePx = with(density) { 8.dp.toPx() }
                                                    var dragStarted = false
                                                    var dragEngaged = false
                                                    var localStartRoot = Offset.Zero
                                                    var pendingDx = 0f
                                                    var pendingDy = 0f
                                                    detectDragGesturesAfterLongPress(
                                                        onDragStart = { offset ->
                                                            if (settings.homeLocked) {
                                                                Toast.makeText(context, "Home screen is locked", Toast.LENGTH_SHORT).show()
                                                                return@detectDragGesturesAfterLongPress
                                                            }
                                                            dragStarted = true
                                                            dragEngaged = false
                                                            pendingDx = 0f
                                                            pendingDy = 0f
                                                            localStartRoot = memberItemRoot + offset
                                                            folderDragStartPos = localStartRoot
                                                            folderDragPos = localStartRoot
                                                        },
                                                        onDrag = { change, dragAmount ->
                                                            change.consume()
                                                            if (!dragStarted) return@detectDragGesturesAfterLongPress
                                                            if (!dragEngaged) {
                                                                pendingDx += dragAmount.x
                                                                pendingDy += dragAmount.y
                                                                val dist = kotlin.math.sqrt(pendingDx * pendingDx + pendingDy * pendingDy)
                                                                if (dist < dragDeadZonePx) return@detectDragGesturesAfterLongPress
                                                                dragEngaged = true
                                                                folderDragMember = m
                                                                folderDragSourceFolderId = currentFolder.id
                                                                folderDragActive = true
                                                                folderDragMoved = true
                                                                folderDragPos = localStartRoot + Offset(pendingDx, pendingDy)
                                                                view.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS)
                                                            } else {
                                                                folderDragPos = folderDragPos + Offset(dragAmount.x, dragAmount.y)
                                                            }
                                                            if (dragEngaged) {
                                                                val pos = folderDragPos
                                                                val b = workspaceBounds
                                                                if (b.width > 0f) {
                                                                    val densityVal = context.resources.displayMetrics.density
                                                                    val gridTop = b.top + statusBarTopPx + 8f * densityVal
                                                                    val gridLeft = b.left + 8f * densityVal
                                                                    val gridW = (b.width - 16f * densityVal).coerceAtLeast(1f)
                                                                    val gridH = (b.height - (statusBarTopPx + 8f * densityVal) - 120f * densityVal).coerceAtLeast(1f)
                                                                    val col = ((pos.x - gridLeft) / (gridW / settings.gridCols)).toInt().coerceIn(0, settings.gridCols - 1)
                                                                    val row = ((pos.y - gridTop) / (gridH / settings.gridRows)).toInt().coerceIn(0, settings.gridRows - 1)
                                                                    dragTargetCell = col to row
                                                                }
                                                            }
                                                        },
                                                        onDragEnd = {
                                                            val member = m
                                                            val sourceFolderId = currentFolder.id
                                                            val target = dragTargetCell
                                                            val wasTap = dragStarted && !dragEngaged
                                                            val wasActiveDrag = dragStarted && dragEngaged
                                                            dragStarted = false
                                                            dragEngaged = false
                                                            pendingDx = 0f
                                                            pendingDy = 0f
                                                            if (wasTap) {
                                                                memberMenu = member
                                                                return@detectDragGesturesAfterLongPress
                                                            }
                                                            if (!wasActiveDrag) return@detectDragGesturesAfterLongPress
                                                            val pos = folderDragPos
                                                            val moved = folderDragMoved
                                                            val barBottom = statusBarTopPx + with(density) { 72.dp.toPx() }
                                                            val overBar = moved && pos.y <= barBottom
                                                            val overRemove = overBar && pos.x < workspaceBounds.left + workspaceBounds.width * 0.45f
                                                            val overInfo = overBar && pos.x >= workspaceBounds.left + workspaceBounds.width * 0.45f
                                                            var placed = false
                                                            val resolvedTarget = target ?: run {
                                                                val b = workspaceBounds
                                                                if (b.width > 0f) {
                                                                    val densityVal = context.resources.displayMetrics.density
                                                                    val gridTop = b.top + statusBarTopPx + 8f * densityVal
                                                                    val gridLeft = b.left + 8f * densityVal
                                                                    val gridW = (b.width - 16f * densityVal).coerceAtLeast(1f)
                                                                    val gridH = (b.height - (statusBarTopPx + 8f * densityVal) - 120f * densityVal).coerceAtLeast(1f)
                                                                    val col = ((pos.x - gridLeft) / (gridW / settings.gridCols)).toInt().coerceIn(0, settings.gridCols - 1)
                                                                    val row = ((pos.y - gridTop) / (gridH / settings.gridRows)).toInt().coerceIn(0, settings.gridRows - 1)
                                                                    col to row
                                                                } else null
                                                            }
                                                            if (!overRemove && !overInfo && resolvedTarget != null) {
                                                                val (col, row) = resolvedTarget
                                                                val page = pagerState.currentPage
                                                                fun overlaps(aX:Int,aY:Int,aSX:Int,aSY:Int,bX:Int,bY:Int,bSX:Int,bSY:Int): Boolean {
                                                                    val r1 = aX until (aX + aSX); val r2 = bX until (bX + bSX)
                                                                    val q1 = aY until (aY + aSY); val q2 = bY until (bY + bSY)
                                                                    return r1.any { it in r2 } && q1.any { it in q2 }
                                                                }
                                                                val overlapsList = workspaceItems.filter { it.page == page && overlaps(col, row, 1, 1, it.cellX, it.cellY, it.spanX.coerceAtLeast(1), it.spanY.coerceAtLeast(1)) }
                                                                val existing = overlapsList.firstOrNull()
                                                                val dropOnSourceFolder = existing?.id == sourceFolderId
                                                                if (!dropOnSourceFolder) {
                                                                    when {
                                                                        existing != null && existing.type == "app" && overlapsList.size == 1 -> {
                                                                            placed = true
                                                                            scope.launch(Dispatchers.IO) {
                                                                                app.database.withTransaction {
                                                                                    val latest = app.database.workspaceDao().getById(sourceFolderId) ?: return@withTransaction
                                                                                    val listNow = com.aisense.launcher.data.model.decodeFolderMembers(latest.componentName).toMutableList()
                                                                                    val idxNow = listNow.indexOfFirst { it.packageName == member.packageName && it.componentName == member.componentName && it.title == member.title }
                                                                                    if (idxNow < 0) return@withTransaction
                                                                                    val newFolder = WorkspaceItemEntity(
                                                                                        id = java.util.UUID.randomUUID().toString(),
                                                                                        page = page, type = "folder", title = "Folder",
                                                                                        componentName = com.aisense.launcher.data.model.encodeFolderMembers(listOf(
                                                                                            com.aisense.launcher.data.model.FolderMember(existing.title, existing.packageName ?: "", existing.componentName ?: ""),
                                                                                            com.aisense.launcher.data.model.FolderMember(member.title, member.packageName, member.componentName)
                                                                                        )),
                                                                                        cellX = existing.cellX, cellY = existing.cellY, spanX = 1, spanY = 1
                                                                                    )
                                                                                    app.database.workspaceDao().deleteById(existing.id)
                                                                                    app.database.workspaceDao().upsert(newFolder)
                                                                                    listNow.removeAt(idxNow)
                                                                                    if (listNow.isEmpty()) app.database.workspaceDao().deleteById(latest.id)
                                                                                    else app.database.workspaceDao().upsert(latest.copy(componentName = com.aisense.launcher.data.model.encodeFolderMembers(listNow)))
                                                                                }
                                                                                withContext(Dispatchers.Main) { Toast.makeText(context, "Folder created", Toast.LENGTH_SHORT).show() }
                                                                            }
                                                                        }
                                                                        existing != null && existing.type == "folder" && overlapsList.size == 1 -> {
                                                                            placed = true
                                                                            scope.launch(Dispatchers.IO) {
                                                                                app.database.withTransaction {
                                                                                    val latest = app.database.workspaceDao().getById(sourceFolderId) ?: return@withTransaction
                                                                                    val listNow = com.aisense.launcher.data.model.decodeFolderMembers(latest.componentName).toMutableList()
                                                                                    val idxNow = listNow.indexOfFirst { it.packageName == member.packageName && it.componentName == member.componentName && it.title == member.title }
                                                                                    if (idxNow < 0) return@withTransaction
                                                                                    val targetFolder = app.database.workspaceDao().getById(existing.id) ?: return@withTransaction
                                                                                    val targetMembers = com.aisense.launcher.data.model.decodeFolderMembers(targetFolder.componentName).toMutableList()
                                                                                    targetMembers.add(com.aisense.launcher.data.model.FolderMember(member.title, member.packageName, member.componentName))
                                                                                    app.database.workspaceDao().upsert(targetFolder.copy(componentName = com.aisense.launcher.data.model.encodeFolderMembers(targetMembers)))
                                                                                    listNow.removeAt(idxNow)
                                                                                    if (listNow.isEmpty()) app.database.workspaceDao().deleteById(latest.id)
                                                                                    else app.database.workspaceDao().upsert(latest.copy(componentName = com.aisense.launcher.data.model.encodeFolderMembers(listNow)))
                                                                                }
                                                                                withContext(Dispatchers.Main) { Toast.makeText(context, "Added ${member.title} to folder", Toast.LENGTH_SHORT).show() }
                                                                            }
                                                                        }
                                                                        overlapsList.size == 1 && existing != null -> {
                                                                            placed = true
                                                                            scope.launch(Dispatchers.IO) {
                                                                                val pageItems = app.database.workspaceDao().getAll().filter { it.page == page }
                                                                                fun cellOccupied(c:Int,r2:Int, ignoreId:String?): Boolean = pageItems.any { o ->
                                                                                    if (ignoreId != null && o.id == ignoreId) return@any false
                                                                                    c >= o.cellX && c < o.cellX + o.spanX.coerceAtLeast(1) && r2 >= o.cellY && r2 < o.cellY + o.spanY.coerceAtLeast(1)
                                                                                }
                                                                                val empty = (0 until settings.gridRows).asSequence().flatMap { r2 -> (0 until settings.gridCols).asSequence().map { c2 -> c2 to r2 } }
                                                                                    .firstOrNull { (c2, r2) -> !cellOccupied(c2,r2, existing.id) && !(c2 == col && r2 == row) }
                                                                                if (empty == null) {
                                                                                    withContext(Dispatchers.Main) { Toast.makeText(context, "No free space", Toast.LENGTH_SHORT).show() }
                                                                                    return@launch
                                                                                }
                                                                                app.database.withTransaction {
                                                                                    val latest = app.database.workspaceDao().getById(sourceFolderId) ?: return@withTransaction
                                                                                    val listNow = com.aisense.launcher.data.model.decodeFolderMembers(latest.componentName).toMutableList()
                                                                                    val idxNow = listNow.indexOfFirst { it.packageName == member.packageName && it.componentName == member.componentName && it.title == member.title }
                                                                                    if (idxNow < 0) return@withTransaction
                                                                                    app.database.workspaceDao().upsert(existing.copy(cellX = empty.first, cellY = empty.second))
                                                                                    app.database.workspaceDao().upsert(
                                                                                        WorkspaceItemEntity(
                                                                                            id = java.util.UUID.randomUUID().toString(),
                                                                                            page = page, type = "app", title = member.title,
                                                                                            packageName = member.packageName, componentName = member.componentName,
                                                                                            cellX = col, cellY = row, spanX = 1, spanY = 1
                                                                                        )
                                                                                    )
                                                                                    listNow.removeAt(idxNow)
                                                                                    if (listNow.isEmpty()) app.database.workspaceDao().deleteById(latest.id)
                                                                                    else app.database.workspaceDao().upsert(latest.copy(componentName = com.aisense.launcher.data.model.encodeFolderMembers(listNow)))
                                                                                }
                                                                                withContext(Dispatchers.Main) { Toast.makeText(context, "Placed ${member.title}", Toast.LENGTH_SHORT).show() }
                                                                            }
                                                                        }
                                                                        overlapsList.isEmpty() -> {
                                                                            placed = true
                                                                            scope.launch(Dispatchers.IO) {
                                                                                app.database.withTransaction {
                                                                                    val latest = app.database.workspaceDao().getById(sourceFolderId) ?: return@withTransaction
                                                                                    val listNow = com.aisense.launcher.data.model.decodeFolderMembers(latest.componentName).toMutableList()
                                                                                    val idxNow = listNow.indexOfFirst { it.packageName == member.packageName && it.componentName == member.componentName && it.title == member.title }
                                                                                    if (idxNow < 0) return@withTransaction
                                                                                    app.database.workspaceDao().upsert(
                                                                                        WorkspaceItemEntity(
                                                                                            id = java.util.UUID.randomUUID().toString(),
                                                                                            page = page, type = "app", title = member.title,
                                                                                            packageName = member.packageName, componentName = member.componentName,
                                                                                            cellX = col, cellY = row, spanX = 1, spanY = 1
                                                                                        )
                                                                                    )
                                                                                    listNow.removeAt(idxNow)
                                                                                    if (listNow.isEmpty()) app.database.workspaceDao().deleteById(latest.id)
                                                                                    else app.database.workspaceDao().upsert(latest.copy(componentName = com.aisense.launcher.data.model.encodeFolderMembers(listNow)))
                                                                                }
                                                                                withContext(Dispatchers.Main) { Toast.makeText(context, "Placed ${member.title}", Toast.LENGTH_SHORT).show() }
                                                                            }
                                                                        }
                                                                        else -> { }
                                                                    }
                                                                }
                                                            }
                                                            folderDragActive = false
                                                            folderDragMoved = false
                                                            folderDragMember = null
                                                            folderDragSourceFolderId = null
                                                            dragTargetCell = null
                                                            dragOverRemove = false
                                                            dragOverAppInfo = false
                                                            if (placed) { openFolderItem = null }
                                                        },
                                                        onDragCancel = {
                                                            dragStarted = false
                                                            dragEngaged = false
                                                            pendingDx = 0f
                                                            pendingDy = 0f
                                                            folderDragActive = false
                                                            folderDragMoved = false
                                                            folderDragMember = null
                                                            folderDragSourceFolderId = null
                                                            dragTargetCell = null
                                                            dragOverRemove = false
                                                            dragOverAppInfo = false
                                                        }
                                                    )
                                                }
                                                .clickable(enabled = !arrangeMode && !folderDragActive) {
                                                    activity.launchApp(m.packageName, m.componentName)
                                                    openFolderItem = null
                                                }
                                                .padding(vertical = 6.dp),
                                            horizontalAlignment = Alignment.CenterHorizontally
                                        ) {
                                            Box(
                                                Modifier
                                                    .size(52.dp)
                                                    .clip(RoundedCornerShape(12.dp))
                                                    .background(Color(0x22FFFFFF))
                                                    .border(1.dp, Color(0x33FFFFFF), RoundedCornerShape(12.dp)),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                if (icon != null) {
                                                    AndroidView(factory = { ctx -> android.widget.ImageView(ctx).apply { setImageDrawable(icon); scaleType = android.widget.ImageView.ScaleType.FIT_CENTER } }, modifier = Modifier.size(42.dp))
                                                } else {
                                                    Text(m.title.take(1).ifBlank { "?" }, color = Color.White, fontWeight = FontWeight.Bold)
                                                }
                                            }
                                            Spacer(Modifier.height(4.dp))
                                            Text(
                                                m.title.ifBlank { m.packageName.ifBlank { "App" } },
                                                color = Color(0xFFF0F0F0),
                                                fontSize = 11.sp,
                                                maxLines = 1,
                                                overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
                                                style = androidx.compose.ui.text.TextStyle(shadow = androidx.compose.ui.graphics.Shadow(color = Color(0xCC000000), blurRadius = 2f))
                                            )
                                            if (arrangeMode) {
                                                Row {
                                                    TextButton(onClick = {
                                                        if (index > 0) {
                                                            scope.launch(Dispatchers.IO) {
                                                                val latest = app.database.workspaceDao().getById(currentFolder.id) ?: return@launch
                                                                val list = com.aisense.launcher.data.model.decodeFolderMembers(latest.componentName).toMutableList()
                                                                val i = list.indexOfFirst { it.packageName == m.packageName && it.componentName == m.componentName && it.title == m.title }
                                                                if (i > 0) {
                                                                    java.util.Collections.swap(list, i, i - 1)
                                                                    val newEntity = latest.copy(componentName = com.aisense.launcher.data.model.encodeFolderMembers(list))
                                                                    app.database.workspaceDao().upsert(newEntity)
                                                                    withContext(Dispatchers.Main) { openFolderItem = newEntity }
                                                                }
                                                            }
                                                        }
                                                    }, enabled = index > 0, contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 4.dp, vertical = 0.dp)) {
                                                        Text("Up", color = if (index > 0) Color(0xFFDDDDDD) else Color(0xFF666666), fontSize = 9.sp)
                                                    }
                                                    TextButton(onClick = {
                                                        if (index < members.lastIndex) {
                                                            scope.launch(Dispatchers.IO) {
                                                                val latest = app.database.workspaceDao().getById(currentFolder.id) ?: return@launch
                                                                val list = com.aisense.launcher.data.model.decodeFolderMembers(latest.componentName).toMutableList()
                                                                val i = list.indexOfFirst { it.packageName == m.packageName && it.componentName == m.componentName && it.title == m.title }
                                                                if (i >= 0 && i < list.lastIndex) {
                                                                    java.util.Collections.swap(list, i, i + 1)
                                                                    val newEntity = latest.copy(componentName = com.aisense.launcher.data.model.encodeFolderMembers(list))
                                                                    app.database.workspaceDao().upsert(newEntity)
                                                                    withContext(Dispatchers.Main) { openFolderItem = newEntity }
                                                                }
                                                            }
                                                        }
                                                    }, enabled = index < members.lastIndex, contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 4.dp, vertical = 0.dp)) {
                                                        Text("Down", color = if (index < members.lastIndex) Color(0xFFDDDDDD) else Color(0xFF666666), fontSize = 9.sp)
                                                    }
                                                }
                                            } else {
                                                Box(
                                                    modifier = Modifier
                                                        .padding(top = 4.dp)
                                                        .heightIn(min = 32.dp)
                                                        .clickable(
                                                            interactionSource = remember { MutableInteractionSource() },
                                                            indication = null
                                                        ) {
                                                            memberMenu = null
                                                            removeMemberFromFolder(m)
                                                        },
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    Text(
                                                        text = "Remove",
                                                        color = Color(0xFFFF9A9A),
                                                        fontSize = 10.sp
                                                    )
                                                }
                                            }
                                        }
                                    }
                                    repeat((cols - rowMembers.size).coerceAtLeast(0)) {
                                        Spacer(Modifier.weight(1f))
                                    }
                                }
                            }
                        }
                        Spacer(Modifier.height(8.dp))
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                            TextButton(
                                onClick = { openFolderItem = null },
                                modifier = Modifier.heightIn(min = 44.dp),
                                contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 12.dp, vertical = 4.dp)
                            ) { Text("Close", color = Color(0xFFD8DDE3), fontSize = 12.sp) }
                        }
                        }
                    }

                    val selectedMember = memberMenu
                    if (selectedMember != null) {
                        Box(Modifier.fillMaxSize().background(Color(0x66000000)).clickable { memberMenu = null }, contentAlignment = Alignment.Center) {
                            Column(
                                modifier = Modifier.padding(28.dp).fillMaxWidth().clip(RoundedCornerShape(14.dp))
                                    .background(Brush.verticalGradient(listOf(Color(0xF03A3E44), Color(0xF01A1D21))))
                                    .border(1.dp, Color(0x55FFFFFF), RoundedCornerShape(14.dp)).clickable(enabled = false) {}.padding(14.dp)
                            ) {
                                Text(selectedMember.title.ifBlank { "App" }, color = Color.White, fontSize = 17.sp, fontWeight = FontWeight.Bold)
                                Spacer(Modifier.height(8.dp))
                                ActionSheetRow("Remove from folder") {
                                    val m = selectedMember
                                    memberMenu = null
                                    scope.launch(Dispatchers.IO) {
                                        val latest = app.database.workspaceDao().getById(currentFolder.id) ?: return@launch
                                        val list = com.aisense.launcher.data.model.decodeFolderMembers(latest.componentName).toMutableList()
                                        val idx = list.indexOfFirst { it.packageName == m.packageName && it.componentName == m.componentName && it.title == m.title }
                                        if (idx < 0) return@launch
                                        // remove rule: move shortcut back to home (current page first free 2D cell); if no free cell, keep in folder
                                        val page = pagerState.currentPage
                                        val pageItems = app.database.workspaceDao().getAll().filter { it.page == page }
                                        fun occupied(c:Int,r:Int): Boolean = pageItems.any { c >= it.cellX && c < it.cellX + it.spanX.coerceAtLeast(1) && r >= it.cellY && r < it.cellY + it.spanY.coerceAtLeast(1) }
                                        val empty = (0 until settings.gridRows).asSequence().flatMap { r -> (0 until settings.gridCols).asSequence().map { c -> c to r } }
                                            .firstOrNull { (c,r) -> !occupied(c,r) }
                                        if (empty == null) {
                                            withContext(Dispatchers.Main) { Toast.makeText(context, "No free space", Toast.LENGTH_SHORT).show() }
                                            return@launch
                                        }
                                        list.removeAt(idx)
                                        app.database.workspaceDao().upsert(
                                            WorkspaceItemEntity(
                                                id = UUID.randomUUID().toString(),
                                                page = page,
                                                type = "app",
                                                title = m.title,
                                                packageName = m.packageName,
                                                componentName = m.componentName,
                                                cellX = empty.first,
                                                cellY = empty.second,
                                                spanX = 1,
                                                spanY = 1
                                            )
                                        )
                                        if (list.isEmpty()) {
                                            app.database.workspaceDao().deleteById(latest.id)
                                            withContext(Dispatchers.Main) { openFolderItem = null }
                                        } else {
                                            val newEntity = latest.copy(componentName = com.aisense.launcher.data.model.encodeFolderMembers(list))
                                            app.database.workspaceDao().upsert(newEntity)
                                            withContext(Dispatchers.Main) { openFolderItem = newEntity }
                                        }
                                    }
                                }
                                ActionSheetRow("App info") {
                                    openAppInfoOrUninstall(context, selectedMember.packageName)
                                    memberMenu = null
                                }
                                val canUninstall = try {
                                    val ai = context.packageManager.getApplicationInfo(selectedMember.packageName, 0)
                                    (ai.flags and android.content.pm.ApplicationInfo.FLAG_SYSTEM) == 0
                                } catch (_: Exception) { false }
                                if (canUninstall) {
                                    ActionSheetRow("Uninstall", danger = true) {
                                        try {
                                            context.startActivity(Intent(Intent.ACTION_DELETE, Uri.fromParts("package", selectedMember.packageName, null)).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
                                        } catch (_: Exception) {
                                            openAppInfoOrUninstall(context, selectedMember.packageName)
                                        }
                                        memberMenu = null
                                    }
                                }
                                Spacer(Modifier.height(6.dp))
                                TextButton(onClick = { memberMenu = null }) { Text("Cancel", color = Color(0xFFCCCCCC)) }
                            }
                        }
                    }
                }
            }
        }

        // Folder long-press context menu
        val menuItemFolder = contextMenuItem
        if (menuItemFolder != null && menuItemFolder.type == "folder") {
            var folderName by remember(menuItemFolder.id) { mutableStateOf(menuItemFolder.title.ifBlank { "Folder" }) }
            Box(Modifier.fillMaxSize().background(Color(0x88000000)).clickable { contextMenuItem = null }, contentAlignment = Alignment.Center) {
                Column(
                    modifier = Modifier
                        .padding(24.dp)
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(Brush.verticalGradient(listOf(Color(0xEE2B2F36), Color(0xF2181B20), Color(0xF2101215))))
                        .border(1.dp, Color(0x66FFFFFF), RoundedCornerShape(16.dp))
                        .clickable(enabled = false) {}
                ) {
                    Box(Modifier.fillMaxWidth().height(1.dp).background(Color(0x22FFFFFF)))
                    Column(Modifier.padding(16.dp)) {
                        Text("Folder", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(4.dp))
                        Box(Modifier.width(84.dp).height(2.dp).background(Color(0xFF7DBA2F)))
                        Spacer(Modifier.height(12.dp))
                        OutlinedTextField(
                            value = folderName, onValueChange = { folderName = it },
                            modifier = Modifier.fillMaxWidth(), singleLine = true,
                            shape = RoundedCornerShape(10.dp),
                            label = { Text("Folder name") },
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = Color.White, unfocusedTextColor = Color.White,
                                focusedBorderColor = SenseColors.SenseGreen, unfocusedBorderColor = Color(0xFF666666),
                                focusedLabelColor = SenseColors.SenseGreen, unfocusedLabelColor = Color(0xFFAAAAAA), cursorColor = SenseColors.SenseGreen
                            )
                        )
                        Spacer(Modifier.height(12.dp))
                        ActionSheetRow("Save", color = Color(0xFFA6D84A)) {
                            if (settings.homeLocked) {
                                Toast.makeText(context, "Home screen is locked", Toast.LENGTH_SHORT).show()
                            } else {
                                scope.launch(Dispatchers.IO) { app.database.workspaceDao().upsert(menuItemFolder.copy(title = folderName.trim().ifBlank { "Folder" })) }
                                contextMenuItem = null
                            }
                        }
                        Box(Modifier.fillMaxWidth().height(1.dp).background(Color(0x22FFFFFF)))
                        ActionSheetRow("Remove", danger = true) {
                            if (settings.homeLocked) {
                                Toast.makeText(context, "Home screen is locked", Toast.LENGTH_SHORT).show()
                            } else {
                                scope.launch(Dispatchers.IO) { app.database.workspaceDao().deleteById(menuItemFolder.id) }
                                contextMenuItem = null
                            }
                        }
                        Box(Modifier.fillMaxWidth().height(1.dp).background(Color(0x22FFFFFF)))
                        ActionSheetRow("Cancel", color = Color(0xFFD8DDE3)) { contextMenuItem = null }
                    }
                }
            }
        }

        // App long-press context menu
        val menuItem = contextMenuItem
        if (menuItem != null && menuItem.type == "app") {
            val shortcuts = remember(menuItem.packageName) {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N_MR1) {
                    try {
                        val launcherApps = context.getSystemService(android.content.pm.LauncherApps::class.java)
                        val query = android.content.pm.LauncherApps.ShortcutQuery()
                            .setPackage(menuItem.packageName ?: "")
                            .setQueryFlags(android.content.pm.LauncherApps.ShortcutQuery.FLAG_MATCH_DYNAMIC or android.content.pm.LauncherApps.ShortcutQuery.FLAG_MATCH_MANIFEST or android.content.pm.LauncherApps.ShortcutQuery.FLAG_MATCH_PINNED)
                        launcherApps?.getShortcuts(query, android.os.Process.myUserHandle()).orEmpty().take(5)
                    } catch (_: Exception) { emptyList() }
                } else emptyList()
            }
            Box(Modifier.fillMaxSize().background(Color(0x88000000)).clickable { contextMenuItem = null }, contentAlignment = Alignment.Center) {
                Column(
                    modifier = Modifier
                        .padding(24.dp)
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(Brush.verticalGradient(listOf(Color(0xEE2B2F36), Color(0xF2181B20), Color(0xF2101215))))
                        .border(1.dp, Color(0x66FFFFFF), RoundedCornerShape(16.dp))
                        .clickable(enabled = false) {}
                ) {
                    Box(Modifier.fillMaxWidth().height(1.dp).background(Color(0x22FFFFFF)))
                    Column(Modifier.padding(16.dp)) {
                        Text(menuItem.title, color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(4.dp))
                        Box(Modifier.width(84.dp).height(2.dp).background(Color(0xFF7DBA2F)))
                        Spacer(Modifier.height(12.dp))
                        shortcuts.forEachIndexed { index, sc ->
                            val label = sc.shortLabel?.toString() ?: sc.longLabel?.toString() ?: "Shortcut"
                            ActionSheetRow(label) {
                                try {
                                    val launcherApps = context.getSystemService(android.content.pm.LauncherApps::class.java)
                                    launcherApps?.startShortcut(sc, null, null)
                                } catch (_: Exception) { }
                                contextMenuItem = null
                            }
                            Box(Modifier.fillMaxWidth().height(1.dp).background(Color(0x22FFFFFF)))
                        }
                        ActionSheetRow("App Info") {
                            menuItem.packageName?.let { openAppInfoOrUninstall(context, it) }
                            contextMenuItem = null
                        }
                        Box(Modifier.fillMaxWidth().height(1.dp).background(Color(0x22FFFFFF)))
                        ActionSheetRow("Uninstall") {
                            val pkg = menuItem.packageName
                            if (!pkg.isNullOrBlank()) {
                                try {
                                    val intent = Intent(Intent.ACTION_DELETE, Uri.fromParts("package", pkg, null)).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                    context.startActivity(intent)
                                } catch (_: Exception) {
                                    openAppInfoOrUninstall(context, pkg)
                                }
                            }
                            contextMenuItem = null
                        }
                        Box(Modifier.fillMaxWidth().height(1.dp).background(Color(0x22FFFFFF)))
                        ActionSheetRow("Remove", danger = true) {
                            if (settings.homeLocked) {
                                Toast.makeText(context, "Home screen is locked", Toast.LENGTH_SHORT).show()
                            } else {
                                scope.launch(Dispatchers.IO) { app.database.workspaceDao().deleteById(menuItem.id) }
                                contextMenuItem = null
                            }
                        }
                        Box(Modifier.fillMaxWidth().height(1.dp).background(Color(0x22FFFFFF)))
                        ActionSheetRow("Cancel", color = Color(0xFFD8DDE3)) { contextMenuItem = null }
                    }
                }
            }
        }

        // Forecast sheet
        if (showForecastSheet) {
            WeatherForecastSheet(
                weather = weather,
                settings = settings,
                tempUnit = settings.tempUnit,
                onDismiss = { showForecastSheet = false },
                onRefresh = { },
                refreshWeather = {
                    val before = weather
                    val updated = loadWeather(app, settings)
                    val merged = if (updated.error != null && before.isLoaded) {
                        before.copy(error = updated.error)
                    } else {
                        updated
                    }
                    weather = merged
                    updated
                },
                loadDetail = {
                    withContext(Dispatchers.IO) {
                        if (settings.useManualCity && settings.manualCity.isNotBlank()) {
                            app.weather.fetchForecastDetailByManualCity(settings.manualCity)
                        } else {
                            app.weather.fetchForecastDetailByDeviceLocation(settings.manualCity.ifBlank { weather.city.ifBlank { "San Francisco" } })
                        }
                    }
                }
            )
        }

        // City picker / location settings
        if (showCityPicker) {
            CityPickerDialog(
                currentCity = weather.city,
                currentManualCity = settings.manualCity,
                useManualCity = settings.useManualCity,
                onDismiss = { showCityPicker = false },
                onUseManualCity = { city ->
                    scope.launch {
                        app.settings.set(SettingsKeys.MANUAL_CITY, city)
                        app.settings.set(SettingsKeys.USE_MANUAL_CITY, true)
                        weather = loadWeather(app, app.settings.settings.first())
                        showCityPicker = false
                    }
                },
                onUseDeviceLocation = {
                    scope.launch {
                        app.settings.set(SettingsKeys.USE_MANUAL_CITY, false)
                        weather = loadWeather(app, app.settings.settings.first())
                        showCityPicker = false
                    }
                }
            )
        }

        // Weather unlock overlay (non-blocking)
        WeatherUnlockOverlay(
            kind = weatherOverlayKind,
            nonce = weatherOverlayNonce,
            onFinished = { weatherOverlayKind = null },
            modifier = Modifier.fillMaxSize()
        )
    }
}

private suspend fun loadWeather(app: AiSenseLauncherApp, settings: LauncherSettings): WeatherState {
    return withContext(Dispatchers.IO) {
        if (settings.useManualCity && settings.manualCity.isNotBlank()) {
            app.weather.fetchByManualCity(settings.manualCity)
        } else {
            app.weather.fetchByDeviceLocation(settings.manualCity.ifBlank { "San Francisco" })
        }
    }
}

private fun defaultWorkspaceItems(context: android.content.Context? = null): List<WorkspaceItemEntity> {
    val items = mutableListOf(
        WorkspaceItemEntity(
            id = UUID.randomUUID().toString(),
            page = 3, type = "sense_widget", senseWidgetType = "clock_weather",
            title = "Clock & Weather", cellX = 0, cellY = 0, spanX = 4, spanY = 2
        ),
        WorkspaceItemEntity(
            id = UUID.randomUUID().toString(),
            page = 3, type = "sense_widget", senseWidgetType = "quick_settings",
            title = "Quick Settings", cellX = 0, cellY = 2, spanX = 4, spanY = 1
        ),
        WorkspaceItemEntity(
            id = UUID.randomUUID().toString(),
            page = 2, type = "sense_widget", senseWidgetType = "people",
            title = "People", cellX = 0, cellY = 0, spanX = 4, spanY = 2
        ),
        WorkspaceItemEntity(
            id = UUID.randomUUID().toString(),
            page = 4, type = "sense_widget", senseWidgetType = "bookmarks",
            title = "Bookmarks", cellX = 0, cellY = 0, spanX = 4, spanY = 2
        )
    )

    if (context != null) {
        val seeded = resolveStarterApps(context)
        // Place common shortcuts on page 3 below widgets (rows 3-4) in a 4-col grid.
        val positions = listOf(0 to 3, 1 to 3, 2 to 3, 3 to 3, 0 to 4)
        seeded.take(positions.size).forEachIndexed { index, app ->
            val (col, row) = positions[index]
            items += WorkspaceItemEntity(
                id = UUID.randomUUID().toString(),
                page = 3,
                type = "app",
                title = app.first,
                packageName = app.second,
                componentName = app.third,
                cellX = col,
                cellY = row,
                spanX = 1,
                spanY = 1
            )
        }
    }
    return items
}

private fun resolveStarterApps(context: android.content.Context): List<Triple<String, String, String>> {
    val pm = context.packageManager
    fun resolve(intent: Intent, fallbackLabel: String): Triple<String, String, String>? {
        return try {
            val ri = pm.resolveActivity(intent, android.content.pm.PackageManager.MATCH_DEFAULT_ONLY) ?: return null
            val pkg = ri.activityInfo?.packageName ?: return null
            val cls = ri.activityInfo?.name ?: return null
            val label = try { ri.loadLabel(pm)?.toString()?.ifBlank { fallbackLabel } ?: fallbackLabel } catch (_: Exception) { fallbackLabel }
            Triple(label, pkg, android.content.ComponentName(pkg, cls).flattenToString())
        } catch (_: Exception) { null }
    }

    val out = mutableListOf<Triple<String, String, String>>()
    val seen = mutableSetOf<String>()

    fun add(item: Triple<String, String, String>?) {
        if (item == null) return
        if (seen.add(item.second + "|" + item.third)) out += item
    }

    add(resolve(Intent(Intent.ACTION_DIAL), "Phone"))
    add(resolve(Intent(Intent.ACTION_VIEW, android.net.Uri.parse("https://www.google.com")).addCategory(Intent.CATEGORY_BROWSABLE), "Browser"))
    add(run {
        val pkg = android.provider.Telephony.Sms.getDefaultSmsPackage(context)
        if (!pkg.isNullOrBlank()) {
            val launch = pm.getLaunchIntentForPackage(pkg)
            val cn = launch?.component
            if (cn != null) Triple("Messages", cn.packageName, cn.flattenToString()) else null
        } else resolve(Intent(Intent.ACTION_SENDTO, android.net.Uri.parse("smsto:")), "Messages")
    })
    add(resolve(Intent(android.provider.MediaStore.ACTION_IMAGE_CAPTURE), "Camera"))
    add(resolve(Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_APP_EMAIL), "Mail"))

    // Fallback: first launchable app not already added
    if (out.size < 3) {
        try {
            val launch = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
            val apps = pm.queryIntentActivities(launch, 0)
            for (ri in apps) {
                val pkg = ri.activityInfo?.packageName ?: continue
                val cls = ri.activityInfo?.name ?: continue
                val key = pkg + "|" + android.content.ComponentName(pkg, cls).flattenToString()
                if (seen.contains(key)) continue
                val label = try { ri.loadLabel(pm)?.toString() ?: pkg } catch (_: Exception) { pkg }
                out += Triple(label, pkg, android.content.ComponentName(pkg, cls).flattenToString())
                seen += key
                if (out.size >= 5) break
            }
        } catch (_: Exception) {}
    }
    return out
}

private fun WorkspaceItemEntity.toSceneItem(sceneId: String): SceneItemEntity = SceneItemEntity(
    id = UUID.randomUUID().toString(),
    sceneId = sceneId, page = page, type = type, title = title,
    packageName = packageName, componentName = componentName, appWidgetId = appWidgetId,
    senseWidgetType = senseWidgetType, shortcutIntent = shortcutIntent, cellX = cellX, cellY = cellY, spanX = spanX, spanY = spanY
)

private suspend fun applyScene(db: LauncherDatabase, scene: SceneEntity) {
    val items = db.sceneDao().itemsForScene(scene.id)
    db.workspaceDao().clearAll()
    db.workspaceDao().upsertAll(items.map {
        WorkspaceItemEntity(
            id = UUID.randomUUID().toString(), page = it.page, type = it.type, title = it.title,
            packageName = it.packageName, componentName = it.componentName, appWidgetId = it.appWidgetId,
            senseWidgetType = it.senseWidgetType, shortcutIntent = it.shortcutIntent, cellX = it.cellX, cellY = it.cellY, spanX = it.spanX, spanY = it.spanY
        )
    })
    db.sceneDao().activate(scene.id)
}

private suspend fun saveCurrentAsScene(db: LauncherDatabase, settings: LauncherSettings, name: String) {
    val sceneId = "scene_${UUID.randomUUID()}"
    val scene = SceneEntity(
        id = sceneId, name = name, isActive = false,
        wallpaperType = settings.wallpaperType, wallpaperName = settings.wallpaperName, wallpaperUri = settings.wallpaperUri
    )
    db.sceneDao().upsert(scene)
    val items = db.workspaceDao().getAll() // include live app widgets in snapshot
    db.sceneDao().upsertSceneItems(items.map { it.toSceneItem(sceneId) })
}

private suspend fun swapPagesInDb(db: LauncherDatabase, a: Int, b: Int) {
    if (a == b) return
    val items = db.workspaceDao().getAll()
    val aItems = items.filter { it.page == a }
    val bItems = items.filter { it.page == b }
    aItems.forEach { db.workspaceDao().upsert(it.copy(page = -1)) }
    bItems.forEach { db.workspaceDao().upsert(it.copy(page = a)) }
    aItems.forEach { db.workspaceDao().upsert(it.copy(page = b)) }
}

private fun openAppInfoOrUninstall(context: android.content.Context, packageName: String) {
    try {
        val details = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
            data = Uri.fromParts("package", packageName, null)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(details)
    } catch (_: Exception) {
        Toast.makeText(context, "Unable to open app info", Toast.LENGTH_SHORT).show()
    }
}

private fun haptic(view: android.view.View, enabled: Boolean) {
    if (enabled) view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
}

private fun hasRuntimePermission(context: android.content.Context, permission: String): Boolean {
    return ContextCompat.checkSelfPermission(context, permission) == PackageManager.PERMISSION_GRANTED
}

private fun hasLocationPermission(context: android.content.Context): Boolean {
    return hasRuntimePermission(context, Manifest.permission.ACCESS_FINE_LOCATION) ||
        hasRuntimePermission(context, Manifest.permission.ACCESS_COARSE_LOCATION)
}

private fun openAppSettings(context: android.content.Context) {
    try {
        val details = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
            data = android.net.Uri.fromParts("package", context.packageName, null)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(details)
    } catch (_: Exception) {
        Toast.makeText(context, "Unable to open app settings", Toast.LENGTH_SHORT).show()
    }
}

private fun shouldShowPermissionRationale(context: android.content.Context, permission: String): Boolean {
    val activity = context as? android.app.Activity ?: return false
    return androidx.core.app.ActivityCompat.shouldShowRequestPermissionRationale(activity, permission)
}

private fun isPermissionPermanentlyDenied(context: android.content.Context, permission: String, wasRequested: Boolean): Boolean {
    if (hasRuntimePermission(context, permission)) return false
    if (!wasRequested) return false
    return !shouldShowPermissionRationale(context, permission)
}




private fun isDefaultHomeApp(context: android.content.Context): Boolean {
    return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
        val rm = context.getSystemService(RoleManager::class.java)
        rm?.isRoleHeld(RoleManager.ROLE_HOME) == true
    } else {
        val intent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME)
        val resolve = context.packageManager.resolveActivity(intent, PackageManager.MATCH_DEFAULT_ONLY)
        resolve?.activityInfo?.packageName == context.packageName
    }
}

private fun requestDefaultHome(context: android.content.Context, launcher: androidx.activity.result.ActivityResultLauncher<Intent>) {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
        val rm = context.getSystemService(RoleManager::class.java)
        if (rm != null && rm.isRoleAvailable(RoleManager.ROLE_HOME) && !rm.isRoleHeld(RoleManager.ROLE_HOME)) {
            launcher.launch(rm.createRequestRoleIntent(RoleManager.ROLE_HOME))
            return
        }
    }
    try {
        context.startActivity(Intent(Settings.ACTION_HOME_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
    } catch (_: Exception) {
        Toast.makeText(context, "Unable to open Home settings", Toast.LENGTH_SHORT).show()
    }
}



private fun expandNotificationsShade(context: android.content.Context) {
    try {
        val sbm = context.getSystemService("statusbar")
        val clazz = Class.forName("android.app.StatusBarManager")
        val method = try {
            clazz.getMethod("expandNotificationsPanel")
        } catch (_: Exception) {
            clazz.getMethod("expandSettingsPanel")
        }
        method.isAccessible = true
        method.invoke(sbm)
    } catch (_: Exception) {
        // Best-effort: no-op if reflection unavailable.
    }
}


private data class QuickMenuAction(val label: String, val subtitle: String, val tabIndex: Int, val glyph: String)

@Composable
private fun QuickMenuGlyph(name: String, tint: Color, modifier: Modifier = Modifier) {
    androidx.compose.foundation.Canvas(modifier = modifier) {
        val s = size.minDimension
        val stroke = (s * 0.10f).coerceAtLeast(1f)
        when (name) {
            "widgets" -> {
                val gap = s * 0.14f
                val cell = (s - gap) / 2f
                val r = androidx.compose.ui.geometry.CornerRadius(s * 0.12f, s * 0.12f)
                drawRoundRect(tint, topLeft = androidx.compose.ui.geometry.Offset(0f, 0f), size = androidx.compose.ui.geometry.Size(cell, cell), cornerRadius = r)
                drawRoundRect(tint, topLeft = androidx.compose.ui.geometry.Offset(cell + gap, 0f), size = androidx.compose.ui.geometry.Size(cell, cell), cornerRadius = r)
                drawRoundRect(tint, topLeft = androidx.compose.ui.geometry.Offset(0f, cell + gap), size = androidx.compose.ui.geometry.Size(cell, cell), cornerRadius = r)
                drawRoundRect(tint, topLeft = androidx.compose.ui.geometry.Offset(cell + gap, cell + gap), size = androidx.compose.ui.geometry.Size(cell, cell), cornerRadius = r)
            }
            "wallpaper" -> {
                val r = androidx.compose.ui.geometry.CornerRadius(s * 0.16f, s * 0.16f)
                drawRoundRect(tint, topLeft = androidx.compose.ui.geometry.Offset(0f, 0f), size = size, cornerRadius = r, style = androidx.compose.ui.graphics.drawscope.Stroke(width = stroke))
                drawCircle(tint, radius = s * 0.14f, center = androidx.compose.ui.geometry.Offset(s * 0.72f, s * 0.30f))
                val path = androidx.compose.ui.graphics.Path().apply {
                    moveTo(s * 0.16f, s * 0.78f)
                    lineTo(s * 0.42f, s * 0.46f)
                    lineTo(s * 0.60f, s * 0.62f)
                    lineTo(s * 0.74f, s * 0.50f)
                    lineTo(s * 0.86f, s * 0.78f)
                    close()
                }
                drawPath(path, tint)
            }
            "scene" -> {
                val r = androidx.compose.ui.geometry.CornerRadius(s * 0.14f, s * 0.14f)
                val w = s * 0.72f
                val h = s * 0.52f
                drawRoundRect(tint.copy(alpha = 0.55f), topLeft = androidx.compose.ui.geometry.Offset(s * 0.18f, s * 0.10f), size = androidx.compose.ui.geometry.Size(w, h), cornerRadius = r)
                drawRoundRect(Color(0xFF3A3F46), topLeft = androidx.compose.ui.geometry.Offset(s * 0.06f, s * 0.30f), size = androidx.compose.ui.geometry.Size(w, h), cornerRadius = r)
                drawRoundRect(tint, topLeft = androidx.compose.ui.geometry.Offset(s * 0.06f, s * 0.30f), size = androidx.compose.ui.geometry.Size(w, h), cornerRadius = r, style = androidx.compose.ui.graphics.drawscope.Stroke(width = stroke))
            }
            "settings" -> {
                val cx = s / 2f
                val cy = s / 2f
                val coreR = s * 0.22f
                val outerR = s * 0.40f
                for (i in 0 until 6) {
                    val a = Math.toRadians((i * 60).toDouble())
                    val x = cx + (kotlin.math.cos(a) * outerR).toFloat()
                    val y = cy + (kotlin.math.sin(a) * outerR).toFloat()
                    drawCircle(tint, radius = s * 0.09f, center = androidx.compose.ui.geometry.Offset(x, y))
                }
                drawCircle(tint, radius = outerR, center = androidx.compose.ui.geometry.Offset(cx, cy), style = androidx.compose.ui.graphics.drawscope.Stroke(width = stroke))
                drawCircle(tint, radius = coreR, center = androidx.compose.ui.geometry.Offset(cx, cy), style = androidx.compose.ui.graphics.drawscope.Stroke(width = stroke))
            }
        }
    }
}

@Composable
private fun ActionSheetRow(
    label: String,
    danger: Boolean = false,
    color: Color? = null,
    onClick: () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 48.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(if (pressed) Color(0x14FFFFFF) else Color.Transparent)
            .clickable(interactionSource = interactionSource, indication = null, onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            label,
            color = color ?: if (danger) Color(0xFFFF8A80) else Color.White,
            fontSize = 14.sp,
            fontWeight = FontWeight.Medium
        )
    }
}


private fun resolveDockAppLabel(context: android.content.Context, pkg: String, comp: String): String {
    if (pkg.isBlank()) return "App"
    return try {
        if (comp.isNotBlank()) {
            val cn = android.content.ComponentName(pkg, comp)
            val ri = context.packageManager.resolveActivity(
                Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER).setComponent(cn), 0
            )
            val label = ri?.loadLabel(context.packageManager)?.toString()
            if (!label.isNullOrBlank()) return label
        }
        val ai = context.packageManager.getApplicationInfo(pkg, 0)
        context.packageManager.getApplicationLabel(ai)?.toString()?.takeIf { it.isNotBlank() } ?: pkg
    } catch (_: Exception) {
        pkg.substringAfterLast('.').ifBlank { "App" }
    }
}

private fun resolveDockAppIcon(context: android.content.Context, pkg: String, comp: String): android.graphics.drawable.Drawable? {
    if (pkg.isBlank()) return null
    return try {
        if (comp.isNotBlank()) {
            try {
                val cn = android.content.ComponentName(pkg, comp)
                val icon = context.packageManager.getActivityIcon(cn)
                if (icon != null) return icon
            } catch (_: Exception) { /* fall back to app icon */ }
        }
        context.packageManager.getApplicationIcon(pkg)
    } catch (_: Exception) {
        null
    }
}

private fun launchDockPhoneAction(context: android.content.Context, activity: MainActivity, settings: LauncherSettings) {
    fun launchDialerFallback() {
        try { activity.launchDialer() } catch (_: Exception) {
            try { context.startActivity(Intent(Intent.ACTION_DIAL).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) } catch (_: Exception) {}
        }
    }
    try {
        when (settings.dockPhoneAction) {
            "contacts" -> {
                val intent = Intent(Intent.ACTION_VIEW, ContactsContract.Contacts.CONTENT_URI).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                context.startActivity(intent)
            }
            "messages" -> {
                val pkg = android.provider.Telephony.Sms.getDefaultSmsPackage(context)
                if (!pkg.isNullOrBlank()) {
                    val intent = context.packageManager.getLaunchIntentForPackage(pkg)?.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    if (intent != null) context.startActivity(intent) else {
                        val smsIntent = Intent(Intent.ACTION_SENDTO, android.net.Uri.parse("smsto:")).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                        context.startActivity(smsIntent)
                    }
                } else {
                    val smsIntent = Intent(Intent.ACTION_SENDTO, android.net.Uri.parse("smsto:")).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    context.startActivity(smsIntent)
                }
            }
            "app" -> {
                val pkg = settings.dockPhonePackage
                val comp = settings.dockPhoneComponent
                var launched = false
                if (pkg.isNotBlank() && comp.isNotBlank()) {
                    try {
                        val cn = android.content.ComponentName(pkg, comp)
                        context.startActivity(Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER).setComponent(cn).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
                        launched = true
                    } catch (_: Exception) { launched = false }
                }
                if (!launched && pkg.isNotBlank()) {
                    val intent = context.packageManager.getLaunchIntentForPackage(pkg)?.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    if (intent != null) { context.startActivity(intent); launched = true }
                }
                if (!launched) launchDialerFallback()
            }
            else -> launchDialerFallback()
        }
    } catch (_: Exception) {
        launchDialerFallback()
    }
}
