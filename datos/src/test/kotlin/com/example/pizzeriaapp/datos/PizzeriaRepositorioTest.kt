package com.example.pizzeriaapp.datos

import org.junit.Assert.*
import org.junit.Test

/** Pruebas ejecutables con :datos:test (sin emulador). */
class PizzeriaRepositorioTest {
    @Test fun `cliente actualiza StateFlow y nombre`() {
        val repo = PizzeriaRepositorio(inicializarDemo = false)
        repo.registrarCliente("Pedro Soto", "987654321")
        assertEquals(1, repo.resumen.value.totalClientes)
        assertEquals("Pedro Soto", repo.resumen.value.ultimoCliente)
    }

    @Test fun `flujo de pedido pendiente a en camino y entregado`() {
        val repo = PizzeriaRepositorio(false)
        repo.registrarCliente("Pedro Soto", "987654321")
        repo.registrarPedido(2)
        assertEquals("Pendiente", repo.pedidos.value.single().estado)
        assertEquals("En camino", repo.avanzarPedido(1).estado)
        assertEquals("Entregado", repo.avanzarPedido(1).estado)
        assertEquals(1, repo.resumen.value.totalPedidos)
    }

    @Test fun `cancelacion valida y no permite cancelar entregados`() {
        val repo = PizzeriaRepositorio(false)
        repo.registrarCliente("Pedro Soto", "987654321")
        repo.registrarPedido(1)
        assertEquals("Cancelado", repo.cancelarPedido(1).estado)
        assertThrows(IllegalArgumentException::class.java) { repo.avanzarPedido(1) }
    }

    @Test fun `validaciones no modifican contadores`() {
        val repo = PizzeriaRepositorio(false)
        assertThrows(IllegalArgumentException::class.java) { repo.registrarPedido(2) }
        assertThrows(IllegalArgumentException::class.java) { repo.registrarCliente("P", "123") }
        repo.registrarCliente("Pedro", "987654321")
        assertThrows(IllegalArgumentException::class.java) { repo.registrarPedido(101) }
        assertEquals(0, repo.resumen.value.totalPedidos)
        assertEquals(1, repo.resumen.value.totalClientes)
    }

    @Test fun `subtotal descuento IVA y copia inmutable`() {
        val repo = PizzeriaRepositorio(false)
        repo.registrarCliente("Pedro", "987654321")
        repo.registrarPedido(4)
        val original = repo.pedidos.value.single()
        assertEquals(48000.0, original.calcularSubtotal(), 0.01)
        assertEquals(4800.0, original.calcularDescuento(), 0.01)
        assertEquals(51408.0, original.calcularTotal(), 0.01)
        repo.avanzarPedido(1)
        assertEquals("Pendiente", original.estado)
        assertEquals("En camino", repo.pedidos.value.single().estado)
    }
}
