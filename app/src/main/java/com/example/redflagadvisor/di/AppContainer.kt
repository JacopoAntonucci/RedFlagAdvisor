package com.example.redflagadvisor.di

import android.content.Context
import com.example.redflagadvisor.data.remote.SupabaseProvider
import com.example.redflagadvisor.data.repository.AuthRepository
import com.example.redflagadvisor.data.repository.DashboardRepository
import com.example.redflagadvisor.data.repository.GroupRepository
import com.example.redflagadvisor.data.repository.InviteRepository
import com.example.redflagadvisor.data.repository.PersonRepository
import com.example.redflagadvisor.data.repository.TagPresetRepository

class AppContainer(context: Context) {
    val supabase = SupabaseProvider.client

    val authRepository = AuthRepository(supabase)
    val groupRepository = GroupRepository(supabase)
    val personRepository = PersonRepository(supabase, groupRepository)
    val inviteRepository = InviteRepository(supabase, groupRepository)
    val dashboardRepository = DashboardRepository(supabase, groupRepository, personRepository)
    val tagPresetRepository = TagPresetRepository(supabase)
}
