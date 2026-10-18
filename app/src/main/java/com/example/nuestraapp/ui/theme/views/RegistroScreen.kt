package com.example.nuestraapp.ui.theme.views

import androidx.compose.foundation.Image
import com.example.nuestraapp.ui.theme.theme.Negro
import com.example.nuestraapp.ui.theme.theme.Superficie
import com.example.nuestraapp.ui.theme.theme.TextoClaro
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.*
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.nuestraapp.data.AppState
import com.example.nuestraapp.utils.correoValido
import com.example.nuestraapp.utils.validarNumero
import androidx.compose.material3.TextButton
import androidx.compose.material3.VerticalDivider
import androidx.compose.ui.Alignment
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.sp
import com.example.nuestraapp.R
import com.example.nuestraapp.ui.theme.theme.DoradoOscuro
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.safeDrawing

@Composable
fun RegistroScreen(navController: NavController,appState: AppState){
    var nombre by remember { mutableStateOf("") }
    var correo by remember { mutableStateOf("") }
    var numero by remember { mutableStateOf("") }
    var contraseña by remember { mutableStateOf("") }
    var confirmarContraseña by remember { mutableStateOf("") }
    var error by remember { mutableStateOf("") }
    var pestañaSeleccionada by remember {mutableStateOf("registro")}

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
                    painter = painterResource(
                        id = R.drawable.logo_jojo
                    ),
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
                        },
                        placeholder = {Text("Ej: Juan Perez")},
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Text
                        ),
                        modifier = Modifier.fillMaxWidth(),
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
                        },
                        placeholder = {Text("Ej: Juanperez@correo.cl")},
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                        modifier = Modifier.fillMaxWidth(),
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
                        },
                        placeholder = {Text("Ej: +56 9 1234 5678")},
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        modifier = Modifier.fillMaxWidth(),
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
                        },
                        placeholder = {Text("Tu Contraseña")},
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                        visualTransformation =
                            PasswordVisualTransformation(),
                        modifier = Modifier.fillMaxWidth(),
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
                        },
                        placeholder = {Text("Repite tu contraseña")},
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                        visualTransformation = PasswordVisualTransformation(),
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    if (error.isNotEmpty()) {
                        Text(error, color = MaterialTheme.colorScheme.error)
                        Spacer(Modifier.height(2.dp))
                    }
                    Button(
                        onClick = {
                            when {
                                correo.isBlank() || contraseña.isBlank() || confirmarContraseña.isBlank() ||
                                        numero.isBlank() || nombre.isBlank() ->
                                    error = "Todos los campos son obligatorios"

                                !correoValido(correo) ->
                                    error = "El formato de correo no es válido"

                                !validarNumero(numero) ->
                                    error = "El número debe tener el formato +56912345678"

                                contraseña.length < 4 ->
                                    error = "La contraseña debe tener al menos 4 caracteres"

                                contraseña != confirmarContraseña ->
                                    error = "Las contraseñas no coinciden"

                                !appState.registrarUsuario(
                                    correo.trim(),
                                    contraseña,
                                    numero,
                                    nombre
                                ) ->
                                    error = "El correo ya está registrado. Inicia sesión o recupera tu contraseña"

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