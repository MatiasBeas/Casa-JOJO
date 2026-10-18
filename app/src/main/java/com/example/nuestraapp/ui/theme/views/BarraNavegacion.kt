package com.example.nuestraapp.ui.theme.views

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.NavController
import androidx.navigation.compose.currentBackStackEntryAsState
import com.example.nuestraapp.ui.theme.theme.Dorado
import com.example.nuestraapp.ui.theme.theme.DoradoOscuro
import com.example.nuestraapp.ui.theme.theme.Negro
import com.example.nuestraapp.ui.theme.theme.Superficie
import com.example.nuestraapp.ui.theme.theme.TextoClaro
import androidx.compose.material.icons.filled.Person

private data class Destino(val ruta: String, val titulo: String, val icono: ImageVector)

private val destinos = listOf(
    Destino("menu", "Menú", Icons.Filled.Home),
    Destino("pedido", "Pedido", Icons.Filled.ShoppingCart),
    Destino("seguimiento", "Seguimiento", Icons.Filled.LocationOn),
    Destino("cuenta", "Cuenta", Icons.Filled.Person)
)

@Composable
fun BarraNavegacion(navController: NavController) {
    val entradaActual by navController.currentBackStackEntryAsState()
    val rutaActual = entradaActual?.destination?.route

    NavigationBar(containerColor = Superficie) {
        destinos.forEach { destino ->
            NavigationBarItem(
                selected = rutaActual == destino.ruta,
                onClick = {
                    if (rutaActual != destino.ruta) {
                        // Si la pantalla ya está en la pila (ej. el menú), volvemos a ella
                        val volvio = navController.popBackStack(destino.ruta, inclusive = false)
                        if (!volvio) {
                            navController.navigate(destino.ruta) {
                                popUpTo("menu")
                                launchSingleTop = true
                            }
                        }
                    }
                },
                icon = { Icon(destino.icono, contentDescription = destino.titulo) },
                label = { Text(destino.titulo) },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = Negro,
                    selectedTextColor = Dorado,
                    indicatorColor = DoradoOscuro,
                    unselectedIconColor = TextoClaro,
                    unselectedTextColor = TextoClaro
                )
            )
        }
    }
}