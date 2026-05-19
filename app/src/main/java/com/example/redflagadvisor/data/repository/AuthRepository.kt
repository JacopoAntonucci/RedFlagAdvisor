package com.example.redflagadvisor.data.repository

import com.example.redflagadvisor.domain.model.InviteValidation
import com.example.redflagadvisor.domain.model.InviteValidationDto
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.auth.providers.builtin.Email
import io.github.jan.supabase.auth.status.SessionStatus
import io.github.jan.supabase.auth.user.UserInfo
import io.github.jan.supabase.postgrest.postgrest
import io.github.jan.supabase.postgrest.rpc
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class AuthRepository(private val supabase: SupabaseClient) {
    private val auth get() = supabase.auth

    val sessionStatus: Flow<SessionStatus> = auth.sessionStatus

    val currentUser: UserInfo?
        get() = auth.currentUserOrNull()

    val currentUserId: String?
        get() = currentUser?.id

    suspend fun signUp(email: String, password: String) {
        auth.signUpWith(Email) {
            this@signUpWith.email = email
            this@signUpWith.password = password
        }
    }

    suspend fun signIn(email: String, password: String) {
        auth.signInWith(Email) {
            this@signInWith.email = email
            this@signInWith.password = password
        }
    }

    suspend fun signOut() {
        auth.signOut()
    }

    suspend fun validateInviteToken(token: String): InviteValidation {
        val result = supabase.postgrest.rpc(
            function = "validate_invite_token",
            parameters = mapOf("invite_token" to token),
        ).decodeList<InviteValidationDto>().firstOrNull()

        return InviteValidation(
            isValid = result?.isValid == true,
            groupId = result?.groupId,
            groupName = result?.groupName,
        )
    }

    suspend fun acceptInvite(token: String) {
        supabase.postgrest.rpc(
            function = "accept_invite",
            parameters = mapOf("invite_token" to token),
        )
    }

    fun isLoggedIn(): Boolean = currentUser != null

    fun sessionStatusFlow(): Flow<Boolean> = sessionStatus.map { status ->
        status is SessionStatus.Authenticated
    }
}
