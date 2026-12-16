package com.example.seruido.util

import androidx.compose.ui.graphics.Color

/**
 * Clasificación ORIENTATIVA usada solo dentro de la app (no es una norma oficial).
 */
enum class NivelRuido(val etiqueta: String, val rango: String, val color: Color) {
    TRANQUILO("Tranquilo", "menos de 50 dB", Color(0xFF35D6A0)),
    MODERADO("Moderado", "50 a 69 dB", Color(0xFFFFD166)),
    ALTO("Alto", "70 a 84 dB", Color(0xFFFF9F43)),
    MUY_ALTO("Muy alto", "85 dB o más", Color(0xFFFF5C6C));

    companion object {
        fun de(db: Double): NivelRuido = when {
            db < 50.0 -> TRANQUILO
            db < 70.0 -> MODERADO
            db < 85.0 -> ALTO
            else -> MUY_ALTO
        }
    }
}
