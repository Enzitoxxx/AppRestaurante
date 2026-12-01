package com.restaurant.app.domain.model

/*
 * ERRORES DE UBICACIÓN (Capa domain).
 *
 * Excepciones de negocio para el flujo de lectura de GPS del dispositivo.
 * Permite que ViewModel y UI manejen los fallos de GPS de forma clara y desacoplada del SDK de Android.
 */
sealed class ErrorUbicacion : Exception() {
    data object PermisoDenegado : ErrorUbicacion()
    data object GpsApagado : ErrorUbicacion()
    data object SinUbicacion : ErrorUbicacion()
    data object Desconocido : ErrorUbicacion()
}
