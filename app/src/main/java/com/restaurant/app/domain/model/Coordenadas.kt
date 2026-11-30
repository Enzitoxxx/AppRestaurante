package com.restaurant.app.domain.model

/*
 * MODELO DE DOMINIO PARA COORDENADAS GEOGRÁFICAS.
 *
 * Almacena la latitud, la longitud y la dirección normalizada completa
 * obtenida a partir de una búsqueda en el servicio de geocodificación.
 */
data class Coordenadas(
    val latitud: Double,
    val longitud: Double,
    val direccionCompleta: String
)
