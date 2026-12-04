package com.josemanuel.monera.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(entities = [OperacionEntity::class], version = 1, exportSchema = false)
abstract class MoneraDatabase : RoomDatabase() {

    abstract fun operacionDao(): OperacionDao

    companion object {
        @Volatile

        private var INSTANCE: MoneraDatabase? = null

        fun getDatabase(context: Context): MoneraDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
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