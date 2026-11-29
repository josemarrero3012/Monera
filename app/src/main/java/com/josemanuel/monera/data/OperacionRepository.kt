package com.josemanuel.monera.data

import kotlinx.coroutines.flow.Flow

//El repositorio será el intermediario entre el ViewModel y el Dao
//El repositorio ha de recibir como parámetro el Dao para poder acceder a sus funciones
class OperacionRepository(private val dao: OperacionDao){
    //Creo una variable que expone el Flow(que es un canal por el que van llegando los datos actualizados a lo largo del tiempo) y así el ViewModel se suscribe una sola vez y recibe la lista actualizada cada vez que cambia la tabla.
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