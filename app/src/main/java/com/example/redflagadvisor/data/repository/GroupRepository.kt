package com.example.redflagadvisor.data.repository

import com.example.redflagadvisor.data.remote.SupabaseTables
import com.example.redflagadvisor.domain.model.GroupMember
import com.example.redflagadvisor.domain.model.GroupMemberDto
import com.example.redflagadvisor.domain.util.toDomain
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.postgrest.postgrest
import io.github.jan.supabase.postgrest.query.Order

class GroupRepository(private val supabase: SupabaseClient) {

    suspend fun getCurrentMember(): GroupMember? {
        val userId = supabase.auth.currentUserOrNull()?.id ?: return null
        return supabase.postgrest.from(SupabaseTables.GROUP_MEMBERS)
            .select {
                filter {
                    eq("user_id", userId)
                    eq("is_active", true)
                }
            }
            .decodeList<GroupMemberDto>()
            .firstOrNull()
            ?.toDomain()
    }

    suspend fun getMembers(includeInactive: Boolean = false): List<GroupMember> {
        return supabase.postgrest.from(SupabaseTables.GROUP_MEMBERS)
            .select {
                if (!includeInactive) {
                    filter { eq("is_active", true) }
                }
                order("joined_at", Order.ASCENDING)
            }
            .decodeList<GroupMemberDto>()
            .map { it.toDomain() }
    }

    suspend fun updateDisplayName(displayName: String) {
        val member = getCurrentMember() ?: error("Not a group member")
        supabase.postgrest.from(SupabaseTables.GROUP_MEMBERS)
            .update({
                set("display_name", displayName)
            }) {
                filter { eq("id", member.id) }
            }
    }

    suspend fun removeMember(memberId: String) {
        supabase.postgrest.from(SupabaseTables.GROUP_MEMBERS)
            .update({
                set("is_active", false)
            }) {
                filter { eq("id", memberId) }
            }
    }

    suspend fun getGroupId(): String? = getCurrentMember()?.groupId

    suspend fun isAdmin(): Boolean = getCurrentMember()?.role ==
        com.example.redflagadvisor.domain.model.MemberRole.ADMIN
}
