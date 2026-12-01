package com.josemanuel.monera.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.josemanuel.monera.data.Criptomoneda
import com.josemanuel.monera.data.OperacionEntity
import com.josemanuel.monera.ui.theme.ColorCompra
import com.josemanuel.monera.ui.theme.ColorVenta
import com.josemanuel.monera.viewmodel.DetalleOperacionViewModel
import com.josemanuel.monera.viewmodel.DetalleUiState
import java.util.Locale

/*
 * PANTALLA DE DETALLE
 * Recibe el id que llega por la ruta "detalle/{operacionId}" y su propio ViewModel.
 * onVolver y onEditar son LAMBDAS (event hoisting): la pantalla no sabe navegar,
 * solo avisa de lo que ha pulsado el usuario. Quien navega es el NavHost de MainActivity.
 */
@Composable
fun DetalleOperacionScreen(
    operacionId: Int,
    viewModel: DetalleOperacionViewModel,
    onVolver: () -> Unit,
    onEditar: (Int) -> Unit
) {
    // LaunchedEffect ejecuta su bloque UNA vez al entrar en la pantalla (y otra vez solo si
    // cambiara operacionId). Si llamáramos a cargarDetalle directamente aquí, se ejecutaría
    // cada vez que Compose redibuja la pantalla.
    LaunchedEffect(operacionId) { viewModel.cargarDetalle(operacionId) }

    // Convertimos el StateFlow del ViewModel en estado de Compose: cuando cambie, se redibuja.
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        TextButton(onClick = onVolver) { Text("← Volver") }
        Spacer(modifier = Modifier.height(8.dp))

        // "when" sobre la sealed interface: un caso por cada estado posible
        when (val state = uiState) {
            is DetalleUiState.Cargando -> {
                Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator() // rueda de carga
                }
            }

            is DetalleUiState.Error -> {
                Text(text = state.mensaje, color = MaterialTheme.colorScheme.error)
            }

            is DetalleUiState.Exito -> {
                // Dentro de este caso Kotlin ya sabe que "state" es Exito, así que tiene .operacion
                val op = state.operacion

                TarjetaDetalle(operacion = op)

                Spacer(modifier = Modifier.height(16.dp))

                Row(modifier = Modifier.fillMaxWidth()) {
                    // Avisamos de que quieren editar ESTA operación pasando su id
                    OutlinedButton(
                        onClick = { onEditar(op.id) },
                        modifier = Modifier.weight(1f)
                    ) { Text("Editar") }

                    Spacer(modifier = Modifier.width(8.dp))

                    // Borramos y volvemos a la lista. El botón usa el color "error" del tema (rojo)
                    // para que se vea que es una acción peligrosa.
                    Button(
                        onClick = {
                            viewModel.eliminar(op)
                            onVolver()
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.error,
                            contentColor = MaterialTheme.colorScheme.onError
                        ),
                        modifier = Modifier.weight(1f)
                    ) { Text("Eliminar") }
                }
            }
        }
    }
}

/*
 * Card con todos los datos de la operación. La saco a una función aparte para que
 * DetalleOperacionScreen se lea mejor.
 */
@Composable
fun TarjetaDetalle(operacion: OperacionEntity) {

    // Mismo "find" seguro que en la lista: si no encuentra la cripto devuelve null en vez de cerrar la app
    val cripto = Criptomoneda.entries.find { it.name.equals(operacion.nombreCriptomoneda, ignoreCase = true) }
    val nombre = cripto?.nombre ?: operacion.nombreCriptomoneda
    val simbolo = cripto?.simbolo ?: ""

    // Formato español: "1.234,56 €"
    val localeEs = Locale.forLanguageTag("es-ES")
    val tipo = if (operacion.esVenta) "↗ Venta" else "↙ Compra"
    val colorTipo = if (operacion.esVenta) ColorVenta else ColorCompra

    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {

            // Cabecera: logo + nombre + tipo
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (cripto != null) {
                    LogoCripto(cripto = cripto, tamano = 48.dp) // reutilizado del formulario
                }
                Column(modifier = Modifier.padding(start = 16.dp)) {
                    Text(text = nombre, style = MaterialTheme.typography.headlineSmall)
                    Text(text = tipo, color = colorTipo, fontWeight = FontWeight.Medium)
                }
            }

            HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp)) // línea separadora

            // Una fila por dato. FilaDato evita repetir el mismo Row cuatro veces.
            FilaDato("Importe", String.format(localeEs, "%,.2f €", operacion.importeEuros))
            FilaDato("Precio por unidad", String.format(localeEs, "%,.2f €", operacion.precioUnidad))
            FilaDato("Unidades", String.format(localeEs, "%.6f %s", operacion.totalUnidades, simbolo))
            FilaDato("Fecha", formatearFecha(operacion.fecha)) // función que ya tenías en ListaOperacionesScreen
        }
    }
}

// Fila "Etiqueta ........ Valor": etiqueta a la izquierda en gris, valor a la derecha
@Composable
fun FilaDato(etiqueta: String, valor: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween // separa los dos textos a los extremos
    ) {
        Text(text = etiqueta, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(text = valor, fontWeight = FontWeight.Medium)
    }
}
