package com.example.redflagadvisor.ui.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.redflagadvisor.di.ViewModelFactory
import com.example.redflagadvisor.ui.auth.AuthViewModel
import com.example.redflagadvisor.ui.auth.InviteEntryScreen
import com.example.redflagadvisor.ui.auth.LoginScreen
import com.example.redflagadvisor.ui.auth.NicknameSetupScreen
import com.example.redflagadvisor.ui.auth.RegisterScreen
import com.example.redflagadvisor.ui.dashboard.DashboardScreen
import com.example.redflagadvisor.ui.dashboard.DashboardViewModel
import com.example.redflagadvisor.ui.dashboard.MemberEntriesScreen
import com.example.redflagadvisor.ui.persons.PersonDetailScreen
import com.example.redflagadvisor.ui.persons.PersonDetailViewModel
import com.example.redflagadvisor.ui.persons.PersonFormScreen
import com.example.redflagadvisor.ui.persons.PersonFormViewModel
import com.example.redflagadvisor.ui.persons.PersonListScreen
import com.example.redflagadvisor.ui.persons.PersonListViewModel
import com.example.redflagadvisor.ui.settings.SettingsScreen
import com.example.redflagadvisor.ui.settings.SettingsViewModel

@Composable
fun AppNavGraph(
    factory: ViewModelFactory,
    startInviteToken: String?,
) {
    val navController = rememberNavController()
    val authViewModel: AuthViewModel = viewModel(factory = factory)
    val authState by authViewModel.uiState.collectAsState()

    LaunchedEffect(startInviteToken) {
        if (!startInviteToken.isNullOrBlank()) {
            authViewModel.setInviteToken(startInviteToken)
        }
    }

    val startDestination = when {
        authState.isAuthenticated && !authState.needsNickname -> Routes.MAIN
        authState.isAuthenticated && authState.needsNickname -> Routes.NICKNAME
        else -> Routes.INVITE
    }

    NavHost(navController = navController, startDestination = Routes.SPLASH) {
        composable(Routes.SPLASH) {
            LaunchedEffect(authState.isLoading, authState.isAuthenticated, authState.needsNickname) {
                if (!authState.isLoading) {
                    navController.navigate(startDestination) {
                        popUpTo(Routes.SPLASH) { inclusive = true }
                    }
                }
            }
        }

        composable(Routes.INVITE) {
            InviteEntryScreen(
                viewModel = authViewModel,
                onContinue = {
                    authViewModel.setRegisterMode(true)
                    navController.navigate(Routes.REGISTER)
                },
                onLogin = {
                    authViewModel.setRegisterMode(false)
                    navController.navigate(Routes.LOGIN)
                },
            )
        }
        composable(Routes.LOGIN) {
            LoginScreen(
                viewModel = authViewModel,
                onRegister = { navController.navigate(Routes.REGISTER) },
                onSuccess = {
                    navController.navigate(
                        if (authState.needsNickname) Routes.NICKNAME else Routes.MAIN,
                    ) { popUpTo(Routes.INVITE) { inclusive = true } }
                },
            )
        }
        composable(Routes.REGISTER) {
            RegisterScreen(
                viewModel = authViewModel,
                onLogin = { navController.popBackStack() },
                onSuccess = {
                    navController.navigate(Routes.NICKNAME) {
                        popUpTo(Routes.INVITE) { inclusive = true }
                    }
                },
            )
        }
        composable(Routes.NICKNAME) {
            NicknameSetupScreen(
                viewModel = authViewModel,
                onSuccess = {
                    navController.navigate(Routes.MAIN) {
                        popUpTo(0) { inclusive = true }
                    }
                },
            )
        }
        composable(Routes.MAIN) {
            MainTabsScreen(factory, navController)
        }
        composable(
            route = Routes.PERSON_DETAIL,
            arguments = listOf(navArgument("personId") { type = NavType.StringType }),
        ) { backStack ->
            val personId = backStack.arguments?.getString("personId") ?: return@composable
            val vm: PersonDetailViewModel = viewModel(factory = factory)
            LaunchedEffect(personId) { vm.load(personId) }
            PersonDetailScreen(
                viewModel = vm,
                onBack = { navController.popBackStack() },
                onEdit = { navController.navigate(Routes.personEdit(it)) },
            )
        }
        composable(Routes.PERSON_FORM) {
            val vm: PersonFormViewModel = viewModel(factory = factory)
            LaunchedEffect(Unit) { vm.load(null) }
            PersonFormScreen(
                viewModel = vm,
                onBack = { navController.popBackStack() },
                onSaved = { navController.popBackStack() },
            )
        }
        composable(
            route = Routes.PERSON_EDIT,
            arguments = listOf(navArgument("personId") { type = NavType.StringType }),
        ) { backStack ->
            val personId = backStack.arguments?.getString("personId") ?: return@composable
            val vm: PersonFormViewModel = viewModel(factory = factory)
            LaunchedEffect(personId) { vm.load(personId) }
            PersonFormScreen(
                viewModel = vm,
                onBack = { navController.popBackStack() },
                onSaved = { navController.popBackStack() },
            )
        }
        composable(
            route = Routes.MEMBER_ENTRIES,
            arguments = listOf(navArgument("userId") { type = NavType.StringType }),
        ) { backStack ->
            val userId = backStack.arguments?.getString("userId") ?: return@composable
            val vm: DashboardViewModel = viewModel(factory = factory)
            LaunchedEffect(userId) { vm.selectMember(userId) }
            MemberEntriesScreen(
                viewModel = vm,
                userId = userId,
                onBack = {
                    vm.clearSelection()
                    navController.popBackStack()
                },
                onPersonClick = { navController.navigate(Routes.personDetail(it)) },
            )
        }
    }
}

@Composable
private fun MainTabsScreen(
    factory: ViewModelFactory,
    navController: androidx.navigation.NavHostController,
) {
    var selectedTab by rememberSaveable { mutableIntStateOf(0) }
    val tabs = listOf("Persone", "La Situazione", "Impostazioni")

    Scaffold(
        bottomBar = {
            NavigationBar {
                tabs.forEachIndexed { index, label ->
                    NavigationBarItem(
                        selected = selectedTab == index,
                        onClick = { selectedTab = index },
                        icon = {
                            Icon(
                                when (index) {
                                    0 -> Icons.Default.Person
                                    1 -> Icons.Default.Groups
                                    else -> Icons.Default.Settings
                                },
                                contentDescription = label,
                            )
                        },
                        label = { Text(label) },
                    )
                }
            }
        },
    ) { padding ->
        when (selectedTab) {
            0 -> {
                val vm: PersonListViewModel = viewModel(factory = factory)
                PersonListScreen(
                    viewModel = vm,
                    onPersonClick = { navController.navigate(Routes.personDetail(it)) },
                    onAddClick = { navController.navigate(Routes.PERSON_FORM) },
                    modifier = Modifier.padding(padding),
                )
            }
            1 -> {
                val vm: DashboardViewModel = viewModel(factory = factory)
                DashboardScreen(
                    viewModel = vm,
                    onMemberClick = { navController.navigate(Routes.memberEntries(it)) },
                    modifier = Modifier.padding(padding),
                )
            }
            2 -> {
                val vm: SettingsViewModel = viewModel(factory = factory)
                SettingsScreen(
                    viewModel = vm,
                    modifier = Modifier.padding(padding),
                )
            }
        }
    }
}
