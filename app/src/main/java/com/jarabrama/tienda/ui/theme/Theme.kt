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
    secondary = TiendaSecondaryDark,
    onSecondary = TiendaOnSecondaryDark,
    secondaryContainer = TiendaSecondaryContainerDark,
    onSecondaryContainer = TiendaOnSecondaryContainerDark,
    tertiary = TiendaTertiaryDark,
    onTertiary = TiendaOnTertiaryDark,
    tertiaryContainer = TiendaTertiaryContainerDark,
    onTertiaryContainer = TiendaOnTertiaryContainerDark,
    error = TiendaErrorDark,
    onError = TiendaOnErrorDark,
    errorContainer = TiendaErrorContainerDark,
    onErrorContainer = TiendaOnErrorContainerDark,
    background = TiendaBackgroundDark,
    onBackground = TiendaOnBackgroundDark,
    surface = TiendaBackgroundDark,
    onSurface = TiendaOnSurfaceDark,
    surfaceVariant = TiendaSurfaceVariantDark,
    onSurfaceVariant = TiendaOnSurfaceVariantDark,
    surfaceContainerLowest = TiendaSurfaceContainerLowestDark,
    surfaceContainerLow = TiendaSurfaceContainerLowDark,
    surfaceContainer = TiendaSurfaceContainerDark,
    surfaceContainerHigh = TiendaSurfaceContainerHighDark,
    outline = TiendaOutlineDark,
    outlineVariant = TiendaOutlineVariantDark,
)

private val LightColorScheme = lightColorScheme(
    primary = TiendaPrimary,
    onPrimary = TiendaOnPrimary,
    primaryContainer = TiendaPrimaryContainer,
    onPrimaryContainer = TiendaOnPrimaryContainer,
    secondary = TiendaSecondary,
    onSecondary = TiendaOnSecondary,
    secondaryContainer = TiendaSecondaryContainer,
    onSecondaryContainer = TiendaOnSecondaryContainer,
    tertiary = TiendaTertiary,
    onTertiary = TiendaOnTertiary,
    tertiaryContainer = TiendaTertiaryContainer,
    onTertiaryContainer = TiendaOnTertiaryContainer,
    error = TiendaError,
    onError = TiendaOnError,
    errorContainer = TiendaErrorContainer,
    onErrorContainer = TiendaOnErrorContainer,
    background = TiendaBackground,
    onBackground = TiendaOnBackground,
    surface = TiendaBackground,
    onSurface = TiendaOnSurface,
    surfaceVariant = TiendaSurfaceVariant,
    onSurfaceVariant = TiendaOnSurfaceVariant,
    surfaceContainerLowest = TiendaSurfaceContainerLowest,
    surfaceContainerLow = TiendaSurfaceContainerLow,
    surfaceContainer = TiendaSurfaceContainer,
    surfaceContainerHigh = TiendaSurfaceContainerHigh,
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
