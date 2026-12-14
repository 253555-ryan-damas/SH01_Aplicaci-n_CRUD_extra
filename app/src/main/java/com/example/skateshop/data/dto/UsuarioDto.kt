package com.example.skateshop.data.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class UsuarioDto(
    val id: String? = null,
    val email: String,
    val password: String,
    val nombre: String,
    @SerialName("rol")
    val role: String? = "user",
    val token: String? = null
)