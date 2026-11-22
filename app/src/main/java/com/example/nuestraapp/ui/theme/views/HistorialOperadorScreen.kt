package com.example.nuestraapp.ui.theme.views

import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Share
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
import androidx.core.content.FileProvider
import androidx.navigation.NavController
import com.example.nuestraapp.data.AppState
import com.example.nuestraapp.data.Pedido
import com.example.nuestraapp.data.fechaChileOffset
import com.example.nuestraapp.ui.theme.theme.Dorado
import com.example.nuestraapp.ui.theme.theme.Negro
import com.example.nuestraapp.ui.theme.theme.Superficie
import com.example.nuestraapp.ui.theme.theme.TextoClaro
import java.io.File

private val VerdeCierre = Color(0xFF22C55E)

private fun dineroCierre(n: Int) = "\$" + "%,d".format(n).replace(",", ".")

private fun guardarCsvEnDescargas(context: Context, nombreArchivo: String, contenidoCsv: String): Boolean {
    return try {
        val bytes = ("\uFEFF$contenidoCsv").toByteArray(Charsets.UTF_8)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val valores = ContentValues().apply {
                put(MediaStore.Downloads.DISPLAY_NAME, nombreArchivo)
                put(MediaStore.Downloads.MIME_TYPE, "text/csv")
                put(MediaStore.Downloads.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS)
                put(MediaStore.Downloads.IS_PENDING, 1)
            }
            val resolver = context.contentResolver
            val uri = resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, valores)
                ?: return false

            resolver.openOutputStream(uri)?.use { out ->
                out.write(bytes)
            }

            valores.clear()
            valores.put(MediaStore.Downloads.IS_PENDING, 0)
            resolver.update(uri, valores, null, null)
            true
        } else {
            @Suppress("DEPRECATION")
            val carpetaDescargas = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)
            if (!carpetaDescargas.exists()) carpetaDescargas.mkdirs()
            val archivo = File(carpetaDescargas, nombreArchivo)
            archivo.writeBytes(bytes)
            true
        }
    } catch (e: Exception) {
        false
    }
}

