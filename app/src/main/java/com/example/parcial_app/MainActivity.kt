package com.example.parcial_app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.parcial_app.ui.screens.UsuarioFormScreen
import com.example.parcial_app.ui.screens.UsuarioListScreen
import com.example.parcial_app.ui.theme.Parcial_appTheme
import com.example.parcial_app.viewmodel.UsuarioViewModel

class MainActivity : ComponentActivity() {

    private val usuarioViewModel: UsuarioViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            Parcial_appTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    UsuarioApp(usuarioViewModel)
                }
            }
        }
    }
}

@Composable
fun UsuarioApp(
    usuarioViewModel: UsuarioViewModel,
    navController: NavHostController = rememberNavController()
) {
    NavHost(
        navController = navController,
        startDestination = "usuario_list"
    ) {
        // Pantalla de lista de usuarios
        composable("usuario_list") {
            UsuarioListScreen(
                viewModel = usuarioViewModel,
                onNavigateToForm = {
                    usuarioViewModel.clearForm()
                    navController.navigate("usuario_form")
                },
                onEditUsuario = { usuario ->
                    usuarioViewModel.loadUsuarioForEdit(usuario)
                    navController.navigate("usuario_form")
                }
            )
        }

        // Pantalla de formulario
        composable("usuario_form") {
            UsuarioFormScreen(
                viewModel = usuarioViewModel,
                onNavigateBack = {
                    usuarioViewModel.clearForm()
                    navController.popBackStack()
                }
            )
        }
    }
}