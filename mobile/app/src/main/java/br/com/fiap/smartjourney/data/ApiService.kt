package br.com.fiap.smartjourney.data

import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

interface ApiService {

    @POST("auth/login")
    suspend fun login(@Body body: LoginRequest): LoginResponse

    @GET("terminal")
    suspend fun getTerminal(): TerminalMap

    @GET("me/journey")
    suspend fun getJourney(): Journey

    @PUT("me/position")
    suspend fun updatePosition(@Body body: PositionRequest): Journey

    @GET("operator/dashboard")
    suspend fun getDashboard(): Dashboard

    @PUT("trips/{id}")
    suspend fun updateTrip(@Path("id") id: Int, @Body body: TripUpdateRequest): Trip

    @POST("notices")
    suspend fun createNotice(@Body body: NoticeDraft): Notice
}
