package com.example.nuestraapp.ui.theme.views

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.nuestraapp.data.AppState
import com.example.nuestraapp.ui.theme.theme.Dorado
import com.example.nuestraapp.ui.theme.theme.Negro
import com.example.nuestraapp.ui.theme.theme.Superficie

private enum class TipoItemMenu(val etiqueta: String) {
    MENU_4600("Menú $4.600"),
    MENU_4800("Menú $4.800"),
    OTRO_PRECIO("Menú otro precio"),
    AGREGADO("Agregado (acompañamiento)")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AgregarPlatoScreen(navController: NavController, appState: AppState) {
    var nombre by remember { mutableStateOf("") }
    var tipoSeleccionado by remember { mutableStateOf(TipoItemMenu.MENU_4600) }
    var dropdownAbierto by remember { mutableStateOf(false) }

    var precioCustomTexto by remember { mutableStateOf("") }
    var stockTexto by remember { mutableStateOf("10") }
    var error by remember { mutableStateOf<String?>(null) }

    val esAgregado = tipoSeleccionado == TipoItemMenu.AGREGADO
    val esOtroPrecio = tipoSeleccionado == TipoItemMenu.OTRO_PRECIO

    Scaffold(containerColor = Negro) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = { navController.popBackStack() }) {
                    Icon(
                        Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Volver",
                        tint = Dorado
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text("Agregar al menú", style = MaterialTheme.typography.headlineSmall)
                    Text("Se publicará en vivo para los clientes", color = Dorado, fontSize = 13.sp)
                }
            }

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Superficie)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    // 1. Nombre
                    OutlinedTextField(
                        value = nombre,
                        onValueChange = { nombre = it; error = null },
                        label = {
                            Text(
                                if (esAgregado) "Nombre del agregado (ej: Puré, Arroz)"
                                else "Nombre del plato (ej: Cazuela de vacuno)"
                            )
                        },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    // 2. ComboBox de categoría / precio
                    ExposedDropdownMenuBox(
                        expanded = dropdownAbierto,
                        onExpandedChange = { dropdownAbierto = !dropdownAbierto }
                    ) {
                        OutlinedTextField(
                            value = tipoSeleccionado.etiqueta,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Categoría en el menú") },
                            trailingIcon = {
                                ExposedDropdownMenuDefaults.TrailingIcon(expanded = dropdownAbierto)
                            },
                            modifier = Modifier
                                .menuAnchor()
                                .fillMaxWidth()
                        )

                        ExposedDropdownMenu(
                            expanded = dropdownAbierto,
                            onDismissRequest = { dropdownAbierto = false }
                        ) {
                            TipoItemMenu.entries.forEach { opcion ->
                                DropdownMenuItem(
                                    text = { Text(opcion.etiqueta) },
                                    onClick = {
                                        tipoSeleccionado = opcion
                                        dropdownAbierto = false
                                        error = null
                                    }
                                )
                            }
                        }
                    }

                    // 3. Campos condicionales (solo si NO es agregado)
                    if (!esAgregado) {
                        if (esOtroPrecio) {
                            OutlinedTextField(
                                value = precioCustomTexto,
                                onValueChange = {
                                    precioCustomTexto = it.filter { c -> c.isDigit() }
                                    error = null
                                },
                                label = { Text("Precio ($)") },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                modifier = Modifier.fillMaxWidth()
                            )
                        }

                        OutlinedTextField(
                            value = stockTexto,
                            onValueChange = {
                                stockTexto = it.filter { c -> c.isDigit() }
                                error = null
                            },
                            label = { Text("Porciones disponibles hoy") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.fillMaxWidth()
                        )
                    } else {
                        Text(
                            "Los agregados no llevan precio ni límite de stock; podrás marcarlos como disponibles o agotados en la consola.",
                            style = MaterialTheme.typography.bodySmall,
                            color = Dorado
                        )
                    }

                    if (error != null) {
                        Text(error!!, color = MaterialTheme.colorScheme.error, fontSize = 13.sp)
                    }
                }
            }

            Spacer(Modifier.weight(1f))

            Button(
                onClick = {
                    val nombreLimpio = nombre.trim()
                    if (nombreLimpio.isEmpty()) {
                        error = "Ingresa un nombre"
                        return@Button
                    }

                    if (esAgregado) {
                        appState.agregarAgregado(nombreLimpio)
                        navController.popBackStack()
                    } else {
                        val precioFinal = when (tipoSeleccionado) {
                            TipoItemMenu.MENU_4600 -> 4600
                            TipoItemMenu.MENU_4800 -> 4800
                            TipoItemMenu.OTRO_PRECIO -> precioCustomTexto.toIntOrNull() ?: 0
                            TipoItemMenu.AGREGADO -> 0
                        }
                        val stockFinal = stockTexto.toIntOrNull() ?: 0

                        if (precioFinal <= 0) {
                            error = "Ingresa un precio válido"
                        } else {
                            appState.agregarPlato(nombreLimpio, precioFinal, stockFinal)
                            navController.popBackStack()
                        }
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Dorado, contentColor = Negro)
            ) {
                Text(
                    if (esAgregado) "Guardar agregado" else "Guardar plato en menú",
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
            }
        }
    }
}