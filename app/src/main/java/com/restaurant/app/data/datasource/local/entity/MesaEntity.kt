package com.restaurant.app.data.datasource.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.restaurant.app.domain.model.EstadoMesa
import com.restaurant.app.domain.model.Mesa

/*
 * ENTIDAD DE ROOM PARA MESAS (Capa data/datasource/local/entity).
 *
 * CLAVE FORÁNEA E ÍNDICE:
 * - `foreignKeys`: Define la clave foránea entre la columna `empleadoAsignadoId` de la tabla `mesas`
 *   y la columna `id` de la tabla `empleados`.
 * - `onDelete = ForeignKey.SET_NULL`: Garantiza la integridad referencial. Si un empleado es eliminado de SQLite,
 *   sus mesas asociadas automáticamente pasan a tener `empleadoAsignadoId = NULL`, quedando liberadas sin borrar la mesa.
 * - `indices = [Index("empleadoAsignadoId")]`: Room requiere un índice explícito sobre la columna foránea
 *   para optimizar las consultas internas de verificación de restricciones y búsquedas por empleado.
 */
@Entity(
    tableName = "mesas",
    foreignKeys = [
        ForeignKey(
            entity = EmpleadoEntity::class,
            parentColumns = ["id"],
            childColumns = ["empleadoAsignadoId"],
            onDelete = ForeignKey.SET_NULL
        )
    ],
    indices = [Index("empleadoAsignadoId")]
)
data class MesaEntity(
    @PrimaryKey
    val id: String,
    val numero: Int,
    val zona: String,
    val capacidadPersonas: Int,
    val estado: String,
    val empleadoAsignadoId: String? = null,
    val consumoTotal: Double? = null,
    val detalleEstado: String? = null
) {
    /**
     * Convierte la entidad de base de datos en el modelo de dominio `Mesa`.
     */
    fun toDomain(): Mesa {
        return Mesa(
            id = id,
            numero = numero,
            zona = zona,
            capacidadPersonas = capacidadPersonas,
            estado = try {
                EstadoMesa.valueOf(estado)
            } catch (_: Exception) {
                EstadoMesa.LIBRE
            },
            empleadoAsignadoId = empleadoAsignadoId,
            consumoTotal = consumoTotal,
            detalleEstado = detalleEstado
        )
    }

    companion object {
        /**
         * Convierte un objeto de dominio `Mesa` en una entidad de Room `MesaEntity`.
         */
        fun fromDomain(mesa: Mesa): MesaEntity {
            return MesaEntity(
                id = mesa.id,
                numero = mesa.numero,
                zona = mesa.zona,
                capacidadPersonas = mesa.capacidadPersonas,
                estado = mesa.estado.name,
                empleadoAsignadoId = mesa.empleadoAsignadoId,
                consumoTotal = mesa.consumoTotal,
                detalleEstado = mesa.detalleEstado
            )
        }
    }
}
