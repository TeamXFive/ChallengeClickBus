package br.com.fiap.smartjourney.ui.screens

import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import br.com.fiap.smartjourney.data.Dashboard
import br.com.fiap.smartjourney.data.Departure
import br.com.fiap.smartjourney.data.Recommendation
import br.com.fiap.smartjourney.data.RetrofitClient
import br.com.fiap.smartjourney.data.TerminalMap
import br.com.fiap.smartjourney.data.TripUpdateRequest
import br.com.fiap.smartjourney.data.errorMessage
import br.com.fiap.smartjourney.data.minutesText
import br.com.fiap.smartjourney.ui.components.Eyebrow
import br.com.fiap.smartjourney.ui.components.LoadingView
import br.com.fiap.smartjourney.ui.components.MessageView
import br.com.fiap.smartjourney.ui.components.Meter
import br.com.fiap.smartjourney.ui.components.Panel
import br.com.fiap.smartjourney.ui.components.Pill
import br.com.fiap.smartjourney.ui.components.TerminalMapView
import br.com.fiap.smartjourney.ui.theme.Accent
import br.com.fiap.smartjourney.ui.theme.Muted
import br.com.fiap.smartjourney.ui.theme.RiskRed
import br.com.fiap.smartjourney.ui.theme.RiskYellow
import br.com.fiap.smartjourney.ui.theme.SafeGreen
import br.com.fiap.smartjourney.ui.theme.occupancyColor
import br.com.fiap.smartjourney.ui.theme.riskColor
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

