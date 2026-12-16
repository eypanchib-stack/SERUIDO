package com.example.seruido.util

import android.Manifest
import android.annotation.SuppressLint
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.seruido.MainActivity

/** Notificación local cuando un registro supera el umbral de ruido configurado. */
object NotificadorAlertas {
    private const val CANAL = "alertas_ruido"

    fun crearCanal(context: Context) {
        val canal = NotificationChannel(CANAL, "Alertas de ruido alto", NotificationManager.IMPORTANCE_HIGH)
        canal.description = "Avisos cuando un registro supera tu umbral de ruido"
        context.getSystemService(NotificationManager::class.java).createNotificationChannel(canal)
    }

    fun tienePermiso(context: Context): Boolean =
        Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) ==
            PackageManager.PERMISSION_GRANTED

    @SuppressLint("MissingPermission")
    fun notificar(context: Context, zona: String, db: Double, umbral: Double) {
        if (!tienePermiso(context)) return
        val intent = Intent(context, MainActivity::class.java)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
        val pendiente = PendingIntent.getActivity(
            context, 0, intent, PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
        val notificacion = NotificationCompat.Builder(context, CANAL)
            .setSmallIcon(android.R.drawable.stat_sys_warning)
            .setContentTitle("Ruido alto en $zona")
            .setContentText("${db.comoDb()} dB supera tu umbral de ${umbral.comoDb()} dB")
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(pendiente)
            .build()
        NotificationManagerCompat.from(context)
            .notify((System.currentTimeMillis() % Int.MAX_VALUE).toInt(), notificacion)
    }
}
