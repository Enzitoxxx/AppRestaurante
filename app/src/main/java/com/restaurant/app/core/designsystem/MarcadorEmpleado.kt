package com.restaurant.app.core.designsystem

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.restaurant.app.ui.theme.AppTheme

/*
 * COMPOSABLE REUTILIZABLE DE MARCADOR PARA MAPAS (MarcadorEmpleado).
 *
 * Renderiza un marcador de mapa con forma de pin que muestra las iniciales del empleado en su centro.
 * El color varía según el estado del empleado:
 * - Seleccionado: Color primario del tema (Terracota).
 * - Activo (no seleccionado): Marrón (#8B5E34).
 * - Inactivo: Gris.
 * El tamaño aumenta cuando está seleccionado.
 */
@Composable
fun MarcadorEmpleado(
    iniciales: String,
    nombre: String,
    seleccionado: Boolean,
    estaActivo: Boolean,
    onClick: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val colorFondoPin = when {
        seleccionado -> MaterialTheme.colorScheme.primary
        estaActivo -> Color(0xFF8B5E34)
        else -> Color(0xFF757575)
    }

    val tamanoCirculo by animateDpAsState(
        targetValue = if (seleccionado) 48.dp else 38.dp,
        label = "TamanoPin"
    )

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
            .semantics {
                contentDescription = "Marcador de $nombre"
            }
            .clickable(onClick = onClick)
    ) {
        Box(
            modifier = Modifier
                .size(tamanoCirculo)
                .clip(CircleShape)
                .background(colorFondoPin),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = iniciales,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                fontSize = if (seleccionado) 16.sp else 13.sp,
                color = Color.White
            )
        }

        Canvas(
            modifier = Modifier
                .size(width = 12.dp, height = 8.dp)
                .offset(y = (-2).dp)
        ) {
            val path = Path().apply {
                moveTo(0f, 0f)
                lineTo(size.width, 0f)
                lineTo(size.width / 2, size.height)
                close()
            }
            drawPath(path = path, color = colorFondoPin)
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun MarcadorEmpleadoPreview() {
    AppTheme {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            MarcadorEmpleado(
                iniciales = "CG",
                nombre = "Camila Gómez",
                seleccionado = true,
                estaActivo = true
            )
            Spacer(Modifier.width(16.dp))
            MarcadorEmpleado(
                iniciales = "LA",
                nombre = "Lisandro Aráoz",
                seleccionado = false,
                estaActivo = true
            )
            Spacer(Modifier.width(16.dp))
            MarcadorEmpleado(
                iniciales = "CP",
                nombre = "Carlos Paz",
                seleccionado = false,
                estaActivo = false
            )
        }
    }
}
