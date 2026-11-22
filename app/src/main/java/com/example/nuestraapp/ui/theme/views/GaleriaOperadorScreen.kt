package com.example.nuestraapp.ui.theme.views

import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.nuestraapp.data.AppState
import com.example.nuestraapp.data.FotoGaleria
import com.example.nuestraapp.ui.theme.theme.Dorado
import com.example.nuestraapp.ui.theme.theme.Negro
import com.example.nuestraapp.ui.theme.theme.Superficie
import com.example.nuestraapp.ui.theme.theme.TextoClaro
import com.example.nuestraapp.utils.ImagenUtils
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun GaleriaOperadorScreen(navController: NavController, appState: AppState) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var tituloFoto by remember { mutableStateOf("") }
    var subiendo by remember { mutableStateOf(false) }
    var progresoTexto by remember { mutableStateOf("") }
    var fotoAEliminar by remember { mutableStateOf<FotoGaleria?>(null) }

    // Selector múltiple: permite marcar varias fotos de una sola vez
    val selectorFotos = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickMultipleVisualMedia(maxItems = 15)
    ) { uris: List<Uri> ->
        if (uris.isNotEmpty()) {
            subiendo = true
            scope.launch {
                val listaBase64 = mutableListOf<String>()
                uris.forEachIndexed { index, uri ->
                    progresoTexto = if (uris.size > 1) {
                        "Procesando ${index + 1} de ${uris.size}..."
                    } else {
                        "Subiendo foto..."
                    }
                    val base64 = withContext(Dispatchers.IO) {
                        ImagenUtils.uriABase64Comprimido(context, uri)
                    }
                    if (base64 != null) {
                        listaBase64.add(base64)
                    }
                }

                subiendo = false
                progresoTexto = ""

                if (listaBase64.isNotEmpty()) {
                    appState.agregarVariasFotosGaleria(tituloFoto, listaBase64)
                    tituloFoto = ""
                    val msg = if (listaBase64.size == 1) {
                        "1 foto publicada en la galería"
                    } else {
                        "${listaBase64.size} fotos publicadas en la galería"
                    }
                    Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                } else {
                    Toast.makeText(context, "No se pudieron procesar las imágenes", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    if (fotoAEliminar != null) {
        AlertDialog(
            onDismissRequest = { fotoAEliminar = null },
            title = { Text("Eliminar foto") },
            text = { Text("¿Quitar esta foto de la galería visible para los clientes?") },
            confirmButton = {
                TextButton(
                    onClick = {
                        fotoAEliminar?.let { appState.eliminarFotoGaleria(it.id) }
                        fotoAEliminar = null
                    }
                ) {
                    Text("Eliminar", color = MaterialTheme.colorScheme.error, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { fotoAEliminar = null }) {
                    Text("Cancelar")
                }
            }
        )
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
                        Text("Galería del local", style = MaterialTheme.typography.headlineMedium)
                        Text("Fotos visibles para todos los clientes", color = Dorado, fontSize = 13.sp)
                    }
                    LogoPequeno()
                }
            }

            // Card para subir una o varias fotos
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Superficie)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            "Subir fotos",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = Dorado
                        )
                        OutlinedTextField(
                            value = tituloFoto,
                            onValueChange = { tituloFoto = it },
                            label = { Text("Descripción corta (opcional)") },
                            placeholder = { Text("Ej: Almuerzos caseros Casa JoJo") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp)
                        )
                        Button(
                            onClick = {
                                selectorFotos.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            },
                            enabled = !subiendo,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Dorado,
                                contentColor = Negro
                            )
                        ) {
                            if (subiendo) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(20.dp),
                                    color = Negro,
                                    strokeWidth = 2.dp
                                )
                                Spacer(Modifier.width(8.dp))
                                Text(progresoTexto, fontWeight = FontWeight.Bold)
                            } else {
                                Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Elegir fotos desde el teléfono", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }

            item {
                Text(
                    "Fotos publicadas (${appState.galeria.size})",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = Dorado
                )
            }

            if (appState.galeria.isEmpty()) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 32.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            "Aún no hay fotos en la galería.\nSube fotos de tus platos para atraer más pedidos.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextoClaro.copy(alpha = 0.7f),
                            textAlign = TextAlign.Center
                        )
                    }
                }
            } else {
                items(appState.galeria.toList(), key = { it.id }) { foto ->
                    val bitmap = remember(foto.id) { ImagenUtils.base64AImageBitmap(foto.imagenBase64) }
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = Superficie)
                    ) {
                        Column {
                            if (bitmap != null) {
                                Image(
                                    bitmap = bitmap,
                                    contentDescription = foto.titulo.ifBlank { "Foto del local" },
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(200.dp)
                                        .clip(RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp))
                                )
                            }
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = foto.titulo.ifBlank { "Preparación Casa JOJO" },
                                    fontWeight = FontWeight.Medium,
                                    modifier = Modifier.weight(1f)
                                )
                                OutlinedButton(
                                    onClick = { fotoAEliminar = foto },
                                    shape = RoundedCornerShape(10.dp),
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.error),
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)
                                ) {
                                    Icon(
                                        Icons.Default.Delete,
                                        contentDescription = "Eliminar",
                                        tint = MaterialTheme.colorScheme.error,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(Modifier.width(4.dp))
                                    Text(
                                        "Eliminar",
                                        color = MaterialTheme.colorScheme.error,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }
            }

            item { Spacer(Modifier.height(20.dp)) }
        }
    }
}