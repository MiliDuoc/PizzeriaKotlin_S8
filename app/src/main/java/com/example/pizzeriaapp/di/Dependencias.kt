package com.example.pizzeriaapp.di

import com.example.pizzeriaapp.datos.PizzeriaRepositorio
import com.example.pizzeriaapp.datos.RepositorioPizzeria

/** Única instancia compartida entre los ViewModels para mantener datos sincronizados. */
object Dependencias {
    val repositorio: RepositorioPizzeria by lazy { PizzeriaRepositorio() }
}
