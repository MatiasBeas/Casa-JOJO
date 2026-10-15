package com.example.nuestraapp.ui.theme.views

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.nuestraapp.data.AppState

@Composable
fun MenuScreen(navController: NavController, appState: AppState) {
    Scaffold { padding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(padding).padding(16.dp),
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                "Hola, ${appState.usuarioActual?.nombre ?: ""}",
                style = MaterialTheme.typography.headlineMedium
            )
            Spacer(Modifier.height(16.dp))
            Button(
                onClick = {
                    appState.logOut()
                    navController.navigate("login") { popUpTo("menu") { inclusive = true } }
                },
                modifier = Modifier.fillMaxWidth()
            ) { Text("Cerrar sesión") }
        }
    }
}