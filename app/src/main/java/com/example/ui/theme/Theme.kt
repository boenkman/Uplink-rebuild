package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.example.model.ThemeMode

@Composable
fun UplinkTheme(
    themeMode: ThemeMode = ThemeMode.CYBER_CYAN,
    content: @Composable () -> Unit
) {
    val colorScheme = when (themeMode) {
        ThemeMode.CYBER_CYAN -> darkColorScheme(
            primary = CyberCyanPrimary,
            onPrimary = CyberCyanBackground,
            secondary = CyberCyanSecondary,
            onSecondary = CyberCyanBackground,
            tertiary = CyberCyanTertiary,
            background = CyberCyanBackground,
            onBackground = CyberCyanText,
            surface = CyberCyanSurface,
            onSurface = CyberCyanText,
            surfaceVariant = CyberCyanSurfaceVariant,
            onSurfaceVariant = CyberCyanTextDim,
            outline = CyberCyanOutline
        )
        ThemeMode.PHOSPHOR_AMBER -> darkColorScheme(
            primary = AmberPrimary,
            onPrimary = AmberBackground,
            secondary = AmberSecondary,
            onSecondary = AmberBackground,
            tertiary = AmberTertiary,
            background = AmberBackground,
            onBackground = AmberText,
            surface = AmberSurface,
            onSurface = AmberText,
            surfaceVariant = AmberSurfaceVariant,
            onSurfaceVariant = AmberTextDim,
            outline = AmberOutline
        )
        ThemeMode.MATRIX_GREEN -> darkColorScheme(
            primary = GreenPrimary,
            onPrimary = GreenBackground,
            secondary = GreenSecondary,
            onSecondary = GreenBackground,
            tertiary = GreenTertiary,
            background = GreenBackground,
            onBackground = GreenText,
            surface = GreenSurface,
            onSurface = GreenText,
            surfaceVariant = GreenSurfaceVariant,
            onSurfaceVariant = GreenTextDim,
            outline = GreenOutline
        )
        ThemeMode.CRIMSON_ALERT -> darkColorScheme(
            primary = RedPrimary,
            onPrimary = RedBackground,
            secondary = RedSecondary,
            onSecondary = RedBackground,
            tertiary = RedTertiary,
            background = RedBackground,
            onBackground = RedText,
            surface = RedSurface,
            onSurface = RedText,
            surfaceVariant = RedSurfaceVariant,
            onSurfaceVariant = RedTextDim,
            outline = RedOutline
        )
        ThemeMode.ICE_WHITE -> darkColorScheme(
            primary = CyberCyanPrimary,
            onPrimary = CyberCyanBackground,
            secondary = CyberCyanSecondary,
            onSecondary = CyberCyanBackground,
            tertiary = CyberCyanTertiary,
            background = CyberCyanBackground,
            onBackground = CyberCyanText,
            surface = CyberCyanSurface,
            onSurface = CyberCyanText,
            surfaceVariant = CyberCyanSurfaceVariant,
            onSurfaceVariant = CyberCyanTextDim,
            outline = CyberCyanOutline
        )
    }

    val typography = Typography(
        displayLarge = TextStyle(
            fontFamily = FontFamily.Monospace,
            fontWeight = FontWeight.Bold,
            fontSize = 28.sp,
            letterSpacing = 1.sp
        ),
        displayMedium = TextStyle(
            fontFamily = FontFamily.Monospace,
            fontWeight = FontWeight.Bold,
            fontSize = 22.sp,
            letterSpacing = 0.8.sp
        ),
        titleLarge = TextStyle(
            fontFamily = FontFamily.Monospace,
            fontWeight = FontWeight.Bold,
            fontSize = 18.sp,
            letterSpacing = 0.5.sp
        ),
        titleMedium = TextStyle(
            fontFamily = FontFamily.Monospace,
            fontWeight = FontWeight.SemiBold,
            fontSize = 15.sp,
            letterSpacing = 0.5.sp
        ),
        bodyLarge = TextStyle(
            fontFamily = FontFamily.Monospace,
            fontWeight = FontWeight.Normal,
            fontSize = 14.sp,
            letterSpacing = 0.25.sp
        ),
        bodyMedium = TextStyle(
            fontFamily = FontFamily.Monospace,
            fontWeight = FontWeight.Normal,
            fontSize = 12.sp,
            letterSpacing = 0.25.sp
        ),
        labelLarge = TextStyle(
            fontFamily = FontFamily.Monospace,
            fontWeight = FontWeight.Bold,
            fontSize = 13.sp,
            letterSpacing = 0.5.sp
        ),
        labelMedium = TextStyle(
            fontFamily = FontFamily.Monospace,
            fontWeight = FontWeight.Medium,
            fontSize = 11.sp,
            letterSpacing = 0.4.sp
        ),
        labelSmall = TextStyle(
            fontFamily = FontFamily.Monospace,
            fontWeight = FontWeight.Medium,
            fontSize = 9.sp,
            letterSpacing = 0.3.sp
        )
    )

    MaterialTheme(
        colorScheme = colorScheme,
        typography = typography,
        content = content
    )
}
