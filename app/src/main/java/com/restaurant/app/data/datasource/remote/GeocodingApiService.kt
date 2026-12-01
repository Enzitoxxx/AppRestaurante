package com.restaurant.app.data.datasource.remote

import com.restaurant.app.data.datasource.remote.dto.GeocodingResponseDto
import retrofit2.http.GET
import retrofit2.http.Query

interface GeocodingApiService {

    @GET("search/geocode/v6/forward")
    suspend fun buscar(
        @Query("q") direccion: String,
        @Query("access_token") token: String,
        @Query("country") pais: String = "ar",
        @Query("language") idioma: String = "es",
        @Query("limit") limite: Int = 1
    ): GeocodingResponseDto

    @GET("search/geocode/v6/reverse")
    suspend fun reverse(
        @Query("longitude") longitud: Double,
        @Query("latitude") latitud: Double,
        @Query("access_token") token: String,
        @Query("language") idioma: String = "es",
        @Query("limit") limite: Int = 1
    ): GeocodingResponseDto
}
