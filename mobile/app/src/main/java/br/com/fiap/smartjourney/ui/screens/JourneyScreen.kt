package br.com.fiap.smartjourney.ui.screens

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.os.VibrationEffect
import android.os.Vibrator
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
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
import androidx.core.content.ContextCompat
import br.com.fiap.smartjourney.data.Journey
import br.com.fiap.smartjourney.data.PositionRequest
import br.com.fiap.smartjourney.data.RetrofitClient
import br.com.fiap.smartjourney.data.Session
import br.com.fiap.smartjourney.data.errorMessage
import br.com.fiap.smartjourney.data.minutesText
import br.com.fiap.smartjourney.data.riskLabel
import br.com.fiap.smartjourney.ui.components.Eyebrow
import br.com.fiap.smartjourney.ui.components.LoadingView
import br.com.fiap.smartjourney.ui.components.MessageView
import br.com.fiap.smartjourney.ui.components.Meter
import br.com.fiap.smartjourney.ui.components.Panel
import br.com.fiap.smartjourney.ui.components.Pill
import br.com.fiap.smartjourney.ui.components.QrCode
import br.com.fiap.smartjourney.ui.theme.Accent
import br.com.fiap.smartjourney.ui.theme.Muted
import br.com.fiap.smartjourney.ui.theme.RiskYellow
import br.com.fiap.smartjourney.ui.theme.riskColor
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

// O app confere a jornada a cada 10 segundos: o risco muda com o tempo, a posição e o fluxo do terminal
private const val REFRESH_MS = 10_000L

@Composable
fun JourneyScreen(onLogout: () -> Unit) {
    var journey by remember { mutableStateOf<Journey?>(null) }
    var error by remember { mutableStateOf<String?>(null) }
    var reload by remember { mutableStateOf(0) }
    val scope = rememberCoroutineScope()
    val context = LocalContext.current

    fun show(j: Journey) {
        journey = j
        error = null
        // Vibra uma vez quando o risco passa a ser alto
        if (j.risk.level == "HIGH" && Session.lastRiskLevel != "HIGH") vibrate(context)
        Session.lastRiskLevel = j.risk.level
    }

    LaunchedEffect(reload) {
        while (true) {
            try {
                show(RetrofitClient.api.getJourney())
            } catch (e: Exception) {
                error = errorMessage(e)
            }
            delay(REFRESH_MS)
        }
    }

    // Envia o GPS do celular para a API; ela decide se a pessoa está fora do terminal ou em qual setor.
    // Falha de envio não interrompe a tela: a próxima atualização tenta de novo.
    fun send(location: Location) {
        scope.launch {
            runCatching { RetrofitClient.api.updatePosition(PositionRequest(location.latitude, location.longitude)) }
                .onSuccess { show(it) }
        }
    }
    TrackLocation(onLocation = { send(it) })

    val j = journey
    when {
        j == null && error != null -> MessageView(error!!, "Tentar de novo") { reload++ }
        j == null -> LoadingView()
        else -> LazyColumn(
            Modifier.fillMaxSize(),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item { Header("Sua viagem", "Olá, ${j.passengerName.split(" ")[0]}", onLogout) }
            error?.let { item { Text(it, color = RiskYellow, fontSize = 13.sp) } }
            item { TripCard(j) }
            item { RiskCard(j) }
            j.route?.let { route ->
                item {
                    Panel {
                        Eyebrow("Melhor rota")
                        Spacer(Modifier.height(6.dp))
                        Text("Chegue à plataforma em ${minutesText(route.walkMinutes)}", fontSize = 20.sp, fontWeight = FontWeight.Bold)
                        Text("${route.distanceM} m a pé, desviando dos setores cheios", color = Muted, fontSize = 13.sp)
                        Spacer(Modifier.height(8.dp))
                        route.steps.forEachIndexed { i, step ->
                            Row(Modifier.padding(vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                                TurnIcon(step.turn, highlight = i == 0)
                                Spacer(Modifier.width(12.dp))
                                Text(step.label, Modifier.weight(1f), fontSize = if (i == 0) 17.sp else 15.sp,
                                    fontWeight = if (i == 0) FontWeight.Bold else FontWeight.Normal)
                                Text("${step.distanceM} m", color = Muted, fontSize = 13.sp)
                            }
                        }
                    }
                }
            }
            if (j.notices.isNotEmpty()) {
                item {
                    Panel {
                        Eyebrow("Avisos do terminal")
                        j.notices.forEach { n ->
                            Row(Modifier.padding(top = 10.dp)) {
                                Text(n.time, color = Accent, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                Spacer(Modifier.width(10.dp))
                                Text(n.message, fontSize = 14.sp)
                            }
                        }
                    }
                }
            }
            item { BoardingPass(j) }
        }
    }
}

@Composable
fun Header(eyebrow: String, title: String, onLogout: () -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Eyebrow(eyebrow, Accent)
            Text(title, fontSize = 26.sp, fontWeight = FontWeight.ExtraBold)
        }
        TextButton(onClick = onLogout) { Text("Sair") }
    }
}

