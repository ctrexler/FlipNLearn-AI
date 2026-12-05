package com.flipnlearn.ai.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

private val LightColors = lightColorScheme(
    primary = Color(0xFF3F51B5),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFE0E5FF),
    onPrimaryContainer = Color(0xFF0A1B5C),
    secondary = Color(0xFF00897B),
    onSecondary = Color.White,
    background = Color(0xFFF7F8FC),
    surface = Color(0xFFFFFFFF),
    surfaceVariant = Color(0xFFECEDF5),
    outlineVariant = Color(0xFFD0D4E4)
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFF9EB0FF),
    onPrimary = Color(0xFF0B1C5E),
    primaryContainer = Color(0xFF28398A),
    onPrimaryContainer = Color(0xFFE0E5FF),
    secondary = Color(0xFF4DB6AC),
    onSecondary = Color(0xFF003731),
    background = Color(0xFF10121A),
    surface = Color(0xFF181B26),
    surfaceVariant = Color(0xFF232736),
    outlineVariant = Color(0xFF363C52)
)

@Composable
fun FlipNLearnTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = true,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> DarkColors
        else -> LightColors
    }

    MaterialTheme(
        colorScheme = colorScheme,
        content = content
    )
}
