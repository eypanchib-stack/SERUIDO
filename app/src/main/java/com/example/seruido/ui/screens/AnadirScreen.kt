package com.example.seruido.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.seruido.ui.components.SelectorUbicacion
import com.example.seruido.ui.components.TarjetaSeruido
import com.example.seruido.ui.theme.SeruidoColores
import com.example.seruido.util.Coordenadas
import com.example.seruido.util.comoFechaHora
import kotlinx.coroutines.delay

@Composable
fun AnadirScreen(
    alGuardar: (zona: String, nivelDb: Double, comentario: String, ubicacion: Coordenadas?) -> Unit
) {
    var zona by remember { mutableStateOf("") }
    var nivelTexto by remember { mutableStateOf("") }
    var comentario by remember { mutableStateOf("") }
    var ubicacion by remember { mutableStateOf<Coordenadas?>(null) }
    var errorZona by remember { mutableStateOf<String?>(null) }
    var errorNivel by remember { mutableStateOf<String?>(null) }

    // La fecha y la hora se registran automáticamente al guardar; aquí solo se muestran.
    var ahora by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(Unit) {
        while (true) {
            delay(15_000)
            ahora = System.currentTimeMillis()
        }
    }

    fun guardar() {
        val zonaLimpia = zona.trim()
        val nivel = nivelTexto.trim().replace(',', '.').toDoubleOrNull()

        errorZona = when {
            zonaLimpia.isEmpty() -> "Escribe el nombre de la zona."
            zonaLimpia.length < 3 -> "Usa al menos 3 caracteres."
            else -> null
        }
        errorNivel = when {
            nivelTexto.isBlank() -> "Escribe el nivel de ruido en dB."
            nivel == null -> "Escribe un número válido (ejemplo: 65,5)."
            nivel < 0.0 || nivel > 140.0 -> "El nivel debe estar entre 0 y 140 dB."
            else -> null
        }
        if (errorZona != null || errorNivel != null || nivel == null) return

        alGuardar(zonaLimpia, nivel, comentario, ubicacion)
        zona = ""
        nivelTexto = ""
        comentario = ""
        ubicacion = null
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            "Registrar un nivel de ruido manualmente",
            color = SeruidoColores.Blanco,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold
        )
        Text(
            "Usa este formulario si mediste el ruido con otro instrumento o quieres anotar una zona. " +
                "El registro quedará guardado en tu dispositivo y aparecerá en el historial.",
            color = SeruidoColores.Gris,
            fontSize = 13.sp
        )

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
            value = nivelTexto,
            onValueChange = { nivelTexto = it.take(6); errorNivel = null },
            label = { Text("Nivel de ruido (dB)") },
            singleLine = true,
            isError = errorNivel != null,
            supportingText = { errorNivel?.let { Text(it) } },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = comentario,
            onValueChange = { comentario = it.take(200) },
            label = { Text("Descripción o comentario (opcional)") },
            supportingText = { Text("${comentario.length}/200") },
            modifier = Modifier.fillMaxWidth()
        )

        TarjetaSeruido {
            Text("FECHA Y HORA DEL REGISTRO", color = SeruidoColores.Gris, fontSize = 12.sp)
            Text(ahora.comoFechaHora(), color = SeruidoColores.Blanco, fontWeight = FontWeight.Bold)
            Text("Se toma automáticamente al guardar.", color = SeruidoColores.Gris, fontSize = 11.sp)
        }

        SelectorUbicacion(ubicacion = ubicacion, alCambiar = { ubicacion = it })

        Button(onClick = { guardar() }, modifier = Modifier.fillMaxWidth().height(52.dp)) {
            Text("Guardar registro", fontWeight = FontWeight.Bold)
        }
    }
}
