package com.example.seruido.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(entities = [Registro::class], version = 1, exportSchema = false)
abstract class SeruidoDatabase : RoomDatabase() {

    abstract fun registroDao(): RegistroDao

    companion object {
        @Volatile
        private var instancia: SeruidoDatabase? = null

        fun obtener(context: Context): SeruidoDatabase =
            instancia ?: synchronized(this) {
                instancia ?: Room.databaseBuilder(
                    context.applicationContext,
                    SeruidoDatabase::class.java,
                    "seruido.db"
                ).build().also { instancia = it }
            }
    }
}
