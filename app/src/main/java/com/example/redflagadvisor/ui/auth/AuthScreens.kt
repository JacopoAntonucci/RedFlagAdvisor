package com.example.redflagadvisor.ui.auth

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.example.redflagadvisor.ui.components.HealthBadge
import com.example.redflagadvisor.ui.components.LoadingBox
import com.example.redflagadvisor.domain.model.HealthIndex

@Composable
fun InviteEntryScreen(
    viewModel: AuthViewModel,
    onContinue: () -> Unit,
    onLogin: () -> Unit,
) {
    val state by viewModel.uiState.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.Center,
    ) {
        Text("Red Flag Advisor", style = MaterialTheme.typography.headlineMedium)
        Text(
            "Inserisci il codice invito ricevuto dal gruppo",
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.padding(top = 8.dp, bottom = 24.dp),
        )
        OutlinedTextField(
            value = state.inviteToken,
            onValueChange = viewModel::setInviteToken,
            label = { Text("Codice invito") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
        )
        state.inviteValidation?.let { validation ->
            Text(
                text = if (validation.isValid) {
                    "✓ Invito valido per: ${validation.groupName}"
                } else {
                    "✗ Invito non valido o scaduto"
                },
                color = if (validation.isValid) {
                    MaterialTheme.colorScheme.tertiary
                } else {
                    MaterialTheme.colorScheme.error
                },
                modifier = Modifier.padding(top = 8.dp),
            )
        }
        state.error?.let {
            Text(it, color = MaterialTheme.colorScheme.error, modifier = Modifier.padding(top = 8.dp))
        }
        Spacer(Modifier.height(16.dp))
        Button(
            onClick = {
                viewModel.validateInvite()
            },
            enabled = state.inviteToken.isNotBlank() && !state.isLoading,
            modifier = Modifier.fillMaxWidth(),
        ) { Text("Verifica invito") }
        if (state.inviteValidation?.isValid == true) {
            Button(
                onClick = onContinue,
                modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
            ) { Text("Continua con la registrazione") }
        }
        OutlinedButton(
            onClick = onLogin,
            modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
        ) { Text("Ho già un account") }
        if (state.isLoading) LoadingBox(Modifier.fillMaxWidth().height(48.dp))
    }
}

@Composable
fun LoginScreen(
    viewModel: AuthViewModel,
    onRegister: () -> Unit,
    onSuccess: () -> Unit,
) {
    val state by viewModel.uiState.collectAsState()
    if (state.isAuthenticated && !state.needsNickname) {
        onSuccess()
    }

    AuthForm(
        title = "Accedi",
        email = state.email,
        password = state.password,
        confirmPassword = null,
        error = state.error,
        isLoading = state.isLoading,
        onEmailChange = viewModel::setEmail,
        onPasswordChange = viewModel::setPassword,
        primaryLabel = "Accedi",
        onPrimary = { viewModel.signIn() },
        secondaryLabel = "Crea account",
        onSecondary = onRegister,
    )
}

@Composable
fun RegisterScreen(
    viewModel: AuthViewModel,
    onLogin: () -> Unit,
    onSuccess: () -> Unit,
) {
    val state by viewModel.uiState.collectAsState()
    if (state.isAuthenticated) onSuccess()

    AuthForm(
        title = "Registrati",
        email = state.email,
        password = state.password,
        confirmPassword = state.confirmPassword,
        error = state.error,
        isLoading = state.isLoading,
        onEmailChange = viewModel::setEmail,
        onPasswordChange = viewModel::setPassword,
        onConfirmPasswordChange = viewModel::setConfirmPassword,
        primaryLabel = "Registrati",
        onPrimary = { viewModel.signUp() },
        secondaryLabel = "Hai già un account?",
        onSecondary = onLogin,
        inviteInfo = state.inviteValidation?.groupName,
    )
}

@Composable
fun NicknameSetupScreen(
    viewModel: AuthViewModel,
    onSuccess: () -> Unit,
) {
    val state by viewModel.uiState.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Text("Come vuoi chiamarti?", style = MaterialTheme.typography.headlineSmall)
        Text(
            "Questo nome apparirà nella dashboard del gruppo",
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.padding(vertical = 12.dp),
        )
        OutlinedTextField(
            value = state.nickname,
            onValueChange = viewModel::setNickname,
            label = { Text("Nickname (max 20)") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
        )
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
        ) {
            Column(Modifier.padding(16.dp)) {
                Text("Anteprima card", style = MaterialTheme.typography.labelMedium)
                Text(
                    state.nickname.ifBlank { "Il tuo nickname" },
                    style = MaterialTheme.typography.titleLarge,
                )
                HealthBadge(HealthIndex.YELLOW)
            }
        }
        state.error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
        Button(
            onClick = { viewModel.saveNickname(onSuccess) },
            enabled = state.nickname.isNotBlank() && !state.isLoading,
            modifier = Modifier.fillMaxWidth(),
        ) { Text("Continua") }
    }
}

@Composable
private fun AuthForm(
    title: String,
    email: String,
    password: String,
    confirmPassword: String?,
    error: String?,
    isLoading: Boolean,
    onEmailChange: (String) -> Unit,
    onPasswordChange: (String) -> Unit,
    onConfirmPasswordChange: ((String) -> Unit)? = null,
    primaryLabel: String,
    onPrimary: () -> Unit,
    secondaryLabel: String,
    onSecondary: () -> Unit,
    inviteInfo: String? = null,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.Center,
    ) {
        Text(title, style = MaterialTheme.typography.headlineMedium)
        inviteInfo?.let {
            Text("Gruppo: $it", modifier = Modifier.padding(top = 4.dp))
        }
        Spacer(Modifier.height(24.dp))
        OutlinedTextField(
            value = email,
            onValueChange = onEmailChange,
            label = { Text("Email") },
            modifier = Modifier.fillMaxWidth(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
            singleLine = true,
        )
        OutlinedTextField(
            value = password,
            onValueChange = onPasswordChange,
            label = { Text("Password") },
            modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
            visualTransformation = PasswordVisualTransformation(),
            singleLine = true,
        )
        if (confirmPassword != null && onConfirmPasswordChange != null) {
            OutlinedTextField(
                value = confirmPassword,
                onValueChange = onConfirmPasswordChange,
                label = { Text("Conferma password") },
                modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                visualTransformation = PasswordVisualTransformation(),
                singleLine = true,
            )
        }
        error?.let { Text(it, color = MaterialTheme.colorScheme.error, modifier = Modifier.padding(top = 8.dp)) }
        Button(
            onClick = onPrimary,
            enabled = !isLoading,
            modifier = Modifier.fillMaxWidth().padding(top = 16.dp),
        ) { Text(primaryLabel) }
        TextButton(onClick = onSecondary) { Text(secondaryLabel) }
        if (isLoading) LoadingBox(Modifier.fillMaxWidth().height(48.dp))
    }
}
