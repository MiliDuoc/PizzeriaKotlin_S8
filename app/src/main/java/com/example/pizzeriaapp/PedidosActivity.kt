package com.example.pizzeriaapp

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.core.content.ContextCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.pizzeriaapp.android.ServicioNotificacionPedido
import com.example.pizzeriaapp.modelo.Pedido
import com.example.pizzeriaapp.ui.pantallas.PedidosPantalla
import com.example.pizzeriaapp.ui.theme.PizzeriaAppTheme
import com.example.pizzeriaapp.viewmodel.RegistroViewModel

/** Activity secundaria: Intent explícito desde Inicio y un Intent implícito para compartir. */
@OptIn(ExperimentalMaterial3Api::class)
class PedidosActivity : ComponentActivity() {
    private val solicitarPermiso = registerForActivityResult(ActivityResultContracts.RequestPermission()) { }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (Build.VERSION.SDK_INT >= 33 &&
            ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
            solicitarPermiso.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
        setContent {
            val vm: RegistroViewModel = viewModel(factory = RegistroViewModel.Factory)
            val pedidos by vm.pedidos.collectAsState()
            val mensaje by vm.mensaje.collectAsState()
            val cargando by vm.cargando.collectAsState()
            val notificacion by vm.notificacion.collectAsState()

            LaunchedEffect(notificacion) {
                notificacion?.let { pedido ->
                    val intent = Intent(this@PedidosActivity, ServicioNotificacionPedido::class.java)
                        .putExtra(ServicioNotificacionPedido.EXTRA_ID, pedido.id)
                        .putExtra(ServicioNotificacionPedido.EXTRA_ESTADO, pedido.estado)
                    runCatching { ContextCompat.startForegroundService(this@PedidosActivity, intent) }
                    vm.consumirNotificacion()
                }
            }
            PizzeriaAppTheme {
                Scaffold(topBar = {
                    TopAppBar(title = { Text("Pedidos · Semana 8") }, navigationIcon = {
                        IconButton(onClick = { finish() }) {
                            Icon(Icons.Filled.ArrowBack, contentDescription = "Volver")
                        }
                    })
                }) { padding ->
                    Box(Modifier.padding(padding)) {
                        PedidosPantalla(
                            pedidos = pedidos, cargando = cargando, mensaje = mensaje,
                            onRegistrar = vm::registrarPedido,
                            onAvanzar = vm::avanzarPedido,
                            onCancelar = vm::cancelarPedido,
                            onCompartir = ::compartirPedido
                        )
                    }
                }
            }
        }
    }

    private fun compartirPedido(pedido: Pedido) {
        val compartir = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, pedido.mostrarResumen())
        }
        startActivity(Intent.createChooser(compartir, "Compartir pedido con..."))
    }
}
