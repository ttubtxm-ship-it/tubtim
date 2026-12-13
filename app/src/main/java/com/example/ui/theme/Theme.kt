package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val LightColors = lightColorScheme(
    primary = TerracottaPrimary,
    onPrimary = Color.White,
    primaryContainer = PeachContainer,
    onPrimaryContainer = OnPeachContainer,
    secondary = SageTealSecondary,
    onSecondary = Color.White,
    secondaryContainer = MintContainer,
    onSecondaryContainer = OnMintContainer,
    tertiary = WarmAmberTertiary,
    onTertiary = Color.White,
    tertiaryContainer = AmberContainer,
    onTertiaryContainer = OnAmberContainer,
    background = CreamBackground,
    onBackground = WarmInk,
    surface = CreamSurface,
    onSurface = WarmInk,
    surfaceVariant = CreamSurfaceContainer,
    onSurfaceVariant = WarmInkVariant,
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = CreamSurfaceLow,
    surfaceContainer = CreamSurfaceContainer,
    surfaceContainerHigh = CreamSurfaceHigh,
    outline = WarmOutline,
    outlineVariant = WarmOutlineVariant,
    error = StatusUrgent,
    onError = Color.White,
    errorContainer = StatusUrgentBg,
    onErrorContainer = StatusUrgent
)

private val DarkColors = darkColorScheme(
    primary = TerracottaLight,
    onPrimary = TerracottaDark,
    primaryContainer = DarkPeachContainer,
    onPrimaryContainer = PeachContainer,
    secondary = SageTealLight,
    onSecondary = OnMintContainer,
    secondaryContainer = DarkMintContainer,
    onSecondaryContainer = MintContainer,
    tertiary = Color(0xFFFFCA80),
    onTertiary = OnAmberContainer,
    tertiaryContainer = DarkAmberContainer,
    onTertiaryContainer = AmberContainer,
    background = DarkBackground,
    onBackground = DarkOnSurface,
    surface = DarkSurface,
    onSurface = DarkOnSurface,
    surfaceVariant = DarkSurfaceContainer,
    onSurfaceVariant = DarkOnSurfaceVariant,
    surfaceContainerLowest = Color(0xFF140E0B),
    surfaceContainerLow = DarkSurface,
    surfaceContainer = DarkSurfaceContainer,
    surfaceContainerHigh = DarkSurfaceHigh,
    outline = DarkOutline,
    outlineVariant = DarkSurfaceHigh
)

private val MeowCareShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(30.dp)
)

@Composable
fun MeowCareTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColors else LightColors

    MaterialTheme(
        colorScheme = colorScheme,
        typography = MeowCareTypography,
        shapes = MeowCareShapes,
        content = content
    )
}
