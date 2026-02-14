package com.example.mapupp.data.network

import com.example.mapupp.data.model.*
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path

interface ApiService {
    @POST("api/login")
    suspend fun login(@Body request: LoginRequest): Response<LoginResponse>

    @GET("api/horarios/{grupo}")
    suspend fun getHorarios(@Path("grupo") grupo: String): List<HorarioDTO>
}