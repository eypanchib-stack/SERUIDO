package com.example.seruido.ui.screens

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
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
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import com.example.seruido.ui.components.IndicadorNivel
import com.example.seruido.ui.components.PuntoNivel
import com.example.seruido.ui.components.SelectorUbicacion
import com.example.seruido.ui.components.TarjetaSeruido
import com.example.seruido.ui.theme.SeruidoColores
import com.example.seruido.util.Coordenadas
import com.example.seruido.util.comoDb
import com.example.seruido.viewmodel.MedicionViewModel

private fun tienePermisoMicrofono(contexto: Context): Boolean =
    ContextCompat.checkSelfPermission(contexto, Manifest.permission.RECORD_AUDIO) ==
        PackageManager.PERMISSION_GRANTED

@Composable
fun MedirScreen(
    vm: MedicionViewModel,
    umbralDb: Double,
    alertasActivas: Boolean,
    alGuardar: (zona: String, nivelDb: Double, comentario: String, ubicacion: Coordenadas?) -> Unit
) {
    val contexto = LocalContext.current
    val actividad = contexto as ComponentActivity

    val nivel by vm.nivel.collectAsState()
    val midiendo by vm.midiendo.collectAsState()
    val error by vm.error.collectAsState()
    val resumen by vm.resumen.collectAsState()

    var permisoDenegado by remember { mutableStateOf(false) }
    var mostrarDialogo by remember { mutableStateOf(false) }
    var nivelAGuardar by remember { mutableDoubleStateOf(0.0) }
    var comentarioAGuardar by remember { mutableStateOf("") }

    fun comenzar() {
        permisoDenegado = false
        vm.reiniciarNivel()
        vm.iniciar()
    }

    val lanzadorPermiso = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { concedido ->
        if (concedido) comenzar() else permisoDenegado = true
    }

    // Libera el micrófono al salir de la pantalla o cuando la app pasa a segundo plano.
    DisposableEffect(actividad) {
        val observador = LifecycleEventObserver { _, evento ->
            if (evento == Lifecycle.Event.ON_STOP) vm.detener()
        }
        actividad.lifecycle.addObserver(observador)
        onDispose {
            actividad.lifecycle.removeObserver(observador)
            vm.detener()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Estado de la medición
        Row(verticalAlignment = Alignment.CenterVertically) {
            val pulso = rememberInfiniteTransition(label = "pulso")
            val alfa by pulso.animateFloat(
                initialValue = 0.25f,
                targetValue = 1f,
                animationSpec = infiniteRepeatable(tween(700), RepeatMode.Reverse),
                label = "alfa"
            )
            if (midiendo) {
                PuntoNivel(SeruidoColores.Rojo)
                Text(
                    "  Medición activa",
                    color = SeruidoColores.Rojo,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.alpha(alfa)
                )
            } else {
                PuntoNivel(SeruidoColores.Gris)
                Text("  Medición detenida", color = SeruidoColores.Gris, fontWeight = FontWeight.SemiBold)
            }
        }

        if (alertasActivas && midiendo && nivel >= umbralDb) {
            TarjetaSeruido {
                Text(
                    "⚠ Ruido alto: ${nivel.comoDb()} dB supera tu umbral de ${umbralDb.comoDb()} dB",
                    color = SeruidoColores.Rojo,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp
                )
            }
        }

        IndicadorNivel(db = nivel, tamano = 250.dp)

        Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
            Button(
                onClick = {
                    if (tienePermisoMicrofono(contexto)) {
                        comenzar()
                    } else {
                        lanzadorPermiso.launch(Manifest.permission.RECORD_AUDIO)
                    }
                },
                enabled = !midiendo,
                modifier = Modifier.weight(1f).height(52.dp)
            ) { Text("Comenzar") }

            Button(
                onClick = { vm.detener() },
                enabled = midiendo,
                modifier = Modifier.weight(1f).height(52.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = SeruidoColores.Rojo,
                    contentColor = SeruidoColores.Fondo
                )
            ) { Text("Detener") }
        }

        if (resumen.lecturas > 0) {
            TarjetaSeruido {
                Text("RESUMEN DE LA SESIÓN", color = SeruidoColores.Gris, fontSize = 12.sp)
                Spacer(Modifier.height(6.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Promedio: ${resumen.promedio.comoDb()} dB", color = SeruidoColores.Blanco, fontSize = 13.sp)
                    Text("Máx: ${resumen.maximo.comoDb()}", color = SeruidoColores.Rojo, fontSize = 13.sp)
                    Text("Mín: ${resumen.minimo.comoDb()}", color = SeruidoColores.Verde, fontSize = 13.sp)
                }
                Text("${resumen.lecturas} lecturas", color = SeruidoColores.Gris, fontSize = 11.sp)
            }
        }

        OutlinedButton(
            onClick = {
                nivelAGuardar = resumen.promedio
                comentarioAGuardar =
                    "Promedio de ${resumen.lecturas} lecturas · máx ${resumen.maximo.comoDb()} dB · mín ${resumen.minimo.comoDb()} dB"
                mostrarDialogo = true
            },
            enabled = resumen.lecturas > 0,
            modifier = Modifier.fillMaxWidth().height(48.dp)
        ) { Text("Guardar la sesión (promedio ${resumen.promedio.comoDb()} dB)") }

        if (permisoDenegado) {
            TarjetaSeruido {
                Text(
                    "Permiso de micrófono denegado",
                    color = SeruidoColores.Rojo,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    "Sin el permiso no se puede medir. Puedes concederlo desde los ajustes de la aplicación.",
                    color = SeruidoColores.Gris,
                    fontSize = 13.sp
                )
                TextButton(onClick = {
                    contexto.startActivity(
                        Intent(
                            Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                            Uri.fromParts("package", contexto.packageName, null)
                        )
                    )
                }) { Text("Abrir ajustes") }
            }
        }

        error?.let {
            TarjetaSeruido {
                Text(it, color = SeruidoColores.Rojo, fontSize = 13.sp)
                TextButton(onClick = { vm.limpiarError() }) { Text("Entendido") }
            }
        }

        TarjetaSeruido {
            Text("Aviso sobre la precisión", color = SeruidoColores.Blanco, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(4.dp))
            Text(
                "El valor es una estimación aproximada basada en la amplitud del micrófono. " +
                    "Puedes ajustarla en «Ajustes y alertas > Calibración», pero no es una medición acústica " +
                    "profesional (dB SPL) y puede variar según el dispositivo. " +
                    "En el emulador, el micrófono virtual puede no captar sonido real.",
                color = SeruidoColores.Gris,
                fontSize = 12.sp,
                textAlign = TextAlign.Start
            )
        }
    }

    if (mostrarDialogo) {
        DialogoGuardarMedicion(
            nivelDb = nivelAGuardar,
            comentarioInicial = comentarioAGuardar,
            alCancelar = { mostrarDialogo = false },
            alConfirmar = { zona, comentario, ubicacion ->
                alGuardar(zona, nivelAGuardar, comentario, ubicacion)
                mostrarDialogo = false
            }
        )
    }
}

@Composable
private fun DialogoGuardarMedicion(
    nivelDb: Double,
    comentarioInicial: String,
    alCancelar: () -> Unit,
    alConfirmar: (String, String, Coordenadas?) -> Unit
) {
    var zona by remember { mutableStateOf("") }
    var comentario by remember { mutableStateOf(comentarioInicial) }
    var ubicacion by remember { mutableStateOf<Coordenadas?>(null) }
    var errorZona by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = alCancelar,
        containerColor = SeruidoColores.Tarjeta,
        title = { Text("Guardar medición: ${nivelDb.comoDb()} dB") },
        text = {
            Column(
                Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = zona,
                    onValueChange = { zona = it.take(60); errorZona = null },
                    label = { Text("Nombre de la zona") },
                    singleLine = true,
                    isError = errorZona != null,
                    supportingText = { errorZona?.let { Text(it) } },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = comentario,
                    onValueChange = { comentario = it.take(200) },
                    label = { Text("Comentario (opcional)") },
                    modifier = Modifier.fillMaxWidth()
                )
                SelectorUbicacion(ubicacion = ubicacion, alCambiar = { ubicacion = it })
            }
        },
        confirmButton = {
            TextButton(onClick = {
                if (zona.isBlank()) {
                    errorZona = "Escribe el nombre de la zona."
                } else {
                    alConfirmar(zona, comentario, ubicacion)
                }
            }) { Text("Guardar") }
        },
        dismissButton = { TextButton(onClick = alCancelar) { Text("Cancelar") } }
    )
}
