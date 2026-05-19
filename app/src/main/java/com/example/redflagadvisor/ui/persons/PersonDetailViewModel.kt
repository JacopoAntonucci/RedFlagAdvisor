package com.example.redflagadvisor.ui.persons

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.redflagadvisor.data.repository.AuthRepository
import com.example.redflagadvisor.data.repository.GroupRepository
import com.example.redflagadvisor.data.repository.PersonRepository
import com.example.redflagadvisor.domain.model.Person
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class PersonDetailUiState(
    val isLoading: Boolean = true,
    val person: Person? = null,
    val canEdit: Boolean = false,
    val canDelete: Boolean = false,
    val showDeleteConfirm: Boolean = false,
    val deleted: Boolean = false,
    val error: String? = null,
)

class PersonDetailViewModel(
    private val personRepository: PersonRepository,
    private val authRepository: AuthRepository,
    private val groupRepository: GroupRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(PersonDetailUiState())
    val uiState: StateFlow<PersonDetailUiState> = _uiState.asStateFlow()

    fun load(personId: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            try {
                val person = personRepository.getById(personId)
                val userId = authRepository.currentUserId
                val isAdmin = groupRepository.isAdmin()
                val isOwner = person?.loggedBy == userId
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        person = person,
                        canEdit = isOwner,
                        canDelete = isOwner || isAdmin,
                    )
                }
            } catch (e: Exception) {
                _uiState.update { it.copy(isLoading = false, error = e.message) }
            }
        }
    }

    fun showDeleteConfirm() = _uiState.update { it.copy(showDeleteConfirm = true) }
    fun hideDeleteConfirm() = _uiState.update { it.copy(showDeleteConfirm = false) }

    fun delete() {
        viewModelScope.launch {
            val id = _uiState.value.person?.id ?: return@launch
            try {
                personRepository.softDelete(id)
                _uiState.update { it.copy(deleted = true, showDeleteConfirm = false) }
            } catch (e: Exception) {
                _uiState.update { it.copy(error = e.message, showDeleteConfirm = false) }
            }
        }
    }
}
