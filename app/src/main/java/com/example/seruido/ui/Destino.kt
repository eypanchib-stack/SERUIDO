package com.example.seruido.ui

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddCircle
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Smartphone
import androidx.compose.ui.graphics.vector.ImageVector

/** Secciones del menú lateral (la opción "Cerrar sesión" es una acción, no una pantalla). */
enum class Destino(val titulo: String, val icono: ImageVector) {
    INICIO("Inicio", Icons.Filled.Home),
    MAPA("Mapa de ruido", Icons.Filled.Map),
    MEDIR("Medir con micrófono", Icons.Filled.Mic),
    ANADIR("Añadir datos", Icons.Filled.AddCircle),
    HISTORIAL("Historial", Icons.Filled.History),
    ESTADISTICAS("Estadísticas", Icons.Filled.BarChart),
    AJUSTES("Ajustes y alertas", Icons.Filled.Settings),
    SIMULADOR_WAP("Simulador WAP (WML)", Icons.Filled.Smartphone),
    XHTML_MP("XHTML-MP en WebView", Icons.Filled.Language)
}
