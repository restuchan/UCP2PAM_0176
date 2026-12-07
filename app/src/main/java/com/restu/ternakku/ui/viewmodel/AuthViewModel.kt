package com.restu.ternakku.ui.viewmodel

import android.util.Patterns
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.restu.ternakku.data.ApiResult
import com.restu.ternakku.data.repository.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class AuthUiState(
    val isLoading: Boolean = false,
    val error: String? = null
)

class AuthViewModel(private val repo: AuthRepository) : ViewModel() {

    /** null = masih membaca token dari DataStore, true = sudah login, false = belum login. */
    val isLoggedIn: StateFlow<Boolean?> = repo.token
        .map { !it.isNullOrEmpty() }
        .stateIn(viewModelScope, SharingStarted.Eagerly, null)

    private val _state = MutableStateFlow(AuthUiState())
    val state: StateFlow<AuthUiState> = _state.asStateFlow()

    fun clearError() {
        _state.value = _state.value.copy(error = null)
    }

    fun login(email: String, password: String) {
        val e = email.trim()
        when {
            e.isEmpty() || password.isEmpty() -> {
                _state.value = AuthUiState(error = "Email dan password wajib diisi")
                return
            }
            !Patterns.EMAIL_ADDRESS.matcher(e).matches() -> {
                _state.value = AuthUiState(error = "Format email tidak valid")
                return
            }
        }
        viewModelScope.launch {
            _state.value = AuthUiState(isLoading = true)
            when (val r = repo.login(e, password)) {
                // token tersimpan -> isLoggedIn berubah -> NavGraph pindah ke Home
                is ApiResult.Success -> _state.value = AuthUiState()
                is ApiResult.Error -> _state.value = AuthUiState(error = r.message)
            }
        }
    }

    fun register(username: String, email: String, password: String, onSuccess: (String) -> Unit) {
        val u = username.trim()
        val e = email.trim()
        val err = when {
            u.length < 3 -> "Username minimal 3 karakter"
            u.any { it.isWhitespace() } -> "Username tidak boleh mengandung spasi"
            !Patterns.EMAIL_ADDRESS.matcher(e).matches() -> "Format email tidak valid"
            password.length < 8 -> "Password minimal 8 karakter"
            else -> null
        }
        if (err != null) {
            _state.value = AuthUiState(error = err)
            return
        }
        viewModelScope.launch {
            _state.value = AuthUiState(isLoading = true)
            when (val r = repo.register(u, e, password)) {
                is ApiResult.Success -> {
                    _state.value = AuthUiState()
                    onSuccess(r.data)
                }
                is ApiResult.Error -> _state.value = AuthUiState(error = r.message)
            }
        }
    }

    fun logout() {
        viewModelScope.launch { repo.logout() }
    }
}