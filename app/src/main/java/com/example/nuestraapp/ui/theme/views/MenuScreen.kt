package com.example.nuestraapp.ui.theme.views

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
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
import kotlinx.coroutines.delay

private val VerdeActivo = Color(0xFF22C55E)

private fun dineroMenu(n: Int) = "\$" + "%,d".format(n).replace(",", ".")

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MenuScreen(navController: NavController, appState: AppState) {
    val platoElegido = appState.platoElegido
    val agregadosElegidos = appState.agregadosElegidos
    val ensalada = appState.ensaladaElegida
    var mensaje by remember { mutableStateOf("") }
    var esError by remember { mutableStateOf(false) }
    var fotoAmpliada by remember { mutableStateOf<FotoGaleria?>(null) }

    val preciosDisponibles = appState.platos.map { it.precio }.distinct().sorted()
    val fotosDelDia = appState.galeria.filter { it.esDelDia }
    val platoObjeto = appState.platos.find { it.nombre == platoElegido }

    // Visor ampliado al tocar una foto de la galería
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
                        if (foto.titulo.isNotBlank()) {
                            Spacer(Modifier.height(12.dp))
                            Text(
                                foto.titulo,
                                fontWeight = FontWeight.Bold,
                                color = Dorado,
                                style = MaterialTheme.typography.titleMedium
                            )
                            Text(
                                "La Casa JoJo · Cocina casera",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextoClaro.copy(alpha = 0.65f)
                            )
                        }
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
                            contentDescription = "Cerrar foto",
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
        bottomBar = {
            Column {
                // Barra flotante inteligente que aparece apenas elige un plato
                AnimatedVisibility(
                    visible = platoObjeto != null,
                    enter = slideInVertically(initialOffsetY = { it }) + fadeIn(),
                    exit = slideOutVertically(targetOffsetY = { it }) + fadeOut()
                ) {
                    if (platoObjeto != null) {
                        Surface(
                            color = Superficie,
                            shadowElevation = 12.dp,
                            border = BorderStroke(1.dp, Dorado.copy(alpha = 0.35f)),
                            shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = platoObjeto.nombre,
                                        fontWeight = FontWeight.Bold,
                                        color = TextoClaro,
                                        fontSize = 14.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    val detalleSub = buildString {
                                        if (agregadosElegidos.isNotEmpty()) {
                                            append(agregadosElegidos.joinToString(" + "))
                                        } else {
                                            append("Sin agregados")
                                        }
                                        append(" · ${ensalada ?: "Sin ensalada"}")
                                    }
                                    Text(
                                        text = detalleSub,
                                        fontSize = 12.sp,
                                        color = TextoClaro.copy(alpha = 0.7f),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                Spacer(Modifier.width(12.dp))
                                Button(
                                    onClick = { navController.navigate("pedido") },
                                    shape = RoundedCornerShape(14.dp),
                                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = Dorado,
                                        contentColor = Negro
                                    )
                                ) {
                                    Text(
                                        text = "${dineroMenu(platoObjeto.precio)} · Pedir",
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 14.sp
                                    )
                                    Spacer(Modifier.width(4.dp))
                                    Icon(
                                        Icons.AutoMirrored.Filled.ArrowForward,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }
                    }
                }
                BarraNavegacion(navController)
            }
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Encabezado moderno con estado del local
            item {
                Spacer(Modifier.height(16.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            "Hola, ${appState.usuarioActual?.nombre ?: "Bienvenido"}",
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Spacer(Modifier.height(4.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .clip(CircleShape)
                                    .background(VerdeActivo)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                "Cocina abierta · Pedidos para retiro",
                                color = VerdeActivo,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                    LogoPequeno()
                }
            }

            // Carrusel con fotos marcadas "Del día" o acceso compacto si no hay fotos hoy
            item {
                Spacer(Modifier.height(4.dp))
                if (fotosDelDia.isNotEmpty()) {
                    CarruselGaleria(
                        fotos = fotosDelDia,
                        onFotoClick = { fotoAmpliada = it },
                        onVerTodasClick = { navController.navigate("galeria_cliente") }
                    )
                } else {
                    Card(
                        onClick = { navController.navigate("galeria_cliente") },
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, Dorado.copy(alpha = 0.35f)),
                        colors = CardDefaults.cardColors(containerColor = Superficie),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.PhotoLibrary,
                                contentDescription = null,
                                tint = Dorado,
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Galería de preparaciones",
                                    fontWeight = FontWeight.Bold,
                                    color = TextoClaro,
                                    fontSize = 14.sp
                                )
                                Text(
                                    text = "Conoce nuestros platos caseros",
                                    fontSize = 12.sp,
                                    color = TextoClaro.copy(alpha = 0.65f)
                                )
                            }
                            Surface(
                                color = Dorado,
                                shape = RoundedCornerShape(20.dp)
                            ) {
                                Text(
                                    text = "Ver galería →",
                                    color = Negro,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                )
                            }
                        }
                    }
                }
            }

            // Título sección Menú
            item {
                Spacer(Modifier.height(4.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "Menú del día",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = Dorado,
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        "1. Elige tu fondo",
                        fontSize = 12.sp,
                        color = TextoClaro.copy(alpha = 0.6f)
                    )
                }
            }

            // Platos agrupados dinámicamente por cada precio existente en el menú
            preciosDisponibles.forEach { precio ->
                val precioTexto = dineroMenu(precio)
                item {
                    Spacer(Modifier.height(6.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Surface(
                            color = Dorado,
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text(
                                precioTexto,
                                color = Negro,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 13.sp,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                            )
                        }
                        Spacer(Modifier.width(10.dp))
                        Text(
                            "Platos de $precioTexto",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = TextoClaro.copy(alpha = 0.85f)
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
                        onClick = {
                            appState.platoElegido = plato.nombre
                            mensaje = ""
                        }
                    )
                }
            }

            // Agregados (1 o 2) con contador dinámico
            item {
                Spacer(Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            "Agregados",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = Dorado
                        )
                        Text(
                            "2. Elige 1 o 2 acompañamientos",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextoClaro.copy(alpha = 0.65f)
                        )
                    }
                    val completos = agregadosElegidos.size == 2
                    Surface(
                        color = if (completos) VerdeActivo.copy(alpha = 0.16f) else Superficie,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(
                            1.dp,
                            if (completos) VerdeActivo.copy(alpha = 0.5f) else Dorado.copy(alpha = 0.3f)
                        )
                    ) {
                        Text(
                            text = "${agregadosElegidos.size}/2 elegidos",
                            color = if (completos) VerdeActivo else Dorado,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }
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
                            mensaje = ""
                        } else if (agregadosElegidos.size < 2) {
                            agregadosElegidos.add(agregado.nombre)
                            mensaje = ""
                        } else {
                            esError = true
                            mensaje = "Ya elegiste el máximo de 2 agregados"
                        }
                    }
                )
            }

            // Ensalada
            item {
                Spacer(Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "Ensalada",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = Dorado,
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        "3. Incluida en tu menú",
                        fontSize = 12.sp,
                        color = TextoClaro.copy(alpha = 0.6f)
                    )
                }
            }
            items(appState.ensaladas) { opcion ->
                TarjetaOpcion(
                    titulo = opcion,
                    seleccionado = ensalada == opcion,
                    onClick = { appState.ensaladaElegida = opcion }
                )
            }

            // Mensaje de validación + botón inferior respaldo
            item {
                Spacer(Modifier.height(6.dp))
                if (mensaje.isNotEmpty()) {
                    Surface(
                        color = MaterialTheme.colorScheme.error.copy(alpha = 0.15f),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            mensaje,
                            color = MaterialTheme.colorScheme.error,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                }
                if (platoObjeto == null) {
                    Button(
                        onClick = {
                            esError = true
                            mensaje = "Selecciona primero un plato de fondo arriba"
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Superficie,
                            contentColor = Dorado
                        )
                    ) {
                        Text("Elige un plato de fondo para continuar", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    }
                }
                Spacer(Modifier.height(24.dp))
            }
        }
    }
}

