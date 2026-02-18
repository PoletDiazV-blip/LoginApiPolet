package com.polet.apilogin

import retrofit2.http.Body
import retrofit2.http.POST
import java.io.Serializable

interface ApiService {
    @POST("login")
    suspend fun login(@Body loginRequest: LoginRequest): LoginResponse
}

// 👇 ESTOS MODELOS DEBEN ESTAR AQUÍ
data class LoginRequest(
    val username: String,
    val password: String
)

data class LoginResponse(
    val token: String,
    val usuario: Usuario
) : Serializable

data class Usuario(
    val id: Int,
    val nombre: String,
    val email: String
) : Serializable