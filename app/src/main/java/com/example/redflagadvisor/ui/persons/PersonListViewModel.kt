package com.example.redflagadvisor.ui.persons

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.redflagadvisor.data.repository.GroupRepository
import com.example.redflagadvisor.data.repository.PersonRepository
import com.example.redflagadvisor.data.repository.TagPresetRepository
import com.example.redflagadvisor.domain.model.GroupMember
import com.example.redflagadvisor.domain.model.Person
import com.example.redflagadvisor.domain.model.PersonFilters
import com.example.redflagadvisor.domain.model.PersonSort
import com.example.redflagadvisor.domain.model.SignalType
import com.example.redflagadvisor.domain.model.TagPreset
import com.example.redflagadvisor.domain.util.applyFilters
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class PersonListUiState(
    val isLoading: Boolean = true,
    val isRefreshing: Boolean = false,
    val allPersons: List<Person> = emptyList(),
    val displayedPersons: List<Person> = emptyList(),
    val members: List<GroupMember> = emptyList(),
    val tagPresets: List<TagPreset> = emptyList(),
    val filters: PersonFilters = PersonFilters(),
    val showFilters: Boolean = false,
    val error: String? = null,
)

@OptIn(FlowPreview::class)
class PersonListViewModel(
    private val personRepository: PersonRepository,
    private val groupRepository: GroupRepository,
    private val tagPresetRepository: TagPresetRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(PersonListUiState())
    val uiState: StateFlow<PersonListUiState> = _uiState.asStateFlow()

    private val queryFlow = MutableStateFlow("")

    init {
        load()
        queryFlow
            .debounce(300)
            .distinctUntilChanged()
            .onEach { query ->
                _uiState.update { state ->
                    val filters = state.filters.copy(query = query)
                    state.copy(filters = filters, displayedPersons = state.allPersons.applyFilters(filters))
                }
            }
            .launchIn(viewModelScope)
    }

    fun load() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = it.allPersons.isEmpty(), error = null) }
            try {
                val persons = personRepository.getAll()
                val members = groupRepository.getMembers(includeInactive = true)
                val presets = tagPresetRepository.getAll()
                val filters = _uiState.value.filters
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        isRefreshing = false,
                        allPersons = persons,
                        displayedPersons = persons.applyFilters(filters),
                        members = members,
                        tagPresets = presets,
                    )
                }
            } catch (e: Exception) {
                _uiState.update { it.copy(isLoading = false, isRefreshing = false, error = e.message) }
            }
        }
    }

    fun refresh() {
        _uiState.update { it.copy(isRefreshing = true) }
        load()
    }

    fun onSearchQueryChange(query: String) {
        queryFlow.value = query
    }

    fun updateFilters(filters: PersonFilters) {
        _uiState.update { state ->
            state.copy(
                filters = filters,
                displayedPersons = state.allPersons.applyFilters(filters),
            )
        }
    }

    fun setSort(sort: PersonSort) = updateFilters(_uiState.value.filters.copy(sort = sort))
    fun toggleFilters() = _uiState.update { it.copy(showFilters = !it.showFilters) }
    fun resetFilters() {
        queryFlow.value = ""
        updateFilters(PersonFilters())
    }
}
