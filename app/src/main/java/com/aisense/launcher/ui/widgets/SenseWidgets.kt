package com.aisense.launcher.ui.widgets

import android.content.Context
import android.content.Intent
import android.hardware.camera2.CameraManager
import android.net.Uri
import android.provider.ContactsContract
import android.provider.Settings
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bluetooth
import androidx.compose.material.icons.rounded.BrightnessHigh
import androidx.compose.material.icons.rounded.FlashlightOn
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aisense.launcher.ui.theme.SenseColors
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@Composable
fun SenseQuickSettingsWidget(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    var wifiActive by remember { mutableStateOf(false) }
    var flashlightOn by remember { mutableStateOf(false) }

    SenseWidgetFrame(title = "Quick Settings", modifier = modifier) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(Brush.verticalGradient(listOf(Color(0xFF262A2F), Color(0xFF141619))))
                .border(1.dp, Brush.verticalGradient(listOf(Color(0x40FFFFFF), Color(0x10FFFFFF))), RoundedCornerShape(12.dp))
                .padding(horizontal = 8.dp, vertical = 10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                QuickToggle("Wi-Fi", Icons.Rounded.Wifi, active = wifiActive) {
                    try {
                        context.startActivity(Intent(Settings.Panel.ACTION_WIFI).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
                    } catch (_: Exception) {
                        try { context.startActivity(Intent(Settings.ACTION_WIFI_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) } catch (_: Exception) {}
                    }
                    wifiActive = !wifiActive
                }
                QuickToggle("Bluetooth", Icons.Rounded.Bluetooth, active = false) {
                    try { context.startActivity(Intent(Settings.ACTION_BLUETOOTH_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) } catch (_: Exception) {}
                }
                QuickToggle("Flashlight", Icons.Rounded.FlashlightOn, active = flashlightOn) {
                    flashlightOn = toggleFlashlight(context, !flashlightOn)
                }
                QuickToggle("Brightness", Icons.Rounded.BrightnessHigh, active = false) {
                    try { context.startActivity(Intent(Settings.ACTION_DISPLAY_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) } catch (_: Exception) {}
                }
                QuickToggle("Volume", Icons.Rounded.VolumeUp, active = false) {
                    try { context.startActivity(Intent(Settings.ACTION_SOUND_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) } catch (_: Exception) {}
                }
            }
        }
    }
}

@Composable
private fun QuickToggle(label: String, icon: ImageVector, active: Boolean, onClick: () -> Unit) {
    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.clickable(onClick = onClick).padding(horizontal = 2.dp, vertical = 2.dp)) {
        Box(
            modifier = Modifier
                .size(46.dp)
                .shadow(4.dp, RoundedCornerShape(10.dp), clip = false)
                .clip(RoundedCornerShape(10.dp))
                .background(
                    Brush.verticalGradient(
                        if (active) listOf(Color(0xFF6A6F76), Color(0xFF3A3F46), Color(0xFF2A2E34))
                        else listOf(Color(0xFF5A5F66), Color(0xFF34383E), Color(0xFF23272D))
                    )
                )
                .border(1.dp, Brush.verticalGradient(listOf(Color(0x66FFFFFF), Color(0x11FFFFFF))), RoundedCornerShape(10.dp)),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = label, tint = Color(0xFFF6F6F6), modifier = Modifier.size(22.dp))
            // Signature green LED bar
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 4.dp)
                    .size(width = 26.dp, height = 4.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(if (active) Color(0xFF8BC34A) else Color(0xFF2C3035))
                    .then(if (active) Modifier.shadow(6.dp, RoundedCornerShape(2.dp), ambientColor = Color(0xCC8BC34A), spotColor = Color(0xCC8BC34A)) else Modifier)
            )
        }
        Spacer(Modifier.height(4.dp))
        Text(label, color = Color(0xFFE8E8E8), fontSize = 9.sp, maxLines = 1)
    }
}

private fun toggleFlashlight(context: Context, on: Boolean): Boolean {
    return try {
        val cam = context.getSystemService(Context.CAMERA_SERVICE) as CameraManager
        val id = cam.cameraIdList.firstOrNull() ?: return false
        cam.setTorchMode(id, on)
        on
    } catch (_: Exception) {
        Toast.makeText(context, "Flashlight unavailable", Toast.LENGTH_SHORT).show()
        false
    }
}

data class ContactEntry(val name: String, val lookupKey: String?, val photoUri: String?)

