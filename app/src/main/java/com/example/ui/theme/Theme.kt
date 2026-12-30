package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkColorScheme = darkColorScheme(
    primary = SkyBlueprintPrimaryDark,
    onPrimary = DeepSlateOnPrimaryDark,
    primaryContainer = SteelBlueContainerDark,
    onPrimaryContainer = IceBlueOnContainerDark,
    secondary = WarmAmberSecondaryDark,
    onSecondary = EspressoOnAmberDark,
    secondaryContainer = BurntAmberContainerDark,
    onSecondaryContainer = SoftAmberOnContainerDark,
    tertiary = SignalEmeraldDark,
    onTertiary = DeepPineOnEmeraldDark,
    tertiaryContainer = ForestContainerDark,
    onTertiaryContainer = MintOnContainerDark,
    background = NightBlueprintBg,
    onBackground = CrispOffWhiteDark,
    surface = NightBlueprintBg,
    onSurface = CrispOffWhiteDark,
    surfaceVariant = InstrumentHighDark,
    onSurfaceVariant = MutedSteelDark,
    surfaceContainerLowest = DarkestDeckLowest,
    surfaceContainerLow = ConsoleSurfaceLow,
    surfaceContainer = PanelSurfaceDark,
    surfaceContainerHigh = InstrumentHighDark,
    surfaceContainerHighest = AlloyHighestDark,
    outline = SlateOutlineDark,
    outlineVariant = HairlineDarkVariant,
    error = Color(0xFFFFB4AB),
    onError = Color(0xFF690005),
    errorContainer = Color(0xFF93000A),
    onErrorContainer = Color(0xFFFFDAD6)
)

private val LightColorScheme = lightColorScheme(
    primary = BlueprintNavyPrimary,
    onPrimary = WhiteOnPrimary,
    primaryContainer = BlueprintTintContainer,
    onPrimaryContainer = DeepNavyOnPrimaryContainer,
    secondary = PrecisionAmberSecondary,
    onSecondary = WhiteOnSecondary,
    secondaryContainer = AmberWashContainer,
    onSecondaryContainer = DarkBronzeOnSecondaryContainer,
    tertiary = WorkshopEmeraldTertiary,
    onTertiary = WhiteOnTertiary,
    tertiaryContainer = EmeraldWashContainer,
    onTertiaryContainer = DeepEmeraldOnTertiaryContainer,
    background = PaperBackground,
    onBackground = GraphiteInk,
    surface = PaperBackground,
    onSurface = GraphiteInk,
    surfaceVariant = DraftGridSurface,
    onSurfaceVariant = SteelMuted,
    surfaceContainerLowest = CardWhiteSurface,
    surfaceContainerLow = SoftSteelLow,
    surfaceContainer = DraftGridSurface,
    surfaceContainerHigh = CoolSlateHigh,
    surfaceContainerHighest = MachinedHighest,
    outline = TechnicalOutline,
    outlineVariant = HairlineOutlineVariant,
    error = HazardRedError,
    onError = Color.White,
    errorContainer = HazardRedContainer,
    onErrorContainer = OnHazardRedContainer
)

@Composable
fun MotionGraphicsTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        shapes = Shapes,
        content = content
    )
}
