package com.example.redflagadvisor.ui.persons

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Sort
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.redflagadvisor.domain.model.Person
import com.example.redflagadvisor.domain.model.PersonFilters
import com.example.redflagadvisor.domain.model.PersonSort
import com.example.redflagadvisor.domain.model.SignalType
import com.example.redflagadvisor.domain.model.TagCategory
import com.example.redflagadvisor.ui.components.LoadingBox
import com.example.redflagadvisor.ui.components.RatingDisplay
import com.example.redflagadvisor.ui.components.RatingPicker
import com.example.redflagadvisor.ui.components.SignalBadge
import com.example.redflagadvisor.ui.components.TagFlow
import com.example.redflagadvisor.ui.components.signalEmoji
import java.time.format.DateTimeFormatter

private val dateFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy")

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PersonListScreen(
    viewModel: PersonListViewModel,
    onPersonClick: (String) -> Unit,
    onAddClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val state by viewModel.uiState.collectAsState()

    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = { Text("Persone") },
                actions = {
                    IconButton(onClick = viewModel::toggleFilters) {
                        Icon(Icons.Default.FilterList, contentDescription = "Filtri")
                    }
                    IconButton(onClick = { viewModel.setSort(
                        when (state.filters.sort) {
                            PersonSort.DATE_DESC -> PersonSort.RATING_DESC
                            PersonSort.RATING_DESC -> PersonSort.SIGNAL
                            else -> PersonSort.DATE_DESC
                        },
                    ) }) {
                        Icon(Icons.Default.Sort, contentDescription = "Ordina")
                    }
                },
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = onAddClick) {
                Icon(Icons.Default.Add, contentDescription = "Aggiungi")
            }
        },
    ) { padding ->
        Column(Modifier.padding(padding)) {
            OutlinedTextField(
                value = state.filters.query,
                onValueChange = viewModel::onSearchQueryChange,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                placeholder = { Text("Cerca nickname, professione, note...") },
                leadingIcon = { Icon(Icons.Default.Search, null) },
                singleLine = true,
            )
            if (state.filters.isActive) {
                TextButton(
                    onClick = viewModel::resetFilters,
                    modifier = Modifier.padding(horizontal = 16.dp),
                ) { Text("Reset filtri") }
            }
            PullToRefreshBox(
                isRefreshing = state.isRefreshing,
                onRefresh = viewModel::refresh,
                modifier = Modifier.fillMaxSize(),
            ) {
                when {
                    state.isLoading -> LoadingBox(Modifier.fillMaxSize())
                    state.displayedPersons.isEmpty() -> Box(
                        Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center,
                    ) { Text("Nessuna persona trovata") }
                    else -> LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        items(state.displayedPersons, key = { it.id }) { person ->
                            PersonListItem(person, onClick = { onPersonClick(person.id) })
                        }
                        item { Spacer(Modifier.height(80.dp)) }
                    }
                }
            }
        }
    }

    if (state.showFilters) {
        FilterBottomSheet(
            state = state,
            onDismiss = viewModel::toggleFilters,
            onApply = viewModel::updateFilters,
        )
    }
}

