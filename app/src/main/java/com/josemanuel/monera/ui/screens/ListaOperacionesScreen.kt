package com.josemanuel.monera.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Card
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.josemanuel.monera.data.Criptomoneda
import com.josemanuel.monera.data.OperacionEntity
import com.josemanuel.monera.viewmodel.OperacionViewModel
import androidx.compose.runtime.getValue
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.josemanuel.monera.R
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight

@Composable
fun PantallaPrincipal(viewModel: OperacionViewModel) {

    // Escucha la lista de Room; cada cambio redibuja la pantalla
    val operaciones by viewModel.listaOperaciones.collectAsStateWithLifecycle()

    LazyColumn(
        verticalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.padding(16.dp)
    ) {
        // Una tarjeta por operación; el ID identifica cada una
        items(operaciones, key = { it.id }) { operacion ->
            TarjetaOperacion(operacion = operacion)
        }
    }
}

@Composable
fun TarjetaOperacion(operacion: OperacionEntity) {

    // Recupera la cripto del enum a partir del texto guardado en Room
    val criptomoneda = Criptomoneda.valueOf(operacion.nombreCriptomoneda)

    Card(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Círculo con el color y la inicial de la cripto
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(criptomoneda.color),
                contentAlignment = Alignment.Center
            ) {
                Text(text = criptomoneda.simbolo.take(1), color = Color.White)
            }

            // Datos de la operación
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(start = 16.dp)
            ) {
                Text(text = criptomoneda.nombre)
                Text(text = "${operacion.totalUnidades} ${criptomoneda.simbolo}")
                Text(text = formatearFecha(operacion.fecha))
            }
            Text(text = "${operacion.importeEuros} €", style = MaterialTheme.typography.titleMedium)

            Spacer(modifier = Modifier.width(30.dp))

            IconButton(onClick = { }) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                    contentDescription = stringResource(R.string.ver_detalle)
                )
            }
        }
    }
}

// Convierte la fecha guardada en milisegundos a texto "dd/MM/yyyy"
fun formatearFecha(fecha: Long): String {
    val formato = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
    return formato.format(Date(fecha))
}


@Preview(showBackground = true)
@Composable
fun TarjetaOperacionPreview() {
    TarjetaOperacion(
        operacion = OperacionEntity(
            nombreCriptomoneda = "BITCOIN",
            importeEuros = 100.0,
            precioUnidad = 50000.0,
            fecha = 0L,
            esVenta = false,
            totalUnidades = 0.002
        )
    )
}

