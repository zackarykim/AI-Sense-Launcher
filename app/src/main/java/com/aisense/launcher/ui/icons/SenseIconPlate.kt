package com.aisense.launcher.ui.icons

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Shared Sense-style icon plate used by drawer and home icons.
 * Framed: smoked-glass plate with top highlight, bottom shadow, and light border.
 * Unframed: subtle translucent backing (keeps icon readable over wallpaper).
 */
@Composable
fun SenseIconPlate(
    framed: Boolean,
    modifier: Modifier = Modifier,
    size: Dp = 56.dp,
    shape: RoundedCornerShape = RoundedCornerShape(14.dp),
    content: @Composable BoxScope.() -> Unit
) {
    val bg = if (framed) {
        Brush.verticalGradient(
            listOf(Color(0x66F4F6F8), Color(0x2A3A3F47), Color(0x55202228))
        )
    } else {
        Brush.verticalGradient(listOf(Color(0x1FFFFFFF), Color(0x14FFFFFF)))
    }
    val borderBrush = if (framed) {
        Brush.verticalGradient(listOf(Color(0xAAFFFFFF), Color(0x33FFFFFF), Color(0x22000000)))
    } else {
        Brush.verticalGradient(listOf(Color(0x18FFFFFF), Color(0x10FFFFFF)))
    }
    Box(
        modifier = modifier
            .size(size)
            .clip(shape)
            .background(bg)
            .drawBehind {
                if (framed) {
                    // Top highlight
                    drawRect(
                        brush = Brush.verticalGradient(
                            colors = listOf(Color(0x55FFFFFF), Color(0x00FFFFFF)),
                            startY = 0f,
                            endY = this.size.height * 0.45f
                        )
                    )
                    // Bottom shadow
                    drawRect(
                        brush = Brush.verticalGradient(
                            colors = listOf(Color(0x00000000), Color(0x33000000)),
                            startY = this.size.height * 0.65f,
                            endY = this.size.height
                        )
                    )
                }
            }
            .border(1.dp, borderBrush, shape),
        contentAlignment = Alignment.Center,
        content = content
    )
}
