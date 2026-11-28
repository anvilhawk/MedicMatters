package io.github.anvilhawk.mediccalc.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat

enum class AppColorScheme(
    val label: String,
    val description: String,
    val lightSwatch: Color,
    val darkSwatch: Color
) {
    EMS_CLASSIC(
        label = "EMS Classic",
        description = "Star-of-Life cobalt on neutral paper & carbon",
        lightSwatch = EmsLightPrimary,
        darkSwatch = EmsDarkPrimary
    ),
    MONOCHROME(
        label = "Monochrome Ink",
        description = "Pure graphite & paper — color only for alerts",
        lightSwatch = MonoLightPrimary,
        darkSwatch = MonoDarkPrimary
    ),
    FIELD_OLIVE(
        label = "Field Olive",
        description = "Muted flight sage on warm stone & carbon",
        lightSwatch = OliveLightPrimary,
        darkSwatch = OliveDarkPrimary
    ),
    RESCUE_AMBER(
        label = "Rescue Orange",
        description = "High-vis burnt orange on matte charcoal",
        lightSwatch = RescueLightPrimary,
        darkSwatch = RescueDarkPrimary
    );

    companion object {
        fun fromName(name: String?): AppColorScheme =
            entries.firstOrNull { it.name == name } ?: EMS_CLASSIC
    }
}

@Immutable
data class ClinicalStatusColors(
    val safe: Color,
    val caution: Color,
    val critical: Color
)

val LocalClinicalStatusColors = staticCompositionLocalOf {
    ClinicalStatusColors(
        safe = ClinicalSafeLight,
        caution = ClinicalCautionLight,
        critical = ClinicalCriticalLight
    )
}

private val MedicShapes = Shapes(
    extraSmall = RoundedCornerShape(4.dp),
    small = RoundedCornerShape(6.dp),
    medium = RoundedCornerShape(10.dp),
    large = RoundedCornerShape(12.dp),
    extraLarge = RoundedCornerShape(16.dp)
)

private fun buildLightScheme(palette: AppColorScheme): ColorScheme {
    val (p, onP, pCont, onPCont, s, onS, sCont, onSCont) = when (palette) {
        AppColorScheme.EMS_CLASSIC -> PaletteTokens(
            EmsLightPrimary, EmsLightOnPrimary, EmsLightPrimaryContainer, EmsLightOnPrimaryContainer,
            EmsLightSecondary, EmsLightOnSecondary, EmsLightSecondaryContainer, EmsLightOnSecondaryContainer
        )
        AppColorScheme.MONOCHROME -> PaletteTokens(
            MonoLightPrimary, MonoLightOnPrimary, MonoLightPrimaryContainer, MonoLightOnPrimaryContainer,
            MonoLightSecondary, MonoLightOnSecondary, MonoLightSecondaryContainer, MonoLightOnSecondaryContainer
        )
        AppColorScheme.FIELD_OLIVE -> PaletteTokens(
            OliveLightPrimary, OliveLightOnPrimary, OliveLightPrimaryContainer, OliveLightOnPrimaryContainer,
            OliveLightSecondary, OliveLightOnSecondary, OliveLightSecondaryContainer, OliveLightOnSecondaryContainer
        )
        AppColorScheme.RESCUE_AMBER -> PaletteTokens(
            RescueLightPrimary, RescueLightOnPrimary, RescueLightPrimaryContainer, RescueLightOnPrimaryContainer,
            RescueLightSecondary, RescueLightOnSecondary, RescueLightSecondaryContainer, RescueLightOnSecondaryContainer
        )
    }
    return lightColorScheme(
        primary = p,
        onPrimary = onP,
        primaryContainer = pCont,
        onPrimaryContainer = onPCont,
        secondary = s,
        onSecondary = onS,
        secondaryContainer = sCont,
        onSecondaryContainer = onSCont,
        tertiary = LightTertiary,
        onTertiary = LightOnTertiary,
        tertiaryContainer = LightTertiaryContainer,
        onTertiaryContainer = LightOnTertiaryContainer,
        background = PaperBackground,
        onBackground = PaperOnBackground,
        surface = PaperSurface,
        onSurface = PaperOnSurface,
        surfaceVariant = PaperSurfaceVariant,
        onSurfaceVariant = PaperOnSurfaceVariant,
        outline = PaperOutline,
        outlineVariant = PaperOutlineVariant,
        error = LightError,
        onError = LightOnError,
        errorContainer = LightErrorContainer,
        onErrorContainer = LightOnErrorContainer
    )
}

