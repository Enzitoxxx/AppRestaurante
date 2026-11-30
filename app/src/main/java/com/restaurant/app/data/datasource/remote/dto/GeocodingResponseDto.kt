package com.restaurant.app.data.datasource.remote.dto

import com.google.gson.annotations.SerializedName
import com.restaurant.app.domain.model.Coordenadas

/*
 * DTOs DE LA RESPUESTA DE GEOCODIFICACION DE MAPBOX (Capa data/datasource/remote).
 *
 * Un DTO (Data Transfer Object) representa el JSON tal como llega de la API.
 * No se usa en el dominio: se convierte con toDomain().
 */
data class GeocodingResponseDto(
    @SerializedName("features") val features: List<FeatureDto> = emptyList()
)

data class FeatureDto(
    @SerializedName("geometry") val geometry: GeometryDto? = null,
    @SerializedName("properties") val properties: PropertiesDto? = null
) {
    /**
     * Convierte el DTO al modelo de dominio Coordenadas.
     * IMPORTANTE: Mapbox (formato GeoJSON) devuelve las coordenadas como [LONGITUD, LATITUD],
     * es decir, al reves de lo habitual. Por eso longitud = coords[0] y latitud = coords[1].
     * Devuelve null si faltan datos.
     */
    fun toDomain(): Coordenadas? {
        val coords = geometry?.coordinates ?: return null
        if (coords.size < 2) return null
        val direccion = properties?.fullAddress ?: properties?.name ?: ""
        return Coordenadas(
            latitud = coords[1],
            longitud = coords[0],
            direccionCompleta = direccion
        )
    }
}

data class GeometryDto(
    @SerializedName("coordinates") val coordinates: List<Double> = emptyList()
)

data class PropertiesDto(
    @SerializedName("full_address") val fullAddress: String? = null,
    @SerializedName("name") val name: String? = null
)
