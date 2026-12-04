package com.josemanuel.monera.data

import kotlinx.coroutines.flow.Flow

class OperacionRepository(private val dao: OperacionDao){
    val todasLasOperaciones: Flow<List<OperacionEntity>> = dao.listarTodas()

    suspend fun insertar(operacion: OperacionEntity) {
        dao.insertar(operacion)
    }

    suspend fun actualizar(operacion: OperacionEntity) {
        dao.actualizar(operacion)
    }

    suspend fun eliminar(operacion: OperacionEntity) {
        dao.eliminar(operacion)
    }

    fun abrirDetalle(id: Int): Flow<OperacionEntity?> {
        return dao.abrirDetalle(id)
    }
}