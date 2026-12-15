package com.example.pizzeriaapp.android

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
        val estado = intent?.getStringExtra(EXTRA_ESTADO) ?: "Actualizado"
        val titulo = "Pedido #$id: $estado"
        val notificacion: Notification = NotificationCompat.Builder(this, CANAL)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle("PizzeriaApp: seguimiento")
            .setContentText(titulo)
            .setStyle(NotificationCompat.BigTextStyle().bigText(titulo))
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setOngoing(true)
            .build()
        startForeground(NOTIFICACION_ID, notificacion)
        EstadoAndroid.registrarEvento("Servicio activo: $titulo (visible incluso al salir de la app).")
        tareaFin?.let { manejador.removeCallbacks(it) }
        tareaFin = Runnable { stopForeground(STOP_FOREGROUND_REMOVE); stopSelf() }
        manejador.postDelayed(tareaFin!!, 30_000L) // Duración máxima de esta demo; NO simula una operación.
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
