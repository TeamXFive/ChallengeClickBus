package br.com.fiap.smartjourney.data

import com.google.gson.Gson
import retrofit2.HttpException
import java.io.IOException

// Transforma uma exceção de rede em uma mensagem para mostrar na tela
fun errorMessage(e: Throwable): String = when (e) {
    is HttpException -> {
        // A API devolve { "status": 400, "error": "mensagem" }
        val body = e.response()?.errorBody()?.string()
        val apiError = runCatching { Gson().fromJson(body, ErrorResponse::class.java) }.getOrNull()
        apiError?.error ?: "Erro no servidor (${e.code()})"
    }
    is IOException -> "Sem conexão com o servidor. Verifique a internet e tente de novo."
    else -> e.message ?: "Erro inesperado"
}
