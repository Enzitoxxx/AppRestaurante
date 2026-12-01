package com.restaurant.app.ui.features.personal.form

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.restaurant.app.R
import com.restaurant.app.data.Repositorios
import com.restaurant.app.domain.model.Empleado
import com.restaurant.app.domain.model.ErrorGeocoding
import com.restaurant.app.domain.model.ErrorUbicacion
import com.restaurant.app.domain.repository.GeocodingRepository
import com.restaurant.app.domain.repository.MesaRepository
import com.restaurant.app.domain.repository.PersonalRepository
import com.restaurant.app.domain.repository.UbicacionRepository
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID

/*
    1. Recibe los cambios de cada campo y genera el usuario a partir del nombre.
    2. En modo Edición, carga el empleado desde el repositorio.
    3. Permite buscar coordenadas geográficas (latitud, longitud) utilizando GeocodingRepository (Mapbox).
    4. Valida: nombre y teléfono obligatorios, correo válido y no repetido.
    5. Guarda en el repositorio (alta o edición) y avisa con EmpleadoFormEvent.
*/
class EmpleadoFormViewModel(
    private val repositorio: PersonalRepository = Repositorios.personal,
    private val mesaRepository: MesaRepository = Repositorios.mesas,
    private val geocodingRepository: GeocodingRepository = Repositorios.geocoding,
    private val ubicacionRepository: UbicacionRepository = Repositorios.ubicacion
) : ViewModel() {

    private val _uiState = MutableStateFlow(EmpleadoFormUiState())
    val uiState: StateFlow<EmpleadoFormUiState> = _uiState.asStateFlow()

    private val _events = Channel<EmpleadoFormEvent>(Channel.BUFFERED)
    val events = _events.receiveAsFlow()

    private var empleadoOriginal: Empleado? = null

    fun cargarEmpleado(id: String) {
        if (empleadoOriginal?.id == id) return
        viewModelScope.launch {
            val empleado = repositorio.obtenerEmpleado(id) ?: return@launch
            empleadoOriginal = empleado
            _uiState.update {
                it.copy(
                    nombre = empleado.nombre,
                    telefono = empleado.telefono,
                    correo = empleado.correo,
                    direccion = empleado.direccion,
                    latitud = empleado.latitud,
                    longitud = empleado.longitud,
                    rol = empleado.rol,
                    turno = empleado.turno,
                    asignacion = empleado.asignacion,
                    usuarioGenerado = generarUsuario(empleado.nombre),
                    claveTemporalGenerada = CLAVE_TEMPORAL,
                    estaActivo = empleado.estaActivo,
                    esEdicion = true
                )
            }
        }
    }

    fun onNombreChange(value: String) {
        _uiState.update {
            it.copy(
                nombre = value,
                usuarioGenerado = generarUsuario(value),
                claveTemporalGenerada = if (value.isNotBlank()) CLAVE_TEMPORAL else "",
                errorNombre = null
            )
        }
    }

    fun onTelefonoChange(value: String) {
        _uiState.update { it.copy(telefono = value, errorTelefono = null) }
    }

    fun onCorreoChange(value: String) {
        _uiState.update { it.copy(correo = value, errorCorreo = null) }
    }

    fun onDireccionChange(value: String) {
        // Al modificar el texto de la dirección se limpian las coordenadas previas
        _uiState.update {
            it.copy(
                direccion = value,
                latitud = null,
                longitud = null,
                errorGeocoding = null
            )
        }
    }

    fun onBuscarCoordenadasClick() {
        val state = _uiState.value
        val direccion = state.direccion.trim()

        if (direccion.isBlank() || state.estaBuscandoCoordenadas) return

        viewModelScope.launch {
            _uiState.update { it.copy(estaBuscandoCoordenadas = true, errorGeocoding = null) }

            val resultado = geocodingRepository.buscarCoordenadas(direccion)

            _uiState.update { it.copy(estaBuscandoCoordenadas = false) }

            resultado.onSuccess { coordenadas ->
                _uiState.update {
                    it.copy(
                        direccion = coordenadas.direccionCompleta,
                        latitud = coordenadas.latitud,
                        longitud = coordenadas.longitud,
                        errorGeocoding = null
                    )
                }
            }.onFailure { error ->
                val stringRes = when (error) {
                    is ErrorGeocoding.SinResultados -> R.string.geocoding_error_sin_resultados
                    is ErrorGeocoding.SinConexion -> R.string.geocoding_error_sin_conexion
                    is ErrorGeocoding.TokenInvalido -> R.string.geocoding_error_token_invalido
                    is ErrorGeocoding.ServicioNoDisponible -> R.string.geocoding_error_servicio_no_disponible
                    else -> R.string.geocoding_error_servicio_no_disponible
                }
                _uiState.update {
                    it.copy(
                        latitud = null,
                        longitud = null,
                        errorGeocoding = stringRes
                    )
                }
            }
        }
    }

    /**
     * El usuario tocó "Usar mi ubicación actual" cuando los permisos ya están concedidos.
     */
    fun onUsarUbicacionActualClick() {
        obtenerUbicacionActual()
    }

    /**
     * Recibe la respuesta del diálogo del sistema para la solicitud de permisos de ubicación.
     * El ViewModel NO conoce android.Manifest ni Activity: solo recibe un booleano concedido.
     */
    fun onResultadoPermiso(concedido: Boolean, esPermanente: Boolean = false) {
        if (concedido) {
            obtenerUbicacionActual()
        } else {
            if (esPermanente) {
                _events.trySend(EmpleadoFormEvent.MostrarMensajeConAjustes(R.string.ubicacion_error_permiso_permanente))
            } else {
                _events.trySend(EmpleadoFormEvent.MostrarMensaje(R.string.ubicacion_error_permiso_denegado))
            }
        }
    }

    private fun obtenerUbicacionActual() {
        if (_uiState.value.buscandoUbicacion) return

        viewModelScope.launch {
            _uiState.update { it.copy(buscandoUbicacion = true, errorGeocoding = null) }

            val resultado = ubicacionRepository.obtenerUbicacionActual()

            resultado.onSuccess { coordenadas ->
                // Actualizamos las coordenadas en el UiState para que se muestre y centre el minimapa
                _uiState.update {
                    it.copy(
                        latitud = coordenadas.latitud,
                        longitud = coordenadas.longitud,
                        buscandoUbicacion = false
                    )
                }

                // Opcional: Reverse geocoding mediante Retrofit para obtener la dirección a partir de las coordenadas
                val resReverse = geocodingRepository.direccionDesdeCoordenadas(
                    coordenadas.latitud,
                    coordenadas.longitud
                )
                resReverse.onSuccess { direccionObtenida ->
                    _uiState.update { it.copy(direccion = direccionObtenida) }
                }.onFailure { error ->
                    // Si el reverse geocoding falla, NO se bloquea ni se borran las coordenadas
                    val mensajeRes = when (error) {
                        is ErrorGeocoding.SinConexion -> R.string.geocoding_error_sin_conexion
                        is ErrorGeocoding.TokenInvalido -> R.string.geocoding_error_token_invalido
                        else -> null
                    }
                    if (mensajeRes != null) {
                        _events.send(EmpleadoFormEvent.MostrarMensaje(mensajeRes))
                    }
                }
            }.onFailure { error ->
                _uiState.update { it.copy(buscandoUbicacion = false) }
                val mensajeRes = when (error) {
                    is ErrorUbicacion.PermisoDenegado -> R.string.ubicacion_error_permiso_denegado
                    is ErrorUbicacion.GpsApagado -> R.string.ubicacion_error_gps_apagado
                    is ErrorUbicacion.SinUbicacion -> R.string.ubicacion_error_sin_ubicacion
                    else -> R.string.ubicacion_error_desconocido
                }
                _events.send(EmpleadoFormEvent.MostrarMensaje(mensajeRes))
            }
        }
    }

    fun onRolChange(value: String) {
        val asignacionPredeterminada = when {
            value.contains("Camarer", ignoreCase = true) || value.contains("Mozo", ignoreCase = true) -> "Salón Principal"
            value.contains("Bartender", ignoreCase = true) -> "Barra"
            value.contains("Cocinero", ignoreCase = true) -> "Cocina"
            else -> "Salón Principal"
        }
        _uiState.update { it.copy(rol = value, asignacion = asignacionPredeterminada) }
    }

    fun onTurnoChange(value: String) {
        _uiState.update { it.copy(turno = value) }
    }

    fun onAsignacionChange(value: String) {
        _uiState.update { it.copy(asignacion = value) }
    }

    fun onActivoChange(value: Boolean) {
        _uiState.update { it.copy(estaActivo = value) }
    }

    fun onVolverClick() {
        _events.trySend(EmpleadoFormEvent.Volver)
    }

    fun onGuardarClick() {
        val state = _uiState.value
        if (state.estaCargando) return

        val nombre = state.nombre.trim()
        val telefono = state.telefono.trim()
        val correo = state.correo.trim()

        viewModelScope.launch {
            _uiState.update { it.copy(estaCargando = true) }

            val errorNombre = if (nombre.isBlank()) R.string.empleado_form_error_nombre else null
            val errorTelefono = if (telefono.isBlank()) R.string.empleado_form_error_telefono else null
            val errorCorreo = validarCorreo(correo)

            if (errorNombre != null || errorTelefono != null || errorCorreo != null) {
                _uiState.update {
                    it.copy(
                        estaCargando = false,
                        errorNombre = errorNombre,
                        errorTelefono = errorTelefono,
                        errorCorreo = errorCorreo
                    )
                }
                return@launch
            }

            val original = empleadoOriginal
            val empleado = original?.copy(
                nombre = nombre,
                telefono = telefono,
                correo = correo,
                direccion = state.direccion.trim(),
                latitud = state.latitud,
                longitud = state.longitud,
                rol = state.rol,
                turno = state.turno,
                asignacion = state.asignacion,
                estaActivo = state.estaActivo
            ) ?: Empleado(
                id = UUID.randomUUID().toString(),
                nombre = nombre,
                rol = state.rol,
                turno = state.turno,
                asignacion = state.asignacion,
                estaActivo = true,
                telefono = telefono,
                correo = correo,
                direccion = state.direccion.trim(),
                latitud = state.latitud,
                longitud = state.longitud
            )

            repositorio.guardarEmpleado(empleado)
            actualizarMesasDelEmpleado(empleado)

            _uiState.update { it.copy(estaCargando = false) }
            _events.send(EmpleadoFormEvent.EmpleadoGuardado)
        }
    }

    private suspend fun validarCorreo(correo: String): Int? {
        if (correo.isBlank()) return R.string.empleado_form_error_correo
        if (!EMAIL_REGEX.matches(correo)) return R.string.login_error_email_invalid

        val empleados = repositorio.observarPersonal().first()
        val repetido = empleados.any {
            it.correo.equals(correo, ignoreCase = true) && it.id != empleadoOriginal?.id
        }
        return if (repetido) R.string.empleado_form_error_correo_repetido else null
    }

    private suspend fun actualizarMesasDelEmpleado(empleado: Empleado) {
        val atiendeMesas = empleado.estaActivo && empleado.atiendeMesas
        when {
            !atiendeMesas -> mesaRepository.liberarMesasFueraDeZona(empleado.id, null)
            empleado.zonaMesas != null ->
                mesaRepository.liberarMesasFueraDeZona(empleado.id, empleado.zonaMesas)
        }
    }

    private fun generarUsuario(nombre: String): String {
        val partes = nombre.trim().lowercase().split("\\s+".toRegex())
        return if (partes.size >= 2) {
            "${partes[0]}.${partes[1].replace("[^a-z0-9]".toRegex(), "")}"
        } else if (partes.isNotEmpty() && partes[0].isNotBlank()) {
            "${partes[0]}.mesa"
        } else {
            ""
        }
    }

    private companion object {
        const val CLAVE_TEMPORAL = "Mesa2026!"
        val EMAIL_REGEX = Regex("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")
    }
}
