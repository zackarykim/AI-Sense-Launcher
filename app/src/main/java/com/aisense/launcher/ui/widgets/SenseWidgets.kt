package com.aisense.launcher.ui.widgets

import android.content.Context
import android.content.Intent
import android.hardware.camera2.CameraManager
import android.net.Uri
import android.provider.ContactsContract
import android.provider.CalendarContract
import android.app.SearchManager
import android.provider.Settings
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.foundation.Image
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
    var btActive by remember { mutableStateOf(false) }
    var flashlightOn by remember { mutableStateOf(false) }
    var soundActive by remember { mutableStateOf(false) }
    var brightnessHigh by remember { mutableStateOf(false) }

    fun refresh() {
        wifiActive = try {
            val wm = context.applicationContext.getSystemService(Context.WIFI_SERVICE) as? android.net.wifi.WifiManager
            wm?.isWifiEnabled == true
        } catch (_: Exception) { false }
        btActive = try {
            val bm = context.getSystemService(Context.BLUETOOTH_SERVICE) as? android.bluetooth.BluetoothManager
            bm?.adapter?.isEnabled == true
        } catch (_: Exception) { false }
        soundActive = try {
            val am = context.getSystemService(Context.AUDIO_SERVICE) as? android.media.AudioManager
            val mode = am?.ringerMode
            mode == android.media.AudioManager.RINGER_MODE_NORMAL || mode == android.media.AudioManager.RINGER_MODE_VIBRATE
        } catch (_: Exception) { false }
        brightnessHigh = try {
            val cr = context.contentResolver
            val mode = android.provider.Settings.System.getInt(cr, android.provider.Settings.System.SCREEN_BRIGHTNESS_MODE, android.provider.Settings.System.SCREEN_BRIGHTNESS_MODE_MANUAL)
            val level = android.provider.Settings.System.getInt(cr, android.provider.Settings.System.SCREEN_BRIGHTNESS, 0)
            mode == android.provider.Settings.System.SCREEN_BRIGHTNESS_MODE_AUTOMATIC || level >= 128
        } catch (_: Exception) { false }
    }

    DisposableEffect(context) {
        refresh()
        val receiver = object : android.content.BroadcastReceiver() {
            override fun onReceive(c: Context?, intent: Intent?) { refresh() }
        }
        val filter = android.content.IntentFilter().apply {
            addAction(android.net.wifi.WifiManager.WIFI_STATE_CHANGED_ACTION)
            addAction(android.bluetooth.BluetoothAdapter.ACTION_STATE_CHANGED)
            addAction(android.media.AudioManager.RINGER_MODE_CHANGED_ACTION)
        }
        try { context.registerReceiver(receiver, filter) } catch (_: Exception) {}
        val lifecycleOwner = context as? androidx.lifecycle.LifecycleOwner
        val observer = androidx.lifecycle.LifecycleEventObserver { _, event ->
            if (event == androidx.lifecycle.Lifecycle.Event.ON_RESUME) refresh()
        }
        lifecycleOwner?.lifecycle?.addObserver(observer)

        val camMgr = context.getSystemService(Context.CAMERA_SERVICE) as? CameraManager
        val torchCb = object : CameraManager.TorchCallback() {
            override fun onTorchModeChanged(cameraId: String, enabled: Boolean) { flashlightOn = enabled }
        }
        try { camMgr?.registerTorchCallback(torchCb, null) } catch (_: Exception) {}

        onDispose {
            try { context.unregisterReceiver(receiver) } catch (_: Exception) {}
            lifecycleOwner?.lifecycle?.removeObserver(observer)
            try { camMgr?.unregisterTorchCallback(torchCb) } catch (_: Exception) {}
        }
    }

    SenseWidgetFrame(title = "Quick Settings", modifier = modifier) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp)
                .heightIn(min = 58.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(Brush.verticalGradient(listOf(Color(0xFF262A2F), Color(0xFF141619))))
                .border(1.dp, Brush.verticalGradient(listOf(Color(0x40FFFFFF), Color(0x10FFFFFF))), RoundedCornerShape(12.dp))
                .padding(horizontal = 6.dp, vertical = 8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                QuickToggle("Wi-Fi", Icons.Rounded.Wifi, active = wifiActive, modifier = Modifier.weight(1f)) {
                    try {
                        context.startActivity(Intent(Settings.Panel.ACTION_WIFI).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
                    } catch (_: Exception) {
                        try { context.startActivity(Intent(Settings.ACTION_WIFI_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) } catch (_: Exception) {}
                    }
                    refresh()
                }
                QuickToggle("Bluetooth", Icons.Rounded.Bluetooth, active = btActive, modifier = Modifier.weight(1f)) {
                    try { context.startActivity(Intent(Settings.ACTION_BLUETOOTH_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) } catch (_: Exception) {}
                    refresh()
                }
                QuickToggle("Flashlight", Icons.Rounded.FlashlightOn, active = flashlightOn, modifier = Modifier.weight(1f)) {
                    flashlightOn = toggleFlashlight(context, !flashlightOn)
                }
                QuickToggle("Brightness", Icons.Rounded.BrightnessHigh, active = brightnessHigh, modifier = Modifier.weight(1f)) {
                    try { context.startActivity(Intent(Settings.ACTION_DISPLAY_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) } catch (_: Exception) {}
                    refresh()
                }
                QuickToggle("Volume", Icons.Rounded.VolumeUp, active = soundActive, modifier = Modifier.weight(1f)) {
                    try { context.startActivity(Intent(Settings.ACTION_SOUND_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) } catch (_: Exception) {}
                    refresh()
                }
            }
        }
    }
}

@Composable
private fun QuickToggle(
    label: String,
    icon: ImageVector,
    active: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Column(
        modifier = modifier.clickable(onClick = onClick),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(44.dp)
                .background(
                    Brush.verticalGradient(
                        if (active) listOf(Color(0xFF6A7078), Color(0xFF3D4249), Color(0xFF2A2F35))
                        else listOf(Color(0xFF5C6168), Color(0xFF35393F), Color(0xFF24282D))
                    ),
                    RoundedCornerShape(9.dp)
                )
                .border(
                    1.dp,
                    Brush.verticalGradient(listOf(Color(0x77FFFFFF), Color(0x18FFFFFF))),
                    RoundedCornerShape(9.dp)
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                icon,
                contentDescription = label,
                tint = Color(0xFFF5F5F5),
                modifier = Modifier.size(20.dp)
            )
            // Signature LED bar
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 5.dp)
                    .then(
                        if (active) Modifier.shadow(
                            elevation = 3.dp,
                            shape = RoundedCornerShape(2.dp),
                            ambientColor = Color(0x998BC34A),
                            spotColor = Color(0x998BC34A)
                        ) else Modifier
                    )
                    .size(width = 24.dp, height = 3.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(if (active) Color(0xFF8BC34A) else Color(0xFF2C3035))
            )
        }
        Spacer(Modifier.height(4.dp))
        Text(
            text = label,
            color = Color(0xFFE6E6E6),
            fontSize = 9.sp,
            fontWeight = FontWeight.Medium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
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

data class ContactEntry(val name: String, val lookupKey: String?, val photoUri: String?, val phone: String? = null)

@Composable
fun SensePeopleWidget(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    var contacts by remember { mutableStateOf<List<ContactEntry>>(emptyList()) }
    var permissionDenied by remember { mutableStateOf(false) }
    var loaded by remember { mutableStateOf(false) }

    var actionContact by remember { mutableStateOf<ContactEntry?>(null) }
    LaunchedEffect(Unit) {
        val result = withContext(Dispatchers.IO) { loadFavoriteContacts(context) }
        contacts = result.first
        permissionDenied = result.second
        loaded = true
    }

    SenseWidgetFrame(title = "People", modifier = modifier) {
        if (contacts.isEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "No favorite contacts",
                    color = Color(0xFFD3D8DE),
                    fontSize = 12.sp
                )
                Text(
                    text = "Allow Contacts permission in Settings",
                    color = Color(0xFF9FA8B2),
                    fontSize = 11.sp
                )
            }
        } else {
            val shown = contacts.take(4)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                shown.forEach { c ->
                    ContactTile(
                        contact = c,
                        modifier = Modifier.weight(1f),
                        onOpen = {
                            try {
                                if (c.lookupKey != null) {
                                    val uri = Uri.withAppendedPath(ContactsContract.Contacts.CONTENT_LOOKUP_URI, c.lookupKey)
                                    context.startActivity(Intent(Intent.ACTION_VIEW, uri).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
                                } else {
                                    context.startActivity(Intent(Intent.ACTION_VIEW, ContactsContract.Contacts.CONTENT_URI).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
                                }
                            } catch (_: Exception) {}
                        },
                        onSecondary = {
                            val phone = c.phone
                            if (!phone.isNullOrBlank()) {
                                actionContact = c
                            } else {
                                try {
                                    if (c.lookupKey != null) {
                                        val uri = Uri.withAppendedPath(ContactsContract.Contacts.CONTENT_LOOKUP_URI, c.lookupKey)
                                        context.startActivity(Intent(Intent.ACTION_VIEW, uri).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
                                    }
                                } catch (_: Exception) {}
                            }
                        }
                    )
                }
                repeat((4 - shown.size).coerceAtLeast(0)) { Spacer(Modifier.weight(1f)) }
            }
        }
        val ac = actionContact
        if (ac != null && !ac.phone.isNullOrBlank()) {
            val phone = ac.phone!!
            androidx.compose.ui.window.Dialog(onDismissRequest = { actionContact = null }) {
                Column(
                    modifier = Modifier
                        .clip(RoundedCornerShape(14.dp))
                        .background(Brush.verticalGradient(listOf(Color(0xF03A3E44), Color(0xF01A1D21))))
                        .border(1.dp, Color(0x55FFFFFF), RoundedCornerShape(14.dp))
                        .padding(14.dp)
                ) {
                    Text(ac.name, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    Spacer(Modifier.height(8.dp))
                    Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(8.dp)).clickable {
                        actionContact = null
                        try { context.startActivity(Intent(Intent.ACTION_DIAL, android.net.Uri.parse("tel:$phone")).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) } catch (_: Exception) {}
                    }.padding(10.dp)) { Text("Call", color = Color.White) }
                    Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(8.dp)).clickable {
                        actionContact = null
                        try { context.startActivity(Intent(Intent.ACTION_SENDTO, android.net.Uri.parse("smsto:$phone")).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) } catch (_: Exception) {
                            try { context.startActivity(Intent(Intent.ACTION_VIEW, android.net.Uri.parse("sms:$phone")).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) } catch (_: Exception) {}
                        }
                    }.padding(10.dp)) { Text("Message", color = Color.White) }
                    Spacer(Modifier.height(4.dp))
                    Text("Cancel", color = Color(0xFFCCCCCC), modifier = Modifier.clickable { actionContact = null }.padding(10.dp))
                }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun ContactTile(contact: ContactEntry, modifier: Modifier = Modifier, onOpen: () -> Unit, onSecondary: () -> Unit) {
    val context = LocalContext.current
    var bitmap by remember(contact.photoUri) { mutableStateOf<android.graphics.Bitmap?>(null) }
    LaunchedEffect(contact.photoUri) {
        val uriStr = contact.photoUri ?: return@LaunchedEffect
        bitmap = withContext(Dispatchers.IO) {
            try {
                context.contentResolver.openInputStream(android.net.Uri.parse(uriStr))?.use { android.graphics.BitmapFactory.decodeStream(it) }
            } catch (_: Exception) { null }
        }
    }
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier.combinedClickable(onClick = onOpen, onLongClick = onSecondary)
    ) {
        val avatarShape = CircleShape
        Box(
            Modifier
                .size(44.dp)
                .clip(avatarShape)
                .background(Brush.verticalGradient(listOf(Color(0xFF6D737B), Color(0xFF4A5058))))
                .border(1.dp, Color(0x66FFFFFF), avatarShape),
            contentAlignment = Alignment.Center
        ) {
            val bmp = bitmap
            if (bmp != null) {
                androidx.compose.foundation.Image(
                    bitmap = bmp.asImageBitmap(),
                    contentDescription = contact.name,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = androidx.compose.ui.layout.ContentScale.Crop
                )
            } else {
                Text(contact.name.take(1).uppercase(), color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
            }
        }
        Spacer(Modifier.height(4.dp))
        Text(
            text = contact.name,
            color = Color(0xFFECEEF1),
            fontSize = 10.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

private fun loadFavoriteContacts(context: Context): Pair<List<ContactEntry>, Boolean> {
    return try {
        val list = mutableListOf<ContactEntry>()
        val uri = ContactsContract.Contacts.CONTENT_URI
        val projection = arrayOf(
            ContactsContract.Contacts._ID,
            ContactsContract.Contacts.DISPLAY_NAME_PRIMARY,
            ContactsContract.Contacts.LOOKUP_KEY,
            ContactsContract.Contacts.PHOTO_THUMBNAIL_URI,
            ContactsContract.Contacts.STARRED
        )
        context.contentResolver.query(
            uri, projection, "${ContactsContract.Contacts.STARRED}=1", null,
            "${ContactsContract.Contacts.DISPLAY_NAME_PRIMARY} ASC LIMIT 8"
        )?.use {
            val idIdx = it.getColumnIndex(ContactsContract.Contacts._ID)
            val nameIdx = it.getColumnIndex(ContactsContract.Contacts.DISPLAY_NAME_PRIMARY)
            val keyIdx = it.getColumnIndex(ContactsContract.Contacts.LOOKUP_KEY)
            val photoIdx = it.getColumnIndex(ContactsContract.Contacts.PHOTO_THUMBNAIL_URI)
            while (it.moveToNext()) {
                val id = if (idIdx >= 0) it.getLong(idIdx) else null
                val name = if (nameIdx >= 0) it.getString(nameIdx) ?: "?" else "?"
                val key = if (keyIdx >= 0) it.getString(keyIdx) else null
                val photo = if (photoIdx >= 0) it.getString(photoIdx) else null
                val phone = id?.let { contactId -> lookupPhone(context, contactId) }
                list += ContactEntry(name, key, photo, phone)
            }
        }
        if (list.isEmpty()) {
            context.contentResolver.query(
                uri,
                arrayOf(ContactsContract.Contacts._ID, ContactsContract.Contacts.DISPLAY_NAME_PRIMARY, ContactsContract.Contacts.LOOKUP_KEY, ContactsContract.Contacts.PHOTO_THUMBNAIL_URI),
                "${ContactsContract.Contacts.HAS_PHONE_NUMBER}=1",
                null,
                "${ContactsContract.Contacts.DISPLAY_NAME_PRIMARY} ASC LIMIT 8"
            )?.use {
                val idIdx = it.getColumnIndex(ContactsContract.Contacts._ID)
                val nameIdx = it.getColumnIndex(ContactsContract.Contacts.DISPLAY_NAME_PRIMARY)
                val keyIdx = it.getColumnIndex(ContactsContract.Contacts.LOOKUP_KEY)
                val photoIdx = it.getColumnIndex(ContactsContract.Contacts.PHOTO_THUMBNAIL_URI)
                while (it.moveToNext()) {
                    val id = if (idIdx >= 0) it.getLong(idIdx) else null
                    list += ContactEntry(
                        if (nameIdx >= 0) it.getString(nameIdx) ?: "?" else "?",
                        if (keyIdx >= 0) it.getString(keyIdx) else null,
                        if (photoIdx >= 0) it.getString(photoIdx) else null,
                        id?.let { contactId -> lookupPhone(context, contactId) }
                    )
                }
            }
        }
        list to false
    } catch (_: SecurityException) {
        emptyList<ContactEntry>() to true
    } catch (_: Exception) {
        emptyList<ContactEntry>() to false
    }
}

private fun lookupPhone(context: Context, contactId: Long): String? {
    return try {
        context.contentResolver.query(
            ContactsContract.CommonDataKinds.Phone.CONTENT_URI,
            arrayOf(ContactsContract.CommonDataKinds.Phone.NUMBER),
            "${ContactsContract.CommonDataKinds.Phone.CONTACT_ID}=?",
            arrayOf(contactId.toString()),
            "${ContactsContract.CommonDataKinds.Phone.IS_PRIMARY} DESC LIMIT 1"
        )?.use { c ->
            if (c.moveToFirst()) c.getString(0) else null
        }
    } catch (_: Exception) { null }
}

data class FeedItem(val source: String, val text: String, val time: String)

@Composable
fun SenseFriendStreamWidget(modifier: Modifier = Modifier) {
    val items = remember {
        listOf(
            FeedItem("Facebook", "Your friends are sharing updates. Check back soon for new activity.", "2m"),
            FeedItem("Twitter", "No new posts right now. Updates will appear here when available.", "15m"),
            FeedItem("Messages", "Stay in touch with the people who matter most.", "1h")
        )
    }
    SenseWidgetFrame(title = "Friend Stream", modifier = modifier) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            items.forEach { item ->
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color(0xFF2A2F35))
                        .border(1.dp, Color(0x33FFFFFF), RoundedCornerShape(8.dp))
                        .padding(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = item.source,
                            color = Color(0xFFA6D84A),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = item.time,
                            color = Color(0xFFAAB2BC),
                            fontSize = 10.sp,
                            maxLines = 1
                        )
                    }
                    Spacer(Modifier.height(2.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(1.dp)
                            .background(Color(0x1AFFFFFF))
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = item.text,
                        color = Color(0xFFEDF0F2),
                        fontSize = 12.sp,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        lineHeight = 15.sp
                    )
                }
            }
        }
    }
}

@Composable
fun SenseBookmarksWidget(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    var bookmarks by remember { mutableStateOf<List<BookmarkItem>>(emptyList()) }
    var loaded by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        bookmarks = withContext(Dispatchers.IO) { loadBookmarks(context) }
        loaded = true
    }

    SenseWidgetFrame(title = "Bookmarks", modifier = modifier) {
        Column(Modifier.fillMaxWidth().padding(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            if (bookmarks.isEmpty()) {
                Text(
                    if (loaded) "No bookmarks available." else "Loading bookmarks...",
                    color = Color(0xFFDDDDDD), fontSize = 12.sp
                )
                Spacer(Modifier.height(4.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(6.dp))
                        .background(Color(0x33FFFFFF))
                        .clickable {
                            val intent = Intent(Intent.ACTION_VIEW, android.net.Uri.parse("https://www.google.com"))
                            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                            try { context.startActivity(intent) } catch (_: Exception) {
                                try { context.startActivity(Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_APP_BROWSER).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) } catch (_: Exception) {}
                            }
                        }
                        .padding(horizontal = 10.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(Modifier.size(18.dp).clip(RoundedCornerShape(4.dp)).background(SenseColors.SenseGreen), contentAlignment = Alignment.Center) { Text("B", color = Color.Black, fontSize = 10.sp, fontWeight = FontWeight.Bold) }
                    Spacer(Modifier.width(8.dp))
                    Text("Open Browser", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                }
            } else {
                bookmarks.take(5).forEach { bm ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(6.dp))
                            .background(Color(0x22FFFFFF))
                            .clickable {
                                val target = bm.url
                                val intent = Intent(Intent.ACTION_VIEW, android.net.Uri.parse(target))
                                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                try { context.startActivity(intent) } catch (_: Exception) {
                                    try {
                                        context.startActivity(Intent(Intent.ACTION_VIEW, android.net.Uri.parse("https://www.google.com")).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
                                    } catch (_: Exception) {}
                                }
                            }
                            .padding(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(Modifier.size(18.dp).clip(RoundedCornerShape(4.dp)).background(Color(0x44FFFFFF)), contentAlignment = Alignment.Center) { Text("★", color = SenseColors.SenseGreen, fontSize = 10.sp) }
                        Spacer(Modifier.width(8.dp))
                        Column(Modifier.weight(1f)) {
                            Text(bm.title.ifBlank { bm.url }, color = Color(0xFFEAEAEA), fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text(bm.url, color = Color(0xAAFFFFFF), fontSize = 10.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                    }
                }
                Spacer(Modifier.height(2.dp))
                Text("Open Browser", color = SenseColors.SenseGreen, fontSize = 11.sp, modifier = Modifier.clickable {
                    try { context.startActivity(Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_APP_BROWSER).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) } catch (_: Exception) {
                        try { context.startActivity(Intent(Intent.ACTION_VIEW, android.net.Uri.parse("https://www.google.com")).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) } catch (_: Exception) {}
                    }
                }.padding(horizontal = 4.dp, vertical = 4.dp))
            }
        }
    }
}

private data class BookmarkItem(val title: String, val url: String)

private fun loadBookmarks(context: Context): List<BookmarkItem> {
    val out = mutableListOf<BookmarkItem>()
    // Best-effort legacy browser bookmarks (many devices/browsers won't expose this).
    try {
        val uri = android.net.Uri.parse("content://browser/bookmarks")
        context.contentResolver.query(uri, arrayOf("title", "url"), "bookmark = 1", null, "date DESC")?.use { c ->
            val t = c.getColumnIndex("title")
            val u = c.getColumnIndex("url")
            while (c.moveToNext() && out.size < 8) {
                val url = if (u >= 0) c.getString(u) ?: "" else ""
                val title = if (t >= 0) c.getString(t) ?: "" else ""
                if (url.startsWith("http")) out.add(BookmarkItem(title, url))
            }
        }
    } catch (_: Exception) { }

    // Fallback: useful shortcut targets (functional, no dead stub)
    if (out.isEmpty()) {
        out.addAll(listOf(
            BookmarkItem("Google", "https://www.google.com"),
            BookmarkItem("YouTube", "https://www.youtube.com"),
            BookmarkItem("News", "https://news.google.com"),
            BookmarkItem("Maps", "https://maps.google.com")
        ))
    }
    return out
}

@Composable
fun SenseWidgetFrame(title: String, modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    val shape = RoundedCornerShape(10.dp)
    Column(
        modifier = modifier
            .clip(shape)
            .background(Color(0xD81B1F24))
            .border(1.dp, Color(0x55FFFFFF), shape)
    ) {
        Box(Modifier.fillMaxWidth().height(1.dp).background(Color(0x22FFFFFF)))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 34.dp)
                .background(
                    Brush.verticalGradient(listOf(Color(0xFF4A4F57), Color(0xFF262A30)))
                )
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                Modifier
                    .width(3.dp)
                    .height(14.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(Color(0xFFA6D84A))
            )
            Spacer(Modifier.width(8.dp))
            Text(title, color = Color(0xFFF2F2F2), fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
        }
        Box(Modifier.fillMaxWidth().height(1.dp).background(Color(0x66000000)))
        Spacer(Modifier.height(2.dp))
        Column(content = content)
    }
}


private data class AgendaEvent(
    val id: Long,
    val title: String,
    val startMillis: Long,
    val endMillis: Long,
    val location: String?,
    val allDay: Boolean
)

@Composable
fun SenseAgendaWidget(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    var hasPermission by remember { mutableStateOf(hasCalendarPermission(context)) }
    var events by remember { mutableStateOf<List<AgendaEvent>>(emptyList()) }
    var loaded by remember { mutableStateOf(false) }

    LaunchedEffect(hasPermission) {
        hasPermission = hasCalendarPermission(context)
        if (hasPermission) {
            events = withContext(Dispatchers.IO) { loadUpcomingAgendaEvents(context) }
        } else {
            events = emptyList()
        }
        loaded = true
    }

    val shape = RoundedCornerShape(12.dp)
    Column(
        modifier = modifier
            .clip(shape)
            .background(Brush.verticalGradient(listOf(Color(0xD93A3A3A), Color(0xE61A1A1A))))
            .border(1.dp, Color(0x1FFFFFFF), shape)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 34.dp)
                .background(Brush.verticalGradient(listOf(Color(0xCC4A4A4A), Color(0xCC2A2A2A))))
                .clickable { openCalendarApp(context) }
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(Modifier.size(8.dp).clip(CircleShape).background(SenseColors.SenseGreen))
            Spacer(Modifier.width(8.dp))
            Text("Agenda", color = Color(0xFFF2F2F2), fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.weight(1f))
            Text("Calendar", color = Color(0xFFBBDDBB), fontSize = 11.sp)
        }
        Box(Modifier.fillMaxWidth().height(1.dp).background(Color(0x1FFFFFFF)))

        Column(
            modifier = Modifier.fillMaxWidth().padding(8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            when {
                !hasPermission -> {
                    Text("Calendar access is needed to show upcoming events.", color = Color(0xFFDDDDDD), fontSize = 12.sp)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        AgendaActionChip("Allow access") {
                            try {
                                context.startActivity(
                                    Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.fromParts("package", context.packageName, null))
                                        .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                )
                            } catch (_: Exception) {
                                Toast.makeText(context, "Unable to open settings", Toast.LENGTH_SHORT).show()
                            }
                        }
                        AgendaActionChip("Open Calendar") { openCalendarApp(context) }
                    }
                }
                !loaded -> {
                    Text("Loading events...", color = Color(0xFFCCCCCC), fontSize = 12.sp)
                }
                events.isEmpty() -> {
                    Text("No upcoming events.", color = Color(0xFFDDDDDD), fontSize = 12.sp)
                    AgendaActionChip("Open Calendar") { openCalendarApp(context) }
                }
                else -> {
                    val grouped = events.groupBy { dayKey(it.startMillis) }
                    grouped.entries.take(3).forEach { (day, dayEvents) ->
                        Text(day, color = SenseColors.SenseGreen, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        dayEvents.take(2).forEach { event ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(Color(0x22FFFFFF))
                                    .clickable { openCalendarEvent(context, event.id, event.startMillis) }
                                    .padding(horizontal = 8.dp, vertical = 7.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(Modifier.width(3.dp).height(28.dp).clip(RoundedCornerShape(2.dp)).background(SenseColors.SenseGreen))
                                Spacer(Modifier.width(8.dp))
                                Column(Modifier.weight(1f)) {
                                    Text(event.title.ifBlank { "(No title)" }, color = Color.White, fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    val time = if (event.allDay) "All day" else formatEventTime(context, event.startMillis, event.endMillis)
                                    val detail = listOf(time, event.location?.takeIf { it.isNotBlank() }).filterNotNull().joinToString(" · ")
                                    Text(detail, color = Color(0xFFBBBBBB), fontSize = 10.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AgendaActionChip(label: String, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(6.dp))
            .background(Color(0x33FFFFFF))
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 8.dp)
    ) {
        Text(label, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
    }
}

private fun hasCalendarPermission(context: Context): Boolean {
    return try {
        androidx.core.content.ContextCompat.checkSelfPermission(context, android.Manifest.permission.READ_CALENDAR) == android.content.pm.PackageManager.PERMISSION_GRANTED
    } catch (_: Exception) {
        false
    }
}

private fun loadUpcomingAgendaEvents(context: Context): List<AgendaEvent> {
    val now = System.currentTimeMillis()
    val end = now + 14L * 24L * 60L * 60L * 1000L
    val uri = CalendarContract.Instances.CONTENT_URI.buildUpon().apply {
        android.content.ContentUris.appendId(this, now)
        android.content.ContentUris.appendId(this, end)
    }.build()
    val projection = arrayOf(
        CalendarContract.Instances.EVENT_ID,
        CalendarContract.Instances.TITLE,
        CalendarContract.Instances.BEGIN,
        CalendarContract.Instances.END,
        CalendarContract.Instances.EVENT_LOCATION,
        CalendarContract.Instances.ALL_DAY
    )
    val out = mutableListOf<AgendaEvent>()
    try {
        context.contentResolver.query(uri, projection, null, null, CalendarContract.Instances.BEGIN + " ASC")?.use { c ->
            val idCol = c.getColumnIndex(CalendarContract.Instances.EVENT_ID)
            val titleCol = c.getColumnIndex(CalendarContract.Instances.TITLE)
            val beginCol = c.getColumnIndex(CalendarContract.Instances.BEGIN)
            val endCol = c.getColumnIndex(CalendarContract.Instances.END)
            val locCol = c.getColumnIndex(CalendarContract.Instances.EVENT_LOCATION)
            val allDayCol = c.getColumnIndex(CalendarContract.Instances.ALL_DAY)
            while (c.moveToNext() && out.size < 20) {
                val id = if (idCol >= 0) c.getLong(idCol) else continue
                val title = if (titleCol >= 0) c.getString(titleCol).orEmpty() else ""
                val begin = if (beginCol >= 0) c.getLong(beginCol) else now
                val finish = if (endCol >= 0) c.getLong(endCol) else begin
                val location = if (locCol >= 0) c.getString(locCol) else null
                val allDay = if (allDayCol >= 0) c.getInt(allDayCol) == 1 else false
                out += AgendaEvent(id = id, title = title, startMillis = begin, endMillis = finish, location = location, allDay = allDay)
            }
        }
    } catch (_: SecurityException) {
        return emptyList()
    } catch (_: Exception) {
        return emptyList()
    }
    return out
}

private fun dayKey(millis: Long): String {
    val now = java.util.Calendar.getInstance()
    val cal = java.util.Calendar.getInstance().apply { timeInMillis = millis }
    return when {
        now.get(java.util.Calendar.YEAR) == cal.get(java.util.Calendar.YEAR) &&
            now.get(java.util.Calendar.DAY_OF_YEAR) == cal.get(java.util.Calendar.DAY_OF_YEAR) -> "Today"
        (now.clone() as java.util.Calendar).apply { add(java.util.Calendar.DAY_OF_YEAR, 1) }.let {
            it.get(java.util.Calendar.YEAR) == cal.get(java.util.Calendar.YEAR) && it.get(java.util.Calendar.DAY_OF_YEAR) == cal.get(java.util.Calendar.DAY_OF_YEAR)
        } -> "Tomorrow"
        else -> java.text.SimpleDateFormat("EEE, MMM d", java.util.Locale.getDefault()).format(java.util.Date(millis))
    }
}

private fun formatEventTime(context: Context, start: Long, end: Long): String {
    val fmt = java.text.DateFormat.getTimeInstance(java.text.DateFormat.SHORT, java.util.Locale.getDefault())
    return "${fmt.format(java.util.Date(start))} - ${fmt.format(java.util.Date(end))}"
}

private fun openCalendarEvent(context: Context, eventId: Long, beginMillis: Long) {
    try {
        val uri = android.content.ContentUris.withAppendedId(CalendarContract.Events.CONTENT_URI, eventId)
        context.startActivity(Intent(Intent.ACTION_VIEW).setData(uri).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
    } catch (_: Exception) {
        try {
            val uri = CalendarContract.CONTENT_URI.buildUpon().appendPath("time").appendPath(beginMillis.toString()).build()
            context.startActivity(Intent(Intent.ACTION_VIEW).setData(uri).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        } catch (_: Exception) {
            openCalendarApp(context)
        }
    }
}

private fun openCalendarApp(context: Context) {
    try {
        val launch = context.packageManager.getLaunchIntentForPackage("com.google.android.calendar")
            ?: Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_APP_CALENDAR)
        launch.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        context.startActivity(launch)
    } catch (_: Exception) {
        try {
            context.startActivity(Intent(Intent.ACTION_VIEW).setData(Uri.parse("content://com.android.calendar/time/")).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        } catch (_: Exception) {
            Toast.makeText(context, "No calendar app available", Toast.LENGTH_SHORT).show()
        }
    }
}

@Composable
fun SenseSearchWidget(modifier: Modifier = Modifier, onOpenDrawerSearch: (() -> Unit)? = null) {
    val context = LocalContext.current
    val shape = RoundedCornerShape(12.dp)
    Box(
        modifier = modifier
            .clip(shape)
            .background(
                Brush.verticalGradient(listOf(Color(0xD93A3A3A), Color(0xE61A1A1A)))
            )
            .border(1.dp, Color(0x1FFFFFFF), shape)
            .clickable {
                if (onOpenDrawerSearch != null) {
                    onOpenDrawerSearch()
                } else {
                    openSearch(context)
                }
            }
            .padding(horizontal = 12.dp, vertical = 10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxSize(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier.size(28.dp).clip(CircleShape).background(Color(0x33FFFFFF)),
                contentAlignment = Alignment.Center
            ) {
                Text("⌕", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.width(10.dp))
            Column(Modifier.weight(1f)) {
                Text("Search phone and web", color = Color(0xFFECECEC), fontSize = 14.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text("Tap to search", color = Color(0xFFAAAAAA), fontSize = 10.sp, maxLines = 1)
            }
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(6.dp))
                    .background(SenseColors.SenseGreenDark)
                    .padding(horizontal = 10.dp, vertical = 6.dp)
            ) {
                Text("Go", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}

private fun openSearch(context: Context) {
    val intents = listOf(
        Intent(Intent.ACTION_WEB_SEARCH),
        Intent(SearchManager.INTENT_ACTION_GLOBAL_SEARCH),
        Intent(Intent.ACTION_VIEW, Uri.parse("https://www.google.com"))
    )
    for (intent in intents) {
        try {
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(intent)
            return
        } catch (_: Exception) {
        }
    }
    Toast.makeText(context, "No search app available", Toast.LENGTH_SHORT).show()
}
