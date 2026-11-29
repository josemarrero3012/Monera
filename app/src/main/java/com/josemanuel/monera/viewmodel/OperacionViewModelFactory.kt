package com.josemanuel.monera.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.josemanuel.monera.data.OperacionRepository

/*
¿Por qué se necesita una clase Facotory?
Android solo sabe crear ViewModels sin parámetros. El ViewModel necesita un repositorio para funcionar, y el factory le indica a Android como crearlo pasándole ese repositorio.
Además, la Factory deja que sea Android quien cree el ViewModel, y por eso Android puede guardarlo y reutilizarlo al girar la pantalla, en vez de crear uno nuevo.
 */

//El factory recibe el repositorio como parámetro.
class OperacionViewModelFactory(private val repositorio: OperacionRepository) : ViewModelProvider.Factory { //Cumple el "contrato" de Android para fábricas de ViewModels

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T { //Función que llama Android cuando necesita un ViewModel
        if (modelClass.isAssignableFrom(OperacionViewModel::class.java)) {
            return OperacionViewModel(repositorio) as T
        }
        throw IllegalArgumentException("Clase ViewModel no reconocida por la fábrica.")
    }
}