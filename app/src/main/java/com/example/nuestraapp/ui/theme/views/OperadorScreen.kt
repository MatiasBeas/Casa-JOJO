package com.example.nuestraapp.ui.theme.views

import android.annotation.SuppressLint
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Delete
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
import com.example.nuestraapp.data.AgregadoItem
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
    // Ocultamos en cocina los pedidos archivados al cierre de jornada y los cancelados por el cliente
    val comandas = appState.pedidos
        .filter { it.estado != "Archivado" && it.estado != "Cancelado" }
        .sortedBy { it.hora }

    val porCobrar = comandas.filter { !it.pagado }.sumOf { it.total }
    val porPreparar = comandas.count { it.estado == "Recibido" || it.estado == "En Preparación" }
    val entregadosCount = comandas.count { it.estado == "Entregado" }
    val totalHistorialDia = appState.pedidos.count { it.estado == "Entregado" || it.estado == "Archivado" }

    var confirmarCierre by remember { mutableStateOf(false) }
    val context = LocalContext.current

    if (confirmarCierre) {
        AlertDialog(
            onDismissRequest = { confirmarCierre = false },
            title = { Text("Limpiar pedidos entregados") },
            text = {
                Text("Se archivarán los $entregadosCount pedidos entregados de la vista de cocina (seguirán visibles en el historial del día y de cada cliente).")
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        comandas.filter { it.estado == "Entregado" }.forEach {
                            appState.cambiarEstado(it.id, "Archivado")
                        }
                        confirmarCierre = false
                    }
                ) {
                    Text("Archivar", color = Dorado, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { confirmarCierre = false }) {
                    Text("Cancelar")
                }
            }
        )
    }

    LaunchedEffect(comandas) {
        val nuevos = appState.pedidosSinVer()
            .filter { it.estado != "Cancelado" && it.estado != "Archivado" }
        if (nuevos.isNotEmpty()) {
            val titulo = if (nuevos.size == 1) "Nuevo pedido" else "Nuevos pedidos (${nuevos.size})"
            val texto = if (nuevos.size == 1) {
                val p = nuevos.first()
                "#${p.id} · ${p.cliente}: ${p.cantidad}× ${p.plato} (Retiro ${p.hora})"
            } else {
                "Tienes ${nuevos.size} pedidos nuevos por preparar"
            }
            Notificaciones.mostrar(context, 1001, titulo, texto)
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
                Spacer(Modifier.height(10.dp))
                OutlinedButton(
                    onClick = { navController.navigate("historial_operador") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(46.dp),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, Dorado),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = Superficie,
                        contentColor = Dorado
                    )
                ) {
                    Icon(
                        Icons.Default.DateRange,
                        contentDescription = "Historial y resumen del día",
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        "Historial y cierre del día ($totalHistorialDia)",
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                }
                Spacer(Modifier.height(8.dp))
                OutlinedButton(
                    onClick = { navController.navigate("galeria_operador") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(46.dp),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, Dorado),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = Superficie,
                        contentColor = Dorado
                    )
                ) {
                    Text(
                        "Galería de fotos del local (${appState.galeria.size})",
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                }
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "Comandas",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = Dorado,
                        modifier = Modifier.weight(1f)
                    )
                    if (entregadosCount > 0) {
                        OutlinedButton(
                            onClick = { confirmarCierre = true },
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                            border = BorderStroke(1.dp, Dorado)
                        ) {
                            Text(
                                "Limpiar entregados ($entregadosCount)",
                                color = Dorado,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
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
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "Gestión de stock",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = Dorado,
                        modifier = Modifier.weight(1f)
                    )
                    Button(
                        onClick = { navController.navigate("agregar_plato") },
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Dorado,
                            contentColor = Negro
                        ),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Icon(
                            Icons.Default.Add,
                            contentDescription = "Agregar al menú",
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text("Agregar ítem", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    }
                }
            }

            items(appState.platos.toList(), key = { it.nombre }) { plato ->
                FilaStock(plato, appState)
            }

            item {
                Spacer(Modifier.height(8.dp))
                Text(
                    "Gestión de agregados",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = Dorado
                )
            }

            items(appState.agregados.toList(), key = { it.nombre }) { agregado ->
                FilaAgregado(agregado, appState)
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
    val context = LocalContext.current

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .alpha(if (entregado) 0.6f else 1f),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Superficie)
    ) {
        Row(modifier = Modifier.height(IntrinsicSize.Min)) {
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

                if (pedido.telefono.isNotBlank()) {
                    val soloDigitos = pedido.telefono.filter { it.isDigit() }
                    val numeroWhatsApp = if (soloDigitos.startsWith("56")) soloDigitos else "56$soloDigitos"

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "Tel: ${pedido.telefono}",
                            style = MaterialTheme.typography.bodySmall,
                            color = Dorado,
                            fontWeight = FontWeight.Medium,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedButton(
                            onClick = {
                                val mensaje = Uri.encode(
                                    "Hola ${pedido.cliente}, te escribimos de La Casa JoJo por tu pedido #${pedido.id}."
                                )
                                val intent = Intent(
                                    Intent.ACTION_VIEW,
                                    Uri.parse("https://wa.me/$numeroWhatsApp?text=$mensaje")
                                )
                                context.startActivity(intent)
                            },
                            shape = RoundedCornerShape(10.dp),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                            border = BorderStroke(1.dp, Verde)
                        ) {
                            Text("WhatsApp", color = Verde, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                        OutlinedButton(
                            onClick = {
                                val intent = Intent(
                                    Intent.ACTION_DIAL,
                                    Uri.parse("tel:${pedido.telefono}")
                                )
                                context.startActivity(intent)
                            },
                            shape = RoundedCornerShape(10.dp),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                            border = BorderStroke(1.dp, Dorado)
                        ) {
                            Text("Llamar", color = Dorado, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }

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
                                    if (estado == "Entregado" && !pedido.pagado) {
                                        appState.cambiarPago(pedido.id, true)
                                    }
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
    var confirmarEliminar by remember { mutableStateOf(false) }

    if (confirmarEliminar) {
        AlertDialog(
            onDismissRequest = { confirmarEliminar = false },
            title = { Text("Eliminar plato") },
            text = { Text("¿Quitar \"${plato.nombre}\" del menú de hoy?") },
            confirmButton = {
                TextButton(
                    onClick = {
                        appState.eliminarPlato(plato.nombre)
                        confirmarEliminar = false
                    }
                ) {
                    Text("Eliminar", color = MaterialTheme.colorScheme.error, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { confirmarEliminar = false }) {
                    Text("Cancelar")
                }
            }
        )
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Superficie)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(plato.nombre, fontWeight = FontWeight.Medium)
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(dinero(plato.precio), style = MaterialTheme.typography.bodySmall, color = Dorado)
                    if (plato.agotado) {
                        Etiqueta("Agotado", MaterialTheme.colorScheme.error, Color.White)
                    } else {
                        Text(
                            "Quedan ${plato.stock}",
                            style = MaterialTheme.typography.bodySmall,
                            color = if (plato.stock <= 3) Dorado else Verde,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                OutlinedButton(
                    onClick = { appState.actualizarStock(plato.nombre, plato.stock - 1) },
                    enabled = plato.stock > 0,
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(0.dp),
                    modifier = Modifier.size(36.dp),
                    border = BorderStroke(1.dp, Dorado)
                ) {
                    Text("-", color = Dorado, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                }

                Text(
                    "${plato.stock}",
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    modifier = Modifier.widthIn(min = 24.dp),
                    textAlign = TextAlign.Center
                )

                Button(
                    onClick = { appState.actualizarStock(plato.nombre, plato.stock + 1) },
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(0.dp),
                    modifier = Modifier.size(36.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Dorado, contentColor = Negro)
                ) {
                    Text("+", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                }

                IconButton(
                    onClick = { confirmarEliminar = true },
                    modifier = Modifier.size(36.dp)
                ) {
                    Icon(
                        Icons.Default.Delete,
                        contentDescription = "Eliminar plato",
                        tint = MaterialTheme.colorScheme.error
                    )
                }
            }
        }
    }
}

@Composable
private fun FilaAgregado(agregado: AgregadoItem, appState: AppState) {
    var confirmarEliminar by remember { mutableStateOf(false) }

    if (confirmarEliminar) {
        AlertDialog(
            onDismissRequest = { confirmarEliminar = false },
            title = { Text("Eliminar agregado") },
            text = { Text("¿Quitar \"${agregado.nombre}\" de los agregados de hoy?") },
            confirmButton = {
                TextButton(
                    onClick = {
                        appState.eliminarAgregado(agregado.nombre)
                        confirmarEliminar = false
                    }
                ) {
                    Text("Eliminar", color = MaterialTheme.colorScheme.error, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { confirmarEliminar = false }) {
                    Text("Cancelar")
                }
            }
        )
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Superficie)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(agregado.nombre, fontWeight = FontWeight.Medium)
                if (!agregado.disponible) {
                    Spacer(Modifier.height(4.dp))
                    Etiqueta("Agotado", MaterialTheme.colorScheme.error, Color.White)
                }
            }

            OutlinedButton(
                onClick = { appState.alternarAgregadoDisponible(agregado.nombre, !agregado.disponible) },
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(
                    1.5.dp,
                    if (agregado.disponible) MaterialTheme.colorScheme.error else Verde
                )
            ) {
                Text(
                    if (agregado.disponible) "Marcar agotado" else "Reponer",
                    color = if (agregado.disponible) MaterialTheme.colorScheme.error else Verde,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(Modifier.width(4.dp))

            IconButton(
                onClick = { confirmarEliminar = true },
                modifier = Modifier.size(36.dp)
            ) {
                Icon(
                    Icons.Default.Delete,
                    contentDescription = "Eliminar agregado",
                    tint = MaterialTheme.colorScheme.error
                )
            }
        }
    }
}