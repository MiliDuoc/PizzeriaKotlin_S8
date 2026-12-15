package com.example.pizzeriaapp.ui.pantallas

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import com.example.pizzeriaapp.ui.componentes.ContenedorSeccion

@Composable
fun ClientesPantalla(cargando: Boolean, mensaje: String, onRegistrar: (String, String) -> Unit) {
    var nombre by rememberSaveable { mutableStateOf("") }
    var telefono by rememberSaveable { mutableStateOf("") }
    val telefonoValido = Regex("\\d{9}").matches(telefono)
    val nombreValido = nombre.trim().length >= 2
    ContenedorSeccion {
        Text("Gestión de clientes", style = MaterialTheme.typography.headlineSmall)
        OutlinedTextField(value = nombre, onValueChange = { nombre = it },
            label = { Text("Nombre del cliente") }, modifier = Modifier.fillMaxWidth(), singleLine = true,
            isError = nombre.isNotEmpty() && !nombreValido)
        OutlinedTextField(value = telefono, onValueChange = { telefono = it.filter(Char::isDigit).take(9) },
            label = { Text("Teléfono (9 dígitos)") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
            modifier = Modifier.fillMaxWidth(), singleLine = true,
            isError = telefono.isNotEmpty() && !telefonoValido,
            supportingText = { Text(if (telefonoValido) "Teléfono válido" else "Debes ingresar 9 dígitos") })
        Button(onClick = { onRegistrar(nombre, telefono) }, enabled = !cargando && nombreValido && telefonoValido) {
            Text("Registrar cliente")
        }
        if (mensaje.isNotBlank()) Text(mensaje, color = MaterialTheme.colorScheme.primary)
    }
}
