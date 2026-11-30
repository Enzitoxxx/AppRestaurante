package com.restaurant.app.data.datasource.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.restaurant.app.data.datasource.local.dao.EmpleadoDao
import com.restaurant.app.data.datasource.local.dao.MesaDao
import com.restaurant.app.data.datasource.local.dao.ProductoDao
import com.restaurant.app.data.datasource.local.dao.UsuarioDao
import com.restaurant.app.data.datasource.local.entity.EmpleadoEntity
import com.restaurant.app.data.datasource.local.entity.MesaEntity
import com.restaurant.app.data.datasource.local.entity.ProductoEntity
import com.restaurant.app.data.datasource.local.entity.UsuarioEntity

/*
 * =========================================================================================================
 * RESUMEN DE ARQUITECTURA ROOM (Capa data/datasource/local):
 * =========================================================================================================
 *  Room es la librería de persistencia oficial de Jetpack que actúa como una capa de abstracción
 *  sobre la base de datos nativa SQLite del dispositivo Android. Se compone de cinco pilares principales:
 *
 *  1. Entity (UsuarioEntity, ProductoEntity, EmpleadoEntity, MesaEntity): Son data classes anotadas con @Entity
 *     que definen la estructura de las 4 tablas en SQLite. Cada objeto equivale a una fila de la tabla.
 *  2. Claves Foráneas (ForeignKey): La tabla `mesas` incluye una restricción ForeignKey vinculada a `empleados.id`
 *     con `onDelete = ForeignKey.SET_NULL`. Si se elimina un empleado, SQLite libera sus mesas dejándolas sin
 *     camarero (empleadoAsignadoId = NULL) automáticamente. Room habilita pragma foreign_keys por defecto.
 *  3. DAO (UsuarioDao, ProductoDao, EmpleadoDao, MesaDao): Son interfaces con métodos anotados como @Query, @Insert
 *     o @Upsert donde escribimos consultas SQL tipadas. Room valida el SQL y genera el código en compilación.
 *  4. Database (AppDatabase): Es la clase abstracta que hereda de RoomDatabase y expone todos los DAOs.
 *  5. RoomDatabase.Callback: Permite ejecutar código (`cargarDatosIniciales`) UNA SOLA VEZ cuando la base
 *     se crea de cero en el celular.
 *
 *  Usamos el patrón Singleton con @Volatile y synchronized para asegurar que exista UNA SOLA instancia de la
 *  base de datos en toda la app, evitando aperturas concurrentes y optimizando el uso de memoria.
 * =========================================================================================================
 */
@Database(
    entities = [
        UsuarioEntity::class,
        ProductoEntity::class,
        EmpleadoEntity::class,
        MesaEntity::class
    ],
    version = 4,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun usuarioDao(): UsuarioDao
    abstract fun productoDao(): ProductoDao
    abstract fun empleadoDao(): EmpleadoDao
    abstract fun mesaDao(): MesaDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun obtenerInstancia(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instancia = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "restaurante_database.db"
                )
                    .fallbackToDestructiveMigration()
                    .addCallback(object : RoomDatabase.Callback() {
                        override fun onCreate(db: SupportSQLiteDatabase) {
                            super.onCreate(db)
                            // Se ejecuta únicamente la primera vez que el archivo SQLite se crea en el celular
                            cargarDatosIniciales(db)
                        }
                    })
                    .build()
                INSTANCE = instancia
                instancia
            }
        }
    }
}
