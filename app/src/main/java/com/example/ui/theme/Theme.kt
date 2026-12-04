package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val PharmaDarkColorScheme = darkColorScheme(
    primary = ElectricCyan,
    onPrimary = AbyssalNavy,
    primaryContainer = Color(0xFF004D61),
    onPrimaryContainer = Color(0xFFB3F4FF),
    secondary = BioEmerald,
    onSecondary = AbyssalNavy,
    secondaryContainer = Color(0xFF064E3B),
    onSecondaryContainer = Color(0xFFA7F3D0),
    tertiary = OncologyViolet,
    onTertiary = AbyssalNavy,
    tertiaryContainer = Color(0xFF3B2769),
    onTertiaryContainer = Color(0xFFEDE9FE),
    background = AbyssalNavy,
    onBackground = Color(0xFFEAF2FA),
    surface = ClinicalSlate,
    onSurface = Color(0xFFEAF2FA),
    surfaceVariant = GlassCardNavy,
    onSurfaceVariant = Color(0xFF9FB4CC),
    surfaceContainer = GlassCardNavy,
    surfaceContainerHigh = ElevatedCardNavy,
    outline = BioBorderDark,
    error = CrimsonAlert,
    onError = Color.White
)

private val PharmaLightColorScheme = lightColorScheme(
    primary = LightCyanPrimary,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFD0F4FC),
    onPrimaryContainer = Color(0xFF003642),
    secondary = LightEmeraldSecondary,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFD1FAE5),
    onSecondaryContainer = Color(0xFF064E3B),
    tertiary = Color(0xFF6D28D9),
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFEDE9FE),
    onTertiaryContainer = Color(0xFF2E1065),
    background = ClinicalIce,
    onBackground = InkNavy,
    surface = PureSurface,
    onSurface = InkNavy,
    surfaceVariant = SoftLabTint,
    onSurfaceVariant = MutedSlateText,
    surfaceContainer = PureSurface,
    surfaceContainerHigh = SoftLabTint,
    outline = Color(0xFFC5D6E6),
    error = Color(0xFFDC2626),
    onError = Color.White
)

val PharmaShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun PharmaSimTheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) PharmaDarkColorScheme else PharmaLightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = PharmaTypography,
        shapes = PharmaShapes,
        content = content
    )
}
