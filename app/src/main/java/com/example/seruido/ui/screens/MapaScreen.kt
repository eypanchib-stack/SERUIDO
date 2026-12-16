package com.example.seruido.ui.screens

import android.content.Context
import android.graphics.Color as ColorAndroid
import android.graphics.drawable.GradientDrawable
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.FilterChip
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import com.example.seruido.data.Registro
import com.example.seruido.data.TipoRegistro
import com.example.seruido.ui.components.LeyendaNiveles
import com.example.seruido.ui.components.PuntoNivel
import com.example.seruido.ui.components.TarjetaSeruido
import com.example.seruido.ui.theme.SeruidoColores
import com.example.seruido.util.Coordenadas
import com.example.seruido.util.NivelRuido
import com.example.seruido.util.UbicacionHelper
import com.example.seruido.util.comoDb
import com.example.seruido.util.comoFechaHora
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.Marker

private fun hayInternet(contexto: Context): Boolean {
    val manager = contexto.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
        ?: return false
    val red = manager.activeNetwork ?: return false
    val capacidades = manager.getNetworkCapabilities(red) ?: return false
    return capacidades.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
}

/**
 * Mapa REAL (OpenStreetMap con osmdroid, no requiere API key).
 * Solo se dibujan los registros que el usuario guardó CON ubicación: no hay puntos inventados.
 * Necesita internet para descargar los mosaicos del mapa.
 */
