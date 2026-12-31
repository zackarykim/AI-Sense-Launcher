package com.htc.launcher.ui.personalize

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.htc.launcher.data.persistence.LauncherSettings
import com.htc.launcher.data.persistence.SceneEntity
import com.htc.launcher.ui.drawer.AppEntry
import com.htc.launcher.ui.theme.SenseColors

@Composable
fun PersonalizeSheet(
    settings: LauncherSettings,
    scenes: List<SceneEntity>,
    apps: List<AppEntry>,
    onDismiss: () -> Unit,
    onApplyScene: (SceneEntity) -> Unit,
    onSaveScene: (String) -> Unit,
    onDeleteScene: (SceneEntity) -> Unit,
    onSetWallpaper: (type: String, name: String, uri: String?) -> Unit,
    onPickSystemWallpaper: () -> Unit,
    onAddAppToHome: (AppEntry) -> Unit,
    onAddSenseWidget: (type: String, spanX: Int, spanY: Int) -> Unit,
    onAddAndroidWidget: () -> Unit,
    onSetGrid: (cols: Int, rows: Int) -> Unit,
    onToggleUnlockWeather: () -> Unit,
    onToggleClockRollback: () -> Unit,
    onToggleSquircle: () -> Unit,
    onToggleHaptics: () -> Unit,
    onManualCity: (String) -> Unit,
    onUseDeviceLocation: () -> Unit
) {
    var tab by remember { mutableIntStateOf(0) }
    val tabs = listOf("Scenes", "Wallpaper", "Widgets", "Settings")

    Box(
        Modifier
            .fillMaxSize()
            .background(Color(0xAA000000))
            .clickable(onClick = onDismiss),
        contentAlignment = Alignment.BottomCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.86f)
                .clip(RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp))
                .background(Color(0xFF1A1D21))
                .clickable(enabled = false) {}
        ) {
            // Header
            Row(
                Modifier
                    .fillMaxWidth()
                    .background(Brush.verticalGradient(listOf(Color(0xFF3A3E44), Color(0xFF25282D))))
                    .padding(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Personalize", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                TextButton(onClick = onDismiss) { Text("Done", color = SenseColors.HtcGreen) }
            }

            // Tabs
            Row(Modifier.fillMaxWidth().background(Color(0xFF23272C)).padding(6.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                tabs.forEachIndexed { i, name ->
                    val selected = tab == i
                    Box(
                        Modifier.weight(1f).clip(RoundedCornerShape(8.dp))
                            .background(if (selected) SenseColors.HtcGreenDark else Color(0xFF3A3F46))
                            .clickable { tab = i }
                            .padding(vertical = 8.dp),
                        contentAlignment = Alignment.Center
                    ) { Text(name, color = Color.White, fontSize = 12.sp, fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal) }
                }
            }

            when (tab) {
                0 -> ScenesTab(scenes, onApplyScene, onSaveScene, onDeleteScene)
                1 -> WallpaperTab(settings, onSetWallpaper, onPickSystemWallpaper)
                2 -> WidgetsTab(onAddSenseWidget, onAddAndroidWidget, onAddAppToHome, apps)
                3 -> SettingsTab(settings, onSetGrid, onToggleUnlockWeather, onToggleClockRollback, onToggleSquircle, onToggleHaptics, onManualCity, onUseDeviceLocation)
            }
        }
    }
}

