package com.example.nuestraapp.ui.theme.views

import android.annotation.SuppressLint
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.nuestraapp.data.AppState
import com.example.nuestraapp.data.Pedido
import com.example.nuestraapp.data.Plato
import com.example.nuestraapp.ui.theme.theme.Dorado
import com.example.nuestraapp.ui.theme.theme.Negro
import com.example.nuestraapp.ui.theme.theme.Superficie
import com.example.nuestraapp.utils.Notificaciones

private val ESTADOS = listOf("Recibido", "En Preparación", "Listo para Retiro", "Entregado")
private val Verde = Color(0xFF22C55E)

private fun dinero(n: Int) = "\$" + "%,d".format(n).replace(",", ".")

// Color de cada estado de la comanda
private fun colorEstado(estado: String): Color = when (estado) {
    "Recibido" -> Color(0xFF60A5FA)
    "En Preparación" -> Dorado
    "Listo para Retiro" -> Verde
    else -> Color(0xFF9CA3AF)
}

@Composable
private fun Etiqueta(texto: String, fondo: Color, colorTexto: Color = Negro) {
    Text(
        texto,
        color = colorTexto,
        fontSize = 12.sp,
        fontWeight = FontWeight.Bold,
        modifier = Modifier
            .background(fondo, RoundedCornerShape(20.dp))
            .padding(horizontal = 10.dp, vertical = 4.dp)
    )
}

@SuppressLint("MissingPermission")
@Composable
fun OperadorScreen(navController: NavController, appState: AppState) {
    val comandas = appState.pedidos.sortedBy { it.hora }
    val porCobrar = appState.pedidos.filter { !it.pagado }.sumOf { it.total }
    val porPreparar = appState.pedidos.count { it.estado == "Recibido" || it.estado == "En Preparación" }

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
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item {
                Spacer(Modifier.height(16.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Consola de cocina", style = MaterialTheme.typography.headlineMedium)
                        Text("Pedidos del día · por hora de retiro", color = Dorado)
                    }
                    LogoPequeno()
                }
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Resumen("Pedidos", "${comandas.size}", Modifier.weight(1f))
                    Resumen("Por preparar", "$porPreparar", Modifier.weight(1f))
                    Resumen("Por cobrar", dinero(porCobrar), Modifier.weight(1f))
                }
            }

            item {
                Text(
                    "Comandas",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = Dorado
                )
            }
            if (comandas.isEmpty()) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 32.dp),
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
                    fontWeight = FontWeight.Bold,
                    color = Dorado
                )
            }
            items(appState.platos.toList(), key = { it.nombre }) { plato ->
                FilaStock(plato, appState)
            }

            item {
                Spacer(Modifier.height(8.dp))
                OutlinedButton(
                    onClick = {
                        appState.logOut()
                        navController.navigate("login") { popUpTo("operador") { inclusive = true } }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.error)
                ) {
                    Text("Cerrar sesión", color = MaterialTheme.colorScheme.error, fontWeight = FontWeight.Bold)
                }
                Spacer(Modifier.height(16.dp))
            }
        }
    }
}

@Composable
private fun Resumen(titulo: String, valor: String, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Superficie)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 14.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                valor,
                style = MaterialTheme.typography.titleMedium,
                color = Dorado,
                fontWeight = FontWeight.Bold
            )
            Text(titulo, style = MaterialTheme.typography.bodySmall)
        }
    }
}

@Composable
private fun TarjetaComanda(pedido: Pedido, appState: AppState) {
    var expandido by remember { mutableStateOf(false) }
    val color = colorEstado(pedido.estado)
    val entregado = pedido.estado == "Entregado"

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .alpha(if (entregado) 0.6f else 1f),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Superficie)
    ) {
        Row(modifier = Modifier.height(IntrinsicSize.Min)) {
            // Franja con el color del estado
            Box(
                modifier = Modifier
                    .width(6.dp)
                    .fillMaxHeight()
                    .background(color)
            )

            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "Retiro ${pedido.hora}",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = Dorado,
                        modifier = Modifier.weight(1f)
                    )
                    if (pedido.pagado) {
                        Etiqueta("Pagado", Verde)
                    } else {
                        Etiqueta("Pendiente de Pago", MaterialTheme.colorScheme.error, Color.White)
                    }
                }

                Etiqueta(pedido.estado, color)

                Text(
                    "${pedido.cantidad}× ${pedido.plato} · ${dinero(pedido.total)}",
                    style = MaterialTheme.typography.titleMedium
                )
                Text("#${pedido.id} · ${pedido.cliente}", style = MaterialTheme.typography.bodySmall)
                Text(pedido.detalle)
                if (pedido.notas.isNotEmpty()) {
                    Text(
                        "Nota: ${pedido.notas}",
                        color = MaterialTheme.colorScheme.error,
                        fontWeight = FontWeight.Medium
                    )
                }
                Text("Pago: ${pedido.pago}", style = MaterialTheme.typography.bodySmall)

                Box {
                    OutlinedButton(
                        onClick = { expandido = true },
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.5.dp, color)
                    ) {
                        Text("Cambiar estado", color = color, fontWeight = FontWeight.Bold)
                    }
                    DropdownMenu(expanded = expandido, onDismissRequest = { expandido = false }) {
                        ESTADOS.forEach { estado ->
                            DropdownMenuItem(
                                text = { Text(if (estado == pedido.estado) "✓ $estado" else estado) },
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
                        onCheckedChange = { appState.cambiarPago(pedido.id, it) },
                        colors = SwitchDefaults.colors(
                            checkedTrackColor = Dorado,
                            checkedThumbColor = Negro
                        )
                    )
                }
            }
        }
    }
}

@Composable
private fun FilaStock(plato: Plato, appState: AppState) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Superficie)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(plato.nombre, fontWeight = FontWeight.Medium)
                Text(dinero(plato.precio), style = MaterialTheme.typography.bodySmall, color = Dorado)
            }
            if (plato.agotado) {
                Etiqueta("Agotado", MaterialTheme.colorScheme.error, Color.White)
                Spacer(Modifier.width(8.dp))
                Button(
                    onClick = { appState.alternarAgotado(plato.nombre) },
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Dorado, contentColor = Negro)
                ) { Text("Reponer", fontWeight = FontWeight.Bold) }
            } else {
                OutlinedButton(
                    onClick = { appState.alternarAgotado(plato.nombre) },
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.error)
                ) {
                    Text("Marcar agotado", color = MaterialTheme.colorScheme.error)
                }
            }
        }
    }
}