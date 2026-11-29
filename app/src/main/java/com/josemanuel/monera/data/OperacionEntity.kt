package com.josemanuel.monera.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName="operaciones")
data class OperacionEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val nombreCriptomoneda: String,
    val importeEuros: Double,
    val precioUnidad: Double,
    val fecha: Long,
    val esVenta: Boolean,
    val totalUnidades: Double
)
