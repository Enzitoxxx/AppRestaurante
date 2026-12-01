package com.restaurant.app.ui.features.personal.form

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Badge
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.restaurant.app.R
import com.restaurant.app.core.designsystem.PrimaryButton
import com.restaurant.app.ui.features.personal.form.components.CredencialesCard
import com.restaurant.app.ui.features.personal.form.components.EmpleadoActivoCard
import com.restaurant.app.ui.features.personal.form.components.EmpleadoFormFields
import com.restaurant.app.ui.features.personal.form.components.EmpleadoFormHeader
import com.restaurant.app.ui.theme.AppTheme

/**
 * PANTALLA ALTA / EDICIÓN DE EMPLEADO (Stateful Composable).
 * Conectada al EmpleadoFormViewModel: gestiona el formulario y escucha eventos de guardado,
 * errores de GPS/geocodificación o redirección a ajustes del sistema.
 */
@Composable
fun EmpleadoFormScreen(
    empleadoId: String? = null,
    onVolverClick: () -> Unit,
    onEmpleadoGuardado: () -> Unit,
    viewModel: EmpleadoFormViewModel = viewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val concedido = permissions[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
                permissions[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        if (concedido) {
            viewModel.onResultadoPermiso(concedido = true)
        } else {
            val activity = context as? Activity
            val esPermanente = activity != null &&
                    !ActivityCompat.shouldShowRequestPermissionRationale(activity, Manifest.permission.ACCESS_FINE_LOCATION) &&
                    !ActivityCompat.shouldShowRequestPermissionRationale(activity, Manifest.permission.ACCESS_COARSE_LOCATION)
            viewModel.onResultadoPermiso(concedido = false, esPermanente = esPermanente)
        }
    }

    val onUsarUbicacionClick = {
        val tieneFina = ContextCompat.checkSelfPermission(
            context, Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        val tieneAproximada = ContextCompat.checkSelfPermission(
            context, Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED

        if (tieneFina || tieneAproximada) {
            viewModel.onUsarUbicacionActualClick()
        } else {
            permissionLauncher.launch(
                arrayOf(
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                )
            )
        }
    }

    LaunchedEffect(empleadoId) {
        if (empleadoId != null) viewModel.cargarEmpleado(empleadoId)
    }

    LaunchedEffect(Unit) {
        viewModel.events.collect { event ->
            when (event) {
                EmpleadoFormEvent.EmpleadoGuardado -> onEmpleadoGuardado()
                EmpleadoFormEvent.Volver -> onVolverClick()
                is EmpleadoFormEvent.MostrarMensaje -> {
                    snackbarHostState.showSnackbar(context.resources.getString(event.mensajeRes))
                }
                is EmpleadoFormEvent.MostrarMensajeConAjustes -> {
                    val resultado = snackbarHostState.showSnackbar(
                        message = context.resources.getString(event.mensajeRes),
                        actionLabel = context.resources.getString(R.string.ubicacion_error_permiso_ajustes),
                        duration = SnackbarDuration.Long
                    )
                    if (resultado == SnackbarResult.ActionPerformed) {
                        val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                            data = Uri.fromParts("package", context.packageName, null)
                        }
                        context.startActivity(intent)
                    }
                }
            }
        }
    }

    EmpleadoFormContent(
        state = state,
        onNombreChange = viewModel::onNombreChange,
        onTelefonoChange = viewModel::onTelefonoChange,
        onCorreoChange = viewModel::onCorreoChange,
        onDireccionChange = viewModel::onDireccionChange,
        onBuscarCoordenadasClick = viewModel::onBuscarCoordenadasClick,
        onUsarUbicacionActualClick = onUsarUbicacionClick,
        onRolChange = viewModel::onRolChange,
        onTurnoChange = viewModel::onTurnoChange,
        onAsignacionChange = viewModel::onAsignacionChange,
        onActivoChange = viewModel::onActivoChange,
        onVolverClick = viewModel::onVolverClick,
        onGuardarClick = viewModel::onGuardarClick,
        snackbarHostState = snackbarHostState
    )
}

/**
 * CONTENIDO VISUAL DEL FORMULARIO DE EMPLEADO (Stateless Composable).
 * Sin ViewModel: fácil de probar e inspeccionar en la vista previa.
 */
@Composable
fun EmpleadoFormContent(
    state: EmpleadoFormUiState,
    onNombreChange: (String) -> Unit,
    onTelefonoChange: (String) -> Unit,
    onCorreoChange: (String) -> Unit,
    onDireccionChange: (String) -> Unit = {},
    onBuscarCoordenadasClick: () -> Unit = {},
    onUsarUbicacionActualClick: () -> Unit = {},
    onRolChange: (String) -> Unit,
    onTurnoChange: (String) -> Unit = {},
    onAsignacionChange: (String) -> Unit = {},
    onActivoChange: (Boolean) -> Unit = {},
    onVolverClick: () -> Unit,
    onGuardarClick: () -> Unit,
    snackbarHostState: SnackbarHostState = remember { SnackbarHostState() },
    modifier: Modifier = Modifier
) {
    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = maxHeight)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.Top
        ) {
            // 1. Encabezado "← Registrar Empleado"
            EmpleadoFormHeader(
                esEdicion = state.esEdicion,
                onVolverClick = onVolverClick
            )

            Spacer(Modifier.height(20.dp))

            // 2. Campos del Formulario (Nombre, Teléfono, Correo, Dirección, Coordenadas, Rol, Turno, Asignación)
            EmpleadoFormFields(
                state = state,
                onNombreChange = onNombreChange,
                onTelefonoChange = onTelefonoChange,
                onCorreoChange = onCorreoChange,
                onDireccionChange = onDireccionChange,
                onBuscarCoordenadasClick = onBuscarCoordenadasClick,
                onUsarUbicacionActualClick = onUsarUbicacionActualClick,
                onRolChange = onRolChange,
                onTurnoChange = onTurnoChange,
                onAsignacionChange = onAsignacionChange
            )
            // Interruptor Activo: solo al editar
            if (state.esEdicion) {
                Spacer(Modifier.height(16.dp))
                EmpleadoActivoCard(
                    activo = state.estaActivo,
                    onActivoChange = onActivoChange
                )
            }

            Spacer(Modifier.height(20.dp))

            // 3. Botón Principal "Registrar empleado" (Reutilizando PrimaryButton)
            PrimaryButton(
                text = stringResource(R.string.empleado_form_boton_guardar),
                onClick = onGuardarClick,
                isLoading = state.estaCargando,
                trailingIcon = Icons.Outlined.Badge
            )

            Spacer(Modifier.height(20.dp))

            // 4. Tarjeta Verde con Credenciales Temporales Generadas
            CredencialesCard(
                usuario = state.usuarioGenerado,
                claveTemporal = state.claveTemporalGenerada
            )
        }

        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 16.dp)
        )
    }
}

/** Previsualización en tiempo de diseño en Android Studio. */
@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun EmpleadoFormScreenPreview() {
    AppTheme {
        EmpleadoFormContent(
            state = EmpleadoFormUiState(
                nombre = "Camila Gómez",
                telefono = "+54 9 11 2345-6789",
                correo = "camila@labuenamesa.com.ar",
                direccion = "Av. Corrientes 1234, CABA",
                latitud = -34.6037,
                longitud = -58.3816,
                rol = "Camarero / Mozo",
                turno = "Turno Noche",
                asignacion = "Salón Principal",
                usuarioGenerado = "camila.gomez",
                claveTemporalGenerada = "Mesa2026!"
            ),
            onNombreChange = {},
            onTelefonoChange = {},
            onCorreoChange = {},
            onRolChange = {},
            onTurnoChange = {},
            onAsignacionChange = {},
            onVolverClick = {},
            onGuardarClick = {}
        )
    }
}
