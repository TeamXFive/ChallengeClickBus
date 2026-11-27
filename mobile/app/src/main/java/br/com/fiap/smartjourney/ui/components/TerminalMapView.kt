package br.com.fiap.smartjourney.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.sp
import br.com.fiap.smartjourney.data.Route
import br.com.fiap.smartjourney.data.TerminalMap
import br.com.fiap.smartjourney.ui.theme.Accent
import br.com.fiap.smartjourney.ui.theme.Border
import br.com.fiap.smartjourney.ui.theme.Muted
import br.com.fiap.smartjourney.ui.theme.Panel
import br.com.fiap.smartjourney.ui.theme.occupancyColor

// Mapa esquemático do terminal: setores (caixas), plataformas (círculos) e a rota em destaque.
// showOccupancy = true pinta setores e plataformas pela lotação (visão da operação).
@Composable
fun TerminalMapView(
    map: TerminalMap,
    route: Route? = null,
    youSectorId: Int? = null,
    youOutside: Boolean = false,
    showOccupancy: Boolean = false,
    modifier: Modifier = Modifier
) {
    val measurer = rememberTextMeasurer()
    Canvas(modifier.fillMaxWidth().aspectRatio(1.6f)) {
        fun at(x: Int, y: Int) = Offset(size.width * (0.06f + x / 100f * 0.88f), size.height * (0.08f + y / 100f * 0.84f))
        val sectors = map.sectors.associateBy { it.id }
        val boxW = size.width * 0.15f
        val boxH = size.height * 0.2f

        // Caminhos entre setores
        map.links.forEach { l ->
            val a = sectors[l.fromSectorId] ?: return@forEach
            val b = sectors[l.toSectorId] ?: return@forEach
            drawLine(Border, at(a.mapX, a.mapY), at(b.mapX, b.mapY), strokeWidth = 3f)
        }
        map.platforms.forEach { p ->
            val s = sectors[p.sectorId] ?: return@forEach
            drawLine(Border, at(s.mapX, s.mapY), at(p.mapX, p.mapY), strokeWidth = 3f)
        }

        // Rota: de fora do terminal até a entrada, depois setor a setor até a plataforma
        if (route != null) {
            val points = route.sectorIds.mapNotNull { sectors[it] }.map { at(it.mapX, it.mapY) }.toMutableList()
            map.platforms.find { it.id == route.platformId }?.let { points.add(at(it.mapX, it.mapY)) }
            if (youOutside && points.isNotEmpty()) {
                drawLine(Accent, Offset(0f, points.first().y), points.first(), strokeWidth = 8f,
                    cap = StrokeCap.Round, pathEffect = PathEffect.dashPathEffect(floatArrayOf(18f, 14f)))
            }
            points.zipWithNext().forEach { (a, b) -> drawLine(Accent, a, b, strokeWidth = 10f, cap = StrokeCap.Round) }
        }

        // Setores
        map.sectors.forEach { s ->
            val center = at(s.mapX, s.mapY)
            val onRoute = route?.sectorIds?.contains(s.id) == true
            val fill = if (showOccupancy) occupancyColor(s.occupancyPct).copy(alpha = 0.25f) else Panel
            val stroke = when {
                onRoute -> Accent
                showOccupancy -> occupancyColor(s.occupancyPct)
                else -> Border
            }
            val topLeft = Offset(center.x - boxW / 2, center.y - boxH / 2)
            drawRoundRect(fill, topLeft, Size(boxW, boxH), CornerRadius(18f))
            drawRoundRect(stroke, topLeft, Size(boxW, boxH), CornerRadius(18f), style = Stroke(3f))
            label(measurer, s.code, center, 16, Color.White)
            if (showOccupancy) label(measurer, "${s.occupancyPct}%", center.copy(y = center.y + boxH * 0.32f), 10, Muted)
        }

        // Plataformas
        map.platforms.forEach { p ->
            val center = at(p.mapX, p.mapY)
            val target = route?.platformId == p.id
            val color = when {
                target -> Accent
                showOccupancy -> occupancyColor(p.occupancyPct)
                else -> Muted
            }
            drawCircle(color.copy(alpha = 0.2f), radius = size.height * 0.075f, center = center)
            drawCircle(color, radius = size.height * 0.075f, center = center, style = Stroke(4f))
            label(measurer, "${p.number}", center, 13, Color.White)
        }

        // Você está aqui
        val you = when {
            youOutside -> Offset(size.width * 0.02f, sectors.values.firstOrNull { it.entrance }?.let { at(it.mapX, it.mapY).y } ?: center.y)
            youSectorId != null -> sectors[youSectorId]?.let { at(it.mapX, it.mapY).let { c -> Offset(c.x + boxW * 0.38f, c.y - boxH * 0.38f) } }
            else -> null
        }
        if (you != null) {
            drawCircle(Accent.copy(alpha = 0.3f), radius = 26f, center = you)
            drawCircle(Color.White, radius = 13f, center = you)
            drawCircle(Accent, radius = 8f, center = you)
        }
    }
}

private fun DrawScope.label(
    measurer: androidx.compose.ui.text.TextMeasurer, text: String, center: Offset, sizeSp: Int, color: Color
) {
    val layout = measurer.measure(text, TextStyle(color = color, fontSize = sizeSp.sp, fontWeight = FontWeight.Bold))
    drawText(layout, topLeft = Offset(center.x - layout.size.width / 2f, center.y - layout.size.height / 2f))
}