private fun buildDarkScheme(palette: AppColorScheme): ColorScheme {
    val (p, onP, pCont, onPCont, s, onS, sCont, onSCont) = when (palette) {
        AppColorScheme.EMS_CLASSIC -> PaletteTokens(
            EmsDarkPrimary, EmsDarkOnPrimary, EmsDarkPrimaryContainer, EmsDarkOnPrimaryContainer,
            EmsDarkSecondary, EmsDarkOnSecondary, EmsDarkSecondaryContainer, EmsDarkOnSecondaryContainer
        )
        AppColorScheme.MONOCHROME -> PaletteTokens(
            MonoDarkPrimary, MonoDarkOnPrimary, MonoDarkPrimaryContainer, MonoDarkOnPrimaryContainer,
            MonoDarkSecondary, MonoDarkOnSecondary, MonoDarkSecondaryContainer, MonoDarkOnSecondaryContainer
        )
        AppColorScheme.FIELD_OLIVE -> PaletteTokens(
            OliveDarkPrimary, OliveDarkOnPrimary, OliveDarkPrimaryContainer, OliveDarkOnPrimaryContainer,
            OliveDarkSecondary, OliveDarkOnSecondary, OliveDarkSecondaryContainer, OliveDarkOnSecondaryContainer
        )
        AppColorScheme.RESCUE_AMBER -> PaletteTokens(
            RescueDarkPrimary, RescueDarkOnPrimary, RescueDarkPrimaryContainer, RescueDarkOnPrimaryContainer,
            RescueDarkSecondary, RescueDarkOnSecondary, RescueDarkSecondaryContainer, RescueDarkOnSecondaryContainer
        )
    }
    return darkColorScheme(
        primary = p,
        onPrimary = onP,
        primaryContainer = pCont,
        onPrimaryContainer = onPCont,
        secondary = s,
        onSecondary = onS,
        secondaryContainer = sCont,
        onSecondaryContainer = onSCont,
        tertiary = DarkTertiary,
        onTertiary = DarkOnTertiary,
        tertiaryContainer = DarkTertiaryContainer,
        onTertiaryContainer = DarkOnTertiaryContainer,
        background = CarbonBackground,
        onBackground = CarbonOnBackground,
        surface = CarbonSurface,
        onSurface = CarbonOnSurface,
        surfaceVariant = CarbonSurfaceVariant,
        onSurfaceVariant = CarbonOnSurfaceVariant,
        outline = CarbonOutline,
        outlineVariant = CarbonOutlineVariant,
        error = DarkError,
        onError = DarkOnError,
        errorContainer = DarkErrorContainer,
        onErrorContainer = DarkOnErrorContainer
    )
}

private data class PaletteTokens(
    val primary: Color,
    val onPrimary: Color,
    val primaryContainer: Color,
    val onPrimaryContainer: Color,
    val secondary: Color,
    val onSecondary: Color,
    val secondaryContainer: Color,
    val onSecondaryContainer: Color
)

@Composable
fun MedicCalcTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    appColorScheme: AppColorScheme = AppColorScheme.EMS_CLASSIC,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) {
        buildDarkScheme(appColorScheme)
    } else {
        buildLightScheme(appColorScheme)
    }
    val clinicalColors = if (darkTheme) {
        ClinicalStatusColors(
            safe = ClinicalSafeDark,
            caution = ClinicalCautionDark,
            critical = ClinicalCriticalDark
        )
    } else {
        ClinicalStatusColors(
            safe = ClinicalSafeLight,
            caution = ClinicalCautionLight,
            critical = ClinicalCriticalLight
        )
    }

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                val controller = WindowCompat.getInsetsController(window, view)
                controller.isAppearanceLightStatusBars = !darkTheme
                controller.isAppearanceLightNavigationBars = !darkTheme
            }
        }
    }

    CompositionLocalProvider(LocalClinicalStatusColors provides clinicalColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = MedicTypography,
            shapes = MedicShapes,
            content = content
        )
    }
}
