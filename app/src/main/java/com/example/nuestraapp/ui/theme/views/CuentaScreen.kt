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

@Composable
fun CuentaScreen(navController: NavController, appState: AppState) {
    val usuario = appState.usuarioActual
    var nombre by remember { mutableStateOf(usuario?.nombre ?: "") }
    var numero by remember { mutableStateOf(usuario?.numero ?: "") }
    var mensaje by remember { mutableStateOf("") }
    var esError by remember { mutableStateOf(false) }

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

            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier.size(80.dp).background(Dorado, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = usuario?.nombre?.firstOrNull()?.uppercase() ?: "?",
                        color = Negro,
                        fontSize = 34.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                Spacer(Modifier.height(8.dp))
                Text(usuario?.nombre ?: "", style = MaterialTheme.typography.titleMedium)
                Text(usuario?.email ?: "", style = MaterialTheme.typography.bodySmall)
            }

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
                        onValueChange = { nombre = it; mensaje = "" },
                        label = { Text("Nombre completo") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = usuario?.email ?: "",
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
                                !validarNumero(numero) -> {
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
                    ) { Text("Guardar cambios") }
                }
            }

            OutlinedButton(
                onClick = {
                    appState.logOut()
                    navController.navigate("login") { popUpTo("menu") { inclusive = true } }
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Cerrar sesión", color = MaterialTheme.colorScheme.error)
            }

            Spacer(Modifier.height(8.dp))
        }
    }
}