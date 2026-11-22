package com.example.nuestraapp.ui.theme.views

import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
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
import androidx.compose.ui.platform.LocalContext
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
import com.example.nuestraapp.ui.theme.theme.Blanco
import com.example.nuestraapp.ui.theme.theme.Dorado
import com.example.nuestraapp.ui.theme.theme.Negro
import com.example.nuestraapp.ui.theme.theme.Superficie
import com.example.nuestraapp.ui.theme.theme.TextoClaro
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.google.android.gms.common.api.ApiException
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider
import kotlinx.coroutines.launch

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun LoginScreen(
    navController: NavController,
    appState: AppState
) {
    var correo by remember { mutableStateOf("") }
    var contraseña by remember { mutableStateOf("") }
    var error by remember { mutableStateOf("") }
    var errorContraseña by remember { mutableStateOf("") }
    var errorCorreo by remember { mutableStateOf("") }
    var contraseñaVisible by remember { mutableStateOf(false) }

    val focusCorreo = remember { FocusRequester() }
    val focusContraseña = remember { FocusRequester() }
    val bringCorreo = remember { BringIntoViewRequester() }
    val bringContraseña = remember { BringIntoViewRequester() }
    val keyboardController = LocalSoftwareKeyboardController.current
    val scope = rememberCoroutineScope()

    // --- INTEGRACIÓN GOOGLE SIGN-IN ---
    val context = LocalContext.current
    val auth = remember { FirebaseAuth.getInstance() }
    val webClientId = "877753860885-ea5h0dns0le920shf2qntuji93j6mdks.apps.googleusercontent.com"

    val launcherGoogle = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        val task = GoogleSignIn.getSignedInAccountFromIntent(result.data)
        try {
            val account = task.getResult(ApiException::class.java)!!
            val credential = GoogleAuthProvider.getCredential(account.idToken!!, null)

            auth.signInWithCredential(credential)
                .addOnCompleteListener { taskAuth ->
                    if (taskAuth.isSuccessful) {
                        val usuarioFirebase = auth.currentUser
                        val email = usuarioFirebase?.email ?: ""
                        val nombre = usuarioFirebase?.displayName ?: "Usuario Google"

                        appState.loginConGoogle(nombre, email)

                        navController.navigate(if (appState.esOperador) "operador" else "menu") {
                            popUpTo("login") { inclusive = true }
                        }
                    } else {
                        error = "Error al vincular la sesión con Firebase"
                    }
                }
        } catch (e: ApiException) {
            Toast.makeText(context, "Inicio de sesión cancelado o fallido: ${e.message}", Toast.LENGTH_SHORT).show()
        }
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
                modifier = Modifier.size(135.dp),
                contentScale = ContentScale.Fit
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Almuerzos caseros, listos a tu hora",
                color = TextoClaro.copy(alpha = 0.75f),
                fontSize = 14.sp,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(22.dp))

            // Tarjeta principal de acceso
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
                                text = "Iniciar sesión",
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 13.sp
                            )
                        }

                        Button(
                            onClick = { navController.navigate("registro") },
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
                                text = "Registrarse",
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 13.sp
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    // Campo Correo
                    OutlinedTextField(
                        value = correo,
                        onValueChange = {
                            correo = it
                            error = ""
                            errorCorreo = if (it.isBlank()) "El correo es obligatorio" else ""
                        },
                        label = { Text("Correo electrónico") },
                        placeholder = { Text("ejemplo@correo.com") },
                        leadingIcon = {
                            Icon(
                                Icons.Default.Email,
                                contentDescription = null,
                                tint = Dorado
                            )
                        },
                        isError = errorCorreo.isNotEmpty(),
                        supportingText = {
                            if (errorCorreo.isNotEmpty()) {
                                Text(errorCorreo)
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .bringIntoViewRequester(bringCorreo)
                            .focusRequester(focusCorreo),
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Email,
                            imeAction = ImeAction.Next
                        ),
                        shape = RoundedCornerShape(14.dp)
                    )

                    Spacer(modifier = Modifier.height(8.dp))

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
                        },
                        label = { Text("Contraseña") },
                        placeholder = { Text("Tu contraseña") },
                        leadingIcon = {
                            Icon(
                                Icons.Default.Lock,
                                contentDescription = null,
                                tint = Dorado
                            )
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
                            if (errorContraseña.isNotEmpty()) {
                                Text(errorContraseña)
                            }
                        },
                        singleLine = true,
                        visualTransformation = if (contraseñaVisible)
                            VisualTransformation.None
                        else
                            PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Password,
                            imeAction = ImeAction.Done
                        ),
                        shape = RoundedCornerShape(14.dp)
                    )

                    // Enlace de recuperación alineado a la derecha
                    Box(
                        modifier = Modifier.fillMaxWidth(),
                        contentAlignment = Alignment.CenterEnd
                    ) {
                        TextButton(
                            onClick = { navController.navigate("validar") },
                            contentPadding = PaddingValues(horizontal = 4.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = "¿Olvidaste tu contraseña?",
                                color = Dorado,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }

                    // Banner de error general
                    if (error.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(6.dp))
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
                        Spacer(modifier = Modifier.height(10.dp))
                    } else {
                        Spacer(modifier = Modifier.height(8.dp))
                    }

                    // Botón principal Iniciar sesión
                    Button(
                        onClick = {
                            val correoLimpio = correo.trim()
                            when {
                                correoLimpio.isBlank() -> {
                                    errorCorreo = "El correo es obligatorio"
                                    error = "Completa los campos obligatorios"
                                    scope.launch { bringCorreo.bringIntoView() }
                                    focusCorreo.requestFocus()
                                    keyboardController?.show()
                                }

                                contraseña.isBlank() -> {
                                    errorContraseña = "La contraseña es obligatoria"
                                    error = "Completa los campos obligatorios"
                                    scope.launch { bringContraseña.bringIntoView() }
                                    focusContraseña.requestFocus()
                                    keyboardController?.show()
                                }

                                contraseña.length < 4 -> {
                                    errorContraseña = "La contraseña debe tener al menos 4 caracteres"
                                    error = ""
                                    scope.launch { bringContraseña.bringIntoView() }
                                    focusContraseña.requestFocus()
                                    keyboardController?.show()
                                }

                                appState.login(correoLimpio, contraseña) -> {
                                    error = ""
                                    navController.navigate(if (appState.esOperador) "operador" else "menu") {
                                        popUpTo("login") { inclusive = true }
                                    }
                                }

                                else -> {
                                    error = "Usuario y/o contraseña incorrectos"
                                    scope.launch { bringContraseña.bringIntoView() }
                                    focusContraseña.requestFocus()
                                    keyboardController?.show()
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
                            text = "Iniciar sesión",
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 16.sp
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Separador visual
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        HorizontalDivider(
                            modifier = Modifier.weight(1f),
                            color = TextoClaro.copy(alpha = 0.15f)
                        )
                        Text(
                            text = "o continúa con",
                            color = TextoClaro.copy(alpha = 0.6f),
                            fontSize = 12.sp,
                            modifier = Modifier.padding(horizontal = 12.dp)
                        )
                        HorizontalDivider(
                            modifier = Modifier.weight(1f),
                            color = TextoClaro.copy(alpha = 0.15f)
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // --- BOTÓN DE GOOGLE CONECTADO A FIREBASE ---
                    OutlinedButton(
                        onClick = {
                            val gso = GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
                                .requestIdToken(webClientId)
                                .requestEmail()
                                .build()
                            val client = GoogleSignIn.getClient(context, gso)

                            client.signOut().addOnCompleteListener {
                                launcherGoogle.launch(client.signInIntent)
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp),
                        border = BorderStroke(1.dp, TextoClaro.copy(alpha = 0.2f)),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Blanco,
                            contentColor = Negro
                        ),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Image(
                                painter = painterResource(R.drawable.google),
                                contentDescription = "Google",
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = "Continuar con Google",
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}