package com.example.nuestraapp.ui.theme.views

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.net.Uri
import android.os.Build
import android.util.Log
import android.widget.Toast
import androidx.browser.customtabs.CustomTabsIntent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.nuestraapp.data.AppState
import com.example.nuestraapp.network.MercadoPagoClient
import com.example.nuestraapp.network.MpItem
import com.example.nuestraapp.network.MpPayer
import com.example.nuestraapp.network.MpPreferenceRequest
import com.example.nuestraapp.ui.theme.theme.Dorado
import com.example.nuestraapp.ui.theme.theme.Negro
import com.example.nuestraapp.ui.theme.theme.Superficie
import java.util.Calendar
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import retrofit2.HttpException

private const val VALIDAR_HORARIO = false
// Horario de retiro permitido (el local atiende de 12:00 a 16:00)
private const val RETIRO_DESDE = 12 * 60   // 12:00
private const val RETIRO_HASTA = 16 * 60   // 16:00

private fun minutos(h: Int, m: Int) = h * 60 + m
private fun horaEnRango(h: Int, m: Int) = minutos(h, m) in RETIRO_DESDE..RETIRO_HASTA

@Composable
private fun TituloSeccion(texto: String) {
    Text(
        texto,
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Bold,
        color = Dorado
    )
}

private fun copiarAlPortapapeles(context: Context, etiqueta: String, valor: String) {
    val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
    cm.setPrimaryClip(ClipData.newPlainText(etiqueta, valor))
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) {
        Toast.makeText(context, "Copiado", Toast.LENGTH_SHORT).show()
    }
}

