package com.example.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext

private val CinemaDarkColorScheme = darkColorScheme(
    primary = CinemaRed,
    secondary = CinemaRedLight,
    tertiary = GoldStar,
    background = CinemaBlack,
    surface = CinemaDarkGray,
    onPrimary = PureWhite,
    onSecondary = PureWhite,
    onTertiary = CinemaBlack,
    onBackground = PureWhite,
    onSurface = PureWhite,
    surfaceVariant = CinemaCardBg,
    onSurfaceVariant = PureWhite
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = true, // Force dark mode for premium video portal theme
    dynamicColor: Boolean = false, // Set to false to preserve our custom red theme branding
    content: @Composable () -> Unit,
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            dynamicDarkColorScheme(context)
        }
        else -> CinemaDarkColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
