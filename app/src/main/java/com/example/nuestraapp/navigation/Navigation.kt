package com.example.nuestraapp.navigation

import android.Manifest
import android.annotation.SuppressLint
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.example.nuestraapp.data.AppState
import com.example.nuestraapp.ui.theme.views.AgregarPlatoScreen
import com.example.nuestraapp.ui.theme.views.CuentaScreen
import com.example.nuestraapp.ui.theme.views.LoginScreen
import com.example.nuestraapp.ui.theme.views.MenuScreen
import com.example.nuestraapp.ui.theme.views.OperadorScreen
import com.example.nuestraapp.ui.theme.views.PedidoScreen
import com.example.nuestraapp.ui.theme.views.RegistroScreen
import com.example.nuestraapp.ui.theme.views.RestaurarContraseña
import com.example.nuestraapp.ui.theme.views.SeguimientoScreen
import com.example.nuestraapp.ui.theme.views.ValidarCorreo
import com.example.nuestraapp.utils.Notificaciones
import com.example.nuestraapp.ui.theme.views.HistorialOperadorScreen
import com.example.nuestraapp.ui.theme.views.GaleriaOperadorScreen
import com.example.nuestraapp.ui.theme.views.GaleriaClienteScreen

@SuppressLint("MissingPermission")
@Composable
fun AppNavigation(navController: NavHostController, appState: AppState, inicio: String = "login") {
    val context = LocalContext.current
    val usuario = appState.usuarioActual
    val listaPedidos = appState.pedidos.toList()

    // 1. Pedir permiso de notificaciones en Android 13+ (teléfono físico) si aún no está concedido
    val permisoLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { }

    LaunchedEffect(Unit) {
        Notificaciones.crearCanal(context)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val concedido = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (!concedido) {
                permisoLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
    }

    // 2. Registro en memoria del último estado notificado por cada ID de pedido
    val estadosNotificados = remember { mutableStateMapOf<Int, String>() }

    // 3. Observador global para el Cliente: notifica En Preparación, Listo para Retiro y Entregado
    LaunchedEffect(usuario, listaPedidos) {
        if (usuario != null && !appState.esOperador) {
            val misPedidos = listaPedidos.filter {
                it.cliente.equals(usuario.nombre, ignoreCase = true)
            }

            misPedidos.forEach { pedido ->
                val ultimoNotificado = estadosNotificados[pedido.id]

                // Al abrir la app por primera vez, si ya estaba Entregado de antes, lo registramos sin spamear
                if (ultimoNotificado == null && pedido.estado == "Entregado") {
                    estadosNotificados[pedido.id] = pedido.estado
                    return@forEach
                }

                if (ultimoNotificado != pedido.estado) {
                    when (pedido.estado) {
                        "En Preparación" -> {
                            Notificaciones.mostrar(
                                context = context,
                                id = pedido.id * 10 + 1,
                                titulo = "Tu pedido #${pedido.id} está en preparación",
                                texto = "La cocina ya comenzó a preparar tu ${pedido.plato}."
                            )
                        }
                        "Listo para Retiro" -> {
                            Notificaciones.mostrar(
                                context = context,
                                id = pedido.id * 10 + 2,
                                titulo = "¡Tu pedido #${pedido.id} está listo!",
                                texto = "${pedido.cantidad}× ${pedido.plato} ya está listo para retirar en Casa JOJO."
                            )
                            appState.marcarPedidoNotificadoListo(pedido.id)
                        }
                        "Entregado" -> {
                            Notificaciones.mostrar(
                                context = context,
                                id = pedido.id * 10 + 3,
                                titulo = "¡Pedido #${pedido.id} entregado!",
                                texto = "Gracias por preferir La Casa JoJo. ¡Buen provecho!"
                            )
                        }
                    }
                    estadosNotificados[pedido.id] = pedido.estado
                }
            }
        }
    }

    NavHost(navController = navController, startDestination = inicio) {
        composable("login") { LoginScreen(navController, appState) }
        composable("registro") { RegistroScreen(navController, appState) }
        composable("validar") { ValidarCorreo(navController, appState) }
        composable("restaurar/{correo}") { backStackEntry ->
            val correo = backStackEntry.arguments?.getString("correo") ?: ""
            RestaurarContraseña(navController, appState, correo)
        }
        composable("menu") { MenuScreen(navController, appState) }
        composable("pedido") { PedidoScreen(navController, appState) }
        composable("seguimiento") { SeguimientoScreen(navController, appState) }
        composable("cuenta") { CuentaScreen(navController, appState) }

        composable("operador") { OperadorScreen(navController, appState) }
        composable("agregar_plato") { AgregarPlatoScreen(navController, appState) }
        composable("historial_operador") { HistorialOperadorScreen(navController, appState) }

        composable("galeria_operador") { GaleriaOperadorScreen(navController, appState) }

        composable("galeria_cliente") { GaleriaClienteScreen(navController, appState) }
    }
}