@Composable
private fun FilaCopiable(etiqueta: String, mostrado: String, valor: String = mostrado) {
    val context = LocalContext.current
    var copiado by remember { mutableStateOf(false) }

    LaunchedEffect(copiado) {
        if (copiado) {
            delay(1500)
            copiado = false
        }
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable {
                copiarAlPortapapeles(context, etiqueta, valor)
                copiado = true
            }
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(Modifier.weight(1f)) {
            Text(etiqueta, style = MaterialTheme.typography.bodySmall)
            Text(mostrado, fontWeight = FontWeight.Bold)
        }
        Text(
            if (copiado) "Copiado" else "Copiar",
            color = Dorado,
            fontWeight = FontWeight.Bold
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PedidoScreen(navController: NavController, appState: AppState) {
    val sel = appState.seleccion
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var cantidad by remember { mutableStateOf(1) }
    var hora by remember { mutableStateOf("") }
    var notas by remember { mutableStateOf("") }
    var pago by remember { mutableStateOf("Efectivo al retirar") }
    var error by remember { mutableStateOf("") }
    var procesandoPago by remember { mutableStateOf(false) }

    val platoActual = sel?.let { s -> appState.platos.firstOrNull { it.nombre == s.plato } }

    if (sel == null || platoActual == null) {
        Scaffold(
            topBar = { BarraSuperiorPedido() },
            bottomBar = { BarraNavegacion(navController) }
        ) { p ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(p)
                    .padding(horizontal = 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    "Primero elige tu menú",
                    style = MaterialTheme.typography.titleMedium,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(16.dp))
                Button(
                    onClick = { navController.popBackStack("menu", inclusive = false) },
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Dorado, contentColor = Negro)
                ) {
                    Text("Ir al menú", fontWeight = FontWeight.Bold)
                }
            }
        }
        return
    }

    val stockDisponible = platoActual.stock
    val maximoPedible = minOf(6, stockDisponible).coerceAtLeast(1)

    LaunchedEffect(stockDisponible) {
        if (stockDisponible > 0 && cantidad > stockDisponible) {
            cantidad = stockDisponible
        }
    }

    val precio = platoActual.precio
    val total = precio * cantidad

    Scaffold(
        bottomBar = { BarraNavegacion(navController) },
        topBar = { BarraSuperiorPedido() }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .imePadding()
                .padding(horizontal = 16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Spacer(Modifier.height(4.dp))

            // Resumen del menú elegido
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Superficie)
            ) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("Tu menú", style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f))
                        Text(
                            if (stockDisponible > 0) "Disponibles: $stockDisponible" else "Agotado",
                            color = if (stockDisponible > 0) Dorado else MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Text(
                        sel.plato,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = Dorado
                    )
                    Text("Agregados: " + (if (sel.agregados.isEmpty()) "—" else sel.agregados.joinToString(", ")))
                    Text("Ensalada: " + (sel.ensalada ?: "—"))
                }
            }

            TituloSeccion("Hora de retiro")
            OutlinedButton(
                onClick = {
                    android.app.TimePickerDialog(
                        context,
                        { _, h, m ->
                            if (horaEnRango(h, m)) {
                                hora = "%02d:%02d".format(h, m)
                                error = ""
                            } else {
                                hora = ""
                                error = "La hora de retiro debe estar entre 12:00 y 16:00 hrs"
                            }
                        },
                        13, 0, true
                    ).show()
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.5.dp, Dorado)
            ) {
                Text(
                    if (hora.isEmpty()) "Elegir hora de retiro"
                    else "Hora estimada de retiro: $hora",
                    color = Dorado,
                    fontWeight = FontWeight.Bold
                )
            }
            Text(
                "Horario de retiro: 12:00 a 16:00 hrs",
                style = MaterialTheme.typography.bodySmall
            )

            TituloSeccion("Notas")
            OutlinedTextField(
                value = notas,
                onValueChange = { notas = it },
                label = { Text("Notas o restricciones alimentarias (alergias, sin sal, etc.)") },
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            )

            TituloSeccion("Cantidad de menús")
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Superficie)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Button(
                        onClick = { if (cantidad > 1) cantidad-- },
                        enabled = cantidad > 1,
                        shape = CircleShape,
                        modifier = Modifier.size(40.dp),
                        contentPadding = PaddingValues(0.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Dorado, contentColor = Negro)
                    ) { Text("−", fontSize = 20.sp, fontWeight = FontWeight.Bold) }

                    Text(
                        "$cantidad",
                        style = MaterialTheme.typography.titleLarge,
                        modifier = Modifier.padding(horizontal = 20.dp)
                    )

                    Button(
                        onClick = { if (cantidad < maximoPedible) cantidad++ },
                        enabled = cantidad < maximoPedible && stockDisponible > 0,
                        shape = CircleShape,
                        modifier = Modifier.size(40.dp),
                        contentPadding = PaddingValues(0.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Dorado, contentColor = Negro)
                    ) { Text("+", fontSize = 20.sp, fontWeight = FontWeight.Bold) }

                    Spacer(Modifier.weight(1f))

                    if (cantidad >= 3) {
                        Text(
                            "Pedido empresa",
                            color = Negro,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier
                                .background(Dorado, RoundedCornerShape(20.dp))
                                .padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    } else if (stockDisponible in 1..5) {
                        Text(
                            "Máx. $stockDisponible",
                            color = Dorado,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            TituloSeccion("Método de pago")
            listOf(
                "Efectivo al retirar",
                "Transferencia bancaria",
                "Mercado Pago (Tarjeta / Webpay)"
            ).forEach { opcion ->
                TarjetaOpcion(
                    titulo = opcion,
                    seleccionado = pago == opcion,
                    onClick = { pago = opcion }
                )
            }

            if (pago == "Mercado Pago (Tarjeta / Webpay)") {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Superficie)
                ) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            "Pago online seguro",
                            color = Dorado,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            "Al confirmar el pedido se abrirá la pasarela de Mercado Pago para pagar con débito, crédito o saldo en cuenta.",
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            }

            if (pago == "Transferencia bancaria") {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Superficie)
                ) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            "Datos para la transferencia",
                            color = Dorado,
                            fontWeight = FontWeight.Bold
                        )
                        Text("Banco Estado · Cuenta Vista")
                        FilaCopiable("N° de cuenta", "000123456789")
                        FilaCopiable("Nombre", "La Casa JoJo SpA")
                        FilaCopiable("Correo", "pagos@lacasajojo.cl")
                        FilaCopiable(
                            etiqueta = "Monto a transferir",
                            mostrado = "$" + "%,d".format(total).replace(",", "."),
                            valor = total.toString()
                        )
                        OutlinedButton(
                            onClick = {
                                copiarAlPortapapeles(
                                    context,
                                    "Datos de transferencia",
                                    "Banco Estado · Cuenta Vista\n" +
                                            "N° 000123456789\n" +
                                            "La Casa JoJo SpA\n" +
                                            "pagos@lacasajojo.cl\n" +
                                            "Monto: $total"
                                )
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) { Text("Copiar todos los datos", color = Dorado) }
                        Text("(datos de ejemplo)", style = MaterialTheme.typography.bodySmall)
                    }
                }
            }

            // Total
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, Dorado),
                colors = CardDefaults.cardColors(containerColor = Dorado.copy(alpha = 0.15f))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "Total",
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        "\$" + "%,d".format(total).replace(",", "."),
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = Dorado
                    )
                }
            }

            if (error.isNotEmpty()) Text(error, color = MaterialTheme.colorScheme.error)

            Button(
                onClick = {
                    val ahora = Calendar.getInstance()
                    val minutosAhora = ahora.get(Calendar.HOUR_OF_DAY) * 60 + ahora.get(Calendar.MINUTE)
                    val partes = hora.split(":").mapNotNull { it.toIntOrNull() }
                    val h = partes.getOrNull(0) ?: -1
                    val m = partes.getOrNull(1) ?: 0

                    when {
                        stockDisponible <= 0 ->
                            error = "Lo sentimos, este plato se acaba de agotar"

                        cantidad > stockDisponible ->
                            error = "Solo quedan $stockDisponible porciones disponibles"

                        hora.isEmpty() ->
                            error = "Elige la hora de retiro"

                        !horaEnRango(h, m) ->
                            error = "La hora de retiro debe estar entre 12:00 y 16:00 hrs"

                        VALIDAR_HORARIO && minutosAhora >= 12 * 60 ->
                            error = "Lo sentimos, el horario límite para pedidos es hasta las 12:00 hrs"

                        VALIDAR_HORARIO && minutos(h, m) < minutosAhora ->
                            error = "La hora de retiro ya pasó"

                        else -> {
                            error = ""
                            val nombrePlato = sel.plato
                            val idPedido = appState.confirmarPedido(cantidad, hora, notas.trim(), pago)

                            if (pago == "Mercado Pago (Tarjeta / Webpay)" && idPedido != null) {
                                procesandoPago = true
                                scope.launch {
                                    try {
                                        val pref = MercadoPagoClient.api.crearPreferencia(
                                            bearerToken = MercadoPagoClient.ACCESS_TOKEN,
                                            request = MpPreferenceRequest(
                                                items = listOf(
                                                    MpItem(
                                                        title = "Casa JOJO - $nombrePlato",
                                                        quantity = cantidad,
                                                        unit_price = precio
                                                    )
                                                ),
                                                external_reference = idPedido.toString(),
                                                payer = MpPayer(email = "test_user_3866767312@testuser.com")
                                            )
                                        )
                                        procesandoPago = false
                                        navController.navigate("seguimiento") { popUpTo("menu") }

                                        val customTabsIntent = CustomTabsIntent.Builder().build()
                                        customTabsIntent.intent.setPackage("com.android.chrome")
                                        try {
                                            customTabsIntent.launchUrl(context, Uri.parse(pref.sandbox_init_point))
                                        } catch (e: Exception) {
                                            CustomTabsIntent.Builder().build()
                                                .launchUrl(context, Uri.parse(pref.sandbox_init_point))
                                        }
                                    } catch (e: HttpException) {
                                        procesandoPago = false
                                        val detalle = e.response()?.errorBody()?.string() ?: "Sin detalle"
                                        Log.e("MP_ERROR", "Código ${e.code()}: $detalle")
                                        navController.navigate("seguimiento") { popUpTo("menu") }
                                        Toast.makeText(
                                            context,
                                            "MP ${e.code()}: $detalle",
                                            Toast.LENGTH_LONG
                                        ).show()
                                    } catch (e: Exception) {
                                        procesandoPago = false
                                        Log.e("MP_ERROR", "Error general: ${e.message}", e)
                                        navController.navigate("seguimiento") { popUpTo("menu") }
                                        Toast.makeText(
                                            context,
                                            "Error: ${e.message}",
                                            Toast.LENGTH_LONG
                                        ).show()
                                    }
                                }
                            } else {
                                navController.navigate("seguimiento") { popUpTo("menu") }
                            }
                        }
                    }
                },
                enabled = stockDisponible > 0 && !procesandoPago,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Dorado, contentColor = Negro)
            ) {
                Text(
                    when {
                        procesandoPago -> "Conectando con Mercado Pago..."
                        stockDisponible > 0 -> "Confirmar Pedido"
                        else -> "Plato agotado"
                    },
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
            }
            Spacer(Modifier.height(16.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun BarraSuperiorPedido() {
    TopAppBar(
        title = { Text("Tu pedido", fontWeight = FontWeight.Bold) },
        actions = { LogoPequeno(Modifier.padding(end = 12.dp)) }
    )
}