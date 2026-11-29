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
    //Un StateFlow en un Flow que siempre guarda el último valor y lo refleja en la pantalla
    val listaOperaciones: StateFlow<List<OperacionEntity>> = repositorio.todasLasOperaciones //Coge el flow que expone el repositorio:
        .stateIn( //Lo convierte de Flow a StateFlow
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            //Escucha a Room solo mientras la pantalla está visible. Da 5 segundos de margen para que al girar la pantalla no se reinicie la conexión.
            initialValue = emptyList()
            //Un StateFlow siempre debe tener un valor al iniciarse, por lo tanto, comienza con una lista vacía, y esto no es un impedimento, ya que en milisegundos recibirá la lista real de Room.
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
            //Una vez contiene su implementación
            // y los datos, llamará a la función de insertar del repositorio
            repositorio.insertar(nuevaOperacion)
        }
    }

    //Similar a la función de insertar, lo que esta tiene que recibir como parámetro su id, este va a ser el que lo diferencie del resto de operaciones
    fun actualizarOperacion(id: Int, nombreCriptomoneda: String, importeEuros: Double, precioUnidad: Double, fecha: Long, esVenta: Boolean) {
        viewModelScope.launch {
            //Recalcula el total de unidades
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

    //Esta función recibe el ID de la operación que queremos abrir, devuelve un Flow de la operación, el signo "?" indica que puede ser null.
    fun abrirDetalle(id: Int): Flow<OperacionEntity?> {
        return repositorio.abrirDetalle(id) //Le pide al repositorio la operación "abrirDetalle(id), el repositorio se la pide al Dao, y este último ejecuta la sentencia SQL
    }
}
