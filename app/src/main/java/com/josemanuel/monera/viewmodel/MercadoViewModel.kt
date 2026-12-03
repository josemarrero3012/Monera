package com.josemanuel.monera.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.josemanuel.monera.data.remote.MercadoRepository
import com.josemanuel.monera.data.remote.MonedaMercado
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import retrofit2.HttpException
import java.io.IOException

sealed interface MercadoUiState {
    object Cargando : MercadoUiState
    data class Exito(val monedas: List<MonedaMercado>) : MercadoUiState
    data class Error(val mensaje: String) : MercadoUiState
}

class MercadoViewModel(private val repositorio: MercadoRepository) : ViewModel() {

    private val _uiState = MutableStateFlow<MercadoUiState>(MercadoUiState.Cargando)
    val uiState: StateFlow<MercadoUiState> = _uiState.asStateFlow()

    init {
        cargarMonedas()
    }

    fun cargarMonedas() {
        viewModelScope.launch {
            _uiState.value = MercadoUiState.Cargando
            try {
                val monedas = repositorio.obtenerMonedas()
                _uiState.value = MercadoUiState.Exito(monedas)
            } catch (e: IOException) {
                _uiState.value = MercadoUiState.Error("Sin conexión a Internet")
            } catch (e: HttpException) {
                _uiState.value = MercadoUiState.Error("Error HTTP (${e.code()})")
            }
        }
    }
}