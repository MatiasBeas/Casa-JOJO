package com.example.nuestraapp.ui.theme.views

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.nuestraapp.data.AppState
import com.example.nuestraapp.data.Seleccion
import com.example.nuestraapp.utils.correoValido

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MenuScreen(navController: NavController, appState: AppState) {
    var platoElegido by remember { mutableStateOf<String?>(null) }
    val agregadosElegidos = remember { mutableStateListOf<String>() }
    var ensalada by remember { mutableStateOf<String?>(null) }
    var mensaje by remember { mutableStateOf("") }
    var esError by remember { mutableStateOf(false) }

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
                Text(
                    "Hola, ${appState.usuarioActual?.nombre ?: ""}",
                    style = MaterialTheme.typography.headlineMedium
                )
                Text("Menú del día", color = MaterialTheme.colorScheme.primary)
            }

            // Platos agrupados por precio
            listOf(4600, 4800).forEach { precio ->
                item {
                    Spacer(Modifier.height(8.dp))
                    Text(
                        if (precio == 4600) "\$4.600" else "\$4.800",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                items(appState.platos.filter { it.precio == precio }) { plato ->
                    val elegido = platoElegido == plato.nombre
                    Card(
                        onClick = { platoElegido = plato.nombre },
                        enabled = !plato.agotado,
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(
                            containerColor = if (elegido)
                                MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)
                            else MaterialTheme.colorScheme.surface
                        )
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp).fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(selected = elegido, onClick = null)
                            Spacer(Modifier.width(12.dp))
                            Text(plato.nombre, modifier = Modifier.weight(1f))
                            if (plato.agotado) {
                                Text("Agotado", color = MaterialTheme.colorScheme.error)
                            }
                        }
                    }
                }
            }

            // Agregados (1 o 2)
            item {
                Spacer(Modifier.height(8.dp))
                Text(
                    "Agregados de hoy (elige 1 ó 2)",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            items(appState.agregados) { agregado ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            if (agregadosElegidos.contains(agregado)) {
                                agregadosElegidos.remove(agregado)
                            } else if (agregadosElegidos.size < 2) {
                                agregadosElegidos.add(agregado)
                            } else {
                                esError = true
                                mensaje = "Máximo 2 agregados"
                            }
                        },
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Checkbox(checked = agregadosElegidos.contains(agregado), onCheckedChange = null)
                    Spacer(Modifier.width(12.dp))
                    Text(agregado)
                }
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
                Row(
                    modifier = Modifier.fillMaxWidth().clickable { ensalada = opcion },
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    RadioButton(selected = ensalada == opcion, onClick = null)
                    Spacer(Modifier.width(12.dp))
                    Text(opcion)
                }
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
                        val plato = platoElegido
                        if (plato == null) {
                            esError = true
                            mensaje = "Elige un plato de fondo"
                        } else {
                            appState.seleccion = Seleccion(plato, agregadosElegidos.toList(), ensalada)
                            navController.navigate("pedido")
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                ) { Text("Continuar con el pedido") }

                TextButton(onClick = {
                    appState.logOut()
                    navController.navigate("login") { popUpTo("menu") { inclusive = true } }
                }) { Text("Cerrar sesión") }
                Spacer(Modifier.height(16.dp))
            }
        }
    }


}