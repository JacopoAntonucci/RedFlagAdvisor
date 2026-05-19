package com.example.redflagadvisor.data.repository

import com.example.redflagadvisor.data.remote.SupabaseTables
import com.example.redflagadvisor.domain.model.Person
import com.example.redflagadvisor.domain.model.PersonDraft
import com.example.redflagadvisor.domain.model.PersonDto
import com.example.redflagadvisor.domain.model.PersonInsertDto
import com.example.redflagadvisor.domain.model.PersonUpdateDto
import com.example.redflagadvisor.domain.util.formatLocalDate
import com.example.redflagadvisor.domain.util.toDb
import com.example.redflagadvisor.domain.util.toDomain
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.postgrest.postgrest
import io.github.jan.supabase.postgrest.query.Order
class PersonRepository(
    private val supabase: SupabaseClient,
    private val groupRepository: GroupRepository,
) {

    suspend fun getAll(): List<Person> {
        val members = groupRepository.getMembers(includeInactive = true)
            .associateBy { it.userId }
        return supabase.postgrest.from(SupabaseTables.PERSONS)
            .select {
                filter { eq("is_deleted", false) }
                order("created_at", Order.DESCENDING)
            }
            .decodeList<PersonDto>()
            .map { dto ->
                dto.toDomain(members[dto.loggedBy]?.displayName)
            }
    }

    suspend fun getById(id: String): Person? {
        val members = groupRepository.getMembers(includeInactive = true)
            .associateBy { it.userId }
        return supabase.postgrest.from(SupabaseTables.PERSONS)
            .select {
                filter { eq("id", id) }
            }
            .decodeList<PersonDto>()
            .firstOrNull()
            ?.let { dto -> dto.toDomain(members[dto.loggedBy]?.displayName) }
    }

    suspend fun getByMember(userId: String): List<Person> {
        val members = groupRepository.getMembers(includeInactive = true)
            .associateBy { it.userId }
        return supabase.postgrest.from(SupabaseTables.PERSONS)
            .select {
                filter {
                    eq("logged_by", userId)
                    eq("is_deleted", false)
                }
                order("created_at", Order.DESCENDING)
            }
            .decodeList<PersonDto>()
            .map { it.toDomain(members[it.loggedBy]?.displayName) }
    }

    suspend fun create(draft: PersonDraft): Person {
        val userId = supabase.auth.currentUserOrNull()?.id ?: error("Not authenticated")
        val groupId = groupRepository.getGroupId() ?: error("No group")
        val insert = PersonInsertDto(
            groupId = groupId,
            loggedBy = userId,
            nickname = draft.nickname.trim(),
            profession = draft.profession.trim().ifBlank { null },
            physicalTags = draft.physicalTags,
            rating = draft.rating,
            signal = draft.signal.toDb(),
            redFlags = draft.redFlags,
            greenFlags = draft.greenFlags,
            notes = draft.notes.trim().ifBlank { null },
            dateOfEncounter = formatLocalDate(draft.dateOfEncounter),
        )
        return supabase.postgrest.from(SupabaseTables.PERSONS)
            .insert(insert) { select() }
            .decodeSingle<PersonDto>()
            .toDomain()
    }

    suspend fun update(id: String, draft: PersonDraft): Person {
        val update = PersonUpdateDto(
            nickname = draft.nickname.trim(),
            profession = draft.profession.trim().ifBlank { null },
            physicalTags = draft.physicalTags,
            rating = draft.rating,
            signal = draft.signal.toDb(),
            redFlags = draft.redFlags,
            greenFlags = draft.greenFlags,
            notes = draft.notes.trim().ifBlank { null },
            dateOfEncounter = formatLocalDate(draft.dateOfEncounter),
        )
        return supabase.postgrest.from(SupabaseTables.PERSONS)
            .update(update) {
                filter { eq("id", id) }
                select()
            }
            .decodeSingle<PersonDto>()
            .toDomain()
    }

    suspend fun softDelete(id: String) {
        supabase.postgrest.from(SupabaseTables.PERSONS)
            .update({
                set("is_deleted", true)
            }) {
                filter { eq("id", id) }
            }
    }

}
