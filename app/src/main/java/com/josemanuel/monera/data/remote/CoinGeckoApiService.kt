package com.josemanuel.monera.data.remote

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET

interface CoinGeckoApiService {
    @GET("coins/markets?vs_currency=eur&ids=bitcoin,ethereum,tether,binancecoin,solana,ripple,usd-coin,cardano,dogecoin,tron,polkadot,chainlink,avalanche-2,litecoin,polygon-ecosystem-token,shiba-inu,stellar,monero")
    suspend fun obtenerMonedas(): List<MonedaMercadoDto>
}

object ApiClient {
    private const val BASE_URL = "https://api.coingecko.com/api/v3/"
    val apiService: CoinGeckoApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(CoinGeckoApiService::class.java)
    }
}