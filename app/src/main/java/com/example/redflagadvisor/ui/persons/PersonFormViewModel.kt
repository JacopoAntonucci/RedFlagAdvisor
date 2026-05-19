package com.example.redflagadvisor.ui.persons

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.redflagadvisor.data.repository.PersonRepository
import com.example.redflagadvisor.data.repository.TagPresetRepository
import com.example.redflagadvisor.domain.model.PersonDraft
import com.example.redflagadvisor.domain.model.SignalType
import com.example.redflagadvisor.domain.model.TagCategory
import com.example.redflagadvisor.domain.model.TagPreset
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate

data class PersonFormUiState(
    val isLoading: Boolean = true,
    val isSaving: Boolean = false,
    val personId: String? = null,
    val draft: PersonDraft = PersonDraft(),
    val physicalPresets: List<TagPreset> = emptyList(),
    val redPresets: List<TagPreset> = emptyList(),
    val greenPresets: List<TagPreset> = emptyList(),
    val customTagInput: String = "",
    val customTagCategory: TagCategory = TagCategory.PHYSICAL,
    val error: String? = null,
    val saved: Boolean = false,
)

class PersonFormViewModel(
    private val personRepository: PersonRepository,
    private val tagPresetRepository: TagPresetRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(PersonFormUiState())
    val uiState: StateFlow<PersonFormUiState> = _uiState.asStateFlow()

    fun load(personId: String?) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            try {
                val presets = tagPresetRepository.getAll()
                val person = personId?.let { personRepository.getById(it) }
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        personId = personId,
                        draft = person?.let { p ->
                            PersonDraft(
                                nickname = p.nickname,
                                profession = p.profession.orEmpty(),
                                physicalTags = p.physicalTags,
                                rating = p.rating,
                                signal = p.signal,
                                redFlags = p.redFlags,
                                greenFlags = p.greenFlags,
                                notes = p.notes.orEmpty(),
                                dateOfEncounter = p.dateOfEncounter,
                            )
                        } ?: PersonDraft(),
                        physicalPresets = presets.filter { p -> p.category == TagCategory.PHYSICAL },
                        redPresets = presets.filter { p -> p.category == TagCategory.RED_FLAG },
                        greenPresets = presets.filter { p -> p.category == TagCategory.GREEN_FLAG },
                    )
                }
            } catch (e: Exception) {
                _uiState.update { it.copy(isLoading = false, error = e.message) }
            }
        }
    }

    fun updateDraft(transform: (PersonDraft) -> PersonDraft) {
        _uiState.update { it.copy(draft = transform(it.draft)) }
    }

    fun toggleTag(category: TagCategory, tag: String) {
        _uiState.update { state ->
            val draft = when (category) {
                TagCategory.PHYSICAL -> {
                    val tags = state.draft.physicalTags.toMutableList()
                    if (tags.contains(tag)) tags.remove(tag) else tags.add(tag)
                    state.draft.copy(physicalTags = tags)
                }
                TagCategory.RED_FLAG -> {
                    val tags = state.draft.redFlags.toMutableList()
                    if (tags.contains(tag)) tags.remove(tag) else tags.add(tag)
                    state.draft.copy(redFlags = tags)
                }
                TagCategory.GREEN_FLAG -> {
                    val tags = state.draft.greenFlags.toMutableList()
                    if (tags.contains(tag)) tags.remove(tag) else tags.add(tag)
                    state.draft.copy(greenFlags = tags)
                }
            }
            state.copy(draft = draft)
        }
    }

    fun addCustomTag() {
        val tag = _uiState.value.customTagInput.trim()
        if (tag.isBlank()) return
        toggleTag(_uiState.value.customTagCategory, tag)
        _uiState.update { it.copy(customTagInput = "") }
    }

    fun setCustomTagInput(value: String) = _uiState.update { it.copy(customTagInput = value) }
    fun setCustomTagCategory(category: TagCategory) =
        _uiState.update { it.copy(customTagCategory = category) }

    fun save() {
        viewModelScope.launch {
            val draft = _uiState.value.draft
            if (draft.nickname.isBlank()) {
                _uiState.update { it.copy(error = "Il nickname è obbligatorio") }
                return@launch
            }
            _uiState.update { it.copy(isSaving = true, error = null) }
            try {
                val id = _uiState.value.personId
                if (id == null) {
                    personRepository.create(draft)
                } else {
                    personRepository.update(id, draft)
                }
                _uiState.update { it.copy(isSaving = false, saved = true) }
            } catch (e: Exception) {
                _uiState.update { it.copy(isSaving = false, error = e.message) }
            }
        }
    }

    fun setRating(rating: Int) = updateDraft { it.copy(rating = rating.coerceIn(1, 5)) }
    fun setSignal(signal: SignalType) = updateDraft { it.copy(signal = signal) }
    fun setDate(date: LocalDate?) = updateDraft { it.copy(dateOfEncounter = date) }
}