@Composable
fun HistorialOperadorScreen(navController: NavController, appState: AppState) {
    val context = LocalContext.current

    // 0 = Hoy (se reinicia solo a las 00:00 hrs al cambiar de día), 1 = Ayer
    var diaSeleccionado by remember { mutableIntStateOf(0) }
    val fechaHoy = fechaChileOffset(0)
    val fechaAyer = fechaChileOffset(-1)
    val fechaActiva = if (diaSeleccionado == 0) fechaHoy else fechaAyer

    val ventasDia = appState.pedidos
        .filter {
            it.fecha == fechaActiva &&
                    (it.estado == "Entregado" || it.estado == "Archivado")
        }
        .sortedBy { it.hora }

    val totalRecaudado = ventasDia.sumOf { it.total }
    val totalPorciones = ventasDia.sumOf { it.cantidad }
    val totalMercadoPago = ventasDia
        .filter { it.pago.contains("Mercado Pago", ignoreCase = true) }
        .sumOf { it.total }
    val totalEfectivo = totalRecaudado - totalMercadoPago

    val ventasPorPlato = ventasDia
        .groupBy { it.plato }
        .map { (plato, lista) ->
            Triple(plato, lista.sumOf { it.cantidad }, lista.sumOf { it.total })
        }
        .sortedByDescending { it.second }

    fun generarContenidoCsv(): String = buildString {
        appendLine("ID;Fecha;Hora Retiro;Cliente;Plato;Cantidad;Detalle;Medio Pago;Total")
        ventasDia.forEach { p ->
            val detalleLimpio = p.detalle.replace(";", ",")
            appendLine("${p.id};${p.fecha};${p.hora};${p.cliente};${p.plato};${p.cantidad};$detalleLimpio;${p.pago};${p.total}")
        }
        appendLine()
        appendLine("RESUMEN DEL DIA ($fechaActiva);;;;;;;;")
        appendLine("Total Pedidos;${ventasDia.size};;;;;;;")
        appendLine("Total Porciones;$totalPorciones;;;;;;;")
        appendLine("Total Mercado Pago;$totalMercadoPago;;;;;;;")
        appendLine("Total Efectivo/Local;$totalEfectivo;;;;;;;")
        appendLine("TOTAL RECAUDADO;$totalRecaudado;;;;;;;")
    }

    Scaffold(containerColor = Negro) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Spacer(Modifier.height(14.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Volver a cocina",
                            tint = Dorado
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Cierre del día", style = MaterialTheme.typography.headlineMedium)
                        Text("Jornada $fechaActiva · Reset 00:00 hrs", color = Dorado, fontSize = 13.sp)
                    }
                    LogoPequeno()
                }
            }

            // Selector Hoy / Ayer
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val opciones = listOf("Hoy ($fechaHoy)", "Ayer ($fechaAyer)")
                    opciones.forEachIndexed { index, etiqueta ->
                        val activo = diaSeleccionado == index
                        Button(
                            onClick = { diaSeleccionado = index },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (activo) Dorado else Superficie,
                                contentColor = if (activo) Negro else TextoClaro
                            )
                        ) {
                            Text(etiqueta, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        }
                    }
                }
            }

            // Tarjeta principal de recaudación
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = Superficie)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            "TOTAL RECAUDADO",
                            style = MaterialTheme.typography.labelMedium,
                            color = TextoClaro.copy(alpha = 0.7f),
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            dineroCierre(totalRecaudado),
                            fontSize = 34.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = VerdeCierre
                        )
                        Text(
                            "${ventasDia.size} pedidos cerrados · $totalPorciones porciones vendidas",
                            style = MaterialTheme.typography.bodySmall,
                            color = Dorado
                        )

                        Spacer(Modifier.height(8.dp))
                        HorizontalDivider(color = TextoClaro.copy(alpha = 0.12f))
                        Spacer(Modifier.height(6.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("Mercado Pago", style = MaterialTheme.typography.bodySmall)
                                Text(
                                    dineroCierre(totalMercadoPago),
                                    fontWeight = FontWeight.Bold,
                                    color = TextoClaro,
                                    fontSize = 15.sp
                                )
                            }
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("Efectivo / Local", style = MaterialTheme.typography.bodySmall)
                                Text(
                                    dineroCierre(totalEfectivo),
                                    fontWeight = FontWeight.Bold,
                                    color = TextoClaro,
                                    fontSize = 15.sp
                                )
                            }
                        }
                    }
                }
            }

            // Botón 1: Guardar directo en carpeta Descargas del dispositivo
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = {
                            if (ventasDia.isEmpty()) {
                                Toast.makeText(
                                    context,
                                    "No hay ventas entregadas en esta fecha para descargar",
                                    Toast.LENGTH_SHORT
                                ).show()
                                return@Button
                            }

                            appState.sincronizarResumenCierreDiario(fechaActiva)
                            val nombreArchivo = "cierre_casajojo_$fechaActiva.csv"
                            val guardado = guardarCsvEnDescargas(context, nombreArchivo, generarContenidoCsv())

                            if (guardado) {
                                Toast.makeText(
                                    context,
                                    "Guardado en Descargas: $nombreArchivo",
                                    Toast.LENGTH_LONG
                                ).show()
                            } else {
                                Toast.makeText(
                                    context,
                                    "No se pudo guardar en Descargas. Usa la opción de compartir.",
                                    Toast.LENGTH_LONG
                                ).show()
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Dorado,
                            contentColor = Negro
                        )
                    ) {
                        Text(
                            "Descargar en Descargas (.CSV)",
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp
                        )
                    }

                    // Botón 2: Compartir por WhatsApp / Correo / Drive
                    OutlinedButton(
                        onClick = {
                            if (ventasDia.isEmpty()) {
                                Toast.makeText(
                                    context,
                                    "No hay ventas entregadas en esta fecha para compartir",
                                    Toast.LENGTH_SHORT
                                ).show()
                                return@OutlinedButton
                            }

                            appState.sincronizarResumenCierreDiario(fechaActiva)
                            val csv = generarContenidoCsv()

                            try {
                                val carpeta = File(context.cacheDir, "cierres").apply { mkdirs() }
                                val archivo = File(carpeta, "cierre_casajojo_$fechaActiva.csv")
                                archivo.writeText("\uFEFF$csv", Charsets.UTF_8)

                                val uri = FileProvider.getUriForFile(
                                    context,
                                    "${context.packageName}.fileprovider",
                                    archivo
                                )

                                val resumenTexto = buildString {
                                    appendLine("📊 *CIERRE DIARIO - LA CASA JOJO ($fechaActiva)*")
                                    appendLine("• Pedidos entregados: ${ventasDia.size}")
                                    appendLine("• Porciones vendidas: $totalPorciones")
                                    appendLine("• Mercado Pago: ${dineroCierre(totalMercadoPago)}")
                                    appendLine("• Efectivo / Local: ${dineroCierre(totalEfectivo)}")
                                    appendLine("• *TOTAL RECAUDADO: ${dineroCierre(totalRecaudado)}*")
                                }

                                val sendIntent = Intent(Intent.ACTION_SEND).apply {
                                    type = "text/csv"
                                    putExtra(Intent.EXTRA_STREAM, uri)
                                    putExtra(Intent.EXTRA_SUBJECT, "Cierre diario La Casa JoJo - $fechaActiva")
                                    putExtra(Intent.EXTRA_TEXT, resumenTexto)
                                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                                }
                                context.startActivity(
                                    Intent.createChooser(sendIntent, "Compartir cierre para Excel")
                                )
                            } catch (e: Exception) {
                                Toast.makeText(
                                    context,
                                    "Error al compartir: ${e.message}",
                                    Toast.LENGTH_LONG
                                ).show()
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp),
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.2.dp, Dorado),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = Superficie,
                            contentColor = Dorado
                        )
                    ) {
                        Icon(
                            Icons.Default.Share,
                            contentDescription = "Compartir cierre",
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text("Compartir por WhatsApp / Correo", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    }
                }
            }

            // Desglose por plato
            if (ventasPorPlato.isNotEmpty()) {
                item {
                    Text(
                        "Ventas por plato",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = Dorado
                    )
                }
                items(ventasPorPlato) { (plato, cantidad, subtotal) ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = Superficie)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                "${cantidad}×",
                                fontWeight = FontWeight.ExtraBold,
                                color = Dorado,
                                fontSize = 16.sp,
                                modifier = Modifier.width(38.dp)
                            )
                            Text(
                                plato,
                                fontWeight = FontWeight.Medium,
                                modifier = Modifier.weight(1f)
                            )
                            Text(
                                dineroCierre(subtotal),
                                fontWeight = FontWeight.Bold,
                                color = VerdeCierre
                            )
                        }
                    }
                }
            }

            // Listado de pedidos entregados del día
            item {
                Spacer(Modifier.height(4.dp))
                Text(
                    "Detalle de pedidos entregados (${ventasDia.size})",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = Dorado
                )
            }

            if (ventasDia.isEmpty()) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 32.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            "No hay pedidos entregados el $fechaActiva",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextoClaro.copy(alpha = 0.7f),
                            textAlign = TextAlign.Center
                        )
                    }
                }
            } else {
                items(ventasDia, key = { it.id }) { pedido ->
                    TarjetaVentaCerrada(pedido)
                }
            }

            item { Spacer(Modifier.height(20.dp)) }
        }
    }
}

@Composable
private fun TarjetaVentaCerrada(pedido: Pedido) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = Superficie)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    "#${pedido.id} · ${pedido.hora} · ${pedido.cliente}",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextoClaro.copy(alpha = 0.75f),
                    modifier = Modifier.weight(1f)
                )
                Text(
                    dineroCierre(pedido.total),
                    fontWeight = FontWeight.Bold,
                    color = VerdeCierre,
                    fontSize = 15.sp
                )
            }
            Text(
                "${pedido.cantidad}× ${pedido.plato}",
                fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.titleMedium
            )
            Text(
                "${pedido.detalle} · ${pedido.pago}",
                style = MaterialTheme.typography.bodySmall,
                color = Dorado
            )
        }
    }
}