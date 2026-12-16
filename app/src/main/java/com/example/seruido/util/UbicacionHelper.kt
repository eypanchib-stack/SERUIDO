package com.example.seruido.util

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.os.Build
import android.os.Bundle
import android.os.Looper
import androidx.core.content.ContextCompat

data class Coordenadas(val latitud: Double, val longitud: Double)

object UbicacionHelper {

    fun tienePermiso(context: Context): Boolean =
        ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) ==
            PackageManager.PERMISSION_GRANTED ||
            ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) ==
            PackageManager.PERMISSION_GRANTED

    /** Última ubicación conocida del sistema; puede ser null si el dispositivo aún no tiene una. */
    @SuppressLint("MissingPermission")
    fun ultimaUbicacion(context: Context): Coordenadas? {
        if (!tienePermiso(context)) return null
        val manager = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager
            ?: return null
        val proveedores = listOf(
            LocationManager.GPS_PROVIDER,
            LocationManager.NETWORK_PROVIDER,
            LocationManager.PASSIVE_PROVIDER
        )
        val mejor = proveedores
            .mapNotNull { proveedor ->
                try {
                    manager.getLastKnownLocation(proveedor)
                } catch (e: Exception) {
                    null
                }
            }
            .maxByOrNull { it.time }
        return mejor?.let { Coordenadas(it.latitude, it.longitude) }
    }

    /**
     * Pide una ubicación NUEVA al GPS o a la red (útil en un celular real, donde la
     * "última conocida" suele estar vacía). Si no hay GPS ni red, usa la última conocida.
     * [alRecibir] se llama en el hilo principal con las coordenadas o null.
     */
    @SuppressLint("MissingPermission")
    fun obtenerActual(context: Context, alRecibir: (Coordenadas?) -> Unit) {
        if (!tienePermiso(context)) {
            alRecibir(null)
            return
        }
        val manager = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager
        if (manager == null) {
            alRecibir(null)
            return
        }
        val proveedor = listOf(LocationManager.GPS_PROVIDER, LocationManager.NETWORK_PROVIDER)
            .firstOrNull { nombre ->
                try {
                    manager.isProviderEnabled(nombre)
                } catch (e: Exception) {
                    false
                }
            }
        if (proveedor == null) {
            alRecibir(ultimaUbicacion(context))
            return
        }
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                manager.getCurrentLocation(
                    proveedor,
                    null,
                    ContextCompat.getMainExecutor(context)
                ) { ubicacion ->
                    val resultado = ubicacion?.let { Coordenadas(it.latitude, it.longitude) }
                    alRecibir(resultado ?: ultimaUbicacion(context))
                }
            } else {
                @Suppress("DEPRECATION")
                manager.requestSingleUpdate(
                    proveedor,
                    object : LocationListener {
                        override fun onLocationChanged(location: Location) {
                            alRecibir(Coordenadas(location.latitude, location.longitude))
                        }

                        @Deprecated("Necesario en Android anterior a 11")
                        override fun onStatusChanged(provider: String?, status: Int, extras: Bundle?) {
                        }

                        override fun onProviderEnabled(provider: String) {}
                        override fun onProviderDisabled(provider: String) {}
                    },
                    Looper.getMainLooper()
                )
            }
        } catch (e: Exception) {
            alRecibir(ultimaUbicacion(context))
        }
    }
}
