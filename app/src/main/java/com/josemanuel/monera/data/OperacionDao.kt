package com.josemanuel.monera.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface OperacionDao {
    @Query("select * from operaciones order by fecha desc")
    fun listarTodas(): Flow<List<OperacionEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertar(operacion: OperacionEntity)

    @Update
    suspend fun actualizar(operacion: OperacionEntity)

    @Delete
    suspend fun eliminar(operacion: OperacionEntity)

    @Query("select * from operaciones where id = :id")
    fun abrirDetalle(id: Int): Flow<OperacionEntity?>
}