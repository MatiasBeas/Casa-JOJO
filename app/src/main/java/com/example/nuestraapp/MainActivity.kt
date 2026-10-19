package com.example.nuestraapp

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.core.content.ContextCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.navigation.compose.rememberNavController
import com.example.nuestraapp.data.AppState
import com.example.nuestraapp.data.room.AppDataBase
import com.example.nuestraapp.navigation.AppNavigation
import com.example.nuestraapp.ui.theme.theme.NuestraAppTheme
import com.example.nuestraapp.utils.Notificaciones

class MainActivity : ComponentActivity() {

    // Registra la solicitud del permiso de notificaciones en Android 13+
    private val pedirPermiso =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { }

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

        // --- NOTIFICACIONES ---
        Notificaciones.crearCanal(this)
        if (Build.VERSION.SDK_INT >= 33 &&
            ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
            != PackageManager.PERMISSION_GRANTED
        ) {
            pedirPermiso.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
        // ----------------------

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