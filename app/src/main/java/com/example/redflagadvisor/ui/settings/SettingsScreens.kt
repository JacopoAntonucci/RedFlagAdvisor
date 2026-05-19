package com.example.redflagadvisor.ui.settings

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.redflagadvisor.domain.model.GroupMember
import com.example.redflagadvisor.domain.model.InviteLink
import com.example.redflagadvisor.domain.model.MemberRole
import com.example.redflagadvisor.ui.components.LoadingBox
import java.time.ZoneId
import java.time.format.DateTimeFormatter

private val dateFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm")

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    viewModel: SettingsViewModel,
    modifier: Modifier = Modifier,
) {
    val state by viewModel.uiState.collectAsState()
  val context = LocalContext.current
    var memberToRemove by remember { mutableStateOf<GroupMember?>(null) }

    if (state.loggedOut) return

    Scaffold(modifier = modifier, topBar = { TopAppBar(title = { Text("Impostazioni") }) }) { padding ->
        if (state.isLoading) {
            LoadingBox(Modifier.fillMaxSize().padding(padding))
        } else {
            LazyColumn(
                modifier = Modifier
                    .padding(padding)
                    .fillMaxSize()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                item {
                    Text("Profilo", style = MaterialTheme.typography.titleMedium)
                    OutlinedTextField(
                        value = state.displayName,
                        onValueChange = viewModel::setDisplayName,
                        label = { Text("Nickname") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                    )
                    Text("Email: ${state.email}", style = MaterialTheme.typography.bodySmall)
                    Button(
                        onClick = viewModel::saveDisplayName,
                        modifier = Modifier.padding(top = 8.dp),
                    ) { Text("Salva nickname") }
                    if (state.saved) {
                        Text("Salvato!", color = MaterialTheme.colorScheme.tertiary)
                    }
                }

                if (state.isAdmin) {
                    item { HorizontalDivider() }
                    item {
                        Text("Inviti", style = MaterialTheme.typography.titleMedium)
                        Row(
                            Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text("Monouso")
                            Switch(checked = state.monoUse, onCheckedChange = viewModel::setMonoUse)
                        }
                        Button(onClick = viewModel::createInvite) {
                            Text("Genera link invito (48h)")
                        }
                        state.lastCreatedInviteUrl?.let { url ->
                            Card(Modifier.fillMaxWidth().padding(top = 8.dp)) {
                                Column(Modifier.padding(12.dp)) {
                                    Text("Link creato:", style = MaterialTheme.typography.labelSmall)
                                    Text(url, style = MaterialTheme.typography.bodySmall)
                                    TextButton(onClick = {
                                        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                        clipboard.setPrimaryClip(ClipData.newPlainText("invite", url))
                                    }) { Text("Copia link") }
                                }
                            }
                        }
                    }
                    items(state.inviteLinks, key = { it.id }) { link ->
                        InviteLinkItem(link, onRevoke = { viewModel.revokeInvite(link.id) })
                    }
                    item { HorizontalDivider() }
                    item { Text("Membri", style = MaterialTheme.typography.titleMedium) }
                    items(state.members, key = { it.id }) { member ->
                        MemberItem(
                            member,
                            onRemove = { memberToRemove = member },
                        )
                    }
                }

                item {
                    HorizontalDivider()
                    OutlinedButton(
                        onClick = viewModel::logout,
                        modifier = Modifier.fillMaxWidth(),
                    ) { Text("Esci") }
                    Text(
                        "Red Flag Advisor v1.0",
                        style = MaterialTheme.typography.labelSmall,
                        modifier = Modifier.padding(top = 16.dp),
                    )
                }
            }
        }
        state.error?.let {
            Text(it, color = MaterialTheme.colorScheme.error, modifier = Modifier.padding(16.dp))
        }
    }

    memberToRemove?.let { member ->
        AlertDialog(
            onDismissRequest = { memberToRemove = null },
            title = { Text("Rimuovere ${member.displayName}?") },
            text = { Text("Perderà l'accesso al gruppo. Le sue entry resteranno visibili.") },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.removeMember(member.id)
                    memberToRemove = null
                }) { Text("Rimuovi") }
            },
            dismissButton = {
                TextButton(onClick = { memberToRemove = null }) { Text("Annulla") }
            },
        )
    }
}

@Composable
private fun InviteLinkItem(link: InviteLink, onRevoke: () -> Unit) {
    Card(Modifier.fillMaxWidth()) {
        Row(
            Modifier.padding(12.dp).fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column {
                Text("Token: ${link.token.take(8)}...", style = MaterialTheme.typography.bodySmall)
                Text(
                    "Scade: ${link.expiresAt.atZone(ZoneId.systemDefault()).format(dateFormatter)}",
                    style = MaterialTheme.typography.labelSmall,
                )
                Text("Usi: ${link.usesCount}${link.maxUses?.let { "/$it" } ?: ""}")
            }
            TextButton(onClick = onRevoke) { Text("Revoca") }
        }
    }
}

@Composable
private fun MemberItem(member: GroupMember, onRemove: () -> Unit) {
    Card(Modifier.fillMaxWidth()) {
        Row(
            Modifier.padding(12.dp).fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column {
                Text(member.displayName ?: "Senza nickname", style = MaterialTheme.typography.titleSmall)
                Text(
                    if (member.role == MemberRole.ADMIN) "Admin" else "Membro",
                    style = MaterialTheme.typography.labelSmall,
                )
            }
            if (member.role != MemberRole.ADMIN) {
                TextButton(onClick = onRemove) { Text("Rimuovi") }
            }
        }
    }
}
