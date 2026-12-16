package com.example.seruido.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.seruido.data.Ajustes
import com.example.seruido.data.Registro
import com.example.seruido.ui.components.EstadoVacio
import com.example.seruido.ui.components.PuntoNivel
import com.example.seruido.ui.components.TarjetaSeruido
import com.example.seruido.ui.theme.SeruidoColores
import com.example.seruido.util.NivelRuido
import com.example.seruido.util.comoDb
import com.example.seruido.util.comoFechaHora
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private data class PuntoDia(val etiqueta: String, val promedio: Double)

private fun promediosPorDia(registros: List<Registro>): List<PuntoDia> {
    val localeEs = Locale.forLanguageTag("es-CO")
    val clave = SimpleDateFormat("yyyy-MM-dd", localeEs)
    val etiqueta = SimpleDateFormat("dd/MM", localeEs)
    // Los registros llegan del más reciente al más antiguo; se toman los 7 últimos días con datos.
    return registros
        .groupBy { clave.format(Date(it.fechaHora)) }
        .map { (_, lista) ->
            PuntoDia(etiqueta.format(Date(lista.first().fechaHora)), lista.map { it.nivelDb }.average())
        }
        .take(7)
        .reversed()
}

@Composable
fun EstadisticasScreen(registros: List<Registro>, ajustes: Ajustes) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        if (registros.isEmpty()) {
            TarjetaSeruido {
                EstadoVacio(
                    titulo = "Aún no hay estadísticas",
                    detalle = "Guarda algunas mediciones o registros manuales y aquí verás promedios, máximos y tendencias."
                )
            }
            return@Column
        }

        val niveles = registros.map { it.nivelDb }
        val promedio = niveles.average()
        val maximo = niveles.max()
        val minimo = niveles.min()

        TarjetaSeruido {
            Text("RESUMEN GENERAL", color = SeruidoColores.Gris, fontSize = 12.sp)
            Spacer(Modifier.height(10.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Dato("Promedio", promedio.comoDb(), NivelRuido.de(promedio).color)
                Dato("Máximo", maximo.comoDb(), NivelRuido.de(maximo).color)
                Dato("Mínimo", minimo.comoDb(), NivelRuido.de(minimo).color)
                Dato("Registros", registros.size.toString(), SeruidoColores.Azul)
            }
        }

        TarjetaSeruido {
            Text("TENDENCIA POR DÍA (promedio en dB)", color = SeruidoColores.Gris, fontSize = 12.sp)
            Spacer(Modifier.height(10.dp))
            GraficoLinea(promediosPorDia(registros))
        }

        TarjetaSeruido {
            Text("DISTRIBUCIÓN POR NIVEL", color = SeruidoColores.Gris, fontSize = 12.sp)
            Spacer(Modifier.height(10.dp))
            NivelRuido.entries.forEach { nivel ->
                val cantidad = registros.count { NivelRuido.de(it.nivelDb) == nivel }
                val fraccion = cantidad.toFloat() / registros.size
                Row(verticalAlignment = Alignment.CenterVertically) {
                    PuntoNivel(nivel.color)
                    Text(
                        "  ${nivel.etiqueta}: $cantidad (${(fraccion * 100).toInt()} %)",
                        color = SeruidoColores.Blanco,
                        fontSize = 13.sp
                    )
                }
                Spacer(Modifier.height(4.dp))
                Box(
                    Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .background(SeruidoColores.TarjetaClara, RoundedCornerShape(4.dp))
                ) {
                    if (fraccion > 0f) {
                        Box(
                            Modifier
                                .fillMaxWidth(fraccion)
                                .height(8.dp)
                                .background(nivel.color, RoundedCornerShape(4.dp))
                        )
                    }
                }
                Spacer(Modifier.height(10.dp))
            }
        }

        TarjetaSeruido {
            Text(
                "REGISTROS SOBRE TU UMBRAL (${ajustes.umbralDb.comoDb()} dB)",
                color = SeruidoColores.Gris,
                fontSize = 12.sp
            )
            Spacer(Modifier.height(8.dp))
            val sobre = registros.filter { it.nivelDb >= ajustes.umbralDb }
            if (sobre.isEmpty()) {
                Text("Ninguno. ¡Buen ambiente sonoro!", color = SeruidoColores.Verde, fontSize = 13.sp)
            } else {
                Text("${sobre.size} registro(s). Los más recientes:", color = SeruidoColores.Blanco, fontSize = 13.sp)
                Spacer(Modifier.height(6.dp))
                sobre.take(5).forEach { r ->
                    Text(
                        "• ${r.zona}: ${r.nivelDb.comoDb()} dB · ${r.fechaHora.comoFechaHora()}",
                        color = NivelRuido.de(r.nivelDb).color,
                        fontSize = 13.sp
                    )
                }
            }
        }
    }
}

@Composable
private fun Dato(titulo: String, valor: String, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(valor, color = color, fontSize = 20.sp, fontWeight = FontWeight.Bold)
        Text(titulo, color = SeruidoColores.Gris, fontSize = 11.sp)
    }
}

@Composable
private fun GraficoLinea(puntos: List<PuntoDia>) {
    Column {
        Canvas(Modifier.fillMaxWidth().height(150.dp)) {
            val n = puntos.size
            val margen = 12.dp.toPx()
            val ancho = size.width - 2 * margen
            val alto = size.height - 2 * margen

            fun xDe(i: Int): Float =
                if (n == 1) size.width / 2f else margen + ancho * i / (n - 1)

            fun yDe(db: Double): Float =
                margen + alto * (1f - (db / 120.0).toFloat().coerceIn(0f, 1f))

            // Líneas guía en los umbrales de la clasificación (50, 70 y 85 dB).
            listOf(50.0, 70.0, 85.0).forEach { guia ->
                drawLine(
                    color = Color(0x33FFFFFF),
                    start = Offset(margen, yDe(guia)),
                    end = Offset(size.width - margen, yDe(guia)),
                    strokeWidth = 1.dp.toPx()
                )
            }
            if (n > 1) {
                val ruta = Path()
                puntos.forEachIndexed { i, punto ->
                    if (i == 0) ruta.moveTo(xDe(i), yDe(punto.promedio))
                    else ruta.lineTo(xDe(i), yDe(punto.promedio))
                }
                drawPath(
                    ruta,
                    color = SeruidoColores.Azul,
                    style = Stroke(3.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
                )
            }
            puntos.forEachIndexed { i, punto ->
                drawCircle(
                    color = NivelRuido.de(punto.promedio).color,
                    radius = 6.dp.toPx(),
                    center = Offset(xDe(i), yDe(punto.promedio))
                )
            }
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            puntos.forEach { Text(it.etiqueta, color = SeruidoColores.Gris, fontSize = 10.sp) }
        }
        Text(
            "Líneas tenues: 50, 70 y 85 dB (límites entre niveles).",
            color = SeruidoColores.Gris,
            fontSize = 10.sp,
            modifier = Modifier.padding(top = 6.dp)
        )
    }
}
