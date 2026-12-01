package com.restaurant.app.data.repository

import com.restaurant.app.data.datasource.gps.UbicacionDataSource
import com.restaurant.app.domain.model.Coordenadas
import com.restaurant.app.domain.model.ErrorUbicacion
import com.restaurant.app.domain.repository.UbicacionRepository
import kotlinx.coroutines.CancellationException

/*
 * IMPLEMENTACIÓN DEL REPOSITORIO DE UBICACIÓN GPS (Capa data/repository).
 *
 * Conecta el contrato del dominio `UbicacionRepository` con `UbicacionDataSource`.
 * Traduce las excepciones producidas al leer el GPS en `Result.success` o `Result.failure`
 * utilizando los errores declarados en el dominio (`ErrorUbicacion`).
 */
class UbicacionRepositoryDatos(
    private val dataSource: UbicacionDataSource
) : UbicacionRepository {

    override suspend fun obtenerUbicacionActual(): Result<Coordenadas> {
        return try {
            val coordenadas = dataSource.obtenerUbicacionActual()
            Result.success(coordenadas)
        } catch (e: CancellationException) {
            throw e // La cancelación de corrutinas no debe ser capturada como error
        } catch (e: ErrorUbicacion) {
            Result.failure(e)
        } catch (e: Exception) {
            Result.failure(ErrorUbicacion.Desconocido)
        }
    }
}
