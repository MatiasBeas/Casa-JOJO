package com.example.nuestraapp.ui.theme.views

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.nuestraapp.R
import com.example.nuestraapp.data.AppState
import com.example.nuestraapp.ui.theme.theme.Dorado
import com.example.nuestraapp.ui.theme.theme.Negro
import com.example.nuestraapp.ui.theme.theme.Superficie
import com.example.nuestraapp.ui.theme.theme.TextoClaro
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private val VerdeConfirmado = Color(0xFF22C55E)

@Composable
fun RestaurarContraseña(
    navController: NavController,
    appState: AppState,
    correo: String
) {
    var nuevaContraseña by remember { mutableStateOf("") }
    var confirmarContraseña by remember { mutableStateOf("") }
    var mensaje by remember { mutableStateOf("") }
    var error by remember { mutableStateOf("") }
    var errorContraseña by remember { mutableStateOf("") }
    var errorConfirmar by remember { mutableStateOf("") }
    var cargando by remember { mutableStateOf(false) }
    var nuevaContraseñaVisible by remember { mutableStateOf(false) }
    var confirmarVisible by remember { mutableStateOf(false) }

    val scope = rememberCoroutineScope()
    val scrollState = rememberScrollState()

    val coinciden = nuevaContraseña.length >= 4 && nuevaContraseña == confirmarContraseña

    Scaffold(
        containerColor = Negro
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Negro)
                .padding(innerPadding)
                .imePadding()
                .verticalScroll(scrollState)
                .padding(horizontal = 24.dp, vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Barra superior discreta para volver
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = {
                        navController.navigate("login") {
                            popUpTo("login") { inclusive = true }
                        }
                    },
                    modifier = Modifier
                        .size(40.dp)
                        .background(Superficie, CircleShape)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Volver al inicio de sesión",
                        tint = Dorado,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Logo y lema de marca
            Image(
                painter = painterResource(id = R.drawable.logo_jojo),
                contentDescription = "Logo de La Casa JoJo",
                modifier = Modifier.size(125.dp),
                contentScale = ContentScale.Fit
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Almuerzos caseros, listos a tu hora",
                color = TextoClaro.copy(alpha = 0.75f),
                fontSize = 13.sp,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(22.dp))

            // Tarjeta principal del formulario
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                border = BorderStroke(1.dp, Dorado.copy(alpha = 0.35f)),
                colors = CardDefaults.cardColors(containerColor = Superficie)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(22.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "Nueva contraseña",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.ExtraBold,
                        color = Dorado,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = "Crea una clave segura de al menos 4 caracteres para tu cuenta.",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextoClaro.copy(alpha = 0.7f),
                        modifier = Modifier.fillMaxWidth()
                    )

                    // Chip con el correo que se está actualizando
                    if (correo.isNotBlank()) {
                        Spacer(modifier = Modifier.height(12.dp))
                        Surface(
                            color = Negro.copy(alpha = 0.55f),
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, Dorado.copy(alpha = 0.25f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = correo,
                                color = Dorado,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(18.dp))

                    // Campo Nueva Contraseña
                    OutlinedTextField(
                        value = nuevaContraseña,
                        onValueChange = {
                            nuevaContraseña = it
                            error = ""
                            errorContraseña = when {
                                it.isBlank() -> "La contraseña es obligatoria"
                                it.length < 4 -> "Mínimo 4 caracteres"
                                else -> ""
                            }
                            if (confirmarContraseña.isNotEmpty()) {
                                errorConfirmar = if (confirmarContraseña != it) {
                                    "Las contraseñas no coinciden"
                                } else {
                                    ""
                                }
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("Nueva contraseña") },
                        placeholder = { Text("Mínimo 4 caracteres") },
                        leadingIcon = {
                            Icon(
                                Icons.Default.Lock,
                                contentDescription = null,
                                tint = Dorado
                            )
                        },
                        trailingIcon = {
                            IconButton(onClick = { nuevaContraseñaVisible = !nuevaContraseñaVisible }) {
                                Icon(
                                    imageVector = if (nuevaContraseñaVisible)
                                        Icons.Default.Visibility
                                    else
                                        Icons.Default.VisibilityOff,
                                    contentDescription = "Mostrar u ocultar contraseña",
                                    tint = TextoClaro.copy(alpha = 0.7f)
                                )
                            }
                        },
                        isError = errorContraseña.isNotEmpty(),
                        supportingText = {
                            if (errorContraseña.isNotEmpty()) {
                                Text(errorContraseña)
                            }
                        },
                        singleLine = true,
                        visualTransformation = if (nuevaContraseñaVisible)
                            VisualTransformation.None
                        else
                            PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                        shape = RoundedCornerShape(14.dp)
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    // Campo Confirmar Contraseña
                    OutlinedTextField(
                        value = confirmarContraseña,
                        onValueChange = {
                            confirmarContraseña = it
                            error = ""
                            errorConfirmar = when {
                                it.isBlank() -> "Confirma tu contraseña"
                                it != nuevaContraseña -> "Las contraseñas no coinciden"
                                else -> ""
                            }
                        },
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("Confirmar contraseña") },
                        placeholder = { Text("Repite tu nueva contraseña") },
                        leadingIcon = {
                            Icon(
                                imageVector = if (coinciden) Icons.Default.CheckCircle else Icons.Default.Lock,
                                contentDescription = null,
                                tint = if (coinciden) VerdeConfirmado else Dorado
                            )
                        },
                        trailingIcon = {
                            IconButton(onClick = { confirmarVisible = !confirmarVisible }) {
                                Icon(
                                    imageVector = if (confirmarVisible)
                                        Icons.Default.Visibility
                                    else
                                        Icons.Default.VisibilityOff,
                                    contentDescription = "Mostrar u ocultar contraseña",
                                    tint = TextoClaro.copy(alpha = 0.7f)
                                )
                            }
                        },
                        isError = errorConfirmar.isNotEmpty(),
                        supportingText = {
                            if (errorConfirmar.isNotEmpty()) {
                                Text(errorConfirmar)
                            } else if (coinciden) {
                                Text(
                                    "Las contraseñas coinciden",
                                    color = VerdeConfirmado
                                )
                            }
                        },
                        singleLine = true,
                        visualTransformation = if (confirmarVisible)
                            VisualTransformation.None
                        else
                            PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                        shape = RoundedCornerShape(14.dp)
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    // Banner de error general
                    if (error.isNotEmpty()) {
                        Surface(
                            color = MaterialTheme.colorScheme.error.copy(alpha = 0.15f),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = error,
                                color = MaterialTheme.colorScheme.error,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Medium,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                    }

                    // Banner de éxito
                    if (mensaje.isNotEmpty()) {
                        Surface(
                            color = VerdeConfirmado.copy(alpha = 0.16f),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = mensaje,
                                color = VerdeConfirmado,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                    }

                    // Botón principal dorado
                    Button(
                        onClick = {
                            error = ""
                            mensaje = ""

                            when {
                                nuevaContraseña.isBlank() || confirmarContraseña.isBlank() ->
                                    error = "Completa ambos campos para continuar"

                                nuevaContraseña.length < 4 ->
                                    error = "La contraseña debe tener al menos 4 caracteres"

                                nuevaContraseña != confirmarContraseña ->
                                    error = "Las contraseñas no coinciden"

                                else -> {
                                    scope.launch {
                                        cargando = true
                                        try {
                                            val cambiada = appState.cambiarContraseña(
                                                correo = correo,
                                                nuevaContraseña = nuevaContraseña
                                            )

                                            if (cambiada) {
                                                mensaje = "Contraseña actualizada. Redirigiendo..."
                                                nuevaContraseña = ""
                                                confirmarContraseña = ""
                                                delay(900)
                                                navController.navigate("login") {
                                                    popUpTo("login") { inclusive = true }
                                                }
                                            } else {
                                                error = "No puedes usar la misma contraseña anterior o el correo no existe"
                                            }
                                        } catch (e: Exception) {
                                            error = "Ocurrió un error al actualizar la contraseña"
                                        } finally {
                                            cargando = false
                                        }
                                    }
                                }
                            }
                        },
                        enabled = !cargando,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Dorado,
                            contentColor = Negro
                        )
                    ) {
                        if (cargando) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                color = Negro,
                                strokeWidth = 2.dp
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text("Actualizando...", fontWeight = FontWeight.Bold)
                        } else {
                            Text(
                                "Guardar nueva contraseña",
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 15.sp
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            TextButton(
                onClick = {
                    navController.navigate("login") {
                        popUpTo("login") { inclusive = true }
                    }
                }
            ) {
                Text(
                    text = "Volver a iniciar sesión",
                    color = Dorado,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}