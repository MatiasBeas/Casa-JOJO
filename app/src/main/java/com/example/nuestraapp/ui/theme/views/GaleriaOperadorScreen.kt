package com.example.nuestraapp.ui.theme.views

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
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
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import androidx.lifecycle.Lifecycle
import androidx.navigation.NavController
import com.example.nuestraapp.data.AppState
import com.example.nuestraapp.data.FotoGaleria
import com.example.nuestraapp.ui.theme.theme.Dorado
import com.example.nuestraapp.ui.theme.theme.Negro
import com.example.nuestraapp.ui.theme.theme.Superficie
import com.example.nuestraapp.ui.theme.theme.TextoClaro
import com.example.nuestraapp.utils.ImagenUtils
import java.io.File
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private fun crearUriTemporalCamara(context: Context): Uri {
    val carpetaFotos = File(context.cacheDir, "camara_temp").apply { mkdirs() }
    val archivoFoto = File(carpetaFotos, "foto_${System.currentTimeMillis()}.jpg")
    return FileProvider.getUriForFile(
        context,
        "${context.packageName}.fileprovider",
        archivoFoto
    )
}

@Composable
fun GaleriaOperadorScreen(navController: NavController, appState: AppState) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var tituloFoto by remember { mutableStateOf("") }
    var subiendo by remember { mutableStateOf(false) }
    var progresoTexto by remember { mutableStateOf("") }
    var fotoAEliminar by remember { mutableStateOf<FotoGaleria?>(null) }
    var uriTemporalCamara by remember { mutableStateOf<Uri?>(null) }

    val totalDelDia = appState.galeria.count { it.esDelDia }

    fun procesarYSubirUris(uris: List<Uri>) {
        if (uris.isEmpty()) return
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
                    "1 foto publicada y marcada como Del día"
                } else {
                    "${listaBase64.size} fotos publicadas y marcadas como Del día"
                }
                Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(context, "No se pudieron procesar las imágenes", Toast.LENGTH_SHORT).show()
            }
        }
    }

    // 1. Selector de múltiples fotos desde galería
    val selectorFotos = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickMultipleVisualMedia(maxItems = 15)
    ) { uris: List<Uri> ->
        procesarYSubirUris(uris)
    }

    // 2. Launcher para tomar foto con la cámara del dispositivo y confirmar
    val camaraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { exito: Boolean ->
        val uriCapturada = uriTemporalCamara
        if (exito && uriCapturada != null) {
            procesarYSubirUris(listOf(uriCapturada))
        }
    }

    fun abrirCamara() {
        try {
            val nuevaUri = crearUriTemporalCamara(context)
            uriTemporalCamara = nuevaUri
            camaraLauncher.launch(nuevaUri)
        } catch (e: Exception) {
            Toast.makeText(
                context,
                "No se pudo abrir la cámara: ${e.message}",
                Toast.LENGTH_LONG
            ).show()
        }
    }

    // 3. Permiso de cámara en tiempo de ejecución
    val permisoCamaraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { concedido: Boolean ->
        if (concedido) {
            abrirCamara()
        } else {
            Toast.makeText(
                context,
                "Se necesita permiso de cámara para tomar fotos",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    if (fotoAEliminar != null) {
        AlertDialog(
            onDismissRequest = { fotoAEliminar = null },
            title = { Text("Eliminar foto") },
            text = { Text("¿Quitar esta foto permanentemente del catálogo?") },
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
                    IconButton(
                        onClick = {
                            if (navController.previousBackStackEntry != null &&
                                navController.currentBackStackEntry?.lifecycle?.currentState == Lifecycle.State.RESUMED
                            ) {
                                navController.popBackStack()
                            }
                        }
                    ) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Volver a cocina",
                            tint = Dorado
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Galería del local", style = MaterialTheme.typography.headlineMedium)
                        Text(
                            "Marca con ★ los platos que salen hoy en el menú",
                            color = Dorado,
                            fontSize = 12.sp
                        )
                    }
                    LogoPequeno()
                }
            }

            // Card para subir fotos desde cámara o galería
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, Dorado.copy(alpha = 0.25f)),
                    colors = CardDefaults.cardColors(containerColor = Superficie)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            "Subir nuevas fotos al catálogo",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = Dorado
                        )
                        OutlinedTextField(
                            value = tituloFoto,
                            onValueChange = { tituloFoto = it },
                            label = { Text("Nombre o descripción del plato (opcional)") },
                            placeholder = { Text("Ej: Pastel de choclo casero") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp)
                        )

                        if (subiendo) {
                            Button(
                                onClick = {},
                                enabled = false,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp),
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Dorado,
                                    contentColor = Negro
                                )
                            ) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(20.dp),
                                    color = Negro,
                                    strokeWidth = 2.dp
                                )
                                Spacer(Modifier.width(8.dp))
                                Text(progresoTexto, fontWeight = FontWeight.Bold)
                            }
                        } else {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                // Botón Cámara
                                Button(
                                    onClick = {
                                        val tienePermiso = ContextCompat.checkSelfPermission(
                                            context,
                                            Manifest.permission.CAMERA
                                        ) == PackageManager.PERMISSION_GRANTED
                                        if (tienePermiso) {
                                            abrirCamara()
                                        } else {
                                            permisoCamaraLauncher.launch(Manifest.permission.CAMERA)
                                        }
                                    },
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp),
                                    shape = RoundedCornerShape(12.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = Dorado,
                                        contentColor = Negro
                                    ),
                                    contentPadding = PaddingValues(horizontal = 10.dp)
                                ) {
                                    Icon(
                                        Icons.Default.CameraAlt,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(Modifier.width(6.dp))
                                    Text("Cámara", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                }

                                // Botón Galería del dispositivo
                                OutlinedButton(
                                    onClick = {
                                        selectorFotos.launch(
                                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                        )
                                    },
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp),
                                    shape = RoundedCornerShape(12.dp),
                                    border = BorderStroke(1.dp, Dorado),
                                    contentPadding = PaddingValues(horizontal = 10.dp)
                                ) {
                                    Icon(
                                        Icons.Default.PhotoLibrary,
                                        contentDescription = null,
                                        tint = Dorado,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(Modifier.width(6.dp))
                                    Text(
                                        "Galería",
                                        color = Dorado,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp
                                    )
                                }
                            }
                        }
                    }
                }
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "Catálogo (${appState.galeria.size})",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = Dorado,
                        modifier = Modifier.weight(1f)
                    )
                    Surface(
                        color = Dorado.copy(alpha = 0.16f),
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, Dorado.copy(alpha = 0.4f))
                    ) {
                        Text(
                            text = "★ $totalDelDia del día",
                            color = Dorado,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }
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
                            "Aún no hay fotos en el catálogo.\nSube fotos de tus platos y marca con estrella los del día.",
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
                        border = BorderStroke(
                            width = if (foto.esDelDia) 1.5.dp else 1.dp,
                            color = if (foto.esDelDia) Dorado else TextoClaro.copy(alpha = 0.08f)
                        ),
                        colors = CardDefaults.cardColors(containerColor = Superficie)
                    ) {
                        Column {
                            Box {
                                if (bitmap != null) {
                                    Image(
                                        bitmap = bitmap,
                                        contentDescription = foto.titulo.ifBlank { "Foto del local" },
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(210.dp)
                                            .clip(RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp))
                                    )
                                }

                                // Insignia superior si está activa para hoy
                                if (foto.esDelDia) {
                                    Surface(
                                        color = Dorado,
                                        shape = RoundedCornerShape(20.dp),
                                        modifier = Modifier
                                            .align(Alignment.TopStart)
                                            .padding(10.dp)
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                        ) {
                                            Icon(
                                                Icons.Default.Star,
                                                contentDescription = null,
                                                tint = Negro,
                                                modifier = Modifier.size(14.dp)
                                            )
                                            Spacer(Modifier.width(4.dp))
                                            Text(
                                                "VISIBLE EN MENÚ HOY",
                                                color = Negro,
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.ExtraBold
                                            )
                                        }
                                    }
                                }
                            }

                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 10.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = foto.titulo.ifBlank { "Preparación Casa JOJO" },
                                    fontWeight = FontWeight.Bold,
                                    color = TextoClaro
                                )

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    // Botón Estrella: Activar / Desactivar como plato del día
                                    Button(
                                        onClick = { appState.alternarFotoDelDia(foto.id, !foto.esDelDia) },
                                        modifier = Modifier.weight(1f),
                                        shape = RoundedCornerShape(10.dp),
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = if (foto.esDelDia) Dorado else Color.White.copy(alpha = 0.08f),
                                            contentColor = if (foto.esDelDia) Negro else Dorado
                                        ),
                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                                    ) {
                                        Icon(
                                            imageVector = if (foto.esDelDia) Icons.Default.Star else Icons.Outlined.StarBorder,
                                            contentDescription = null,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(Modifier.width(6.dp))
                                        Text(
                                            text = if (foto.esDelDia) "Plato del día" else "Marcar del día",
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 12.sp
                                        )
                                    }

                                    // Botón Eliminar
                                    OutlinedButton(
                                        onClick = { fotoAEliminar = foto },
                                        shape = RoundedCornerShape(10.dp),
                                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.7f)),
                                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                                    ) {
                                        Icon(
                                            Icons.Default.Delete,
                                            contentDescription = "Eliminar",
                                            tint = MaterialTheme.colorScheme.error,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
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