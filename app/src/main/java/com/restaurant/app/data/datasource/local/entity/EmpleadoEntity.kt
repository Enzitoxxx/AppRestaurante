package com.restaurant.app.data.datasource.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.restaurant.app.domain.model.Empleado

/*
 * ENTIDAD DE ROOM PARA EMPLEADOS (Capa data/datasource/local/entity).
 *
 * Representa la tabla 'empleados' en la base de datos SQLite local.
 * NO se agrega un índice único en la columna 'correo' a nivel SQLite porque la validación de unicidad
 * de correo ya es gestionada por el formulario de la interfaz antes de la inserción.
 */
@Entity(tableName = "empleados")
data class EmpleadoEntity(
    @PrimaryKey
    val id: String,
    val nombre: String,
    val rol: String,
    val turno: String,
    val asignacion: String,
    val estaActivo: Boolean,
    val telefono: String,
    val correo: String,
    val direccion: String = "",
    val latitud: Double? = null,
    val longitud: Double? = null
) {
    /**
     * Convierte la entidad de base de datos en el modelo de dominio `Empleado`.
     */
    fun toDomain(): Empleado {
        return Empleado(
            id = id,
            nombre = nombre,
            rol = rol,
            turno = turno,
            asignacion = asignacion,
            estaActivo = estaActivo,
            telefono = telefono,
            correo = correo,
            direccion = direccion,
            latitud = latitud,
            longitud = longitud
        )
    }

    companion object {
        /**
         * Convierte un objeto de dominio `Empleado` en una entidad de Room `EmpleadoEntity`.
         */
        fun fromDomain(empleado: Empleado): EmpleadoEntity {
            return EmpleadoEntity(
                id = empleado.id,
                nombre = empleado.nombre,
                rol = empleado.rol,
                turno = empleado.turno,
                asignacion = empleado.asignacion,
                estaActivo = empleado.estaActivo,
                telefono = empleado.telefono,
                correo = empleado.correo,
                direccion = empleado.direccion,
                latitud = empleado.latitud,
                longitud = empleado.longitud
            )
        }
    }
}
