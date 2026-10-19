package com.example.nuestraapp.ui.theme.views

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.nuestraapp.data.AppState
import androidx.compose.ui.Alignment
import androidx.compose.ui.text.style.TextAlign
import android.annotation.SuppressLint
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.platform.LocalContext
import com.example.nuestraapp.utils.Notificaciones

@Composable
fun SeguimientoScreen(navController: NavController, appState: AppState) {
    val pedido = appState.pedidoActivo
    val estados = listOf("Recibido", "En Preparación", "Listo para Retiro", "Entregado")

    val context = LocalContext.current
    val usuario = appState.usuarioActual

    LaunchedEffect(usuario) {
        if (usuario != null) {
            val listos = appState.pedidosListosSinNotificar(usuario.nombre)
            listos.forEach { p ->
                @SuppressLint("MissingPermission")
                Notificaciones.mostrar(
                    context,
                    p.id + 1000, // ID único para evitar sobreescribir otras notificaciones
                    "¡Tu pedido está listo!",
                    "Tu pedido de ${p.plato} ya se encuentra listo para retiro en La Casa JoJo."
                )
                appState.marcarPedidoNotificadoListo(p.id)
            }
        }
    }

    Scaffold(
        bottomBar = { BarraNavegacion(navController) }
    ) { padding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(padding).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "Mis pedidos",
                    style = MaterialTheme.typography.headlineMedium,
                    modifier = Modifier.weight(1f)
                )
                LogoPequeno()
            }

            if (pedido == null) {
                Box(
                    modifier = Modifier.fillMaxWidth().weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        "No tienes pedidos activos",
                        style = MaterialTheme.typography.titleMedium,
                        textAlign = TextAlign.Center
                    )
                }
            } else {
                Card(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("#${pedido.id} · ${pedido.cantidad}× ${pedido.plato}",
                            style = MaterialTheme.typography.titleMedium)
                        Text(pedido.detalle)
                        Text("Retiro a las ${pedido.hora}")
                        if (pedido.notas.isNotEmpty()) Text("Notas: ${pedido.notas}")
                        Text(
                            if (pedido.pagado) "Pagado" else "Pendiente de Pago",
                            color = MaterialTheme.colorScheme.primary
                        )
                        Spacer(Modifier.height(8.dp))
                        val actual = estados.indexOf(pedido.estado)
                        estados.forEachIndexed { i, e ->
                            Text(
                                (if (i <= actual) "● " else "○ ") + e,
                                color = if (i <= actual) MaterialTheme.colorScheme.primary
                                else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                            )
                        }
                    }
                }
            }

            Button(
                onClick = { navController.navigate("menu") { popUpTo("menu") { inclusive = true } } },
                modifier = Modifier.fillMaxWidth()
            ) { Text("Hacer otro pedido") }


        }
    }
}