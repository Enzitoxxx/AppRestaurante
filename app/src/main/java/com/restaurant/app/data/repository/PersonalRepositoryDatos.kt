package com.restaurant.app.data.repository

import com.restaurant.app.data.datasource.local.dao.EmpleadoDao
import com.restaurant.app.data.datasource.local.entity.EmpleadoEntity
import com.restaurant.app.domain.model.Empleado
import com.restaurant.app.domain.repository.PersonalRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/*
 * IMPLEMENTACIÓN CONCRETA DEL REPOSITORIO DE PERSONAL (Capa data/repository).
 *
 * Utiliza `EmpleadoDao` para la persistencia en la base de datos local SQLite de Room.
 */
class PersonalRepositoryDatos(
    private val empleadoDao: EmpleadoDao
) : PersonalRepository {

    override fun observarPersonal(): Flow<List<Empleado>> =
        empleadoDao.observarTodos().map { lista ->
            lista.map { it.toDomain() }
        }

    override suspend fun obtenerEmpleado(id: String): Empleado? =
        empleadoDao.obtenerPorId(id)?.toDomain()

    override suspend fun guardarEmpleado(empleado: Empleado) {
        empleadoDao.guardar(EmpleadoEntity.fromDomain(empleado))
    }

    override suspend fun eliminarEmpleado(id: String) {
        empleadoDao.eliminar(id)
    }
}
