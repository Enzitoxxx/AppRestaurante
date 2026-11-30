package com.restaurant.app.data.datasource.local.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import com.restaurant.app.data.datasource.local.entity.MesaEntity
import kotlinx.coroutines.flow.Flow

/*
 * DAO (Data Access Object) PARA LA TABLA DE MESAS (Capa data/datasource/local/dao).
 *
 * Ofrece operaciones SQL para consultar, guardar y modificar las asignaciones de mesas a camareros.
 */
@Dao
interface MesaDao {

    @Query("SELECT * FROM mesas ORDER BY numero ASC")
    fun observarTodos(): Flow<List<MesaEntity>>

    @Query("SELECT * FROM mesas WHERE id = :id LIMIT 1")
    suspend fun obtenerPorId(id: String): MesaEntity?

    @Upsert
    suspend fun guardar(mesa: MesaEntity)

    @Query("DELETE FROM mesas WHERE id = :id")
    suspend fun eliminar(id: String)

    /**
     * Sentencia SQL atómica para asignar exactamente una lista de mesas a un empleado:
     * - Las mesas en `idsMesas` se asignan al `empleadoId`.
     * - Las mesas que antes pertenecían al empleado y ya no están en `idsMesas` pasan a NULL.
     */
    @Query("""
        UPDATE mesas 
        SET empleadoAsignadoId = CASE WHEN id IN (:idsMesas) THEN :empleadoId ELSE NULL END 
        WHERE id IN (:idsMesas) OR empleadoAsignadoId = :empleadoId
    """)
    suspend fun asignarMesas(empleadoId: String, idsMesas: Collection<String>)

    /**
     * Libera todas las mesas asignadas al empleado (deja su `empleadoAsignadoId` en NULL).
     */
    @Query("UPDATE mesas SET empleadoAsignadoId = NULL WHERE empleadoAsignadoId = :empleadoId")
    suspend fun liberarMesas(empleadoId: String)

    /**
     * Libera las mesas asignadas a un empleado que no pertenecen a la zona indicada.
     */
    @Query("UPDATE mesas SET empleadoAsignadoId = NULL WHERE empleadoAsignadoId = :empleadoId AND LOWER(zona) != LOWER(:zona)")
    suspend fun liberarMesasFueraDeZona(empleadoId: String, zona: String)
}
