package com.example.seruido.data

import kotlinx.coroutines.flow.Flow

/** Punto único de acceso a los registros guardados en el dispositivo. */
class RegistroRepository(private val dao: RegistroDao) {

    val registros: Flow<List<Registro>> = dao.observarTodos()

    suspend fun guardar(registro: Registro) {
        dao.insertar(registro)
    }

    suspend fun eliminar(id: Long) {
        dao.eliminarPorId(id)
    }
}
