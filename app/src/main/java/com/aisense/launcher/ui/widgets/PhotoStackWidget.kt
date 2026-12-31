package com.aisense.launcher.ui.widgets

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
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
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.aisense.launcher.ui.theme.SenseColors
import kotlinx.coroutines.launch
import org.json.JSONArray
import java.io.File

@Composable
fun SenseAnalogPhotoStackWidget(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val storeFile = remember { File(context.filesDir, "photo_stack_widget.json") }
    var photos by remember { mutableStateOf(loadPhotoUris(storeFile)) }
    var index by remember { mutableIntStateOf(0) }
    val scope = rememberCoroutineScope()
    val offsetX = remember { Animatable(0f) }
    val rotation = remember { Animatable(0f) }

    val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenMultipleDocuments()) { uris ->
        if (uris.isNotEmpty()) {
            val resolver = context.contentResolver
            val kept = uris.take(12).mapNotNull { uri ->
                try {
                    resolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
                } catch (_: Exception) { }
                uri.toString()
            }
            if (kept.isNotEmpty()) {
                photos = kept
                index = 0
                savePhotoUris(storeFile, kept)
            }
        }
    }

    Box(modifier = modifier) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .clip(RoundedCornerShape(10.dp))
                .background(Color(0x33000000))
                .padding(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(Modifier.fillMaxWidth().weight(1f), contentAlignment = Alignment.Center) {
                if (photos.isEmpty()) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("Photo Stack", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        Spacer(Modifier.height(6.dp))
                        Text("Tap to choose photos", color = Color(0xFFDDDDDD), fontSize = 12.sp)
                        Spacer(Modifier.height(10.dp))
                        Box(
                            Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(SenseColors.SenseGreenDark)
                                .clickable { picker.launch(arrayOf("image/*")) }
                                .padding(horizontal = 14.dp, vertical = 8.dp)
                        ) { Text("Select photos", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.SemiBold) }
                    }
                } else {
                    // Back frames
                    Box(
                        Modifier
                            .fillMaxSize(0.86f)
                            .rotate(-6f)
                            .shadow(8.dp, RoundedCornerShape(4.dp))
                            .background(Color(0xFFF2F2F2), RoundedCornerShape(4.dp))
                    )
                    Box(
                        Modifier
                            .fillMaxSize(0.88f)
                            .rotate(4f)
                            .shadow(8.dp, RoundedCornerShape(4.dp))
                            .background(Color(0xFFFAFAFA), RoundedCornerShape(4.dp))
                    )

                    // Front photo
                    val photoUri = photos[index % photos.size]
                    Box(
                        modifier = Modifier
                            .fillMaxSize(0.92f)
                            .graphicsLayer {
                                translationX = offsetX.value
                                rotationZ = rotation.value
                            }
                            .shadow(10.dp, RoundedCornerShape(4.dp))
                            .background(Color.White, RoundedCornerShape(4.dp))
                            .border(1.dp, Color(0xFFE0E0E0), RoundedCornerShape(4.dp))
                            .padding(8.dp)
                            .clickable {
                                if (photos.size > 1) {
                                    scope.launch {
                                        offsetX.animateTo(420f, tween(180))
                                        rotation.animateTo(10f, tween(180))
                                        index = (index + 1) % photos.size
                                        offsetX.snapTo(-120f)
                                        rotation.snapTo(-6f)
                                        offsetX.animateTo(0f, tween(180))
                                        rotation.animateTo(0f, tween(180))
                                    }
                                } else {
                                    picker.launch(arrayOf("image/*"))
                                }
                            }
                    ) {
                        AsyncImage(
                            model = Uri.parse(photoUri),
                            contentDescription = "Photo",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize().clip(RoundedCornerShape(2.dp)).background(Color(0xFFDDDDDD))
                        )
                        Box(
                            Modifier
                                .align(Alignment.BottomEnd)
                                .padding(6.dp)
                                .clip(RoundedCornerShape(6.dp))
                                .background(Color(0x88000000))
                                .padding(horizontal = 6.dp, vertical = 3.dp)
                        ) {
                            Text("/", color = Color.White, fontSize = 10.sp)
                        }
                    }
                }
            }
            if (photos.isNotEmpty()) {
                Spacer(Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    SmallAction("Next") {
                        if (photos.size > 1) {
                            scope.launch {
                                offsetX.animateTo(420f, tween(180))
                                rotation.animateTo(10f, tween(180))
                                index = (index + 1) % photos.size
                                offsetX.snapTo(-120f)
                                rotation.snapTo(-6f)
                                offsetX.animateTo(0f, tween(180))
                                rotation.animateTo(0f, tween(180))
                            }
                        }
                    }
                    SmallAction("Photos") { picker.launch(arrayOf("image/*")) }
                }
            }
        }
    }
}

@Composable
private fun SmallAction(label: String, onClick: () -> Unit) {
    Box(
        Modifier
            .clip(RoundedCornerShape(8.dp))
            .background(Color(0xCC2A2E34))
            .border(1.dp, Color(0x44FFFFFF), RoundedCornerShape(8.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 6.dp)
    ) { Text(label, color = Color.White, fontSize = 11.sp) }
}

private fun loadPhotoUris(file: File): List<String> {
    return try {
        if (!file.exists()) return emptyList()
        val arr = JSONArray(file.readText())
        buildList { for (i in 0 until arr.length()) add(arr.getString(i)) }
    } catch (_: Exception) { emptyList() }
}

private fun savePhotoUris(file: File, uris: List<String>) {
    try {
        val arr = JSONArray()
        uris.forEach { arr.put(it) }
        file.writeText(arr.toString())
    } catch (_: Exception) { }
}
