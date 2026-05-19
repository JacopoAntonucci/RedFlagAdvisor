package com.example.redflagadvisor.domain.util

import com.example.redflagadvisor.domain.model.Person
import com.example.redflagadvisor.domain.model.PersonFilters
import com.example.redflagadvisor.domain.model.PersonSort
import com.example.redflagadvisor.domain.model.SignalType

fun List<Person>.applyFilters(filters: PersonFilters): List<Person> {
    var result = this

    if (filters.query.isNotBlank()) {
        val q = filters.query.trim().lowercase()
        result = result.filter { person ->
            person.nickname.lowercase().contains(q) ||
                person.profession?.lowercase()?.contains(q) == true ||
                person.notes?.lowercase()?.contains(q) == true
        }
    }

    if (filters.signals.isNotEmpty()) {
        result = result.filter { it.signal in filters.signals }
    }

    filters.minRating?.let { min ->
        result = result.filter { it.rating >= min }
    }

    if (filters.redFlags.isNotEmpty()) {
        result = result.filter { person ->
            filters.redFlags.all { flag -> person.redFlags.any { it.equals(flag, ignoreCase = true) } }
        }
    }

    if (filters.physicalTags.isNotEmpty()) {
        result = result.filter { person ->
            filters.physicalTags.all { tag ->
                person.physicalTags.any { it.equals(tag, ignoreCase = true) }
            }
        }
    }

    if (filters.profession.isNotBlank()) {
        val p = filters.profession.trim().lowercase()
        result = result.filter { it.profession?.lowercase()?.contains(p) == true }
    }

    if (filters.loggedByIds.isNotEmpty()) {
        result = result.filter { it.loggedBy in filters.loggedByIds }
    }

    return result.sortBy(filters.sort)
}

private fun List<Person>.sortBy(sort: PersonSort): List<Person> = when (sort) {
    PersonSort.DATE_DESC -> sortedByDescending { it.createdAt }
    PersonSort.DATE_ASC -> sortedBy { it.createdAt }
    PersonSort.RATING_DESC -> sortedByDescending { it.rating }
    PersonSort.RATING_ASC -> sortedBy { it.rating }
    PersonSort.SIGNAL -> sortedBy { signalOrder(it.signal) }
}

private fun signalOrder(signal: SignalType): Int = when (signal) {
    SignalType.RED -> 0
    SignalType.YELLOW -> 1
    SignalType.GREEN -> 2
}
