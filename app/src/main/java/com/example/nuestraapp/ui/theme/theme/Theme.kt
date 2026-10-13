package com.example.nuestraapp.ui.theme.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

private val DarkColorScheme = darkColorScheme(
    primary = Purple80,
    secondary = PurpleGrey80,
    tertiary = Pink80
)


// ui/theme/Color.kt
val PPTPrimary = Color(0xF59E0B )   // Color principal de la PPT
val PPTBackground = Color(0xFFF5F5F5) // Fondo claro de la diapositiva
val PPTTextPrimary = Color(0xFF1E1E1E)

// ui/theme/Theme.kt
private val LightColorScheme = lightColorScheme(
    primary = PPTPrimary,
    background = PPTBackground,
    onBackground = PPTTextPrimary
)

@Composable
fun NuestraAppTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = LightColorScheme,
        typography = Typography,
        content = content
    )
}


