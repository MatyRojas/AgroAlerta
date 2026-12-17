package com.example.evaluacion2.ui.Components

import android.Manifest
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
import com.example.evaluacion2.MainActivity

object Notificador {

    private const val CANAL = "alertas_agroalerta"

    fun crearCanal(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val canal = NotificationChannel(
                CANAL,
                "Alertas de AgroAlerta",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Notificaciones de cambios en sensores y actuadores"
                enableVibration(true)
            }

            val manager =
                context.getSystemService(NotificationManager::class.java)

            manager.createNotificationChannel(canal)
        }
    }

    fun permitido(context: Context): Boolean {
        if (
            Build.VERSION.SDK_INT >= 33 &&
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            return false
        }

        return NotificationManagerCompat
            .from(context)
            .areNotificationsEnabled()
    }

    private fun nombreEstado(estado: String): String {
        return when (estado) {
            "FUNCIONANDO" -> "Funcionando"
            "CON_FALLA" -> "Con falla"
            "MANTENIMIENTO" -> "En mantenimiento"
            else -> estado
        }
    }

    fun mostrar(
        context: Context,
        sensorId: Int,
        nombreSensor: String,
        cuartelId: String,
        nombreCuartel: String,
        estadoAnterior: String,
        estadoNuevo: String
    ): Boolean {

        if (!permitido(context)) return false

        val intent = Intent(
            context,
            MainActivity::class.java
        ).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or
                    Intent.FLAG_ACTIVITY_CLEAR_TOP
        }

        val pendingIntent = PendingIntent.getActivity(
            context,
            sensorId,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or
                    PendingIntent.FLAG_IMMUTABLE
        )

        val titulo = when (estadoNuevo) {
            "CON_FALLA" -> "¡Falla detectada!"
            "MANTENIMIENTO" -> "Mantenimiento requerido"
            "FUNCIONANDO" -> "Sensor recuperado"
            else -> "Cambio de estado"
        }

        val anterior = nombreEstado(estadoAnterior)
        val nuevo = nombreEstado(estadoNuevo)

        val detalle =
            "$nombreSensor en $nombreCuartel: $anterior → $nuevo"

        val notificacion = NotificationCompat.Builder(
            context,
            CANAL
        )
            .setSmallIcon(android.R.drawable.stat_sys_warning)
            .setContentTitle(titulo)
            .setContentText(detalle)
            .setStyle(
                NotificationCompat.BigTextStyle()
                    .bigText("$detalle\nCuartel: $cuartelId")
            )
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .build()

        return try {
            NotificationManagerCompat
                .from(context)
                .notify(100000 + sensorId, notificacion)

            true
        } catch (e: SecurityException) {
            false
        }
    }

    fun mostrarActuador(
        context: Context,
        actuadorId: Int,
        nombreActuador: String,
        cuartelId: String,
        nombreCuartel: String,
        estadoAnterior: Int,
        estadoNuevo: Int
    ): Boolean {

        if (!permitido(context)) return false

        val intent = Intent(
            context,
            MainActivity::class.java
        ).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or
                    Intent.FLAG_ACTIVITY_CLEAR_TOP
        }

        val pendingIntent = PendingIntent.getActivity(
            context,
            100000 + actuadorId,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or
                    PendingIntent.FLAG_IMMUTABLE
        )

        val anterior = if (estadoAnterior == 1) "Activado" else "Desactivado"
        val nuevo = if (estadoNuevo == 1) "Activado" else "Desactivado"

        val titulo = if (estadoNuevo == 1) {
            "Actuador activado"
        } else {
            "Actuador desactivado"
        }

        val detalle =
            "$nombreActuador en $nombreCuartel: $anterior → $nuevo"

        val notificacion = NotificationCompat.Builder(
            context,
            CANAL
        )
            .setSmallIcon(android.R.drawable.stat_sys_warning)
            .setContentTitle(titulo)
            .setContentText(detalle)
            .setStyle(
                NotificationCompat.BigTextStyle()
                    .bigText("$detalle\nCuartel: $cuartelId")
            )
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .build()

        return try {
            NotificationManagerCompat
                .from(context)
                .notify(200000 + actuadorId, notificacion)

            true
        } catch (e: SecurityException) {
            false
        }
    }
}
