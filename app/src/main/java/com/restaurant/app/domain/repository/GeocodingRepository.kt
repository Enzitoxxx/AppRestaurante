package com.restaurant.app.domain.repository

import com.restaurant.app.domain.model.Coordenadas

/*
 * INTERFAZ DEL REPOSITORIO DE GEOCODIFICACIÓN (Capa domain).
 *
 * La capa de dominio define este contrato sin saber qué proveedor de mapas hay detrás
 * (actualmente Mapbox). De esta forma, en el futuro se podrá cambiar el proveedor de geocodificación
 * (por ejemplo, Google Maps u OpenStreetMap) modificando únicamente la capa de datos (`data/`).
 */
interface GeocodingRepository {

    /**
     * Busca las coordenadas geográficas (latitud, longitud) y la dirección completa
     * a partir de un texto de dirección ingresado.
     */
    suspend fun buscarCoordenadas(direccion: String): Result<Coordenadas>

    /**
     * Obtiene el texto legible de la dirección a partir de las coordenadas (Reverse Geocoding).
     */
    suspend fun direccionDesdeCoordenadas(latitud: Double, longitud: Double): Result<String>
}
