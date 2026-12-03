package com.josemanuel.monera.ui.screens

import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenu
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.josemanuel.monera.data.Criptomoneda
import com.josemanuel.monera.viewmodel.OperacionViewModel
import java.text.SimpleDateFormat
import java.util.Locale

// CAMBIO (rediseño): nuevo parámetro onMensaje. Antes el formulario mostraba un Toast;
// ahora avisa con un Snackbar de Material 3, que vive en el Scaffold de MainActivity.
// El formulario solo dice QUÉ texto enseñar y MainActivity lo muestra (event hoisting).
// Por defecto {} para que funcione aunque no se lo pasen (por ejemplo en una Preview).
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FormularioNuevaOperacion(
    modifier: Modifier = Modifier,
    viewModel: OperacionViewModel,
    onMensaje: (String) -> Unit = {}
) {

    var importeEuros by remember { mutableStateOf("")}
    var precioUnidad by remember { mutableStateOf("")}
    var fecha by remember { mutableStateOf("")}
    var esVenta by remember { mutableStateOf(false)}
    var criptoSeleccionada by remember { mutableStateOf(Criptomoneda.entries.first())}
    //entries es la lista de todos los valores del enum
    var menuAbierto by remember { mutableStateOf(false) }

    val formularioValido = importeEuros.isNotBlank() && precioUnidad.isNotBlank()

    // NUEVO (rediseño): para el aviso "Vas a comprar X BTC" convertimos los textos a número
    // MIENTRAS el usuario escribe. Como importeEuros y precioUnidad son estado, cada tecla
    // redibuja la pantalla y el cálculo se actualiza solo.
    // toDoubleOrNull() devuelve null si el texto todavía no es un número (p. ej. "12,").
    val importeNumero = importeEuros.replace(',', '.').toDoubleOrNull()
    val precioNumero = precioUnidad.replace(',', '.').toDoubleOrNull()

    Column(
        modifier = modifier
            .fillMaxSize()
            // NUEVO (rediseño): verticalScroll deja desplazar el formulario si no cabe
            // (por ejemplo en la tablet en horizontal o con el teclado abierto).
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        // NUEVO: el mismo hueco entre todos los campos, sin tener que poner Spacer en cada uno
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {

        ExposedDropdownMenuBox(
            expanded = menuAbierto,
            onExpandedChange = { menuAbierto = it }
        ) {
            OutlinedTextField(
                value = criptoSeleccionada.nombre,
                onValueChange = {},
                readOnly = true,
                label = { Text("Criptomoneda") },
                leadingIcon = {
                    LogoCripto(criptoSeleccionada, 32.dp)
                },
                // NUEVO (rediseño): el símbolo (BTC) se ve al lado del nombre, en gris
                suffix = { Text(criptoSeleccionada.simbolo, color = MaterialTheme.colorScheme.onSurfaceVariant) },
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = menuAbierto) },
                // NUEVO (rediseño): esquinas más redondeadas, como el resto de la app
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable)
                    .fillMaxWidth()
            )
            ExposedDropdownMenu(
                expanded = menuAbierto,
                onDismissRequest = { menuAbierto = false }
            ) {
                Criptomoneda.entries.forEach { cripto ->
                    DropdownMenuItem(
                        leadingIcon = { LogoCripto(cripto) },
                        text = { Text(cripto.nombre) },
                        trailingIcon = { Text(cripto.simbolo) },
                        onClick = {
                            criptoSeleccionada = cripto
                            menuAbierto = false
                        }
                    )
                }
            }
        }

        // CAMBIO (rediseño): el importe ahora va solo, a todo el ancho y con letra GRANDE,
        // porque es el dato más importante de la operación.
        OutlinedTextField(
            value = importeEuros,
            onValueChange = {importeEuros = it},
            label = { Text(text = "Importe")},
            placeholder = { Text("0,00", style = MaterialTheme.typography.headlineMedium) },
            // textStyle cambia el tamaño de lo que se escribe (headlineMedium está en Type.kt)
            textStyle = MaterialTheme.typography.headlineMedium,
            // suffix pone el "€" a la derecha del número, siempre visible
            suffix = { Text("€", style = MaterialTheme.typography.headlineSmall, color = MaterialTheme.colorScheme.onSurfaceVariant) },
            // NUEVO: abre el teclado numérico en vez del de letras
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            singleLine = true,
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth()
        )

        // CAMBIO (rediseño): precio y fecha comparten fila (antes eran importe y precio)
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {

            OutlinedTextField(
                value = precioUnidad,
                onValueChange = {precioUnidad = it},
                label = { Text(text = "Precio unidad (€)")},
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                // CORREGIDO: dentro de un Row, fillMaxWidth hacía que este campo ocupara
                // todo el ancho y el otro no se viera. weight(1f) reparte el ancho a partes iguales.
                modifier = Modifier.weight(1f)
            )

            OutlinedTextField(
                value = fecha,
                onValueChange = {fecha = it},
                label = { Text(text = "Fecha")},
                // NUEVO: el formato se ve como pista gris mientras el campo está vacío
                placeholder = { Text("dd/MM/aaaa") },
                // NUEVO: icono de calendario (decorativo, solo ayuda a reconocer el campo)
                trailingIcon = { Icon(Icons.Default.DateRange, contentDescription = null) },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.weight(1f)
            )
        }

        // CAMBIO (rediseño): el Checkbox va dentro de una Card con una explicación debajo.
        // Card(onClick) hace que se pueda pulsar en cualquier parte de la fila, no solo en la casilla.
        Card(
            onClick = { esVenta = !esVenta },
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(horizontal = 4.dp, vertical = 6.dp)
            ) {
                Checkbox(
                    checked = esVenta,
                    onCheckedChange = { esVenta = it }
                )
                Column {
                    Text(text = "Es una venta", fontWeight = FontWeight.SemiBold)
                    Text(
                        text = "Déjalo sin marcar si es una compra",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        // NUEVO (rediseño): aviso con las unidades que se van a comprar o vender.
        // Solo aparece cuando importe y precio son números válidos y el precio es mayor que 0
        // (así nunca dividimos entre 0). Es el mismo cálculo que hace el ViewModel al guardar.
        if (importeNumero != null && precioNumero != null && precioNumero > 0) {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.primaryContainer,
                contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp)
                ) {
                    Text(
                        text = if (esVenta) "Vas a vender" else "Vas a comprar",
                        style = MaterialTheme.typography.bodyMedium,
                        modifier = Modifier.weight(1f)
                    )
                    // formatearUnidades está en ListaOperacionesScreen.kt (mismo formato en toda la app)
                    Text(
                        text = "${formatearUnidades(importeNumero / precioNumero)} ${criptoSeleccionada.simbolo}",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        Button(
            onClick = {
                // CORREGIDO (opción A): en vez de "onGuardar", que no existía, llamamos
                // directamente a la función del ViewModel. Antes hay que convertir los textos
                // (String) a los tipos que pide insertarOperacion: Double, Double y Long.

                // toDoubleOrNull() devuelve null en vez de cerrar la app si el texto no es un número.
                // replace(',', '.') permite escribir "12,5" como en España.
                val importe = importeEuros.replace(',', '.').toDoubleOrNull()
                val precio = precioUnidad.replace(',', '.').toDoubleOrNull()

                // La fecha se guarda en Room como Long (milisegundos). Si el campo está vacío
                // usamos la fecha de hoy; si no, convertimos el texto "dd/MM/yyyy" a milisegundos.
                // parse() lanza un error si el formato es incorrecto; el try/catch lo convierte en null.
                val fechaEnMilisegundos: Long? = if (fecha.isBlank()) {
                    System.currentTimeMillis()
                } else {
                    try {
                        val formato = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
                        formato.isLenient = false // no acepta fechas imposibles como 32/13/2026
                        formato.parse(fecha)?.time
                    } catch (e: Exception) {
                        null
                    }
                }

                // Si algún dato no es válido avisamos y NO guardamos.
                // precio > 0 evita dividir entre 0 al calcular las unidades en el ViewModel.
                if (importe == null || precio == null || precio <= 0.0 || fechaEnMilisegundos == null) {
                    // CAMBIO (rediseño): Snackbar en vez de Toast
                    onMensaje("Revisa el importe, el precio y la fecha")
                } else {
                    viewModel.insertarOperacion(
                        nombreCriptomoneda = criptoSeleccionada.name,
                        importeEuros = importe,
                        precioUnidad = precio,
                        fecha = fechaEnMilisegundos,
                        esVenta = esVenta
                    )
                    // CAMBIO (rediseño): Snackbar en vez de Toast
                    onMensaje("Operación guardada")
                    // Vaciamos el formulario para poder meter otra operación
                    importeEuros = ""
                    precioUnidad = ""
                    fecha = ""
                    esVenta = false
                }
            },
            enabled = formularioValido,
            // CAMBIO (rediseño): botón más alto (56dp), más fácil de pulsar
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
        ) {
            // CORREGIDO: el Button necesita un contenido (su último bloque { }), si no da error.
            // NUEVO: icono ✓ delante del texto
            Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text(text = "Guardar operación", fontWeight = FontWeight.Bold)
        }
    }
}

// Composable LogoCripto: lo pedí a la IA para mostrar un "logo" provisional de cada cripto
// en el selector. Dibuja un círculo con el color de la cripto y la inicial de su símbolo.
// Lo saqué a una función propia para reutilizarlo en el campo, en cada opción de la lista
// y en otras pantallas. Cuando tenga los logos oficiales, solo cambiaré su interior.
@Composable
fun LogoCripto(cripto: Criptomoneda, tamano: Dp = 32.dp) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .size(tamano)
            .background(cripto.color, CircleShape)
    ) {
        // CAMBIO (rediseño): la letra crece con el círculo (40 % de su tamaño).
        // Antes medía siempre lo mismo y en el logo grande del detalle se veía diminuta.
        Text(
            cripto.simbolo.first().toString(),
            color = Color.White,
            fontWeight = FontWeight.Bold,
            fontSize = (tamano.value * 0.4f).sp
        )
    }
}
