import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.nuestraapp.utils.correoValido

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RestaurarContraseña(navController: NavController) {
    var correo by remember { mutableStateOf("") }
    var mensaje by remember { mutableStateOf("") }
    var esError by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Recuperar contraseña") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(padding).padding(16.dp),
            verticalArrangement = Arrangement.Center
        ) {
            OutlinedTextField(
                value = correo,
                onValueChange = { correo = it },
                label = { Text("Correo electrónico") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(16.dp))
            if (mensaje.isNotEmpty()) {
                Text(
                    mensaje,
                    color = if (esError) MaterialTheme.colorScheme.error
                    else MaterialTheme.colorScheme.primary
                )
                Spacer(Modifier.height(8.dp))
            }
            Button(
                onClick = {
                    if (!correoValido(correo)) {
                        esError = true
                        mensaje = "El formato de correo no es válido"
                    } else {
                        esError = false
                        mensaje = "Si el correo está registrado, te enviaremos un enlace"
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) { Text("Enviar enlace") }
        }
    }
}