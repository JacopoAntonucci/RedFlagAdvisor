package com.example.redflagadvisor.ui.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.redflagadvisor.data.repository.AuthRepository
import com.example.redflagadvisor.data.repository.GroupRepository
import com.example.redflagadvisor.domain.model.InviteValidation
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class AuthUiState(
    val isLoading: Boolean = false,
    val inviteToken: String = "",
    val inviteValidation: InviteValidation? = null,
    val email: String = "",
    val password: String = "",
    val confirmPassword: String = "",
    val nickname: String = "",
    val error: String? = null,
    val isAuthenticated: Boolean = false,
    val needsNickname: Boolean = false,
    val isRegisterMode: Boolean = false,
)

class AuthViewModel(
    private val authRepository: AuthRepository,
    private val groupRepository: GroupRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(AuthUiState(isLoading = true))
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    init {
        checkSession()
    }

    fun setInviteToken(token: String) {
        _uiState.update { it.copy(inviteToken = token) }
        if (token.isNotBlank()) validateInvite(token)
    }

    fun setEmail(value: String) = _uiState.update { it.copy(email = value) }
    fun setPassword(value: String) = _uiState.update { it.copy(password = value) }
    fun setConfirmPassword(value: String) = _uiState.update { it.copy(confirmPassword = value) }
    fun setNickname(value: String) = _uiState.update { it.copy(nickname = value.take(20)) }
    fun setRegisterMode(register: Boolean) = _uiState.update { it.copy(isRegisterMode = register) }
    fun clearError() = _uiState.update { it.copy(error = null) }

    fun validateInvite(token: String = _uiState.value.inviteToken) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            try {
                val validation = authRepository.validateInviteToken(token.trim())
                _uiState.update {
                    it.copy(isLoading = false, inviteValidation = validation, inviteToken = token.trim())
                }
            } catch (e: Exception) {
                _uiState.update { it.copy(isLoading = false, error = e.message) }
            }
        }
    }

    fun signIn() {
        viewModelScope.launch {
            val state = _uiState.value
            _uiState.update { it.copy(isLoading = true, error = null) }
            try {
                authRepository.signIn(state.email.trim(), state.password)
                acceptInviteIfNeeded()
                refreshAuthState()
            } catch (e: Exception) {
                _uiState.update { it.copy(isLoading = false, error = e.message ?: "Login fallito") }
            }
        }
    }

    fun signUp() {
        viewModelScope.launch {
            val state = _uiState.value
            if (state.inviteToken.isBlank() || state.inviteValidation?.isValid != true) {
                _uiState.update { it.copy(error = "Serve un link invito valido") }
                return@launch
            }
            if (state.password != state.confirmPassword) {
                _uiState.update { it.copy(error = "Le password non coincidono") }
                return@launch
            }
            if (state.password.length < 6) {
                _uiState.update { it.copy(error = "Password minimo 6 caratteri") }
                return@launch
            }
            _uiState.update { it.copy(isLoading = true, error = null) }
            try {
                authRepository.signUp(state.email.trim(), state.password)
                acceptInviteIfNeeded()
                refreshAuthState()
            } catch (e: Exception) {
                _uiState.update { it.copy(isLoading = false, error = e.message ?: "Registrazione fallita") }
            }
        }
    }

    fun saveNickname(onSuccess: () -> Unit) {
        viewModelScope.launch {
            val nickname = _uiState.value.nickname.trim()
            if (nickname.isBlank()) {
                _uiState.update { it.copy(error = "Inserisci un nickname") }
                return@launch
            }
            _uiState.update { it.copy(isLoading = true, error = null) }
            try {
                groupRepository.updateDisplayName(nickname)
                _uiState.update { it.copy(isLoading = false, needsNickname = false) }
                onSuccess()
            } catch (e: Exception) {
                _uiState.update { it.copy(isLoading = false, error = e.message) }
            }
        }
    }

    private suspend fun acceptInviteIfNeeded() {
        val token = _uiState.value.inviteToken
        if (token.isNotBlank()) {
            try {
                authRepository.acceptInvite(token)
            } catch (_: Exception) {
                // Already member — ignore
            }
        }
    }

    fun checkSession() {
        viewModelScope.launch {
            refreshAuthState()
        }
    }

    private suspend fun refreshAuthState() {
        val loggedIn = authRepository.isLoggedIn()
        if (!loggedIn) {
            _uiState.update { it.copy(isLoading = false, isAuthenticated = false, needsNickname = false) }
            return
        }
        val member = groupRepository.getCurrentMember()
        val needsNickname = member?.displayName.isNullOrBlank()
        _uiState.update {
            it.copy(
                isLoading = false,
                isAuthenticated = true,
                needsNickname = needsNickname,
            )
        }
    }
}
