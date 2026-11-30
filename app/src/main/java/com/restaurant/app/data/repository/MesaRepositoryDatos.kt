package com.restaurant.app.data.repository

import com.restaurant.app.data.datasource.local.dao.MesaDao
import com.restaurant.app.data.datasource.local.entity.MesaEntity
import com.restaurant.app.domain.model.Mesa
import com.restaurant.app.domain.repository.MesaRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/*
 * IMPLEMENTACIÓN CONCRETA DEL REPOSITORIO DE MESAS (Capa data/repository).
 *
 * Utiliza `MesaDao` para interactuar con SQLite a través de Room.
 */
class MesaRepositoryDatos(
    private val mesaDao: MesaDao
) : MesaRepository {

    override fun observarMesas(): Flow<List<Mesa>> =
        mesaDao.observarTodos().map { lista ->
            lista.map { it.toDomain() }
        }

    override suspend fun obtenerMesa(id: String): Mesa? =
        mesaDao.obtenerPorId(id)?.toDomain()

    override suspend fun guardarMesa(mesa: Mesa) {
        mesaDao.guardar(MesaEntity.fromDomain(mesa))
    }

    override suspend fun eliminarMesa(id: String) {
        mesaDao.eliminar(id)
    }

    override suspend fun asignarMesas(empleadoId: String, idsMesas: Set<String>) {
        mesaDao.asignarMesas(empleadoId, idsMesas)
    }

    override suspend fun liberarMesasFueraDeZona(empleadoId: String, zonaPermitida: String?) {
        if (zonaPermitida == null) {
            mesaDao.liberarMesas(empleadoId)
        } else {
            mesaDao.liberarMesasFueraDeZona(empleadoId, zonaPermitida)
        }
    }
}
