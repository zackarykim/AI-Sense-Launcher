package com.aisense.launcher.ui.widgets

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.media.MediaMetadata
import android.media.session.MediaController
import android.media.session.MediaSessionManager
import android.media.session.PlaybackState
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import android.view.KeyEvent
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aisense.launcher.service.MediaNotificationListener
import com.aisense.launcher.ui.theme.SenseColors

@Composable
fun SenseMusicControllerWidget(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    var controller by remember { mutableStateOf<MediaController?>(null) }
    var title by remember { mutableStateOf("No music playing") }
    var artist by remember { mutableStateOf("Play music to see controls") }
    var isPlaying by remember { mutableStateOf(false) }
    var art by remember { mutableStateOf<android.graphics.Bitmap?>(null) }
    var hasAccess by remember { mutableStateOf(hasNotificationAccess(context)) }

    fun refresh() {
        hasAccess = hasNotificationAccess(context)
        val c = getActiveController(context)
        controller = c
        val meta = c?.metadata
        title = meta?.getString(MediaMetadata.METADATA_KEY_TITLE)
            ?: meta?.getString(MediaMetadata.METADATA_KEY_DISPLAY_TITLE)
            ?: "No music playing"
        artist = meta?.getString(MediaMetadata.METADATA_KEY_ARTIST)
            ?: meta?.getString(MediaMetadata.METADATA_KEY_ALBUM)
            ?: if (hasAccess) "Play music to see controls" else "Grant notification access"
        isPlaying = c?.playbackState?.state == PlaybackState.STATE_PLAYING
        art = meta?.getBitmap(MediaMetadata.METADATA_KEY_ALBUM_ART)
            ?: meta?.getBitmap(MediaMetadata.METADATA_KEY_ART)
    }

    DisposableEffect(context) {
        refresh()
        val handler = Handler(Looper.getMainLooper())
        val runnable = object : Runnable {
            override fun run() {
                refresh()
                handler.postDelayed(this, 1500L)
            }
        }
        handler.postDelayed(runnable, 1500L)
        onDispose { handler.removeCallbacks(runnable) }
    }

    Row(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(Brush.verticalGradient(listOf(Color(0xD82A2E34), Color(0xEE14171B))))
            .border(1.dp, Color(0x55FFFFFF), RoundedCornerShape(10.dp))
            .padding(10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        val openMusicApp = {
            val pkg = controller?.packageName
            val launch = if (!pkg.isNullOrBlank()) context.packageManager.getLaunchIntentForPackage(pkg) else null
            try {
                if (launch != null) {
                    launch.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    context.startActivity(launch)
                } else {
                    val fallback = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_APP_MUSIC).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    context.startActivity(fallback)
                }
            } catch (_: Exception) {
                try {
                    context.startActivity(Intent(Intent.ACTION_VIEW).setData(android.net.Uri.parse("market://search?q=music&c=apps")).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
                } catch (_: Exception) {
                    android.widget.Toast.makeText(context, "No music app available", android.widget.Toast.LENGTH_SHORT).show()
                }
            }
        }

        // Album art
        Box(
            modifier = Modifier
                .size(60.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(Color(0xFF343940))
                .border(1.dp, Color(0x66FFFFFF), RoundedCornerShape(8.dp))
                .clickable { openMusicApp() },
            contentAlignment = Alignment.Center
        ) {
            val bmp = art
            if (bmp != null) {
                Image(bitmap = bmp.asImageBitmap(), contentDescription = "Album art", contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
            } else {
                Text("♫", color = Color(0xFFD8DDE3), fontSize = 22.sp)
            }
        }

        Spacer(Modifier.width(10.dp))

        Column(Modifier.weight(1f).clickable { openMusicApp() }) {
            Text(title, color = Color(0xFFFFFFFF), fontSize = 13.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Spacer(Modifier.height(2.dp))
            Text(artist, color = Color(0xFFC2C8D0), fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
            if (!hasAccess) {
                Spacer(Modifier.height(4.dp))
                Text(
                    "Enable notification access",
                    color = SenseColors.SenseGreen,
                    fontSize = 10.sp,
                    modifier = Modifier.clickable {
                        try { context.startActivity(Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) } catch (_: Exception) {}
                    }
                )
            } else if (controller == null) {
                Spacer(Modifier.height(4.dp))
                Text("No active media session", color = Color(0xFF999999), fontSize = 10.sp)
            }
        }

        Spacer(Modifier.width(8.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
            TransportButton("<") { sendMediaAction(context, controller, KeyEvent.KEYCODE_MEDIA_PREVIOUS) }
            TransportButton(if (isPlaying) "II" else ">", highlighted = true) {
                val action = if (isPlaying) KeyEvent.KEYCODE_MEDIA_PAUSE else KeyEvent.KEYCODE_MEDIA_PLAY
                sendMediaAction(context, controller, action)
            }
            TransportButton(">I") { sendMediaAction(context, controller, KeyEvent.KEYCODE_MEDIA_NEXT) }
        }
    }
}

@Composable
private fun TransportButton(symbol: String, highlighted: Boolean = false, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .size(34.dp)
            .clip(RoundedCornerShape(9.dp))
            .background(
                Brush.verticalGradient(
                    if (highlighted) listOf(Color(0xFF6A7078), Color(0xFF3D4249), Color(0xFF2A2F35))
                    else listOf(Color(0xFF5A5F66), Color(0xFF34383E), Color(0xFF23272D))
                )
            )
            .border(1.dp, Brush.verticalGradient(listOf(Color(0x77FFFFFF), Color(0x18FFFFFF))), RoundedCornerShape(9.dp))
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(symbol, color = if (highlighted) Color(0xFFA6D84A) else Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
    }
}

private fun hasNotificationAccess(context: Context): Boolean {
    val enabled = Settings.Secure.getString(context.contentResolver, "enabled_notification_listeners") ?: return false
    val me = ComponentName(context, MediaNotificationListener::class.java).flattenToString()
    return enabled.contains(me) || enabled.contains(context.packageName)
}

private fun getActiveController(context: Context): MediaController? {
    return try {
        val mgr = context.getSystemService(Context.MEDIA_SESSION_SERVICE) as MediaSessionManager
        val component = ComponentName(context, MediaNotificationListener::class.java)
        val sessions = mgr.getActiveSessions(component)
        sessions.firstOrNull { it.playbackState?.state == PlaybackState.STATE_PLAYING } ?: sessions.firstOrNull()
    } catch (_: SecurityException) {
        null
    } catch (_: Exception) {
        null
    }
}

private fun sendMediaAction(context: Context, controller: MediaController?, keyCode: Int) {
    try {
        if (controller != null) {
            when (keyCode) {
                KeyEvent.KEYCODE_MEDIA_PLAY -> controller.transportControls.play()
                KeyEvent.KEYCODE_MEDIA_PAUSE -> controller.transportControls.pause()
                KeyEvent.KEYCODE_MEDIA_NEXT -> controller.transportControls.skipToNext()
                KeyEvent.KEYCODE_MEDIA_PREVIOUS -> controller.transportControls.skipToPrevious()
                else -> {
                    val down = KeyEvent(KeyEvent.ACTION_DOWN, keyCode)
                    val up = KeyEvent(KeyEvent.ACTION_UP, keyCode)
                    controller.dispatchMediaButtonEvent(down)
                    controller.dispatchMediaButtonEvent(up)
                }
            }
            return
        }
    } catch (_: Exception) { }

    // Fallback: send to system
    try {
        val audio = context.getSystemService(Context.AUDIO_SERVICE) as android.media.AudioManager
        val down = KeyEvent(KeyEvent.ACTION_DOWN, keyCode)
        val up = KeyEvent(KeyEvent.ACTION_UP, keyCode)
        audio.dispatchMediaKeyEvent(down)
        audio.dispatchMediaKeyEvent(up)
    } catch (_: Exception) { }
}
