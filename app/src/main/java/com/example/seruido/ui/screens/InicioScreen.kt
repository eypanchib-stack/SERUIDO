package com.example.seruido.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.seruido.data.Registro
import com.example.seruido.data.TipoRegistro
import com.example.seruido.ui.Destino
import com.example.seruido.ui.components.EstadoVacio
import com.example.seruido.ui.components.IndicadorNivel
import com.example.seruido.ui.components.LeyendaNiveles
import com.example.seruido.ui.components.LogoSeruido
import com.example.seruido.ui.components.TarjetaSeruido
import com.example.seruido.ui.theme.SeruidoColores
import com.example.seruido.util.NivelRuido
import com.example.seruido.util.comoDb
import com.example.seruido.util.comoFechaHora

@Composable
fun InicioScreen(
    usuario: String,
    registros: List<Registro>,
    alNavegar: (Destino) -> Unit
) {
    val ultimo = registros.firstOrNull()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Bienvenida
        Row(verticalAlignment = Alignment.CenterVertically) {
            LogoSeruido(tamano = 48.dp)
            Column(Modifier.padding(start = 12.dp)) {
                Text("Hola, $usuario", color = SeruidoColores.Blanco, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                Text("Bienvenido a SERUIDO", color = SeruidoColores.Azul, fontSize = 13.sp)
            }
        }

        // Última medición
        TarjetaSeruido {
            Text("ÚLTIMO REGISTRO", color = SeruidoColores.Gris, fontSize = 12.sp)
            if (ultimo == null) {
                EstadoVacio(
                    titulo = "Aún no tienes registros",
                    detalle = "Mide con el micrófono o añade datos manualmente para ver aquí tu último nivel de ruido."
                )
            } else {
                Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                    IndicadorNivel(db = ultimo.nivelDb, tamano = 190.dp)
                    Text(ultimo.zona, color = SeruidoColores.Blanco, fontWeight = FontWeight.SemiBold)
                    Text(
                        "${ultimo.fechaHora.comoFechaHora()} · ${TipoRegistro.desde(ultimo.tipo).etiqueta}",
                        color = SeruidoColores.Gris,
                        fontSize = 12.sp
                    )
                }
            }
        }

        // Resumen del estado del ruido
        TarjetaSeruido {
            Text("RESUMEN DEL ESTADO DEL RUIDO", color = SeruidoColores.Gris, fontSize = 12.sp)
            Spacer(Modifier.height(8.dp))
            if (registros.isEmpty()) {
                Text("Sin datos para resumir todavía.", color = SeruidoColores.Gris, fontSize = 13.sp)
            } else {
                val promedio = registros.map { it.nivelDb }.average()
                val nivel = NivelRuido.de(promedio)
                Text(
                    "Promedio: ${promedio.comoDb()} dB · ${nivel.etiqueta}",
                    color = nivel.color,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    "Calculado con ${registros.size} registro(s) guardado(s).",
                    color = SeruidoColores.Gris,
                    fontSize = 12.sp
                )
                Spacer(Modifier.height(12.dp))
                Text("Últimos registros (más antiguo → más reciente)", color = SeruidoColores.Gris, fontSize = 12.sp)
                Spacer(Modifier.height(6.dp))
                GraficoBarras(registros.take(7).reversed())
            }
        }

        // Accesos rápidos
        Text("Accesos rápidos", color = SeruidoColores.Blanco, fontWeight = FontWeight.Bold)
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            AccesoRapido(Destino.MAPA, alNavegar, Modifier.weight(1f))
            AccesoRapido(Destino.MEDIR, alNavegar, Modifier.weight(1f))
        }
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            AccesoRapido(Destino.ANADIR, alNavegar, Modifier.weight(1f))
            AccesoRapido(Destino.HISTORIAL, alNavegar, Modifier.weight(1f))
        }

        // Información sobre los niveles
        TarjetaSeruido {
            Text("NIVELES DE RUIDO", color = SeruidoColores.Gris, fontSize = 12.sp)
            Spacer(Modifier.height(10.dp))
            LeyendaNiveles()
            Spacer(Modifier.height(8.dp))
            Text(
                "Clasificación orientativa de la app, no es una norma oficial.",
                color = SeruidoColores.Gris,
                fontSize = 11.sp
            )
        }
    }
}

@Composable
private fun AccesoRapido(destino: Destino, alNavegar: (Destino) -> Unit, modifier: Modifier) {
    Button(
        onClick = { alNavegar(destino) },
        modifier = modifier.height(64.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = SeruidoColores.TarjetaClara,
            contentColor = SeruidoColores.Blanco
        )
    ) {
        Icon(destino.icono, contentDescription = null, modifier = Modifier.size(20.dp))
        Text("  " + destino.titulo.replace("Medir con micrófono", "Medir"), fontSize = 13.sp)
    }
}

@Composable
private fun GraficoBarras(datos: List<Registro>) {
    Canvas(Modifier.fillMaxWidth().height(90.dp)) {
        val n = datos.size
        if (n == 0) return@Canvas
        val separacion = 8.dp.toPx()
        val ancho = minOf((size.width - separacion * (n - 1)) / n, 44.dp.toPx())
        datos.forEachIndexed { i, registro ->
            val proporcion = (registro.nivelDb / 120.0).toFloat().coerceIn(0.04f, 1f)
            val alto = proporcion * size.height
            drawRoundRect(
                color = NivelRuido.de(registro.nivelDb).color,
                topLeft = Offset(i * (ancho + separacion), size.height - alto),
                size = Size(ancho, alto),
                cornerRadius = CornerRadius(6.dp.toPx())
            )
        }
    }
}
