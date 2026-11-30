package com.restaurant.app.ui.navigation

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import com.restaurant.app.core.designsystem.NavegacionItem
import com.restaurant.app.ui.features.carta.CartaScreen
import com.restaurant.app.ui.features.categoria.CategoriaScreen
import com.restaurant.app.ui.features.categoria.form.CategoriaFormScreen
import com.restaurant.app.ui.features.recuperarcontrasena.RecuperarContrasenaScreen
import com.restaurant.app.ui.features.home.HomeScreen
import com.restaurant.app.ui.features.login.LoginScreen
import com.restaurant.app.ui.features.mas.MasScreen
import com.restaurant.app.ui.features.mesa.MesaFormScreen
import com.restaurant.app.ui.features.personal.PersonalScreen
import com.restaurant.app.ui.features.personal.asignacion.AsignacionMesasScreen
import com.restaurant.app.ui.features.personal.form.EmpleadoFormScreen
import com.restaurant.app.ui.features.personal.mapa.MapaEquipoScreen
import com.restaurant.app.ui.features.producto.ProductoScreen
import com.restaurant.app.ui.features.registro.RegistroScreen
import com.restaurant.app.ui.features.salon.SalonScreen
import com.restaurant.app.ui.features.splash.SplashScreen
import com.restaurant.app.ui.features.pedido.PedidoScreen
import com.restaurant.app.ui.features.pedido.detalle.DetallePedidoScreen

/*
   NAVIGATION 3 y BACKSTACK :

   1. Navigation 3 (Jetpack Navigation 3 - Type-Safe Navigation):
      Es la librería oficial más reciente de Google para manejar navegación en Jetpack Compose.
      A diferencia de las versiones viejas que usaban textos ("routes") propensos a errores,
      Navigation 3 usa objetos tipados de Kotlin (Screen.Login, Screen.Carta, Screen.ProductoForm).
      Si cambias el nombre o propiedad de una pantalla, el compilador de Kotlin te avisa inmediatamente antes de ejecutar la app.

   2. backStack (Pila de Navegación / Historial):
      funciona exactamente como una pila de cartas (LIFO: Last In, First Out) que guarda la historia de pantallas que el usuario tiene abiertas.
      Las operacion del BackStack son:
      - backStack.add(Screen.X): Agrega/Apila una nueva pantalla arriba.
      - backStack.removeLastOrNull(): Quita la pantalla actual para volver a la anterior.
      - backStack.clear(): Vacía todo el historial (ej: al hacer Login para no regresar atrás).
*/

