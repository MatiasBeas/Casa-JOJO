package com.example.nuestraapp.ui.theme.views

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.nuestraapp.data.AppState
import com.example.nuestraapp.data.Pedido
import com.example.nuestraapp.data.Plato
import com.example.nuestraapp.ui.theme.theme.Negro
import com.example.nuestraapp.ui.theme.theme.Superficie
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.platform.LocalContext
import com.example.nuestraapp.utils.Notificaciones
import com.example.nuestraapp.ui.theme.views.LogoPequeno
import android.annotation.SuppressLint


private val ESTADOS = listOf("Recibido", "En Preparación", "Listo para Retiro", "Entregado")

private fun dinero(n: Int) = "\$" + "%,d".format(n).replace(",", ".")

@SuppressLint("MissingPermission")
@Composable
fun OperadorScreen(navController: NavController, appState: AppState) {
    val comandas = appState.pedidos.sortedBy { it.hora }
    val porCobrar = appState.pedidos.filter { !it.pagado }.sumOf { it.total }

    val context = LocalContext.current

    LaunchedEffect(Unit) {
        val nuevos = appState.pedidosSinVer()
        if (nuevos.isNotEmpty()) {
            val titulo = if (nuevos.size == 1) "Nuevo pedido" else "Nuevos pedidos"
            val texto = if (nuevos.size == 1) {
                val p = nuevos.first()
                "#${p.id} · ${p.cliente}: ${p.cantidad}× ${p.plato}, retiro a las ${p.hora}"
            } else {
                "Tienes ${nuevos.size} pedidos nuevos por preparar"
            }
            Notificaciones.mostrar(context, 1, titulo, texto)
            appState.marcarPedidosVistos()
        }
    }

    Scaffold(containerColor = Negro) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            item {
                Spacer(Modifier.height(16.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Consola de cocina", style = MaterialTheme.typography.headlineMedium)
                        Text(
                            "Pedidos del día · por hora de retiro",
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    LogoPequeno()
                }
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Resumen("Pedidos", "${comandas.size}", Modifier.weight(1f))
                    Resumen("Por cobrar", dinero(porCobrar), Modifier.weight(1f))
                }
            }

            item {
                Text(
                    "Comandas",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            if (comandas.isEmpty()) {
                item {
                    Box(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 32.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            "Aún no hay pedidos hoy",
                            style = MaterialTheme.typography.titleMedium,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            } else {
                items(comandas, key = { it.id }) { pedido ->
                    TarjetaComanda(pedido, appState)
                }
            }

            item {
                Spacer(Modifier.height(8.dp))
                Text(
                    "Gestión de stock",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            items(appState.platos.toList(), key = { it.nombre }) { plato ->
                FilaStock(plato, appState)
            }

            item {
                Spacer(Modifier.height(8.dp))
                TextButton(onClick = {
                    appState.logOut()
                    navController.navigate("login") { popUpTo("operador") { inclusive = true } }
                }) { Text("Cerrar sesión") }
                Spacer(Modifier.height(16.dp))
            }
        }
    }
}

@Composable
private fun Resumen(titulo: String, valor: String, modifier: Modifier = Modifier) {
    Card(modifier, colors = CardDefaults.cardColors(containerColor = Superficie)) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                valor,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Bold
            )
            Text(titulo, style = MaterialTheme.typography.bodySmall)
        }
    }
}

@Composable
private fun TarjetaComanda(pedido: Pedido, appState: AppState) {
    var expandido by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Superficie)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "Retiro ${pedido.hora}",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    if (pedido.pagado) "Pagado" else "Pendiente de Pago",
                    color = if (pedido.pagado) MaterialTheme.colorScheme.primary
                    else MaterialTheme.colorScheme.error
                )
            }
            Text(
                "${pedido.cantidad}× ${pedido.plato} · ${dinero(pedido.total)}",
                style = MaterialTheme.typography.titleMedium
            )
            Text("#${pedido.id} · ${pedido.cliente}", style = MaterialTheme.typography.bodySmall)
            Text(pedido.detalle)
            if (pedido.notas.isNotEmpty()) {
                Text("Nota: ${pedido.notas}", color = MaterialTheme.colorScheme.error)
            }
            Text("Pago: ${pedido.pago}")

            Box {
                OutlinedButton(onClick = { expandido = true }) {
                    Text("Estado: ${pedido.estado}")
                }
                DropdownMenu(expanded = expandido, onDismissRequest = { expandido = false }) {
                    ESTADOS.forEach { estado ->
                        DropdownMenuItem(
                            text = { Text(estado) },
                            onClick = {
                                appState.cambiarEstado(pedido.id, estado)
                                expandido = false
                            }
                        )
                    }
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Pago recibido", modifier = Modifier.weight(1f))
                Switch(
                    checked = pedido.pagado,
                    onCheckedChange = { appState.cambiarPago(pedido.id, it) }
                )
            }
        }
    }
}

@Composable
private fun FilaStock(plato: Plato, appState: AppState) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Superficie)
    ) {
        Row(
            modifier = Modifier.padding(12.dp).fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(plato.nombre)
                Text(dinero(plato.precio), style = MaterialTheme.typography.bodySmall)
            }
            if (plato.agotado) {
                Button(onClick = { appState.alternarAgotado(plato.nombre) }) { Text("Agotado") }
            } else {
                OutlinedButton(onClick = { appState.alternarAgotado(plato.nombre) }) {
                    Text("Marcar agotado")
                }
            }
        }
    }
}