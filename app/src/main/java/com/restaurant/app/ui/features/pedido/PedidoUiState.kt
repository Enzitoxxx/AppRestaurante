package com.restaurant.app.ui.features.pedido

import com.restaurant.app.domain.model.Pedido

/** Estado de la pantalla de Pedidos. */
data class PedidoUiState(
    val pedidos: List<Pedido> = emptyList(),
    val nombresMesa: Map<String, String> = emptyMap(),       // mesaId -> "Mesa 03"
    val nombresEmpleados: Map<String, String> = emptyMap(),  // empleadoId -> "Camila Gómez"
    val filtro: FiltroPedido = FiltroPedido.ABIERTOS,
    val filtroFecha: FiltroFecha = FiltroFecha.TODAS,
    val busqueda: String = ""
) {
    fun nombreMesa(pedido: Pedido): String? = nombresMesa[pedido.mesaId]
    fun nombreCamarero(pedido: Pedido): String? = nombresEmpleados[pedido.empleadoId]

    /** Aplica el filtro de estado, filtro de fecha y la búsqueda por mesa o camarero; los más nuevos primero. */
    val pedidosFiltrados: List<Pedido>
        get() {
            val texto = busqueda.trim()
            val ahora = System.currentTimeMillis()
            return pedidos
                .filter { filtro.acepta(it) }
                .filter { filtroFecha.acepta(it, ahora) }
                .filter {
                    val mesaTexto = nombreMesa(it) ?: ""
                    val camareroTexto = nombreCamarero(it) ?: ""
                    texto.isEmpty() ||
                            mesaTexto.contains(texto, ignoreCase = true) ||
                            camareroTexto.contains(texto, ignoreCase = true)
                }
                .sortedByDescending { it.fecha }
        }

    /** Pedidos en curso (en preparación, listos o esperando la cuenta). */
    val cantidadAbiertos: Int
        get() = pedidos.count { it.estado.estaAbierto }
}
