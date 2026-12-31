package com.htc.launcher.ui.drawer

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.drawable.Drawable
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.htc.launcher.ui.theme.SenseColors
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

data class AppEntry(
    val label: String,
    val packageName: String,
    val componentName: String,
    val icon: Drawable?
)

suspend fun loadLaunchableApps(context: Context, hidden: Set<String>): List<AppEntry> = withContext(Dispatchers.IO) {
    val pm = context.packageManager
    val intent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
    val activities = pm.queryIntentActivities(intent, 0)
    activities.mapNotNull { ri ->
        val cn = ComponentName(ri.activityInfo.packageName, ri.activityInfo.name).flattenToString()
        if (cn in hidden) return@mapNotNull null
        val label = ri.loadLabel(pm)?.toString() ?: ri.activityInfo.packageName
        val icon = try { ri.loadIcon(pm) } catch (_: Exception) { null }
        AppEntry(label, ri.activityInfo.packageName, cn, icon)
    }.sortedBy { it.label.lowercase() }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun SenseAppDrawer(
    apps: List<AppEntry>,
    paginated: Boolean,
    onToggleLayout: () -> Unit,
    onAppClick: (AppEntry) -> Unit,
    onAppLongPress: (AppEntry) -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xF2111316), Color(0xF81A1D21), Color(0xFC111316))
                )
            )
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        Column(Modifier.fillMaxSize()) {
            // Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(
                            listOf(Color(0xFF3A3E44), Color(0xFF25282D), Color(0xFF1A1D21))
                        )
                    )
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "All apps",
                    color = Color.White,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f)
                )
                TextButton(onClick = onToggleLayout) {
                    Text(if (paginated) "List" else "Pages", color = SenseColors.HtcGreen)
                }
                TextButton(onClick = onClose) {
                    Text("Close", color = Color(0xFFDDDDDD))
                }
            }

            if (apps.isEmpty()) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("Loading apps...", color = Color(0xFFBBBBBB))
                }
            } else if (paginated) {
                val pageSize = 16
                val pages = apps.chunked(pageSize)
                val pagerState = rememberPagerState(pageCount = { pages.size.coerceAtLeast(1) })
                Column(Modifier.fillMaxSize()) {
                    HorizontalPager(state = pagerState, modifier = Modifier.weight(1f)) { page ->
                        val pageApps = pages.getOrNull(page).orEmpty()
                        LazyVerticalGrid(
                            columns = GridCells.Fixed(4),
                            contentPadding = PaddingValues(12.dp),
                            verticalArrangement = Arrangement.spacedBy(14.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxSize()
                        ) {
                            items(pageApps, key = { it.componentName }) { entry ->
                                DrawerAppIcon(entry, onAppClick, onAppLongPress)
                            }
                        }
                    }
                    // page dots
                    Row(
                        Modifier.fillMaxWidth().padding(8.dp),
                        horizontalArrangement = Arrangement.Center
                    ) {
                        repeat(pages.size) { i ->
                            val active = pagerState.currentPage == i
                            Box(
                                Modifier
                                    .padding(3.dp)
                                    .size(if (active) 8.dp else 6.dp)
                                    .clip(RoundedCornerShape(50))
                                    .background(if (active) SenseColors.HtcGreen else Color(0x66FFFFFF))
                            )
                        }
                    }
                }
            } else {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(4),
                    contentPadding = PaddingValues(12.dp, 12.dp, 12.dp, 24.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(apps, key = { it.componentName }) { entry ->
                        DrawerAppIcon(entry, onAppClick, onAppLongPress)
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun DrawerAppIcon(
    entry: AppEntry,
    onClick: (AppEntry) -> Unit,
    onLongClick: (AppEntry) -> Unit
) {
    Column(
        modifier = Modifier
            .combinedClickable(onClick = { onClick(entry) }, onLongClick = { onLongClick(entry) })
            .padding(4.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(56.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(Color(0x18FFFFFF)),
            contentAlignment = Alignment.Center
        ) {
            if (entry.icon != null) {
                AndroidView(
                    factory = { ctx ->
                        android.widget.ImageView(ctx).apply {
                            setImageDrawable(entry.icon)
                            scaleType = android.widget.ImageView.ScaleType.FIT_CENTER
                        }
                    },
                    modifier = Modifier.size(50.dp)
                )
            } else {
                Text("?", color = Color.White)
            }
        }
        Spacer(Modifier.height(4.dp))
        Text(
            text = entry.label,
            color = Color(0xFFF0F0F0),
            fontSize = 11.sp,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center,
            lineHeight = 13.sp
        )
    }
}
