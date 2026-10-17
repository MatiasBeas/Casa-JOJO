package com.example.nuestraapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.core.view.WindowInsetsControllerCompat
import androidx.navigation.compose.rememberNavController
import com.example.nuestraapp.data.AppState
import com.example.nuestraapp.data.room.AppDataBase
import com.example.nuestraapp.navigation.AppNavigation
import com.example.nuestraapp.ui.theme.theme.NuestraAppTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val db = AppDataBase.getInstance(applicationContext)
        val appState = AppState(db)

        WindowInsetsControllerCompat(
            window,
            window.decorView
        ).isAppearanceLightStatusBars = false

        appState.cargarDatos()
        setContent {
            NuestraAppTheme {
                MyApp(appState)
            }
        }
    }
}

@Composable
fun MyApp(appState: AppState) {
    val navController = rememberNavController()
    AppNavigation(navController, appState)
}

