package br.com.fiap.smartjourney.data

import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

object RetrofitClient {

    // 10.0.2.2 é o "localhost" do computador visto de dentro do emulador.
    // Em um celular de verdade, troque pelo IP do computador na rede (ex.: http://192.168.0.10:8080/).
    private const val BASE_URL = "http://10.0.2.2:8080/"

    val api: ApiService by lazy {
        val client = OkHttpClient.Builder()
            // Coloca o token do login em todas as chamadas
            .addInterceptor { chain ->
                val builder = chain.request().newBuilder()
                Session.token?.let { builder.header("Authorization", "Bearer $it") }
                chain.proceed(builder.build())
            }
            .addInterceptor(HttpLoggingInterceptor().apply { level = HttpLoggingInterceptor.Level.BASIC })
            .connectTimeout(10, TimeUnit.SECONDS)
            .readTimeout(10, TimeUnit.SECONDS)
            .build()

        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ApiService::class.java)
    }
}
