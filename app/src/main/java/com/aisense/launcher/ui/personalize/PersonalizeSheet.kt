package com.aisense.launcher.ui.personalize

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import android.net.Uri
import coil.compose.AsyncImage
import com.aisense.launcher.data.persistence.LauncherSettings
import com.aisense.launcher.data.persistence.SceneEntity
import com.aisense.launcher.data.update.UpdateCheckResult
import com.aisense.launcher.ui.drawer.AppEntry
import com.aisense.launcher.ui.theme.SenseColors
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun PersonalizeSheet(
    initialTab: Int = 0,
    settings: LauncherSettings,
    scenes: List<SceneEntity>,
    apps: List<AppEntry>,
    hiddenComponentNames: List<String> = emptyList(),
    updateCheck: UpdateCheckResult?,
    updateChecking: Boolean,
    updateDownloadProgress: Int,
    updateStatus: String,
    installedVersionName: String,
    installedVersionCode: Int,
    onDismiss: () -> Unit,
    onApplyScene: (SceneEntity) -> Unit,
    onSaveScene: (String) -> Unit,
    onDeleteScene: (SceneEntity) -> Unit,
    onRenameScene: (SceneEntity, String) -> Unit = { _, _ -> },
    onSetWallpaper: (type: String, name: String, uri: String?) -> Unit,
    onPickSystemWallpaper: () -> Unit,
    onSetWallpaperDim: (String) -> Unit,
    onAddAppToHome: (AppEntry) -> Unit,
    onAddSenseWidget: (type: String, spanX: Int, spanY: Int) -> Unit,
    onAddAndroidWidget: () -> Unit,
    onAddFolder: (String) -> Unit,
    onAddAndroidShortcut: () -> Unit,
    onSetGrid: (cols: Int, rows: Int) -> Unit,
    onToggleUnlockWeather: () -> Unit,
    onToggleClockRollback: () -> Unit,
    onToggleSquircle: () -> Unit,
    onToggleHaptics: () -> Unit,
    onToggleHomeLocked: () -> Unit,
    onToggleSwipeUpDrawer: () -> Unit,
    onToggleSwipeDownNotifications: () -> Unit,
    onTogglePinchLeap: () -> Unit,
    onManualCity: (String) -> Unit,
    onUseDeviceLocation: () -> Unit,
    onSetTempUnit: (String) -> Unit,
    onToggleAutoUpdateCheck: () -> Unit,
    onToggleIconFrames: () -> Unit,
    onToggleShowIconLabels: () -> Unit,
    notificationAccessGranted: Boolean,
    onRequestNotificationAccess: () -> Unit,
    locationGranted: Boolean = false,
    contactsGranted: Boolean = false,
    calendarGranted: Boolean = false,
    locationPermanentlyDenied: Boolean = false,
    contactsPermanentlyDenied: Boolean = false,
    calendarPermanentlyDenied: Boolean = false,
    onRequestLocationPermission: () -> Unit = {},
    onRequestContactsPermission: () -> Unit = {},
    onRequestCalendarPermission: () -> Unit = {},
    onOpenAppSettings: () -> Unit = {},
    onRequestDefaultHome: () -> Unit,
    isDefaultHome: Boolean,
    onUnhideApp: (String) -> Unit = {},
    onHideApp: (String) -> Unit = {},
    onSetDefaultHomePage: (Int) -> Unit,
    onExportLayout: () -> Unit,
    onImportLayout: () -> Unit = {},
    currentPage: Int = 3,
    onCheckForUpdates: () -> Unit,
    onDownloadAndInstallUpdate: () -> Unit,
) {
    var tab by remember(initialTab) { mutableIntStateOf(initialTab.coerceIn(0, 4)) }
    val hasUpdate = updateCheck?.updateAvailable == true
    val tabs = listOf("Scenes", "Wallpaper", "Widgets", "Settings", "Updates")

    Box(
        Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(Color(0xFF1E2228), Color(0xFF101215))))
            .clickable(enabled = false) {}
    ) {
        Column(modifier = Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding()) {
            Spacer(Modifier.height(8.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(width = 36.dp, height = 4.dp)
                        .clip(RoundedCornerShape(2.dp))
                        .background(Color(0x66FFFFFF))
                )
            }
            Spacer(Modifier.height(8.dp))
            Row(
                Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .background(Brush.verticalGradient(listOf(Color(0xFF3A3E44), Color(0xFF25282D), Color(0xFF1A1D21))))
                    .padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Personalize", color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                if (hasUpdate) {
                    Box(Modifier.size(8.dp).clip(CircleShape).background(Color(0xFFA6D84A)))
                    Spacer(Modifier.width(8.dp))
                }
                TextButton(onClick = onDismiss, contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp)) {
                    Text("Done", color = Color(0xFFA6D84A), fontSize = 14.sp)
                }
            }
            Box(Modifier.fillMaxWidth().height(2.dp).background(Color(0xFF7DBA2F)))

            Row(
                Modifier
                    .fillMaxWidth()
                    .height(44.dp)
                    .background(Color(0xFF1F2328)),
                verticalAlignment = Alignment.CenterVertically
            ) {
                tabs.forEachIndexed { i, name ->
                    val selected = tab == i
                    Box(
                        Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .background(if (selected) Color(0xFF2A2E34) else Color.Transparent)
                            .clickable { tab = i }
                            .padding(horizontal = 2.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                name,
                                color = if (selected) Color.White else Color(0xFFBFC6CF),
                                fontSize = 12.sp,
                                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                                maxLines = 1
                            )
                            if (name == "Updates" && hasUpdate) {
                                Spacer(Modifier.width(4.dp))
                                Box(Modifier.size(6.dp).clip(CircleShape).background(Color(0xFFA6D84A)))
                            }
                        }
                        if (selected) {
                            Box(
                                Modifier
                                    .align(Alignment.BottomCenter)
                                    .fillMaxWidth()
                                    .height(2.dp)
                                    .background(Color(0xFF7DBA2F))
                            )
                        }
                    }
                }
            }
            Box(Modifier.fillMaxWidth().height(1.dp).background(Color(0x33000000)))

            when (tab) {
                0 -> ScenesTab(scenes, onApplyScene, onSaveScene, onDeleteScene, onRenameScene)
                1 -> WallpaperTab(settings, onSetWallpaper, onPickSystemWallpaper, onSetWallpaperDim)
                2 -> WidgetsTab(onAddSenseWidget, onAddAndroidWidget, onAddAppToHome, onAddFolder, onAddAndroidShortcut, apps)
                3 -> SettingsTab(
                    settings = settings,
                    isDefaultHome = isDefaultHome,
                    hiddenComponentNames = hiddenComponentNames,
                    allApps = apps,
                    currentPage = currentPage,
                    onSetGrid = onSetGrid,
                    onToggleUnlockWeather = onToggleUnlockWeather,
                    onToggleClockRollback = onToggleClockRollback,
                    onToggleSquircle = onToggleSquircle,
                    onToggleHaptics = onToggleHaptics,
                    onToggleHomeLocked = onToggleHomeLocked,
                    onToggleSwipeUpDrawer = onToggleSwipeUpDrawer,
                    onToggleSwipeDownNotifications = onToggleSwipeDownNotifications,
                    onTogglePinchLeap = onTogglePinchLeap,
                    onToggleIconFrames = onToggleIconFrames,
                    onToggleShowIconLabels = onToggleShowIconLabels,
                    notificationAccessGranted = notificationAccessGranted,
                    onRequestNotificationAccess = onRequestNotificationAccess,
                    locationGranted = locationGranted,
                    contactsGranted = contactsGranted,
                    calendarGranted = calendarGranted,
                    locationPermanentlyDenied = locationPermanentlyDenied,
                    contactsPermanentlyDenied = contactsPermanentlyDenied,
                    calendarPermanentlyDenied = calendarPermanentlyDenied,
                    onRequestLocationPermission = onRequestLocationPermission,
                    onRequestContactsPermission = onRequestContactsPermission,
                    onRequestCalendarPermission = onRequestCalendarPermission,
                    onOpenAppSettings = onOpenAppSettings,
                    onRequestDefaultHome = onRequestDefaultHome,
                    onManualCity = onManualCity,
                    onUseDeviceLocation = onUseDeviceLocation,
                    onSetTempUnit = onSetTempUnit,
                    onUnhideApp = onUnhideApp,
                    onHideApp = onHideApp,
                    onSetDefaultHomePage = onSetDefaultHomePage,
                    onExportLayout = onExportLayout,
                    onImportLayout = onImportLayout
                )
                4 -> UpdatesTab(
                    settings = settings,
                    updateCheck = updateCheck,
                    updateChecking = updateChecking,
                    updateDownloadProgress = updateDownloadProgress,
                    updateStatus = updateStatus,
                    installedVersionName = installedVersionName,
                    installedVersionCode = installedVersionCode,
                    onToggleAutoUpdateCheck = onToggleAutoUpdateCheck,
                    onCheckForUpdates = onCheckForUpdates,
                    onDownloadAndInstallUpdate = onDownloadAndInstallUpdate
                )
            }
        }
    }
}
@Composable
private fun ScenesTab(
    scenes: List<SceneEntity>,
    onApply: (SceneEntity) -> Unit,
    onSave: (String) -> Unit,
    onDelete: (SceneEntity) -> Unit,
    onRename: (SceneEntity, String) -> Unit = { _, _ -> }
) {
    var newName by remember { mutableStateOf("") }
    var renameScene by remember { mutableStateOf<SceneEntity?>(null) }
    var renameText by remember { mutableStateOf("") }
    var deleteScene by remember { mutableStateOf<SceneEntity?>(null) }

    LazyColumn(Modifier.fillMaxSize().padding(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        item {
            Text("Scenes", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
            Text("Apply restores this scene's layout and wallpaper.", color = Color(0xFFBBBBBB), fontSize = 12.sp)
            Spacer(Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(
                    value = newName, onValueChange = { newName = it },
                    modifier = Modifier.weight(1f),
                    label = { Text("Save current as...") },
                    singleLine = true,
                    shape = RoundedCornerShape(10.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.White, unfocusedTextColor = Color.White,
                        focusedBorderColor = SenseColors.SenseGreen, unfocusedBorderColor = Color(0xFF666666),
                        focusedLabelColor = SenseColors.SenseGreen, unfocusedLabelColor = Color(0xFFAAAAAA)
                    )
                )
                Spacer(Modifier.width(8.dp))
                SenseActionButton(
                    label = "Save",
                    onClick = { if (newName.isNotBlank()) { onSave(newName.trim()); newName = "" } },
                    minHeight = 40.dp,
                    fontSize = 13.sp
                )
            }
        }
        items(scenes, key = { it.id }) { scene ->
            val active = scene.isActive
            val canDelete = scenes.size > 1 && !active
            Row(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(10.dp))
                    .background(Color(0xFF262A30))
                    .border(if (active) 2.dp else 1.dp, if (active) Color(0xFF7DBA2F) else Color(0x22FFFFFF), RoundedCornerShape(10.dp))
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(Modifier.size(34.dp).clip(RoundedCornerShape(8.dp)).background(sceneWallpaperColor(scene.wallpaperName)).border(1.dp, Color(0x55FFFFFF), RoundedCornerShape(8.dp)))
                Spacer(Modifier.width(10.dp))
                Column(Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(scene.name, color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                        if (active) {
                            Spacer(Modifier.width(8.dp))
                            Text("Active", color = Color.Black, fontSize = 9.sp, fontWeight = FontWeight.Bold, modifier = Modifier.clip(RoundedCornerShape(6.dp)).background(Color(0xFFA6D84A)).padding(horizontal = 6.dp, vertical = 2.dp))
                        }
                    }
                    Text(wallpaperDisplayName(scene.wallpaperName), color = Color(0xFFB8BDC0), fontSize = 11.sp)
                }
                Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    SenseTextAction(label = "Apply", color = Color(0xFFA6D84A), onClick = { onApply(scene) })
                    Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                        SenseTextAction(label = "Rename", color = Color(0xFFD8DDE3), onClick = { renameScene = scene; renameText = scene.name })
                        if (canDelete) {
                            SenseTextAction(label = "Delete", color = Color(0xFFFF8A80), onClick = { deleteScene = scene })
                        }
                    }
                }
            }
        }
        item { Spacer(Modifier.height(8.dp)) }
    }

    val rs = renameScene
    if (rs != null) {
        androidx.compose.ui.window.Dialog(onDismissRequest = { renameScene = null }) {
            Column(Modifier.clip(RoundedCornerShape(14.dp)).background(Color(0xFF2A2E34)).border(1.dp, Color(0x55FFFFFF), RoundedCornerShape(14.dp)).padding(16.dp)) {
                Text("Rename scene", color = Color.White, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(value = renameText, onValueChange = { renameText = it }, singleLine = true, colors = OutlinedTextFieldDefaults.colors(focusedTextColor = Color.White, unfocusedTextColor = Color.White, focusedBorderColor = SenseColors.SenseGreen, unfocusedBorderColor = Color(0xFF666666)))
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    TextButton(onClick = { renameScene = null }) { Text("Cancel", color = Color(0xFFCCCCCC)) }
                    TextButton(onClick = {
                        val n = renameText.trim()
                        if (n.isNotBlank()) onRename(rs, n)
                        renameScene = null
                    }) { Text("Save", color = SenseColors.SenseGreen) }
                }
            }
        }
    }

    val ds = deleteScene
    if (ds != null) {
        androidx.compose.ui.window.Dialog(onDismissRequest = { deleteScene = null }) {
            Column(Modifier.clip(RoundedCornerShape(14.dp)).background(Color(0xFF2A2E34)).border(1.dp, Color(0x55FFFFFF), RoundedCornerShape(14.dp)).padding(16.dp)) {
                Text("Delete scene?", color = Color.White, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(8.dp))
                Text("Delete \"${ds.name}\"? This cannot be undone.", color = Color(0xFFDDDDDD), fontSize = 13.sp)
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    TextButton(onClick = { deleteScene = null }) { Text("Cancel", color = Color(0xFFCCCCCC)) }
                    TextButton(onClick = {
                        if (scenes.size > 1 && !ds.isActive) onDelete(ds)
                        deleteScene = null
                    }) { Text("Delete", color = Color(0xFFFF8888)) }
                }
            }
        }
    }
}