@Composable
private fun TripCard(j: Journey) {
    Panel {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("${j.trip.origin} → ${j.trip.destination}", fontSize = 22.sp, fontWeight = FontWeight.Bold)
                Text(j.trip.company, color = Muted, fontSize = 13.sp)
            }
            if (j.boardingOpen && j.status != "BOARDED") Pill("Embarque aberto", Accent)
        }
        Spacer(Modifier.height(14.dp))
        Row {
            Column(Modifier.weight(1f)) {
                Eyebrow("Saída")
                Text(j.trip.departureTime, fontSize = 28.sp, fontWeight = FontWeight.ExtraBold)
            }
            Column(Modifier.weight(1f)) {
                Eyebrow("Plataforma")
                Text("${j.trip.platformNumber}", fontSize = 28.sp, fontWeight = FontWeight.ExtraBold, color = Accent)
            }
            Column(Modifier.weight(1f)) {
                Eyebrow("Faltam")
                Text(minutesText(j.trip.minutesLeft), fontSize = 28.sp, fontWeight = FontWeight.ExtraBold)
            }
        }
        if (j.trip.delayMinutes > 0) {
            Spacer(Modifier.height(10.dp))
            Pill("Atraso de ${j.trip.delayMinutes} min", RiskYellow)
        }
    }
}

@Composable
private fun RiskCard(j: Journey) {
    val color = riskColor(j.risk.level)
    Panel(borderColor = color.copy(alpha = 0.6f)) {
        Eyebrow("Boarding Risk")
        if (j.risk.level == "BOARDED") {
            // Depois do embarque não há mais risco para mostrar
            Text("Embarcado", fontSize = 44.sp, fontWeight = FontWeight.Black, color = color, modifier = Modifier.padding(vertical = 8.dp))
        } else {
            Row(verticalAlignment = Alignment.Bottom) {
                Text(j.risk.score?.let { "$it%" } ?: "--", fontSize = 56.sp, fontWeight = FontWeight.Black, color = color)
                Spacer(Modifier.width(12.dp))
                Text(riskLabel(j.risk.level), color = color, fontWeight = FontWeight.Bold, modifier = Modifier.padding(bottom = 14.dp))
            }
            Meter(j.risk.score ?: 0, color)
        }
        Spacer(Modifier.height(14.dp))
        Text(j.risk.recommendation, fontSize = 17.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(10.dp))
        Text("Por que esse número?", color = Muted, fontSize = 12.sp)
        j.risk.factors.forEach { f ->
            Row(Modifier.padding(top = 6.dp)) {
                Box(Modifier.padding(top = 7.dp).size(6.dp).background(color, CircleShape))
                Spacer(Modifier.width(8.dp))
                Text(f, fontSize = 14.sp)
            }
        }
    }
}

@Composable
private fun BoardingPass(j: Journey) {
    Panel {
        Eyebrow("Cartão de embarque")
        Spacer(Modifier.height(12.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.background(Color.White, RoundedCornerShape(12.dp)).padding(8.dp)) {
                QrCode(j.ticketCode, 120.dp)
            }
            Spacer(Modifier.width(16.dp))
            Column {
                Text(j.ticketCode, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                Text("Poltrona ${j.seat}", color = Muted)
                Spacer(Modifier.height(8.dp))
                if (j.status == "BOARDED") Pill("Embarque confirmado", Accent)
                else Text("Aproxime na catraca e no leitor da plataforma", color = Muted, fontSize = 13.sp)
            }
        }
    }
}

// Pede a permissão de localização e acompanha o GPS enquanto a tela estiver aberta
@SuppressLint("MissingPermission")
@Composable
private fun TrackLocation(onLocation: (Location) -> Unit) {
    val context = LocalContext.current
    var granted by remember {
        mutableStateOf(ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED)
    }
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { result ->
        granted = result.values.any { it }
    }
    LaunchedEffect(Unit) {
        if (!granted) launcher.launch(arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION))
    }
    if (!granted) return
    DisposableEffect(Unit) {
        val manager = context.getSystemService(Context.LOCATION_SERVICE) as LocationManager
        val listener = LocationListener { onLocation(it) }
        val provider = if (manager.isProviderEnabled(LocationManager.GPS_PROVIDER)) LocationManager.GPS_PROVIDER else LocationManager.NETWORK_PROVIDER
        manager.getLastKnownLocation(provider)?.let(onLocation)
        manager.requestLocationUpdates(provider, 5_000L, 5f, listener)
        onDispose { manager.removeUpdates(listener) }
    }
}

// Seta de cada instrução: siga em frente, vire à esquerda ou à direita
@Composable
private fun TurnIcon(turn: String, highlight: Boolean) {
    val arrow = when (turn) {
        "LEFT" -> "↰"
        "RIGHT" -> "↱"
        "STRAIGHT" -> "↑"
        else -> "•"
    }
    Box(
        Modifier.size(36.dp).background(Accent.copy(alpha = if (highlight) 0.35f else 0.15f), CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Text(arrow, color = Accent, fontSize = 20.sp, fontWeight = FontWeight.Bold)
    }
}

@Suppress("DEPRECATION")
private fun vibrate(context: Context) {
    val vibrator = context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator ?: return
    vibrator.vibrate(VibrationEffect.createWaveform(longArrayOf(0, 300, 150, 300), -1))
}
