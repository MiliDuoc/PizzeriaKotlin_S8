package com.example.pizzeriaapp.datos

import com.example.pizzeriaapp.modelo.Cliente
import com.example.pizzeriaapp.modelo.Pedido
import com.example.pizzeriaapp.modelo.Producto
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

/** Implementación en memoria. En producción se sustituye por Room/servidor. */
data class ResumenPizzeria(
    val totalClientes: Int,
    val totalPedidos: Int,
    val ultimoCliente: String,
    val pedidosRecientes: List<Pedido>
)

class PizzeriaRepositorio(inicializarDemo: Boolean = true) : RepositorioPizzeria {
    private val clientes = mutableListOf<Cliente>()
    private val listaPedidos = mutableListOf<Pedido>()
    private val catalogo = listOf(
        Producto("Pepperoni", 12000.0, mapOf("Masa" to 1, "Queso" to 2, "Pepperoni" to 3)),
        Producto("Margarita", 10500.0, mapOf("Masa" to 1, "Tomate" to 2, "Queso" to 2))
    )
    private val _productos = MutableStateFlow(catalogo)
    override val productos: StateFlow<List<Producto>> = _productos
    private val _pedidos = MutableStateFlow<List<Pedido>>(emptyList())
    override val pedidos: StateFlow<List<Pedido>> = _pedidos
    private val _resumen = MutableStateFlow(crearResumen())
    override val resumen: StateFlow<ResumenPizzeria> = _resumen

    init {
        if (inicializarDemo) {
            registrarCliente("María González", "999999999")
            registrarPedido(4)
        }
    }

    @Synchronized
    override fun registrarCliente(nombre: String, telefono: String) {
        clientes.add(Cliente(nombre.trim(), telefono.trim()))
        publicarCambios()
    }

    @Synchronized
    override fun registrarPedido(cantidad: Int) {
        require(clientes.isNotEmpty()) { "Primero debes registrar un cliente." }
        val nuevo = Pedido(
            id = (listaPedidos.maxOfOrNull { it.id } ?: 0) + 1,
            producto = catalogo.first(), cantidad = cantidad,
            clienteNombre = clientes.last().nombre
        )
        listaPedidos.add(nuevo)
        publicarCambios()
    }

    @Synchronized
    override fun avanzarPedido(id: Int): Pedido = cambiarPedido(id) { actual ->
        val siguiente = when (actual.estado) {
            "Pendiente" -> "En camino"
            "En camino" -> "Entregado"
            else -> throw IllegalArgumentException("Este pedido ya está finalizado.")
        }
        actual.copy(estado = siguiente)
    }

    @Synchronized
    override fun cancelarPedido(id: Int): Pedido = cambiarPedido(id) { actual ->
        require(actual.estado == "Pendiente") {
            "Solo es posible cancelar pedidos pendientes."
        }
        actual.copy(estado = "Cancelado")
    }

    @Synchronized
    override fun consultarPedidos(): List<Pedido> = listaPedidos.toList()

    private fun cambiarPedido(id: Int, actualizar: (Pedido) -> Pedido): Pedido {
        val indice = listaPedidos.indexOfFirst { it.id == id }
        require(indice >= 0) { "No existe el pedido indicado." }
        val actualizado = actualizar(listaPedidos[indice])
        listaPedidos[indice] = actualizado
        publicarCambios()
        return actualizado
    }

    private fun publicarCambios() {
        _pedidos.value = listaPedidos.toList()
        _resumen.value = crearResumen()
    }

    private fun crearResumen(): ResumenPizzeria = ResumenPizzeria(
        totalClientes = clientes.size,
        totalPedidos = listaPedidos.size,
        ultimoCliente = clientes.lastOrNull()?.nombre ?: "Sin clientes",
        pedidosRecientes = listaPedidos.takeLast(5).reversed()
    )
}
