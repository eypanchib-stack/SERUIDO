package com.example.seruido.ui.screens

import android.Manifest
import android.os.Build
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.seruido.data.Ajustes
import com.example.seruido.ui.components.TarjetaSeruido
import com.example.seruido.ui.theme.SeruidoColores
import com.example.seruido.util.NotificadorAlertas
import com.example.seruido.util.comoDb
import kotlin.math.roundToInt

@Composable
fun AjustesScreen(ajustes: Ajustes, alGuardar: (Ajustes) -> Unit) {
    val contexto = LocalContext.current
    var umbral by remember(ajustes.umbralDb) { mutableFloatStateOf(ajustes.umbralDb.toFloat()) }
    var calibracion by remember(ajustes.calibracionDb) { mutableFloatStateOf(ajustes.calibracionDb.toFloat()) }

    val lanzadorNotificaciones = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { concedido ->
        if (!concedido) {
            Toast.makeText(
                contexto,
                "Sin el permiso de notificaciones solo verás los avisos dentro de la app.",
                Toast.LENGTH_LONG
            ).show()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        TarjetaSeruido {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("Alertas de ruido alto", color = SeruidoColores.Blanco, fontWeight = FontWeight.Bold)
                    Text(
                        "Aviso cuando una medición o un registro supera tu umbral.",
                        color = SeruidoColores.Gris,
                        fontSize = 12.sp
                    )
                }
                Switch(
                    checked = ajustes.alertasActivas,
                    onCheckedChange = { activo ->
                        alGuardar(ajustes.copy(alertasActivas = activo))
                        if (activo && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                            !NotificadorAlertas.tienePermiso(contexto)
                        ) {
                            lanzadorNotificaciones.launch(Manifest.permission.POST_NOTIFICATIONS)
                        }
                    }
                )
            }
            Spacer(Modifier.height(14.dp))
            Text(
                "Umbral de alerta: ${umbral.roundToInt()} dB",
                color = SeruidoColores.Azul,
                fontWeight = FontWeight.SemiBold
            )
            Slider(
                value = umbral,
                onValueChange = { umbral = it },
                onValueChangeFinished = {
                    alGuardar(ajustes.copy(umbralDb = umbral.roundToInt().toDouble()))
                },
                valueRange = 50f..110f
            )
        }

        TarjetaSeruido {
            Text("Calibración del micrófono", color = SeruidoColores.Blanco, fontWeight = FontWeight.Bold)
            Text(
                "Ajuste manual en dB que se suma a la estimación del micrófono.",
                color = SeruidoColores.Gris,
                fontSize = 12.sp
            )
            Spacer(Modifier.height(10.dp))
            val texto = (if (calibracion > 0f) "+" else "") + calibracion.toDouble().comoDb()
            Text("Ajuste actual: $texto dB", color = SeruidoColores.Azul, fontWeight = FontWeight.SemiBold)
            Slider(
                value = calibracion,
                onValueChange = { calibracion = it },
                onValueChangeFinished = {
                    alGuardar(ajustes.copy(calibracionDb = (calibracion * 2).roundToInt() / 2.0))
                },
                valueRange = -20f..20f
            )
            Text(
                "Cómo calibrar: mide al mismo tiempo con un sonómetro o app de referencia. " +
                    "Si el medidor de referencia marca 5 dB más que SERUIDO, usa +5. " +
                    "Aun calibrada, sigue siendo una aproximación y no una medición profesional.",
                color = SeruidoColores.Gris,
                fontSize = 12.sp
            )
        }

        OutlinedButton(
            onClick = { alGuardar(Ajustes()) },
            modifier = Modifier.fillMaxWidth()
        ) { Text("Restablecer valores por defecto") }
    }
}
