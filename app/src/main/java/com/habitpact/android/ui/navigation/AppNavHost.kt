package com.habitpact.android.ui.navigation

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.habitpact.android.AppContainer
import com.habitpact.android.ui.auth.AuthViewModel
import com.habitpact.android.ui.auth.LoginScreen
import com.habitpact.android.ui.auth.RegisterScreen
import com.habitpact.android.ui.createpact.CreatePactScreen
import com.habitpact.android.ui.createpact.CreatePactViewModel
import com.habitpact.android.ui.home.HomeScreen
import com.habitpact.android.ui.home.HomeViewModel

object Routes {
    const val LOGIN = "login"
    const val REGISTER = "register"
    const val HOME = "home"
    const val CREATE_PACT = "create_pact"
}

@Composable
fun AppNavHost(
    navController: NavHostController,
    container: AppContainer,
    startDestination: String,
    username: String,
) {
    val factory = viewModelFactory {
        initializer { AuthViewModel(container.authRepository) }
        initializer { HomeViewModel(container.pactRepository, container.authRepository) }
        initializer { CreatePactViewModel(container.pactRepository) }
    }

    fun goHome() = navController.navigate(Routes.HOME) {
        popUpTo(navController.graph.id) { inclusive = true }
    }

    fun goLogin() = navController.navigate(Routes.LOGIN) {
        popUpTo(navController.graph.id) { inclusive = true }
    }

    NavHost(navController = navController, startDestination = startDestination) {
        composable(Routes.LOGIN) {
            LoginScreen(
                viewModel = viewModel(factory = factory),
                onLoggedIn = ::goHome,
                onGoToRegister = { navController.navigate(Routes.REGISTER) },
            )
        }
        composable(Routes.REGISTER) {
            RegisterScreen(
                viewModel = viewModel(factory = factory),
                onRegistered = ::goHome,
                onGoToLogin = { navController.popBackStack() },
            )
        }
        composable(Routes.HOME) {
            HomeScreen(
                viewModel = viewModel(factory = factory),
                username = username,
                onCreatePact = { navController.navigate(Routes.CREATE_PACT) },
                onLoggedOut = ::goLogin,
            )
        }
        composable(Routes.CREATE_PACT) {
            CreatePactScreen(
                viewModel = viewModel(factory = factory),
                myUsername = username,
                onBack = { navController.popBackStack() },
                onCreated = { navController.popBackStack() },
            )
        }
    }
}
