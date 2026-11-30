package com.restaurant.app.ui.features.personal.mapa

import com.restaurant.app.domain.model.Empleado

enum class FiltroEstadoEmpleado {
    TODOS,
    ACTIVOS,
    INACTIVOS
}

data class MapaEquipoUiState(
    val empleadosConUbicacion: List<Empleado> = emptyList(),
    val totalEmpleadosRegistrados: Int = 0,
    val filtroEstado: FiltroEstadoEmpleado = FiltroEstadoEmpleado.TODOS,
    val empleadoSeleccionadoId: String? = null
) {
    val empleadosFiltrados: List<Empleado>
        get() = when (filtroEstado) {
            FiltroEstadoEmpleado.TODOS -> empleadosConUbicacion
            FiltroEstadoEmpleado.ACTIVOS -> empleadosConUbicacion.filter { it.estaActivo }
            FiltroEstadoEmpleado.INACTIVOS -> empleadosConUbicacion.filter { !it.estaActivo }
        }

    val empleadoSeleccionado: Empleado?
        get() = empleadosFiltrados.find { it.id == empleadoSeleccionadoId } ?: empleadosFiltrados.firstOrNull()

    val cantidadConUbicacion: Int
        get() = empleadosConUbicacion.size
}
