package com.example.pizzeriaapp.datos

import com.example.pizzeriaapp.modelo.Pedido
import com.example.pizzeriaapp.modelo.Producto
import kotlinx.coroutines.flow.StateFlow

/** Inversión de dependencias (DIP): los ViewModels solo conocen este contrato. */
interface RepositorioPizzeria {
    val resumen: StateFlow<ResumenPizzeria>
    val productos: StateFlow<List<Producto>>
    val pedidos: StateFlow<List<Pedido>>
    fun registrarCliente(nombre: String, telefono: String)
    fun registrarPedido(cantidad: Int)
    fun avanzarPedido(id: Int): Pedido
    fun cancelarPedido(id: Int): Pedido
    fun consultarPedidos(): List<Pedido>
}
