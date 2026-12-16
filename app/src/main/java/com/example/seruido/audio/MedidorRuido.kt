package com.example.seruido.audio

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.media.AudioFormat
import android.media.AudioRecord
import android.media.MediaRecorder
import androidx.core.content.ContextCompat
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.math.log10
import kotlin.math.max
import kotlin.math.sqrt

/** Estadísticas de una sesión de medición (desde «Comenzar» hasta «Detener»). */
data class ResumenSesion(
    val lecturas: Int = 0,
    val promedio: Double = 0.0,
    val maximo: Double = 0.0,
    val minimo: Double = 0.0
)

/**
 * Estima un nivel de ruido en dB a partir de la amplitud (RMS) del micrófono.
 *
 * IMPORTANTE: es una APROXIMACIÓN. Cada teléfono tiene un micrófono y un procesamiento
 * distintos, así que el valor NO es un dB SPL de un sonómetro profesional. La calibración
 * manual (±dB) permite acercarlo a un medidor de referencia.
 */
class MedidorRuido {

    private val _nivel = MutableStateFlow(0.0)
    val nivel: StateFlow<Double> = _nivel

    private val _midiendo = MutableStateFlow(false)
    val midiendo: StateFlow<Boolean> = _midiendo

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error

    private val _resumen = MutableStateFlow(ResumenSesion())
    val resumen: StateFlow<ResumenSesion> = _resumen

    /** Ajuste manual en dB (positivo o negativo) que se suma a la estimación. */
    @Volatile
    var calibracionDb: Double = 0.0

    private var trabajo: Job? = null

    fun limpiarError() {
        _error.value = null
    }

    @SuppressLint("MissingPermission")
    fun iniciar(context: Context, scope: CoroutineScope) {
        if (trabajo?.isActive == true) return
        _error.value = null

        val permiso = ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO)
        if (permiso != PackageManager.PERMISSION_GRANTED) {
            _error.value = "Falta el permiso del micrófono."
            return
        }

        val tamanoMinimo = AudioRecord.getMinBufferSize(
            FRECUENCIA, AudioFormat.CHANNEL_IN_MONO, AudioFormat.ENCODING_PCM_16BIT
        )
        if (tamanoMinimo <= 0) {
            _error.value = "Este dispositivo no permite configurar el micrófono."
            return
        }

        val grabadora = try {
            AudioRecord(
                MediaRecorder.AudioSource.MIC,
                FRECUENCIA,
                AudioFormat.CHANNEL_IN_MONO,
                AudioFormat.ENCODING_PCM_16BIT,
                tamanoMinimo * 2
            )
        } catch (e: Exception) {
            _error.value = "No se pudo crear la grabadora de audio."
            return
        }

        if (grabadora.state != AudioRecord.STATE_INITIALIZED) {
            grabadora.release()
            _error.value = "No se pudo inicializar el micrófono."
            return
        }

        try {
            grabadora.startRecording()
        } catch (e: IllegalStateException) {
            grabadora.release()
            _error.value = "No se pudo iniciar la grabación. ¿Otra app usa el micrófono?"
            return
        }

        _resumen.value = ResumenSesion()
        _midiendo.value = true
        trabajo = scope.launch(Dispatchers.IO) {
            val buffer = ShortArray(tamanoMinimo)
            var suavizado = -1.0
            var suma = 0.0
            var lecturas = 0
            var maximo = 0.0
            var minimo = Double.MAX_VALUE
            try {
                while (isActive) {
                    val leidos = grabadora.read(buffer, 0, buffer.size)
                    if (leidos > 0) {
                        var sumaCuadrados = 0.0
                        for (i in 0 until leidos) {
                            val muestra = buffer[i].toDouble()
                            sumaCuadrados += muestra * muestra
                        }
                        val rms = sqrt(sumaCuadrados / leidos)
                        val dbfs = 20.0 * log10(max(rms, 1.0) / 32768.0)
                        val estimado = (dbfs + DESPLAZAMIENTO + calibracionDb).coerceIn(0.0, 120.0)
                        suavizado = if (suavizado < 0) estimado else suavizado * 0.7 + estimado * 0.3
                        _nivel.value = suavizado

                        suma += suavizado
                        lecturas += 1
                        maximo = max(maximo, suavizado)
                        minimo = minOf(minimo, suavizado)
                        _resumen.value = ResumenSesion(lecturas, suma / lecturas, maximo, minimo)
                    } else if (leidos < 0) {
                        _error.value = "Error al leer el micrófono."
                        break
                    }
                }
            } finally {
                // Se libera SIEMPRE el micrófono al detener, cancelar o fallar.
                try {
                    grabadora.stop()
                } catch (e: IllegalStateException) {
                }
                grabadora.release()
                _midiendo.value = false
            }
        }
    }

    fun detener() {
        trabajo?.cancel()
        trabajo = null
    }

    fun reiniciarNivel() {
        _nivel.value = 0.0
        _resumen.value = ResumenSesion()
    }

    private companion object {
        const val FRECUENCIA = 44100

        // Ajuste empírico y aproximado: convierte dBFS (negativo) a una escala parecida a dB.
        const val DESPLAZAMIENTO = 90.0
    }
}
