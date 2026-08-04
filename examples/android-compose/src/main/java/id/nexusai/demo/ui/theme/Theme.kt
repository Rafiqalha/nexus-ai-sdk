package id.nexusai.demo.ui.theme

import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import id.nexusai.demo.R

// ─────────────────────────────────────────────
// Color Palette — Dark Premium Cybersecurity Theme
// ─────────────────────────────────────────────

val NexusDarkBg         = Color(0xFF06080F)
val NexusDarkBg2        = Color(0xFF0B0F1A)
val NexusSurface        = Color(0xFF111827)
val NexusSurfaceVariant = Color(0xFF1A2035)
val NexusCardBg         = Color(0xCC111827)   // 80% opacity for glassmorphism
val NexusPrimary        = Color(0xFF00E5FF)   // Cyan
val NexusPrimaryDim     = Color(0xFF0097A7)   // Dimmed cyan
val NexusSecondary      = Color(0xFF7C3AED)   // Purple
val NexusSuccess        = Color(0xFF00E676)   // Green
val NexusSuccessDim     = Color(0xFF064E3B)   // Dark green bg
val NexusError          = Color(0xFFFF4444)   // Red
val NexusErrorDim       = Color(0xFF7F1D1D)   // Dark red bg
val NexusWarning        = Color(0xFFFFAB00)   // Amber
val NexusWarningDim     = Color(0xFF78350F)   // Dark amber bg
val NexusTextPrimary    = Color(0xFFE8EAF6)   // Light lavender
val NexusTextSecondary  = Color(0xFF6B7280)   // Muted gray
val NexusBorder         = Color(0x20FFFFFF)   // 12% white
val NexusGlow           = Color(0x4000E5FF)   // Cyan glow 25%

// Scenario accent colors
val ScenarioAColor      = Color(0xFF00E676)   // Green — Happy path
val ScenarioBColor      = Color(0xFFFFAB00)   // Amber — Injection
val ScenarioCColor      = Color(0xFFFF5252)   // Red — Deepfake

// ─────────────────────────────────────────────
// Typography — Playfair Display (Premium Serif)
// ─────────────────────────────────────────────

val PlayfairDisplay = FontFamily(
    Font(R.font.playfair_display, FontWeight.Normal),
    Font(R.font.playfair_display_bold, FontWeight.Bold)
)

// ─────────────────────────────────────────────
// Material3 Dark Color Scheme
// ─────────────────────────────────────────────

private val NexusDarkColorScheme = darkColorScheme(
    primary            = NexusPrimary,
    secondary          = NexusSecondary,
    background         = NexusDarkBg,
    surface            = NexusSurface,
    surfaceVariant     = NexusSurfaceVariant,
    error              = NexusError,
    onPrimary          = NexusDarkBg,
    onSecondary        = NexusTextPrimary,
    onBackground       = NexusTextPrimary,
    onSurface          = NexusTextPrimary,
    onSurfaceVariant   = NexusTextSecondary,
    onError            = NexusTextPrimary,
    outline            = NexusBorder
)

// ─────────────────────────────────────────────
// Theme Composable
// ─────────────────────────────────────────────

@Composable
fun NexusTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = NexusDarkColorScheme,
        typography = Typography(
            displayLarge  = MaterialTheme.typography.displayLarge.copy(fontFamily = PlayfairDisplay),
            displayMedium = MaterialTheme.typography.displayMedium.copy(fontFamily = PlayfairDisplay),
            displaySmall  = MaterialTheme.typography.displaySmall.copy(fontFamily = PlayfairDisplay),
            headlineLarge = MaterialTheme.typography.headlineLarge.copy(fontFamily = PlayfairDisplay),
            headlineMedium = MaterialTheme.typography.headlineMedium.copy(fontFamily = PlayfairDisplay),
            headlineSmall = MaterialTheme.typography.headlineSmall.copy(fontFamily = PlayfairDisplay),
            titleLarge    = MaterialTheme.typography.titleLarge.copy(fontFamily = PlayfairDisplay),
            titleMedium   = MaterialTheme.typography.titleMedium.copy(fontFamily = PlayfairDisplay),
            titleSmall    = MaterialTheme.typography.titleSmall.copy(fontFamily = PlayfairDisplay),
            bodyLarge     = MaterialTheme.typography.bodyLarge.copy(fontFamily = PlayfairDisplay),
            bodyMedium    = MaterialTheme.typography.bodyMedium.copy(fontFamily = PlayfairDisplay),
            bodySmall     = MaterialTheme.typography.bodySmall.copy(fontFamily = PlayfairDisplay),
            labelLarge    = MaterialTheme.typography.labelLarge.copy(fontFamily = PlayfairDisplay),
            labelMedium   = MaterialTheme.typography.labelMedium.copy(fontFamily = PlayfairDisplay),
            labelSmall    = MaterialTheme.typography.labelSmall.copy(fontFamily = PlayfairDisplay),
        ),
        content = content
    )
}
