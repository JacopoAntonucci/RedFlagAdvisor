package com.example.redflagadvisor.ui.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.redflagadvisor.data.repository.AuthRepository
import com.example.redflagadvisor.data.repository.GroupRepository
import com.example.redflagadvisor.data.repository.InviteRepository
import com.example.redflagadvisor.domain.model.GroupMember
import com.example.redflagadvisor.domain.model.InviteLink
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class SettingsUiState(
    val isLoading: Boolean = true,
    val displayName: String = "",
    val email: String = "",
    val isAdmin: Boolean = false,
    val members: List<GroupMember> = emptyList(),
    val inviteLinks: List<InviteLink> = emptyList(),
    val lastCreatedInviteUrl: String? = null,
    val monoUse: Boolean = true,
    val error: String? = null,
    val saved: Boolean = false,
    val loggedOut: Boolean = false,
)

class SettingsViewModel(
    private val authRepository: AuthRepository,
    private val groupRepository: GroupRepository,
    private val inviteRepository: InviteRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(SettingsUiState())
    val uiState: StateFlow<SettingsUiState> = _uiState.asStateFlow()

    init {
        load()
    }

    fun load() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            try {
                val member = groupRepository.getCurrentMember()
                val isAdmin = groupRepository.isAdmin()
                val members = groupRepository.getMembers(includeInactive = false)
                val links = if (isAdmin) inviteRepository.getActiveLinks() else emptyList()
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        displayName = member?.displayName.orEmpty(),
                        email = authRepository.currentUser?.email.orEmpty(),
                        isAdmin = isAdmin,
                        members = members,
                        inviteLinks = links,
                    )
                }
            } catch (e: Exception) {
                _uiState.update { it.copy(isLoading = false, error = e.message) }
            }
        }
    }

    fun setDisplayName(value: String) = _uiState.update { it.copy(displayName = value.take(20)) }
    fun setMonoUse(value: Boolean) = _uiState.update { it.copy(monoUse = value) }

    fun saveDisplayName() {
        viewModelScope.launch {
            val name = _uiState.value.displayName.trim()
            if (name.isBlank()) {
                _uiState.update { it.copy(error = "Nickname obbligatorio") }
                return@launch
            }
            try {
                groupRepository.updateDisplayName(name)
                _uiState.update { it.copy(saved = true, error = null) }
                load()
            } catch (e: Exception) {
                _uiState.update { it.copy(error = e.message) }
            }
        }
    }

    fun createInvite() {
        viewModelScope.launch {
            try {
                val link = inviteRepository.createLink(
                    expiresInHours = 48,
                    maxUses = if (_uiState.value.monoUse) 1 else null,
                )
                val url = inviteRepository.buildInviteUrl(link.token)
                _uiState.update { it.copy(lastCreatedInviteUrl = url) }
                load()
            } catch (e: Exception) {
                _uiState.update { it.copy(error = e.message) }
            }
        }
    }

    fun revokeInvite(id: String) {
        viewModelScope.launch {
            try {
                inviteRepository.revokeLink(id)
                load()
            } catch (e: Exception) {
                _uiState.update { it.copy(error = e.message) }
            }
        }
    }

    fun removeMember(memberId: String) {
        viewModelScope.launch {
            try {
                groupRepository.removeMember(memberId)
                load()
            } catch (e: Exception) {
                _uiState.update { it.copy(error = e.message) }
            }
        }
    }

    fun logout() {
        viewModelScope.launch {
            authRepository.signOut()
            _uiState.update { it.copy(loggedOut = true) }
        }
    }
}
