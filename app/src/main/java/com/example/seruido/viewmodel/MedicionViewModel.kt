package com.example.seruido.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.seruido.audio.MedidorRuido
import com.example.seruido.audio.ResumenSesion
import com.example.seruido.data.AjustesStore
import kotlinx.coroutines.flow.StateFlow

/** Controla la medición con micrófono y se asegura de liberarlo al destruirse. */
class MedicionViewModel(app: Application) : AndroidViewModel(app) {

    private val medidor = MedidorRuido()

    val nivel: StateFlow<Double> = medidor.nivel
    val midiendo: StateFlow<Boolean> = medidor.midiendo
    val error: StateFlow<String?> = medidor.error
    val resumen: StateFlow<ResumenSesion> = medidor.resumen

    fun iniciar() {
        val aplicacion = getApplication<Application>()
        medidor.calibracionDb = AjustesStore.leer(aplicacion).calibracionDb
        medidor.iniciar(aplicacion, viewModelScope)
    }

    fun detener() {
        medidor.detener()
    }

    fun reiniciarNivel() {
        medidor.reiniciarNivel()
    }

    fun limpiarError() {
        medidor.limpiarError()
    }

    override fun onCleared() {
        medidor.detener()
        super.onCleared()
    }
}
