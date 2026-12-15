package com.example.pizzeriaapp.ui.pantallas

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.pizzeriaapp.modelo.Pedido
import com.example.pizzeriaapp.utilidades.formatoCLP

@Composable
fun PedidosPantalla(
    pedidos: List<Pedido>, cargando: Boolean, mensaje: String,
    onRegistrar: (String) -> Unit, onAvanzar: (Int) -> Unit,
    onCancelar: (Int) -> Unit, onCompartir: (Pedido) -> Unit
) {
    var cantidad by rememberSaveable { mutableStateOf("1") }
    val cantidadValida = cantidad.toIntOrNull() in 1..100
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text("Gestión de pedidos", style = MaterialTheme.typography.headlineSmall)
        }
        item {
            OutlinedTextField(value = cantidad,
                onValueChange = { cantidad = it.filter(Char::isDigit).take(3) },
                label = { Text("Cantidad de pizzas (1 a 100)") },
                isError = cantidad.isNotEmpty() && !cantidadValida,
                supportingText = { Text("Rango permitido: 1 a 100 pizzas") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth(), singleLine = true)
        }
        item {
            Button(onClick = { onRegistrar(cantidad) }, enabled = !cargando && cantidadValida,
                modifier = Modifier.fillMaxWidth()) { Text("Confirmar pedido") }
        }
        if (mensaje.isNotBlank()) item { Text(mensaje, color = MaterialTheme.colorScheme.primary) }
        item {
            HorizontalDivider()
            Text("Listado dinámico de pedidos", style = MaterialTheme.typography.titleLarge,
                modifier = Modifier.padding(vertical = 10.dp))
        }
        items(pedidos.reversed(), key = { it.id }) { pedido ->
            ElevatedCard(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Pedido #${pedido.id} · ${pedido.clienteNombre}",
                        style = MaterialTheme.typography.titleMedium)
                    Text("${pedido.producto.nombre} · ${pedido.cantidad} pizza(s) · ${formatoCLP(pedido.calcularTotal())}")
                    Text("Estado: ${pedido.estado}", color = MaterialTheme.colorScheme.primary)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.fillMaxWidth()) {
                        if (pedido.estado == "Pendiente" || pedido.estado == "En camino") {
                            Button(onClick = { onAvanzar(pedido.id) }, enabled = !cargando) {
                                Text(if (pedido.estado == "Pendiente") "Enviar" else "Entregar")
                            }
                        }
                        if (pedido.estado == "Pendiente") {
                            OutlinedButton(onClick = { onCancelar(pedido.id) }, enabled = !cargando) {
                                Text("Cancelar")
                            }
                        }
                    }
                    TextButton(onClick = { onCompartir(pedido) }) { Text("Compartir pedido") }
                }
            }
        }
    }
}