@Composable
fun MapaScreen(registros: List<Registro>) {
    val contexto = LocalContext.current
    // En setContent el contexto es la propia Activity (que es un LifecycleOwner).
    val actividad = contexto as ComponentActivity

    var filtroNivel by remember { mutableStateOf<NivelRuido?>(null) }
    val conUbicacion = remember(registros, filtroNivel) {
        registros.filter {
            it.latitud != null && it.longitud != null &&
                (filtroNivel == null || NivelRuido.de(it.nivelDb) == filtroNivel)
        }
    }
    var seleccionado by remember { mutableStateOf<Registro?>(null) }
    var miUbicacion by remember { mutableStateOf<Coordenadas?>(null) }
    var pedidosDeCentrado by remember { mutableIntStateOf(0) }
    val ultimoConteo = remember { intArrayOf(-1) }
    val ultimoCentrado = remember { intArrayOf(0) }
    val conInternet = remember { hayInternet(contexto) }

    val vistaMapa = remember {
        MapView(contexto).apply {
            setTileSource(TileSourceFactory.MAPNIK)
            setUseDataConnection(true)
            setMultiTouchControls(true)
            minZoomLevel = 3.0
            controller.setZoom(13.0)
            // Centro inicial por defecto (Bogotá); se mueve al registro más reciente con ubicación.
            controller.setCenter(GeoPoint(4.7110, -74.0721))
            // Mientras los mosaicos cargan se ve una cuadrícula visible, no un hueco vacío.
            overlayManager.tilesOverlay.setLoadingBackgroundColor(0xFF223450.toInt())
            overlayManager.tilesOverlay.setLoadingLineColor(0xFF3F5679.toInt())
        }
    }

    fun buscarMiUbicacion() {
        Toast.makeText(contexto, "Buscando tu ubicación…", Toast.LENGTH_SHORT).show()
        UbicacionHelper.obtenerActual(contexto) { coordenadas ->
            if (coordenadas == null) {
                Toast.makeText(
                    contexto,
                    "No se pudo obtener tu ubicación. Activa el GPS del teléfono.",
                    Toast.LENGTH_LONG
                ).show()
            } else {
                miUbicacion = coordenadas
                pedidosDeCentrado += 1
            }
        }
    }

    val lanzadorPermiso = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { resultado ->
        if (resultado.values.any { it }) {
            buscarMiUbicacion()
        } else {
            Toast.makeText(contexto, "Permiso de ubicación denegado.", Toast.LENGTH_SHORT).show()
        }
    }

    DisposableEffect(actividad) {
        val observador = LifecycleEventObserver { _, evento ->
            when (evento) {
                Lifecycle.Event.ON_RESUME -> vistaMapa.onResume()
                Lifecycle.Event.ON_PAUSE -> vistaMapa.onPause()
                else -> Unit
            }
        }
        actividad.lifecycle.addObserver(observador)
        onDispose {
            actividad.lifecycle.removeObserver(observador)
            vistaMapa.onPause()
            vistaMapa.onDetach()
        }
    }

    val tranquilas = conUbicacion.count { NivelRuido.de(it.nivelDb) == NivelRuido.TRANQUILO }
    val ruidosas = conUbicacion.count {
        NivelRuido.de(it.nivelDb).let { n -> n == NivelRuido.ALTO || n == NivelRuido.MUY_ALTO }
    }

    Column(
        Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (!conInternet) {
            TarjetaSeruido {
                Text("Sin conexión a internet", color = SeruidoColores.Rojo, fontWeight = FontWeight.Bold)
                Text(
                    "El mapa descarga sus mosaicos de internet. Conecta el dispositivo a una red y vuelve a abrir esta sección.",
                    color = SeruidoColores.Gris,
                    fontSize = 12.sp
                )
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(16.dp), verticalAlignment = Alignment.CenterVertically) {
            PuntoNivel(NivelRuido.TRANQUILO.color)
            Text("Zonas tranquilas: $tranquilas", color = SeruidoColores.Blanco, fontSize = 13.sp)
            PuntoNivel(NivelRuido.MUY_ALTO.color)
            Text("Zonas ruidosas: $ruidosas", color = SeruidoColores.Blanco, fontSize = 13.sp)
        }

        Row(
            Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FilterChip(selected = filtroNivel == null, onClick = { filtroNivel = null }, label = { Text("Todos") })
            NivelRuido.entries.forEach { nivel ->
                FilterChip(
                    selected = filtroNivel == nivel,
                    onClick = { filtroNivel = nivel },
                    label = { Text(nivel.etiqueta) }
                )
            }
        }

        OutlinedButton(
            onClick = {
                if (UbicacionHelper.tienePermiso(contexto)) {
                    buscarMiUbicacion()
                } else {
                    lanzadorPermiso.launch(
                        arrayOf(
                            android.Manifest.permission.ACCESS_FINE_LOCATION,
                            android.Manifest.permission.ACCESS_COARSE_LOCATION
                        )
                    )
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) { Text("Centrar el mapa en mi ubicación") }

        Box(
            Modifier
                .weight(1f)
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
        ) {
            AndroidView(
                modifier = Modifier.fillMaxSize(),
                factory = { vistaMapa },
                update = { vista ->
                    vista.overlays.clear()
                    conUbicacion.forEach { registro ->
                        val marcador = Marker(vista)
                        marcador.setPosition(GeoPoint(registro.latitud!!, registro.longitud!!))
                        marcador.setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_CENTER)
                        marcador.setIcon(circuloDeColor(NivelRuido.de(registro.nivelDb).color.toArgb()))
                        marcador.setTitle(registro.zona)
                        marcador.setInfoWindow(null)
                        marcador.setOnMarkerClickListener { _, _ ->
                            seleccionado = registro
                            true
                        }
                        vista.overlays.add(marcador)
                    }
                    val yo = miUbicacion
                    if (yo != null) {
                        val punto = Marker(vista)
                        punto.setPosition(GeoPoint(yo.latitud, yo.longitud))
                        punto.setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_CENTER)
                        punto.setIcon(circuloDeColor(ColorAndroid.parseColor("#35B6F6"), 44))
                        punto.setTitle("Tú")
                        punto.setInfoWindow(null)
                        vista.overlays.add(punto)
                    }
                    if (ultimoConteo[0] != conUbicacion.size) {
                        ultimoConteo[0] = conUbicacion.size
                        conUbicacion.firstOrNull()?.let {
                            vista.controller.setCenter(GeoPoint(it.latitud!!, it.longitud!!))
                        }
                    }
                    if (yo != null && ultimoCentrado[0] != pedidosDeCentrado) {
                        ultimoCentrado[0] = pedidosDeCentrado
                        vista.controller.setZoom(16.0)
                        vista.controller.animateTo(GeoPoint(yo.latitud, yo.longitud))
                    }
                    vista.invalidate()
                }
            )
            if (conUbicacion.isEmpty()) {
                Box(
                    Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .padding(12.dp)
                ) {
                    TarjetaSeruido {
                        Text(
                            "Aún no hay registros con ubicación",
                            color = SeruidoColores.Blanco,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Text(
                            "En «Añadir datos» o al guardar una medición, usa «Usar mi ubicación actual» para ver el punto aquí.",
                            color = SeruidoColores.Gris,
                            fontSize = 12.sp,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        }

        seleccionado?.let { registro ->
            val nivel = NivelRuido.de(registro.nivelDb)
            TarjetaSeruido {
                Text(registro.zona, color = SeruidoColores.Blanco, fontWeight = FontWeight.Bold)
                Text(
                    "${registro.nivelDb.comoDb()} dB · ${nivel.etiqueta}",
                    color = nivel.color,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    "${registro.fechaHora.comoFechaHora()} · ${TipoRegistro.desde(registro.tipo).etiqueta}",
                    color = SeruidoColores.Gris,
                    fontSize = 12.sp
                )
                if (registro.comentario.isNotBlank()) {
                    Text(registro.comentario, color = SeruidoColores.Gris, fontSize = 12.sp)
                }
            }
        } ?: LeyendaNiveles()

        Text(
            "Mapa © colaboradores de OpenStreetMap · Si ves cuadros vacíos, revisa tu conexión a internet.",
            color = SeruidoColores.Gris,
            fontSize = 10.sp
        )
    }
}

private fun circuloDeColor(color: Int, tamano: Int = 60): GradientDrawable =
    GradientDrawable().apply {
        shape = GradientDrawable.OVAL
        setColor(color)
        setStroke(4, ColorAndroid.WHITE)
        setSize(tamano, tamano)
    }
