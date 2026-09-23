package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val SocColorScheme = darkColorScheme(
    primary = SocPrimary,
    onPrimary = SocOnPrimary,
    primaryContainer = SocSurfaceElevated,
    onPrimaryContainer = SocPrimary,
    secondary = SocSecondary,
    onSecondary = SocOnSecondary,
    secondaryContainer = SocSurfaceVariant,
    onSecondaryContainer = SocSecondary,
    tertiary = SocTertiary,
    onTertiary = SocOnTertiary,
    background = SocBackground,
    onBackground = SocTextPrimary,
    surface = SocSurface,
    onSurface = SocTextPrimary,
    surfaceVariant = SocSurfaceVariant,
    onSurfaceVariant = SocTextSecondary,
    error = SocError,
    onError = SocOnError,
    outline = SocOutline,
    outlineVariant = SocOutlineVariant
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = true,
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = SocColorScheme,
        typography = Typography,
        content = content
    )
}
