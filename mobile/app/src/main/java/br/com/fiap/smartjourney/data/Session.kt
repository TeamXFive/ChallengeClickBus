package br.com.fiap.smartjourney.data

// Usuário logado. Fica só em memória: ao fechar o app, é preciso entrar de novo.
object Session {
    var token: String? = null
    var user: User? = null

    // Último nível de risco visto, para vibrar só quando ele vira "alto"
    var lastRiskLevel: String? = null

    fun logout() {
        token = null
        user = null
        lastRiskLevel = null
    }
}
