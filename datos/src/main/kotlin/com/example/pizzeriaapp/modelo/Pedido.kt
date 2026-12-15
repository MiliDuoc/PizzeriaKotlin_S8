package com.example.pizzeriaapp.modelo

/** El pedido es un valor inmutable: los cambios generan copias y se publican por StateFlow. */
data class Pedido(
    val id: Int,
    val producto: Producto,
    val cantidad: Int,
    val clienteNombre: String = "",
    val estado: String = "Pendiente"
) {
    init {
        require(id > 0) { "El identificador debe ser positivo." }
        require(cantidad in 1..100) { "La cantidad debe estar entre 1 y 100." }
    }
    fun calcularSubtotal(): Double = producto.precio * cantidad
    fun calcularDescuento(): Double = if (cantidad > 3) calcularSubtotal() * 0.10 else 0.0
    fun calcularTotal(): Double = (calcularSubtotal() - calcularDescuento()) * 1.19
    fun mostrarResumen(): String = """
        Pedido N° $id
        Cliente: ${clienteNombre.ifBlank { "Sin asignar" }}
        Pizza: ${producto.nombre}
        Cantidad: $cantidad
        Subtotal: ${calcularSubtotal().toInt()}
        Descuento: ${calcularDescuento().toInt()}
        Total IVA incluido: ${calcularTotal().toInt()}
        Estado: $estado
    """.trimIndent()
}
