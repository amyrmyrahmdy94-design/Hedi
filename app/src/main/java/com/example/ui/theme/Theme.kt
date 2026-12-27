package com.example.ui.theme

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.example.data.model.AppAccentPalette
import com.example.data.model.AppThemeMode

data class PildarExtendedColors(
    val income: Color,
    val expense: Color,
    val warning: Color,
    val cardElevated: Color,
    val softAccentSurface: Color,
    val isDark: Boolean,
    val accentPalette: AppAccentPalette = AppAccentPalette.COPPER,
    val isObsidianGlass: Boolean = false
)

val LocalPildarColors = staticCompositionLocalOf {
    PildarExtendedColors(
        income = IncomeLight,
        expense = ExpenseLight,
        warning = WarningLight,
        cardElevated = CreamSurface,
        softAccentSurface = CreamSurfaceVariant,
        isDark = false,
        accentPalette = AppAccentPalette.COPPER,
        isObsidianGlass = false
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

private fun buildPaletteColorScheme(isDark: Boolean, palette: AppAccentPalette): ColorScheme {
    val base = if (isDark) DarkColorScheme else LightColorScheme
    return when (palette) {
        AppAccentPalette.OBSIDIAN_GLASS -> darkColorScheme(
            primary = ObsidianIceBlue,
            onPrimary = ObsidianHeroCtaText,
            primaryContainer = ObsidianIceBlueSoft,
            onPrimaryContainer = ObsidianFrostedSilver,
            secondary = ObsidianTeal,
            onSecondary = ObsidianHeroCtaText,
            secondaryContainer = Color(0xFF0E2B2A),
            onSecondaryContainer = Color(0xFFCCFBF1),
            tertiary = ObsidianGold,
            onTertiary = ObsidianHeroCtaText,
            tertiaryContainer = Color(0xFF2B2412),
            onTertiaryContainer = Color(0xFFFEF3C7),
            background = ObsidianVoid,
            onBackground = ObsidianInk,
            surface = ObsidianSurface,
            onSurface = ObsidianInk,
            surfaceVariant = ObsidianElevated,
            onSurfaceVariant = ObsidianSlate,
            surfaceContainerLowest = ObsidianVoid,
            surfaceContainerLow = ObsidianSurface,
            surfaceContainer = ObsidianCard,
            surfaceContainerHigh = ObsidianHighlight,
            outline = ObsidianBorder,
            outlineVariant = Color(0xFF1F2A36),
            error = Color(0xFFFB7185),
            onError = Color(0xFF2B0A10),
            errorContainer = Color(0xFF35131B),
            onErrorContainer = Color(0xFFFFE4E6)
        )
        AppAccentPalette.COPPER -> base
        AppAccentPalette.PASTEL -> if (isDark) {
            base.copy(
                primary = Color(0xFFF5AFC0),            // Pastel Blush Rose
                onPrimary = Color(0xFF3A1520),
                primaryContainer = Color(0xFF4B2834),
                onPrimaryContainer = Color(0xFFFFE5EC),
                secondary = Color(0xFF98E2C6),          // Pastel Mint
                onSecondary = Color(0xFF0A2E22),
                secondaryContainer = Color(0xFF1B3B31),
                onSecondaryContainer = Color(0xFFD6F9EB),
                tertiary = Color(0xFFCDB4DB),           // Pastel Lavender
                onTertiary = Color(0xFF281736),
                tertiaryContainer = Color(0xFF3B2A47),
                onTertiaryContainer = Color(0xFFF4E8FC),
                background = Color(0xFF18131A),
                surface = Color(0xFF241D27),
                surfaceVariant = Color(0xFF322836),
                surfaceContainerHigh = Color(0xFF3E3243),
                outline = Color(0xFF695570),
                outlineVariant = Color(0xFF44364B),
                error = Color(0xFFFFADAD),
                onError = Color(0xFF3B1212)
            )
        } else {
            base.copy(
                primary = Color(0xFFD9728F),            // Soft Rose Berry (high legibility)
                onPrimary = Color.White,
                primaryContainer = Color(0xFFFFE5EC),
                onPrimaryContainer = Color(0xFF4A1826),
                secondary = Color(0xFF469D85),          // Soft Mint Sage
                onSecondary = Color.White,
                secondaryContainer = Color(0xFFDDF6EC),
                onSecondaryContainer = Color(0xFF0F3D31),
                tertiary = Color(0xFF8C6BB8),           // Soft Lavender
                onTertiary = Color.White,
                tertiaryContainer = Color(0xFFF1E6FA),
                onTertiaryContainer = Color(0xFF2F1D4A),
                background = Color(0xFFFDF6F8),
                surface = Color(0xFFFFFFFF),
                surfaceVariant = Color(0xFFF4EAEF),
                surfaceContainerHigh = Color(0xFFECDCE4),
                outline = Color(0xFFD4B7C3),
                outlineVariant = Color(0xFFEAD7DF),
                error = Color(0xFFE07A7A),
                onError = Color.White
            )
        }
        AppAccentPalette.ROYAL_PLUM -> if (isDark) {
            base.copy(
                primary = Color(0xFFC58CF5),
                onPrimary = Color(0xFF250B38),
                primaryContainer = Color(0xFF43215C),
                onPrimaryContainer = Color(0xFFF3E2FF),
                secondary = Color(0xFFF472B6),
                onSecondary = Color(0xFF3A0823),
                secondaryContainer = Color(0xFF4C1B36),
                onSecondaryContainer = Color(0xFFFFD9EC),
                tertiary = Color(0xFFF5B85C),
                tertiaryContainer = Color(0xFF463010),
                onTertiaryContainer = Color(0xFFFFE8C2),
                background = Color(0xFF140E18),
                surface = Color(0xFF201727),
                surfaceVariant = Color(0xFF2D2136),
                surfaceContainerHigh = Color(0xFF3A2A46),
                outline = Color(0xFF634873),
                outlineVariant = Color(0xFF3C2B47)
            )
        } else {
            base.copy(
                primary = Color(0xFF7B3CA8),
                onPrimary = Color.White,
                primaryContainer = Color(0xFFEEDBF9),
                onPrimaryContainer = Color(0xFF2F0E47),
                secondary = Color(0xFFB83A76),
                onSecondary = Color.White,
                secondaryContainer = Color(0xFFFBD9E9),
                onSecondaryContainer = Color(0xFF470D29),
                tertiary = Color(0xFFC27A1E),
                tertiaryContainer = Color(0xFFFCE6C4),
                onTertiaryContainer = Color(0xFF3B2102),
                background = Color(0xFFF6EDF8),
                surface = Color(0xFFFFFAFF),
                surfaceVariant = Color(0xFFECE0F2),
                surfaceContainerHigh = Color(0xFFDFCCE8),
                outline = Color(0xFFC1A1CE),
                outlineVariant = Color(0xFFDDC5E6)
            )
        }
        AppAccentPalette.EMERALD -> if (isDark) {
            base.copy(
                primary = Color(0xFF36C98E),
                onPrimary = Color(0xFF042618),
                primaryContainer = Color(0xFF134431),
                onPrimaryContainer = Color(0xFFBDF7DF),
                secondary = Color(0xFFE5A14D),
                onSecondary = Color(0xFF2C1700),
                secondaryContainer = Color(0xFF452D12),
                onSecondaryContainer = Color(0xFFFFE5C2),
                tertiary = Color(0xFF56C2D6),
                tertiaryContainer = Color(0xFF143840),
                onTertiaryContainer = Color(0xFFC7F3FA),
                background = Color(0xFF0D1411),
                surface = Color(0xFF16211D),
                surfaceVariant = Color(0xFF1F2E28),
                surfaceContainerHigh = Color(0xFF2A3D35),
                outline = Color(0xFF3E6353),
                outlineVariant = Color(0xFF273D34)
            )
        } else {
            base.copy(
                primary = Color(0xFF127A52),
                onPrimary = Color.White,
                primaryContainer = Color(0xFFCFF5E5),
                onPrimaryContainer = Color(0xFF063321),
                secondary = Color(0xFFB36C18),
                onSecondary = Color.White,
                secondaryContainer = Color(0xFFFBE6C8),
                onSecondaryContainer = Color(0xFF3D2103),
                tertiary = Color(0xFF167B91),
                tertiaryContainer = Color(0xFFD0F0F7),
                onTertiaryContainer = Color(0xFF07313A),
                background = Color(0xFFEBF5F0),
                surface = Color(0xFFF8FFFC),
                surfaceVariant = Color(0xFFDDEEE6),
                surfaceContainerHigh = Color(0xFFCCE3D8),
                outline = Color(0xFF8EBDA8),
                outlineVariant = Color(0xFFBCD9CC)
            )
        }
        AppAccentPalette.OCEAN -> if (isDark) {
            base.copy(
                primary = Color(0xFF54A8F0),
                onPrimary = Color(0xFF042038),
                primaryContainer = Color(0xFF153858),
                onPrimaryContainer = Color(0xFFCDE7FF),
                secondary = Color(0xFFF08A68),
                onSecondary = Color(0xFF361004),
                secondaryContainer = Color(0xFF4A2316),
                onSecondaryContainer = Color(0xFFFFDFD4),
                tertiary = Color(0xFF39C6B8),
                tertiaryContainer = Color(0xFF123B38),
                onTertiaryContainer = Color(0xFFBBF7F0),
                background = Color(0xFF0C1219),
                surface = Color(0xFF151F2B),
                surfaceVariant = Color(0xFF1F2D3D),
                surfaceContainerHigh = Color(0xFF293B50),
                outline = Color(0xFF3F5C7A),
                outlineVariant = Color(0xFF27394D)
            )
        } else {
            base.copy(
                primary = Color(0xFF1B6BB3),
                onPrimary = Color.White,
                primaryContainer = Color(0xFFD3E9FC),
                onPrimaryContainer = Color(0xFF062A4A),
                secondary = Color(0xFFC25230),
                onSecondary = Color.White,
                secondaryContainer = Color(0xFFFCE0D6),
                onSecondaryContainer = Color(0xFF441607),
                tertiary = Color(0xFF0D857B),
                tertiaryContainer = Color(0xFFCEF5F0),
                onTertiaryContainer = Color(0xFF05332E),
                background = Color(0xFFEBF2F9),
                surface = Color(0xFFF8FBFF),
                surfaceVariant = Color(0xFFDDE8F3),
                surfaceContainerHigh = Color(0xFFCCDCED),
                outline = Color(0xFF93B3D1),
                outlineVariant = Color(0xFFBED3E8)
            )
        }
    }
}

val PildarShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun PildarTheme(
    themeMode: AppThemeMode = AppThemeMode.LIGHT,
    accentPalette: AppAccentPalette = AppAccentPalette.COPPER,
    isSettingsLoaded: Boolean = true,
    content: @Composable () -> Unit
) {
    val isObsidian = accentPalette == AppAccentPalette.OBSIDIAN_GLASS
    val isDark = isObsidian || when (themeMode) {
        AppThemeMode.LIGHT -> false
        AppThemeMode.DARK -> true
        AppThemeMode.SYSTEM -> isSystemInDarkTheme()
    }

    var allowThemeAnimation by remember { mutableStateOf(false) }
    LaunchedEffect(isSettingsLoaded) {
        if (isSettingsLoaded && !allowThemeAnimation) {
            allowThemeAnimation = true
        }
    }

    val target = buildPaletteColorScheme(isDark, accentPalette)
    val animSpec = if (allowThemeAnimation) tween<Color>(durationMillis = 360) else snap()
    val primary by animateColorAsState(target.primary, animSpec, label = "primary")
    val primaryContainer by animateColorAsState(target.primaryContainer, animSpec, label = "primaryContainer")
    val secondary by animateColorAsState(target.secondary, animSpec, label = "secondary")
    val secondaryContainer by animateColorAsState(target.secondaryContainer, animSpec, label = "secondaryContainer")
    val tertiary by animateColorAsState(target.tertiary, animSpec, label = "tertiary")
    val background by animateColorAsState(target.background, animSpec, label = "background")
    val surface by animateColorAsState(target.surface, animSpec, label = "surface")
    val surfaceVariant by animateColorAsState(target.surfaceVariant, animSpec, label = "surfaceVariant")

    val colorScheme = target.copy(
        primary = primary,
        primaryContainer = primaryContainer,
        secondary = secondary,
        secondaryContainer = secondaryContainer,
        tertiary = tertiary,
        background = background,
        surface = surface,
        surfaceVariant = surfaceVariant
    )

    val extendedColors = if (isObsidian) {
        PildarExtendedColors(
            income = ObsidianTeal,
            expense = Color(0xFFFB7185),
            warning = ObsidianGold,
            cardElevated = ObsidianElevated,
            softAccentSurface = ObsidianHighlight,
            isDark = true,
            accentPalette = accentPalette,
            isObsidianGlass = true
        )
    } else if (isDark) {
        PildarExtendedColors(
            income = IncomeDark,
            expense = ExpenseDark,
            warning = WarningDark,
            cardElevated = surface,
            softAccentSurface = surfaceVariant,
            isDark = true,
            accentPalette = accentPalette,
            isObsidianGlass = false
        )
    } else {
        PildarExtendedColors(
            income = IncomeLight,
            expense = ExpenseLight,
            warning = WarningLight,
            cardElevated = surface,
            softAccentSurface = surfaceVariant,
            isDark = false,
            accentPalette = accentPalette,
            isObsidianGlass = false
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
