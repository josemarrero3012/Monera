package com.josemanuel.monera.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.josemanuel.monera.data.OperacionEntity
import com.josemanuel.monera.data.OperacionRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class OperacionViewModel(private val repositorio: OperacionRepository) : ViewModel() {
    val listaOperaciones: StateFlow<List<OperacionEntity>> = repositorio.todasLasOperaciones
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    fun insertarOperacion(nombreCriptomoneda: String, importeEuros: Double, precioUnidad: Double, fecha: Long, esVenta: Boolean) {
        viewModelScope.launch {
            val calculoTotalUnidades = importeEuros / precioUnidad
            val nuevaOperacion = OperacionEntity(
                nombreCriptomoneda = nombreCriptomoneda,
                importeEuros = importeEuros,
                precioUnidad = precioUnidad,
                fecha = fecha,
                esVenta = esVenta,
                totalUnidades = calculoTotalUnidades
            )
            repositorio.insertar(nuevaOperacion)
        }
    }

    fun actualizarOperacion(id: Int, nombreCriptomoneda: String, importeEuros: Double, precioUnidad: Double, fecha: Long, esVenta: Boolean) {
        viewModelScope.launch {
            val calculoTotalUnidades = importeEuros / precioUnidad
            val operacionEditada = OperacionEntity(
                id = id,
                nombreCriptomoneda = nombreCriptomoneda,
                importeEuros = importeEuros,
                precioUnidad = precioUnidad,
                fecha = fecha,
                esVenta = esVenta,
                totalUnidades = calculoTotalUnidades
            )
            repositorio.actualizar(operacionEditada)
        }
    }

    fun eliminarOperacion(operacion: OperacionEntity) {
        viewModelScope.launch {
            repositorio.eliminar(operacion)
        }
    }

    fun abrirDetalle(id: Int): Flow<OperacionEntity?> {
        return repositorio.abrirDetalle(id)
    }
}
