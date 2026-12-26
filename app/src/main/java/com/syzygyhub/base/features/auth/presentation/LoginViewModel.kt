package com.syzygyhub.base.features.auth.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.syzygyhub.base.features.auth.domain.AuthRepositoryProtocol
import com.syzygyhub.base.features.auth.domain.LoginError
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class LoginUiState(
    val email: String = "",
    val password: String = "",
    val isLoading: Boolean = false,
    val error: LoginError? = null,
    val isDemoMode: Boolean = false,
) {
    val isSubmitEnabled: Boolean
        get() = email.isNotBlank() && password.isNotEmpty() && !isLoading
}

/** Login screen state. A successful login changes the session, which changes the screen. */
class LoginViewModel(
    private val auth: AuthRepositoryProtocol,
) : ViewModel() {
    private val _uiState = MutableStateFlow(LoginUiState(isDemoMode = auth.isDemoMode))
    val uiState: StateFlow<LoginUiState> = _uiState.asStateFlow()

    fun onEmailChanged(email: String) {
        _uiState.update { it.copy(email = email, error = null) }
    }

    fun onPasswordChanged(password: String) {
        _uiState.update { it.copy(password = password, error = null) }
    }

    fun onLoginClicked() {
        val state = _uiState.value
        if (!state.isSubmitEnabled) return
        _uiState.update { it.copy(isLoading = true, error = null) }

        viewModelScope.launch {
            val error = auth.login(state.email.trim(), state.password)
            _uiState.update {
                // The view model can outlive the screen, so the password is not kept after success.
                if (error == null) {
                    LoginUiState(isDemoMode = it.isDemoMode)
                } else {
                    it.copy(isLoading = false, error = error)
                }
            }
        }
    }
}
