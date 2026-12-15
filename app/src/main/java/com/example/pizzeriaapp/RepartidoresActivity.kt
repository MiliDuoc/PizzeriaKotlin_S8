package com.example.pizzeriaapp

import android.content.Intent
import android.content.IntentFilter
import android.net.wifi.WifiManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.pizzeriaapp.android.ConectividadReceiver
import com.example.pizzeriaapp.android.EstadoAndroid
import com.example.pizzeriaapp.android.PedidosContentProvider
import com.example.pizzeriaapp.ui.pantallas.RepartidoresPantalla
import com.example.pizzeriaapp.ui.theme.PizzeriaAppTheme
import com.example.pizzeriaapp.viewmodel.ConsultaViewModel

/** Activity secundaria con diagnóstico de BroadcastReceiver y ContentProvider. */
@OptIn(ExperimentalMaterial3Api::class)
class RepartidoresActivity : ComponentActivity() {
    private val receptorWifi = ConectividadReceiver()

    override fun onStart() {
        super.onStart()
        registerReceiver(receptorWifi, IntentFilter(WifiManager.NETWORK_STATE_CHANGED_ACTION))
    }
    override fun onStop() {
        unregisterReceiver(receptorWifi)
        super.onStop()
    }
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            val vm: ConsultaViewModel = viewModel(factory = ConsultaViewModel.Factory)
            val pedidos by vm.pedidos.collectAsState()
            val ultimoEvento by EstadoAndroid.ultimoEvento.collectAsState()
            var mensajeProvider by remember { mutableStateOf("Provider sin consultar.") }
            PizzeriaAppTheme {
                Scaffold(topBar = {
                    TopAppBar(title = { Text("Repartidores · Semana 8") }, navigationIcon = {
                        IconButton(onClick = { finish() }) {
                            Icon(Icons.Filled.ArrowBack, contentDescription = "Volver")
                        }
                    })
                }) { padding ->
                    Box(Modifier.padding(padding)) {
                        RepartidoresPantalla(
                            pedidos = pedidos,
                            evento = ultimoEvento,
                            provider = mensajeProvider,
                            onDiagnosticarWifi = {
                                // Envío explícito al receptor propio; no se presenta como broadcast del sistema.
                                sendBroadcast(Intent(this@RepartidoresActivity, ConectividadReceiver::class.java)
                                    .setAction(ConectividadReceiver.ACTION_SINCRONIZAR))
                            },
                            onConsultarProvider = {
                                mensajeProvider = runCatching {
                                    contentResolver.query(PedidosContentProvider.URI_PEDIDOS, null, null, null, null)?.use {
                                        "Content Provider funcionando: ${it.count} pedidos disponibles."
                                    } ?: "El Provider no devolvió información."
                                }.getOrElse { "Error del Provider: ${it.message}" }
                            }
                        )
                    }
                }
            }
        }
    }
}
