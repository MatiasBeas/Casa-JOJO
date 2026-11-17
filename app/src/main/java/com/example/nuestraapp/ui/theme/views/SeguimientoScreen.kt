package com.example.nuestraapp.ui.theme.views

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.airbnb.lottie.compose.*
import com.example.nuestraapp.R
import com.example.nuestraapp.data.AppState
import com.example.nuestraapp.data.Pedido
import com.example.nuestraapp.ui.theme.theme.Dorado
import com.example.nuestraapp.ui.theme.theme.GrisOscuro
import com.example.nuestraapp.ui.theme.theme.Negro
import com.example.nuestraapp.ui.theme.theme.Superficie
import com.example.nuestraapp.ui.theme.theme.TextoClaro

private fun dinero(n: Int) = "\$" + "%,d".format(n).replace(",", ".")

@Composable
private fun BarraProgreso(estados: List<String>, actual: Int) {
    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.Top) {
        estados.forEachIndexed { i, estado ->
            val alcanzado = i <= actual
            Column(
                modifier = Modifier.weight(1f),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(3.dp)
                            .background(
                                when {
                                    i == 0 -> Color.Transparent
                                    alcanzado -> Dorado
                                    else -> GrisOscuro
                                }
                            )
                    )
                    Box(
                        modifier = Modifier
                            .size(26.dp)
                            .background(if (alcanzado) Dorado else GrisOscuro, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            if (i < actual || actual == estados.lastIndex) "✓" else "${i + 1}",
                            color = if (alcanzado) Negro else TextoClaro,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(3.dp)
                            .background(
                                when {
                                    i == estados.lastIndex -> Color.Transparent
                                    i < actual -> Dorado
                                    else -> GrisOscuro
                                }
                            )
                    )
                }
                Spacer(Modifier.height(6.dp))
                Text(
                    estado,
                    fontSize = 10.sp,
                    textAlign = TextAlign.Center,
                    color = if (alcanzado) TextoClaro else TextoClaro.copy(alpha = 0.5f)
                )
            }
        }
    }
}

@Composable
private fun TarjetaPedidoActivo(pedido: Pedido, estados: List<String>) {
    val pasoActual = estados.indexOfFirst { it.equals(pedido.estado, ignoreCase = true) }
        .coerceAtLeast(0)

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Superficie)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    "Pedido #${pedido.id}",
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    if (pedido.pagado) "Pagado" else "Pendiente de Pago",
                    color = if (pedido.pagado) Negro else Color.White,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier
                        .background(
                            if (pedido.pagado) Color(0xFF22C55E)
                            else MaterialTheme.colorScheme.error,
                            RoundedCornerShape(20.dp)
                        )
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                )
            }

            Text(
                "${pedido.cantidad}× ${pedido.plato}",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
            Text(pedido.detalle)
            Text(
                "Retiro a las ${pedido.hora}",
                color = Dorado,
                fontWeight = FontWeight.Bold
            )
            if (pedido.notas.isNotEmpty()) {
                Text("Nota: ${pedido.notas}", style = MaterialTheme.typography.bodySmall)
            }
            Text(
                "Total: ${dinero(pedido.total)}  ·  ${pedido.pago}",
                style = MaterialTheme.typography.bodyMedium
            )

            Spacer(Modifier.height(8.dp))
            BarraProgreso(estados, pasoActual)
        }
    }
}

@Composable
private fun TarjetaPedidoHistorial(
    pedido: Pedido,
    disponibleHoy: Boolean,
    onRepetir: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Superficie)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    "Pedido #${pedido.id} · Retiro ${pedido.hora}",
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    "Entregado",
                    color = Negro,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier
                        .background(Color(0xFF22C55E), RoundedCornerShape(20.dp))
                        .padding(horizontal = 10.dp, vertical = 3.dp)
                )
            }

            Text(
                "${pedido.cantidad}× ${pedido.plato}",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Text(pedido.detalle, style = MaterialTheme.typography.bodySmall)
            Text(
                "Total: ${dinero(pedido.total)}  ·  ${pedido.pago}",
                style = MaterialTheme.typography.bodySmall,
                color = Dorado
            )

            Spacer(Modifier.height(4.dp))

            OutlinedButton(
                onClick = onRepetir,
                enabled = disponibleHoy,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, if (disponibleHoy) Dorado else GrisOscuro)
            ) {
                Text(
                    if (disponibleHoy) "Volver a pedir" else "No disponible en el menú de hoy",
                    color = if (disponibleHoy) Dorado else TextoClaro.copy(alpha = 0.5f),
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
fun SeguimientoScreen(navController: NavController, appState: AppState) {
    val pedidosActivos = appState.pedidosActivosCliente
    val historial = appState.historialPedidosCliente
    val estados = listOf("Recibido", "En Preparación", "Listo para Retiro", "Entregado")

    // 0 = En curso, 1 = Historial
    var tabSeleccionada by remember { mutableIntStateOf(0) }

    Scaffold(
        bottomBar = { BarraNavegacion(navController) }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Mis pedidos", style = MaterialTheme.typography.headlineMedium)
                    Text("Seguimiento e historial en vivo", color = Dorado)
                }
                LogoPequeno()
            }

            // Selector de pestañas: En curso / Historial
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                val opciones = listOf(
                    "En curso (${pedidosActivos.size})",
                    "Historial (${historial.size})"
                )
                opciones.forEachIndexed { index, titulo ->
                    val activo = tabSeleccionada == index
                    Button(
                        onClick = { tabSeleccionada = index },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (activo) Dorado else Superficie,
                            contentColor = if (activo) Negro else TextoClaro
                        )
                    ) {
                        Text(titulo, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    }
                }
            }

            if (tabSeleccionada == 0) {
                if (pedidosActivos.isEmpty()) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        val composition by rememberLottieComposition(
                            LottieCompositionSpec.RawRes(R.raw.sin_pedidos)
                        )
                        val progress by animateLottieCompositionAsState(
                            composition = composition,
                            iterations = LottieConstants.IterateForever
                        )

                        if (composition != null) {
                            LottieAnimation(
                                composition = composition,
                                progress = { progress },
                                modifier = Modifier.size(200.dp)
                            )
                        } else {
                            CircularProgressIndicator(color = Dorado)
                        }

                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            "No tienes pedidos en curso",
                            style = MaterialTheme.typography.titleMedium,
                            textAlign = TextAlign.Center
                        )
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(pedidosActivos, key = { it.id }) { pedido ->
                            TarjetaPedidoActivo(pedido = pedido, estados = estados)
                        }
                    }
                }
            } else {
                if (historial.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            "Aún no tienes pedidos entregados",
                            style = MaterialTheme.typography.titleMedium,
                            color = TextoClaro.copy(alpha = 0.7f),
                            textAlign = TextAlign.Center
                        )
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(historial, key = { it.id }) { pedido ->
                            val platoHoy = appState.platos.firstOrNull {
                                it.nombre.equals(pedido.plato, ignoreCase = true)
                            }
                            val disponibleHoy = platoHoy != null && !platoHoy.agotado

                            TarjetaPedidoHistorial(
                                pedido = pedido,
                                disponibleHoy = disponibleHoy,
                                onRepetir = {
                                    if (appState.repetirPedido(pedido)) {
                                        navController.navigate("pedido")
                                    }
                                }
                            )
                        }
                    }
                }
            }

            Button(
                onClick = { navController.navigate("menu") { popUpTo("menu") { inclusive = true } } },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Dorado, contentColor = Negro)
            ) {
                Text("Hacer otro pedido", fontWeight = FontWeight.Bold, fontSize = 16.sp)
            }
        }
    }
}