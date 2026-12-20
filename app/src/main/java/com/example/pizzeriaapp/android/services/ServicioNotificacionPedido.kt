package com.example.pizzeriaapp.android.services

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Intent
import android.os.Build
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import androidx.core.app.NotificationCompat
import com.example.pizzeriaapp.android.state.EstadoAndroid

/** Servicio en primer plano breve: muestra un cambio de estado y sigue activo en segundo plano. */
class ServicioNotificacionPedido : Service() {
    private val manejador = Handler(Looper.getMainLooper())
    private var tareaFin: Runnable? = null

    override fun onCreate() {
        super.onCreate()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val canal = NotificationChannel(CANAL, "Seguimiento de pedidos", NotificationManager.IMPORTANCE_DEFAULT)
            canal.description = "Avisos de salida y entrega de pedidos"
            (getSystemService(NOTIFICATION_SERVICE) as NotificationManager).createNotificationChannel(canal)
        }
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val id = intent?.getIntExtra(EXTRA_ID, -1) ?: -1
        val estado = intent?.getStringExtra(EXTRA_ESTADO) ?: ""
        if (id <= 0 || estado !in setOf("En camino", "Entregado", "Promoción")) {
            stopSelf(startId)
            return START_NOT_STICKY
        }
        val texto = when (estado) {
            "En camino" -> "Pedido #$id: próximo a entregarse."
            "Entregado" -> "Pedido #$id: entregado."
            else -> "Pedido #$id: descuento por cantidad aplicado."
        }
        val notificacion: Notification = NotificationCompat.Builder(this, CANAL)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle("PizzeriaApp · Seguimiento")
            .setContentText(texto)
            .setStyle(NotificationCompat.BigTextStyle().bigText(texto))
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setOngoing(true)
            .build()
        startForeground(NOTIFICACION_ID + (id % 100), notificacion)
        EstadoAndroid.registrarEvento("Servicio activo: $texto")
        tareaFin?.let { manejador.removeCallbacks(it) }
        val tarea = Runnable { stopForeground(STOP_FOREGROUND_REMOVE); stopSelf() }
        tareaFin = tarea
        manejador.postDelayed(tarea, 30_000L)
        return START_NOT_STICKY
    }

    override fun onDestroy() {
        tareaFin?.let { manejador.removeCallbacks(it) }
        super.onDestroy()
    }
    override fun onBind(intent: Intent?): IBinder? = null

    companion object {
        const val EXTRA_ID = "pedido_id"
        const val EXTRA_ESTADO = "pedido_estado"
        private const val CANAL = "seguimiento_pedidos"
        private const val NOTIFICACION_ID = 701
    }
}
