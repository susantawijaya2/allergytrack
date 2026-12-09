package com.example.allergytrack.ui.theme

import android.os.Build
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

private val LightColorScheme = lightColorScheme(
    primary = AllergyColors.Primary,
    onPrimary = Color.White,
    primaryContainer = AllergyColors.PrimaryContainer,
    onPrimaryContainer = AllergyColors.Ink,
    secondary = AllergyColors.Primary,
    onSecondary = Color.White,
    secondaryContainer = AllergyColors.PrimaryContainer,
    onSecondaryContainer = AllergyColors.Ink,
    background = AllergyColors.Surface,
    onBackground = AllergyColors.Ink,
    surface = AllergyColors.Surface,
    onSurface = AllergyColors.Ink,
    surfaceVariant = AllergyColors.SurfaceSoft,
    onSurfaceVariant = AllergyColors.Muted,
    outline = AllergyColors.Muted,
    outlineVariant = AllergyColors.Border,
    error = AllergyColors.Error,
    onError = Color.White
)

private val DarkColorScheme = darkColorScheme(
    primary = Color(0xFFC8BEFF),
    onPrimary = Color(0xFF25205D),
    primaryContainer = AllergyColors.Primary,
    onPrimaryContainer = Color.White,
    background = Color(0xFF17161E),
    onBackground = Color(0xFFF4F1FA),
    surface = Color(0xFF211F2B),
    onSurface = Color(0xFFF4F1FA),
    surfaceVariant = Color(0xFF302D3C),
    onSurfaceVariant = Color(0xFFCBC6D7),
    outline = Color(0xFF9B95AC),
    outlineVariant = Color(0xFF484252)
)

@Composable
fun AllergyTrackTheme(
    // The approved Figma design uses a fixed light palette.
    darkTheme: Boolean = false,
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
        shapes = AllergyShapes,
        content = content
    )
}