@Composable
private fun WallpaperTab(
    settings: LauncherSettings,
    onSet: (String, String, String?) -> Unit,
    onPickSystem: () -> Unit,
    onSetWallpaperDim: (String) -> Unit
) {
    val options = listOf(
        Triple("procedural", "sense_night", "Sense Night"),
        Triple("procedural", "crimson_streaks", "Crimson Streaks"),
        Triple("procedural", "carbon_fiber", "Brushed Carbon"),
        Triple("procedural", "sense_grass", "Sense Grass")
    )
    val currentName = when {
        settings.wallpaperType == "system" -> "System wallpaper"
        else -> wallpaperDisplayName(settings.wallpaperName)
    }
    LazyColumn(Modifier.fillMaxSize().padding(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        item {
            Text("Wallpaper", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
            Text("Current: $currentName", color = Color(0xFFBBBBBB), fontSize = 12.sp)
            Text("Tap a wallpaper to apply it.", color = Color(0xFF999999), fontSize = 11.sp)
        }
        items(options) { (type, name, label) ->
            val selected = settings.wallpaperType == type && settings.wallpaperName == name
            Row(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(10.dp))
                    .background(Color(0xFF262A30))
                    .border(if (selected) 2.dp else 1.dp, if (selected) Color(0xFF7DBA2F) else Color(0x22FFFFFF), RoundedCornerShape(10.dp))
                    .clickable { onSet(type, name, null) }
                    .padding(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(Modifier.size(44.dp).clip(RoundedCornerShape(8.dp)).border(1.dp, Color(0x44FFFFFF), RoundedCornerShape(8.dp))) {
                    ProceduralWallpaper(name = name, modifier = Modifier.fillMaxSize())
                }
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text(label, color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                    Text(if (selected) "Selected" else "Tap to apply", color = if (selected) Color(0xFFB8BDC0) else Color(0xFFAAAAAA), fontSize = 11.sp)
                }
                if (selected) {
                    Box(Modifier.size(10.dp).clip(CircleShape).background(Color(0xFFA6D84A)))
                }
            }
        }
        item {
            val selected = settings.wallpaperType == "system"
            val systemUri = settings.wallpaperUri?.takeIf { it.isNotBlank() }
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    Modifier.fillMaxWidth().clip(RoundedCornerShape(10.dp))
                        .background(Color(0xFF262A30))
                        .border(if (selected) 2.dp else 1.dp, if (selected) Color(0xFF7DBA2F) else Color(0x22FFFFFF), RoundedCornerShape(10.dp))
                        .clickable { onPickSystem() }
                        .padding(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        Modifier.size(44.dp).clip(RoundedCornerShape(8.dp))
                            .background(Color(0xFF3A3F46))
                            .border(1.dp, Color(0x44FFFFFF), RoundedCornerShape(8.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        if (systemUri != null) {
                            val parsedUri = remember(systemUri) { runCatching { Uri.parse(systemUri) }.getOrNull() }
                            if (parsedUri != null) {
                                AsyncImage(
                                    model = parsedUri,
                                    contentDescription = "System wallpaper preview",
                                    modifier = Modifier.fillMaxSize(),
                                    contentScale = ContentScale.Crop
                                )
                            } else {
                                Text("S", color = Color(0xFFB8BDC0), fontSize = 14.sp, fontWeight = FontWeight.Bold)
                            }
                        } else {
                            Text("S", color = Color(0xFFB8BDC0), fontSize = 14.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text("System wallpaper", color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                        Text(if (selected) "Current gallery wallpaper" else "Gallery image", color = Color(0xFFB8BDC0), fontSize = 11.sp)
                    }
                    if (selected) {
                        Box(Modifier.size(10.dp).clip(CircleShape).background(Color(0xFFA6D84A)))
                    }
                }
                SenseSecondaryButton(
                    label = "Choose from gallery",
                    onClick = onPickSystem,
                    modifier = Modifier.padding(start = 2.dp),
                    fillMaxWidth = false,
                    fontSize = 13.sp
                )
            }
        }
        item { SectionLabel("Wallpaper dim") }
        item {
            Text("Darken the wallpaper to improve home screen readability.", color = Color(0xFFBBBBBB), fontSize = 12.sp)
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                listOf("off" to "Off", "low" to "Low", "medium" to "Medium", "high" to "High").forEach { (value, label) ->
                    val selected = settings.wallpaperDim == value
                    OutlinedButton(
                        onClick = { onSetWallpaperDim(value) },
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = if (selected) SenseColors.SenseGreenDark else Color.Transparent
                        ),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(label, color = Color.White, fontSize = 12.sp, maxLines = 1)
                    }
                }
            }
        }
    }
}

@Composable
private fun WidgetsTab(
    onAddSense: (String, Int, Int) -> Unit,
    onAddAndroid: () -> Unit,
    onAddApp: (AppEntry) -> Unit,
    onAddFolder: (String) -> Unit,
    onAddAndroidShortcut: () -> Unit,
    apps: List<AppEntry>
) {
    var showApps by remember { mutableStateOf(false) }
    LazyColumn(Modifier.fillMaxSize().padding(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        item { Text("Add to Home", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp) }
        item { SectionLabel("Sense widgets") }
        item { SenseWidgetCard("Sense Clock & Weather", "Flip clock with local weather", "4x2", "🕒", Color(0xFF2E5D3A)) { onAddSense("clock_weather", 4, 2) } }
        item { SenseWidgetCard("Analog Clock", "Sense-style analog dial clock", "2x2", "O", Color(0xFF2A4A3A)) { onAddSense("analog_clock", 2, 2) } }
        item { SenseWidgetCard("Flip Clock + Headlines", "Clock with weather and news ticker", "4x2", "📰", Color(0xFF3A4A5D)) { onAddSense("headlines", 4, 2) } }
        item { SenseWidgetCard("Analog Photo Stack", "Polaroid-style photo frame", "2x2", "🖼", Color(0xFF5A4632)) { onAddSense("photo_stack", 2, 2) } }
        item { SenseWidgetCard("Sense Music Controller", "Album art and media controls", "4x1", "🎵", Color(0xFF3E345A)) { onAddSense("music_controller", 4, 1) } }
        item { SenseWidgetCard("Quick Settings", "Wi-Fi, BT, flashlight, brightness", "4x1", "⚙", Color(0xFF2F4A4A)) { onAddSense("quick_settings", 4, 1) } }
        item { SenseWidgetCard("People", "Favorite contacts and quick actions", "4x2", "👤", Color(0xFF4A3A2F)) { onAddSense("people", 4, 2) } }
        item { SenseWidgetCard("Bookmarks", "Quick links and browser shortcuts", "4x2", "🔖", Color(0xFF4A2F3A)) { onAddSense("bookmarks", 4, 2) } }
        item { SenseWidgetCard("Agenda", "Upcoming calendar events by day", "4x2", "A", Color(0xFF2F4A3A)) { onAddSense("agenda", 4, 2) } }
        item { SenseWidgetCard("Search", "Phone and web search bar", "4x1", "S", Color(0xFF3A3F46)) { onAddSense("search", 4, 1) } }
        item { SectionLabel("Android widgets") }
        item {
            Row(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(8.dp)).background(Color(0xFF262A30)).border(1.dp, Color(0x22FFFFFF), RoundedCornerShape(8.dp)).padding(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(Modifier.size(44.dp).clip(RoundedCornerShape(10.dp)).background(Color(0xFF3A3F46)), contentAlignment = Alignment.Center) {
                    Text("⬢", color = Color(0xFFDDDDDD), fontSize = 20.sp)
                }
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text("System widgets", color = Color.White, fontWeight = FontWeight.SemiBold)
                    Text("Choose from installed Android widgets", color = Color(0xFFAAAAAA), fontSize = 11.sp)
                }
                SenseSecondaryButton(label = "Pick", onClick = onAddAndroid, fillMaxWidth = false)
            }
        }
        item { SectionLabel("Shortcuts & folders") }
        item {
            var folderName by remember { mutableStateOf("New folder") }
            Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(8.dp)).background(Color(0xFF262A30)).border(1.dp, Color(0x22FFFFFF), RoundedCornerShape(8.dp)).padding(12.dp)) {
                Text("Folder", color = Color.White, fontWeight = FontWeight.SemiBold)
                Text("Create an empty folder and place it on home", color = Color(0xFFAAAAAA), fontSize = 11.sp)
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(value = folderName, onValueChange = { folderName = it }, singleLine = true, label = { Text("Folder name") })
                Spacer(Modifier.height(8.dp))
                SenseActionButton(label = "Add folder", onClick = { onAddFolder(folderName.ifBlank { "Folder" }) })
            }
        }
        item {
            Row(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(8.dp)).background(Color(0xFF262A30)).border(1.dp, Color(0x22FFFFFF), RoundedCornerShape(8.dp)).padding(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(Modifier.size(44.dp).clip(RoundedCornerShape(10.dp)).background(Color(0xFF3A3F46)), contentAlignment = Alignment.Center) {
                    Text("↗", color = Color(0xFFDDDDDD), fontSize = 20.sp)
                }
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text("Android shortcut", color = Color.White, fontWeight = FontWeight.SemiBold)
                    Text("Add a supported app shortcut", color = Color(0xFFAAAAAA), fontSize = 11.sp)
                }
                SenseSecondaryButton(label = "Pick", onClick = onAddAndroidShortcut, fillMaxWidth = false)
            }
        }
        item { SectionLabel("App Shortcuts") }
        item {
            SenseSecondaryButton(
                label = if (showApps) "Hide apps" else "Add app shortcut to current page",
                onClick = { showApps = !showApps }
            )
        }
        if (showApps) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    apps.take(60).forEach { app ->
                        Row(
                            Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .background(Color(0xFF262A30))
                                .border(1.dp, Color(0x22FFFFFF), RoundedCornerShape(8.dp))
                                .clickable { onAddApp(app) }
                                .defaultMinSize(minHeight = 44.dp)
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(app.label, color = Color.White, fontSize = 14.sp, modifier = Modifier.weight(1f))
                            Text("Add", color = Color(0xFFA6D84A), fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SenseWidgetCard(title: String, subtitle: String, sizeHint: String, preview: String, previewColor: Color, onAdd: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(10.dp)).background(Color(0xFF262A30)).border(1.dp, Color(0x22FFFFFF), RoundedCornerShape(10.dp)).padding(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            Modifier.size(52.dp).clip(RoundedCornerShape(10.dp)).background(previewColor).border(1.dp, Color(0x33FFFFFF), RoundedCornerShape(10.dp)),
            contentAlignment = Alignment.Center
        ) {
            Text(preview, fontSize = 22.sp)
        }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(title, color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
            Text(subtitle, color = Color(0xFFB8BDC0), fontSize = 11.sp)
            Spacer(Modifier.height(4.dp))
            Box(Modifier.clip(RoundedCornerShape(6.dp)).background(Color(0xFF1E2126)).padding(horizontal = 8.dp, vertical = 2.dp)) {
                Text(sizeHint, color = SenseColors.SenseGreen, fontSize = 10.sp, fontWeight = FontWeight.Bold)
            }
        }
        Spacer(Modifier.width(8.dp))
        SenseActionButton(label = "Add", onClick = onAdd)
    }
}

@Composable
private fun SenseTextAction(
    label: String,
    color: Color,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .defaultMinSize(minHeight = 44.dp)
            .clip(RoundedCornerShape(6.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(label, color = color, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
private fun SenseActionButton(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    minHeight: Dp = 34.dp,
    fillMaxWidth: Boolean = false,
    fontSize: androidx.compose.ui.unit.TextUnit = 12.sp
) {
    Box(
        modifier = modifier
            .then(if (fillMaxWidth) Modifier.fillMaxWidth() else Modifier)
            .defaultMinSize(minHeight = minHeight)
            .clip(RoundedCornerShape(8.dp))
            .background(Color(0xFF3A3F46))
            .border(1.dp, Color(0xFF7DBA2F), RoundedCornerShape(8.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(label, color = Color(0xFFA6D84A), fontSize = fontSize, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
private fun SenseSecondaryButton(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    fillMaxWidth: Boolean = true,
    fontSize: androidx.compose.ui.unit.TextUnit = 14.sp
) {
    Box(
        modifier = modifier
            .then(if (fillMaxWidth) Modifier.fillMaxWidth() else Modifier)
            .defaultMinSize(minHeight = 44.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(Color(0xFF2F343A))
            .border(1.dp, Color(0x44FFFFFF), RoundedCornerShape(8.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(label, color = Color.White, fontSize = fontSize, fontWeight = FontWeight.Medium)
    }
}

@Composable
private fun SectionLabel(text: String) {
    Text(text, color = Color(0xFFA6D84A), fontWeight = FontWeight.SemiBold, fontSize = 12.sp, modifier = Modifier.padding(top = 6.dp))
}

@Composable
private fun PermissionStatusRow(
    name: String,
    description: String,
    granted: Boolean,
    permanentlyDenied: Boolean,
    onGrant: () -> Unit,
    onOpenSettings: () -> Unit,
    specialAccess: Boolean = false,
    available: Boolean = true
) {
    val statusText = when {
        !available -> "Not available"
        granted -> "Granted"
        else -> "Not granted"
    }
    val statusColor = when {
        !available -> Color(0xFFAAAAAA)
        granted -> SenseColors.SenseGreen
        else -> Color(0xFFFFB74D)
    }
    val actionLabel = when {
        specialAccess -> if (granted) "Manage" else "Enable"
        granted || permanentlyDenied -> "Open settings"
        else -> "Grant"
    }
    val action: () -> Unit = when {
        specialAccess -> onOpenSettings
        granted || permanentlyDenied -> onOpenSettings
        else -> onGrant
    }

    Row(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(Color(0xFF262A30))
            .border(1.dp, Color(0x22FFFFFF), RoundedCornerShape(8.dp))
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(Modifier.weight(1f).padding(end = 10.dp)) {
            Text(name, color = Color.White, fontWeight = FontWeight.SemiBold)
            Text(description, color = Color(0xFFBBBBBB), fontSize = 11.sp, lineHeight = 14.sp)
            Spacer(Modifier.height(4.dp))
            Text(statusText, color = statusColor, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
        }
        OutlinedButton(
            onClick = action,
            colors = ButtonDefaults.outlinedButtonColors(
                containerColor = if (granted) Color.Transparent else SenseColors.SenseGreenDark
            ),
            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
        ) {
            Text(actionLabel, color = Color.White, fontSize = 12.sp)
        }
    }
}

@Composable
private fun SettingsTab(
    settings: LauncherSettings,
    isDefaultHome: Boolean,
    hiddenComponentNames: List<String>,
    allApps: List<AppEntry>,
    currentPage: Int,
    onSetGrid: (Int, Int) -> Unit,
    onToggleUnlockWeather: () -> Unit,
    onToggleClockRollback: () -> Unit,
    onToggleSquircle: () -> Unit,
    onToggleHaptics: () -> Unit,
    onToggleHomeLocked: () -> Unit,
    onToggleSwipeUpDrawer: () -> Unit,
    onToggleSwipeDownNotifications: () -> Unit,
    onTogglePinchLeap: () -> Unit,
    onToggleIconFrames: () -> Unit,
    onToggleShowIconLabels: () -> Unit,
    notificationAccessGranted: Boolean,
    onRequestNotificationAccess: () -> Unit,
    locationGranted: Boolean,
    contactsGranted: Boolean,
    calendarGranted: Boolean,
    locationPermanentlyDenied: Boolean,
    contactsPermanentlyDenied: Boolean,
    calendarPermanentlyDenied: Boolean,
    onRequestLocationPermission: () -> Unit,
    onRequestContactsPermission: () -> Unit,
    onRequestCalendarPermission: () -> Unit,
    onOpenAppSettings: () -> Unit,
    onRequestDefaultHome: () -> Unit,
    onManualCity: (String) -> Unit,
    onUseDeviceLocation: () -> Unit,
    onSetTempUnit: (String) -> Unit,
    onUnhideApp: (String) -> Unit,
    onHideApp: (String) -> Unit,
    onSetDefaultHomePage: (Int) -> Unit,
    onExportLayout: () -> Unit,
    onImportLayout: () -> Unit
) {
    var city by remember(settings.manualCity) { mutableStateOf(settings.manualCity) }
    LazyColumn(Modifier.fillMaxSize().padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        item { Text("Settings", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp) }
        item {
            Row(
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color(0xFF262A30))
                    .border(1.dp, Color(0x22FFFFFF), RoundedCornerShape(10.dp))
                    .clickable(onClick = onRequestDefaultHome)
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(Modifier.weight(1f)) {
                    Text("Default Home App", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                    Text(
                        text = if (isDefaultHome) "Active" else "Not Set - Tap to Set",
                        color = if (isDefaultHome) Color(0xFFA6D84A) else Color(0xFFFFB74D),
                        fontSize = 12.sp
                    )
                }
                if (isDefaultHome) {
                    Text(
                        text = "\u2713",
                        color = Color(0xFFA6D84A),
                        fontSize = 16.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                } else {
                    Box(
                        modifier = Modifier
                            .heightIn(min = 32.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color(0xFF3A3F46))
                            .border(1.dp, Color(0xFF7DBA2F), RoundedCornerShape(8.dp))
                            .padding(horizontal = 12.dp, vertical = 6.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("Set", color = Color(0xFFA6D84A), fontSize = 12.sp)
                    }
                }
            }
        }
        item { SectionLabel("Default home panel") }
        item {
            val safeHome = settings.defaultHomePage.coerceIn(0, 6)
            Row(
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color(0xFF262A30))
                    .border(1.dp, Color(0x22FFFFFF), RoundedCornerShape(10.dp))
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(Modifier.weight(1f)) {
                    Text("Home panel", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                    Text(
                        text = "Home: Page ${safeHome + 1} \u2022 Viewing: Page ${currentPage + 1}",
                        color = Color(0xFFC2C8D0),
                        fontSize = 12.sp
                    )
                }
                Box(
                    modifier = Modifier
                        .heightIn(min = 32.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color(0xFF3A3F46))
                        .border(1.dp, Color(0xFF7DBA2F), RoundedCornerShape(8.dp))
                        .clickable(onClick = { onSetDefaultHomePage(currentPage) })
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text("Set current", color = Color(0xFFA6D84A), fontSize = 12.sp)
                }
            }
        }
        item { SectionLabel("Permissions & access") }
        item {
            PermissionStatusRow(
                name = "Location",
                description = "Used for local weather and location display.",
                granted = locationGranted,
                permanentlyDenied = locationPermanentlyDenied,
                onGrant = onRequestLocationPermission,
                onOpenSettings = onOpenAppSettings
            )
        }
        item {
            PermissionStatusRow(
                name = "Contacts",
                description = "Used for contact shortcuts and suggestions.",
                granted = contactsGranted,
                permanentlyDenied = contactsPermanentlyDenied,
                onGrant = onRequestContactsPermission,
                onOpenSettings = onOpenAppSettings
            )
        }
        item {
            PermissionStatusRow(
                name = "Calendar",
                description = "Used for agenda and calendar widgets.",
                granted = calendarGranted,
                permanentlyDenied = calendarPermanentlyDenied,
                onGrant = onRequestCalendarPermission,
                onOpenSettings = onOpenAppSettings
            )
        }
        item {
            PermissionStatusRow(
                name = "Notification access",
                description = "Used for unread badge counts and media controls.",
                granted = notificationAccessGranted,
                permanentlyDenied = false,
                onGrant = onRequestNotificationAccess,
                onOpenSettings = onRequestNotificationAccess,
                specialAccess = true
            )
        }
        item { ToggleRow("Unlock weather animation", settings.unlockWeather, onToggleUnlockWeather) }
        item { ToggleRow("Clock rollback on unlock", settings.clockRollback, onToggleClockRollback) }
        item { ToggleRow("Squircle icons", settings.iconSquircle, onToggleSquircle) }
        item { ToggleRow("Classic Icon Frames", settings.iconFrames, onToggleIconFrames) }
        item { ToggleRow("Show icon labels", settings.showIconLabels, onToggleShowIconLabels) }
        item { ToggleRow("Haptic feedback", settings.haptics, onToggleHaptics) }
        item { ToggleRow("Lock home screen", settings.homeLocked, onToggleHomeLocked) }
        item { SectionLabel("Notification badges") }
        item {
            Row(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(8.dp)).background(Color(0xFF262A30)).border(1.dp, Color(0x22FFFFFF), RoundedCornerShape(8.dp)).clickable(onClick = onRequestNotificationAccess).padding(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(Modifier.weight(1f)) {
                    Text("Notification access", color = Color.White, fontWeight = FontWeight.SemiBold)
                    Text(
                        if (notificationAccessGranted) "Granted - unread badges can update" else "Not granted - tap to enable unread badges",
                        color = if (notificationAccessGranted) SenseColors.SenseGreen else Color(0xFFFFB74D),
                        fontSize = 12.sp
                    )
                }
                Text(if (notificationAccessGranted) "\u2713" else "Enable", color = if (notificationAccessGranted) SenseColors.SenseGreen else Color.White)
            }
        }
        item { SectionLabel("Gestures") }
        item { ToggleRow("Swipe up to open app drawer", settings.gestureSwipeUpDrawer, onToggleSwipeUpDrawer) }
        item { ToggleRow("Swipe down for notifications", settings.gestureSwipeDownNotifications, onToggleSwipeDownNotifications) }
        item { ToggleRow("Pinch for Leap view", settings.gesturePinchLeap, onTogglePinchLeap) }
        item { SectionLabel("Grid size") }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(4 to 5, 4 to 6, 5 to 5).forEach { (c, r) ->
                    val selected = settings.gridCols == c && settings.gridRows == r
                    Box(
                        modifier = Modifier
                            .heightIn(min = 40.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (selected) Color(0xFF3A3F46) else Color(0xFF2A2E34))
                            .border(1.dp, if (selected) Color(0xFF7DBA2F) else Color(0x44FFFFFF), RoundedCornerShape(8.dp))
                            .clickable { onSetGrid(c, r) }
                            .padding(horizontal = 16.dp, vertical = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "${c}x${r}",
                            color = if (selected) Color(0xFFA6D84A) else Color.White,
                            fontSize = 14.sp,
                            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal
                        )
                    }
                }
            }
        }
        item { SectionLabel("Temperature unit") }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("F" to "Fahrenheit", "C" to "Celsius").forEach { (unit, label) ->
                    val selected = settings.tempUnit == unit
                    OutlinedButton(
                        onClick = { onSetTempUnit(unit) },
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = if (selected) SenseColors.SenseGreenDark else Color.Transparent
                        )
                    ) {
                        Text("$label ($unit)", color = Color.White)
                    }
                }
            }
        }
        item { SectionLabel("Weather location") }
        item {
            OutlinedTextField(
                value = city, onValueChange = { city = it },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Manual city") },
                singleLine = true,
                shape = RoundedCornerShape(10.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = Color.White, unfocusedTextColor = Color.White,
                    focusedBorderColor = SenseColors.SenseGreen, unfocusedBorderColor = Color(0xFF666666),
                    focusedLabelColor = SenseColors.SenseGreen, unfocusedLabelColor = Color(0xFFAAAAAA)
                )
            )
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Box(
                    modifier = Modifier
                        .heightIn(min = 44.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color(0xFF3A3F46))
                        .border(1.dp, Color(0xFF7DBA2F), RoundedCornerShape(8.dp))
                        .clickable { if (city.isNotBlank()) onManualCity(city.trim()) }
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text("Use city", color = Color(0xFFA6D84A), fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                }
                Box(
                    modifier = Modifier
                        .heightIn(min = 44.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color(0xFF2F343A))
                        .border(1.dp, Color(0x44FFFFFF), RoundedCornerShape(8.dp))
                        .clickable(onClick = onUseDeviceLocation)
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text("Use device location", color = Color.White, fontSize = 14.sp)
                }
            }
        }
        item { SectionLabel("Backup & restore") }
        item {
            Text("Export or import home layout, scenes, dock, and key settings as JSON.", color = Color(0xFFBBBBBB), fontSize = 12.sp)
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = onExportLayout, colors = ButtonDefaults.buttonColors(containerColor = SenseColors.SenseGreenDark)) { Text("Export layout") }
                OutlinedButton(onClick = onImportLayout) { Text("Import layout", color = Color.White) }
            }
        }
        item { SectionLabel("Hidden apps") }
        item {
            Text(
                "Select apps to hide from the app drawer. Tap to toggle.",
                color = Color(0xFFBBBBBB), fontSize = 12.sp
            )
        }
        items(allApps.take(80), key = { "hide_${it.componentName}" }) { appEntry ->
            val isHidden = appEntry.componentName in hiddenComponentNames
            Row(
                Modifier
                    .fillMaxWidth()
                    .heightIn(min = 44.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color(0xFF262A30))
                    .border(1.dp, Color(0x22FFFFFF), RoundedCornerShape(10.dp))
                    .clickable { if (isHidden) onUnhideApp(appEntry.componentName) else onHideApp(appEntry.componentName) }
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(appEntry.label, color = Color.White, modifier = Modifier.weight(1f), fontSize = 14.sp)
                Text(
                    text = if (isHidden) "Hidden" else "Visible",
                    color = if (isHidden) Color(0xFFFFB74D) else Color(0xFFA6D84A),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    textAlign = TextAlign.End
                )
            }
        }
    }
}

@Composable
private fun ToggleRow(label: String, value: Boolean, onToggle: () -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .heightIn(min = 52.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(Color(0xFF262A30))
            .border(1.dp, Color(0x22FFFFFF), RoundedCornerShape(10.dp))
            .clickable(onClick = onToggle)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            color = Color(0xFFF0F2F5),
            fontSize = 14.sp,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.weight(1f)
        )
        Switch(
            checked = value,
            onCheckedChange = { onToggle() },
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color(0xFFF2F2F2),
                checkedTrackColor = Color(0xFF7DBA2F),
                uncheckedThumbColor = Color(0xFFD0D4DA),
                uncheckedTrackColor = Color(0xFF4A4F57),
                uncheckedBorderColor = Color(0xFF777D86),
                checkedBorderColor = Color.Transparent
            )
        )
    }
}


@Composable
private fun UpdatesTab(
    settings: LauncherSettings,
    updateCheck: UpdateCheckResult?,
    updateChecking: Boolean,
    updateDownloadProgress: Int,
    updateStatus: String,
    installedVersionName: String,
    installedVersionCode: Int,
    onToggleAutoUpdateCheck: () -> Unit,
    onCheckForUpdates: () -> Unit,
    onDownloadAndInstallUpdate: () -> Unit,
) {
    val hasUpdate = updateCheck?.updateAvailable == true
    val manifest = updateCheck?.manifest
    val lastChecked = if (settings.updateLastCheck > 0L) {
        SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault()).format(Date(settings.updateLastCheck))
    } else "Never"

    Column(
        Modifier.fillMaxSize().padding(12.dp).verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text("Software Update", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
        Text("Check GitHub for the latest AI Sense Launcher release.", color = Color(0xFFBBBBBB), fontSize = 12.sp)

        Box(
            Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .background(Color(0xFF262A30))
                .border(1.dp, Color(0x22FFFFFF), RoundedCornerShape(10.dp))
                .padding(12.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("Installed version", color = Color(0xFFAAAAAA), fontSize = 11.sp)
                Text("v$installedVersionName (code $installedVersionCode)", color = Color.White, fontWeight = FontWeight.SemiBold)
                Text("Last checked: $lastChecked", color = Color(0xFFAAAAAA), fontSize = 11.sp)
                val statusText = when {
                    updateChecking -> "Checking for updates..."
                    hasUpdate -> "Update available: v${manifest?.versionName} (code ${manifest?.versionCode})"
                    updateCheck?.isUpToDate == true -> "You're up to date."
                    updateStatus.isNotBlank() -> updateStatus
                    else -> "Not checked yet."
                }
                Text(statusText, color = if (hasUpdate) SenseColors.SenseGreen else Color(0xFFDDDDDD), fontSize = 12.sp)
            }
        }

        ToggleRow("Auto-check for updates (every 24h)", settings.autoUpdateCheck, onToggleAutoUpdateCheck)

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            val checkEnabled = !updateChecking
            Box(
                modifier = Modifier
                    .heightIn(min = 44.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(Color(0xFF3A3F46))
                    .border(1.dp, if (checkEnabled) Color(0xFF7DBA2F) else Color(0xFF666666), RoundedCornerShape(8.dp))
                    .then(if (checkEnabled) Modifier.clickable(onClick = onCheckForUpdates) else Modifier)
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = if (updateChecking) "Checking..." else "Check now",
                    color = if (checkEnabled) Color(0xFFA6D84A) else Color(0xFF666666),
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
            if (hasUpdate) {
                val downloadEnabled = updateDownloadProgress < 0 || updateDownloadProgress >= 100
                Box(
                    modifier = Modifier
                        .heightIn(min = 44.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color(0xFF2F3A2A))
                        .border(1.dp, if (downloadEnabled) Color(0xFF7DBA2F) else Color(0xFF666666), RoundedCornerShape(8.dp))
                        .then(if (downloadEnabled) Modifier.clickable(onClick = onDownloadAndInstallUpdate) else Modifier)
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (updateDownloadProgress in 0..99) "Downloading $updateDownloadProgress%" else "Download & install",
                        color = if (downloadEnabled) Color(0xFFCFE8A8) else Color(0xFF666666),
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }

        if (updateDownloadProgress in 0..99) {
            LinearProgressIndicator(
                progress = { updateDownloadProgress / 100f },
                modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(3.dp)),
                color = Color(0xFF7DBA2F),
                trackColor = Color(0xFF3A3F46)
            )
            Text(
                text = "$updateDownloadProgress%",
                color = Color(0xFFCCCCCC),
                fontSize = 12.sp
            )
        }

        if (updateStatus.isNotBlank() && !updateChecking) {
            Text(updateStatus, color = Color(0xFFCCCCCC), fontSize = 12.sp)
        }

        if (manifest != null && hasUpdate) {
            SectionLabel("What's new")
            Box(
                Modifier
                    .fillMaxWidth()
                    .heightIn(min = 80.dp, max = 220.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color(0xFF262A30))
                    .border(1.dp, Color(0x22FFFFFF), RoundedCornerShape(10.dp))
                    .padding(12.dp)
            ) {
                Text(
                    text = buildString {
                        if (manifest.publishedAt.isNotBlank()) append("Published: ${manifest.publishedAt}\n\n")
                        append(manifest.notes.ifBlank { "No release notes provided." })
                    },
                    color = Color(0xFFE6E6E6),
                    fontSize = 12.sp,
                    modifier = Modifier.verticalScroll(rememberScrollState())
                )
            }
            Text(
                "Download source: ${manifest.apkUrl}",
                color = Color(0xFF888888),
                fontSize = 10.sp
            )
        }

        Text(
            "Updates install from the official AI Sense Launcher GitHub release APK. Android may ask you to allow installs from this app.",
            color = Color(0xFF999999),
            fontSize = 11.sp
        )
    }
}





private fun sceneWallpaperColor(name: String): Color = when (name) {
    "sense_night" -> Color(0xFF243447)
    "crimson_streaks" -> Color(0xFF8A1F2D)
    "carbon_fiber" -> Color(0xFF2B2F35)
    "sense_grass" -> Color(0xFF4E8A3A)
    else -> Color(0xFF555A62)
}

private fun wallpaperDisplayName(name: String): String = when (name) {
    "sense_night" -> "Sense Night"
    "crimson_streaks" -> "Crimson Streaks"
    "sense_grass" -> "Sense Grass"
    "carbon_fiber" -> "Brushed Carbon"
    else -> name.replace('_', ' ').split(' ').joinToString(" ") { it.replaceFirstChar { c -> if (c.isLowerCase()) c.titlecase() else c.toString() } }
}


