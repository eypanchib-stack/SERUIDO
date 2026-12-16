package com.example.seruido.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

object SeruidoColores {
    val Fondo = Color(0xFF0B1220)
    val Tarjeta = Color(0xFF172438)
    val TarjetaClara = Color(0xFF223450)
    val Azul = Color(0xFF35B6F6)
    val Blanco = Color(0xFFF3F7FC)
    val Gris = Color(0xFF9AADC4)
    val Verde = Color(0xFF35D6A0)
    val Rojo = Color(0xFFFF5C6C)
}

private val EsquemaOscuro = darkColorScheme(
    primary = SeruidoColores.Azul,
    onPrimary = SeruidoColores.Fondo,
    secondary = SeruidoColores.Verde,
    onSecondary = SeruidoColores.Fondo,
    background = SeruidoColores.Fondo,
    onBackground = SeruidoColores.Blanco,
    surface = SeruidoColores.Tarjeta,
    onSurface = SeruidoColores.Blanco,
    surfaceVariant = SeruidoColores.TarjetaClara,
    onSurfaceVariant = SeruidoColores.Gris,
    outline = Color(0xFF3F5679),
    error = SeruidoColores.Rojo,
    onError = SeruidoColores.Fondo
)

@Composable
fun TemaSeruido(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = EsquemaOscuro, content = content)
}
