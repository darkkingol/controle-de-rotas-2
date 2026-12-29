package com.controlederotas2.app.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val LightColors = lightColorScheme(
    primary = RoadYellow,
    onPrimary = Ink,
    primaryContainer = ColorTokens.YellowContainerLight,
    onPrimaryContainer = ColorTokens.YellowOnContainerLight,
    secondary = Asphalt700,
    onSecondary = Lane,
    secondaryContainer = ColorTokens.AsphaltContainerLight,
    onSecondaryContainer = Asphalt900,
    tertiary = ColorTokens.Success,
    onTertiary = Lane,
    tertiaryContainer = ColorTokens.SuccessContainer,
    onTertiaryContainer = ColorTokens.SuccessOnContainer,
    error = LoginError,
    onError = Lane,
    errorContainer = LoginErrorContainer,
    onErrorContainer = LoginErrorText,
    background = Paper,
    onBackground = Ink,
    surface = Card,
    onSurface = Ink,
    surfaceVariant = ColorTokens.SurfaceVariantLight,
    onSurfaceVariant = Muted,
    outline = ColorTokens.OutlineLight,
    outlineVariant = Line
)

private val DarkColors = darkColorScheme(
    primary = RoadYellow,
    onPrimary = Ink,
    primaryContainer = ColorTokens.YellowContainerDark,
    onPrimaryContainer = ColorTokens.YellowOnContainerDark,
    secondary = ColorTokens.SecondaryDark,
    onSecondary = Asphalt800,
    secondaryContainer = Asphalt700,
    onSecondaryContainer = ColorTokens.SecondaryOnContainerDark,
    tertiary = ColorTokens.SuccessDark,
    onTertiary = ColorTokens.SuccessOnDark,
    tertiaryContainer = ColorTokens.SuccessContainerDark,
    onTertiaryContainer = ColorTokens.SuccessOnContainerDark,
    error = ColorTokens.ErrorDark,
    onError = ColorTokens.ErrorOnDark,
    errorContainer = ColorTokens.ErrorContainerDark,
    onErrorContainer = ColorTokens.ErrorOnContainerDark,
    background = Asphalt950,
    onBackground = Lane,
    surface = Asphalt900,
    onSurface = Lane,
    surfaceVariant = Asphalt800,
    onSurfaceVariant = LoginSubtitle,
    outline = ColorTokens.OutlineDark,
    outlineVariant = Asphalt700
)

@Composable
fun ControleDeRotasTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        typography = AppTypography,
        content = content
    )
}
