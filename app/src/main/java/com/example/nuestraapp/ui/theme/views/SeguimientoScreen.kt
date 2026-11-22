package com.example.nuestraapp.ui.theme.views

import android.net.Uri
import android.widget.Toast
import androidx.browser.customtabs.CustomTabsIntent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.airbnb.lottie.compose.*
import com.example.nuestraapp.R
import com.example.nuestraapp.data.AppState
import com.example.nuestraapp.data.Pedido
import com.example.nuestraapp.network.MercadoPagoClient
import com.example.nuestraapp.network.MpItem
import com.example.nuestraapp.network.MpPayer
import com.example.nuestraapp.network.MpPreferenceRequest
import com.example.nuestraapp.ui.theme.theme.Dorado
import com.example.nuestraapp.ui.theme.theme.GrisOscuro
import com.example.nuestraapp.ui.theme.theme.Negro
import com.example.nuestraapp.ui.theme.theme.Superficie
import com.example.nuestraapp.ui.theme.theme.TextoClaro
import kotlinx.coroutines.launch

private val VerdeActivo = Color(0xFF22C55E)

private fun dinero(n: Int) = "\$" + "%,d".format(n).replace(",", ".")

@Composable
private fun BarraProgreso(estados: List<String>, actual: Int) {
    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.Top) {
        estados.forEachIndexed { i, estado ->
            val alcanzado = i <= actual
            val esActual = i == actual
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
                            .size(28.dp)
                            .background(if (alcanzado) Dorado else GrisOscuro, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        if (i < actual || actual == estados.lastIndex) {
                            Icon(
                                imageVector = Icons.Default.Check,
                                contentDescription = null,
                                tint = Negro,
                                modifier = Modifier.size(15.dp)
                            )
                        } else {
                            Text(
                                text = "${i + 1}",
                                color = if (alcanzado) Negro else TextoClaro,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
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
                    text = estado,
                    fontSize = 10.sp,
                    lineHeight = 12.sp,
                    fontWeight = if (esActual) FontWeight.Bold else FontWeight.Normal,
                    textAlign = TextAlign.Center,
                    color = when {
                        esActual -> Dorado
                        alcanzado -> TextoClaro
                        else -> TextoClaro.copy(alpha = 0.45f)
                    }
                )
            }
        }
    }
}

@Composable
private fun TarjetaPedidoActivo(
    pedido: Pedido,
    estados: List<String>,
    pagandoEstePedido: Boolean,
    onReintentarPago: () -> Unit,
    onCancelar: () -> Unit
) {
    val pasoActual = estados.indexOfFirst { it.equals(pedido.estado, ignoreCase = true) }
        .coerceAtLeast(0)
    val esListo = pedido.estado.equals("Listo para Retiro", ignoreCase = true)
    val esMercadoPagoPendiente = !pedido.pagado &&
            pedido.pago.contains("Mercado Pago", ignoreCase = true)
    val puedeCancelar = !pedido.pagado &&
            pedido.estado.equals("Recibido", ignoreCase = true)

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(
            width = if (esListo) 1.5.dp else 1.dp,
            color = if (esListo) VerdeActivo else Dorado.copy(alpha = 0.35f)
        ),
        colors = CardDefaults.cardColors(containerColor = Superficie)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Cabecera: N° Pedido + Estado de Pago
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "PEDIDO #${pedido.id}",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 0.8.sp,
                    color = TextoClaro.copy(alpha = 0.65f),
                    modifier = Modifier.weight(1f)
                )
                Surface(
                    color = if (pedido.pagado) VerdeActivo.copy(alpha = 0.16f)
                    else MaterialTheme.colorScheme.error.copy(alpha = 0.18f),
                    shape = RoundedCornerShape(20.dp),
                    border = BorderStroke(
                        1.dp,
                        if (pedido.pagado) VerdeActivo.copy(alpha = 0.5f)
                        else MaterialTheme.colorScheme.error.copy(alpha = 0.5f)
                    )
                ) {
                    Text(
                        text = if (pedido.pagado) "Pagado" else "Pendiente de pago",
                        color = if (pedido.pagado) VerdeActivo else MaterialTheme.colorScheme.error,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            // Plato y detalle
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "${pedido.cantidad}× ${pedido.plato}",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.ExtraBold,
                    color = Dorado
                )
                Text(
                    text = pedido.detalle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextoClaro.copy(alpha = 0.85f)
                )
            }

            // Chip Hora de retiro + Total
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    color = Dorado.copy(alpha = 0.15f),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.AccessTime,
                            contentDescription = null,
                            tint = Dorado,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(Modifier.width(5.dp))
                        Text(
                            text = "Retiro ${pedido.hora} hrs",
                            color = Dorado,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
                Spacer(Modifier.weight(1f))
                Text(
                    text = "${dinero(pedido.total)} · ${pedido.pago}",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = TextoClaro.copy(alpha = 0.75f)
                )
            }

            if (pedido.notas.isNotEmpty()) {
                Surface(
                    color = Negro.copy(alpha = 0.45f),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Nota: ${pedido.notas}",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextoClaro.copy(alpha = 0.8f),
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                    )
                }
            }

            if (esMercadoPagoPendiente) {
                Button(
                    onClick = onReintentarPago,
                    enabled = !pagandoEstePedido,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(46.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Dorado,
                        contentColor = Negro
                    )
                ) {
                    if (pagandoEstePedido) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            color = Negro,
                            strokeWidth = 2.dp
                        )
                        Spacer(Modifier.width(8.dp))
                        Text("Conectando con Mercado Pago...", fontWeight = FontWeight.Bold)
                    } else {
                        Text(
                            "Completar pago con Mercado Pago",
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                }
            }

            HorizontalDivider(color = TextoClaro.copy(alpha = 0.08f))

            BarraProgreso(estados, pasoActual)

            if (puedeCancelar) {
                OutlinedButton(
                    onClick = onCancelar,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(42.dp),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.7f))
                ) {
                    Text(
                        "Cancelar pedido",
                        color = MaterialTheme.colorScheme.error,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    )
                }
            }
        }
    }
}

