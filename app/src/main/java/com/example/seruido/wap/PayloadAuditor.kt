package com.example.seruido.wap

import android.content.Context
import android.util.Log

/** Mide el tamaño exacto en bytes de los recursos del taller y lo registra en Logcat. */
object PayloadAuditor {

    fun bytes(context: Context, archivo: String): Int =
        try {
            context.assets.open(archivo).use { it.readBytes().size }
        } catch (e: Exception) {
            Log.e(TAG_TALLER, "No se pudo medir '$archivo': ${e.message}", e)
            -1
        }

    fun registrar(context: Context) {
        Log.d(TAG_TALLER, "flujo_wap.wml = ${bytes(context, "flujo_wap.wml")} bytes")
        Log.d(TAG_TALLER, "flujo_xhtml.xhtml = ${bytes(context, "flujo_xhtml.xhtml")} bytes")
    }
}
