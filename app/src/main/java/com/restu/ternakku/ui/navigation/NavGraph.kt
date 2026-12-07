package com.restu.ternakku.ui.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.restu.ternakku.ui.screen.*
import com.restu.ternakku.ui.viewmodel.AuthViewModel
import com.restu.ternakku.ui.viewmodel.HewanViewModel

@Composable
fun TernakNavGraph(authVm: AuthViewModel, hewanVm: HewanViewModel) {
    val loggedIn by authVm.isLoggedIn.collectAsStateWithLifecycle()
    when (val status = loggedIn) {
        null -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
        else -> AppNavHost(startLoggedIn = status, loggedIn = status, authVm = authVm, hewanVm = hewanVm)
    }
}

@Composable
private fun AppNavHost(
    startLoggedIn: Boolean,
    loggedIn: Boolean,
    authVm: AuthViewModel,
    hewanVm: HewanViewModel
) {
    val navController = rememberNavController()
    val startDestination = remember { if (startLoggedIn) Routes.HOME else Routes.LOGIN }

    // Autentikasi menentukan halaman: login sukses -> Home, token hilang/logout -> Login.
    LaunchedEffect(loggedIn) {
        val route = navController.currentBackStackEntry?.destination?.route
        val onAuthPage = route == Routes.LOGIN || route == Routes.REGISTER
        if (loggedIn && onAuthPage) {
            navController.navigate(Routes.HOME) { popUpTo(0) { inclusive = true } }
        } else if (!loggedIn && route != null && !onAuthPage) {
            navController.navigate(Routes.LOGIN) { popUpTo(0) { inclusive = true } }
        }
    }

    NavHost(navController = navController, startDestination = startDestination) {
        composable(Routes.LOGIN) {
            LoginScreen(vm = authVm, onGoRegister = { navController.navigate(Routes.REGISTER) })
        }
        composable(Routes.REGISTER) {
            RegisterScreen(
                vm = authVm,
                onRegistered = { navController.popBackStack() },
                onBack = { navController.popBackStack() }
            )
        }
        composable(Routes.HOME) {
            HomeScreen(
                vm = hewanVm,
                onAdd = { navController.navigate(Routes.form()) },
                onOpen = { navController.navigate(Routes.detail(it)) },
                onLogout = { authVm.logout() }
            )
        }
        composable(
            route = Routes.DETAIL,
            arguments = listOf(navArgument(Routes.ARG_ID) { type = NavType.IntType })
        ) { entry ->
            val id = entry.arguments?.getInt(Routes.ARG_ID) ?: return@composable
            DetailScreen(
                id = id,
                vm = hewanVm,
                onBack = { navController.popBackStack() },
                onEdit = { navController.navigate(Routes.form(it)) }
            )
        }
        composable(
            route = Routes.FORM,
            arguments = listOf(navArgument(Routes.ARG_ID) {
                type = NavType.IntType
                defaultValue = -1
            })
        ) { entry ->
            val id = entry.arguments?.getInt(Routes.ARG_ID)?.takeIf { it != -1 }
            FormScreen(id = id, vm = hewanVm, onBack = { navController.popBackStack() })
        }
    }
}