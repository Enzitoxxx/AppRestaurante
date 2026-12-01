package com.restaurant.app.ui.features.personal.form

import androidx.annotation.StringRes

sealed interface EmpleadoFormEvent {
    data object EmpleadoGuardado : EmpleadoFormEvent
    data object Volver : EmpleadoFormEvent
    data class MostrarMensaje(@StringRes val mensajeRes: Int) : EmpleadoFormEvent
    data class MostrarMensajeConAjustes(@StringRes val mensajeRes: Int) : EmpleadoFormEvent
}
