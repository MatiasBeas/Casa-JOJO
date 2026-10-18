package com.example.nuestraapp.ui.theme.views

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.nuestraapp.ui.theme.theme.Dorado
import com.example.nuestraapp.ui.theme.theme.Negro
import com.example.nuestraapp.ui.theme.theme.Superficie
import com.example.nuestraapp.ui.theme.theme.TextoClaro
import com.example.nuestraapp.utils.correoValido
import androidx.compose.foundation.Image
import androidx.compose.ui.res.painterResource
import com.example.nuestraapp.R
import androidx.compose.foundation.layout.Arrangement

@Composable
fun RestaurarContraseña(navController: NavController) {
    var correo by remember { mutableStateOf("") }
    var mensaje by remember { mutableStateOf("") }
    var esError by remember { mutableStateOf(false) }

    Scaffold(
        containerColor = Negro
    ) { innerPadding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Negro)
                .padding(innerPadding)
                .padding(horizontal = 24.dp),
            horizontalAlignment = androidx.compose.ui.Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {

            Image(
                painter = painterResource(id = R.drawable.logo_jojo),
                contentDescription = "Logo La Casa JoJo",
                modifier = Modifier.height(130.dp)
            )

            Spacer(modifier = Modifier.height(16.dp))

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        color = Superficie,
                        shape = RoundedCornerShape(25.dp)
                    )
                    .padding(24.dp),
                horizontalAlignment = androidx.compose.ui.Alignment.CenterHorizontally
            ) {

                Text(
                    text = "Recuperar contraseña",
                    color = Dorado,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = "Ingrese el correo asociado a su cuenta. " +
                            "Le enviaremos un enlace a ese correo para que pueda cambiar su contraseña.",
                    color = TextoClaro,
                    fontSize = 13.sp,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(24.dp))

                Text(
                    text = "Correo",
                    color = TextoClaro,
                    textAlign = TextAlign.Start,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = correo,
                    onValueChange = {
                        correo = it
                        mensaje = ""
                    },
                    placeholder = { Text("Ingresar Nueva contraseña") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Email
                    ),
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                )

                Spacer(modifier = Modifier.height(12.dp))

                if (mensaje.isNotEmpty()) {
                    Text(
                        text = mensaje,
                        color = if (esError) MaterialTheme.colorScheme.error else Dorado,
                        fontSize = 13.sp,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                }

                Button(
                    onClick = {
                        if (correo.isBlank()) {
                            esError = true
                            mensaje = "Ingresa tu correo"
                        } else if (!correoValido(correo)) {
                            esError = true
                            mensaje = "El formato de correo no es válido"
                        } else {
                            esError = false
                            mensaje = "Si el correo está registrado, te enviaremos un enlace"
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Dorado,
                        contentColor = Negro
                    )
                ) {
                    Text(
                        text = "Enviar enlace",
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                TextButton(onClick = { navController.popBackStack() }) {
                    Text(text = "Volver a iniciar sesión", color = Dorado)
                }
            }
        }
    }
}