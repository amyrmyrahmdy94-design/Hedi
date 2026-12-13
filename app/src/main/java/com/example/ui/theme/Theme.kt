package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.example.data.model.AppThemeMode

data class PildarExtendedColors(
    val income: Color,
    val expense: Color,
    val warning: Color,
    val cardElevated: Color,
    val softAccentSurface: Color,
    val isDark: Boolean
)

val LocalPildarColors = staticCompositionLocalOf {
    PildarExtendedColors(
        income = IncomeLight,
        expense = ExpenseLight,
        warning = WarningLight,
        cardElevated = CreamSurface,
        softAccentSurface = CreamSurfaceVariant,
        isDark = false
    )
}

private val LightColorScheme = lightColorScheme(
    primary = CopperPrimary,
    onPrimary = CopperOnPrimary,
    primaryContainer = CopperContainer,
    onPrimaryContainer = OnCopperContainer,
    secondary = TurquoiseSecondary,
    onSecondary = TurquoiseOnSecondary,
    secondaryContainer = TurquoiseContainer,
    onSecondaryContainer = OnTurquoiseContainer,
    tertiary = AmberTertiary,
    onTertiary = Color.White,
    tertiaryContainer = AmberContainer,
    onTertiaryContainer = OnAmberContainer,
    background = CreamBackground,
    onBackground = EspressoText,
    surface = CreamSurface,
    onSurface = EspressoText,
    surfaceVariant = CreamSurfaceVariant,
    onSurfaceVariant = UmberTextSecondary,
    surfaceContainerLowest = CreamSurface,
    surfaceContainerLow = Color(0xFFFDFBF7),
    surfaceContainer = CreamSurfaceVariant,
    surfaceContainerHigh = CreamSurfaceContainerHigh,
    outline = WarmOutline,
    outlineVariant = WarmOutlineVariant,
    error = TerracottaError,
    onError = Color.White,
    errorContainer = TerracottaErrorContainer,
    onErrorContainer = Color(0xFF4A120B)
)

private val DarkColorScheme = darkColorScheme(
    primary = CopperPrimaryDark,
    onPrimary = CopperOnPrimaryDark,
    primaryContainer = CopperContainerDark,
    onPrimaryContainer = OnCopperContainerDark,
    secondary = TurquoiseSecondaryDark,
    onSecondary = TurquoiseOnSecondaryDark,
    secondaryContainer = TurquoiseContainerDark,
    onSecondaryContainer = OnTurquoiseContainerDark,
    tertiary = AmberTertiaryDark,
    onTertiary = Color(0xFF281600),
    tertiaryContainer = AmberContainerDark,
    onTertiaryContainer = OnAmberContainerDark,
    background = CharcoalBackground,
    onBackground = AlabasterText,
    surface = CharcoalSurface,
    onSurface = AlabasterText,
    surfaceVariant = CharcoalSurfaceVariant,
    onSurfaceVariant = TaupeTextSecondary,
    surfaceContainerLowest = Color(0xFF171311),
    surfaceContainerLow = CharcoalSurface,
    surfaceContainer = CharcoalSurfaceVariant,
    surfaceContainerHigh = CharcoalSurfaceContainerHigh,
    outline = CharcoalOutline,
    outlineVariant = CharcoalOutlineVariant,
    error = CoralErrorDark,
    onError = Color(0xFF390B05),
    errorContainer = CoralErrorContainerDark,
    onErrorContainer = Color(0xFFFFDAD2)
)

val PildarShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun PildarTheme(
    themeMode: AppThemeMode = AppThemeMode.LIGHT,
    content: @Composable () -> Unit
) {
    val isDark = when (themeMode) {
        AppThemeMode.LIGHT -> false
        AppThemeMode.DARK -> true
        AppThemeMode.SYSTEM -> isSystemInDarkTheme()
    }

    val colorScheme = if (isDark) DarkColorScheme else LightColorScheme
    val extendedColors = if (isDark) {
        PildarExtendedColors(
            income = IncomeDark,
            expense = ExpenseDark,
            warning = WarningDark,
            cardElevated = CharcoalSurface,
            softAccentSurface = CharcoalSurfaceVariant,
            isDark = true
        )
    } else {
        PildarExtendedColors(
            income = IncomeLight,
            expense = ExpenseLight,
            warning = WarningLight,
            cardElevated = CreamSurface,
            softAccentSurface = CreamSurfaceVariant,
            isDark = false
        )
    }

    CompositionLocalProvider(
        LocalLayoutDirection provides LayoutDirection.Rtl,
        LocalPildarColors provides extendedColors
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = PildarTypography,
            shapes = PildarShapes,
            content = content
        )
    }
}
