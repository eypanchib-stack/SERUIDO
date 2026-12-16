package com.example.seruido.wap

import android.content.Context
import android.util.Log
import android.util.Xml
import org.xmlpull.v1.XmlPullParser
import org.xmlpull.v1.XmlPullParserException
import java.io.IOException

const val TAG_TALLER = "TALLER_WAP"

/** Micro-intérprete WML: lee un Deck desde assets con el XmlPullParser nativo de Android. */
object WmlParser {

    fun cargarDeck(context: Context, archivo: String): ResultadoWml =
        try {
            context.assets.open(archivo).use { entrada ->
                val parser = Xml.newPullParser()
                parser.setFeature(XmlPullParser.FEATURE_PROCESS_NAMESPACES, false)
                parser.setInput(entrada, "UTF-8")
                val cartas = leerCartas(parser)
                Log.d(TAG_TALLER, "Deck '$archivo' cargado: ${cartas.size} tarjetas")
                ResultadoWml.Ok(cartas)
            }
        } catch (e: XmlPullParserException) {
            Log.e(TAG_TALLER, "XML mal formado en '$archivo': ${e.message}", e)
            ResultadoWml.Error("XML mal formado en $archivo: ${e.message}")
        } catch (e: IOException) {
            Log.e(TAG_TALLER, "No se pudo leer '$archivo': ${e.message}", e)
            ResultadoWml.Error("No se pudo leer $archivo: ${e.message}")
        }

    private fun leerCartas(parser: XmlPullParser): List<WmlCard> {
        val cartas = mutableListOf<WmlCard>()
        var dentroDeCard = false
        var enParrafo = false
        var id = ""
        var titulo = ""
        var siguiente: String? = null
        var cuerpo = StringBuilder()

        var evento = parser.eventType
        while (evento != XmlPullParser.END_DOCUMENT) {
            when (evento) {
                XmlPullParser.START_TAG -> when (parser.name) {
                    "card" -> {
                        dentroDeCard = true
                        id = parser.getAttributeValue(null, "id") ?: "sin-id"
                        titulo = parser.getAttributeValue(null, "title") ?: ""
                        siguiente = null
                        cuerpo = StringBuilder()
                    }
                    "go" -> if (dentroDeCard) {
                        siguiente = parser.getAttributeValue(null, "href")?.removePrefix("#")
                    }
                    "p" -> enParrafo = true
                    "br" -> if (enParrafo) cuerpo.append('\n')
                }
                XmlPullParser.TEXT -> if (enParrafo) {
                    val texto = parser.text.trim()
                    if (texto.isNotEmpty()) cuerpo.append(texto)
                }
                XmlPullParser.END_TAG -> when (parser.name) {
                    "p" -> {
                        enParrafo = false
                        cuerpo.append("\n\n")
                    }
                    "card" -> {
                        cartas.add(WmlCard(id, titulo, cuerpo.toString().trim(), siguiente))
                        dentroDeCard = false
                    }
                }
            }
            evento = parser.next()
        }
        return cartas
    }
}
