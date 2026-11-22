package com.example.nuestraapp.ui.theme.views

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.nuestraapp.data.AppState
import com.example.nuestraapp.ui.theme.theme.Dorado
import com.example.nuestraapp.ui.theme.theme.Negro
import com.example.nuestraapp.ui.theme.theme.Superficie
import com.example.nuestraapp.ui.theme.theme.TextoClaro
import com.example.nuestraapp.utils.validarNumero
import com.google.firebase.auth.FirebaseAuth

private val VerdeActivo = Color(0xFF22C55E)

@Composable
fun CuentaScreen(navController: NavController, appState: AppState) {
    val firebaseUser = remember { FirebaseAuth.getInstance().currentUser }
    val usuario = appState.usuarioActual

    val esGoogle = usuario?.proveedor == "google" ||
            firebaseUser?.providerData?.any { it.providerId == "google.com" } == true

    val correoMostrar = usuario?.email?.takeIf { it.isNotBlank() } ?: firebaseUser?.email ?: ""
    val nombreInicial = usuario?.nombre?.takeIf { it.isNotBlank() } ?: firebaseUser?.displayName ?: ""
    val numeroInicial = usuario?.numero ?: ""

    var nombre by remember { mutableStateOf(nombreInicial) }
    var numero by remember { mutableStateOf(numeroInicial) }
    var mensaje by remember { mutableStateOf("") }
    var esError by remember { mutableStateOf(false) }
    var mostrarConfirmacionSalir by remember { mutableStateOf(false) }

    LaunchedEffect(usuario, firebaseUser) {
        if (usuario != null) {
            if (nombre.isBlank()) nombre = usuario.nombre
            if (numero.isBlank()) numero = usuario.numero
        } else if (firebaseUser != null && esGoogle) {
            val nomFb = firebaseUser.displayName ?: "Usuario"
            val mailFb = firebaseUser.email ?: ""
            if (nombre.isBlank()) nombre = nomFb
            appState.loginConGoogle(nombre = nomFb, correo = mailFb)
        }
    }

    if (mostrarConfirmacionSalir) {
        AlertDialog(
            onDismissRequest = { mostrarConfirmacionSalir = false },
            containerColor = Superficie,
            title = { Text("¿Cerrar sesión?", fontWeight = FontWeight.Bold) },
            text = { Text("Tendrás que volver a ingresar para hacer o revisar tus pedidos.") },
            confirmButton = {
                Button(
                    onClick = {
                        mostrarConfirmacionSalir = false
                        FirebaseAuth.getInstance().signOut()
                        appState.logOut()
                        navController.navigate("login") {
                            popUpTo("menu") { inclusive = true }
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    Text("Cerrar sesión", color = Color.White, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { mostrarConfirmacionSalir = false }) {
                    Text("Cancelar", color = Dorado)
                }
            }
        )
    }

    Scaffold(
        containerColor = Negro,
        bottomBar = { BarraNavegacion(navController) }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .imePadding()
                .padding(horizontal = 16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Spacer(Modifier.height(14.dp))

            // Encabezado unificado
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Mi cuenta",
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text(
                        text = "Gestiona tus datos de retiro",
                        fontSize = 13.sp,
                        color = Dorado
                    )
                }
                LogoPequeno()
            }

            // Tarjeta de presentación con Avatar
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                border = BorderStroke(1.dp, Dorado.copy(alpha = 0.35f)),
                colors = CardDefaults.cardColors(containerColor = Superficie)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 20.dp, horizontal = 16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .size(76.dp)
                            .background(Dorado, CircleShape)
                            .border(2.dp, Dorado.copy(alpha = 0.4f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = nombre.firstOrNull()?.uppercase() ?: "U",
                            color = Negro,
                            fontSize = 32.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }

                    Spacer(Modifier.height(10.dp))

                    Text(
                        text = nombre.ifBlank { "Usuario" },
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.ExtraBold,
                        color = TextoClaro
                    )

                    Text(
                        text = correoMostrar.ifBlank { "Sin correo" },
                        style = MaterialTheme.typography.bodySmall,
                        color = TextoClaro.copy(alpha = 0.7f)
                    )

                    Spacer(Modifier.height(8.dp))

                    Surface(
                        color = Dorado.copy(alpha = 0.15f),
                        shape = RoundedCornerShape(20.dp),
                        border = BorderStroke(1.dp, Dorado.copy(alpha = 0.35f))
                    ) {
                        Text(
                            text = if (esGoogle) "Conectado con Google" else "Cuenta La Casa JoJo",
                            color = Dorado,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                        )
                    }
                }
            }

            // Formulario de Datos Personales
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                border = BorderStroke(1.dp, TextoClaro.copy(alpha = 0.08f)),
                colors = CardDefaults.cardColors(containerColor = Superficie)
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Datos personales",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = Dorado
                    )

                    OutlinedTextField(
                        value = nombre,
                        onValueChange = {
                            nombre = it
                            mensaje = ""
                        },
                        label = { Text("Nombre completo") },
                        leadingIcon = {
                            Icon(Icons.Default.Person, contentDescription = null, tint = Dorado)
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = correoMostrar,
                        onValueChange = {},
                        label = { Text("Correo electrónico") },
                        leadingIcon = {
                            Icon(
                                Icons.Default.Email,
                                contentDescription = null,
                                tint = TextoClaro.copy(alpha = 0.5f)
                            )
                        },
                        enabled = false,
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = numero,
                        onValueChange = {
                            numero = it
                            mensaje = ""
                        },
                        label = { Text("Teléfono de contacto") },
                        placeholder = { Text("Ej: +56912345678") },
                        leadingIcon = {
                            Icon(Icons.Default.Phone, contentDescription = null, tint = Dorado)
                        },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    )

                    if (mensaje.isNotEmpty()) {
                        Surface(
                            color = if (esError) MaterialTheme.colorScheme.error.copy(alpha = 0.15f)
                            else VerdeActivo.copy(alpha = 0.16f),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = mensaje,
                                color = if (esError) MaterialTheme.colorScheme.error else VerdeActivo,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp)
                            )
                        }
                    }

                    Button(
                        onClick = {
                            when {
                                nombre.isBlank() -> {
                                    esError = true
                                    mensaje = "El nombre no puede estar vacío"
                                }
                                numero.isNotBlank() && !validarNumero(numero) -> {
                                    esError = true
                                    mensaje = "El número debe tener el formato +56912345678"
                                }
                                else -> {
                                    appState.actualizarPerfil(nombre.trim(), numero.trim())
                                    esError = false
                                    mensaje = "Datos actualizados correctamente"
                                }
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Dorado,
                            contentColor = Negro
                        )
                    ) {
                        Text(
                            text = "Guardar cambios",
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 15.sp
                        )
                    }
                }
            }

            // Seguridad (solo cuentas locales)
            if (!esGoogle) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    border = BorderStroke(1.dp, TextoClaro.copy(alpha = 0.08f)),
                    colors = CardDefaults.cardColors(containerColor = Superficie)
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "Seguridad",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = Dorado
                        )
                        Text(
                            text = "Actualiza tu clave de acceso cuando lo necesites.",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextoClaro.copy(alpha = 0.65f)
                        )
                        OutlinedButton(
                            onClick = {
                                if (correoMostrar.isNotBlank()) {
                                    navController.navigate("restaurar/$correoMostrar")
                                } else {
                                    navController.navigate("validar")
                                }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(46.dp),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, Dorado.copy(alpha = 0.55f))
                        ) {
                            Icon(
                                Icons.Default.Lock,
                                contentDescription = null,
                                tint = Dorado,
                                modifier = Modifier.size(17.dp)
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = "Cambiar contraseña",
                                color = Dorado,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            // Botón de Cerrar Sesión
            OutlinedButton(
                onClick = { mostrarConfirmacionSalir = true },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.65f))
            ) {
                Icon(
                    Icons.AutoMirrored.Filled.Logout,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.error,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    text = "Cerrar sesión",
                    color = MaterialTheme.colorScheme.error,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(Modifier.height(16.dp))
        }
    }
}