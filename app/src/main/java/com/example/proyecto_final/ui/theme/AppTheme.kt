package com.example.proyecto_final.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import androidx.compose.ui.graphics.Color
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.unit.sp


private val LightColors = lightColorScheme(
    primary =  Color(0xFF6D4C41),   // café
    onPrimary = Color(0xFFFFFFFF),
    secondary = Color(0xFFFFB74D),  // naranja suave
    tertiary =  Color(0xFFF48FB1),  // rosado pastel
)

private val DarkColors = darkColorScheme(
    primary =  Color(0xFFBCAAA4),
    onPrimary = Color(0xFF3E2723),
    secondary = Color(0xFFFFCC80),
    tertiary =  Color(0xFFF8BBD0),
)

@Composable
fun AppTheme(
    useDarkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = true,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val ctx = LocalContext.current
            if (useDarkTheme) dynamicDarkColorScheme(ctx) else dynamicLightColorScheme(ctx)
        }
        useDarkTheme -> DarkColors
        else -> LightColors
    }

    // Status bar a juego
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = colorScheme.primary.toArgb()
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !useDarkTheme
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography(
            titleLarge = Typography().titleLarge.copy(letterSpacing = 0.1.sp),
            headlineSmall = Typography().headlineSmall.copy(letterSpacing = 0.1.sp),
            bodyMedium = Typography().bodyMedium.copy(lineHeight = 20.sp),
        ),
        shapes = Shapes(
            extraSmall = RoundedCornerShape(8),
            small = RoundedCornerShape(12),
            medium = RoundedCornerShape(18),
            large = RoundedCornerShape(24)
        ),
        content = content
    )
}
