package com.josemanuel.monera

import android.app.Application
import com.josemanuel.monera.data.MoneraDatabase
import com.josemanuel.monera.data.OperacionRepository
import com.josemanuel.monera.data.remote.ApiClient
import com.josemanuel.monera.data.remote.MercadoRepository

/*¿Por qué hace falta esta clase?
El ViewModel necesita un repositorio, el repositorio necesita el dao, y este necesita la database. El encargado de hacer esto es "MoneraApplication" que llama a la función creadora de la base de datos "getDatabase()" una única vez, además del repositorio.
 */

class MoneraApplication : Application() { //Con "by lazy" no la cree en el momento de ejecución, sino cuando alguien la pida y reutilizándola siempre.
    val database: MoneraDatabase by lazy { //Llama a la función que crea la base de datos y la guarda
        MoneraDatabase.getDatabase(this)
    }

    val repositorio: OperacionRepository by lazy { //Crea el repositorio
        OperacionRepository(database.operacionDao())
    }

    val mercadoRepositorio: MercadoRepository by lazy {
        MercadoRepository(ApiClient.apiService)
    }
}