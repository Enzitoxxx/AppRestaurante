package com.restaurant.app.data

import android.content.Context
import com.restaurant.app.data.datasource.gps.UbicacionDataSource
import com.restaurant.app.data.datasource.local.AppDatabase
import com.restaurant.app.data.repository.AuthRepositoryDatos
import com.restaurant.app.data.repository.GeocodingRepositoryDatos
import com.restaurant.app.data.repository.MesaRepositoryDatos
import com.restaurant.app.data.repository.PedidoRepositoryDatos
import com.restaurant.app.data.repository.PersonalRepositoryDatos
import com.restaurant.app.data.repository.ProductoRepositoryDatos
import com.restaurant.app.data.repository.UbicacionRepositoryDatos
import com.restaurant.app.domain.repository.AuthRepository
import com.restaurant.app.domain.repository.GeocodingRepository
import com.restaurant.app.domain.repository.MesaRepository
import com.restaurant.app.domain.repository.PedidoRepository
import com.restaurant.app.domain.repository.PersonalRepository
import com.restaurant.app.domain.repository.ProductoRepository
import com.restaurant.app.domain.repository.UbicacionRepository

/*
 * SERVICE LOCATOR (object Repositorios).
 *
 * En esta aplicación utilizamos el patrón Service Locator mediante un `object` de Kotlin.
 *
 * `Repositorios` expone instancias Singleton de cada repositorio (usando `by lazy` para inicializarlos
 * solo cuando se utilicen por primera vez). Se inicializa una vez desde `MainActivity` recibiendo el Context.
 */
object Repositorios {

    private lateinit var appContext: Context

    /**
     * Inicializa el Service Locator guardando el ApplicationContext.
     */
    fun iniciar(context: Context) {
        appContext = context.applicationContext
    }

    private val database: AppDatabase by lazy {
        check(::appContext.isInitialized) { "Repositorios.iniciar(context) debe llamarse en MainActivity antes de acceder a la capa de datos." }
        AppDatabase.obtenerInstancia(appContext)
    }

    val auth: AuthRepository by lazy {
        AuthRepositoryDatos(database.usuarioDao())
    }

    val productos: ProductoRepository by lazy { ProductoRepositoryDatos(database.productoDao()) }
    val mesas: MesaRepository by lazy { MesaRepositoryDatos(database.mesaDao()) }
    val personal: PersonalRepository by lazy { PersonalRepositoryDatos(database.empleadoDao()) }
    val pedidos: PedidoRepository by lazy { PedidoRepositoryDatos() }
    val geocoding: GeocodingRepository by lazy { GeocodingRepositoryDatos() }
    val ubicacion: UbicacionRepository by lazy {
        check(::appContext.isInitialized) { "Repositorios.iniciar(context) debe llamarse en MainActivity antes de acceder a la capa de datos." }
        UbicacionRepositoryDatos(UbicacionDataSource(appContext))
    }
}
