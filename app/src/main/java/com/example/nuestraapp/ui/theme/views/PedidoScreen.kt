package com.example.nuestraapp.ui.theme.views

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.nuestraapp.data.AppState
import java.util.Calendar
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.foundation.layout.imePadding


private const val VALIDAR_HORARIO = false
// Horario de retiro permitido (el local atiende de 9:00 a 16:00)
private const val RETIRO_DESDE = 12 * 60   // 12:00
private const val RETIRO_HASTA = 16 * 60   // 16:00

private fun minutos(h: Int, m: Int) = h * 60 + m
private fun horaEnRango(h: Int, m: Int) = minutos(h, m) in RETIRO_DESDE..RETIRO_HASTA

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PedidoScreen(navController: NavController, appState: AppState) {
    val sel = appState.seleccion
    val context = LocalContext.current
    var cantidad by remember { mutableStateOf(1) }
    var hora by remember { mutableStateOf("") }
    var notas by remember { mutableStateOf("") }
    var pago by remember { mutableStateOf("Efectivo al retirar") }
    var error by remember { mutableStateOf("") }

    if (sel == null) {
        Scaffold(
            topBar = { BarraSuperiorPedido() },
            bottomBar = { BarraNavegacion(navController) }
        ) { p ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(p)
                    .imePadding()
                    .padding(horizontal = 16.dp)
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    "Primero elige tu menú",
                    style = MaterialTheme.typography.titleMedium,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(16.dp))
                Button(onClick = { navController.popBackStack("menu", inclusive = false) }) {
                    Text("Ir al menú")
                }
            }
        }
        return
    }

    val precio = appState.platos.first { it.nombre == sel.plato }.precio
    val total = precio * cantidad

    Scaffold(
        bottomBar = { BarraNavegacion(navController) },
        topBar = { BarraSuperiorPedido() }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(sel.plato, style = MaterialTheme.typography.titleMedium)
                    Text("Agregados: " + (if (sel.agregados.isEmpty()) "—" else sel.agregados.joinToString(", ")))
                    Text("Ensalada: " + (sel.ensalada ?: "—"))
                }
            }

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
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    if (hora.isEmpty()) "Elegir hora de retiro"
                    else "Hora estimada de retiro: $hora"
                )
            }

            Text(
                "Horario de retiro: 12:00 a 16:00 hrs",
                style = MaterialTheme.typography.bodySmall
            )

            OutlinedTextField(
                value = notas,
                onValueChange = { notas = it },
                label = { Text("Notas o restricciones alimentarias (alergias, sin sal, etc.)") },
                modifier = Modifier.fillMaxWidth()
            )

            Text("Cantidad de menús", color = MaterialTheme.colorScheme.primary)
            Row(verticalAlignment = Alignment.CenterVertically) {
                Button(onClick = { if (cantidad > 1) cantidad-- }) { Text("-") }
                Text("  $cantidad  ", style = MaterialTheme.typography.titleLarge)
                Button(onClick = { if (cantidad < 6) cantidad++ }) { Text("+") }
                if (cantidad >= 3) Text("   Pedido empresa", color = MaterialTheme.colorScheme.primary)
            }

            Text("Método de pago", color = MaterialTheme.colorScheme.primary)
            listOf("Efectivo al retirar", "Transferencia bancaria").forEach { opcion ->
                Row(
                    Modifier.fillMaxWidth().clickable { pago = opcion },
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    RadioButton(selected = pago == opcion, onClick = null)
                    Spacer(Modifier.width(12.dp))
                    Text(opcion)
                }
            }
            if (pago == "Transferencia bancaria") {
                Card(Modifier.fillMaxWidth()) {
                    Text(
                        "Datos de ejemplo:\nBanco Estado · Cuenta Vista\nN° 000123456789\nLa Casa JoJo SpA\npagos@lacasajojo.cl",
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }

            Text(
                "Total: \$" + "%,d".format(total).replace(",", "."),
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.primary
            )

            if (error.isNotEmpty()) Text(error, color = MaterialTheme.colorScheme.error)

            Button(
                onClick = {
                    val ahora = Calendar.getInstance()
                    val minutosAhora = ahora.get(Calendar.HOUR_OF_DAY) * 60 + ahora.get(Calendar.MINUTE)
                    val partes = hora.split(":").mapNotNull { it.toIntOrNull() }
                    val h = partes.getOrNull(0) ?: -1
                    val m = partes.getOrNull(1) ?: 0

                    when {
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
                            appState.confirmarPedido(cantidad, hora, notas.trim(), pago)
                            navController.navigate("seguimiento") { popUpTo("menu") }
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) { Text("Confirmar Pedido") }
            Spacer(Modifier.height(16.dp))
        }
    }
}
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun BarraSuperiorPedido() {
    TopAppBar(
        title = { Text("Tu pedido") },
        actions = { LogoPequeno(Modifier.padding(end = 12.dp)) }
    )
}