@Composable
private fun ScenesTab(
    scenes: List<SceneEntity>,
    onApply: (SceneEntity) -> Unit,
    onSave: (String) -> Unit,
    onDelete: (SceneEntity) -> Unit
) {
    var newName by remember { mutableStateOf("") }
    LazyColumn(Modifier.fillMaxSize().padding(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        item {
            Text("Scenes", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
            Text("Apply a scene to restore its layout and wallpaper.", color = Color(0xFFBBBBBB), fontSize = 12.sp)
            Spacer(Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(
                    value = newName, onValueChange = { newName = it },
                    modifier = Modifier.weight(1f),
                    label = { Text("Save current as...") },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.White, unfocusedTextColor = Color.White,
                        focusedBorderColor = SenseColors.HtcGreen, unfocusedBorderColor = Color(0xFF666666),
                        focusedLabelColor = SenseColors.HtcGreen, unfocusedLabelColor = Color(0xFFAAAAAA)
                    )
                )
                Spacer(Modifier.width(8.dp))
                Button(onClick = { if (newName.isNotBlank()) { onSave(newName.trim()); newName = "" } },
                    colors = ButtonDefaults.buttonColors(containerColor = SenseColors.HtcGreenDark)) {
                    Text("Save")
                }
            }
        }
        items(scenes, key = { it.id }) { scene ->
            Row(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(10.dp))
                    .background(Color(0xFF2A2E34))
                    .border(if (scene.isActive) 2.dp else 0.dp, if (scene.isActive) SenseColors.HtcGreen else Color.Transparent, RoundedCornerShape(10.dp))
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(Modifier.weight(1f)) {
                    Text(scene.name, color = Color.White, fontWeight = FontWeight.SemiBold)
                    Text(if (scene.isActive) "Active • ${scene.wallpaperName}" else scene.wallpaperName, color = Color(0xFFAAAAAA), fontSize = 11.sp)
                }
                TextButton(onClick = { onApply(scene) }) { Text("Apply", color = SenseColors.HtcGreen) }
                if (!scene.isActive && scene.id !in setOf("scene_classic","scene_work","scene_clean")) {
                    TextButton(onClick = { onDelete(scene) }) { Text("Delete", color = Color(0xFFFF8888)) }
                }
            }
        }
    }
}

@Composable
private fun WallpaperTab(settings: LauncherSettings, onSet: (String, String, String?) -> Unit, onPickSystem: () -> Unit) {
    val options = listOf(
        Triple("procedural", "htc_streaks", "HTC Streaks"),
        Triple("procedural", "carbon_fiber", "Carbon Fiber"),
        Triple("procedural", "sense_grass", "Sense Grass")
    )
    LazyColumn(Modifier.fillMaxSize().padding(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        item { Text("Wallpaper", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp) }
        items(options) { (type, name, label) ->
            val selected = settings.wallpaperType == type && settings.wallpaperName == name
            Row(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(10.dp))
                    .background(Color(0xFF2A2E34))
                    .border(if (selected) 2.dp else 0.dp, if (selected) SenseColors.HtcGreen else Color.Transparent, RoundedCornerShape(10.dp))
                    .clickable { onSet(type, name, null) }
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(Modifier.size(44.dp).clip(RoundedCornerShape(8.dp))) {
                    ProceduralWallpaper(name = name, modifier = Modifier.fillMaxSize())
                }
                Spacer(Modifier.width(12.dp))
                Text(label, color = Color.White, modifier = Modifier.weight(1f))
                if (selected) Text("✓", color = SenseColors.HtcGreen, fontWeight = FontWeight.Bold)
            }
        }
        item {
            Button(onClick = onPickSystem, colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF3A3F46)), modifier = Modifier.fillMaxWidth()) {
                Text("Choose from gallery (system wallpaper)")
            }
            Text("System wallpaper selection uses the device wallpaper picker.", color = Color(0xFF999999), fontSize = 11.sp)
        }
    }
}

@Composable
private fun WidgetsTab(
    onAddSense: (String, Int, Int) -> Unit,
    onAddAndroid: () -> Unit,
    onAddApp: (AppEntry) -> Unit,
    apps: List<AppEntry>
) {
    var showApps by remember { mutableStateOf(false) }
    LazyColumn(Modifier.fillMaxSize().padding(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        item { Text("Add to Home", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp) }
        item { SectionLabel("HTC Sense Widgets") }
        item { WidgetAddRow("HTC Clock & Weather", "Flip clock with weather") { onAddSense("clock_weather", 4, 2) } }
        item { WidgetAddRow("Quick Settings", "Wi‑Fi, BT, flashlight, brightness") { onAddSense("quick_settings", 4, 1) } }
        item { WidgetAddRow("People", "Favorite contacts") { onAddSense("people", 4, 2) } }
        item { WidgetAddRow("Friend Stream", "Social updates placeholder") { onAddSense("friend_stream", 4, 2) } }
        item { SectionLabel("Android Widgets") }
        item {
            Button(onClick = onAddAndroid, colors = ButtonDefaults.buttonColors(containerColor = SenseColors.HtcGreenDark), modifier = Modifier.fillMaxWidth()) {
                Text("Pick Android widget...")
            }
        }
        item { SectionLabel("App Shortcuts") }
        item {
            Button(onClick = { showApps = !showApps }, colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF3A3F46)), modifier = Modifier.fillMaxWidth()) {
                Text(if (showApps) "Hide apps" else "Add app shortcut to current page")
            }
        }
        if (showApps) {
            items(apps.take(60), key = { it.componentName }) { app ->
                Row(
                    Modifier.fillMaxWidth().clip(RoundedCornerShape(8.dp)).clickable { onAddApp(app) }.padding(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(app.label, color = Color.White, modifier = Modifier.weight(1f))
                    Text("Add", color = SenseColors.HtcGreen)
                }
            }
        }
    }
}

