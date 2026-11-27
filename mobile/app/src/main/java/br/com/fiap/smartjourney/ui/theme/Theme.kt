package br.com.fiap.smartjourney.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// Mesma paleta do pitch: fundo noturno e destaque verde-água
val Night = Color(0xFF071018)
val Panel = Color(0xFF0D1A22)
val CardBg = Color(0xFF11232C)
val Border = Color(0xFF29434F)
val Accent = Color(0xFF39E7C5)
val Muted = Color(0xFF9AABB7)
val RiskRed = Color(0xFFFF6D75)
val RiskYellow = Color(0xFFFFC857)
val SafeGreen = Color(0xFF58E6A8)

fun riskColor(level: String?): Color = when (level) {
    "HIGH", "MISSED" -> RiskRed
    "MEDIUM" -> RiskYellow
    "LOW", "BOARDED" -> SafeGreen
    else -> Muted
}

// Cor da lotação de um setor ou plataforma
fun occupancyColor(pct: Int): Color = when {
    pct >= 80 -> RiskRed
    pct >= 60 -> RiskYellow
    else -> SafeGreen
}

private val colors = darkColorScheme(
    primary = Accent,
    onPrimary = Night,
    secondary = Accent,
    background = Night,
    onBackground = Color.White,
    secondaryContainer = Accent.copy(alpha = 0.22f),
    onSecondaryContainer = Accent,
    surface = Panel,
    surfaceVariant = CardBg,
    onSurface = Color.White,
    onSurfaceVariant = Muted,
    outline = Border,
    error = RiskRed
)

@Composable
fun SmartJourneyTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = colors, content = content)
}
