package com.example.redflagadvisor.domain.util

import com.example.redflagadvisor.domain.model.Person
import com.example.redflagadvisor.domain.model.PersonFilters
import com.example.redflagadvisor.domain.model.SignalType
import com.example.redflagadvisor.domain.model.HealthIndex
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.Instant

class FilterAndHealthTest {

    private fun person(
        nickname: String,
        signal: SignalType = SignalType.YELLOW,
        rating: Int = 3,
        profession: String? = null,
        redFlags: List<String> = emptyList(),
        greenFlags: List<String> = emptyList(),
    ) = Person(
        id = nickname,
        groupId = "g1",
        loggedBy = "u1",
        loggedByName = "Test",
        nickname = nickname,
        profession = profession,
        physicalTags = emptyList(),
        rating = rating,
        signal = signal,
        redFlags = redFlags,
        greenFlags = greenFlags,
        notes = null,
        dateOfEncounter = null,
        createdAt = Instant.now(),
        updatedAt = Instant.now(),
    )

    @Test
    fun `filters combine with AND logic`() {
        val list = listOf(
            person("Marco", signal = SignalType.RED, rating = 2, profession = "Avvocato"),
            person("Luca", signal = SignalType.GREEN, rating = 5, profession = "Medico"),
        )
        val filtered = list.applyFilters(
            PersonFilters(
                signals = setOf(SignalType.RED),
                minRating = 2,
                profession = "Avv",
            ),
        )
        assertEquals(1, filtered.size)
        assertEquals("Marco", filtered.first().nickname)
    }

    @Test
    fun `health index thresholds`() {
        assertEquals(HealthIndex.GREEN, computeHealthIndex(2, 8))
        assertEquals(HealthIndex.YELLOW, computeHealthIndex(5, 5))
        assertEquals(HealthIndex.RED, computeHealthIndex(8, 2))
    }
}
