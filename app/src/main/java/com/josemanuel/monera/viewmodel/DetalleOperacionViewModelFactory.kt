package com.josemanuel.monera.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.josemanuel.monera.data.OperacionRepository

/*
 * Igual que OperacionViewModelFactory, pero para el ViewModel de detalle.
 * Hace falta porque Android solo sabe crear ViewModels SIN parámetros, y este necesita el repositorio.
 */
class DetalleOperacionViewModelFactory(private val repositorio: OperacionRepository) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        // Si Android nos pide un DetalleOperacionViewModel, lo creamos pasándole el repositorio
        if (modelClass.isAssignableFrom(DetalleOperacionViewModel::class.java)) {
            return DetalleOperacionViewModel(repositorio) as T
        }
        throw IllegalArgumentException("Clase ViewModel no reconocida por la fábrica.")
    }
}
