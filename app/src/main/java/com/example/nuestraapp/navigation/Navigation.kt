package com.example.nuestraapp.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.example.nuestraapp.data.AppState
import com.example.nuestraapp.ui.theme.views.LoginScreen
import com.example.nuestraapp.ui.theme.views.MenuScreen
import com.example.nuestraapp.ui.theme.views.RegistroScreen
import com.example.nuestraapp.ui.theme.views.RestaurarContraseña
import com.example.nuestraapp.ui.theme.views.PedidoScreen
import com.example.nuestraapp.ui.theme.views.SeguimientoScreen
import com.example.nuestraapp.ui.theme.views.ValidarCorreo
import com.example.nuestraapp.ui.theme.views.OperadorScreen
import com.example.nuestraapp.ui.theme.views.CuentaScreen

@Composable
fun AppNavigation(navController: NavHostController, appState: AppState, inicio: String = "login") {
    NavHost(navController = navController, startDestination = inicio) {
        composable("login") { LoginScreen(navController, appState) }
        composable("registro") { RegistroScreen(navController, appState) }
        composable("validar") { ValidarCorreo(navController,appState) }
        composable("restaurar/{correo}") { backStackEntry ->
            val correo = backStackEntry.arguments?.getString("correo") ?: ""
            RestaurarContraseña(navController, appState, correo)
        }
        composable("menu") { MenuScreen(navController, appState) }
        composable("pedido") { PedidoScreen(navController, appState) }
        composable("seguimiento") { SeguimientoScreen(navController, appState) }
        composable("cuenta") { CuentaScreen(navController, appState) }
        composable("operador") { OperadorScreen(navController, appState) }
    }
}