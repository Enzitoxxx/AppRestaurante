package com.restaurant.app.ui.navigation

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

@Serializable
sealed interface Screen : NavKey {

    @Serializable
    data object Splash : Screen

    @Serializable
    data object Login : Screen

    @Serializable
    data object Registro : Screen

    @Serializable
    data object RecuperarContrasena : Screen

    @Serializable
    data object Home : Screen

    @Serializable
    data object Mas : Screen

    @Serializable
    data object Categorias : Screen

    @Serializable
    data class CategoriaForm(
        val categoriaId: String? = null
    ) : Screen

    @Serializable
    data object Carta : Screen

    @Serializable
    data class ProductoForm(
        val productoId: String? = null
    ) : Screen

    @Serializable
    data object Salon : Screen

    @Serializable
    data object Personal : Screen

    @Serializable
    data object MapaEquipo : Screen

    @Serializable
    data class MesaForm(
        val mesaId: String? = null
    ) : Screen

    @Serializable
    data class EmpleadoForm(
        val empleadoId: String? = null
    ) : Screen

    @Serializable
    data class AsignacionMesas(
        val empleadoId: String
    ) : Screen

    @Serializable
    data object Pedidos : Screen

    @Serializable
    data class DetallePedido(
        val pedidoId: String
    ) : Screen
}