@Composable
private fun PersonListItem(person: Person, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .clickable(onClick = onClick),
    ) {
        Column(Modifier.padding(16.dp)) {
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(person.nickname, style = MaterialTheme.typography.titleMedium)
                SignalBadge(person.signal)
            }
            person.profession?.let {
                Text(it, style = MaterialTheme.typography.bodySmall)
            }
            Row(Modifier.padding(top = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                RatingDisplay(person.rating)
                Spacer(Modifier.weight(1f))
                Text(
                    "da ${person.loggedByName ?: "membro"}",
                    style = MaterialTheme.typography.labelSmall,
                )
            }
            if (person.redFlags.isNotEmpty()) {
                Text(
                    "🚩 ${person.redFlags.take(3).joinToString(", ")}",
                    style = MaterialTheme.typography.labelSmall,
                    modifier = Modifier.padding(top = 4.dp),
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun FilterBottomSheet(
    state: PersonListUiState,
    onDismiss: () -> Unit,
    onApply: (PersonFilters) -> Unit,
) {
    var filters = state.filters
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = sheetState) {
        Column(Modifier.padding(16.dp).verticalScroll(rememberScrollState())) {
            Text("Filtri", style = MaterialTheme.typography.titleLarge)
            Text("Segnale", modifier = Modifier.padding(top = 12.dp))
            TagFlow(
                tags = SignalType.entries.map { signalEmoji(it) + " " + it.name.lowercase() },
                selected = filters.signals.map { signalEmoji(it) + " " + it.name.lowercase() }.toSet(),
                onToggle = { label ->
                    val signal = SignalType.entries.first { signalEmoji(it) + " " + it.name.lowercase() == label }
                    val signals = filters.signals.toMutableSet()
                    if (signal in signals) signals.remove(signal) else signals.add(signal)
                    filters = filters.copy(signals = signals)
                },
            )
            Text("Valutazione minima: ${filters.minRating ?: 1}", modifier = Modifier.padding(top = 12.dp))
            Slider(
                value = (filters.minRating ?: 1).toFloat(),
                onValueChange = { filters = filters.copy(minRating = it.toInt()) },
                valueRange = 1f..5f,
                steps = 3,
            )
            OutlinedTextField(
                value = filters.profession,
                onValueChange = { filters = filters.copy(profession = it) },
                label = { Text("Professione") },
                modifier = Modifier.fillMaxWidth(),
            )
            Text("Red flags", modifier = Modifier.padding(top = 8.dp))
            TagFlow(
                tags = state.tagPresets.filter { it.category == TagCategory.RED_FLAG }.map { it.label },
                selected = filters.redFlags,
                onToggle = { tag ->
                    val flags = filters.redFlags.toMutableSet()
                    if (tag in flags) flags.remove(tag) else flags.add(tag)
                    filters = filters.copy(redFlags = flags)
                },
            )
            Text("Caratteristiche fisiche", modifier = Modifier.padding(top = 8.dp))
            TagFlow(
                tags = state.tagPresets.filter { it.category == TagCategory.PHYSICAL }.map { it.label },
                selected = filters.physicalTags,
                onToggle = { tag ->
                    val tags = filters.physicalTags.toMutableSet()
                    if (tag in tags) tags.remove(tag) else tags.add(tag)
                    filters = filters.copy(physicalTags = tags)
                },
            )
            Text("Loggato da", modifier = Modifier.padding(top = 8.dp))
            TagFlow(
                tags = state.members.filter { it.isActive }.map { it.displayName ?: "?" },
                selected = state.members.filter { filters.loggedByIds.contains(it.userId) }
                    .map { it.displayName ?: "?" }.toSet(),
                onToggle = { name ->
                    val member = state.members.first { it.displayName == name }
                    val ids = filters.loggedByIds.toMutableSet()
                    if (member.userId in ids) ids.remove(member.userId) else ids.add(member.userId)
                    filters = filters.copy(loggedByIds = ids)
                },
            )
            Row(Modifier.fillMaxWidth().padding(vertical = 16.dp), horizontalArrangement = Arrangement.End) {
                TextButton(onClick = onDismiss) { Text("Annulla") }
                TextButton(onClick = { onApply(filters); onDismiss() }) { Text("Applica") }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PersonDetailScreen(
    viewModel: PersonDetailViewModel,
    onBack: () -> Unit,
    onEdit: (String) -> Unit,
) {
    val state by viewModel.uiState.collectAsState()

    if (state.deleted) {
        onBack()
        return
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(state.person?.nickname ?: "Dettaglio") },
                navigationIcon = {
                    TextButton(onClick = onBack) { Text("Indietro") }
                },
                actions = {
                    if (state.canEdit) {
                        IconButton(onClick = { state.person?.id?.let(onEdit) }) {
                            Icon(Icons.Default.Edit, contentDescription = "Modifica")
                        }
                    }
                    if (state.canDelete) {
                        IconButton(onClick = viewModel::showDeleteConfirm) {
                            Icon(Icons.Default.Delete, contentDescription = "Elimina")
                        }
                    }
                },
            )
        },
    ) { padding ->
        val person = state.person
        when {
            state.isLoading -> LoadingBox(Modifier.fillMaxSize().padding(padding))
            person == null -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("Persona non trovata")
            }
            else -> Column(
                Modifier
                    .padding(padding)
                    .padding(16.dp)
                    .verticalScroll(rememberScrollState()),
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    SignalBadge(person.signal)
                    RatingDisplay(person.rating)
                }
                person.profession?.let {
                    Text("Professione: $it", modifier = Modifier.padding(top = 8.dp))
                }
                person.dateOfEncounter?.let {
                    Text("Data uscita: ${it.format(dateFormatter)}", modifier = Modifier.padding(top = 4.dp))
                }
                Text(
                    "Loggato da: ${person.loggedByName ?: "membro"}",
                    style = MaterialTheme.typography.labelMedium,
                    modifier = Modifier.padding(top = 8.dp),
                )
                Text(
                    "Ultima modifica: ${person.updatedAt.atZone(java.time.ZoneId.systemDefault()).format(dateFormatter)}",
                    style = MaterialTheme.typography.labelSmall,
                )
                if (person.physicalTags.isNotEmpty()) {
                    Text("Caratteristiche", modifier = Modifier.padding(top = 12.dp))
                    TagFlow(tags = person.physicalTags)
                }
                if (person.redFlags.isNotEmpty()) {
                    Text("Red flags", modifier = Modifier.padding(top = 12.dp))
                    TagFlow(tags = person.redFlags)
                }
                if (person.greenFlags.isNotEmpty()) {
                    Text("Green flags", modifier = Modifier.padding(top = 12.dp))
                    TagFlow(tags = person.greenFlags)
                }
                person.notes?.let {
                    Text("Note", style = MaterialTheme.typography.titleSmall, modifier = Modifier.padding(top = 12.dp))
                    Text(it)
                }
            }
        }
    }

    if (state.showDeleteConfirm) {
        AlertDialog(
            onDismissRequest = viewModel::hideDeleteConfirm,
            title = { Text("Eliminare questa entry?") },
            text = { Text("L'entry verrà nascosta ma non cancellata definitivamente.") },
            confirmButton = {
                TextButton(onClick = viewModel::delete) { Text("Elimina") }
            },
            dismissButton = {
                TextButton(onClick = viewModel::hideDeleteConfirm) { Text("Annulla") }
            },
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PersonFormScreen(
    viewModel: PersonFormViewModel,
    onBack: () -> Unit,
    onSaved: () -> Unit,
) {
    val state by viewModel.uiState.collectAsState()
    if (state.saved) {
        onSaved()
        return
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (state.personId == null) "Nuova persona" else "Modifica") },
                navigationIcon = { TextButton(onClick = onBack) { Text("Annulla") } },
                actions = {
                    TextButton(onClick = viewModel::save, enabled = !state.isSaving) {
                        Text(if (state.isSaving) "..." else "Salva")
                    }
                },
            )
        },
    ) { padding ->
        if (state.isLoading) {
            LoadingBox(Modifier.fillMaxSize().padding(padding))
        } else {
            Column(
                Modifier
                    .padding(padding)
                    .padding(16.dp)
                    .verticalScroll(rememberScrollState()),
            ) {
                OutlinedTextField(
                    value = state.draft.nickname,
                    onValueChange = { viewModel.updateDraft { d -> d.copy(nickname = it) } },
                    label = { Text("Nickname *") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                )
                OutlinedTextField(
                    value = state.draft.profession,
                    onValueChange = { viewModel.updateDraft { d -> d.copy(profession = it) } },
                    label = { Text("Professione") },
                    modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                    singleLine = true,
                )
                Text("Valutazione *", modifier = Modifier.padding(top = 12.dp))
                RatingPicker(state.draft.rating, viewModel::setRating)
                Text("Segnale *", modifier = Modifier.padding(top = 8.dp))
                TagFlow(
                    tags = SignalType.entries.map { signalEmoji(it) },
                    selected = setOf(signalEmoji(state.draft.signal)),
                    onToggle = { emoji ->
                        val signal = SignalType.entries.first { signalEmoji(it) == emoji }
                        viewModel.setSignal(signal)
                    },
                )
                TagSection("Caratteristiche fisiche", state.physicalPresets.map { it.label }, state.draft.physicalTags, TagCategory.PHYSICAL, viewModel)
                TagSection("Red flags", state.redPresets.map { it.label }, state.draft.redFlags, TagCategory.RED_FLAG, viewModel)
                TagSection("Green flags", state.greenPresets.map { it.label }, state.draft.greenFlags, TagCategory.GREEN_FLAG, viewModel)
                OutlinedTextField(
                    value = state.customTagInput,
                    onValueChange = viewModel::setCustomTagInput,
                    label = { Text("Tag custom") },
                    modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                    trailingIcon = {
                        TextButton(onClick = {
                            viewModel.setCustomTagCategory(TagCategory.PHYSICAL)
                            viewModel.addCustomTag()
                        }) { Text("+") }
                    },
                )
                OutlinedTextField(
                    value = state.draft.notes,
                    onValueChange = { viewModel.updateDraft { d -> d.copy(notes = it) } },
                    label = { Text("Note / Recensione") },
                    modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                    minLines = 3,
                )
                state.error?.let {
                    Text(it, color = MaterialTheme.colorScheme.error, modifier = Modifier.padding(top = 8.dp))
                }
            }
        }
    }
}

@Composable
private fun TagSection(
    title: String,
    presets: List<String>,
    selected: List<String>,
    category: TagCategory,
    viewModel: PersonFormViewModel,
) {
    Text(title, modifier = Modifier.padding(top = 12.dp))
    TagFlow(
        tags = presets,
        selected = selected.toSet(),
        onToggle = { viewModel.toggleTag(category, it) },
    )
}
