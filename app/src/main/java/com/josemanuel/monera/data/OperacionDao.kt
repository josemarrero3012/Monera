package com.josemanuel.monera.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

//El Dao es el objeto de acceso a datos donde declaro las operaciones sin escribir la implementación

@Dao //Le indica al compilador que analice esta interfaz para generar la implementación SQL en segundo plano
interface OperacionDao {
    //En las operacion de listar objetos, debe retornar un flow, con esto consigo que Room notifique cualquier cambio en la tabla
    @Query("select * from operaciones order by fecha desc")
    fun listarTodas(): Flow<List<OperacionEntity>>

    //En la guía de apoyo del campus escribe en el insert "(onConflict = OnConflictStrategy.REPLACE)". Le pregunto a la IA y aprendo que sirve para que en caso de insertar un objeto con el mismo id este se reemplaza.
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertar(operacion: OperacionEntity)

    @Update
    suspend fun actualizar(operacion: OperacionEntity)

    @Delete
    suspend fun eliminar(operacion: OperacionEntity)
}