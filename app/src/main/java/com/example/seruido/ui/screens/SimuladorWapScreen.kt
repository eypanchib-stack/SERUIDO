package com.example.seruido.ui.screens

import android.util.Log
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.seruido.ui.components.TarjetaSeruido
import com.example.seruido.ui.theme.SeruidoColores
import com.example.seruido.wap.PayloadAuditor
import com.example.seruido.wap.ResultadoWml
import com.example.seruido.wap.TAG_TALLER
import com.example.seruido.wap.WmlParser

/**
 * Modo Bajo Ancho de Banda (Simulador WAP): el Deck se lee UNA vez desde assets y las
 * transiciones entre tarjetas ocurren en memoria, sin ninguna petición de red.
 */
@Composable
fun SimuladorWapScreen() {
    val contexto = LocalContext.current
    val resultado = remember { WmlParser.cargarDeck(contexto, "flujo_wap.wml") }
    val bytesWml = remember { PayloadAuditor.bytes(contexto, "flujo_wap.wml") }
    val bytesXhtml = remember { PayloadAuditor.bytes(contexto, "flujo_xhtml.xhtml") }
    var idActual by rememberSaveable { mutableStateOf<String?>(null) }
    var errorPrueba by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) { PayloadAuditor.registrar(contexto) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            "Modo Bajo Ancho de Banda (Simulador WAP)",
            color = SeruidoColores.Blanco,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold
        )

        when (resultado) {
            is ResultadoWml.Error -> TarjetaSeruido {
                Text(resultado.mensaje, color = SeruidoColores.Rojo, fontSize = 13.sp)
            }
            is ResultadoWml.Ok -> {
                val cartas = resultado.cartas
                val actual = cartas.firstOrNull { it.id == idActual } ?: cartas.firstOrNull()

                // "Pantalla" de teléfono antiguo
                Box(
                    Modifier
                        .widthIn(max = 320.dp)
                        .fillMaxWidth()
                        .border(4.dp, Color(0xFF3C4A3A), RoundedCornerShape(18.dp))
                        .background(Color(0xFFA8BF96), RoundedCornerShape(18.dp))
                        .padding(16.dp)
                ) {
                    if (actual == null) {
                        Text("Deck vacío", color = Color(0xFF1E2A1C))
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text(
                                actual.title,
                                color = Color(0xFF1E2A1C),
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp
                            )
                            Text(
                                actual.body,
                                color = Color(0xFF1E2A1C),
                                fontFamily = FontFamily.Monospace,
                                fontSize = 13.sp
                            )
                            Spacer(Modifier.height(4.dp))
                            Button(
                                onClick = {
                                    val destino = actual.nextCardId
                                    if (destino != null && cartas.any { it.id == destino }) {
                                        Log.d(TAG_TALLER, "Transición local: ${actual.id} -> $destino")
                                        idActual = destino
                                    }
                                },
                                enabled = actual.nextCardId != null,
                                modifier = Modifier.fillMaxWidth(),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Color(0xFF3C4A3A),
                                    contentColor = Color(0xFFA8BF96)
                                )
                            ) {
                                Text(if (actual.nextCardId == "card1") "Reiniciar" else "Siguiente")
                            }
                        }
                    }
                }

                TarjetaSeruido {
                    Text("AUDITORÍA DE PAYLOAD", color = SeruidoColores.Gris, fontSize = 12.sp)
                    Spacer(Modifier.height(6.dp))
                    Text("Tarjetas en el Deck: ${cartas.size}", color = SeruidoColores.Blanco)
                    Text("flujo_wap.wml: $bytesWml bytes", color = SeruidoColores.Blanco)
                    Text("flujo_xhtml.xhtml: $bytesXhtml bytes", color = SeruidoColores.Blanco)
                    Spacer(Modifier.height(6.dp))
                    Text(
                        "Todas las transiciones ocurren en memoria: cero peticiones de red.",
                        color = SeruidoColores.Gris,
                        fontSize = 12.sp
                    )
                }
            }
        }

        OutlinedButton(
            onClick = {
                errorPrueba = when (val r = WmlParser.cargarDeck(contexto, "flujo_wap_error.wml")) {
                    is ResultadoWml.Error -> r.mensaje
                    is ResultadoWml.Ok -> "El archivo de prueba no produjo error."
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) { Text("Probar WML con error de sintaxis") }

        errorPrueba?.let {
            TarjetaSeruido {
                Text("Error capturado (también en Logcat, etiqueta TALLER_WAP):", color = SeruidoColores.Gris, fontSize = 12.sp)
                Text(it, color = SeruidoColores.Rojo, fontSize = 13.sp)
            }
        }
    }
}
