package com.josemanuel.monera.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.josemanuel.monera.data.remote.MercadoRepository

class MercadoViewModelFactory(private val repositorio: MercadoRepository) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(MercadoViewModel::class.java)) {
            return MercadoViewModel(repositorio) as T
        }
        throw IllegalArgumentException("Clase ViewModel no reconocida por la fábrica.")
    }
}