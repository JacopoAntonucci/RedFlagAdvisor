package com.example.redflagadvisor.domain.util

import com.example.redflagadvisor.domain.model.GroupMember
import com.example.redflagadvisor.domain.model.GroupMemberDto
import com.example.redflagadvisor.domain.model.HealthIndex
import com.example.redflagadvisor.domain.model.InviteLink
import com.example.redflagadvisor.domain.model.InviteLinkDto
import com.example.redflagadvisor.domain.model.MemberRole
import com.example.redflagadvisor.domain.model.Person
import com.example.redflagadvisor.domain.model.PersonDto
import com.example.redflagadvisor.domain.model.SignalType
import com.example.redflagadvisor.domain.model.TagCategory
import com.example.redflagadvisor.domain.model.TagPreset
import com.example.redflagadvisor.domain.model.TagPresetDto
import java.time.Instant
import java.time.LocalDate
import java.time.format.DateTimeFormatter

private val instantFormatter = DateTimeFormatter.ISO_INSTANT
private val dateFormatter = DateTimeFormatter.ISO_LOCAL_DATE

fun parseInstant(value: String): Instant = Instant.parse(value.replace(" ", "T").let {
    if (it.endsWith("+00")) it else if (it.contains("+") || it.endsWith("Z")) it else "${it}Z"
})

fun parseLocalDate(value: String?): LocalDate? =
    value?.takeIf { it.isNotBlank() }?.let { LocalDate.parse(it.substring(0, 10)) }

fun formatLocalDate(date: LocalDate?): String? = date?.format(dateFormatter)

fun SignalType.toDb(): String = name.lowercase()

fun String.toSignalType(): SignalType = when (lowercase()) {
    "red" -> SignalType.RED
    "yellow" -> SignalType.YELLOW
    else -> SignalType.GREEN
}

fun String.toMemberRole(): MemberRole =
    if (equals("admin", ignoreCase = true)) MemberRole.ADMIN else MemberRole.MEMBER

fun String.toTagCategory(): TagCategory = when (lowercase()) {
    "physical" -> TagCategory.PHYSICAL
    "red_flag" -> TagCategory.RED_FLAG
    else -> TagCategory.GREEN_FLAG
}

fun GroupMemberDto.toDomain(): GroupMember = GroupMember(
    id = id,
    groupId = groupId,
    userId = userId,
    role = role.toMemberRole(),
    displayName = displayName,
    joinedAt = parseInstant(joinedAt),
    isActive = isActive,
)

fun PersonDto.toDomain(loggedByName: String? = null): Person = Person(
    id = id,
    groupId = groupId,
    loggedBy = loggedBy,
    loggedByName = loggedByName,
    nickname = nickname,
    profession = profession,
    physicalTags = physicalTags,
    rating = rating,
    signal = signal.toSignalType(),
    redFlags = redFlags,
    greenFlags = greenFlags,
    notes = notes,
    dateOfEncounter = parseLocalDate(dateOfEncounter),
    createdAt = parseInstant(createdAt),
    updatedAt = parseInstant(updatedAt),
    isDeleted = isDeleted,
)

fun TagPresetDto.toDomain(): TagPreset = TagPreset(
    id = id,
    category = category.toTagCategory(),
    label = label,
)

fun InviteLinkDto.toDomain(): InviteLink = InviteLink(
    id = id,
    token = token,
    expiresAt = parseInstant(expiresAt),
    maxUses = maxUses,
    usesCount = usesCount,
    isRevoked = isRevoked,
    createdAt = parseInstant(createdAt),
)

fun computeHealthIndex(redCount: Int, greenCount: Int): HealthIndex {
    val total = redCount + greenCount
    if (total == 0) return HealthIndex.YELLOW
    val ratio = greenCount.toDouble() / total
    return when {
        ratio > 0.6 -> HealthIndex.GREEN
        ratio >= 0.4 -> HealthIndex.YELLOW
        else -> HealthIndex.RED
    }
}
