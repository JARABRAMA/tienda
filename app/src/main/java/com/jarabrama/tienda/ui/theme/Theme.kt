package com.jarabrama.tienda.ui.theme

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
    primary = TiendaPrimaryDark,
    onPrimary = TiendaOnPrimaryDark,
    primaryContainer = TiendaPrimaryContainerDark,
    onPrimaryContainer = TiendaOnPrimaryContainerDark,
    secondary = TiendaPrimaryDark,
    onSecondary = TiendaOnPrimaryDark,
    secondaryContainer = TiendaPrimaryContainerDark,
    onSecondaryContainer = TiendaOnPrimaryContainerDark,
    background = TiendaBackgroundDark,
    onBackground = TiendaOnBackgroundDark,
    surface = TiendaBackgroundDark,
    onSurface = TiendaOnSurfaceDark,
    surfaceVariant = TiendaBackgroundDark,
    onSurfaceVariant = TiendaOnSurfaceVariantDark,
    surfaceContainerLowest = TiendaSurfaceContainerLowestDark,
    outline = TiendaOutlineDark,
    outlineVariant = TiendaOutlineVariantDark,
)

private val LightColorScheme = lightColorScheme(
    primary = TiendaPrimary,
    onPrimary = TiendaOnPrimary,
    primaryContainer = TiendaPrimaryContainer,
    onPrimaryContainer = TiendaOnPrimaryContainer,
    secondary = TiendaPrimaryContainer,
    onSecondary = TiendaOnPrimary,
    secondaryContainer = TiendaPrimaryContainer,
    onSecondaryContainer = TiendaOnPrimaryContainer,
    background = TiendaBackground,
    onBackground = TiendaOnBackground,
    surface = TiendaBackground,
    onSurface = TiendaOnSurface,
    surfaceVariant = TiendaBackground,
    onSurfaceVariant = TiendaOnSurfaceVariant,
    surfaceContainerLowest = TiendaSurfaceContainerLowest,
    outline = TiendaOutline,
    outlineVariant = TiendaOutlineVariant,
)

@Composable
fun TiendaTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    // Dynamic color is available on Android 12+, but keep it off so the store palette is used.
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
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
