package com.restaurant.app.data.datasource.gps

import android.content.Context
import android.location.LocationManager
import androidx.core.location.LocationManagerCompat
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import com.restaurant.app.domain.model.Coordenadas
import com.restaurant.app.domain.model.ErrorUbicacion
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.tasks.await

/*
 * FUENTE DE DATOS GPS DE DISPOSITIVO (Capa data/datasource/gps).
 *
 * Esta clase no usa Retrofit ni llamadas HTTP. Obtiene la ubicación actual del dispositivo
 * utilizando FusedLocationProviderClient de Google Play Services.
 */
class UbicacionDataSource(
    private val context: Context
) {
    private val fusedLocationClient by lazy {
        LocationServices.getFusedLocationProviderClient(context)
    }

    suspend fun obtenerUbicacionActual(): Coordenadas {
        // 1. Verificar si la ubicación / GPS del dispositivo está encendida
        val locationManager = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager
        val estaGpsActivo = locationManager?.let {
            LocationManagerCompat.isLocationEnabled(it)
        } ?: false

        if (!estaGpsActivo) {
            throw ErrorUbicacion.GpsApagado
        }

        return try {
            val tokenSource = CancellationTokenSource()
            val location = fusedLocationClient.getCurrentLocation(
                Priority.PRIORITY_HIGH_ACCURACY,
                tokenSource.token
            ).await()

            if (location != null) {
                Coordenadas(
                    latitud = location.latitude,
                    longitud = location.longitude,
                    direccionCompleta = ""
                )
            } else {
                throw ErrorUbicacion.SinUbicacion
            }
        } catch (e: CancellationException) {
            throw e // Siempre se relanza la cancelación de corrutinas
        } catch (e: SecurityException) {
            throw ErrorUbicacion.PermisoDenegado
        } catch (e: ErrorUbicacion) {
            throw e
        } catch (e: Exception) {
            throw ErrorUbicacion.Desconocido
        }
    }
}
