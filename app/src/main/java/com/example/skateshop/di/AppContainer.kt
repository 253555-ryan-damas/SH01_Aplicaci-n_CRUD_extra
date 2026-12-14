package com.example.skateshop.di

import com.example.skateshop.data.datasource.SkateApiService
import com.example.skateshop.data.repository.AuthRepository // <-- 1. Importa esto arriba
import com.example.skateshop.data.repository.AuthRepositoryImpl
import com.example.skateshop.data.repository.SkateRepository
import com.example.skateshop.data.repository.SkateRepositoryImpl
import com.example.skateshop.domain.model.Usuario
import com.jakewharton.retrofit2.converter.kotlinx.serialization.asConverterFactory
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit

class SessionManager {
    private val _currentUser = MutableStateFlow<Usuario?>(null)
    val currentUser: StateFlow<Usuario?> = _currentUser.asStateFlow()

    val isLoggedIn: Boolean
        get() = _currentUser.value != null

    val isAdmin: Boolean
        get() = _currentUser.value?.isAdmin == true

    fun startSession(usuario: Usuario) {
        _currentUser.value = usuario
    }

    fun clearSession() {
        _currentUser.value = null
    }
}

interface AppContainer {
    val skateRepository: SkateRepository
    val authRepository: AuthRepository // Declaramos la interfaz aquí
    val sessionManager: SessionManager
}

class DefaultAppContainer : AppContainer {

    override val sessionManager: SessionManager by lazy {
        SessionManager()
    }

    private val BASE_URL = "https://api-moviles-cs5j.onrender.com/"

    private val json = Json {
        ignoreUnknownKeys = true
        isLenient = true
    }

    private val retrofit = Retrofit.Builder()
        .baseUrl(BASE_URL)
        .addConverterFactory(
            json.asConverterFactory("application/json; charset=UTF8".toMediaType())
        )
        .build()

    private val retrofitService: SkateApiService by lazy {
        retrofit.create(SkateApiService::class.java)
    }

    override val skateRepository: SkateRepository by lazy {
        SkateRepositoryImpl(retrofitService)
    }

    // 2. ¡El authRepository va AQUÍ adentro, implementando la interfaz!
    override val authRepository: AuthRepository by lazy {
        AuthRepositoryImpl(retrofitService)
    }
}