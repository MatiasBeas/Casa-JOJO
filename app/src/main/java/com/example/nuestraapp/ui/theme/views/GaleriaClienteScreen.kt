package com.example.nuestraapp.ui.theme.views

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.navigation.NavController
import com.example.nuestraapp.data.AppState
import com.example.nuestraapp.data.FotoGaleria
import com.example.nuestraapp.ui.theme.theme.Dorado
import com.example.nuestraapp.ui.theme.theme.Negro
import com.example.nuestraapp.ui.theme.theme.Superficie
import com.example.nuestraapp.ui.theme.theme.TextoClaro
import com.example.nuestraapp.utils.ImagenUtils

@Composable
fun GaleriaClienteScreen(navController: NavController, appState: AppState) {
    // 0 = Del día, 1 = Todas
    var filtroSeleccionado by remember { mutableIntStateOf(0) }
    var fotoAmpliada by remember { mutableStateOf<FotoGaleria?>(null) }

    val todasLasFotos = appState.galeria.toList()
    val fotosDelDia = todasLasFotos.filter { it.esDelDia }
    val fotosVisibles = if (filtroSeleccionado == 0) fotosDelDia else todasLasFotos

    // Visor ampliado al tocar una foto
    if (fotoAmpliada != null) {
        val foto = fotoAmpliada!!
        val bitmap = remember(foto.id) { ImagenUtils.base64AImageBitmap(foto.imagenBase64) }
        Dialog(onDismissRequest = { fotoAmpliada = null }) {
            Card(
                shape = RoundedCornerShape(22.dp),
                border = BorderStroke(1.dp, Dorado.copy(alpha = 0.4f)),
                colors = CardDefaults.cardColors(containerColor = Superficie)
            ) {
                Box {
                    Column(modifier = Modifier.padding(14.dp)) {
                        if (bitmap != null) {
                            Image(
                                bitmap = bitmap,
                                contentDescription = foto.titulo,
                                contentScale = ContentScale.Fit,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(max = 420.dp)
                                    .clip(RoundedCornerShape(14.dp))
                            )
                        }
                        Spacer(Modifier.height(12.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = foto.titulo.ifBlank { "Preparación La Casa JoJo" },
                                fontWeight = FontWeight.Bold,
                                color = Dorado,
                                style = MaterialTheme.typography.titleMedium,
                                modifier = Modifier.weight(1f)
                            )
                            if (foto.esDelDia) {
                                Surface(
                                    color = Dorado.copy(alpha = 0.18f),
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Text(
                                        "★ Del día",
                                        color = Dorado,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                    )
                                }
                            }
                        }
                        Text(
                            "Cocina casera · La Casa JoJo",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextoClaro.copy(alpha = 0.65f)
                        )
                    }

                    IconButton(
                        onClick = { fotoAmpliada = null },
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(20.dp)
                            .size(34.dp)
                            .background(Color.Black.copy(alpha = 0.65f), CircleShape)
                    ) {
                        Icon(
                            Icons.Default.Close,
                            contentDescription = "Cerrar",
                            tint = Color.White,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    }

    Scaffold(
        containerColor = Negro,
        bottomBar = { BarraNavegacion(navController) }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp)
        ) {
            Spacer(Modifier.height(14.dp))

            // Encabezado con botón atrás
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
                        Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Volver al menú",
                        tint = Dorado,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        "Galería de platos",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text(
                        "Preparaciones reales de nuestra cocina",
                        fontSize = 12.sp,
                        color = Dorado
                    )
                }
                LogoPequeno()
            }

            Spacer(Modifier.height(16.dp))

            // Selector de filtro: DEL DÍA vs TODAS
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Superficie, RoundedCornerShape(14.dp))
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                val opciones = listOf(
                    "Del día (${fotosDelDia.size})",
                    "Todas (${todasLasFotos.size})"
                )
                opciones.forEachIndexed { index, texto ->
                    val activo = filtroSeleccionado == index
                    Button(
                        onClick = { filtroSeleccionado = index },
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
                            text = texto,
                            fontWeight = if (activo) FontWeight.ExtraBold else FontWeight.Medium,
                            fontSize = 13.sp
                        )
                    }
                }
            }

            Spacer(Modifier.height(14.dp))

            if (fotosVisibles.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = if (filtroSeleccionado == 0) {
                                "Aún no hay fotos destacadas para hoy.\nRevisa la pestaña \"Todas\" para ver nuestras preparaciones."
                            } else {
                                "Pronto subiremos fotos de nuestras preparaciones."
                            },
                            color = TextoClaro.copy(alpha = 0.7f),
                            textAlign = TextAlign.Center,
                            style = MaterialTheme.typography.bodyMedium
                        )
                        if (filtroSeleccionado == 0 && todasLasFotos.isNotEmpty()) {
                            Spacer(Modifier.height(12.dp))
                            OutlinedButton(
                                onClick = { filtroSeleccionado = 1 },
                                border = BorderStroke(1.dp, Dorado),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text("Ver todas las fotos (${todasLasFotos.size})", color = Dorado)
                            }
                        }
                    }
                }
            } else {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    items(fotosVisibles, key = { it.id }) { foto ->
                        val bitmap = remember(foto.id) {
                            ImagenUtils.base64AImageBitmap(foto.imagenBase64)
                        }
                        Card(
                            shape = RoundedCornerShape(16.dp),
                            border = BorderStroke(
                                width = if (foto.esDelDia) 1.dp else 0.5.dp,
                                color = if (foto.esDelDia) Dorado.copy(alpha = 0.5f) else TextoClaro.copy(alpha = 0.1f)
                            ),
                            colors = CardDefaults.cardColors(containerColor = Superficie),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(210.dp)
                                .clickable { fotoAmpliada = foto }
                        ) {
                            Box(modifier = Modifier.fillMaxSize()) {
                                if (bitmap != null) {
                                    Image(
                                        bitmap = bitmap,
                                        contentDescription = foto.titulo,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                }

                                // Estrella si es plato del día
                                if (foto.esDelDia) {
                                    Box(
                                        modifier = Modifier
                                            .align(Alignment.TopEnd)
                                            .padding(8.dp)
                                            .size(26.dp)
                                            .background(Dorado, CircleShape),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            Icons.Default.Star,
                                            contentDescription = "Plato del día",
                                            tint = Negro,
                                            modifier = Modifier.size(15.dp)
                                        )
                                    }
                                }

                                // Degradado y título abajo
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(64.dp)
                                        .align(Alignment.BottomCenter)
                                        .background(
                                            Brush.verticalGradient(
                                                colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.85f))
                                            )
                                        )
                                )

                                if (foto.titulo.isNotBlank()) {
                                    Text(
                                        text = foto.titulo,
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.sp,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier
                                            .align(Alignment.BottomStart)
                                            .padding(10.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}