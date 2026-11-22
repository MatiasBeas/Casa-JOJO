package com.example.nuestraapp.ui.theme.views

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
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
import com.example.nuestraapp.utils.correoValido
import com.example.nuestraapp.utils.validarNumero
import kotlinx.coroutines.launch

private val VerdeValido = Color(0xFF22C55E)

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

    var contraseñaVisible by remember { mutableStateOf(false) }
    var confirmarVisible by remember { mutableStateOf(false) }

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

    val coinciden = contraseña.length >= 4 && contraseña == confirmarContraseña

    fun enfocarCampo(focus: FocusRequester, bring: BringIntoViewRequester) {
        scope.launch { bring.bringIntoView() }
        focus.requestFocus()
        keyboardController?.show()
    }

    Scaffold(
        containerColor = Negro
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Negro)
                .padding(innerPadding)
                .imePadding()
                .padding(horizontal = 24.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Spacer(modifier = Modifier.height(16.dp))

            // Logo y lema
            Image(
                painter = painterResource(id = R.drawable.logo_jojo),
                contentDescription = "Logo de La Casa JoJo",
                modifier = Modifier.size(120.dp),
                contentScale = ContentScale.Fit
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = "Almuerzos caseros, listos a tu hora",
                color = TextoClaro.copy(alpha = 0.75f),
                fontSize = 14.sp,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(18.dp))

            // Tarjeta principal de registro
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
                    // Selector segmentado Iniciar sesión / Registrarse
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Negro.copy(alpha = 0.6f), RoundedCornerShape(14.dp))
                            .padding(4.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Button(
                            onClick = { navController.popBackStack() },
                            modifier = Modifier
                                .weight(1f)
                                .height(40.dp),
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color.Transparent,
                                contentColor = TextoClaro.copy(alpha = 0.75f)
                            ),
                            elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp)
                        ) {
                            Text(
                                text = "Iniciar sesión",
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 13.sp
                            )
                        }

                        Button(
                            onClick = { },
                            modifier = Modifier
                                .weight(1f)
                                .height(40.dp),
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Dorado,
                                contentColor = Negro
                            ),
                            elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp)
                        ) {
                            Text(
                                text = "Registrarse",
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 13.sp
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(18.dp))

                    // Campo Nombre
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
                        label = { Text("Nombre completo") },
                        placeholder = { Text("Ej: Juan Pérez") },
                        leadingIcon = {
                            Icon(Icons.Default.Person, contentDescription = null, tint = Dorado)
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .bringIntoViewRequester(bringNombre)
                            .focusRequester(focusNombre),
                        isError = errorNombre.isNotEmpty(),
                        supportingText = {
                            if (errorNombre.isNotEmpty()) Text(errorNombre)
                        },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Text,
                            imeAction = ImeAction.Next
                        ),
                        shape = RoundedCornerShape(14.dp)
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    // Campo Correo
                    OutlinedTextField(
                        value = correo,
                        onValueChange = {
                            correo = it
                            error = ""
                            errorCorreo = when {
                                it.isBlank() -> "El correo es obligatorio"
                                !correoValido(it) -> "Formato inválido (ej: juan@correo.cl)"
                                else -> ""
                            }
                        },
                        label = { Text("Correo electrónico") },
                        placeholder = { Text("Ej: juanperez@correo.cl") },
                        leadingIcon = {
                            Icon(Icons.Default.Email, contentDescription = null, tint = Dorado)
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .bringIntoViewRequester(bringCorreo)
                            .focusRequester(focusCorreo),
                        isError = errorCorreo.isNotEmpty(),
                        supportingText = {
                            if (errorCorreo.isNotEmpty()) Text(errorCorreo)
                        },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Email,
                            imeAction = ImeAction.Next
                        ),
                        shape = RoundedCornerShape(14.dp)
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    // Campo Teléfono
                    OutlinedTextField(
                        value = numero,
                        onValueChange = {
                            numero = it
                            error = ""
                            errorNumero = when {
                                it.isBlank() -> "El número es obligatorio"
                                !validarNumero(it) -> "Formato requerido: +56912345678"
                                else -> ""
                            }
                        },
                        label = { Text("Teléfono celular") },
                        placeholder = { Text("Ej: +56912345678") },
                        leadingIcon = {
                            Icon(Icons.Default.Phone, contentDescription = null, tint = Dorado)
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .bringIntoViewRequester(bringNumero)
                            .focusRequester(focusNumero),
                        isError = errorNumero.isNotEmpty(),
                        supportingText = {
                            if (errorNumero.isNotEmpty()) Text(errorNumero)
                        },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Phone,
                            imeAction = ImeAction.Next
                        ),
                        shape = RoundedCornerShape(14.dp)
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    // Campo Contraseña
                    OutlinedTextField(
                        value = contraseña,
                        onValueChange = {
                            contraseña = it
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
                        label = { Text("Contraseña") },
                        placeholder = { Text("Mínimo 4 caracteres") },
                        leadingIcon = {
                            Icon(Icons.Default.Lock, contentDescription = null, tint = Dorado)
                        },
                        trailingIcon = {
                            IconButton(onClick = { contraseñaVisible = !contraseñaVisible }) {
                                Icon(
                                    imageVector = if (contraseñaVisible)
                                        Icons.Default.Visibility
                                    else
                                        Icons.Default.VisibilityOff,
                                    contentDescription = "Mostrar u ocultar contraseña",
                                    tint = TextoClaro.copy(alpha = 0.7f)
                                )
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .bringIntoViewRequester(bringContraseña)
                            .focusRequester(focusContraseña),
                        isError = errorContraseña.isNotEmpty(),
                        supportingText = {
                            if (errorContraseña.isNotEmpty()) Text(errorContraseña)
                        },
                        singleLine = true,
                        visualTransformation = if (contraseñaVisible)
                            VisualTransformation.None
                        else
                            PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Password,
                            imeAction = ImeAction.Next
                        ),
                        shape = RoundedCornerShape(14.dp)
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    // Campo Confirmar Contraseña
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
                        label = { Text("Confirmar contraseña") },
                        placeholder = { Text("Repite tu contraseña") },
                        leadingIcon = {
                            Icon(
                                imageVector = if (coinciden) Icons.Default.CheckCircle else Icons.Default.Lock,
                                contentDescription = null,
                                tint = if (coinciden) VerdeValido else Dorado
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
                        modifier = Modifier
                            .fillMaxWidth()
                            .bringIntoViewRequester(bringConfirmar)
                            .focusRequester(focusConfirmar),
                        isError = errorConfirmar.isNotEmpty(),
                        supportingText = {
                            if (errorConfirmar.isNotEmpty()) {
                                Text(errorConfirmar)
                            } else if (coinciden) {
                                Text("Las contraseñas coinciden", color = VerdeValido)
                            }
                        },
                        singleLine = true,
                        visualTransformation = if (confirmarVisible)
                            VisualTransformation.None
                        else
                            PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Password,
                            imeAction = ImeAction.Done
                        ),
                        shape = RoundedCornerShape(14.dp)
                    )

                    Spacer(modifier = Modifier.height(12.dp))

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
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                    }

                    // Botón principal Crear cuenta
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
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Dorado,
                            contentColor = Negro
                        )
                    ) {
                        Text(
                            text = "Crear cuenta",
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 16.sp
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}