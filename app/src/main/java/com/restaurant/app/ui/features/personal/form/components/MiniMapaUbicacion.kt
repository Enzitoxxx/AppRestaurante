package com.restaurant.app.ui.features.personal.form.components

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.mapbox.geojson.Point
import com.mapbox.maps.Style
import com.mapbox.maps.extension.compose.MapEffect
import com.mapbox.maps.extension.compose.MapboxMap
import com.mapbox.maps.extension.compose.annotation.ViewAnnotation
import com.mapbox.maps.extension.compose.animation.viewport.rememberMapViewportState
import com.mapbox.maps.extension.compose.style.MapStyle
import com.mapbox.maps.plugin.gestures.gestures
import com.mapbox.maps.viewannotation.geometry
import com.mapbox.maps.viewannotation.viewAnnotationOptions
import com.restaurant.app.R
import com.restaurant.app.core.designsystem.MarcadorEmpleado

/*
 * COMPONENTE MINIMAPA DE UBICACIÓN (Capa ui/features/personal/form/components).
 *
 * Muestra una tarjeta fija de 140dp con un minimapa no interactivo centrado en la latitud y longitud del empleado,
 * con un marcador `MarcadorEmpleado` e información visual de coordenadas.
 */
@Composable
fun MiniMapaUbicacion(
    latitud: Double,
    longitud: Double,
    nombre: String,
    iniciales: String,
    estaActivo: Boolean,
    modifier: Modifier = Modifier
) {
    val punto = Point.fromLngLat(longitud, latitud)

    val mapViewportState = rememberMapViewportState {
        setCameraOptions {
            center(punto)
            zoom(15.0)
        }
    }

    LaunchedEffect(latitud, longitud) {
        mapViewportState.setCameraOptions {
            center(punto)
            zoom(15.0)
        }
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(140.dp)
            .clip(RoundedCornerShape(16.dp))
            .border(
                width = 1.dp,
                color = MaterialTheme.colorScheme.outlineVariant,
                shape = RoundedCornerShape(16.dp)
            )
    ) {
        MapboxMap(
            modifier = Modifier.fillMaxSize(),
            mapViewportState = mapViewportState,
            style = {
                MapStyle(style = Style.STANDARD)
            }
        ) {
            MapEffect(Unit) { mapView ->
                mapView.mapboxMap.getStyle {
                    mapView.gestures.scrollEnabled = false
                    mapView.gestures.pitchEnabled = false
                    mapView.gestures.rotateEnabled = false
                    mapView.gestures.pinchToZoomEnabled = false
                    mapView.gestures.doubleTapToZoomInEnabled = false
                    mapView.gestures.quickZoomEnabled = false
                }
            }

            ViewAnnotation(
                options = viewAnnotationOptions {
                    geometry(punto)
                }
            ) {
                MarcadorEmpleado(
                    iniciales = iniciales,
                    nombre = nombre,
                    seleccionado = true,
                    estaActivo = estaActivo
                )
            }
        }

        // Pill con el texto de coordenadas en la parte superior del minimapa
        Surface(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 8.dp),
            shape = CircleShape,
            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.9f),
            tonalElevation = 2.dp
        ) {
            Text(
                text = stringResource(
                    R.string.empleado_form_coordenadas_obtenidas,
                    latitud,
                    longitud
                ),
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
            )
        }
    }
}
