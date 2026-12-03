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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.josemanuel.monera.data.OperacionEntity
import com.josemanuel.monera.viewmodel.DetalleOperacionViewModel
import com.josemanuel.monera.viewmodel.DetalleUiState

/*
 * PANTALLA DE DETALLE
 * Recibe el id que llega por la ruta "detalle/{operacionId}" y su propio ViewModel.
 * onVolver y onEditar son LAMBDAS (event hoisting): la pantalla no sabe navegar,
 * solo avisa de lo que ha pulsado el usuario. Quien navega es el NavHost de MainActivity.
 * CAMBIO (rediseño): el botón de texto "Volver" se ha quitado porque ahora hay una flecha
 * en la barra superior (MainActivity). onVolver se sigue usando después de eliminar.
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

    // NUEVO (rediseño): ¿está abierta la ventana de "¿Eliminar operación?"?
    // Empieza en false; el botón Eliminar la pone a true y la ventana la vuelve a false.
    var mostrarDialogo by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            // NUEVO: por si no cabe en pantallas bajas (tablet en horizontal)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 8.dp)
    ) {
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

                // NUEVO (rediseño): cabecera grande centrada (logo, nombre, tipo e importe)
                CabeceraDetalle(operacion = op)

                Spacer(modifier = Modifier.height(20.dp))

                TarjetaDetalle(operacion = op)

                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // Avisamos de que quieren editar ESTA operación pasando su id
                    OutlinedButton(
                        onClick = { onEditar(op.id) },
                        modifier = Modifier
                            .weight(1f)
                            .height(52.dp)
                    ) {
                        Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Editar")
                    }

                    // CAMBIO (rediseño): el botón Eliminar ya NO borra directamente: abre la
                    // ventana de confirmación. FilledTonalButton es un botón con fondo suave;
                    // le damos el rojo oscuro del tema (errorContainer) para que se note que es peligroso.
                    FilledTonalButton(
                        onClick = { mostrarDialogo = true },
                        colors = ButtonDefaults.filledTonalButtonColors(
                            containerColor = MaterialTheme.colorScheme.errorContainer,
                            contentColor = MaterialTheme.colorScheme.onErrorContainer
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .height(52.dp)
                    ) {
                        Icon(Icons.Default.Delete, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Eliminar")
                    }
                }

                // NUEVO (rediseño): ventana de confirmación (AlertDialog de Material 3).
                // Solo se dibuja mientras mostrarDialogo sea true.
                if (mostrarDialogo) {
                    AlertDialog(
                        // Pulsar fuera de la ventana o el botón atrás = cancelar
                        onDismissRequest = { mostrarDialogo = false },
                        title = { Text("¿Eliminar operación?") },
                        text = {
                            Text(
                                "Se borrará la ${if (op.esVenta) "venta" else "compra"} de " +
                                    "${formatearUnidades(op.totalUnidades)} ${buscarCripto(op.nombreCriptomoneda)?.simbolo ?: ""} " +
                                    "del ${formatearFecha(op.fecha)}. No se puede deshacer."
                            )
                        },
                        // Aquí SÍ borramos (lo que antes hacía el botón directamente) y volvemos
                        confirmButton = {
                            TextButton(onClick = {
                                mostrarDialogo = false
                                viewModel.eliminar(op)
                                onVolver()
                            }) {
                                Text("Eliminar", color = MaterialTheme.colorScheme.error)
                            }
                        },
                        dismissButton = {
                            TextButton(onClick = { mostrarDialogo = false }) { Text("Cancelar") }
                        }
                    )
                }
            }
        }
    }
}

/*
 * NUEVO (rediseño): parte de arriba del detalle, centrada.
 * Logo grande, "Bitcoin · BTC", pastilla Compra/Venta, importe en grande y unidades.
 */
@Composable
fun CabeceraDetalle(operacion: OperacionEntity) {
    val cripto = buscarCripto(operacion.nombreCriptomoneda) // función segura de ListaOperacionesScreen.kt
    val nombre = cripto?.nombre ?: operacion.nombreCriptomoneda
    val simbolo = cripto?.simbolo ?: ""
    val signoUnidades = if (operacion.esVenta) "−" else "+"

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        if (cripto != null) {
            LogoCripto(cripto = cripto, tamano = 72.dp) // reutilizado del formulario
        }
        Spacer(modifier = Modifier.height(10.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(text = nombre, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            Text(
                text = " · $simbolo",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Spacer(modifier = Modifier.height(8.dp))
        EtiquetaTipo(esVenta = operacion.esVenta) // la misma pastilla que en la lista
        Spacer(modifier = Modifier.height(10.dp))
        Text(text = formatearEuros(operacion.importeEuros), style = MaterialTheme.typography.displaySmall)
        Text(
            text = "$signoUnidades${formatearUnidades(operacion.totalUnidades)} $simbolo",
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

/*
 * Card con todos los datos de la operación. La saco a una función aparte para que
 * DetalleOperacionScreen se lea mejor.
 * CAMBIO (rediseño): el logo, el nombre y el importe pasan a la cabecera de arriba;
 * aquí quedan el resto de datos, separados por líneas finas.
 */
@Composable
fun TarjetaDetalle(operacion: OperacionEntity) {

    val simbolo = buscarCripto(operacion.nombreCriptomoneda)?.simbolo ?: ""

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp)
    ) {
        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)) {
            // Una fila por dato. FilaDato evita repetir el mismo Row varias veces.
            FilaDato("Precio por unidad", formatearEuros(operacion.precioUnidad))
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant) // línea separadora
            // CAMBIO (rediseño): mismo formato de unidades que en la lista (formatearUnidades)
            FilaDato("Unidades", "${formatearUnidades(operacion.totalUnidades)} $simbolo")
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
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
            .padding(vertical = 14.dp),
        horizontalArrangement = Arrangement.SpaceBetween // separa los dos textos a los extremos
    ) {
        Text(text = etiqueta, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(text = valor, fontWeight = FontWeight.SemiBold)
    }
}
