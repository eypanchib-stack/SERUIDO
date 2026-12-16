package com.example.seruido.data

import android.content.Context

/** Preferencias del usuario: umbral de alerta, calibración del micrófono y alertas activas. */
data class Ajustes(
    val umbralDb: Double = 85.0,
    val calibracionDb: Double = 0.0,
    val alertasActivas: Boolean = true
)

object AjustesStore {
    private const val ARCHIVO = "seruido_ajustes"

    fun leer(context: Context): Ajustes {
        val p = context.getSharedPreferences(ARCHIVO, Context.MODE_PRIVATE)
        return Ajustes(
            umbralDb = p.getFloat("umbral", 85f).toDouble(),
            calibracionDb = p.getFloat("calibracion", 0f).toDouble(),
            alertasActivas = p.getBoolean("alertas", true)
        )
    }

    fun guardar(context: Context, ajustes: Ajustes) {
        context.getSharedPreferences(ARCHIVO, Context.MODE_PRIVATE).edit()
            .putFloat("umbral", ajustes.umbralDb.toFloat())
            .putFloat("calibracion", ajustes.calibracionDb.toFloat())
            .putBoolean("alertas", ajustes.alertasActivas)
            .apply()
    }
}
