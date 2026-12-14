package com.example.skateshop.presentation.viewmodels


import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.skateshop.data.repository.AuthRepository
import com.example.skateshop.di.SessionManager
import com.example.skateshop.domain.model.Usuario
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class AuthViewModel(
    private val authRepository: AuthRepository,
    private val sessionManager: SessionManager
) : ViewModel() {

    private val _uiState = MutableStateFlow<AuthUiState>(AuthUiState.Idle)
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    val currentUser: StateFlow<Usuario?> = sessionManager.currentUser

    fun login(email: String, pass: String) {
        if (email.isBlank() || pass.isBlank()) {
            _uiState.value = AuthUiState.Error("Por favor ingresa correo y contraseña")
            return
        }
        viewModelScope.launch {
            _uiState.value = AuthUiState.Loading
            try {
                val user = authRepository.login(email.trim(), pass)
                if (user != null) {
                    sessionManager.startSession(user)
                    val welcomeMsg = if (user.isAdmin) {
                        "¡Bienvenido Administrador ${user.nombre}!"
                    } else {
                        "¡Bienvenido ${user.nombre}!"
                    }
                    _uiState.value = AuthUiState.Success(welcomeMsg, user)
                } else {
                    _uiState.value = AuthUiState.Error("Correo o contraseña incorrectos")
                }
            } catch (e: Exception) {
                _uiState.value = AuthUiState.Error("Error de red: ${e.localizedMessage}")
            }
        }
    }

    fun register(nombre: String, email: String, pass: String) {
        if (nombre.isBlank() || email.isBlank() || pass.isBlank()) {
            _uiState.value = AuthUiState.Error("Por favor completa todos los campos")
            return
        }
        viewModelScope.launch {
            _uiState.value = AuthUiState.Loading
            try {
                val user = authRepository.register(nombre.trim(), email.trim(), pass)
                sessionManager.startSession(user)
                _uiState.value = AuthUiState.Success(
                    "¡Cuenta creada con éxito! Bienvenido ${user.nombre}",
                    user
                )
            } catch (e: Exception) {
                _uiState.value = AuthUiState.Error("Error al registrarse: ${e.localizedMessage}")
            }
        }
    }

    fun logout() {
        sessionManager.clearSession()
        _uiState.value = AuthUiState.Idle
    }

    fun resetState() {
        _uiState.value = AuthUiState.Idle
    }
}

sealed class AuthUiState {
    object Idle : AuthUiState()
    object Loading : AuthUiState()
    data class Success(val message: String, val usuario: Usuario) : AuthUiState()
    data class Error(val message: String) : AuthUiState()
}