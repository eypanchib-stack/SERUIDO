package com.example.seruido.ui.components

import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.seruido.ui.theme.SeruidoColores
import com.example.seruido.util.Coordenadas
import com.example.seruido.util.NivelRuido
import com.example.seruido.util.UbicacionHelper
import com.example.seruido.util.comoCoordenada
import com.example.seruido.util.comoDb

/** Logotipo: escudo (protección del ambiente) con ondas sonoras en su interior. */
@Composable
fun LogoSeruido(modifier: Modifier = Modifier, tamano: Dp = 72.dp) {
    Canvas(modifier.size(tamano)) {
        val w = size.width
        val h = size.height
        val escudo = Path().apply {
            moveTo(w * 0.5f, 0f)
            lineTo(w * 0.92f, h * 0.16f)
            lineTo(w * 0.92f, h * 0.52f)
            cubicTo(w * 0.92f, h * 0.78f, w * 0.7f, h * 0.92f, w * 0.5f, h)
            cubicTo(w * 0.3f, h * 0.92f, w * 0.08f, h * 0.78f, w * 0.08f, h * 0.52f)
            lineTo(w * 0.08f, h * 0.16f)
            close()
        }
        drawPath(
            escudo,
            color = SeruidoColores.Azul,
            style = Stroke(width = w * 0.06f, join = StrokeJoin.Round)
        )
        val alturas = listOf(0.16f, 0.32f, 0.5f, 0.32f, 0.16f)
        val colores = listOf(
            SeruidoColores.Verde, SeruidoColores.Azul, SeruidoColores.Blanco,
            SeruidoColores.Azul, SeruidoColores.Verde
        )
        alturas.forEachIndexed { i, proporcion ->
            val x = w * (0.26f + i * 0.12f)
            val mitad = h * proporcion / 2f
            val centroY = h * 0.46f
            drawLine(
                color = colores[i],
                start = Offset(x, centroY - mitad),
                end = Offset(x, centroY + mitad),
                strokeWidth = w * 0.065f,
                cap = StrokeCap.Round
            )
        }
    }
}

@Composable
fun TarjetaSeruido(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = SeruidoColores.Tarjeta)
    ) {
        Column(Modifier.padding(18.dp), content = content)
    }
}

/** Indicador circular (arco) que cambia de color y avance según el nivel en dB. */
@Composable
fun IndicadorNivel(db: Double, modifier: Modifier = Modifier, tamano: Dp = 240.dp) {
    val nivel = NivelRuido.de(db)
    val progreso by animateFloatAsState(
        targetValue = (db / 120.0).toFloat().coerceIn(0f, 1f),
        animationSpec = tween(250),
        label = "progreso"
    )
    val colorAnimado by animateColorAsState(nivel.color, label = "color")

    Box(modifier.size(tamano), contentAlignment = Alignment.Center) {
        Canvas(Modifier.fillMaxSize()) {
            val grosor = size.minDimension * 0.09f
            val lado = size.minDimension - grosor
            val origen = Offset((size.width - lado) / 2f, (size.height - lado) / 2f)
            val area = Size(lado, lado)
            drawArc(
                color = SeruidoColores.TarjetaClara,
                startAngle = 150f,
                sweepAngle = 240f,
                useCenter = false,
                topLeft = origen,
                size = area,
                style = Stroke(grosor, cap = StrokeCap.Round)
            )
            drawArc(
                color = colorAnimado,
                startAngle = 150f,
                sweepAngle = 240f * progreso,
                useCenter = false,
                topLeft = origen,
                size = area,
                style = Stroke(grosor, cap = StrokeCap.Round)
            )
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = db.comoDb(),
                color = SeruidoColores.Blanco,
                fontSize = (tamano.value * 0.2f).sp,
                fontWeight = FontWeight.Bold
            )
            Text("dB", color = SeruidoColores.Azul, fontSize = 16.sp)
            Text(
                text = nivel.etiqueta,
                color = colorAnimado,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

@Composable
fun PuntoNivel(color: Color, tamano: Dp = 12.dp) {
    Box(Modifier.size(tamano).background(color, CircleShape))
}

@Composable
fun LeyendaNiveles(modifier: Modifier = Modifier) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        NivelRuido.entries.forEach { nivel ->
            Row(verticalAlignment = Alignment.CenterVertically) {
                PuntoNivel(nivel.color)
                Text(
                    text = "  ${nivel.etiqueta}",
                    color = SeruidoColores.Blanco,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.sp
                )
                Text(
                    text = "  ·  ${nivel.rango}",
                    color = SeruidoColores.Gris,
                    fontSize = 13.sp
                )
            }
        }
    }
}

@Composable
fun EstadoVacio(titulo: String, detalle: String, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.fillMaxWidth().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Text(
            titulo,
            color = SeruidoColores.Blanco,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center
        )
        Text(
            detalle,
            color = SeruidoColores.Gris,
            fontSize = 13.sp,
            textAlign = TextAlign.Center
        )
    }
}

/** Botón para adjuntar (opcionalmente) la última ubicación conocida del dispositivo. */
@Composable
fun SelectorUbicacion(
    ubicacion: Coordenadas?,
    alCambiar: (Coordenadas?) -> Unit,
    modifier: Modifier = Modifier
) {
    val contexto = LocalContext.current

    fun obtener() {
        Toast.makeText(contexto, "Buscando ubicación…", Toast.LENGTH_SHORT).show()
        UbicacionHelper.obtenerActual(contexto) { coordenadas ->
            if (coordenadas == null) {
                Toast.makeText(
                    contexto,
                    "No se pudo obtener la ubicación. Activa el GPS del teléfono (en el emulador: Extended controls > Location).",
                    Toast.LENGTH_LONG
                ).show()
            } else {
                alCambiar(coordenadas)
            }
        }
    }

    val lanzador = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { resultado ->
        if (resultado.values.any { it }) {
            obtener()
        } else {
            Toast.makeText(contexto, "Permiso de ubicación denegado.", Toast.LENGTH_SHORT).show()
        }
    }

    Column(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(4.dp)) {
        if (ubicacion == null) {
            OutlinedButton(
                onClick = {
                    if (UbicacionHelper.tienePermiso(contexto)) {
                        obtener()
                    } else {
                        lanzador.launch(
                            arrayOf(
                                android.Manifest.permission.ACCESS_FINE_LOCATION,
                                android.Manifest.permission.ACCESS_COARSE_LOCATION
                            )
                        )
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Usar mi ubicación actual (opcional)")
            }
            Text(
                "Sin ubicación, el registro no aparecerá en el mapa.",
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontSize = 12.sp
            )
        } else {
            Row(
                Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    "Ubicación: ${ubicacion.latitud.comoCoordenada()}, ${ubicacion.longitud.comoCoordenada()}",
                    color = SeruidoColores.Verde,
                    fontSize = 13.sp
                )
                TextButton(onClick = { alCambiar(null) }) { Text("Quitar") }
            }
        }
    }
}
