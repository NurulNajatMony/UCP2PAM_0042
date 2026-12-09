package com.example.ternakku.navigation

/**
 * Definisi seluruh rute halaman pada Navigation Compose aplikasi TernakKU.
 */
sealed class Screen(val route: String) {
    data object Splash : Screen("splash")
    data object Login : Screen("login")
    data object Register : Screen("register")
    data object Home : Screen("home")
    data object AddHewan : Screen("hewan/add")
    data object EditHewan : Screen("hewan/edit/{hewanId}") {
        fun createRoute(hewanId: Int): String = "hewan/edit/$hewanId"
    }
}
