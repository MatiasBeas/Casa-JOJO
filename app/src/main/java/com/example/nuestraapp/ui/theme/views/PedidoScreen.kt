package com.example.nuestraapp.ui.theme.views

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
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


private const val VALIDAR_HORARIO = false

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PedidoScreen(navController: NavController, appState: AppState) {
    val sel = appState.seleccion
    val context = LocalContext.current
    var cantidad by remember { mutableStateOf(1) }
    var hora by remember { mutableStateOf("13:00") }
    var notas by remember { mutableStateOf("") }
    var pago by remember { mutableStateOf("Efectivo al retirar") }
    var error by remember { mutableStateOf("") }

    if (sel == null) {
        Scaffold(
            topBar = { BarraSuperiorPedido() },
            bottomBar = { BarraNavegacion(navController) }
        ) { p ->
            Column(
                modifier = Modifier.fillMaxSize().padding(p).padding(16.dp),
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
                        { _, h, m -> hora = "%02d:%02d".format(h, m) },
                        13, 0, true
                    ).show()
                },
                modifier = Modifier.fillMaxWidth()
            ) { Text("Hora estimada de retiro: $hora") }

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
                    val horaActual = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
                    if (VALIDAR_HORARIO && horaActual >= 12) {
                        error = "Lo sentimos, el horario límite para pedidos es hasta las 12:00 hrs"
                    } else {
                        appState.confirmarPedido(cantidad, hora, notas.trim(), pago)
                        navController.navigate("seguimiento") { popUpTo("menu") }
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