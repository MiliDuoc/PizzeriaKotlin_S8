package com.example.pizzeriaapp.ui.pantallas

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.pizzeriaapp.modelo.Pedido
import com.example.pizzeriaapp.ui.componentes.ContenedorSeccion

@Composable
fun RepartidoresPantalla(
    pedidos: List<Pedido>, evento: String, provider: String,
    onDiagnosticarWifi: () -> Unit, onConsultarProvider: () -> Unit
) {
    ContenedorSeccion {
        Text("Seguimiento de repartidores", style = MaterialTheme.typography.headlineSmall)
        Text("La notificación de pedido se activa al presionar Enviar/Entregar en Pedidos.")
        val enCamino = pedidos.filter { it.estado == "En camino" }
        if (enCamino.isEmpty()) {
            Text("No hay pedidos en camino.")
        } else {
            enCamino.forEach { pedido ->
                ElevatedCard(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(12.dp)) {
                        Text("Pedido #${pedido.id} · ${pedido.clienteNombre}",
                            style = MaterialTheme.typography.titleMedium)
                        Text("En camino · ${pedido.cantidad} pizza(s)")
                    }
                }
            }
        }
        HorizontalDivider()
        Text("Broadcast Receiver", style = MaterialTheme.typography.titleLarge)
        Text(evento)
        OutlinedButton(onClick = onDiagnosticarWifi, modifier = Modifier.fillMaxWidth()) {
            Text("Comprobar conexión con Broadcast")
        }
        Text("Los cambios reales de Wi-Fi se escuchan mediante un IntentFilter del sistema.")
        HorizontalDivider()
        Text("Content Provider", style = MaterialTheme.typography.titleLarge)
        Text(provider)
        Button(onClick = onConsultarProvider, modifier = Modifier.fillMaxWidth()) {
            Text("Consultar pedidos vía ContentResolver")
        }
        Text("Provider de solo lectura, con permiso declarado en AndroidManifest.xml.")
    }
}
