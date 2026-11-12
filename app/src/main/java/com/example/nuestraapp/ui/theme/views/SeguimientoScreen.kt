package com.example.nuestraapp.ui.theme.views

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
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
                    // Línea hacia el paso anterior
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
                    // Círculo del paso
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
                    // Línea hacia el paso siguiente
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
fun SeguimientoScreen(navController: NavController, appState: AppState) {
    val pedidosActivos = appState.pedidosActivosCliente
    val estados = listOf("Recibido", "En Preparación", "Listo para Retiro", "Entregado")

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
                    Text("Sigue tus pedidos en tiempo real", color = Dorado)
                }
                LogoPequeno()
            }

            if (pedidosActivos.isEmpty()) {
                // ESTADO VACÍO CON ANIMACIÓN LOTTIE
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
                        "No tienes pedidos activos",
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