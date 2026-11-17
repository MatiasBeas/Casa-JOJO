package com.example.nuestraapp.ui.theme.views

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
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
import com.example.nuestraapp.ui.theme.theme.DoradoOscuro
import com.example.nuestraapp.ui.theme.theme.Negro
import com.example.nuestraapp.ui.theme.theme.Superficie
import com.example.nuestraapp.ui.theme.theme.TextoClaro
import com.example.nuestraapp.utils.correoValido
import com.example.nuestraapp.utils.validarNumero
import kotlinx.coroutines.launch

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun RegistroScreen(navController: NavController, appState: AppState) {
    var nombre by remember { mutableStateOf("") }
    var correo by remember { mutableStateOf("") }
    var numero by remember { mutableStateOf("") }
    var contraseña by remember { mutableStateOf("") }
    var confirmarContraseña by remember { mutableStateOf("") }
    var error by remember { mutableStateOf("") }
    var errorNombre by remember { mutableStateOf("") }
    var errorCorreo by remember { mutableStateOf("") }
    var errorNumero by remember { mutableStateOf("") }
    var errorContraseña by remember { mutableStateOf("") }
    var errorConfirmar by remember { mutableStateOf("") }
    var pestañaSeleccionada by remember { mutableStateOf("registro") }
    var contraseñaEnfocada by remember { mutableStateOf(false) }
    var confirmarContraseñaEnfocada by remember { mutableStateOf(false) }
    var correoEnfocado by remember { mutableStateOf(false) }
    var numeroEnfocado by remember { mutableStateOf(false) }
    var nombreEnfocado by remember { mutableStateOf(false) }
    var contraseñaVisible by remember { mutableStateOf(false) }
    var confirmarVisible by remember { mutableStateOf(false) }

    // Controladores de foco, desplazamiento y teclado
    val focusNombre = remember { FocusRequester() }
    val focusCorreo = remember { FocusRequester() }
    val focusNumero = remember { FocusRequester() }
    val focusContraseña = remember { FocusRequester() }
    val focusConfirmar = remember { FocusRequester() }

    val bringNombre = remember { BringIntoViewRequester() }
    val bringCorreo = remember { BringIntoViewRequester() }
    val bringNumero = remember { BringIntoViewRequester() }
    val bringContraseña = remember { BringIntoViewRequester() }
    val bringConfirmar = remember { BringIntoViewRequester() }

    val keyboardController = LocalSoftwareKeyboardController.current
    val scope = rememberCoroutineScope()

    fun enfocarCampo(focus: FocusRequester, bring: BringIntoViewRequester) {
        scope.launch { bring.bringIntoView() }
        focus.requestFocus()
        keyboardController?.show()
    }

    Scaffold(
        containerColor = Negro,
        contentWindowInsets = WindowInsets.safeDrawing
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
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {

                Image(
                    painter = painterResource(id = R.drawable.logo_jojo),
                    contentDescription = "Logo de La Casa JoJo",
                    modifier = Modifier.size(150.dp),
                    contentScale = ContentScale.Fit
                )
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = "Almuerzos caseros, listos a tu hora",
                    color = TextoClaro,
                    fontSize = 15.sp
                )
                Spacer(modifier = Modifier.height(8.dp))

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            color = Superficie,
                            shape = RoundedCornerShape(20.dp)
                        )
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(Superficie),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        TextButton(
                            onClick = {
                                pestañaSeleccionada = "login"
                                navController.popBackStack()
                            },
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(12.dp))
                                .background(
                                    if (pestañaSeleccionada == "login") DoradoOscuro else Superficie
                                )
                        ) {
                            Text(
                                text = "Iniciar sesión",
                                color = if (pestañaSeleccionada == "login") Negro else TextoClaro
                            )
                        }

                        VerticalDivider(
                            modifier = Modifier.height(28.dp),
                            color = TextoClaro
                        )

                        TextButton(
                            onClick = { pestañaSeleccionada = "registro" },
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(12.dp))
                                .background(
                                    if (pestañaSeleccionada == "registro") DoradoOscuro else Superficie
                                )
                        ) {
                            Text(
                                text = "Registrarse",
                                color = if (pestañaSeleccionada == "registro") Negro else TextoClaro
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = "Nombre",
                        textAlign = TextAlign.Start,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedTextField(
                        value = nombre,
                        onValueChange = {
                            nombre = it
                            error = ""
                            errorNombre = when {
                                it.isBlank() -> "El nombre es obligatorio"
                                !it.matches(Regex("[a-zA-ZáéíóúÁÉÍÓÚñÑ ]+")) ->
                                    "El nombre solo debe contener letras"
                                else -> ""
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .bringIntoViewRequester(bringNombre)
                            .focusRequester(focusNombre)
                            .onFocusChanged {
                                nombreEnfocado = it.isFocused
                                if (it.isFocused && nombre.isBlank()) {
                                    errorNombre = "El nombre es obligatorio"
                                }
                            },
                        isError = errorNombre.isNotEmpty(),
                        supportingText = {
                            if (errorNombre.isNotEmpty()) {
                                Text(errorNombre)
                            }
                        },
                        placeholder = { Text("Ej: Juan Perez") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Text
                        ),
                        shape = RoundedCornerShape(12.dp)
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = "Correo Electronico",
                        textAlign = TextAlign.Start,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = correo,
                        onValueChange = {
                            correo = it
                            error = ""
                            errorCorreo = when {
                                it.isBlank() -> "El correo es obligatorio"
                                !correoValido(it) -> "El formato de correo no es válido, solo usar [A-Za-z0-9._%+-]"
                                else -> ""
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .bringIntoViewRequester(bringCorreo)
                            .focusRequester(focusCorreo)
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
                        placeholder = { Text("Ej: Juanperez@correo.cl") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                        shape = RoundedCornerShape(12.dp)
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = "Numero de Telefono",
                        textAlign = TextAlign.Start,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = numero,
                        onValueChange = {
                            numero = it
                            error = ""
                            errorNumero = when {
                                it.isBlank() -> "El número es obligatorio"
                                !validarNumero(it) -> "El número debe tener el formato +56912345678"
                                else -> ""
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .bringIntoViewRequester(bringNumero)
                            .focusRequester(focusNumero)
                            .onFocusChanged {
                                numeroEnfocado = it.isFocused
                                if (it.isFocused && numero.isBlank()) {
                                    errorNumero = "El número es obligatorio"
                                }
                            },
                        isError = errorNumero.isNotEmpty(),
                        supportingText = {
                            if (errorNumero.isNotEmpty()) {
                                Text(errorNumero)
                            }
                        },
                        placeholder = { Text("Ej: +56912345678") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        shape = RoundedCornerShape(12.dp)
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = "Contraseña",
                        textAlign = TextAlign.Start,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = contraseña,
                        onValueChange = {
                            contraseña = it
                            error = ""
                            errorContraseña = when {
                                it.isBlank() -> "La contraseña es obligatoria"
                                it.length < 4 -> "La contraseña debe tener al menos 4 caracteres"
                                else -> ""
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .bringIntoViewRequester(bringContraseña)
                            .focusRequester(focusContraseña)
                            .onFocusChanged {
                                contraseñaEnfocada = it.isFocused
                                if (it.isFocused && contraseña.isBlank()) {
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
                        visualTransformation = if (contraseñaVisible)
                            VisualTransformation.None
                        else
                            PasswordVisualTransformation(),
                        trailingIcon = {
                            IconButton(onClick = {
                                contraseñaVisible = !contraseñaVisible
                            }) {
                                Icon(
                                    imageVector = if (contraseñaVisible)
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

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = "Confirmar Contraseña",
                        textAlign = TextAlign.Start,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = confirmarContraseña,
                        onValueChange = {
                            confirmarContraseña = it
                            error = ""
                            errorConfirmar = when {
                                it.isBlank() -> "Confirma tu contraseña"
                                it != contraseña -> "Las contraseñas no coinciden"
                                else -> ""
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .bringIntoViewRequester(bringConfirmar)
                            .focusRequester(focusConfirmar)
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
                    Spacer(modifier = Modifier.height(8.dp))
                    if (error.isNotEmpty()) {
                        Text(error, color = MaterialTheme.colorScheme.error)
                        Spacer(Modifier.height(2.dp))
                    }
                    Button(
                        onClick = {
                            val nombreLimpio = nombre.trim()
                            val correoLimpio = correo.trim()
                            val numeroLimpio = numero.trim()

                            when {
                                nombreLimpio.isBlank() -> {
                                    errorNombre = "El nombre es obligatorio"
                                    error = "Todos los campos son obligatorios"
                                    enfocarCampo(focusNombre, bringNombre)
                                }

                                !nombreLimpio.matches(Regex("[a-zA-ZáéíóúÁÉÍÓÚñÑ ]+")) -> {
                                    errorNombre = "El nombre solo debe contener letras"
                                    error = ""
                                    enfocarCampo(focusNombre, bringNombre)
                                }

                                correoLimpio.isBlank() -> {
                                    errorCorreo = "El correo es obligatorio"
                                    error = "Todos los campos son obligatorios"
                                    enfocarCampo(focusCorreo, bringCorreo)
                                }

                                !correoValido(correoLimpio) -> {
                                    errorCorreo = "El formato de correo no es válido"
                                    error = ""
                                    enfocarCampo(focusCorreo, bringCorreo)
                                }

                                numeroLimpio.isBlank() -> {
                                    errorNumero = "El número es obligatorio"
                                    error = "Todos los campos son obligatorios"
                                    enfocarCampo(focusNumero, bringNumero)
                                }

                                !validarNumero(numeroLimpio) -> {
                                    errorNumero = "El número debe tener el formato +56912345678"
                                    error = ""
                                    enfocarCampo(focusNumero, bringNumero)
                                }

                                contraseña.isBlank() -> {
                                    errorContraseña = "La contraseña es obligatoria"
                                    error = "Todos los campos son obligatorios"
                                    enfocarCampo(focusContraseña, bringContraseña)
                                }

                                contraseña.length < 4 -> {
                                    errorContraseña = "La contraseña debe tener al menos 4 caracteres"
                                    error = ""
                                    enfocarCampo(focusContraseña, bringContraseña)
                                }

                                confirmarContraseña.isBlank() -> {
                                    errorConfirmar = "Confirma tu contraseña"
                                    error = "Todos los campos son obligatorios"
                                    enfocarCampo(focusConfirmar, bringConfirmar)
                                }

                                contraseña != confirmarContraseña -> {
                                    errorConfirmar = "Las contraseñas no coinciden"
                                    error = ""
                                    enfocarCampo(focusConfirmar, bringConfirmar)
                                }

                                !appState.registrarUsuario(
                                    correoLimpio,
                                    contraseña,
                                    numeroLimpio,
                                    nombreLimpio
                                ) -> {
                                    errorCorreo = "Este correo ya está registrado"
                                    error = "El correo ya está registrado. Inicia sesión o recupera tu contraseña"
                                    enfocarCampo(focusCorreo, bringCorreo)
                                }

                                else -> {
                                    error = ""
                                    navController.popBackStack()
                                }
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Crear Cuenta")
                    }
                }
            }
        }
    }
}