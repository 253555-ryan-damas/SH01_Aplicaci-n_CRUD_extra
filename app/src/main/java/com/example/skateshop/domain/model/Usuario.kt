package com.example.skateshop.domain.model

data class Usuario(
    val id: String,
    val email: String,
    val nombre: String,
    val role: String = "user",
    val token: String? = null
) {
    val isAdmin: Boolean
        get() = role.equals("admin", ignoreCase = true)
}