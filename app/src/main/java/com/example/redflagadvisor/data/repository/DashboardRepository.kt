package com.example.redflagadvisor.data.repository

import com.example.redflagadvisor.domain.model.MemberDashboardStats
import com.example.redflagadvisor.domain.util.computeHealthIndex
import io.github.jan.supabase.SupabaseClient

class DashboardRepository(
    @Suppress("UNUSED_PARAMETER") private val supabase: SupabaseClient,
    private val groupRepository: GroupRepository,
    private val personRepository: PersonRepository,
) {
    suspend fun getMemberStats(): List<MemberDashboardStats> {
        val members = groupRepository.getMembers(includeInactive = false)
        val allPersons = personRepository.getAll()

        return members.map { member ->
            val entries = allPersons.filter { it.loggedBy == member.userId }
            val redTotal = entries.sumOf { it.redFlags.size }
            val greenTotal = entries.sumOf { it.greenFlags.size }
            val avgRating = entries.takeIf { it.isNotEmpty() }
                ?.map { it.rating }
                ?.average()

            MemberDashboardStats(
                member = member,
                personCount = entries.size,
                averageRating = avgRating,
                totalRedFlags = redTotal,
                totalGreenFlags = greenTotal,
                lastActivity = entries.maxByOrNull { it.createdAt }?.createdAt,
                healthIndex = computeHealthIndex(redTotal, greenTotal),
            )
        }.sortedByDescending { it.lastActivity }
    }
}
