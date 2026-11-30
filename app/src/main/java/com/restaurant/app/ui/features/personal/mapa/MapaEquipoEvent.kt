package com.restaurant.app.ui.features.personal.mapa

/*
 * EVENTOS DE NAVEGACIÓN Y ACCIONES DE LA PANTALLA MAPA DEL EQUIPO (MapaEquipoEvent).
 */
sealed interface MapaEquipoEvent {
    data object Volver : MapaEquipoEvent
    data class NavegarAEditarEmpleado(val empleadoId: String) : MapaEquipoEvent
}
