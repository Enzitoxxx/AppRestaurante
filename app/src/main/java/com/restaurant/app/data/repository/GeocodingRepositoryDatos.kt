package com.restaurant.app.data.repository

import com.restaurant.app.data.datasource.remote.GeocodingRemoteDataSource
import com.restaurant.app.domain.model.Coordenadas
import com.restaurant.app.domain.model.ErrorGeocoding
import com.restaurant.app.domain.repository.GeocodingRepository
import kotlinx.coroutines.CancellationException
import retrofit2.HttpException
import java.io.IOException

/*
 * IMPLEMENTACION DEL REPOSITORIO DE GEOCODIFICACION (Capa data/repository).
 *
 * Usa la fuente remota (Retrofit + Mapbox) y traduce los errores tecnicos
 * (red, HTTP, parseo) a los errores de dominio ErrorGeocoding, para que
 * ViewModel y UI no conozcan Retrofit ni OkHttp.
 */
class GeocodingRepositoryDatos(
    private val remoteDataSource: GeocodingRemoteDataSource = GeocodingRemoteDataSource()
) : GeocodingRepository {

    override suspend fun buscarCoordenadas(direccion: String): Result<Coordenadas> {
        if (direccion.isBlank()) return Result.failure(ErrorGeocoding.SinResultados)

        return try {
            val respuesta = remoteDataSource.buscar(direccion.trim())
            val coordenadas = respuesta.features.firstNotNullOfOrNull { it.toDomain() }
            if (coordenadas != null) {
                Result.success(coordenadas)
            } else {
                Result.failure(ErrorGeocoding.SinResultados)
            }
        } catch (e: CancellationException) {
            throw e // Nunca se captura: debe propagarse para cancelar la corrutina.
        } catch (e: ErrorGeocoding) {
            Result.failure(e)
        } catch (e: HttpException) {
            when (e.code()) {
                401, 403 -> Result.failure(ErrorGeocoding.TokenInvalido)
                else -> Result.failure(ErrorGeocoding.ServicioNoDisponible)
            }
        } catch (e: IOException) {
            Result.failure(ErrorGeocoding.SinConexion)
        } catch (e: Exception) {
            Result.failure(ErrorGeocoding.ServicioNoDisponible)
        }
    }

    override suspend fun direccionDesdeCoordenadas(latitud: Double, longitud: Double): Result<String> {
        return try {
            val respuesta = remoteDataSource.reverse(latitud, longitud)
            val direccion = respuesta.features.firstNotNullOfOrNull { it.toDomain()?.direccionCompleta }
            if (!direccion.isNullOrBlank()) {
                Result.success(direccion)
            } else {
                Result.failure(ErrorGeocoding.SinResultados)
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: ErrorGeocoding) {
            Result.failure(e)
        } catch (e: HttpException) {
            when (e.code()) {
                401, 403 -> Result.failure(ErrorGeocoding.TokenInvalido)
                else -> Result.failure(ErrorGeocoding.ServicioNoDisponible)
            }
        } catch (e: IOException) {
            Result.failure(ErrorGeocoding.SinConexion)
        } catch (e: Exception) {
            Result.failure(ErrorGeocoding.ServicioNoDisponible)
        }
    }
}
