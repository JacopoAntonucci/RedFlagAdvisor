package com.example.redflagadvisor.ui.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.redflagadvisor.data.repository.DashboardRepository
import com.example.redflagadvisor.data.repository.PersonRepository
import com.example.redflagadvisor.domain.model.MemberDashboardStats
import com.example.redflagadvisor.domain.model.Person
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class DashboardUiState(
    val isLoading: Boolean = true,
    val isRefreshing: Boolean = false,
    val stats: List<MemberDashboardStats> = emptyList(),
    val selectedMemberId: String? = null,
    val memberEntries: List<Person> = emptyList(),
    val error: String? = null,
)

class DashboardViewModel(
    private val dashboardRepository: DashboardRepository,
    private val personRepository: PersonRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(DashboardUiState())
    val uiState: StateFlow<DashboardUiState> = _uiState.asStateFlow()

    init {
        load()
    }

    fun load() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = it.stats.isEmpty(), error = null) }
            try {
                val stats = dashboardRepository.getMemberStats()
                _uiState.update { it.copy(isLoading = false, isRefreshing = false, stats = stats) }
            } catch (e: Exception) {
                _uiState.update { it.copy(isLoading = false, isRefreshing = false, error = e.message) }
            }
        }
    }

    fun refresh() {
        _uiState.update { it.copy(isRefreshing = true) }
        load()
    }

    fun selectMember(userId: String?) {
        viewModelScope.launch {
            if (userId == null) {
                _uiState.update { it.copy(selectedMemberId = null, memberEntries = emptyList()) }
                return@launch
            }
            try {
                val entries = personRepository.getByMember(userId)
                _uiState.update { it.copy(selectedMemberId = userId, memberEntries = entries) }
            } catch (e: Exception) {
                _uiState.update { it.copy(error = e.message) }
            }
        }
    }

    fun clearSelection() = selectMember(null)
}
