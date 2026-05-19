package com.example.redflagadvisor.domain.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import java.time.Instant
import java.time.LocalDate

enum class SignalType { RED, YELLOW, GREEN }

enum class MemberRole { ADMIN, MEMBER }

enum class TagCategory { PHYSICAL, RED_FLAG, GREEN_FLAG }

enum class PersonSort { DATE_DESC, DATE_ASC, RATING_DESC, RATING_ASC, SIGNAL }

data class InviteValidation(
    val isValid: Boolean,
    val groupId: String? = null,
    val groupName: String? = null,
)

data class GroupMember(
    val id: String,
    val groupId: String,
    val userId: String,
    val role: MemberRole,
    val displayName: String?,
    val joinedAt: Instant,
    val isActive: Boolean,
)

data class Person(
    val id: String,
    val groupId: String,
    val loggedBy: String,
    val loggedByName: String?,
    val nickname: String,
    val profession: String?,
    val physicalTags: List<String>,
    val rating: Int,
    val signal: SignalType,
    val redFlags: List<String>,
    val greenFlags: List<String>,
    val notes: String?,
    val dateOfEncounter: LocalDate?,
    val createdAt: Instant,
    val updatedAt: Instant,
    val isDeleted: Boolean = false,
)

data class PersonFilters(
    val query: String = "",
    val signals: Set<SignalType> = emptySet(),
    val minRating: Int? = null,
    val redFlags: Set<String> = emptySet(),
    val physicalTags: Set<String> = emptySet(),
    val profession: String = "",
    val loggedByIds: Set<String> = emptySet(),
    val sort: PersonSort = PersonSort.DATE_DESC,
) {
    val isActive: Boolean
        get() = query.isNotBlank() ||
            signals.isNotEmpty() ||
            minRating != null ||
            redFlags.isNotEmpty() ||
            physicalTags.isNotEmpty() ||
            profession.isNotBlank() ||
            loggedByIds.isNotEmpty()
}

data class TagPreset(
    val id: String,
    val category: TagCategory,
    val label: String,
)

data class InviteLink(
    val id: String,
    val token: String,
    val expiresAt: Instant,
    val maxUses: Int?,
    val usesCount: Int,
    val isRevoked: Boolean,
    val createdAt: Instant,
)

data class MemberDashboardStats(
    val member: GroupMember,
    val personCount: Int,
    val averageRating: Double?,
    val totalRedFlags: Int,
    val totalGreenFlags: Int,
    val lastActivity: Instant?,
    val healthIndex: HealthIndex,
)

enum class HealthIndex { GREEN, YELLOW, RED }

data class PersonDraft(
    val nickname: String = "",
    val profession: String = "",
    val physicalTags: List<String> = emptyList(),
    val rating: Int = 3,
    val signal: SignalType = SignalType.YELLOW,
    val redFlags: List<String> = emptyList(),
    val greenFlags: List<String> = emptyList(),
    val notes: String = "",
    val dateOfEncounter: LocalDate? = null,
)

@Serializable
data class InviteValidationDto(
    @SerialName("is_valid") val isValid: Boolean,
    @SerialName("group_id") val groupId: String? = null,
    @SerialName("group_name") val groupName: String? = null,
)

@Serializable
data class GroupMemberDto(
    val id: String,
    @SerialName("group_id") val groupId: String,
    @SerialName("user_id") val userId: String,
    val role: String,
    @SerialName("display_name") val displayName: String? = null,
    @SerialName("joined_at") val joinedAt: String,
    @SerialName("is_active") val isActive: Boolean = true,
)

@Serializable
data class PersonDto(
    val id: String,
    @SerialName("group_id") val groupId: String,
    @SerialName("logged_by") val loggedBy: String,
    val nickname: String,
    val profession: String? = null,
    @SerialName("physical_tags") val physicalTags: List<String> = emptyList(),
    val rating: Int,
    val signal: String,
    @SerialName("red_flags") val redFlags: List<String> = emptyList(),
    @SerialName("green_flags") val greenFlags: List<String> = emptyList(),
    val notes: String? = null,
    @SerialName("date_of_encounter") val dateOfEncounter: String? = null,
    @SerialName("created_at") val createdAt: String,
    @SerialName("updated_at") val updatedAt: String,
    @SerialName("is_deleted") val isDeleted: Boolean = false,
)

@Serializable
data class PersonInsertDto(
    @SerialName("group_id") val groupId: String,
    @SerialName("logged_by") val loggedBy: String,
    val nickname: String,
    val profession: String? = null,
    @SerialName("physical_tags") val physicalTags: List<String> = emptyList(),
    val rating: Int,
    val signal: String,
    @SerialName("red_flags") val redFlags: List<String> = emptyList(),
    @SerialName("green_flags") val greenFlags: List<String> = emptyList(),
    val notes: String? = null,
    @SerialName("date_of_encounter") val dateOfEncounter: String? = null,
)

@Serializable
data class PersonUpdateDto(
    val nickname: String,
    val profession: String? = null,
    @SerialName("physical_tags") val physicalTags: List<String> = emptyList(),
    val rating: Int,
    val signal: String,
    @SerialName("red_flags") val redFlags: List<String> = emptyList(),
    @SerialName("green_flags") val greenFlags: List<String> = emptyList(),
    val notes: String? = null,
    @SerialName("date_of_encounter") val dateOfEncounter: String? = null,
)

@Serializable
data class TagPresetDto(
    val id: String,
    val category: String,
    val label: String,
)

@Serializable
data class InviteLinkDto(
    val id: String,
    val token: String,
    @SerialName("expires_at") val expiresAt: String,
    @SerialName("max_uses") val maxUses: Int? = null,
    @SerialName("uses_count") val usesCount: Int,
    @SerialName("is_revoked") val isRevoked: Boolean,
    @SerialName("created_at") val createdAt: String,
)

@Serializable
data class InviteLinkInsertDto(
    @SerialName("group_id") val groupId: String,
    val token: String,
    @SerialName("created_by") val createdBy: String,
    @SerialName("expires_at") val expiresAt: String,
    @SerialName("max_uses") val maxUses: Int? = null,
)

@Serializable
data class GroupDto(
    val id: String,
    val name: String,
)
