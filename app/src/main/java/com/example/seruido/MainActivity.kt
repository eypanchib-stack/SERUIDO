package com.example.seruido

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import com.example.seruido.ui.SeruidoApp
import com.example.seruido.ui.theme.TemaSeruido
import com.example.seruido.util.NotificadorAlertas
import com.example.seruido.viewmodel.MedicionViewModel
import com.example.seruido.viewmodel.SeruidoViewModel
import org.osmdroid.config.Configuration
import java.io.File

class MainActivity : ComponentActivity() {

    private val seruidoVm: SeruidoViewModel by viewModels()
    private val medicionVm: MedicionViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT)
        )
        NotificadorAlertas.crearCanal(this)
        configurarMapa()
        setContent {
            TemaSeruido {
                SeruidoApp(seruidoVm, medicionVm)
            }
        }
    }

    /** osmdroid exige un "user agent" y una carpeta de caché para los mosaicos del mapa. */
    private fun configurarMapa() {
        val configuracion = Configuration.getInstance()
        configuracion.load(applicationContext, getSharedPreferences("osmdroid", MODE_PRIVATE))
        configuracion.userAgentValue = "SERUIDO/1.0 (proyecto academico Android; contacto: estudiante@seruido.app)"
        val base = File(cacheDir, "osmdroid")
        configuracion.osmdroidBasePath = base
        configuracion.osmdroidTileCache = File(base, "tiles")
    }
}
