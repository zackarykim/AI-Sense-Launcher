package com.aisense.launcher.ui.theme

import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

object SenseColors {
    // AI Sense lime green accent
    val SenseGreen = Color(0xFF8BC34A)
    val SenseGreenDark = Color(0xFF558B2F)
    val SenseGreenLight = Color(0xFFA5D66A)
    val SenseGreenGlow = Color(0xFF7CB342)

    // Dock metallics
    val DockTop = Color(0xFF22252A)
    val DockMid = Color(0xFF121417)
    val DockBottom = Color(0xFF090A0C)
    val DockSpecular = Color(0x73FFFFFF)
    val DockSpecularFade = Color(0x0DFFFFFF)

    // Clock
    val ClockTopTop = Color(0xFFFFFFFF)
    val ClockTopBottom = Color(0xFFF3F4F6)
    val ClockBottomTop = Color(0xFFECEEF1)
    val ClockBottomBottom = Color(0xFFDFE2E6)
    val ClockText = Color(0xFF1C1E21)
    val ClockHinge = Color(0x4D000000)
    val HingePin = Color(0xFF555B61)
    val HingePinLight = Color(0xFF8A9098)

    // Surfaces
    val SmokedGlass = Color(0xEB111316)
    val PanelDark = Color(0xFF1A1D21)
    val PanelHeader = Color(0xFF2B2F34)
    val CardOffWhite = Color(0xFFF4F5F7)
    val DividerHairline = Color(0xFFD8DCE0)
    val TextPrimary = Color(0xFFF2F2F2)
    val TextSecondary = Color(0xFFB8BDC2)
    val TextDark = Color(0xFF2A2D31)

    // Weather
    val SunYellow = Color(0xFFFFD54F)
    val SunOrange = Color(0xFFFFA726)
    val CloudLight = Color(0xFFF5F7FA)
    val CloudMid = Color(0xFFD7DDE3)
    val CloudDark = Color(0xFF9AA3AD)
    val RainBlue = Color(0xFF8EC5FF)
}

object SenseGradients {
    val dockBody = Brush.verticalGradient(
        listOf(SenseColors.DockTop, SenseColors.DockMid, SenseColors.DockBottom)
    )
    val clockTopHalf = Brush.verticalGradient(
        listOf(SenseColors.ClockTopTop, SenseColors.ClockTopBottom)
    )
    val clockBottomHalf = Brush.verticalGradient(
        listOf(SenseColors.ClockBottomTop, SenseColors.ClockBottomBottom)
    )
    val phoneButton = Brush.verticalGradient(
        listOf(Color(0xFF3A3F46), Color(0xFF2A2E34), Color(0xFF16181C))
    )
    val headerMetal = Brush.verticalGradient(
        listOf(Color(0xFF3A3E44), Color(0xFF25282D), Color(0xFF1A1D21))
    )
    val greenGloss = Brush.verticalGradient(
        listOf(SenseColors.SenseGreenLight, SenseColors.SenseGreen, SenseColors.SenseGreenDark)
    )
    val toggleOff = Brush.verticalGradient(
        listOf(Color(0xFF3A3E44), Color(0xFF1C1F23))
    )
}

fun brushedMetal(dark: Boolean = true): Brush = if (dark) {
    Brush.verticalGradient(
        0.0f to Color(0xFF3C4046),
        0.08f to Color(0xFF2A2D33),
        0.5f to Color(0xFF1E2126),
        0.92f to Color(0xFF15171B),
        1.0f to Color(0xFF0F1114)
    )
} else {
    Brush.verticalGradient(
        listOf(Color(0xFFF8F8F8), Color(0xFFE8EAED), Color(0xFFDADDE1))
    )
}

