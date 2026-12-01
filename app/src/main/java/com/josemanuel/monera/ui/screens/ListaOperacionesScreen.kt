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
import androidx.compose.foundation.layout.height
import androidx.compose.ui.text.font.FontWeight
import com.josemanuel.monera.ui.theme.ColorCompra
import com.josemanuel.monera.ui.theme.ColorVenta
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.josemanuel.monera.data.Criptomoneda
import com.josemanuel.monera.data.OperacionEntity
import com.josemanuel.monera.viewmodel.OperacionViewModel
import androidx.compose.runtime.getValue
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.tooling.preview.Preview
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
// CAMBIO: onOperacionClick es una lambda que recibe el id pulsado (event hoisting).
// La lista no navega: solo avisa "han pulsado la operación X" y el NavHost decide qué hacer.
fun PantallaPrincipal(viewModel: OperacionViewModel, onOperacionClick: (Int) -> Unit) {

    // Escucha la lista de Room; cada cambio redibuja la pantalla
    val operaciones by viewModel.listaOperaciones.collectAsStateWithLifecycle()

    LazyColumn(
        verticalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.padding(16.dp)
    ) {
        // Una tarjeta por operación; el ID identifica cada una
        items(operaciones, key = { it.id }) { operacion ->
            // Cuando se pulse la tarjeta, avisamos hacia arriba con el id de ESTA operación
            TarjetaOperacion(operacion = operacion, onClick = { onOperacionClick(operacion.id) })
        }
    }
}

@Composable
// CAMBIO: onClick es lo que pasa al pulsar la tarjeta. Por defecto {} (no hace nada),
// así la Preview sigue funcionando sin tener que pasarle nada.
fun TarjetaOperacion(operacion: OperacionEntity, onClick: () -> Unit = {}) {

    // CAMBIO (seguro): antes era Criptomoneda.valueOf(...), que CIERRA la app si el texto
    // guardado no coincide exactamente con un valor del enum (p. ej. "bitcoin").
    // find {} recorre la lista de criptos y devuelve null si no encuentra ninguna.
    val criptomoneda = Criptomoneda.entries.find {
        it.name.equals(operacion.nombreCriptomoneda, ignoreCase = true) ||
            it.nombre.equals(operacion.nombreCriptomoneda, ignoreCase = true)
    }
    // Si no se encuentra, mostramos el texto tal cual se guardó
    val nombre = criptomoneda?.nombre ?: operacion.nombreCriptomoneda
    val simbolo = criptomoneda?.simbolo ?: ""

    // Formato español: "1.234,50 €" (punto de miles y coma decimal)
    val localeEs = Locale.forLanguageTag("es-ES")
    val importeTexto = String.format(localeEs, "%,.2f €", operacion.importeEuros)
    val cantidadTexto = String.format(localeEs, "%.3f", operacion.totalUnidades)

    // Compra: flecha que "entra" (↙) en azul. Venta: flecha que "sale" (↗) en verde azulado.
    // Los colores están definidos en ui/theme/Color.kt
    val flecha = if (operacion.esVenta) "↗" else "↙"
    val tipo = if (operacion.esVenta) "Venta" else "Compra"
    val colorTipo = if (operacion.esVenta) ColorVenta else ColorCompra

    // CAMBIO: variante 1 del mockup ("Dos líneas"). Se quita la flecha ">" de la derecha
    // porque será toda la tarjeta la que se pulse para ir al detalle.
    // CAMBIO: Card(onClick = ...) hace que toda la tarjeta sea pulsable (con efecto de pulsación)
    Card(onClick = onClick, modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Logo de 48dp: reutilizamos LogoCripto (definido en FormularioNuevaOperacionScreen.kt)
            // para que el logo sea igual en el formulario y en la lista.
            if (criptomoneda != null) {
                LogoCripto(cripto = criptomoneda, tamano = 48.dp)
            } else {
                // Cripto desconocida: círculo gris con "?"
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(Color.Gray),
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = "?", color = Color.White)
                }
            }

            Column(
                modifier = Modifier
                    .weight(1f) // ocupa todo el ancho que sobra tras el logo
                    .padding(start = 16.dp)
            ) {
                // LÍNEA 1: nombre a la izquierda, importe a la derecha
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = nombre,
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.weight(1f) // empuja el importe hacia la derecha
                    )
                    Text(
                        text = importeTexto,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(modifier = Modifier.height(4.dp))

                // LÍNEA 2: "↙ Compra · 0,002 BTC" a la izquierda, fecha a la derecha
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "$flecha $tipo",
                        color = colorTipo,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Medium
                    )
                    Text(
                        text = " · $cantidadTexto $simbolo",
                        style = MaterialTheme.typography.bodyMedium,
                        // Color gris del tema, para que sea información secundaria
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        text = formatearFecha(operacion.fecha),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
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

