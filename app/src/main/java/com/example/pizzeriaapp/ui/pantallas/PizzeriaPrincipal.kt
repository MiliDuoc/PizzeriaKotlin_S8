package com.example.pizzeriaapp.ui.pantallas

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.pizzeriaapp.ui.navegacion.Pantalla
import com.example.pizzeriaapp.viewmodel.ConsultaViewModel
import com.example.pizzeriaapp.viewmodel.MainViewModel
import com.example.pizzeriaapp.viewmodel.RegistroViewModel

/** Compose y Material 3. Los ViewModels reciben repositorios por constructor. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PizzeriaPrincipal(
    onAbrirPedidos: () -> Unit,
    onAbrirRepartidores: () -> Unit,
    mensajeEnlace: String = "",
    principal: MainViewModel = viewModel(factory = MainViewModel.Factory),
    registro: RegistroViewModel = viewModel(factory = RegistroViewModel.Factory),
    consulta: ConsultaViewModel = viewModel(factory = ConsultaViewModel.Factory)
) {
    val resumen by principal.resumen.collectAsState()
    val mensajeInicio by principal.mensaje.collectAsState()
    val cargandoInicio by principal.cargando.collectAsState()
    val mensajeRegistro by registro.mensaje.collectAsState()
    val cargandoRegistro by registro.cargando.collectAsState()
    val productos by consulta.productos.collectAsState()
    val cargandoProductos by consulta.cargando.collectAsState()
    val mensajeProductos by consulta.mensaje.collectAsState()

    var seccion by rememberSaveable { mutableStateOf(Pantalla.INICIO) }
    var menuAbierto by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { principal.cargarResumen(); consulta.cargarProductos() }
    Scaffold(topBar = {
        TopAppBar(title = { Text("PizzeriaApp · Semana 8") }, navigationIcon = {
            Box {
                IconButton(onClick = { menuAbierto = true }) {
                    Icon(Icons.Filled.Menu, contentDescription = "Abrir menú")
                }
                DropdownMenu(expanded = menuAbierto, onDismissRequest = { menuAbierto = false }) {
                    OpcionMenu(Pantalla.INICIO, Icons.Filled.Home) { seccion = it; menuAbierto = false }
                    OpcionMenu(Pantalla.CLIENTES, Icons.Filled.Person) { seccion = it; menuAbierto = false }
                    OpcionMenu(Pantalla.PRODUCTOS, Icons.AutoMirrored.Filled.List) {
                        seccion = it; menuAbierto = false; consulta.cargarProductos()
                    }
                    OpcionMenu(Pantalla.PEDIDOS, Icons.Filled.ShoppingCart) { menuAbierto = false; onAbrirPedidos() }
                    OpcionMenu(Pantalla.REPARTIDORES, Icons.Filled.LocalShipping) { menuAbierto = false; onAbrirRepartidores() }
                }
            }
        }, actions = {
            IconButton(onClick = principal::cargarResumen) {
                Icon(Icons.Filled.Refresh, contentDescription = "Actualizar resumen")
            }
        })
    }) { padding ->
        Box(Modifier.fillMaxSize().padding(padding)) {
            AnimatedVisibility(seccion == Pantalla.INICIO,
                enter = fadeIn(tween(350)), exit = fadeOut(tween(250))) {
                InicioPantalla(resumen, mensajeInicio, cargandoInicio,
                    principal::cargarResumen, onAbrirPedidos, onAbrirRepartidores, mensajeEnlace)
            }
            AnimatedVisibility(seccion == Pantalla.CLIENTES,
                enter = fadeIn(tween(350)), exit = fadeOut(tween(250))) {
                ClientesPantalla(cargandoRegistro, mensajeRegistro, registro::registrarCliente)
            }
            AnimatedVisibility(seccion == Pantalla.PRODUCTOS,
                enter = fadeIn(tween(350)), exit = fadeOut(tween(250))) {
                ProductosPantalla(productos, cargandoProductos, mensajeProductos)
            }
        }
    }
}

@Composable
private fun OpcionMenu(pantalla: Pantalla, icono: ImageVector, alElegir: (Pantalla) -> Unit) {
    DropdownMenuItem(text = { Text(pantalla.titulo) },
        leadingIcon = { Icon(icono, contentDescription = null) },
        onClick = { alElegir(pantalla) })
}
