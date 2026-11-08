
package com.example.nuestraapp.ui.theme.views

import android.util.Patterns
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.nuestraapp.R
import com.example.nuestraapp.data.AppState
import com.example.nuestraapp.ui.theme.theme.Dorado
import com.example.nuestraapp.ui.theme.theme.Negro
import com.example.nuestraapp.ui.theme.theme.Superficie
import com.example.nuestraapp.ui.theme.theme.TextoClaro
import kotlinx.coroutines.launch

@Composable
fun ValidarCorreo(
    navController: NavController,
    appState: AppState
) {
    var correo by remember { mutableStateOf("") }
    var error by remember { mutableStateOf("") }
    var errorCorreo by remember { mutableStateOf("") }
    var mensaje by remember { mutableStateOf("") }
    var cargando by remember { mutableStateOf(false) }
    var correoEnfocado by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    Scaffold(
        containerColor = Negro
    ) { innerPadding ->

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Negro)
                .padding(innerPadding)
                .padding(horizontal = 24.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Image(
                    painter = painterResource(id = R.drawable.logo_jojo),
                    contentDescription = "Logo de La Casa JoJo",
                    modifier = Modifier.size(200.dp),
                    contentScale = ContentScale.Fit
                )

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = "Almuerzos caseros, listos a tu hora",
                    color = TextoClaro,
                    fontSize = 15.sp
                )

                Spacer(modifier = Modifier.height(16.dp))

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Superficie,
                            RoundedCornerShape(25.dp)
                        )
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "Recuperar contraseña",
                        modifier = Modifier.fillMaxWidth(),
                        textAlign = TextAlign.Start
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedTextField(
                        value = correo,
                        onValueChange = {
                            correo = it
                            errorCorreo = when {
                                it.isBlank() -> "El correo es obligatorio"
                                else -> ""
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .onFocusChanged {
                                correoEnfocado = it.isFocused

                                if (it.isFocused && correo.isBlank()) {
                                    errorCorreo = "El correo es obligatorio"
                                }
                            },
                        isError = errorCorreo.isNotEmpty(),
                        supportingText = {
                            if (errorCorreo.isNotEmpty()) {
                                Text(errorCorreo)
                            }
                        },
                        placeholder = {Text("Ingresar Correo")},
                        singleLine = true,

                        shape = RoundedCornerShape(12.dp)
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Button(
                        onClick = {
                            val correoIngresado = correo.trim()

                            when {
                                correoIngresado.isBlank() -> {
                                    error = "Campo obligatorio, Por favor ingrese un correo"
                                }

                                !Patterns.EMAIL_ADDRESS
                                    .matcher(correoIngresado)
                                    .matches() -> {
                                    error = "Ingrese un correo válido"
                                }

                                else -> {
                                    scope.launch {
                                        cargando = true
                                        error = ""
                                        mensaje = ""

                                        try {
                                            val existe = appState.validarCorreoRecuperacion(
                                                correo.trim()
                                            )

                                            if (existe) {
                                                navController.navigate("restaurar/${correo.trim()}")
                                            } else {
                                                error = "No existe una cuenta con ese correo."
                                            }
                                        } catch (e: Exception) {
                                            error = "No se pudo consultar el correo."
                                        } finally {
                                            cargando = false
                                        }
                                    }
                                }

                            }
                        },
                        enabled = !cargando,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            if (cargando) "Comprobando..."
                            else "Cambiar contraseña"
                        )
                    }

                    if (error.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = error,
                            color = MaterialTheme.colorScheme.error,
                            fontSize = 13.sp
                        )
                    }

                    if (mensaje.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = mensaje,
                            fontSize = 13.sp
                        )
                    }

                    TextButton(onClick = { navController.popBackStack()
                    },modifier = Modifier.fillMaxWidth()) {
                        Text(text = "Volver a iniciar sesión", color = Dorado,
                            textAlign = TextAlign.Start,
                            modifier = Modifier.fillMaxWidth())
                    }

                }
            }
        }
    }
}
