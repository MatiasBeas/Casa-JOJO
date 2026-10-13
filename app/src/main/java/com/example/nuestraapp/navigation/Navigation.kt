package com.example.nuestraapp.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.example.nuestraapp.data.AppState
import com.example.nuestraapp.ui.theme.views.LoginScreen
import com.example.nuestraapp.ui.theme.views.RegistroScreen

@Composable
fun AppNavigation(navController: NavHostController, appState : AppState){
    NavHost(
        navController = navController, startDestination = "login"
    ){
        composable("login") { LoginScreen(navController,appState) }
        composable("registro") { RegistroScreen(navController,appState) }
    }
}