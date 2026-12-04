package com.josemanuel.monera.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.josemanuel.monera.data.OperacionRepository

class OperacionViewModelFactory(private val repositorio: OperacionRepository) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(OperacionViewModel::class.java)) {
            return OperacionViewModel(repositorio) as T
        }
        throw IllegalArgumentException("Clase ViewModel no reconocida por la fábrica.")
    }
}