package com.example.ternakku

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.rememberNavController
import com.example.ternakku.navigation.TernakNavGraph
import com.example.ternakku.ui.theme.TernakKUTheme
import com.example.ternakku.viewmodel.AuthViewModel
import com.example.ternakku.viewmodel.HewanViewModel
import com.example.ternakku.viewmodel.TernakViewModelFactory

/**
 * Entry point utama aplikasi Android TernakKU.
 */
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val appContainer = (application as TernakKuApplication).container
        val viewModelFactory = TernakViewModelFactory(appContainer)

        setContent {
            TernakKUTheme {
                val navController = rememberNavController()
                val authViewModel: AuthViewModel = viewModel(factory = viewModelFactory)
                val hewanViewModel: HewanViewModel = viewModel(factory = viewModelFactory)

                TernakNavGraph(
                    navController = navController,
                    authViewModel = authViewModel,
                    hewanViewModel = hewanViewModel
                )
            }
        }
    }
}
