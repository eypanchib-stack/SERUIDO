package com.example.seruido.ui.screens

import android.widget.Toast
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.seruido.data.Registro
import com.example.seruido.data.TipoRegistro
import com.example.seruido.ui.components.EstadoVacio
import com.example.seruido.ui.components.PuntoNivel
import com.example.seruido.ui.components.TarjetaSeruido
import com.example.seruido.ui.theme.SeruidoColores
import com.example.seruido.util.Exportador
import com.example.seruido.util.NivelRuido
import com.example.seruido.util.comoCoordenada
import com.example.seruido.util.comoDb
import com.example.seruido.util.comoFechaHora
import java.util.Calendar

private fun inicioDelDia(): Long =
    Calendar.getInstance().apply {
        set(Calendar.HOUR_OF_DAY, 0)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
    }.timeInMillis

@Composable
fun HistorialScreen(
    registros: List<Registro>,
    alEliminar: (Long) -> Unit
) {
    val contexto = LocalContext.current
    var tipoFiltro by rememberSaveable { mutableStateOf("TODOS") }
    var nivelFiltro by rememberSaveable { mutableStateOf("TODOS") }
    var rango by rememberSaveable { mutableStateOf("TODO") }
    var busqueda by rememberSaveable { mutableStateOf("") }
    var verFiltros by rememberSaveable { mutableStateOf(false) }
    var detalle by remember { mutableStateOf<Registro?>(null) }
    var porEliminar by remember { mutableStateOf<Registro?>(null) }

    val desde = when (rango) {
        "HOY" -> inicioDelDia()
        "SEMANA" -> System.currentTimeMillis() - 7L * 24 * 60 * 60 * 1000
        else -> 0L
    }
    val visibles = registros.filter { r ->
        (tipoFiltro == "TODOS" || r.tipo == tipoFiltro) &&
            (nivelFiltro == "TODOS" || NivelRuido.de(r.nivelDb).name == nivelFiltro) &&
            r.fechaHora >= desde &&
            (busqueda.isBlank() || r.zona.contains(busqueda.trim(), ignoreCase = true))
    }

    Column(Modifier.fillMaxSize().padding(horizontal = 16.dp)) {
        OutlinedTextField(
            value = busqueda,
            onValueChange = { busqueda = it.take(60) },
            label = { Text("Buscar por zona") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth().padding(top = 8.dp)
        )

        Row(
            Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            TextButton(onClick = { verFiltros = !verFiltros }) {
                Text(if (verFiltros) "Ocultar filtros ▲" else "Filtros ▼")
            }
            Text("${visibles.size} de ${registros.size}", color = SeruidoColores.Gris, fontSize = 12.sp)
            TextButton(
                enabled = visibles.isNotEmpty(),
                onClick = {
                    try {
                        contexto.startActivity(Exportador.crearIntentCompartir(contexto, visibles))
                    } catch (e: Exception) {
                        Toast.makeText(contexto, "No se pudo exportar el historial.", Toast.LENGTH_LONG).show()
                    }
                }
            ) { Text("Exportar CSV") }
        }

        if (verFiltros) {
            Text("Tipo", color = SeruidoColores.Gris, fontSize = 11.sp)
            Row(
                Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(selected = tipoFiltro == "TODOS", onClick = { tipoFiltro = "TODOS" }, label = { Text("Todos") })
                TipoRegistro.entries.forEach { tipo ->
                    FilterChip(
                        selected = tipoFiltro == tipo.name,
                        onClick = { tipoFiltro = tipo.name },
                        label = { Text(tipo.etiqueta) }
                    )
                }
            }
            Text("Nivel", color = SeruidoColores.Gris, fontSize = 11.sp, modifier = Modifier.padding(top = 6.dp))
            Row(
                Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(selected = nivelFiltro == "TODOS", onClick = { nivelFiltro = "TODOS" }, label = { Text("Todos") })
                NivelRuido.entries.forEach { nivel ->
                    FilterChip(
                        selected = nivelFiltro == nivel.name,
                        onClick = { nivelFiltro = nivel.name },
                        label = { Text(nivel.etiqueta) }
                    )
                }
            }
            Text("Fecha", color = SeruidoColores.Gris, fontSize = 11.sp, modifier = Modifier.padding(top = 6.dp))
            Row(
                Modifier.horizontalScroll(rememberScrollState()).padding(bottom = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(selected = rango == "TODO", onClick = { rango = "TODO" }, label = { Text("Todo") })
                FilterChip(selected = rango == "HOY", onClick = { rango = "HOY" }, label = { Text("Hoy") })
                FilterChip(selected = rango == "SEMANA", onClick = { rango = "SEMANA" }, label = { Text("Últimos 7 días") })
            }
        }

        if (visibles.isEmpty()) {
            EstadoVacio(
                titulo = "No hay registros",
                detalle = if (registros.isEmpty()) {
                    "Guarda una medición con el micrófono o añade datos manualmente y aparecerán aquí."
                } else {
                    "Ningún registro coincide con la búsqueda o los filtros."
                },
                modifier = Modifier.padding(top = 32.dp)
            )
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(visibles, key = { it.id }) { registro ->
                    FilaRegistro(
                        registro = registro,
                        alAbrir = { detalle = registro },
                        alEliminar = { porEliminar = registro }
                    )
                }
                item { Row(Modifier.padding(8.dp)) {} }
            }
        }
    }

    detalle?.let { registro ->
        val nivel = NivelRuido.de(registro.nivelDb)
        AlertDialog(
            onDismissRequest = { detalle = null },
            containerColor = SeruidoColores.Tarjeta,
            title = { Text(registro.zona) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("${registro.nivelDb.comoDb()} dB · ${nivel.etiqueta}", color = nivel.color, fontWeight = FontWeight.Bold)
                    Text("Fecha y hora: ${registro.fechaHora.comoFechaHora()}")
                    Text("Tipo: ${TipoRegistro.desde(registro.tipo).etiqueta}")
                    Text("Comentario: " + registro.comentario.ifBlank { "Sin comentario" })
                    val lat = registro.latitud
                    val lon = registro.longitud
                    Text(
                        if (lat != null && lon != null) {
                            "Ubicación: ${lat.comoCoordenada()}, ${lon.comoCoordenada()}"
                        } else {
                            "Ubicación: no registrada"
                        }
                    )
                    if (registro.tipo == TipoRegistro.MEDICION.name) {
                        Text(
                            "Valor estimado con el micrófono, sin calibración profesional.",
                            color = SeruidoColores.Gris,
                            fontSize = 12.sp
                        )
                    }
                }
            },
            confirmButton = { TextButton(onClick = { detalle = null }) { Text("Cerrar") } }
        )
    }

    porEliminar?.let { registro ->
        AlertDialog(
            onDismissRequest = { porEliminar = null },
            containerColor = SeruidoColores.Tarjeta,
            title = { Text("¿Eliminar registro?") },
            text = { Text("Se borrará «${registro.zona}» (${registro.nivelDb.comoDb()} dB). Esta acción no se puede deshacer.") },
            confirmButton = {
                TextButton(onClick = {
                    alEliminar(registro.id)
                    porEliminar = null
                }) { Text("Eliminar", color = SeruidoColores.Rojo) }
            },
            dismissButton = { TextButton(onClick = { porEliminar = null }) { Text("Cancelar") } }
        )
    }
}

@Composable
private fun FilaRegistro(registro: Registro, alAbrir: () -> Unit, alEliminar: () -> Unit) {
    val nivel = NivelRuido.de(registro.nivelDb)
    TarjetaSeruido(Modifier.clickable { alAbrir() }) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            PuntoNivel(nivel.color, tamano = 14.dp)
            Column(Modifier.weight(1f).padding(horizontal = 12.dp)) {
                Text(registro.zona, color = SeruidoColores.Blanco, fontWeight = FontWeight.Bold)
                Text(
                    "${registro.fechaHora.comoFechaHora()} · ${TipoRegistro.desde(registro.tipo).etiqueta}",
                    color = SeruidoColores.Gris,
                    fontSize = 12.sp
                )
            }
            Text("${registro.nivelDb.comoDb()} dB", color = nivel.color, fontWeight = FontWeight.Bold)
            IconButton(onClick = alEliminar) {
                Icon(Icons.Filled.Delete, contentDescription = "Eliminar registro", tint = SeruidoColores.Gris)
            }
        }
    }
}
