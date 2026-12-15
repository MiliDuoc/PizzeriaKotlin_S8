package com.example.pizzeriaapp

import android.content.Intent
import android.content.IntentFilter
import android.net.wifi.WifiManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.mutableStateOf
import com.example.pizzeriaapp.android.ConectividadReceiver
import com.example.pizzeriaapp.ui.pantallas.PizzeriaPrincipal
import com.example.pizzeriaapp.ui.theme.PizzeriaAppTheme

/** Activity principal: navega con intents explícitos y registra el evento real de Wi-Fi. */
class MainActivity : ComponentActivity() {
    private val receptorWifi = ConectividadReceiver()
    private val mensajeEnlace = mutableStateOf("")

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        procesarEnlace(intent)
        setContent {
            PizzeriaAppTheme {
                PizzeriaPrincipal(
                    onAbrirPedidos = { startActivity(Intent(this, PedidosActivity::class.java)) },
                    onAbrirRepartidores = { startActivity(Intent(this, RepartidoresActivity::class.java)) },
                    mensajeEnlace = mensajeEnlace.value
                )
            }
        }
    }

    override fun onStart() {
        super.onStart()
        registerReceiver(receptorWifi, IntentFilter(WifiManager.NETWORK_STATE_CHANGED_ACTION))
    }
    override fun onStop() {
        unregisterReceiver(receptorWifi)
        super.onStop()
    }
    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        procesarEnlace(intent)
    }
    private fun procesarEnlace(intent: Intent?) {
        if (intent?.action == Intent.ACTION_VIEW && intent.data?.scheme == "pizzeriaapp") {
            val id = intent.data?.getQueryParameter("pedido")?.toIntOrNull()
            mensajeEnlace.value = if (id != null && id > 0) {
                "Enlace recibido para pedido #$id. Abre Pedidos para verificar su estado."
            } else "Enlace de PizzeriaApp recibido."
        }
    }
}
