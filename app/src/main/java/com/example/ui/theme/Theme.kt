package com.example.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext

private val DarkColorScheme = darkColorScheme(
    primary = EditorialPrimaryDark,
    secondary = EditorialSecondaryDark,
    tertiary = EditorialTertiaryDark,
    background = EditorialBackgroundDark,
    surface = EditorialSurfaceDark,
    surfaceVariant = EditorialSurfaceVariantDark,
    onPrimary = androidx.compose.ui.graphics.Color(0xFF21005D),
    onSecondary = androidx.compose.ui.graphics.Color(0xFFFCF8F7),
    onBackground = androidx.compose.ui.graphics.Color(0xFFFCF8F7),
    onSurface = androidx.compose.ui.graphics.Color(0xFFFCF8F7),
    outline = EditorialOutline
)

private val LightColorScheme = lightColorScheme(
    primary = EditorialPrimary,
    secondary = EditorialSecondary,
    tertiary = EditorialTertiary,
    background = EditorialBackground,
    surface = EditorialSurface,
    surfaceVariant = EditorialSurfaceVariant,
    onPrimary = androidx.compose.ui.graphics.Color.White,
    onSecondary = androidx.compose.ui.graphics.Color.White,
    onBackground = androidx.compose.ui.graphics.Color(0xFF1D1B20),
    onSurface = androidx.compose.ui.graphics.Color(0xFF1D1B20),
    outline = EditorialOutline
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    // Keep dynamic color disabled to showcase our gorgeous designed slate-indigo theme by default
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit,
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
