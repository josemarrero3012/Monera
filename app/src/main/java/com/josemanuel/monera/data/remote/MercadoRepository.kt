package com.josemanuel.monera.data.remote

class MercadoRepository(private val apiService: CoinGeckoApiService) {

    suspend fun obtenerMonedas(): List<MonedaMercado> {
        return apiService.obtenerMonedas().map { it.toDomain() }
    }
}