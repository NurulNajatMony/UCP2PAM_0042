package com.example.ternakku.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.navArgument
import com.example.ternakku.ui.screens.HewanFormScreen
import com.example.ternakku.ui.screens.HomeScreen
import com.example.ternakku.ui.screens.LoginScreen
import com.example.ternakku.ui.screens.RegisterScreen
import com.example.ternakku.viewmodel.AuthViewModel
import com.example.ternakku.viewmodel.HewanViewModel
import com.example.ternakku.viewmodel.SessionState

/**
 * Pengatur alur navigasi aplikasi menggunakan Navigation Compose.
 * Memantau `sessionState` secara reaktif:
 * - Jika pengguna belum login atau token JWT kedaluwarsa (error 401/403 dari AuthInterceptor),
 *   pengguna otomatis diarahkan kembali ke halaman Login dan seluruh back-stack dibersihkan.
 */
@Composable
fun TernakNavGraph(
    navController: NavHostController,
    authViewModel: AuthViewModel,
    hewanViewModel: HewanViewModel
) {
    val sessionState by authViewModel.sessionState.collectAsStateWithLifecycle()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    // Otomatis sinkronkan rute dengan status autentikasi JWT (termasuk auto-logout saat 401/403)
    LaunchedEffect(sessionState, currentRoute) {
        when (sessionState) {
            is SessionState.Loading -> Unit
            is SessionState.Authenticated -> {
                if (currentRoute == Screen.Splash.route || currentRoute == Screen.Login.route) {
                    navController.navigate(Screen.Home.route) {
                        popUpTo(0) { inclusive = true }
                        launchSingleTop = true
                    }
                }
            }
            is SessionState.Unauthenticated -> {
                val isOnPublicRoute = currentRoute == Screen.Login.route ||
                    currentRoute == Screen.Register.route
                if (currentRoute != null && !isOnPublicRoute) {
                    navController.navigate(Screen.Login.route) {
                        popUpTo(0) { inclusive = true }
                        launchSingleTop = true
                    }
                }
            }
        }
    }

    NavHost(
        navController = navController,
        startDestination = Screen.Splash.route
    ) {
        composable(route = Screen.Splash.route) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        }

        composable(route = Screen.Login.route) {
            LoginScreen(
                authViewModel = authViewModel,
                onNavigateToRegister = {
                    navController.navigate(Screen.Register.route)
                },
                onLoginSuccess = {
                    navController.navigate(Screen.Home.route) {
                        popUpTo(0) { inclusive = true }
                        launchSingleTop = true
                    }
                }
            )
        }

        composable(route = Screen.Register.route) {
            RegisterScreen(
                authViewModel = authViewModel,
                onNavigateBack = { navController.popBackStack() },
                onRegisterSuccess = {
                    navController.popBackStack()
                }
            )
        }

        composable(route = Screen.Home.route) {
            HomeScreen(
                authViewModel = authViewModel,
                hewanViewModel = hewanViewModel,
                onAddHewanClick = {
                    navController.navigate(Screen.AddHewan.route)
                },
                onEditHewanClick = { id ->
                    navController.navigate(Screen.EditHewan.createRoute(id))
                }
            )
        }

        composable(route = Screen.AddHewan.route) {
            HewanFormScreen(
                hewanId = null,
                hewanViewModel = hewanViewModel,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(
            route = Screen.EditHewan.route,
            arguments = listOf(
                navArgument("hewanId") { type = NavType.IntType }
            )
        ) { backStackEntry ->
            val hewanId = backStackEntry.arguments?.getInt("hewanId")
            HewanFormScreen(
                hewanId = hewanId,
                hewanViewModel = hewanViewModel,
                onNavigateBack = { navController.popBackStack() }
            )
        }
    }
}
