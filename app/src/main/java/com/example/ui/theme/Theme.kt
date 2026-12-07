package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Immutable
data class GovBdExtendedColors(
    val isDark: Boolean,
    val brandPrimary: Color,
    val brandOnPrimary: Color,
    val softMintBg: Color,
    val softMintPill: Color,
    val softMintText: Color,
    val cardBorder: Color,
    val amberBg: Color,
    val amberText: Color,
    val emergencyAccent: Color,
    val emergencyBg: Color,
    val emergencyBorder: Color,
    val verifiedText: Color,
    val textMuted: Color,
    val headerStart: Color = BlueDeep,
    val headerMid: Color = BluePrimary,
    val headerEnd: Color = BlueMedium,
    val yellowAccent: Color = YellowBrandAccent
)

private val LightExtendedColors = GovBdExtendedColors(
    isDark = false,
    brandPrimary = BluePrimary,
    brandOnPrimary = Color.White,
    softMintBg = BlueContainer,
    softMintPill = BluePill,
    softMintText = BlueDeep,
    cardBorder = BlueBorder,
    amberBg = AmberSoftBg,
    amberText = AmberText,
    emergencyAccent = EmergencyRed,
    emergencyBg = EmergencyRedSoft,
    emergencyBorder = EmergencyRedBorder,
    verifiedText = VerifiedGreen,
    textMuted = TextMuted,
    headerStart = LightHeaderStart,
    headerMid = LightHeaderMid,
    headerEnd = LightHeaderEnd,
    yellowAccent = YellowBrandAccent
)

private val DarkExtendedColors = GovBdExtendedColors(
    isDark = true,
    brandPrimary = DarkBluePrimary,
    brandOnPrimary = BlueDarkContainer,
    softMintBg = DarkBlueContainer,
    softMintPill = DarkSurfaceVariant,
    softMintText = DarkBluePrimary,
    cardBorder = DarkBorder,
    amberBg = DarkAmberBg,
    amberText = DarkAmberText,
    emergencyAccent = DarkEmergencyRed,
    emergencyBg = DarkEmergencyRedSoft,
    emergencyBorder = DarkEmergencyRedBorder,
    verifiedText = Color(0xFF4CD9A4),
    textMuted = DarkOnSurfaceVariant,
    headerStart = DarkHeaderStart,
    headerMid = DarkHeaderMid,
    headerEnd = DarkHeaderEnd,
    yellowAccent = YellowBrandAccent
)

val LocalGovBdColors = staticCompositionLocalOf { LightExtendedColors }

private val GovBdLightColorScheme = lightColorScheme(
    primary = BluePrimary,
    onPrimary = Color.White,
    primaryContainer = BlueContainer,
    onPrimaryContainer = BlueDeep,
    secondary = BlueMedium,
    onSecondary = Color.White,
    secondaryContainer = BluePill,
    onSecondaryContainer = BlueDeep,
    tertiary = AmberText,
    onTertiary = Color.White,
    tertiaryContainer = AmberSoftBg,
    onTertiaryContainer = AmberText,
    error = EmergencyRed,
    onError = Color.White,
    errorContainer = EmergencyRedSoft,
    onErrorContainer = EmergencyRed,
    background = SurfaceBackground,
    onBackground = TextPrimary,
    surface = SurfaceCard,
    onSurface = TextPrimary,
    surfaceVariant = SurfaceMuted,
    onSurfaceVariant = TextSecondary,
    outline = BlueBorder,
    outlineVariant = BlueBorder
)

private val GovBdDarkColorScheme = darkColorScheme(
    primary = DarkBluePrimary,
    onPrimary = BlueDarkContainer,
    primaryContainer = DarkBlueContainer,
    onPrimaryContainer = BlueContainer,
    secondary = DarkBluePrimary,
    onSecondary = BlueDarkContainer,
    secondaryContainer = DarkSurfaceVariant,
    onSecondaryContainer = DarkOnSurface,
    tertiary = DarkAmberText,
    onTertiary = Color(0xFF422300),
    tertiaryContainer = DarkAmberBg,
    onTertiaryContainer = DarkAmberText,
    error = DarkEmergencyRed,
    onError = Color.White,
    errorContainer = DarkEmergencyRedSoft,
    onErrorContainer = Color(0xFFFFDAD6),
    background = DarkBackground,
    onBackground = DarkOnSurface,
    surface = DarkSurface,
    onSurface = DarkOnSurface,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = DarkOnSurfaceVariant,
    outline = DarkBorder,
    outlineVariant = DarkBorder
)

val GovBdShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(16.dp),
    extraLarge = RoundedCornerShape(24.dp)
)

@Composable
fun GovBdTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    isBangla: Boolean = false,
    banglaFontKey: String? = null,
    englishFontKey: String? = null,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) GovBdDarkColorScheme else GovBdLightColorScheme
    val extendedColors = if (darkTheme) DarkExtendedColors else LightExtendedColors
    val typography = govBdTypographyFor(
        isBangla = isBangla,
        banglaFontKey = banglaFontKey,
        englishFontKey = englishFontKey
    )

    CompositionLocalProvider(LocalGovBdColors provides extendedColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = typography,
            shapes = GovBdShapes,
            content = content
        )
    }
}
