package com.example.mobile.network

import com.example.mobile.model.LoginRequest
import com.example.mobile.model.Server
import com.example.mobile.model.StatusRequest
import com.example.mobile.model.User
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
interface ApiService {

    @POST("api/auth/login")
    suspend fun login(@Body request: LoginRequest): User

    @GET("api/servers")
    suspend fun getServers(): List<Server>

    @GET("api/servers/{id}")
    suspend fun getServer(@Path("id") id: String): Server

    @POST("api/servers")
    suspend fun createServer(@Body server: Server): Server

    @PUT("api/servers/{id}")
    suspend fun updateServer(@Path("id") id: String, @Body server: Server): Server

    @PATCH("api/servers/{id}/status")
    suspend fun setStatus(@Path("id") id: String, @Body request: StatusRequest): Server

    @DELETE("api/servers/{id}")
    suspend fun deleteServer(@Path("id") id: String)
}

object ApiClient {
    private const val BASE_URL = "http://192.168.1.85:9090/"

    val service: ApiService = Retrofit.Builder()
        .baseUrl(BASE_URL)
        .addConverterFactory(GsonConverterFactory.create())
        .build()
        .create(ApiService::class.java)
}