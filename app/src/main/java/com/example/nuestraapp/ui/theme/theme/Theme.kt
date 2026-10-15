package com.example.nuestraapp.ui.theme.theme


import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import Dorado
import Negro
import DoradoOscuro
import Superficie
import TextoClaro

private val DarkColorScheme = darkColorScheme(
    primary = Dorado,
    onPrimary = Negro,
    secondary = DoradoOscuro,
    background = Negro,
    surface = Superficie,
    onBackground = TextoClaro,
    onSurface = TextoClaro
)

@Composable
fun NuestraAppTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = DarkColorScheme,
        typography = Typography,
        content = content
    )
}



