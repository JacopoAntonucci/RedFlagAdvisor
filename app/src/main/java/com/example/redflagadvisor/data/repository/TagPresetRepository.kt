package com.example.redflagadvisor.data.repository

import com.example.redflagadvisor.data.remote.SupabaseTables
import com.example.redflagadvisor.domain.model.TagCategory
import com.example.redflagadvisor.domain.model.TagPreset
import com.example.redflagadvisor.domain.model.TagPresetDto
import com.example.redflagadvisor.domain.util.toDomain
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.postgrest.postgrest

class TagPresetRepository(private val supabase: SupabaseClient) {

    suspend fun getAll(): List<TagPreset> {
        return supabase.postgrest.from(SupabaseTables.TAG_PRESETS)
            .select()
            .decodeList<TagPresetDto>()
            .map { it.toDomain() }
    }

    suspend fun getByCategory(category: TagCategory): List<TagPreset> =
        getAll().filter { it.category == category }
}
