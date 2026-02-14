package com.example.mapupp.data.model

import com.google.gson.annotations.SerializedName

data class LoginRequest(
    val matricula: String,
    val password: String
)

data class AlumnoDTO(
    @SerializedName("nombre") val name: String,
    val matricula: String,
    val grupo: String
)

data class LoginResponse(
    val message: String,
    val usuario: AlumnoDTO
)

data class HorarioDTO(
    val materia: String,
    val aula: String,
    val horario: String,
    val dia: String,
    val coordinates: List<Double>
)