@Composable
private fun CarruselGaleria(
    fotos: List<FotoGaleria>,
    onFotoClick: (FotoGaleria) -> Unit,
    onVerTodasClick: () -> Unit
) {
    val pagerState = rememberPagerState(pageCount = { fotos.size })

    LaunchedEffect(fotos.size) {
        if (fotos.size <= 1) return@LaunchedEffect
        while (true) {
            delay(3500L)
            if (!pagerState.isScrollInProgress) {
                val siguiente = (pagerState.currentPage + 1) % fotos.size
                pagerState.animateScrollToPage(
                    page = siguiente,
                    animationSpec = tween(durationMillis = 700)
                )
            }
        }
    }

    Card(
        shape = RoundedCornerShape(20.dp),
        border = BorderStroke(1.dp, Dorado.copy(alpha = 0.4f)),
        colors = CardDefaults.cardColors(containerColor = Superficie),
        modifier = Modifier
            .fillMaxWidth()
            .height(290.dp)
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            HorizontalPager(
                state = pagerState,
                modifier = Modifier.fillMaxSize()
            ) { page ->
                val foto = fotos[page]
                val bitmap = remember(foto.id) {
                    ImagenUtils.base64AImageBitmap(foto.imagenBase64)
                }

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .clickable { onFotoClick(foto) }
                ) {
                    if (bitmap != null) {
                        Image(
                            bitmap = bitmap,
                            contentDescription = foto.titulo.ifBlank { "Preparación Casa JOJO" },
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    }

                    // Degradado inferior para legibilidad del título
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(84.dp)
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
                            fontSize = 15.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .padding(start = 16.dp, end = 90.dp, bottom = 14.dp)
                        )
                    }
                }
            }

            // Etiqueta superior izquierda
            Surface(
                color = Color.Black.copy(alpha = 0.55f),
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(12.dp)
            ) {
                Text(
                    text = "DESTACADOS DEL DÍA",
                    color = Dorado,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 0.8.sp,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                )
            }

            // Botón superior derecho hacia la galería completa
            Surface(
                color = Dorado,
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(12.dp)
                    .clickable { onVerTodasClick() }
            ) {
                Text(
                    text = "Ver galería →",
                    color = Negro,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.ExtraBold,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                )
            }

            // Indicadores de página en esquina inferior derecha
            if (fotos.size > 1) {
                Row(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(end = 16.dp, bottom = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    fotos.indices.forEach { index ->
                        val seleccionado = pagerState.currentPage == index
                        Box(
                            modifier = Modifier
                                .width(if (seleccionado) 16.dp else 6.dp)
                                .height(6.dp)
                                .clip(CircleShape)
                                .background(if (seleccionado) Dorado else Color.White.copy(alpha = 0.55f))
                        )
                    }
                }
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
        border = BorderStroke(
            width = if (seleccionado) 1.5.dp else 1.dp,
            color = if (seleccionado) Dorado else TextoClaro.copy(alpha = 0.08f)
        ),
        colors = CardDefaults.cardColors(
            containerColor = if (seleccionado) Dorado.copy(alpha = 0.14f) else Superficie,
            disabledContainerColor = Superficie.copy(alpha = 0.45f)
        )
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
                    .clip(if (esCheck) RoundedCornerShape(6.dp) else CircleShape)
                    .background(
                        if (seleccionado) Dorado else Color.Transparent
                    )
                    .then(
                        if (!seleccionado) Modifier.background(
                            TextoClaro.copy(alpha = 0.08f),
                            if (esCheck) RoundedCornerShape(6.dp) else CircleShape
                        ) else Modifier
                    ),
                contentAlignment = Alignment.Center
            ) {
                if (seleccionado) {
                    Icon(
                        Icons.Default.Check,
                        contentDescription = null,
                        tint = Negro,
                        modifier = Modifier.size(14.dp)
                    )
                }
            }

            Spacer(Modifier.width(12.dp))
            Text(
                text = titulo,
                modifier = Modifier.weight(1f),
                fontWeight = if (seleccionado) FontWeight.Bold else FontWeight.Medium,
                color = if (agotado) TextoClaro.copy(alpha = 0.45f) else TextoClaro
            )

            if (agotado) {
                Text(
                    "Agotado",
                    color = Color.White,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier
                        .background(MaterialTheme.colorScheme.error.copy(alpha = 0.85f), RoundedCornerShape(8.dp))
                        .padding(horizontal = 8.dp, vertical = 3.dp)
                )
            } else if (stock != null) {
                val pocasUnidades = stock <= 3
                Text(
                    text = if (pocasUnidades) "¡Quedan $stock!" else "$stock disp.",
                    color = if (pocasUnidades) Dorado else VerdeActivo,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier
                        .background(
                            if (pocasUnidades) Dorado.copy(alpha = 0.18f)
                            else VerdeActivo.copy(alpha = 0.14f),
                            RoundedCornerShape(8.dp)
                        )
                        .padding(horizontal = 8.dp, vertical = 3.dp)
                )
            }
        }
    }
}