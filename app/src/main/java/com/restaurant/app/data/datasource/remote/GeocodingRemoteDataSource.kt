package com.restaurant.app.data.datasource.remote

import com.restaurant.app.BuildConfig
import com.restaurant.app.data.datasource.remote.dto.GeocodingResponseDto
import com.restaurant.app.domain.model.ErrorGeocoding

/*
 * FUENTE DE DATOS REMOTA (Capa data/datasource/remote).
 *
 * Es la unica clase que habla con la API de Mapbox a traves de Retrofit.
 * El token viene de BuildConfig.MAPBOX_ACCESS_TOKEN, que el plugin de secrets
 * genera a partir de secrets.properties (que no se sube a Git).
 */
class GeocodingRemoteDataSource(
    private val apiService: GeocodingApiService = RetrofitClient.apiService
) {

    suspend fun buscar(direccion: String): GeocodingResponseDto {
        val token = BuildConfig.MAPBOX_ACCESS_TOKEN
        // Si el token es un placeholder no hace falta llamar a la red: se corta antes.
        if (token.isBlank() || token == "SIN_TOKEN" || token == "PEGAR_AQUI_EL_TOKEN") {
            throw ErrorGeocoding.TokenInvalido
        }
        return apiService.buscar(direccion = direccion, token = token)
    }

    suspend fun reverse(latitud: Double, longitud: Double): GeocodingResponseDto {
        val token = BuildConfig.MAPBOX_ACCESS_TOKEN
        if (token.isBlank() || token == "SIN_TOKEN" || token == "PEGAR_AQUI_EL_TOKEN") {
            throw ErrorGeocoding.TokenInvalido
        }
        return apiService.reverse(longitud = longitud, latitud = latitud, token = token)
    }
}