@Composable
private fun TarjetaPedidoHistorial(
    pedido: Pedido,
    disponibleHoy: Boolean,
    onRepetir: () -> Unit
) {
    val fueCancelado = pedido.estado.equals("Cancelado", ignoreCase = true)

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.dp, TextoClaro.copy(alpha = 0.08f)),
        colors = CardDefaults.cardColors(containerColor = Superficie)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "PEDIDO #${pedido.id} · ${pedido.hora} HRS",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextoClaro.copy(alpha = 0.6f),
                    modifier = Modifier.weight(1f)
                )
                Surface(
                    color = if (fueCancelado) MaterialTheme.colorScheme.error.copy(alpha = 0.18f)
                    else VerdeActivo.copy(alpha = 0.16f),
                    shape = RoundedCornerShape(20.dp)
                ) {
                    Text(
                        text = if (fueCancelado) "Cancelado" else "Entregado",
                        color = if (fueCancelado) MaterialTheme.colorScheme.error else VerdeActivo,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                    )
                }
            }

            Text(
                text = "${pedido.cantidad}× ${pedido.plato}",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.ExtraBold,
                color = TextoClaro
            )

            Text(
                text = pedido.detalle,
                style = MaterialTheme.typography.bodySmall,
                color = TextoClaro.copy(alpha = 0.7f)
            )

            Text(
                text = "Total: ${dinero(pedido.total)} · ${pedido.pago}",
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.SemiBold,
                color = Dorado
            )

            Spacer(Modifier.height(2.dp))

            OutlinedButton(
                onClick = onRepetir,
                enabled = disponibleHoy,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(44.dp),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, if (disponibleHoy) Dorado else GrisOscuro)
            ) {
                if (disponibleHoy) {
                    Icon(
                        imageVector = Icons.Default.Refresh,
                        contentDescription = null,
                        tint = Dorado,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(6.dp))
                }
                Text(
                    text = if (disponibleHoy) "Volver a pedir" else "No disponible en el menú de hoy",
                    color = if (disponibleHoy) Dorado else TextoClaro.copy(alpha = 0.45f),
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp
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
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    // 0 = En curso, 1 = Historial
    var tabSeleccionada by remember { mutableIntStateOf(0) }
    var pedidoPagandoId by remember { mutableStateOf<Int?>(null) }
    var pedidoACancelar by remember { mutableStateOf<Pedido?>(null) }

    if (pedidoACancelar != null) {
        val target = pedidoACancelar!!
        AlertDialog(
            onDismissRequest = { pedidoACancelar = null },
            containerColor = Superficie,
            title = { Text("¿Cancelar pedido #${target.id}?", fontWeight = FontWeight.Bold) },
            text = {
                Text("Se cancelará tu pedido de ${target.cantidad}× ${target.plato} y las porciones volverán al menú.")
            },
            confirmButton = {
                Button(
                    onClick = {
                        val exito = appState.cancelarPedido(target.id)
                        pedidoACancelar = null
                        Toast.makeText(
                            context,
                            if (exito) "Pedido cancelado" else "Ya no es posible cancelar este pedido",
                            Toast.LENGTH_SHORT
                        ).show()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    Text("Sí, cancelar", color = Color.White, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { pedidoACancelar = null }) {
                    Text("Volver", color = Dorado)
                }
            }
        )
    }

    Scaffold(
        containerColor = Negro,
        bottomBar = { BarraNavegacion(navController) }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Spacer(Modifier.height(14.dp))

            // Encabezado unificado
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Mis pedidos",
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text(
                        text = "Seguimiento e historial en vivo",
                        fontSize = 13.sp,
                        color = Dorado
                    )
                }
                LogoPequeno()
            }

            // Selector de pestañas en cápsula: En curso / Historial
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Superficie, RoundedCornerShape(14.dp))
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                val opciones = listOf(
                    "En curso (${pedidosActivos.size})",
                    "Historial (${historial.size})"
                )
                opciones.forEachIndexed { index, titulo ->
                    val activo = tabSeleccionada == index
                    Button(
                        onClick = { tabSeleccionada = index },
                        modifier = Modifier
                            .weight(1f)
                            .height(40.dp),
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (activo) Dorado else Color.Transparent,
                            contentColor = if (activo) Negro else TextoClaro.copy(alpha = 0.75f)
                        ),
                        elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp)
                    ) {
                        Text(
                            text = titulo,
                            fontWeight = if (activo) FontWeight.ExtraBold else FontWeight.Medium,
                            fontSize = 13.sp
                        )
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
                                modifier = Modifier.size(190.dp)
                            )
                        } else {
                            CircularProgressIndicator(color = Dorado)
                        }

                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = "No tienes pedidos en curso",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Cuando pidas tu almuerzo podrás seguir aquí cada etapa en tiempo real.",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextoClaro.copy(alpha = 0.65f),
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(horizontal = 24.dp)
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
                            TarjetaPedidoActivo(
                                pedido = pedido,
                                estados = estados,
                                pagandoEstePedido = pedidoPagandoId == pedido.id,
                                onReintentarPago = {
                                    pedidoPagandoId = pedido.id
                                    scope.launch {
                                        try {
                                            val precioUnitario = if (pedido.cantidad > 0) {
                                                pedido.total / pedido.cantidad
                                            } else {
                                                pedido.total
                                            }
                                            val pref = MercadoPagoClient.api.crearPreferencia(
                                                bearerToken = MercadoPagoClient.ACCESS_TOKEN,
                                                request = MpPreferenceRequest(
                                                    items = listOf(
                                                        MpItem(
                                                            title = "Casa JOJO - ${pedido.plato}",
                                                            quantity = pedido.cantidad,
                                                            unit_price = precioUnitario
                                                        )
                                                    ),
                                                    external_reference = pedido.id.toString(),
                                                    payer = MpPayer(email = "test_user_84406270192883084@testuser.com")
                                                )
                                            )
                                            pedidoPagandoId = null
                                            val customTabsIntent = CustomTabsIntent.Builder().build()
                                            customTabsIntent.intent.setPackage("com.android.chrome")
                                            try {
                                                customTabsIntent.launchUrl(context, Uri.parse(pref.init_point))
                                            } catch (e: Exception) {
                                                CustomTabsIntent.Builder().build()
                                                    .launchUrl(context, Uri.parse(pref.init_point))
                                            }
                                        } catch (e: Exception) {
                                            pedidoPagandoId = null
                                            Toast.makeText(
                                                context,
                                                "No se pudo abrir Mercado Pago: ${e.message}",
                                                Toast.LENGTH_LONG
                                            ).show()
                                        }
                                    }
                                },
                                onCancelar = { pedidoACancelar = pedido }
                            )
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
                            text = "Aún no tienes pedidos entregados",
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
                Text("Hacer otro pedido", fontWeight = FontWeight.ExtraBold, fontSize = 16.sp)
            }

            Spacer(Modifier.height(4.dp))
        }
    }
}