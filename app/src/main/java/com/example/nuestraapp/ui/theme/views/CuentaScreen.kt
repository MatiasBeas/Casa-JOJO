package com.example.nuestraapp.ui.theme.views

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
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
import com.example.nuestraapp.utils.validarNumero
import com.google.firebase.auth.FirebaseAuth

@Composable
fun CuentaScreen(navController: NavController, appState: AppState) {
    // 1. Leemos de AppState y de FirebaseAuth al mismo tiempo
    val firebaseUser = remember { FirebaseAuth.getInstance().currentUser }
    val usuario = appState.usuarioActual

    // Detecta si es de Google por AppState o por el proveedor directo de Firebase
    val esGoogle = usuario?.proveedor == "google" ||
            firebaseUser?.providerData?.any { it.providerId == "google.com" } == true

    // 2. Garantizamos valores iniciales inmediatos (nunca quedan vacíos si Firebase tiene sesión)
    val correoMostrar = usuario?.email?.takeIf { it.isNotBlank() } ?: firebaseUser?.email ?: ""
    val nombreInicial = usuario?.nombre?.takeIf { it.isNotBlank() } ?: firebaseUser?.displayName ?: ""
    val numeroInicial = usuario?.numero ?: ""

    var nombre by remember { mutableStateOf(nombreInicial) }
    var numero by remember { mutableStateOf(numeroInicial) }
    var mensaje by remember { mutableStateOf("") }
    var esError by remember { mutableStateOf(false) }

    // 3. Sincroniza en cuanto AppState actualice o si necesitamos restaurar la sesión en memoria
    LaunchedEffect(usuario, firebaseUser) {
        if (usuario != null) {
            if (nombre.isBlank()) nombre = usuario.nombre
            if (numero.isBlank()) numero = usuario.numero
        } else if (firebaseUser != null && esGoogle) {
            // Si AppState estaba vacío pero Firebase sigue activo, lo sincronizamos
            val nomFb = firebaseUser.displayName ?: "Usuario"
            val mailFb = firebaseUser.email ?: ""
            if (nombre.isBlank()) nombre = nomFb
            appState.loginConGoogle(nombre = nomFb, correo = mailFb)
        }
    }

    Scaffold(
        bottomBar = { BarraNavegacion(navController) }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .imePadding()
                .padding(horizontal = 16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Spacer(Modifier.height(4.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "Mi cuenta",
                    style = MaterialTheme.typography.headlineMedium,
                    modifier = Modifier.weight(1f)
                )
                LogoPequeno()
            }

            // Avatar con la primera letra del nombre
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .size(80.dp)
                        .background(Dorado, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = nombre.firstOrNull()?.uppercase() ?: "U",
                        color = Negro,
                        fontSize = 34.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                Spacer(Modifier.height(8.dp))

                Text(
                    text = nombre.ifBlank { "Usuario" },
                    style = MaterialTheme.typography.titleMedium
                )
                Text(
                    text = correoMostrar.ifBlank { "Sin correo" },
                    style = MaterialTheme.typography.bodySmall
                )
            }

            // Formulario de Datos Personales
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Superficie)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        "Datos personales",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary
                    )

                    OutlinedTextField(
                        value = nombre,
                        onValueChange = {
                            nombre = it
                            mensaje = ""
                        },
                        label = { Text("Nombre completo") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = correoMostrar,
                        onValueChange = {},
                        label = { Text("Correo electrónico") },
                        enabled = false,
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = numero,
                        onValueChange = { numero = it; mensaje = "" },
                        label = { Text("Teléfono") },
                        placeholder = { Text("Ej: +56912345678") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        modifier = Modifier.fillMaxWidth()
                    )

                    if (mensaje.isNotEmpty()) {
                        Text(
                            mensaje,
                            color = if (esError) MaterialTheme.colorScheme.error
                            else MaterialTheme.colorScheme.primary
                        )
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
                                    mensaje = "Datos actualizados"
                                }
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Guardar cambios")
                    }
                }
            }

            // Se muestra la opción de cambiar contraseña ÚNICAMENTE para usuarios locales
            if (!esGoogle) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = Superficie)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            "Seguridad",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                        OutlinedButton(
                            onClick = { navController.navigate("validar") },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Cambiar contraseña")
                        }
                    }
                }
            }

            // Botón de Cerrar Sesión
            OutlinedButton(
                onClick = {
                    FirebaseAuth.getInstance().signOut()
                    appState.logOut()
                    navController.navigate("login") {
                        popUpTo("menu") { inclusive = true }
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Cerrar sesión", color = MaterialTheme.colorScheme.error)
            }

            Spacer(Modifier.height(8.dp))
        }
    }
}