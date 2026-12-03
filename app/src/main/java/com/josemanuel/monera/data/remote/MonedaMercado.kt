package com.josemanuel.monera.data.remote

data class MonedaMercado (
    val id: String,
    val simbolo: String,
    val nombre: String,
    val imagen: String,
    val precioActual: Double,
    val porcentajeCambio24h: Double
)
