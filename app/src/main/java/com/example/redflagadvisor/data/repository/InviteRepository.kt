package com.example.redflagadvisor.data.repository

import com.example.redflagadvisor.data.remote.SupabaseTables
import com.example.redflagadvisor.domain.model.InviteLink
import com.example.redflagadvisor.domain.model.InviteLinkDto
import com.example.redflagadvisor.domain.model.InviteLinkInsertDto
import com.example.redflagadvisor.domain.util.toDomain
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.postgrest.postgrest
import io.github.jan.supabase.postgrest.query.Order
import java.time.Instant
import java.time.temporal.ChronoUnit
import java.util.UUID

class InviteRepository(
    private val supabase: SupabaseClient,
    private val groupRepository: GroupRepository,
) {

    suspend fun getActiveLinks(): List<InviteLink> {
        return supabase.postgrest.from(SupabaseTables.INVITE_LINKS)
            .select {
                filter { eq("is_revoked", false) }
                order("created_at", Order.DESCENDING)
            }
            .decodeList<InviteLinkDto>()
            .map { it.toDomain() }
            .filter { !it.isRevoked && it.expiresAt.isAfter(Instant.now()) }
    }

    suspend fun createLink(
        expiresInHours: Long = 48,
        maxUses: Int? = 1,
    ): InviteLink {
        val userId = supabase.auth.currentUserOrNull()?.id ?: error("Not authenticated")
        val groupId = groupRepository.getGroupId() ?: error("No group")
        val token = UUID.randomUUID().toString().replace("-", "")
        val expiresAt = Instant.now().plus(expiresInHours, ChronoUnit.HOURS)

        val insert = InviteLinkInsertDto(
            groupId = groupId,
            token = token,
            createdBy = userId,
            expiresAt = expiresAt.toString(),
            maxUses = maxUses,
        )

        return supabase.postgrest.from(SupabaseTables.INVITE_LINKS)
            .insert(insert) { select() }
            .decodeSingle<InviteLinkDto>()
            .toDomain()
    }

    suspend fun revokeLink(id: String) {
        supabase.postgrest.from(SupabaseTables.INVITE_LINKS)
            .update({
                set("is_revoked", true)
            }) {
                filter { eq("id", id) }
            }
    }

    fun buildInviteUrl(token: String): String = "redflagadvisor://invite/$token"
}
