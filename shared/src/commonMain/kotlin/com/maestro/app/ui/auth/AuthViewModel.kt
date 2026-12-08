package com.maestro.app.ui.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.maestro.app.data.SessionManager
import com.maestro.shared.dto.LoginRequest
import com.maestro.shared.dto.RegisterRequest
import com.maestro.shared.repository.MaestroRepositoryImpl
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

data class AuthState(
    val isLoading: Boolean = false,
    val error: String? = null,
    val isRegistering: Boolean = false
)

class AuthViewModel(
    private val remote: MaestroRepositoryImpl
) : ViewModel() {
    private val _state = MutableStateFlow(AuthState())
    val state: StateFlow<AuthState> = _state

    fun login(email: String, password: String, onSuccess: () -> Unit) {
        viewModelScope.launch {
            _state.value = _state.value.copy(isLoading = true, error = null)
            try {
                val response = remote.login(LoginRequest(email, password))
                SessionManager.iniciar(response.token, response.user.id, response.user.name)
                onSuccess()
            } catch (e: Exception) {
                _state.value = _state.value.copy(error = "Credenciales incorrectas", isLoading = false)
            }
        }
    }

    fun register(email: String, password: String, name: String, onSuccess: () -> Unit) {
        viewModelScope.launch {
            _state.value = _state.value.copy(isLoading = true, error = null)
            try {
                val response = remote.register(RegisterRequest(email, password, name))
                SessionManager.iniciar(response.token, response.user.id, response.user.name)
                onSuccess()
            } catch (e: Exception) {
                _state.value = _state.value.copy(error = "Error al registrar. Intenta de nuevo.", isLoading = false)
            }
        }
    }

    fun toggleMode() { _state.value = _state.value.copy(isRegistering = !_state.value.isRegistering, error = null) }
}
