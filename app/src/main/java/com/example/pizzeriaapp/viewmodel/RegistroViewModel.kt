package com.example.pizzeriaapp.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.pizzeriaapp.datos.RepositorioPizzeria
import com.example.pizzeriaapp.di.Dependencias
import com.example.pizzeriaapp.modelo.Pedido
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow

/** Sin Android Context: recibe el contrato del repositorio para facilitar pruebas. */
class RegistroViewModel(private val repositorio: RepositorioPizzeria) : ViewModel() {
    val resumen = repositorio.resumen
    val pedidos = repositorio.pedidos
    private val _mensaje = MutableStateFlow("")
    val mensaje: StateFlow<String> = _mensaje
    private val _cargando = MutableStateFlow(false)
    val cargando: StateFlow<Boolean> = _cargando
    private val _operacion = MutableStateFlow("")
    val operacion: StateFlow<String> = _operacion

    /** Una notificación se despacha en la Activity, no desde el ViewModel. */
    private val _notificacion = MutableStateFlow<Pedido?>(null)
    val notificacion: StateFlow<Pedido?> = _notificacion
    fun consumirNotificacion() { _notificacion.value = null }

    fun registrarCliente(nombre: String, telefono: String) = ejecutar {
        repositorio.registrarCliente(nombre, telefono)
        "Cliente registrado correctamente."
    }

    fun registrarPedido(cantidadTexto: String) = ejecutar {
        val cantidad = cantidadTexto.toIntOrNull()
            ?: throw IllegalArgumentException("Ingresa una cantidad numérica válida.")
        repositorio.registrarPedido(cantidad)
        "Pedido registrado correctamente."
    }

    fun avanzarPedido(id: Int) = ejecutar {
        val pedido = repositorio.avanzarPedido(id)
        _notificacion.value = pedido
        "Pedido #$id: ${pedido.estado}."
    }

    fun cancelarPedido(id: Int) = ejecutar {
        val pedido = repositorio.cancelarPedido(id)
        "Pedido #${pedido.id} cancelado."
    }

    private inline fun ejecutar(accion: () -> String) {
        _cargando.value = true
        try {
            _mensaje.value = accion()
        } catch (e: IllegalArgumentException) {
            _mensaje.value = e.message ?: "Datos inválidos."
        } catch (e: Exception) {
            _mensaje.value = "No se pudo completar la operación: ${e.message ?: "error inesperado"}"
        } finally {
            _cargando.value = false
            _operacion.value = ""
        }
    }
    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer { RegistroViewModel(Dependencias.repositorio) }
        }
    }
}
