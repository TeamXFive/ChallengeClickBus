package br.com.fiap.smartjourney.data

// Textos em português para os códigos que vêm da API
fun riskLabel(level: String?): String = when (level) {
    "HIGH" -> "Risco alto"
    "MEDIUM" -> "Risco médio"
    "LOW" -> "Risco baixo"
    "BOARDED" -> "Embarcado"
    "MISSED" -> "Ônibus partiu"
    else -> "Sem localização"
}

fun minutesText(minutes: Int): String = when {
    minutes <= 0 -> "agora"
    minutes == 1 -> "1 min"
    else -> "$minutes min"
}
