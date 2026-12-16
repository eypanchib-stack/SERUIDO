package com.example.seruido.wap

/** Una tarjeta (card) del Deck WML: id, título, texto y tarjeta destino del <go href="#...">. */
data class WmlCard(
    val id: String,
    val title: String,
    val body: String,
    val nextCardId: String?
)

sealed interface ResultadoWml {
    data class Ok(val cartas: List<WmlCard>) : ResultadoWml
    data class Error(val mensaje: String) : ResultadoWml
}
