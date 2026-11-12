package com.example.nuestraapp.ui.theme.views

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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.nuestraapp.data.AppState
import com.example.nuestraapp.ui.theme.theme.Dorado
import com.example.nuestraapp.ui.theme.theme.Negro
import com.example.nuestraapp.ui.theme.theme.Superficie

private fun dineroMenu(n: Int) = "\$" + "%,d".format(n).replace(",", ".")

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MenuScreen(navController: NavController, appState: AppState) {
    val platoElegido = appState.platoElegido
    val agregadosElegidos = appState.agregadosElegidos
    val ensalada = appState.ensaladaElegida
    var mensaje by remember { mutableStateOf("") }
    var esError by remember { mutableStateOf(false) }

    // Precios únicos dinámicos ordenados de menor a mayor
    val preciosDisponibles = appState.platos.map { it.precio }.distinct().sorted()

    Scaffold(
        bottomBar = { BarraNavegacion(navController) }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            item {
                Spacer(Modifier.height(16.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            "Hola, ${appState.usuarioActual?.nombre ?: ""}",
                            style = MaterialTheme.typography.headlineMedium
                        )
                        Text(
                            "Tu local de comida de confianza",
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    LogoPequeno()
                }
                Spacer(Modifier.height(4.dp))
                Text("Menú del día", style = MaterialTheme.typography.titleMedium)
            }

            // Platos agrupados dinámicamente por cada precio existente en el menú
            preciosDisponibles.forEach { precio ->
                val precioTexto = dineroMenu(precio)
                item {
                    Spacer(Modifier.height(12.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            precioTexto,
                            color = Negro,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier
                                .background(Dorado, RoundedCornerShape(20.dp))
                                .padding(horizontal = 14.dp, vertical = 4.dp)
                        )
                        Spacer(Modifier.width(10.dp))
                        Text(
                            "Escoge tu menú de $precioTexto",
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
                items(
                    items = appState.platos.filter { it.precio == precio },
                    key = { it.nombre }
                ) { plato ->
                    TarjetaOpcion(
                        titulo = plato.nombre,
                        seleccionado = platoElegido == plato.nombre,
                        agotado = plato.agotado,
                        stock = plato.stock,
                        onClick = { appState.platoElegido = plato.nombre }
                    )
                }
            }

            // Agregados (1 o 2)
            item {
                Spacer(Modifier.height(8.dp))
                Text(
                    "Agregados",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    "Elige los agregados de hoy (1 ó 2)",
                    style = MaterialTheme.typography.bodyMedium
                )
            }
            items(
                items = appState.agregados,
                key = { it.nombre }
            ) { agregado ->
                TarjetaOpcion(
                    titulo = agregado.nombre,
                    seleccionado = agregadosElegidos.contains(agregado.nombre),
                    agotado = !agregado.disponible,
                    esCheck = true,
                    onClick = {
                        if (agregadosElegidos.contains(agregado.nombre)) {
                            agregadosElegidos.remove(agregado.nombre)
                        } else if (agregadosElegidos.size < 2) {
                            agregadosElegidos.add(agregado.nombre)
                        } else {
                            esError = true
                            mensaje = "Máximo 2 agregados"
                        }
                    }
                )
            }

            // Ensalada
            item {
                Spacer(Modifier.height(8.dp))
                Text(
                    "Ensalada",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            items(appState.ensaladas) { opcion ->
                TarjetaOpcion(
                    titulo = opcion,
                    seleccionado = ensalada == opcion,
                    onClick = { appState.ensaladaElegida = opcion }
                )
            }

            // Botones
            item {
                Spacer(Modifier.height(8.dp))
                if (mensaje.isNotEmpty()) {
                    Text(
                        mensaje,
                        color = if (esError) MaterialTheme.colorScheme.error
                        else MaterialTheme.colorScheme.primary
                    )
                    Spacer(Modifier.height(8.dp))
                }
                Button(
                    onClick = {
                        if (platoElegido == null) {
                            esError = true
                            mensaje = "Elige un plato de fondo"
                        } else {
                            navController.navigate("pedido")
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Dorado,
                        contentColor = Negro
                    )
                ) {
                    Text("Continuar con el pedido", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                }
                Spacer(Modifier.height(16.dp))
            }
        }
    }
}

@Composable
fun TarjetaOpcion(
    titulo: String,
    seleccionado: Boolean,
    onClick: () -> Unit,
    agotado: Boolean = false,
    stock: Int? = null,
    esCheck: Boolean = false
) {
    Card(
        onClick = onClick,
        enabled = !agotado,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.5.dp, if (seleccionado) Dorado else Color.Transparent),
        colors = CardDefaults.cardColors(
            containerColor = if (seleccionado) Dorado.copy(alpha = 0.15f) else Superficie,
            disabledContainerColor = Superficie.copy(alpha = 0.5f)
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (esCheck) {
                Checkbox(
                    checked = seleccionado,
                    onCheckedChange = null,
                    colors = CheckboxDefaults.colors(checkedColor = Dorado, checkmarkColor = Negro)
                )
            } else {
                RadioButton(
                    selected = seleccionado,
                    onClick = null,
                    colors = RadioButtonDefaults.colors(selectedColor = Dorado)
                )
            }
            Spacer(Modifier.width(12.dp))
            Text(titulo, modifier = Modifier.weight(1f), fontWeight = FontWeight.Medium)

            if (agotado) {
                Text(
                    "Agotado",
                    color = Color.White,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier
                        .background(MaterialTheme.colorScheme.error, RoundedCornerShape(8.dp))
                        .padding(horizontal = 8.dp, vertical = 2.dp)
                )
            } else if (stock != null) {
                val pocasUnidades = stock <= 3
                Text(
                    text = if (pocasUnidades) "¡Quedan $stock!" else "Quedan $stock",
                    color = if (pocasUnidades) Dorado else Color(0xFF22C55E),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier
                        .background(
                            if (pocasUnidades) Dorado.copy(alpha = 0.18f)
                            else Color(0xFF22C55E).copy(alpha = 0.15f),
                            RoundedCornerShape(8.dp)
                        )
                        .padding(horizontal = 8.dp, vertical = 2.dp)
                )
            }
        }
    }
}