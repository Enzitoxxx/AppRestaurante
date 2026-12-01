package com.restaurant.app.domain.repository

import com.restaurant.app.domain.model.Coordenadas

/*
 * INTERFAZ DEL REPOSITORIO DE UBICACIÓN (Capa domain).
 *
 * Define la abstracción para obtener la posición geográfica actual (GPS) del dispositivo.
 * Es Kotlin puro (sin android.* ni Google Play Services) para mantener la capa de dominio aislada.
 */
interface UbicacionRepository {

    /**
     * Obtiene la latitud y longitud actuales del dispositivo desde el hardware GPS.
     */
    suspend fun obtenerUbicacionActual(): Result<Coordenadas>
}
