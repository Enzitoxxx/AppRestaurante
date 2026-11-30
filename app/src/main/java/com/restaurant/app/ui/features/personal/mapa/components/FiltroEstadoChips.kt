package com.restaurant.app.ui.features.personal.mapa.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.restaurant.app.R
import com.restaurant.app.ui.features.personal.mapa.FiltroEstadoEmpleado

@Composable
fun FiltroEstadoChips(
    filtroSeleccionado: FiltroEstadoEmpleado,
    onFiltroSelected: (FiltroEstadoEmpleado) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        FiltroEstadoEmpleado.entries.forEach { filtro ->
            val isSelected = filtro == filtroSeleccionado
            val textoRes = when (filtro) {
                FiltroEstadoEmpleado.TODOS -> R.string.filtro_estado_todos
                FiltroEstadoEmpleado.ACTIVOS -> R.string.filtro_estado_activos
                FiltroEstadoEmpleado.INACTIVOS -> R.string.filtro_estado_inactivos
            }

            FilterChip(
                selected = isSelected,
                onClick = { onFiltroSelected(filtro) },
                label = { Text(text = stringResource(textoRes)) },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = MaterialTheme.colorScheme.primary,
                    selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                )
            )
        }
    }
}
