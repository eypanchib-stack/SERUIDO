package com.example.seruido.data

import androidx.room.Entity
import androidx.room.PrimaryKey

/** Tipos de registro que se guardan en el historial. */
enum class TipoRegistro(val etiqueta: String) {
    MANUAL("Manual"),
    MEDICION("Micrófono");

    companion object {
        fun desde(valor: String): TipoRegistro =
            entries.firstOrNull { it.name == valor } ?: MANUAL
    }
}

/** Fila de la tabla "registros" (Room). La latitud y la longitud son opcionales. */
@Entity(tableName = "registros")
data class Registro(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val zona: String,
    val nivelDb: Double,
    val comentario: String,
    val fechaHora: Long,
    val tipo: String,
    val latitud: Double? = null,
    val longitud: Double? = null
)