// Painel da operação: terminal ao vivo, recomendações, plataformas, passageiros em risco e partidas
@Composable
fun OperatorScreen(onLogout: () -> Unit) {
    var dashboard by remember { mutableStateOf<Dashboard?>(null) }
    var map by remember { mutableStateOf<TerminalMap?>(null) }
    var error by remember { mutableStateOf<String?>(null) }
    var reload by remember { mutableStateOf(0) }
    var editing by remember { mutableStateOf<Departure?>(null) }
    val sent = remember { mutableStateListOf<String>() }
    val scope = rememberCoroutineScope()
    val context = LocalContext.current

    suspend fun load() {
        try {
            map = RetrofitClient.api.getTerminal()
            dashboard = RetrofitClient.api.getDashboard()
            error = null
        } catch (e: Exception) {
            error = errorMessage(e)
        }
    }

    LaunchedEffect(reload) {
        while (true) {
            load()
            delay(10_000)
        }
    }

    fun act(rec: Recommendation) {
        scope.launch {
            try {
                rec.notices.forEach { RetrofitClient.api.createNotice(it) }
                sent.add(rec.title)
                Toast.makeText(context, "Aviso enviado aos passageiros", Toast.LENGTH_SHORT).show()
                load()
            } catch (e: Exception) {
                Toast.makeText(context, errorMessage(e), Toast.LENGTH_LONG).show()
            }
        }
    }

    val d = dashboard
    when {
        d == null && error != null -> MessageView(error!!, "Tentar de novo") { reload++ }
        d == null -> LoadingView()
        else -> LazyColumn(
            Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Header("Terminal · ao vivo", d.terminalName, onLogout)
                Text("● ONLINE · atualiza a cada 10 s", color = SafeGreen, fontSize = 12.sp)
            }
            error?.let { item { Text(it, color = RiskYellow, fontSize = 13.sp) } }
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Metric("Pessoas no terminal", "${d.peopleInTerminal}", Color.White, Modifier.weight(1f))
                    Metric("Passageiros a embarcar", "${d.trackedPassengers}", Color.White, Modifier.weight(1f))
                }
                Spacer(Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Metric("Em risco alto", "${d.atRiskCount}", if (d.atRiskCount > 0) RiskRed else SafeGreen, Modifier.weight(1f))
                    Metric("Próximas partidas", "${d.departures.size}", Color.White, Modifier.weight(1f))
                }
            }
            if (d.recommendations.isNotEmpty()) {
                item { Eyebrow("Recomendações do motor de contexto", Accent) }
                d.recommendations.forEach { rec ->
                    item { RecommendationCard(rec, rec.title in sent) { act(rec) } }
                }
            }
            map?.let { m ->
                item {
                    Panel {
                        Eyebrow("Lotação do terminal")
                        Spacer(Modifier.height(10.dp))
                        TerminalMapView(m, showOccupancy = true)
                        Spacer(Modifier.height(8.dp))
                        d.platforms.forEach { p ->
                            Row(Modifier.padding(top = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                                Text("Plataforma ${p.number}", Modifier.width(110.dp), fontSize = 14.sp)
                                Meter(p.occupancyPct, occupancyColor(p.occupancyPct), Modifier.weight(1f))
                                Text("${p.occupancyPct}%", Modifier.width(48.dp).padding(start = 8.dp),
                                    color = occupancyColor(p.occupancyPct), fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            }
                        }
                    }
                }
            }
            if (d.atRisk.isNotEmpty()) {
                item {
                    Panel {
                        Eyebrow("Passageiros em risco")
                        d.atRisk.forEach { r ->
                            Row(Modifier.padding(top = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                                Column(Modifier.weight(1f)) {
                                    Text(r.passengerName, fontWeight = FontWeight.Bold)
                                    Text("${r.destination} ${r.departureTime} · plataforma ${r.platformNumber}", color = Muted, fontSize = 13.sp)
                                    Text(r.where, color = Muted, fontSize = 13.sp)
                                }
                                Text("${r.score}%", color = riskColor(r.level), fontSize = 22.sp, fontWeight = FontWeight.Black)
                            }
                        }
                    }
                }
            }
            item {
                Panel {
                    Eyebrow("Próximas partidas")
                    d.departures.forEach { dep ->
                        Row(Modifier.padding(top = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Text("${dep.trip.departureTime} · ${dep.trip.destination}", fontWeight = FontWeight.Bold)
                                Text("Plataforma ${dep.trip.platformNumber} · sai em ${minutesText(dep.trip.minutesLeft)} · " +
                                        "${dep.boarded}/${dep.tickets} embarcados", color = Muted, fontSize = 13.sp)
                                if (dep.atRisk > 0) Pill("${dep.atRisk} em risco", RiskRed)
                                if (dep.trip.delayMinutes > 0) Pill("Atraso de ${dep.trip.delayMinutes} min", RiskYellow)
                            }
                            TextButton(onClick = { editing = dep }) { Text("Alterar") }
                        }
                    }
                }
            }
            if (d.recentNotices.isNotEmpty()) {
                item {
                    Panel {
                        Eyebrow("Avisos enviados")
                        d.recentNotices.take(6).forEach { n ->
                            Row(Modifier.padding(top = 10.dp)) {
                                Text(n.time, color = Accent, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                Spacer(Modifier.width(10.dp))
                                Text(n.message, fontSize = 14.sp)
                            }
                        }
                    }
                }
            }
        }
    }

    val dep = editing
    val m = map
    if (dep != null && m != null) {
        TripEditDialog(dep, m, onDismiss = { editing = null }) { platformId, delayMinutes ->
            scope.launch {
                try {
                    RetrofitClient.api.updateTrip(dep.trip.id, TripUpdateRequest(platformId, delayMinutes))
                    Toast.makeText(context, "Viagem atualizada. Os passageiros foram avisados.", Toast.LENGTH_SHORT).show()
                    editing = null
                    load()
                } catch (e: Exception) {
                    Toast.makeText(context, errorMessage(e), Toast.LENGTH_LONG).show()
                }
            }
        }
    }
}

@Composable
private fun Metric(label: String, value: String, color: Color, modifier: Modifier) {
    Panel(modifier) {
        Text(label, color = Muted, fontSize = 12.sp)
        Text(value, color = color, fontSize = 30.sp, fontWeight = FontWeight.Black)
    }
}

@Composable
private fun RecommendationCard(rec: Recommendation, sent: Boolean, onAct: () -> Unit) {
    val color = when (rec.kind) {
        "RISK" -> RiskRed
        "CROWD" -> RiskYellow
        else -> Muted
    }
    Panel(borderColor = color.copy(alpha = 0.7f)) {
        Text(rec.title, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = color)
        Spacer(Modifier.height(4.dp))
        Text(rec.detail, fontSize = 14.sp)
        if (rec.actionLabel != null) {
            Spacer(Modifier.height(10.dp))
            if (sent) Pill("Aviso enviado", Accent)
            else Button(onClick = onAct) { Text(rec.actionLabel) }
        }
    }
}

// Mudança de última hora: troca a plataforma ou registra atraso
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun TripEditDialog(dep: Departure, map: TerminalMap, onDismiss: () -> Unit, onSave: (Int, Int) -> Unit) {
    var platformId by remember { mutableStateOf(dep.trip.platformId) }
    var delay by remember { mutableStateOf(dep.trip.delayMinutes) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("${dep.trip.departureTime} · ${dep.trip.destination}") },
        text = {
            Column {
                Text("Plataforma", color = Muted, fontSize = 13.sp)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    map.platforms.forEach { p ->
                        FilterChip(selected = platformId == p.id, onClick = { platformId = p.id }, label = { Text("${p.number}") })
                    }
                }
                Spacer(Modifier.height(12.dp))
                Text("Atraso", color = Muted, fontSize = 13.sp)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(0, 5, 10, 15, 30).forEach { m ->
                        FilterChip(selected = delay == m, onClick = { delay = m }, label = { Text(if (m == 0) "No horário" else "+$m min") })
                    }
                }
                Spacer(Modifier.height(8.dp))
                Text("Os passageiros desta viagem recebem o aviso no app.", color = Muted, fontSize = 12.sp)
            }
        },
        confirmButton = { Button(onClick = { onSave(platformId, delay) }) { Text("Salvar") } },
        dismissButton = { OutlinedButton(onClick = onDismiss) { Text("Cancelar") } }
    )
}
