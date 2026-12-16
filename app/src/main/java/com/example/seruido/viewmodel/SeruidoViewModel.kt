package com.example.seruido.viewmodel

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.seruido.data.Ajustes
import com.example.seruido.data.AjustesStore
import com.example.seruido.data.Registro
import com.example.seruido.data.RegistroRepository
import com.example.seruido.data.SeruidoDatabase
import com.example.seruido.data.TipoRegistro
import com.example.seruido.util.Coordenadas
import com.example.seruido.util.NotificadorAlertas
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.security.MessageDigest

/**
 * Estado global de la app: sesión del usuario, registros guardados y ajustes.
 *
 * AUTENTICACIÓN: es un acceso LOCAL DE DEMOSTRACIÓN. No hay servidor y no es una
 * autenticación real de producción. Solo se guarda el nombre de usuario de la sesión
 * (nunca la contraseña); la contraseña de demostración se compara por su hash SHA-256.
 */
class SeruidoViewModel(app: Application) : AndroidViewModel(app) {

    private val repositorio = RegistroRepository(SeruidoDatabase.obtener(app).registroDao())
    private val preferencias = app.getSharedPreferences("seruido_sesion", Context.MODE_PRIVATE)

    private val _usuario = MutableStateFlow(preferencias.getString(CLAVE_USUARIO, null))
    val usuario: StateFlow<String?> = _usuario.asStateFlow()

    private val _ajustes = MutableStateFlow(AjustesStore.leer(app))
    val ajustes: StateFlow<Ajustes> = _ajustes.asStateFlow()

    val registros: StateFlow<List<Registro>> = repositorio.registros.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = emptyList()
    )

    /** Devuelve un mensaje de error, o null si el acceso fue correcto. */
    fun iniciarSesion(usuarioIngresado: String, clave: String): String? {
        val nombre = usuarioIngresado.trim().lowercase()
        if (nombre.isEmpty()) return "Escribe tu usuario o correo."
        if (clave.isEmpty()) return "Escribe tu contraseña."
        if (nombre !in USUARIOS_DEMO || sha256(clave) != HASH_CLAVE_DEMO) {
            return "Usuario o contraseña incorrectos."
        }
        preferencias.edit().putString(CLAVE_USUARIO, nombre).apply()
        _usuario.value = nombre
        return null
    }

    fun cerrarSesion() {
        preferencias.edit().remove(CLAVE_USUARIO).apply()
        _usuario.value = null
    }

    fun actualizarAjustes(nuevo: Ajustes) {
        AjustesStore.guardar(getApplication<Application>(), nuevo)
        _ajustes.value = nuevo
    }

    /**
     * Guarda un registro. Devuelve true si supera el umbral de alerta (y las alertas están
     * activas); en ese caso también se envía una notificación local.
     */
    fun guardarRegistro(
        zona: String,
        nivelDb: Double,
        comentario: String,
        tipo: TipoRegistro,
        coordenadas: Coordenadas?
    ): Boolean {
        val zonaLimpia = zona.trim()
        viewModelScope.launch {
            repositorio.guardar(
                Registro(
                    zona = zonaLimpia,
                    nivelDb = nivelDb,
                    comentario = comentario.trim(),
                    fechaHora = System.currentTimeMillis(),
                    tipo = tipo.name,
                    latitud = coordenadas?.latitud,
                    longitud = coordenadas?.longitud
                )
            )
        }
        val actuales = _ajustes.value
        val supera = actuales.alertasActivas && nivelDb >= actuales.umbralDb
        if (supera) {
            NotificadorAlertas.notificar(getApplication<Application>(), zonaLimpia, nivelDb, actuales.umbralDb)
        }
        return supera
    }

    fun eliminarRegistro(id: Long) {
        viewModelScope.launch { repositorio.eliminar(id) }
    }

    private fun sha256(texto: String): String =
        MessageDigest.getInstance("SHA-256")
            .digest(texto.toByteArray(Charsets.UTF_8))
            .joinToString("") { "%02x".format(it) }

    private companion object {
        const val CLAVE_USUARIO = "usuario"
        val USUARIOS_DEMO = setOf("demo", "demo@seruido.app")

        // SHA-256 de la contraseña de demostración (ver pantalla de inicio de sesión).
        const val HASH_CLAVE_DEMO =
            "778ccda00d7a4eb353bf885c6b99df2e445d495de639ee3372c25ce38d30b43e"
    }
}
