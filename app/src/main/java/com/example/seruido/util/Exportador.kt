package com.example.seruido.util

import android.content.Context
import android.content.Intent
import androidx.core.content.FileProvider
import com.example.seruido.data.Registro
import com.example.seruido.data.TipoRegistro
import java.io.File

/** Exporta registros a un CSV (separador «;», compatible con Excel en español) y lo comparte. */
object Exportador {

    fun crearIntentCompartir(context: Context, registros: List<Registro>): Intent {
        val carpeta = File(context.cacheDir, "exportes").apply { mkdirs() }
        val archivo = File(carpeta, "seruido_historial.csv")
        archivo.writeText(construirCsv(registros), Charsets.UTF_8)
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", archivo)
        val enviar = Intent(Intent.ACTION_SEND).apply {
            type = "text/csv"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_SUBJECT, "Historial de ruido SERUIDO")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        return Intent.createChooser(enviar, "Compartir historial")
    }

    fun construirCsv(registros: List<Registro>): String {
        val sb = StringBuilder("\uFEFF")
        sb.append("id;zona;nivel_db;clasificacion;fecha_hora;tipo;latitud;longitud;comentario\n")
        registros.forEach { r ->
            sb.append(r.id).append(';')
                .append(celda(r.zona)).append(';')
                .append(r.nivelDb.comoDb()).append(';')
                .append(NivelRuido.de(r.nivelDb).etiqueta).append(';')
                .append(r.fechaHora.comoFechaHora()).append(';')
                .append(TipoRegistro.desde(r.tipo).etiqueta).append(';')
                .append(r.latitud?.comoCoordenada() ?: "").append(';')
                .append(r.longitud?.comoCoordenada() ?: "").append(';')
                .append(celda(r.comentario)).append('\n')
        }
        return sb.toString()
    }

    private fun celda(texto: String): String = "\"" + texto.replace("\"", "\"\"") + "\""
}
