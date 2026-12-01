package com.restaurant.app.ui.features.login

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.restaurant.app.R
import com.restaurant.app.data.Repositorios
import com.restaurant.app.domain.repository.AuthRepository
import com.restaurant.app.domain.repository.ResultadoLogin
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/*
 * VIEWMODEL DE INICIO DE SESIÓN (LoginViewModel).
 *
 * El ViewModel coordina las acciones de la pantalla de Login conectándose con `AuthRepository`.
 * Recibe el repositorio por constructor con un valor por defecto (= Repositorios.auth), facilitando
 * la inyección de dependencias y las pruebas unitarias.
 *
 * Mantiene la regla del proyecto:
 * 1. UiState inmutable con StateFlow para mantener el estado gráfico.
 * 2. Channel BUFFERED expuesto como Flow para los eventos únicos de navegación (LoginSuccess).
 */
class LoginViewModel(
    /*
    Aqui conectamos el ViewModel con el Model
    El viewModel no sabe como se autentica el usuario, solo sabe que authRepository tiene el metodo para iniciar sesion
    */
    private val authRepository: AuthRepository = Repositorios.auth //
) : ViewModel() {

    // Estado mutable privado: solo el ViewModel puede modificar los datos de la UI
    private val _uiState = MutableStateFlow(LoginUiState())

    // Estado público de solo lectura: la Vista observa esta propiedad para redibujar la pantalla
    val uiState: StateFlow<LoginUiState> = _uiState.asStateFlow()

    private val _events = Channel<LoginEvent>(Channel.BUFFERED)
    val events = _events.receiveAsFlow()

    fun onEmailChange(value: String) {
        _uiState.update { it.copy(email = value, emailError = null) }
    }

    fun onPasswordChange(value: String) {
        _uiState.update { it.copy(password = value, passwordError = null) }
    }

    fun onTogglePasswordVisibility() {
        _uiState.update { it.copy(isPasswordVisible = !it.isPasswordVisible) }
    }

    fun onLoginClick() {
        // Obtiene el estado actual de la pantalla
        val state = _uiState.value
        // Si ya está procesando una solicitud, ignora clics repetidos
        if (state.isLoading) return

        // Limpia espacios en blanco del correo
        val email = state.email.trim()
        // Valida la casilla del correo (si está vacía o el formato es inválido)
        val emailError = when {
            email.isBlank() -> R.string.login_error_email_required
            !EMAIL_REGEX.matches(email) -> R.string.login_error_email_invalid
            else -> null
        }
        // Valida que la contraseña no esté vacía
        val passwordError =
            if (state.password.isBlank()) R.string.login_error_password_required else null

        // Si hay errores de validación local, los muestra en pantalla y detiene la ejecución
        if (emailError != null || passwordError != null) {
            _uiState.update { it.copy(emailError = emailError, passwordError = passwordError) }
            return
        }

        // Inicia una corrutina asíncrona vinculada al ciclo de vida del ViewModel
        viewModelScope.launch {
            // Muestra el indicador de carga (spinner) en la interfaz
            _uiState.update { it.copy(isLoading = true) }

            // Llamada asíncrona al repositorio de autenticación (Capa Model)
            val resultado = authRepository.iniciarSesion(email, state.password)

            // Oculta el indicador de carga al recibir la respuesta
            _uiState.update { it.copy(isLoading = false) }

            // Evalúa la respuesta devuelta por el servidor/repositorio
            when (resultado) {
                // Éxito: Emite un evento único para solicitar la navegación a la pantalla principal
                is ResultadoLogin.Exito -> {
                    _events.send(LoginEvent.LoginSuccess)
                }
                // Credenciales incorrectas: Muestra el mensaje de error correspondiente en la clave
                ResultadoLogin.CredencialesInvalidas -> {
                    _uiState.update {
                        it.copy(passwordError = R.string.login_error_credenciales_invalidas)
                    }
                }
                // Cuenta desactivada: Muestra el mensaje de error correspondiente en el correo
                ResultadoLogin.CuentaInactiva -> {
                    _uiState.update {
                        it.copy(emailError = R.string.login_error_cuenta_inactiva)
                    }
                }
            }
        }
    }

    private companion object {
        val EMAIL_REGEX = Regex("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")
    }
}