@Composable
fun SensePeopleWidget(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    var contacts by remember { mutableStateOf<List<ContactEntry>>(emptyList()) }

    LaunchedEffect(Unit) {
        contacts = withContext(Dispatchers.IO) { loadFavoriteContacts(context) }
    }

    SenseWidgetFrame(title = "People", modifier = modifier) {
        if (contacts.isEmpty()) {
            Box(Modifier.fillMaxWidth().padding(12.dp), contentAlignment = Alignment.Center) {
                Text("No favorite contacts / permission needed", color = Color(0xFFCCCCCC), fontSize = 12.sp)
            }
        } else {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                contacts.take(4).forEach { c ->
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.weight(1f).clickable {
                            try {
                                if (c.lookupKey != null) {
                                    val uri = Uri.withAppendedPath(ContactsContract.Contacts.CONTENT_LOOKUP_URI, c.lookupKey)
                                    context.startActivity(Intent(Intent.ACTION_VIEW, uri).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
                                }
                            } catch (_: Exception) {}
                        }
                    ) {
                        Box(
                            Modifier.size(44.dp).clip(CircleShape).background(Color(0xFF6A6F76)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(c.name.take(1).uppercase(), color = Color.White, fontWeight = FontWeight.Bold)
                        }
                        Spacer(Modifier.height(4.dp))
                        Text(c.name, color = Color(0xFFEDEDED), fontSize = 10.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }
            }
        }
    }
}

private fun loadFavoriteContacts(context: Context): List<ContactEntry> {
    return try {
        val list = mutableListOf<ContactEntry>()
        val uri = ContactsContract.Contacts.CONTENT_URI
        val projection = arrayOf(
            ContactsContract.Contacts.DISPLAY_NAME_PRIMARY,
            ContactsContract.Contacts.LOOKUP_KEY,
            ContactsContract.Contacts.PHOTO_THUMBNAIL_URI,
            ContactsContract.Contacts.STARRED
        )
        val cursor = context.contentResolver.query(
            uri, projection, "${ContactsContract.Contacts.STARRED}=1", null,
            "${ContactsContract.Contacts.DISPLAY_NAME_PRIMARY} ASC LIMIT 8"
        )
        cursor?.use {
            val nameIdx = it.getColumnIndex(ContactsContract.Contacts.DISPLAY_NAME_PRIMARY)
            val keyIdx = it.getColumnIndex(ContactsContract.Contacts.LOOKUP_KEY)
            val photoIdx = it.getColumnIndex(ContactsContract.Contacts.PHOTO_THUMBNAIL_URI)
            while (it.moveToNext()) {
                val name = if (nameIdx >= 0) it.getString(nameIdx) ?: "?" else "?"
                val key = if (keyIdx >= 0) it.getString(keyIdx) else null
                val photo = if (photoIdx >= 0) it.getString(photoIdx) else null
                list += ContactEntry(name, key, photo)
            }
        }
        if (list.isEmpty()) {
            val c2 = context.contentResolver.query(
                uri,
                arrayOf(ContactsContract.Contacts.DISPLAY_NAME_PRIMARY, ContactsContract.Contacts.LOOKUP_KEY, ContactsContract.Contacts.PHOTO_THUMBNAIL_URI),
                "${ContactsContract.Contacts.HAS_PHONE_NUMBER}=1",
                null,
                "${ContactsContract.Contacts.DISPLAY_NAME_PRIMARY} ASC LIMIT 4"
            )
            c2?.use {
                val nameIdx = it.getColumnIndex(ContactsContract.Contacts.DISPLAY_NAME_PRIMARY)
                val keyIdx = it.getColumnIndex(ContactsContract.Contacts.LOOKUP_KEY)
                val photoIdx = it.getColumnIndex(ContactsContract.Contacts.PHOTO_THUMBNAIL_URI)
                while (it.moveToNext()) {
                    list += ContactEntry(
                        if (nameIdx >= 0) it.getString(nameIdx) ?: "?" else "?",
                        if (keyIdx >= 0) it.getString(keyIdx) else null,
                        if (photoIdx >= 0) it.getString(photoIdx) else null
                    )
                }
            }
        }
        list
    } catch (_: SecurityException) {
        emptyList()
    } catch (_: Exception) {
        emptyList()
    }
}

data class FeedItem(val source: String, val text: String, val time: String)

@Composable
fun SenseFriendStreamWidget(modifier: Modifier = Modifier) {
    val items = remember {
        listOf(
            FeedItem("AI Sense", "Welcome to Friend Stream. Connect social accounts in Settings to see updates here.", "Just now"),
            FeedItem("Weather", "Check the weather panel above for local conditions.", "Today"),
            FeedItem("Tips", "Long-press home to personalize scenes, wallpapers, and widgets.", "Today")
        )
    }
    SenseWidgetFrame(title = "Friend Stream", modifier = modifier) {
        Column(Modifier.fillMaxWidth().padding(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            items.forEach { item ->
                Column(
                    Modifier.fillMaxWidth()
                        .clip(RoundedCornerShape(6.dp))
                        .background(Color(0x22FFFFFF))
                        .padding(8.dp)
                ) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(item.source, color = SenseColors.SenseGreen, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        Text(item.time, color = Color(0xAAFFFFFF), fontSize = 10.sp)
                    }
                    Spacer(Modifier.height(2.dp))
                    Text(item.text, color = Color(0xFFEAEAEA), fontSize = 12.sp, maxLines = 2, overflow = TextOverflow.Ellipsis)
                }
            }
        }
    }
}

@Composable
fun SenseWidgetFrame(title: String, modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(Color(0xCC1A1D21))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(listOf(Color(0xFF3A3E44), Color(0xFF25282D)))
                )
                .padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(Modifier.size(8.dp).clip(CircleShape).background(SenseColors.SenseGreen))
            Spacer(Modifier.width(8.dp))
            Text(title, color = Color(0xFFF0F0F0), fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
        }
        Column(content = content)
    }
}
