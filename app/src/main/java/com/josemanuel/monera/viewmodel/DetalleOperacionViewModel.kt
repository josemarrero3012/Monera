package com.josemanuel.monera.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.josemanuel.monera.data.OperacionEntity
import com.josemanuel.monera.data.OperacionRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/*
 * ESTADOS DE LA PANTALLA DE DETALLE (patrón de la Guía de la Actividad 7)
 * Una "sealed interface" es una lista CERRADA de posibilidades: la pantalla solo puede
 * estar en uno de estos 3 estados. Al usarla en un "when", Kotlin obliga a tratar los tres.
 */
sealed interface DetalleUiState {
    object Cargando : DetalleUiState                                   // aún no tenemos la operación
    data class Exito(val operacion: OperacionEntity) : DetalleUiState  // ya la tenemos: la guardamos dentro
    data class Error(val mensaje: String) : DetalleUiState             // no existe (p. ej. se borró)
}

/*
 * ViewModel propio de la pantalla de detalle. Recibe el repositorio (igual que OperacionViewModel)
 * y por eso necesita su propia Factory (DetalleOperacionViewModelFactory).
 */
class DetalleOperacionViewModel(private val repositorio: OperacionRepository) : ViewModel() {

    // _uiState es PRIVADO y mutable: solo el ViewModel puede cambiar el estado.
    // Empieza en "Cargando" porque al entrar en la pantalla todavía no hemos leído Room.
    private val _uiState = MutableStateFlow<DetalleUiState>(DetalleUiState.Cargando)

    // uiState es la versión PÚBLICA de solo lectura que observa la pantalla.
    // Así la pantalla puede leer el estado pero nunca modificarlo (flujo unidireccional).
    val uiState: StateFlow<DetalleUiState> = _uiState.asStateFlow()

    // Pide a Room la operación con ese id y va actualizando el estado.
    fun cargarDetalle(operacionId: Int) {
        viewModelScope.launch { // corrutina ligada a la vida del ViewModel
            _uiState.value = DetalleUiState.Cargando

            // DIFERENCIA CON LA GUÍA: la guía usa una "suspend fun obtenerPorId" con
            // withContext(Dispatchers.IO). Aquí reutilizo "abrirDetalle", que ya devolvía un Flow.
            // Room ejecuta las consultas Flow en segundo plano por sí solo, y además cada vez
            // que la fila cambie (al editarla) Room vuelve a emitir y la pantalla se actualiza sola.
            // collect { } se queda "escuchando" y ejecuta el bloque con cada valor nuevo.
            repositorio.abrirDetalle(operacionId).collect { operacion ->
                _uiState.value = if (operacion != null) {
                    DetalleUiState.Exito(operacion)
                } else {
                    DetalleUiState.Error("Operación no encontrada")
                }
            }
        }
    }

    // Borra la operación. Es una suspend fun del repositorio, por eso va dentro de launch.
    fun eliminar(operacion: OperacionEntity) {
        viewModelScope.launch { repositorio.eliminar(operacion) }
    }
}
