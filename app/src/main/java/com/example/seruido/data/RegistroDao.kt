package com.example.seruido.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface RegistroDao {

    @Query("SELECT * FROM registros ORDER BY fechaHora DESC")
    fun observarTodos(): Flow<List<Registro>>

    @Insert
    suspend fun insertar(registro: Registro): Long

    @Query("DELETE FROM registros WHERE id = :id")
    suspend fun eliminarPorId(id: Long)
}
