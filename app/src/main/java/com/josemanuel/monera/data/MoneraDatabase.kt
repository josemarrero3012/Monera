package com.josemanuel.monera.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

//Registar el array de entidades pertenecientes a la base de datos y deshabilita la exportación del esquema en formato JSON
@Database(entities = [OperacionEntity::class], version = 1, exportSchema = false)
abstract class MoneraDatabase : RoomDatabase() {

    //Toda clase abstracta debe tener su método abstracto que es peliculaDao(). Se va a encargar de exponer el objeto de acceso a datos al resto de capas
    abstract fun operacionDao(): OperacionDao

    companion object {
        @Volatile //Hace que todos los hilos vean siempre el valor real y actualizado de INSTANCE, para que ningún hilo crea que siga siendo null la base de datos y creen una segunda base de datos

        //Con este bloque la primera vez se crea la base de datos y se guarda. Las siguientes veces se devuelve la que ya existe y se garantiza con @Volatile y "synchronized(this)" que haya una sola base de datos aunque varios hilos la pidan a la vez.
        private var INSTANCE: MoneraDatabase? = null

        fun getDatabase(context: Context): MoneraDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder( /*Le pide a Room que construya la base de datos con 3 datos:
                - El contexto de la aplicación, no de una sola pantalla
                - La clase a construir, mi clase "MoneraDatabase"
                - El nombre del archivo de la base de datos que se guardará en el móvil
                */
                    context.applicationContext,
                    MoneraDatabase::class.java,
                    "monera_room.db"
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }
}