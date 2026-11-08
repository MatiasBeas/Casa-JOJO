package com.example.nuestraapp.ui.theme.views

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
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
fun RestaurarContraseña(navController: NavController,appState: AppState,correo: String) {

    var nuevaContraseña by remember { mutableStateOf("") }
    var confirmarContraseña by remember { mutableStateOf("") }
    var mensaje by remember { mutableStateOf("") }
    var error by remember { mutableStateOf("") }
    var errorContraseña by remember { mutableStateOf("") }
    var cargando by remember { mutableStateOf(false) }
    var errorConfirmar by remember { mutableStateOf("") }
    var confirmarContraseñaEnfocada by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    var nuevaContraseñaEnfocada by remember { mutableStateOf(false) }
    var nuevaContraseñaVisible by remember { mutableStateOf(false) }
    var confirmarVisible by remember { mutableStateOf(false) }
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
                modifier = Modifier
                    .fillMaxSize(),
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
                        text = "Cambiar Contraseña",
                        modifier = Modifier.fillMaxWidth(),
                        textAlign = TextAlign.Start
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    OutlinedTextField(
                        value = nuevaContraseña,
                        onValueChange = {
                            nuevaContraseña = it
                            errorContraseña = when {
                                it.isBlank() -> "La contraseña es obligatoria"
                                it.length < 4 -> "La contraseña debe tener al menos 4 caracteres"
                                else -> ""
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .onFocusChanged {
                                nuevaContraseñaEnfocada = it.isFocused

                                if (it.isFocused && nuevaContraseña.isBlank()) {
                                    errorContraseña = "La contraseña es obligatoria"
                                }
                            },
                        isError = errorContraseña.isNotEmpty(),
                        supportingText = {
                            if (errorContraseña.isNotEmpty()) {
                                Text(errorContraseña)
                            }
                        },
                        placeholder = { Text("Tu Contraseña") },
                        singleLine = true,
                        visualTransformation = if (nuevaContraseñaVisible)
                            VisualTransformation.None
                        else
                            PasswordVisualTransformation(),
                        trailingIcon = {
                            IconButton(onClick = {
                                nuevaContraseñaVisible = !nuevaContraseñaVisible
                            }) {
                                Icon(
                                    imageVector = if (nuevaContraseñaVisible)
                                        Icons.Default.Visibility
                                    else
                                        Icons.Default.VisibilityOff,
                                    contentDescription = "Mostrar u ocultar contraseña"
                                )
                            }
                        },
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Password
                        ),
                        shape = RoundedCornerShape(12.dp)
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedTextField(
                        value = confirmarContraseña,
                        onValueChange = {
                            confirmarContraseña = it

                            errorConfirmar = when {
                                it.isBlank() -> "Confirma tu contraseña"
                                it != nuevaContraseña -> "Las contraseñas no coinciden"
                                else -> ""
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .onFocusChanged {
                                confirmarContraseñaEnfocada = it.isFocused

                                if (it.isFocused && confirmarContraseña.isBlank()) {
                                    errorConfirmar = "Reescribir contraseña obligatorio"
                                }
                            },
                        isError = errorConfirmar.isNotEmpty(),
                        supportingText = {
                            if (errorConfirmar.isNotEmpty()) {
                                Text(errorConfirmar)
                            }
                        },
                        placeholder = { Text("Repite tu contraseña") },
                        singleLine = true,
                        visualTransformation = if (confirmarVisible)
                            VisualTransformation.None
                        else
                            PasswordVisualTransformation(),
                        trailingIcon = {
                            IconButton(onClick = {
                                confirmarVisible = !confirmarVisible
                            }) {
                                Icon(
                                    imageVector = if (confirmarVisible)
                                        Icons.Default.Visibility
                                    else
                                        Icons.Default.VisibilityOff,
                                    contentDescription = "Mostrar u ocultar contraseña"
                                )
                            }
                        },
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Password
                        ),
                        shape = RoundedCornerShape(12.dp)
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Button(
                        onClick = {
                            error = ""
                            mensaje = ""

                            when {
                                nuevaContraseña.isBlank() ->
                                    error =
                                        "No pueden haber campos vacios, por favor ingrese una contraseña"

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
                                                mensaje = "Contraseña actualizada correctamente"
                                                nuevaContraseña = ""
                                                confirmarContraseña = ""
                                                navController.navigate("login")
                                            } else {
                                                error =
                                                    "No puede usar la misma contraseña, intente con otra"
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
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            if (cargando) "Actualizando..."
                            else "Cambiar contraseña"
                        )
                    }

                    if (error.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = error,
                            color = MaterialTheme.colorScheme.error
                        )
                    }

                    if (mensaje.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(text = mensaje)
                    }
                    Spacer(modifier = Modifier.height(8.dp))

                    TextButton(onClick = { navController.navigate("login") }) {
                        Text(text = "Volver a iniciar sesión", color = Dorado)
                    }
                }
            }
        }
    }
}




