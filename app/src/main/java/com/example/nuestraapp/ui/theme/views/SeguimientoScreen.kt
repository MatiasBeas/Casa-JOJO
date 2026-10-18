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

@Composable
fun SeguimientoScreen(navController: NavController, appState: AppState) {
    val pedido = appState.pedidoActivo
    val estados = listOf("Recibido", "En Preparación", "Listo para Retiro", "Entregado")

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

            TextButton(onClick = {
                appState.logOut()
                navController.navigate("login") { popUpTo("menu") { inclusive = true } }
            }) { Text("Cerrar sesión") }
        }
    }
}