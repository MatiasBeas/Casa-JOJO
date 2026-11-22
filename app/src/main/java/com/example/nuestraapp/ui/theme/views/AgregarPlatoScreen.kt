package com.example.nuestraapp.ui.theme.views

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AttachMoney
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.RestaurantMenu
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.nuestraapp.data.AppState
import com.example.nuestraapp.ui.theme.theme.Dorado
import com.example.nuestraapp.ui.theme.theme.Negro
import com.example.nuestraapp.ui.theme.theme.Superficie
import com.example.nuestraapp.ui.theme.theme.TextoClaro

private val VerdeActivo = Color(0xFF22C55E)

private fun dineroAgregar(n: Int) = "\$" + "%,d".format(n).replace(",", ".")

@Composable
fun AgregarPlatoScreen(navController: NavController, appState: AppState) {
    // false = Plato de fondo, true = Agregado
    var esAgregado by remember { mutableStateOf(false) }
    var nombre by remember { mutableStateOf("") }

    // 4600, 4800, o -1 para "Otro precio"
    var opcionPrecio by remember { mutableIntStateOf(4600) }
    var precioCustomTexto by remember { mutableStateOf("") }

    var stockTexto by remember { mutableStateOf("10") }
    var error by remember { mutableStateOf<String?>(null) }

    val precioCalculado = if (opcionPrecio == -1) {
        precioCustomTexto.toIntOrNull() ?: 0
    } else {
        opcionPrecio
    }
    val stockCalculado = stockTexto.toIntOrNull() ?: 0

    Scaffold(
        containerColor = Negro,
        bottomBar = {
            Surface(
                color = Superficie,
                shadowElevation = 12.dp,
                border = BorderStroke(1.dp, Dorado.copy(alpha = 0.35f)),
                shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp)
                ) {
                    Button(
                        onClick = {
                            val nombreLimpio = nombre.trim()
                            if (nombreLimpio.isEmpty()) {
                                error = "Ingresa un nombre para publicar en el menú"
                                return@Button
                            }

                            if (esAgregado) {
                                appState.agregarAgregado(nombreLimpio)
                                navController.popBackStack()
                            } else {
                                if (precioCalculado <= 0) {
                                    error = "Ingresa un precio válido mayor a $0"
                                } else {
                                    appState.agregarPlato(nombreLimpio, precioCalculado, stockCalculado)
                                    navController.popBackStack()
                                }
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
                        Text(
                            text = if (esAgregado) "Publicar agregado" else "Publicar plato en el menú",
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 16.sp
                        )
                    }
                }
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Spacer(Modifier.height(14.dp))

            // Encabezado con botón circular de regreso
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
                        contentDescription = "Volver",
                        tint = Dorado,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Agregar al menú",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text(
                        text = "Se publicará en vivo para los clientes",
                        color = Dorado,
                        fontSize = 12.sp
                    )
                }
                LogoPequeno()
            }

            // Selector segmentado: Plato de fondo vs Agregado
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Superficie, RoundedCornerShape(14.dp))
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                listOf(false to "Plato de fondo", true to "Agregado").forEach { (valor, titulo) ->
                    val activo = esAgregado == valor
                    Button(
                        onClick = {
                            esAgregado = valor
                            error = null
                        },
                        modifier = Modifier
                            .weight(1f)
                            .height(42.dp),
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (activo) Dorado else Color.Transparent,
                            contentColor = if (activo) Negro else TextoClaro.copy(alpha = 0.75f)
                        ),
                        elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp)
                    ) {
                        Icon(
                            imageVector = if (valor) Icons.Default.RestaurantMenu else Icons.Default.Restaurant,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = titulo,
                            fontWeight = if (activo) FontWeight.ExtraBold else FontWeight.SemiBold,
                            fontSize = 13.sp
                        )
                    }
                }
            }

            // Tarjeta principal de configuración
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                border = BorderStroke(1.dp, Dorado.copy(alpha = 0.35f)),
                colors = CardDefaults.cardColors(containerColor = Superficie)
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // 1. Nombre
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = if (esAgregado) "Nombre del acompañamiento" else "Nombre del plato",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = Dorado
                        )
                        OutlinedTextField(
                            value = nombre,
                            onValueChange = {
                                nombre = it
                                error = null
                            },
                            placeholder = {
                                Text(
                                    if (esAgregado) "Ej: Puré casero, Arroz graneado..."
                                    else "Ej: Cazuela de vacuno, Pastel de choclo..."
                                )
                            },
                            leadingIcon = {
                                Icon(
                                    imageVector = if (esAgregado) Icons.Default.RestaurantMenu else Icons.Default.Restaurant,
                                    contentDescription = null,
                                    tint = Dorado
                                )
                            },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(
                                capitalization = KeyboardCapitalization.Sentences,
                                imeAction = ImeAction.Done
                            ),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    // 2. Precio y Stock (solo para platos principales)
                    if (!esAgregado) {
                        HorizontalDivider(color = TextoClaro.copy(alpha = 0.08f))

                        // Selector rápido de precio
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                text = "Precio del menú",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = Dorado
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                listOf(
                                    4600 to "$4.600",
                                    4800 to "$4.800",
                                    -1 to "Otro"
                                ).forEach { (valor, etiqueta) ->
                                    val seleccionado = opcionPrecio == valor
                                    Surface(
                                        onClick = {
                                            opcionPrecio = valor
                                            error = null
                                        },
                                        shape = RoundedCornerShape(12.dp),
                                        color = if (seleccionado) Dorado else Negro.copy(alpha = 0.5f),
                                        border = BorderStroke(
                                            1.dp,
                                            if (seleccionado) Dorado else TextoClaro.copy(alpha = 0.14f)
                                        ),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Text(
                                            text = etiqueta,
                                            textAlign = TextAlign.Center,
                                            color = if (seleccionado) Negro else TextoClaro,
                                            fontWeight = if (seleccionado) FontWeight.ExtraBold else FontWeight.SemiBold,
                                            fontSize = 14.sp,
                                            modifier = Modifier.padding(vertical = 10.dp)
                                        )
                                    }
                                }
                            }

                            AnimatedVisibility(visible = opcionPrecio == -1) {
                                OutlinedTextField(
                                    value = precioCustomTexto,
                                    onValueChange = {
                                        precioCustomTexto = it.filter { c -> c.isDigit() }
                                        error = null
                                    },
                                    label = { Text("Monto personalizado") },
                                    placeholder = { Text("Ej: 5200") },
                                    leadingIcon = {
                                        Icon(Icons.Default.AttachMoney, contentDescription = null, tint = Dorado)
                                    },
                                    singleLine = true,
                                    keyboardOptions = KeyboardOptions(
                                        keyboardType = KeyboardType.Number,
                                        imeAction = ImeAction.Done
                                    ),
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(top = 4.dp)
                                )
                            }
                        }

                        HorizontalDivider(color = TextoClaro.copy(alpha = 0.08f))

                        // Control de porciones disponibles (Stock)
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Porciones disponibles hoy",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = Dorado,
                                    modifier = Modifier.weight(1f)
                                )
                                Text(
                                    text = "Stock inicial",
                                    fontSize = 11.sp,
                                    color = TextoClaro.copy(alpha = 0.6f)
                                )
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Button(
                                    onClick = {
                                        val actual = stockTexto.toIntOrNull() ?: 0
                                        if (actual > 1) stockTexto = (actual - 1).toString()
                                    },
                                    enabled = stockCalculado > 1,
                                    shape = CircleShape,
                                    modifier = Modifier.size(42.dp),
                                    contentPadding = PaddingValues(0.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = Dorado, contentColor = Negro)
                                ) {
                                    Text("−", fontSize = 20.sp, fontWeight = FontWeight.Bold)
                                }

                                OutlinedTextField(
                                    value = stockTexto,
                                    onValueChange = {
                                        stockTexto = it.filter { c -> c.isDigit() }.take(3)
                                        error = null
                                    },
                                    singleLine = true,
                                    textStyle = LocalTextStyle.current.copy(
                                        textAlign = TextAlign.Center,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 18.sp
                                    ),
                                    keyboardOptions = KeyboardOptions(
                                        keyboardType = KeyboardType.Number,
                                        imeAction = ImeAction.Done
                                    ),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.weight(1f)
                                )

                                Button(
                                    onClick = {
                                        val actual = stockTexto.toIntOrNull() ?: 0
                                        stockTexto = (actual + 1).toString()
                                    },
                                    shape = CircleShape,
                                    modifier = Modifier.size(42.dp),
                                    contentPadding = PaddingValues(0.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = Dorado, contentColor = Negro)
                                ) {
                                    Text("+", fontSize = 20.sp, fontWeight = FontWeight.Bold)
                                }
                            }

                            // Chips rápidos de stock
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                listOf(10, 15, 20, 30).forEach { cantidadRapida ->
                                    val activo = stockCalculado == cantidadRapida
                                    Surface(
                                        onClick = {
                                            stockTexto = cantidadRapida.toString()
                                            error = null
                                        },
                                        shape = RoundedCornerShape(8.dp),
                                        color = if (activo) Dorado.copy(alpha = 0.2f) else Negro.copy(alpha = 0.45f),
                                        border = BorderStroke(
                                            1.dp,
                                            if (activo) Dorado else TextoClaro.copy(alpha = 0.1f)
                                        ),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Text(
                                            text = "$cantidadRapida un.",
                                            textAlign = TextAlign.Center,
                                            color = if (activo) Dorado else TextoClaro.copy(alpha = 0.75f),
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(vertical = 6.dp)
                                        )
                                    }
                                }
                            }
                        }
                    } else {
                        Surface(
                            color = Negro.copy(alpha = 0.45f),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, Dorado.copy(alpha = 0.25f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "Los agregados van incluidos en el menú del cliente. Podrás activarlos o marcarlos como agotados desde el panel de cocina.",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextoClaro.copy(alpha = 0.8f),
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                    }
                }
            }

            // Vista previa en vivo de cómo lo verá el cliente
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "VISTA PREVIA EN EL MENÚ DEL CLIENTE",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 0.8.sp,
                    color = TextoClaro.copy(alpha = 0.6f)
                )

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, Dorado),
                    colors = CardDefaults.cardColors(containerColor = Dorado.copy(alpha = 0.14f))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 13.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(22.dp)
                                .clip(if (esAgregado) RoundedCornerShape(6.dp) else CircleShape)
                                .background(Dorado),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Check,
                                contentDescription = null,
                                tint = Negro,
                                modifier = Modifier.size(14.dp)
                            )
                        }

                        Spacer(Modifier.width(12.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = nombre.trim().ifEmpty {
                                    if (esAgregado) "Nombre del agregado" else "Nombre del plato"
                                },
                                fontWeight = FontWeight.Bold,
                                color = TextoClaro
                            )
                            if (!esAgregado && precioCalculado > 0) {
                                Text(
                                    text = "Sección ${dineroAgregar(precioCalculado)}",
                                    fontSize = 11.sp,
                                    color = Dorado
                                )
                            }
                        }

                        if (!esAgregado) {
                            val pocasUnidades = stockCalculado in 1..3
                            Text(
                                text = when {
                                    stockCalculado <= 0 -> "Agotado"
                                    pocasUnidades -> "¡Quedan $stockCalculado!"
                                    else -> "$stockCalculado disp."
                                },
                                color = when {
                                    stockCalculado <= 0 -> Color.White
                                    pocasUnidades -> Dorado
                                    else -> VerdeActivo
                                },
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier
                                    .background(
                                        when {
                                            stockCalculado <= 0 -> MaterialTheme.colorScheme.error.copy(alpha = 0.85f)
                                            pocasUnidades -> Dorado.copy(alpha = 0.18f)
                                            else -> VerdeActivo.copy(alpha = 0.14f)
                                        },
                                        RoundedCornerShape(8.dp)
                                    )
                                    .padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                    }
                }
            }

            if (error != null) {
                Surface(
                    color = MaterialTheme.colorScheme.error.copy(alpha = 0.15f),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = error!!,
                        color = MaterialTheme.colorScheme.error,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                    )
                }
            }

            Spacer(Modifier.height(16.dp))
        }
    }
}