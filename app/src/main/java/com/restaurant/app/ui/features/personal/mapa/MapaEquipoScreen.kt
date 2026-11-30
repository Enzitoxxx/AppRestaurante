package com.restaurant.app.ui.features.personal.mapa

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.mapbox.geojson.Point
import com.mapbox.maps.CameraOptions
import com.mapbox.maps.Style
import com.mapbox.maps.extension.compose.MapboxMap
import com.mapbox.maps.extension.compose.annotation.ViewAnnotation
import com.mapbox.maps.extension.compose.animation.viewport.rememberMapViewportState
import com.mapbox.maps.extension.compose.style.MapStyle
import com.mapbox.maps.viewannotation.geometry
import com.mapbox.maps.viewannotation.viewAnnotationOptions
import com.restaurant.app.R
import com.restaurant.app.core.designsystem.MarcadorEmpleado
import com.restaurant.app.ui.features.personal.mapa.components.EmpleadoMapaCard
import com.restaurant.app.ui.features.personal.mapa.components.FiltroEstadoChips
import com.restaurant.app.ui.features.personal.mapa.components.MapaEquipoHeader

/**
 * PANTALLA DE MAPA DEL EQUIPO DE TRABAJO (Stateful Composable).
 */
@Composable
fun MapaEquipoScreen(
    onVolverClick: () -> Unit,
    onEditarEmpleadoClick: (String) -> Unit,
    viewModel: MapaEquipoViewModel = viewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        viewModel.events.collect { event ->
            when (event) {
                MapaEquipoEvent.Volver -> onVolverClick()
                is MapaEquipoEvent.NavegarAEditarEmpleado -> onEditarEmpleadoClick(event.empleadoId)
            }
        }
    }

    MapaEquipoContent(
        state = state,
        onFiltroEstadoSelected = viewModel::onFiltroEstadoSelected,
        onEmpleadoSeleccionado = viewModel::onEmpleadoSeleccionado,
        onVolverClick = viewModel::onVolverClick,
        onEditarEmpleadoClick = viewModel::onEditarEmpleadoClick
    )
}

/**
 * CONTENIDO VISUAL DEL MAPA DEL EQUIPO DE TRABAJO (Stateless Composable).
 */
@Composable
fun MapaEquipoContent(
    state: MapaEquipoUiState,
    onFiltroEstadoSelected: (FiltroEstadoEmpleado) -> Unit,
    onEmpleadoSeleccionado: (String) -> Unit,
    onVolverClick: () -> Unit,
    onEditarEmpleadoClick: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val empleadoSel = state.empleadoSeleccionado

    // Punto central de la cámara
    val centroInicial = when {
        empleadoSel?.latitud != null && empleadoSel.longitud != null -> {
            Point.fromLngLat(empleadoSel.longitud!!, empleadoSel.latitud!!)
        }
        state.empleadosFiltrados.isNotEmpty() -> {
            val avgLat = state.empleadosFiltrados.mapNotNull { it.latitud }.average()
            val avgLng = state.empleadosFiltrados.mapNotNull { it.longitud }.average()
            Point.fromLngLat(avgLng, avgLat)
        }
        else -> {
            Point.fromLngLat(-64.2615, -27.7951) // Santiago del Estero
        }
    }

    val zoomInicial = if (state.empleadosFiltrados.isEmpty()) 11.0 else 13.0

    val mapViewportState = rememberMapViewportState {
        setCameraOptions {
            center(centroInicial)
            zoom(zoomInicial)
        }
    }

    // Mueve la cámara suavemente al seleccionar un empleado
    LaunchedEffect(empleadoSel?.id) {
        if (empleadoSel?.latitud != null && empleadoSel.longitud != null) {
            val puntoCamara = Point.fromLngLat(empleadoSel.longitud!!, empleadoSel.latitud!!)
            mapViewportState.flyTo(
                cameraOptions = CameraOptions.Builder()
                    .center(puntoCamara)
                    .zoom(14.0)
                    .build()
            )
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // 1. Mapa interactivo de Mapbox a pantalla completa
        MapboxMap(
            modifier = Modifier.fillMaxSize(),
            mapViewportState = mapViewportState,
            style = {
                MapStyle(style = Style.STANDARD)
            }
        ) {
            state.empleadosFiltrados.forEach { empleado ->
                if (empleado.latitud != null && empleado.longitud != null) {
                    val puntoEmpleado = Point.fromLngLat(empleado.longitud!!, empleado.latitud!!)
                    val esSeleccionado = empleado.id == empleadoSel?.id

                    ViewAnnotation(
                        options = viewAnnotationOptions {
                            geometry(puntoEmpleado)
                        }
                    ) {
                        MarcadorEmpleado(
                            iniciales = empleado.iniciales,
                            nombre = empleado.nombre,
                            seleccionado = esSeleccionado,
                            estaActivo = empleado.estaActivo,
                            onClick = { onEmpleadoSeleccionado(empleado.id) }
                        )
                    }
                }
            }
        }

        // 2. Encabezado flotante superior + Filtros
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 20.dp, vertical = 12.dp)
                .align(Alignment.TopCenter)
        ) {
            MapaEquipoHeader(
                cantidadConUbicacion = state.cantidadConUbicacion,
                totalEmpleados = state.totalEmpleadosRegistrados,
                onVolverClick = onVolverClick
            )

            Spacer(Modifier.height(10.dp))

            FiltroEstadoChips(
                filtroSeleccionado = state.filtroEstado,
                onFiltroSelected = onFiltroEstadoSelected
            )
        }

        // 3. Tarjeta inferior con la información del empleado seleccionado o mensaje de vacío
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 16.dp)
                .align(Alignment.BottomCenter)
        ) {
            if (empleadoSel != null) {
                EmpleadoMapaCard(
                    empleado = empleadoSel,
                    onEditarClick = onEditarEmpleadoClick
                )
            } else {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.medium,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.95f))
                ) {
                    Text(
                        text = stringResource(R.string.mapa_equipo_sin_empleados),
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp)
                    )
                }
            }
        }
    }
}
