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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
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

    fun persist(list: List<String>) {
        photos = list
        if (index >= list.size) index = (list.size - 1).coerceAtLeast(0)
        savePhotoUris(storeFile, list)
    }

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
                persist(kept)
                index = 0
            }
        }
    }

    fun animateTo(nextIndex: Int) {
        if (photos.isEmpty()) return
        val safeNext = ((nextIndex % photos.size) + photos.size) % photos.size
        scope.launch {
            offsetX.animateTo(420f, tween(160))
            rotation.animateTo(10f, tween(160))
            index = safeNext
            offsetX.snapTo(-120f)
            rotation.snapTo(-6f)
            offsetX.animateTo(0f, tween(160))
            rotation.animateTo(0f, tween(160))
        }
    }

    Box(modifier = modifier) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .clip(RoundedCornerShape(10.dp))
                .background(Color(0x4422252A))
                .border(1.dp, Color(0x44FFFFFF), RoundedCornerShape(10.dp))
                .padding(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(Modifier.fillMaxWidth().weight(1f), contentAlignment = Alignment.Center) {
                if (photos.isEmpty()) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("Photo Stack", color = Color.White, fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
                        Spacer(Modifier.height(6.dp))
                        Text("Tap to choose photos", color = Color(0xFFD6DADD), fontSize = 12.sp)
                        Spacer(Modifier.height(10.dp))
                        Box(
                            Modifier
                                .height(34.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(Color(0xFF3A3F46))
                                .border(1.dp, Color(0xFF7DBA2F), RoundedCornerShape(8.dp))
                                .clickable { picker.launch(arrayOf("image/*")) }
                                .padding(horizontal = 14.dp),
                            contentAlignment = Alignment.Center
                        ) { Text("Select photos", color = Color(0xFFA6D84A), fontSize = 12.sp, fontWeight = FontWeight.SemiBold) }
                    }
                } else {
                    Box(
                        Modifier
                            .fillMaxSize(0.84f)
                            .rotate(-7f)
                            .shadow(6.dp, RoundedCornerShape(3.dp))
                            .background(Color(0xFFF1F1F1), RoundedCornerShape(3.dp))
                            .border(1.dp, Color(0xFFD8D8D8), RoundedCornerShape(3.dp))
                    )
                    Box(
                        Modifier
                            .fillMaxSize(0.87f)
                            .rotate(5f)
                            .shadow(6.dp, RoundedCornerShape(3.dp))
                            .background(Color(0xFFFAFAFA), RoundedCornerShape(3.dp))
                            .border(1.dp, Color(0xFFD8D8D8), RoundedCornerShape(3.dp))
                    )

                    val safeIndex = if (photos.isEmpty()) 0 else index % photos.size
                    val photoUri = photos[safeIndex]
                    Box(
                        modifier = Modifier
                            .fillMaxSize(0.92f)
                            .graphicsLayer {
                                translationX = offsetX.value
                                rotationZ = rotation.value
                            }
                            .shadow(10.dp, RoundedCornerShape(3.dp))
                            .background(Color.White, RoundedCornerShape(3.dp))
                            .border(1.dp, Color(0xFFDDDDDD), RoundedCornerShape(3.dp))
                            .padding(start = 8.dp, top = 8.dp, end = 8.dp, bottom = 18.dp)
                            .clickable {
                                try {
                                    val uri = Uri.parse(photoUri)
                                    val intent = Intent(Intent.ACTION_VIEW).apply {
                                        setDataAndType(uri, "image/*")
                                        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                                    }
                                    context.startActivity(intent)
                                } catch (_: Exception) {
                                    try {
                                        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(photoUri)).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
                                    } catch (_: Exception) {
                                        android.widget.Toast.makeText(context, "Unable to open photo", android.widget.Toast.LENGTH_SHORT).show()
                                    }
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
                            Text("${safeIndex + 1}/${photos.size}", color = Color.White, fontSize = 10.sp)
                        }
                    }
                }
            }
            if (photos.isNotEmpty()) {
                Spacer(Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    SmallAction("Prev") { if (photos.size > 1) animateTo(index - 1) }
                    SmallAction("Next") { if (photos.size > 1) animateTo(index + 1) }
                    SmallAction("Replace") { picker.launch(arrayOf("image/*")) }
                    SmallAction("Remove") {
                        val safeIndex = if (photos.isEmpty()) 0 else index % photos.size
                        val next = photos.toMutableList().also { if (it.isNotEmpty()) it.removeAt(safeIndex) }
                        persist(next)
                    }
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
            .padding(horizontal = 8.dp, vertical = 6.dp)
    ) { Text(label, color = Color.White, fontSize = 10.sp) }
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
