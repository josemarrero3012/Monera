package com.josemanuel.monera.ui.screens

import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenu
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.josemanuel.monera.viewmodel.OperacionViewModel
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import com.josemanuel.monera.data.Criptomoneda
import java.text.SimpleDateFormat
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FormularioNuevaOperacion(modifier: Modifier = Modifier, viewModel: OperacionViewModel) {

    var importeEuros by remember { mutableStateOf("")}
    var precioUnidad by remember { mutableStateOf("")}
    var fecha by remember { mutableStateOf("")}
    var esVenta by remember { mutableStateOf(false)}
    var criptoSeleccionada by remember { mutableStateOf(Criptomoneda.entries.first())}
    //entries es la lista de todos los valores del enum
    var menuAbierto by remember { mutableStateOf(false) }

    val formularioValido = importeEuros.isNotBlank() && precioUnidad.isNotBlank()

    // CORREGIDO: "context" no existía. En Compose se obtiene con LocalContext.current
    // y lo necesita el Toast para saber en qué pantalla mostrarse.
    val context = LocalContext.current

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(30.dp)
    ) {
        Spacer(modifier = Modifier.height(16.dp))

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
                    LogoCripto(criptoSeleccionada, 28.dp)
                },
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = menuAbierto) },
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

        Row (verticalAlignment = Alignment.CenterVertically) {

            OutlinedTextField(
                value = importeEuros,
                onValueChange = {importeEuros = it},
                label = { Text(text = "Importe (€)")},
                singleLine = true,
                // CORREGIDO: dentro de un Row, fillMaxWidth hacía que este campo ocupara
                // todo el ancho y el de "Precio" no se viera. weight(1f) reparte el ancho a partes iguales.
                modifier = Modifier
                    .weight(1f)
                    .padding(vertical = 4.dp, horizontal = 2.dp)
            )

            OutlinedTextField(
                value = precioUnidad,
                onValueChange = {precioUnidad = it},
                label = { Text(text = "Precio unidad (€)")},
                singleLine = true,
                modifier = Modifier
                    .weight(1f)
                    .padding(vertical = 4.dp, horizontal = 2.dp)
            )
        }

        OutlinedTextField(
            value = fecha,
            onValueChange = {fecha = it},
            label = { Text(text = "Fecha (dd/MM/aaaa)")},
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 4.dp)
        )

        Row(verticalAlignment = Alignment.CenterVertically) {
            Checkbox(
                checked = esVenta,
                onCheckedChange = { esVenta = it }
            )
            Text(text = "Es una venta")
        }

        // CORREGIDO: "Space" es una vista antigua de Android (android.widget), no de Compose.
        // El hueco en Compose se hace con Spacer.
        Spacer(modifier = Modifier.height(16.dp))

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
                    Toast.makeText(context, "Revisa el importe, el precio y la fecha", Toast.LENGTH_SHORT).show()
                } else {
                    viewModel.insertarOperacion(
                        nombreCriptomoneda = criptoSeleccionada.name,
                        importeEuros = importe,
                        precioUnidad = precio,
                        fecha = fechaEnMilisegundos,
                        esVenta = esVenta
                    )
                    Toast.makeText(context, "Operación guardada", Toast.LENGTH_SHORT).show()
                    // Vaciamos el formulario para poder meter otra operación
                    importeEuros = ""
                    precioUnidad = ""
                    fecha = ""
                    esVenta = false
                }
            },
            enabled = formularioValido,
            modifier = Modifier.fillMaxWidth()
        ) {
            // CORREGIDO: el Button necesita un contenido (su último bloque { }), si no da error.
            Text(text = "Guardar")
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
        Text(cripto.simbolo.first().toString(), color = Color.White, fontWeight = FontWeight.Bold)
    }
}

