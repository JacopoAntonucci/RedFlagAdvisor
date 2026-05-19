package com.example.redflagadvisor.di

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.redflagadvisor.ui.auth.AuthViewModel
import com.example.redflagadvisor.ui.dashboard.DashboardViewModel
import com.example.redflagadvisor.ui.persons.PersonDetailViewModel
import com.example.redflagadvisor.ui.persons.PersonFormViewModel
import com.example.redflagadvisor.ui.persons.PersonListViewModel
import com.example.redflagadvisor.ui.settings.SettingsViewModel

class ViewModelFactory(
    private val container: AppContainer,
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return when {
            modelClass.isAssignableFrom(AuthViewModel::class.java) ->
                AuthViewModel(container.authRepository, container.groupRepository) as T
            modelClass.isAssignableFrom(PersonListViewModel::class.java) ->
                PersonListViewModel(
                    container.personRepository,
                    container.groupRepository,
                    container.tagPresetRepository,
                ) as T
            modelClass.isAssignableFrom(PersonFormViewModel::class.java) ->
                PersonFormViewModel(
                    container.personRepository,
                    container.tagPresetRepository,
                ) as T
            modelClass.isAssignableFrom(PersonDetailViewModel::class.java) ->
                PersonDetailViewModel(
                    container.personRepository,
                    container.authRepository,
                    container.groupRepository,
                ) as T
            modelClass.isAssignableFrom(DashboardViewModel::class.java) ->
                DashboardViewModel(
                    container.dashboardRepository,
                    container.personRepository,
                ) as T
            modelClass.isAssignableFrom(SettingsViewModel::class.java) ->
                SettingsViewModel(
                    container.authRepository,
                    container.groupRepository,
                    container.inviteRepository,
                ) as T
            else -> error("Unknown ViewModel: ${modelClass.name}")
        }
    }
}
