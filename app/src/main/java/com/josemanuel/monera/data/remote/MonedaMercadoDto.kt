package com.josemanuel.monera.data.remote

data class MonedaMercadoDto (
    val id: String,
    val symbol: String,
    val name: String,
    val image: String,
    val current_price: Double?,
    val price_change_percentage_24h: Double?
)

fun MonedaMercadoDto.toDomain() = MonedaMercado(
    id = id,
    simbolo = symbol.uppercase(),
    nombre = name,
    imagen = image,
    precioActual = current_price ?: 0.0,
    porcentajeCambio24h = price_change_percentage_24h ?: 0.0
)
