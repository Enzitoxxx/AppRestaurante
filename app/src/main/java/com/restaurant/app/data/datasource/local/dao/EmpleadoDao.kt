package com.restaurant.app.data.datasource.local.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import com.restaurant.app.data.datasource.local.entity.EmpleadoEntity
import kotlinx.coroutines.flow.Flow

/*
 * DAO (Data Access Object) PARA LA TABLA DE EMPLEADOS (Capa data/datasource/local/dao).
 *
 * IMPORTANTE CONFLICT STRATEGY:
 * NO se utiliza OnConflictStrategy.REPLACE en las escrituras de empleados.
 * En SQLite, REPLACE ejecuta internamente un DELETE de la fila vieja antes de insertar la nueva fila.
 * Si se usara REPLACE, ese borrado implícito dispararía la restricción ON DELETE SET_NULL de la clave
 * foránea de las mesas asociadas a este empleado, provocando que las mesas asignadas queden en NULL cada
 * vez que se editen sus datos.
 * En su lugar, se utiliza `@Upsert` (o UPDATE), que actualiza la fila existente directamente sin borrarla.
 */
@Dao
interface EmpleadoDao {

    @Query("SELECT * FROM empleados ORDER BY nombre ASC")
    fun observarTodos(): Flow<List<EmpleadoEntity>>

    @Query("SELECT * FROM empleados WHERE id = :id LIMIT 1")
    suspend fun obtenerPorId(id: String): EmpleadoEntity?

    @Upsert
    suspend fun guardar(empleado: EmpleadoEntity)

    @Query("DELETE FROM empleados WHERE id = :id")
    suspend fun eliminar(id: String)
}
