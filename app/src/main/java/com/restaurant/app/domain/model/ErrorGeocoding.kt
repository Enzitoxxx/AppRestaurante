package com.restaurant.app.domain.model

/*
 * ERRORES DE GEOCODIFICACIÓN (Capa domain).
 *
 * Representa las excepciones de negocio que pueden ocurrir al buscar una dirección.
 */
sealed class ErrorGeocoding : Exception() {
    data object SinResultados : ErrorGeocoding()
    data object SinConexion : ErrorGeocoding()
    data object TokenInvalido : ErrorGeocoding()
    data object ServicioNoDisponible : ErrorGeocoding()
}
