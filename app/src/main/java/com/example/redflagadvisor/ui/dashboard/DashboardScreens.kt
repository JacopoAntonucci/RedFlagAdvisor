package com.example.redflagadvisor.ui.dashboard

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
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.width
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.redflagadvisor.domain.model.MemberDashboardStats
import com.example.redflagadvisor.domain.model.Person
import com.example.redflagadvisor.ui.components.HealthBadge
import com.example.redflagadvisor.ui.components.LoadingBox
import com.example.redflagadvisor.ui.components.RatingDisplay
import com.example.redflagadvisor.ui.components.SignalBadge
import com.example.redflagadvisor.ui.components.healthEmoji
import com.example.redflagadvisor.ui.theme.PrimaryRose
import java.time.ZoneId
import java.time.format.DateTimeFormatter

private val dateFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy")

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    viewModel: DashboardViewModel,
    onMemberClick: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val state by viewModel.uiState.collectAsState()

    Scaffold(modifier = modifier, topBar = { TopAppBar(title = { Text("La Situazione") }) }) { padding ->
        PullToRefreshBox(
            isRefreshing = state.isRefreshing,
            onRefresh = viewModel::refresh,
            modifier = Modifier.padding(padding).fillMaxSize(),
        ) {
            when {
                state.isLoading -> LoadingBox(Modifier.fillMaxSize())
                state.stats.isEmpty() -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("Nessun dato ancora")
                }
                else -> LazyColumn(
                    modifier = Modifier.fillMaxSize().padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    item {
                        ComparisonChart(
                            title = "Persone loggate",
                            labels = state.stats.map { it.member.displayName ?: "?" },
                            values = state.stats.map { it.personCount.toFloat() },
                        )
                    }
                    item {
                        ComparisonChart(
                            title = "Rating medio",
                            labels = state.stats.map { it.member.displayName ?: "?" },
                            values = state.stats.map { (it.averageRating ?: 0.0).toFloat() },
                        )
                    }
                    item {
                        ComparisonChart(
                            title = "Red flags totali",
                            labels = state.stats.map { it.member.displayName ?: "?" },
                            values = state.stats.map { it.totalRedFlags.toFloat() },
                        )
                    }
                    items(state.stats, key = { it.member.id }) { stat ->
                        MemberStatsCard(stat, onClick = { onMemberClick(stat.member.userId) })
                    }
                }
            }
        }
    }
}

@Composable
private fun ComparisonChart(title: String, labels: List<String>, values: List<Float>) {
    if (values.isEmpty()) return
    val max = values.maxOrNull()?.coerceAtLeast(1f) ?: 1f
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(title, style = MaterialTheme.typography.titleSmall)
            labels.forEachIndexed { index, label ->
                val value = values.getOrElse(index) { 0f }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        label.take(10),
                        style = MaterialTheme.typography.labelSmall,
                        modifier = Modifier.width(72.dp),
                    )
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(16.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .background(PrimaryRose.copy(alpha = 0.15f)),
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(fraction = value / max)
                                .height(16.dp)
                                .clip(RoundedCornerShape(4.dp))
                                .background(PrimaryRose),
                        )
                    }
                    Text(
                        "%.1f".format(value),
                        style = MaterialTheme.typography.labelSmall,
                        modifier = Modifier.padding(start = 8.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun MemberStatsCard(stat: MemberDashboardStats, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
    ) {
        Column(Modifier.padding(16.dp)) {
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    stat.member.displayName ?: "Membro",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    HealthBadge(stat.healthIndex)
                    Text(
                        " ${healthEmoji(stat.healthIndex)} Indice Salute",
                        style = MaterialTheme.typography.labelSmall,
                        modifier = Modifier.padding(start = 4.dp),
                    )
                }
            }
            Spacer(Modifier.height(8.dp))
            Text("👥 ${stat.personCount} persone")
            stat.averageRating?.let { Text("⭐ Media: ${"%.1f".format(it)}") }
            Text("🚩 ${stat.totalRedFlags} red flags · 💚 ${stat.totalGreenFlags} green flags")
            stat.lastActivity?.let {
                val formatted = it.atZone(ZoneId.systemDefault()).format(dateFormatter)
                Text("📅 Ultima attività: $formatted", style = MaterialTheme.typography.labelSmall)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MemberEntriesScreen(
    viewModel: DashboardViewModel,
    userId: String,
    onBack: () -> Unit,
    onPersonClick: (String) -> Unit,
) {
    val state by viewModel.uiState.collectAsState()
    val memberName = state.stats.find { it.member.userId == userId }?.member?.displayName ?: "Membro"

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Entry di $memberName") },
                navigationIcon = {
                    androidx.compose.material3.TextButton(onClick = onBack) { Text("Indietro") }
                },
            )
        },
    ) { padding ->
        LazyColumn(
            Modifier.padding(padding).fillMaxSize().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            items(state.memberEntries, key = { it.id }) { person ->
                MemberEntryItem(person, onClick = { onPersonClick(person.id) })
            }
        }
    }
}

@Composable
private fun MemberEntryItem(person: Person, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
    ) {
        Row(
            Modifier.padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column {
                Text(person.nickname, style = MaterialTheme.typography.titleSmall)
                RatingDisplay(person.rating)
            }
            SignalBadge(person.signal)
        }
    }
}
