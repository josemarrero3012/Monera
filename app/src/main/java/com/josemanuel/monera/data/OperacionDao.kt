package com.josemanuel.monera.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

//El Dao es el objeto de acceso a datos donde declaro las operaciones sin escribir la implementación

@Dao
interface OperacionDao {
    //En las operacion de listar objetos, debe retornar un flow, con esto consigo que Room notifique cualquier cambio en la tabla
    @Query("select * from operaciones order by fecha desc")
    fun listarTodas(): Flow<List<OperacionEntity>>

    @Insert
    suspend fun insertar(operacion: OperacionEntity)

    @Update
    suspend fun actualizar(operacion: OperacionEntity)

    @Delete
    suspend fun eliminar(operacion: OperacionEntity)
}