@Composable
fun AppNavHost() {
    /*
        rememberNavBackStack: funcion composable de navigation3. crea, guarda y recuerda el historial de pantallas
            Soporta rotaciones de pantallas.
            Maneja la pila BackStack de forma automática: Funciona como una lista Kotlin mutable en la que puedes agregar (.add()), quitar (.removeLastOrNull()) o limpiar (.clear()) pantallas tipadas.
    */

    val backStack = rememberNavBackStack(Screen.Splash)

    NavDisplay(
        backStack = backStack,
        onBack = {
            if (backStack.size > 1) {
                backStack.removeLastOrNull()
            }
        },
        entryDecorators = listOf(
            rememberSaveableStateHolderNavEntryDecorator(),
            rememberViewModelStoreNavEntryDecorator()
        ),

        // entryProvider es el encargado de crear las pantallas
        entryProvider = entryProvider {
            // Pantalla Splash
            entry<Screen.Splash> {
                SplashScreen(
                    onNavegarALogin = {
                        backStack.add(Screen.Login)
                        backStack.remove(Screen.Splash)
                    },
                    onNavegarAHome = {
                        backStack.clear()
                        backStack.add(Screen.Home)
                    }
                )
            }

            // Pantalla Login
            entry<Screen.Login> {
                LoginScreen(
                    onLoginSuccess = {
                        backStack.clear()               // No se vuelve al Login con "atrás"
                        backStack.add(Screen.Home)
                    },
                    onRegisterClick = { backStack.add(Screen.Registro) },
                    onForgotPasswordClick = { backStack.add(Screen.RecuperarContrasena) }
                )
            }

            // Pantalla Home / Dashboard del administrador
            entry<Screen.Home> {
                HomeScreen(
                    // Maneja las opciones seleccionadas en la barra de navegación
                    onNavegarA = { item ->
                        when (item) {
                            NavegacionItem.Carta -> backStack.add(Screen.Carta)
                            NavegacionItem.Salon -> backStack.add(Screen.Salon)
                            NavegacionItem.Personal -> backStack.add(Screen.Personal)
                            NavegacionItem.Mas -> backStack.add(Screen.Mas)
                            NavegacionItem.Inicio -> { /* Ya estamos en Home */ }
                        }
                    }
                )
            }

            // Pantalla Registro de Usuario
            entry<Screen.Registro> {
                RegistroScreen(
                    onRegistroSuccess = {
                        backStack.clear()
                        backStack.add(Screen.Home)
                    },
                    onLoginClick = {
                        backStack.removeLastOrNull()
                    }
                )
            }

            // Pantalla Recuperar Contraseña
            entry<Screen.RecuperarContrasena> {
                RecuperarContrasenaScreen(
                    onBackClick = { backStack.removeLastOrNull() },
                    onEmailSent = { backStack.removeLastOrNull() }
                )
            }

            // Pantalla Carta & Menú
            entry<Screen.Carta> {
                CartaScreen(
                    onAgregarProductoClick = {
                        backStack.add(Screen.ProductoForm()) // Navega a Alta
                    },
                    onEditarProductoClick = { producto ->
                        backStack.add(Screen.ProductoForm(productoId = producto.id)) // Navega a Edición
                    },
                    onNavegarA = { item ->
                        when (item) {
                            NavegacionItem.Salon -> backStack.add(Screen.Salon)
                            NavegacionItem.Personal -> backStack.add(Screen.Personal)
                            NavegacionItem.Mas -> backStack.add(Screen.Mas)
                            NavegacionItem.Inicio -> backStack.add(Screen.Home)
                            NavegacionItem.Carta -> { /* Ya estamos aquí */ }
                        }
                    }
                )
            }

            // Pantalla Alta / Edición de Producto
            entry<Screen.ProductoForm> { key ->
                ProductoScreen(
                    productoId = key.productoId,
                    onVolverClick = { backStack.removeLastOrNull() },
                    onProductoGuardado = { backStack.removeLastOrNull() }
                )
            }

            // Pantalla Mapa del Salón
            entry<Screen.Salon> {
                SalonScreen(
                    onMesaClick = { mesa ->
                        // Al tocar mesa, si tiene pedido abierto SalonScreen emite SalonEvent.AbrirDetallePedido
                    },
                    onAbrirDetallePedido = { pedidoId ->
                        backStack.add(Screen.DetallePedido(pedidoId = pedidoId))
                    },
                    onEditarMesaClick = { mesa ->
                        backStack.add(Screen.MesaForm(mesaId = mesa.id)) // Editar mesa
                    },
                    onNuevaMesaClick = {
                        backStack.add(Screen.MesaForm()) // Alta mesa
                    },
                    onNavegarA = { item ->
                        when (item) {
                            NavegacionItem.Carta -> backStack.add(Screen.Carta)
                            NavegacionItem.Personal -> backStack.add(Screen.Personal)
                            NavegacionItem.Mas -> backStack.add(Screen.Mas)
                            NavegacionItem.Inicio -> backStack.add(Screen.Home)
                            NavegacionItem.Salon -> { /* Ya estamos aquí */ }
                        }
                    }
                )
            }

            // Pantalla Configuración de Mesa
            entry<Screen.MesaForm> { key ->
                MesaFormScreen(
                    mesaId = key.mesaId,
                    onVolverClick = { backStack.removeLastOrNull() },
                    onMesaGuardada = { backStack.removeLastOrNull() }
                )
            }

            // Pantalla Equipo de Trabajo (Personal)
            entry<Screen.Personal> {
                PersonalScreen(
                    onAgregarEmpleadoClick = {
                        backStack.add(Screen.EmpleadoForm()) // Navega a Alta Empleado
                    },
                    onEditarEmpleadoClick = { empleado ->
                        backStack.add(Screen.EmpleadoForm(empleadoId = empleado.id)) // Navega a Editar Datos Empleado
                    },
                    onAsignarMesasClick = { empleado ->
                        backStack.add(Screen.AsignacionMesas(empleadoId = empleado.id))
                    },
                    onVerMapaClick = {
                        backStack.add(Screen.MapaEquipo)
                    },
                    onNavegarA = { item ->
                        when (item) {
                            NavegacionItem.Carta -> backStack.add(Screen.Carta)
                            NavegacionItem.Salon -> backStack.add(Screen.Salon)
                            NavegacionItem.Mas -> backStack.add(Screen.Mas)
                            NavegacionItem.Inicio -> backStack.add(Screen.Home)
                            NavegacionItem.Personal -> { /* Ya estamos aquí */ }
                        }
                    }
                )
            }

            // Pantalla Mapa del Equipo
            entry<Screen.MapaEquipo> {
                MapaEquipoScreen(
                    onVolverClick = { backStack.removeLastOrNull() },
                    onEditarEmpleadoClick = { empleadoId ->
                        backStack.add(Screen.EmpleadoForm(empleadoId = empleadoId))
                    }
                )
            }

            // Pantalla Alta / Edición de Empleado
            entry<Screen.EmpleadoForm> { key ->
                EmpleadoFormScreen(
                    empleadoId = key.empleadoId,
                    onVolverClick = { backStack.removeLastOrNull() },
                    onEmpleadoGuardado = { backStack.removeLastOrNull() }
                )
            }

            // Pantalla Asignación de Mesas a Camarero/Mozo
            entry<Screen.AsignacionMesas> { key ->
                AsignacionMesasScreen(
                    empleadoId = key.empleadoId,
                    onVolverClick = { backStack.removeLastOrNull() },
                    onAsignacionGuardada = { backStack.removeLastOrNull() }
                )
            }

            // Pantalla Menú Más
            entry<Screen.Mas> {
                MasScreen(
                    onPedidosClick = { backStack.add(Screen.Pedidos) },
                    onCategoriasClick = { backStack.add(Screen.Categorias) },
                    onSesionCerrada = {
                        // TODO: llamar a AuthRepository.cerrarSesion() cuando exista
                        backStack.clear()
                        backStack.add(Screen.Login)
                    },
                    onNavegarA = { item ->
                        when (item) {
                            NavegacionItem.Inicio -> backStack.add(Screen.Home)
                            NavegacionItem.Salon -> backStack.add(Screen.Salon)
                            NavegacionItem.Carta -> backStack.add(Screen.Carta)
                            NavegacionItem.Personal -> backStack.add(Screen.Personal)
                            NavegacionItem.Mas -> { /* Ya estamos aquí */ }
                        }
                    }
                )
            }

            // Pantalla Categorías (Lista)
            entry<Screen.Categorias> {
                CategoriaScreen(
                    onNuevaCategoriaClick = { backStack.add(Screen.CategoriaForm()) },
                    onEditarCategoriaClick = { id -> backStack.add(Screen.CategoriaForm(categoriaId = id)) },
                    onNavegarA = { item ->
                        when (item) {
                            NavegacionItem.Inicio -> backStack.add(Screen.Home)
                            NavegacionItem.Salon -> backStack.add(Screen.Salon)
                            NavegacionItem.Carta -> backStack.add(Screen.Carta)
                            NavegacionItem.Personal -> backStack.add(Screen.Personal)
                            NavegacionItem.Mas -> backStack.removeLastOrNull()
                        }
                    }
                )
            }

            // Pantalla Alta / Edición de Categoría
            entry<Screen.CategoriaForm> { key ->
                CategoriaFormScreen(
                    categoriaId = key.categoriaId,
                    onVolverClick = { backStack.removeLastOrNull() },
                    onCategoriaGuardada = { backStack.removeLastOrNull() }
                )
            }

            // Pantalla Gestión de Pedidos
            entry<Screen.Pedidos> {
                PedidoScreen(
                    onPedidoClick = { pedido ->
                        backStack.add(Screen.DetallePedido(pedidoId = pedido.id))
                    },
                    onNavegarA = { item ->
                        when (item) {
                            NavegacionItem.Inicio -> backStack.add(Screen.Home)
                            NavegacionItem.Salon -> backStack.add(Screen.Salon)
                            NavegacionItem.Carta -> backStack.add(Screen.Carta)
                            NavegacionItem.Personal -> backStack.add(Screen.Personal)
                            NavegacionItem.Mas -> backStack.removeLastOrNull()
                        }
                    }
                )
            }

            entry<Screen.DetallePedido> { key ->
                DetallePedidoScreen(
                    pedidoId = key.pedidoId,
                    onVolverClick = { backStack.removeLastOrNull() },
                    onPedidoFinalizado = { backStack.removeLastOrNull() }
                )
            }


        }
    )
}
