package com.restaurant.app.ui.features.personal.mapa

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.restaurant.app.data.Repositorios
import com.restaurant.app.domain.repository.PersonalRepository
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/*
 * VIEWMODEL DEL MAPA DEL EQUIPO (MapaEquipoViewModel).
 *
 * Observa los empleados registrados desde `PersonalRepository` (Room) y filtra únicamente
 * aquellos que cuentan con coordenadas válidas (latitud y longitud no nulas).
 */
class MapaEquipoViewModel(
    private val personalRepository: PersonalRepository = Repositorios.personal
) : ViewModel() {

    private val _uiState = MutableStateFlow(MapaEquipoUiState())
    val uiState: StateFlow<MapaEquipoUiState> = _uiState.asStateFlow()

    private val _events = Channel<MapaEquipoEvent>(Channel.BUFFERED)
    val events = _events.receiveAsFlow()

    init {
        viewModelScope.launch {
            personalRepository.observarPersonal().collect { lista ->
                val conUbicacion = lista.filter { it.latitud != null && it.longitud != null }
                _uiState.update { state ->
                    state.copy(
                        empleadosConUbicacion = conUbicacion,
                        totalEmpleadosRegistrados = lista.size,
                        empleadoSeleccionadoId = state.empleadoSeleccionadoId ?: conUbicacion.firstOrNull()?.id
                    )
                }
            }
        }
    }

    fun onFiltroEstadoSelected(filtro: FiltroEstadoEmpleado) {
        _uiState.update { state ->
            val filtrados = when (filtro) {
                FiltroEstadoEmpleado.TODOS -> state.empleadosConUbicacion
                FiltroEstadoEmpleado.ACTIVOS -> state.empleadosConUbicacion.filter { it.estaActivo }
                FiltroEstadoEmpleado.INACTIVOS -> state.empleadosConUbicacion.filter { !it.estaActivo }
            }
            state.copy(
                filtroEstado = filtro,
                empleadoSeleccionadoId = filtrados.firstOrNull()?.id
            )
        }
    }

    fun onEmpleadoSeleccionado(empleadoId: String) {
        _uiState.update { it.copy(empleadoSeleccionadoId = empleadoId) }
    }

    fun onVolverClick() {
        _events.trySend(MapaEquipoEvent.Volver)
    }

    fun onEditarEmpleadoClick(empleadoId: String) {
        _events.trySend(MapaEquipoEvent.NavegarAEditarEmpleado(empleadoId))
    }
}
