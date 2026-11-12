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
import android.annotation.SuppressLint
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.platform.LocalContext
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import com.example.nuestraapp.ui.theme.theme.Negro

class MainActivity : ComponentActivity() {

    // Registra la solicitud del permiso de notificaciones en Android 13+
    private val pedirPermiso =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val db = AppDataBase.getInstance(applicationContext)
        val prefs = getSharedPreferences("la_casa_jojo", MODE_PRIVATE)
        val appState = AppState(db, prefs)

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

@SuppressLint("MissingPermission")
@Composable
fun MyApp(appState: AppState) {
    val navController = rememberNavController()
    val context = LocalContext.current
    val usuario = appState.usuarioActual

    // Al iniciar sesión, si el cliente tiene pedidos listos que no ha visto, se le avisa
    LaunchedEffect(usuario) {
        if (usuario != null && !appState.esOperador) {
            appState.pedidosListosSinNotificar(usuario.nombre).forEach { p ->
                Notificaciones.mostrar(
                    context,
                    p.id + 1000, // ID distinto por pedido, para no pisar otras notificaciones
                    "¡Tu pedido está listo!",
                    "Tu pedido de ${p.plato} ya se encuentra listo para retiro en La Casa JoJo."
                )
                appState.marcarPedidoNotificadoListo(p.id)
            }
        }
    }

    if (appState.cargando) {
        // Pantalla negra mientras se leen los datos guardados (dura una fracción de segundo)
        Box(modifier = Modifier.fillMaxSize().background(Negro))
    } else {
        // Se decide una sola vez, al terminar de cargar
        val inicio = remember {
            when {
                appState.usuarioActual == null -> "login"
                appState.esOperador -> "operador"
                else -> "menu"
            }
        }
        AppNavigation(navController, appState, inicio)

    }
}