@Composable
private fun WidgetAddRow(title: String, subtitle: String, onAdd: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(10.dp)).background(Color(0xFF2A2E34)).padding(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(Modifier.weight(1f)) {
            Text(title, color = Color.White, fontWeight = FontWeight.SemiBold)
            Text(subtitle, color = Color(0xFFAAAAAA), fontSize = 11.sp)
        }
        Button(onClick = onAdd, colors = ButtonDefaults.buttonColors(containerColor = SenseColors.HtcGreenDark)) { Text("Add") }
    }
}

@Composable
private fun SectionLabel(text: String) {
    Text(text, color = SenseColors.HtcGreen, fontWeight = FontWeight.Bold, fontSize = 13.sp, modifier = Modifier.padding(top = 6.dp))
}

@Composable
private fun SettingsTab(
    settings: LauncherSettings,
    onSetGrid: (Int, Int) -> Unit,
    onToggleUnlockWeather: () -> Unit,
    onToggleClockRollback: () -> Unit,
    onToggleSquircle: () -> Unit,
    onToggleHaptics: () -> Unit,
    onManualCity: (String) -> Unit,
    onUseDeviceLocation: () -> Unit
) {
    var city by remember(settings.manualCity) { mutableStateOf(settings.manualCity) }
    LazyColumn(Modifier.fillMaxSize().padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        item { Text("Settings", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp) }
        item { ToggleRow("Unlock weather animation", settings.unlockWeather, onToggleUnlockWeather) }
        item { ToggleRow("Clock rollback on unlock", settings.clockRollback, onToggleClockRollback) }
        item { ToggleRow("Squircle icons", settings.iconSquircle, onToggleSquircle) }
        item { ToggleRow("Haptic feedback", settings.haptics, onToggleHaptics) }
        item { SectionLabel("Grid size") }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(4 to 5, 4 to 6, 5 to 5).forEach { (c, r) ->
                    val selected = settings.gridCols == c && settings.gridRows == r
                    OutlinedButton(onClick = { onSetGrid(c, r) },
                        colors = ButtonDefaults.outlinedButtonColors(containerColor = if (selected) SenseColors.HtcGreenDark else Color.Transparent)) {
                        Text("${c}x${r}", color = Color.White)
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
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = Color.White, unfocusedTextColor = Color.White,
                    focusedBorderColor = SenseColors.HtcGreen, unfocusedBorderColor = Color(0xFF666666),
                    focusedLabelColor = SenseColors.HtcGreen, unfocusedLabelColor = Color(0xFFAAAAAA)
                )
            )
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = { if (city.isNotBlank()) onManualCity(city.trim()) }, colors = ButtonDefaults.buttonColors(containerColor = SenseColors.HtcGreenDark)) { Text("Use city") }
                OutlinedButton(onClick = onUseDeviceLocation) { Text("Use device location", color = Color.White) }
            }
        }
    }
}

@Composable
private fun ToggleRow(label: String, value: Boolean, onToggle: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(10.dp)).background(Color(0xFF2A2E34)).clickable(onClick = onToggle).padding(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, color = Color.White, modifier = Modifier.weight(1f))
        Switch(checked = value, onCheckedChange = { onToggle() }, colors = SwitchDefaults.colors(checkedTrackColor = SenseColors.HtcGreen))
    }
}
