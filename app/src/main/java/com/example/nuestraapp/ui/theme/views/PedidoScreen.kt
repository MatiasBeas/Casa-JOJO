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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.RestaurantMenu
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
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
import com.example.nuestraapp.ui.theme.theme.TextoClaro
import java.util.Calendar
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import retrofit2.HttpException

private const val RETIRO_DESDE = 12 * 60   // 12:00
private const val RETIRO_HASTA = 16 * 60   // 16:00

private val VerdeActivo = Color(0xFF22C55E)

private fun minutos(h: Int, m: Int) = h * 60 + m
private fun horaEnRango(h: Int, m: Int) = minutos(h, m) in RETIRO_DESDE..RETIRO_HASTA
private fun dineroPedido(n: Int) = "\$" + "%,d".format(n).replace(",", ".")

@Composable
private fun TituloSeccionPedido(texto: String, subtitulo: String? = null) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = texto,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = Dorado,
            modifier = Modifier.weight(1f)
        )
        if (subtitulo != null) {
            Text(
                text = subtitulo,
                fontSize = 12.sp,
                color = TextoClaro.copy(alpha = 0.6f)
            )
        }
    }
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
            .clip(RoundedCornerShape(10.dp))
            .clickable {
                copiarAlPortapapeles(context, etiqueta, valor)
                copiado = true
            }
            .padding(vertical = 7.dp, horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(Modifier.weight(1f)) {
            Text(
                etiqueta,
                style = MaterialTheme.typography.bodySmall,
                color = TextoClaro.copy(alpha = 0.65f)
            )
            Text(
                mostrado,
                fontWeight = FontWeight.Bold,
                color = TextoClaro,
                fontSize = 14.sp
            )
        }
        Surface(
            color = if (copiado) VerdeActivo.copy(alpha = 0.16f) else Dorado.copy(alpha = 0.14f),
            shape = RoundedCornerShape(8.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
            ) {
                Icon(
                    imageVector = if (copiado) Icons.Default.Check else Icons.Default.ContentCopy,
                    contentDescription = null,
                    tint = if (copiado) VerdeActivo else Dorado,
                    modifier = Modifier.size(13.dp)
                )
                Spacer(Modifier.width(4.dp))
                Text(
                    text = if (copiado) "Copiado" else "Copiar",
                    color = if (copiado) VerdeActivo else Dorado,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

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

    // Estado vacío si entra sin plato elegido
    if (sel == null || platoActual == null) {
        Scaffold(
            containerColor = Negro,
            bottomBar = { BarraNavegacion(navController) }
        ) { p ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(p)
                    .padding(horizontal = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Icon(
                    Icons.Default.RestaurantMenu,
                    contentDescription = null,
                    tint = Dorado,
                    modifier = Modifier.size(48.dp)
                )
                Spacer(Modifier.height(12.dp))
                Text(
                    "Primero arma tu menú",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    "Elige tu plato de fondo, agregados y ensalada para continuar con el retiro.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextoClaro.copy(alpha = 0.7f),
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(20.dp))
                Button(
                    onClick = { navController.popBackStack("menu", inclusive = false) },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.height(48.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Dorado, contentColor = Negro)
                ) {
                    Text("Volver al menú", fontWeight = FontWeight.ExtraBold)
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

    val horarioAbierto = remember {
        val ahora = Calendar.getInstance()
        val minutosAhora = ahora.get(Calendar.HOUR_OF_DAY) * 60 + ahora.get(Calendar.MINUTE)
        minutosAhora < RETIRO_HASTA
    }

    fun confirmarYProcesar() {
        val ahora = Calendar.getInstance()
        val minutosAhora = ahora.get(Calendar.HOUR_OF_DAY) * 60 + ahora.get(Calendar.MINUTE)
        val partes = hora.split(":").mapNotNull { it.toIntOrNull() }
        val h = partes.getOrNull(0) ?: -1
        val m = partes.getOrNull(1) ?: 0

        when {
            minutosAhora >= RETIRO_HASTA ->
                error = "El horario de recepción de pedidos es hasta las 16:00 hrs"

            stockDisponible <= 0 ->
                error = "Lo sentimos, este plato se acaba de agotar"

            cantidad > stockDisponible ->
                error = "Solo quedan $stockDisponible porciones disponibles"

            hora.isEmpty() ->
                error = "Por favor elige una hora de retiro"

            !horaEnRango(h, m) ->
                error = "La hora de retiro debe estar entre 12:00 y 16:00 hrs"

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
    }

    Scaffold(
        containerColor = Negro,
        bottomBar = {
            Column {
                // Barra fija inferior con Total y Botón Confirmar
                Surface(
                    color = Superficie,
                    shadowElevation = 12.dp,
                    border = BorderStroke(1.dp, Dorado.copy(alpha = 0.35f)),
                    shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Total a pagar ($cantidad ${if (cantidad == 1) "menú" else "menús"})",
                                fontSize = 11.sp,
                                color = TextoClaro.copy(alpha = 0.7f)
                            )
                            Text(
                                text = dineroPedido(total),
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.ExtraBold,
                                color = Dorado
                            )
                        }

                        Button(
                            onClick = { confirmarYProcesar() },
                            enabled = stockDisponible > 0 && !procesandoPago && horarioAbierto,
                            shape = RoundedCornerShape(14.dp),
                            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Dorado,
                                contentColor = Negro
                            )
                        ) {
                            if (procesandoPago) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(18.dp),
                                    color = Negro,
                                    strokeWidth = 2.dp
                                )
                                Spacer(Modifier.width(8.dp))
                                Text("Pagando...", fontWeight = FontWeight.Bold)
                            } else {
                                Text(
                                    text = when {
                                        !horarioAbierto -> "Cerrado (>16:00)"
                                        stockDisponible > 0 -> "Confirmar pedido"
                                        else -> "Agotado"
                                    },
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 15.sp
                                )
                            }
                        }
                    }
                }
                BarraNavegacion(navController)
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Spacer(Modifier.height(14.dp))

            // Encabezado unificado con botón de regreso
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = { navController.popBackStack() },
                    modifier = Modifier
                        .size(40.dp)
                        .background(Superficie, CircleShape)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Volver al menú",
                        tint = Dorado,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Tu pedido",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text(
                        text = "Revisa tu selección y elige hora de retiro",
                        fontSize = 12.sp,
                        color = Dorado
                    )
                }
                LogoPequeno()
            }

            if (!horarioAbierto) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.5f)),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.error.copy(alpha = 0.14f))
                ) {
                    Text(
                        text = "El local cierra recepción de pedidos a las 16:00 hrs. Vuelve mañana desde las 12:00 hrs.",
                        color = MaterialTheme.colorScheme.error,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(14.dp)
                    )
                }
            }

            // Tarjeta resumen estilo ticket
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                border = BorderStroke(1.dp, Dorado.copy(alpha = 0.35f)),
                colors = CardDefaults.cardColors(containerColor = Superficie)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "RESUMEN DEL MENÚ",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 0.8.sp,
                            color = TextoClaro.copy(alpha = 0.6f),
                            modifier = Modifier.weight(1f)
                        )
                        Surface(
                            color = if (stockDisponible > 0) VerdeActivo.copy(alpha = 0.14f)
                            else MaterialTheme.colorScheme.error.copy(alpha = 0.2f),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                text = if (stockDisponible > 0) "$stockDisponible disp." else "Agotado",
                                color = if (stockDisponible > 0) VerdeActivo else MaterialTheme.colorScheme.error,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = sel.plato,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.ExtraBold,
                            color = Dorado,
                            modifier = Modifier.weight(1f)
                        )
                        Text(
                            text = "${dineroPedido(precio)} c/u",
                            fontWeight = FontWeight.Bold,
                            color = TextoClaro,
                            fontSize = 14.sp
                        )
                    }

                    HorizontalDivider(color = TextoClaro.copy(alpha = 0.08f))

                    Row {
                        Text(
                            text = "Agregados: ",
                            fontSize = 13.sp,
                            color = TextoClaro.copy(alpha = 0.65f)
                        )
                        Text(
                            text = if (sel.agregados.isEmpty()) "Sin agregados" else sel.agregados.joinToString(", "),
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium,
                            color = TextoClaro
                        )
                    }

                    Row {
                        Text(
                            text = "Ensalada: ",
                            fontSize = 13.sp,
                            color = TextoClaro.copy(alpha = 0.65f)
                        )
                        Text(
                            text = sel.ensalada ?: "Sin ensalada",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium,
                            color = TextoClaro
                        )
                    }
                }
            }

            // Cantidad de menús
            TituloSeccionPedido(
                texto = "Cantidad",
                subtitulo = if (stockDisponible in 1..5) "Máx. $stockDisponible hoy" else "Hasta 6 por pedido"
            )
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, TextoClaro.copy(alpha = 0.08f)),
                colors = CardDefaults.cardColors(containerColor = Superficie)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Button(
                        onClick = { if (cantidad > 1) cantidad-- },
                        enabled = cantidad > 1,
                        shape = CircleShape,
                        modifier = Modifier.size(38.dp),
                        contentPadding = PaddingValues(0.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Dorado, contentColor = Negro)
                    ) { Text("−", fontSize = 20.sp, fontWeight = FontWeight.Bold) }

                    Text(
                        text = "$cantidad",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.ExtraBold,
                        modifier = Modifier.padding(horizontal = 22.dp)
                    )

                    Button(
                        onClick = { if (cantidad < maximoPedible) cantidad++ },
                        enabled = cantidad < maximoPedible && stockDisponible > 0,
                        shape = CircleShape,
                        modifier = Modifier.size(38.dp),
                        contentPadding = PaddingValues(0.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Dorado, contentColor = Negro)
                    ) { Text("+", fontSize = 20.sp, fontWeight = FontWeight.Bold) }

                    Spacer(Modifier.weight(1f))

                    if (cantidad >= 3) {
                        Surface(
                            color = Dorado.copy(alpha = 0.18f),
                            shape = RoundedCornerShape(20.dp),
                            border = BorderStroke(1.dp, Dorado.copy(alpha = 0.5f))
                        ) {
                            Text(
                                text = "Pedido empresa",
                                color = Dorado,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    } else {
                        Text(
                            text = dineroPedido(total),
                            color = Dorado,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp
                        )
                    }
                }
            }

            // Hora de retiro con accesos rápidos + reloj completo
            TituloSeccionPedido(
                texto = "Hora de retiro",
                subtitulo = "12:00 a 16:00 hrs"
            )
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(
                    width = if (hora.isNotEmpty()) 1.5.dp else 1.dp,
                    color = if (hora.isNotEmpty()) Dorado else TextoClaro.copy(alpha = 0.08f)
                ),
                colors = CardDefaults.cardColors(containerColor = Superficie)
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // Chips rápidos de horarios punta
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf("12:30", "13:00", "13:30", "14:00").forEach { horaRapida ->
                            val seleccionada = hora == horaRapida
                            Surface(
                                onClick = {
                                    hora = horaRapida
                                    error = ""
                                },
                                shape = RoundedCornerShape(10.dp),
                                color = if (seleccionada) Dorado else Negro.copy(alpha = 0.5f),
                                border = BorderStroke(
                                    1.dp,
                                    if (seleccionada) Dorado else TextoClaro.copy(alpha = 0.12f)
                                ),
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(
                                    text = horaRapida,
                                    textAlign = TextAlign.Center,
                                    color = if (seleccionada) Negro else TextoClaro,
                                    fontWeight = if (seleccionada) FontWeight.ExtraBold else FontWeight.Medium,
                                    fontSize = 13.sp,
                                    modifier = Modifier.padding(vertical = 8.dp)
                                )
                            }
                        }
                    }

                    // Botón para abrir el reloj y elegir cualquier minuto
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
                            .height(46.dp),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, Dorado.copy(alpha = 0.5f)),
                        contentPadding = PaddingValues(horizontal = 12.dp)
                    ) {
                        Icon(
                            Icons.Default.AccessTime,
                            contentDescription = null,
                            tint = Dorado,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = if (hora.isEmpty()) "Elegir otra hora en el reloj"
                            else "Retiro: $hora hrs · Cambiar",
                            color = Dorado,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            // Notas opcionales
            TituloSeccionPedido(texto = "Notas para cocina", subtitulo = "Opcional")
            OutlinedTextField(
                value = notas,
                onValueChange = { notas = it },
                label = { Text("Alergias, sin sal, cubiertos, etc.") },
                leadingIcon = {
                    Icon(Icons.Default.EditNote, contentDescription = null, tint = Dorado)
                },
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            )

            // Método de pago
            TituloSeccionPedido(texto = "Método de pago")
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
                    border = BorderStroke(1.dp, Dorado.copy(alpha = 0.3f)),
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
                            style = MaterialTheme.typography.bodySmall,
                            color = TextoClaro.copy(alpha = 0.75f)
                        )
                    }
                }
            }

            if (pago == "Transferencia bancaria") {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, Dorado.copy(alpha = 0.3f)),
                    colors = CardDefaults.cardColors(containerColor = Superficie)
                ) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            "Datos para la transferencia",
                            color = Dorado,
                            fontWeight = FontWeight.Bold
                        )
                        FilaCopiable("Banco", "Banco Estado")
                        FilaCopiable("Tipo de cuenta", "Cuenta RUT")
                        FilaCopiable("Nombre", "Casa JOJO")
                        FilaCopiable("RUT", "12.345.678-9", "12345678-9")
                        FilaCopiable("Correo", "pagos@casajojo.cl")
                    }
                }
            }

            if (error.isNotEmpty()) {
                Text(
                    text = error,
                    color = MaterialTheme.colorScheme.error,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(horizontal = 4.dp)
                )
            }

            Spacer(Modifier.height(16.dp))
        }
    }
}