package com.josemanuel.monera.ui.screens

import androidx.compose.foundation.Image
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.josemanuel.monera.data.Criptomoneda
import com.josemanuel.monera.viewmodel.OperacionViewModel
import java.text.SimpleDateFormat
import java.util.Locale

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
    var menuAbierto by remember { mutableStateOf(false) }

    val formularioValido = importeEuros.isNotBlank() && precioUnidad.isNotBlank()

    val importeNumero = importeEuros.replace(',', '.').toDoubleOrNull()
    val precioNumero = precioUnidad.replace(',', '.').toDoubleOrNull()

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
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
                suffix = { Text(criptoSeleccionada.simbolo, color = MaterialTheme.colorScheme.onSurfaceVariant) },
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = menuAbierto) },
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

        OutlinedTextField(
            value = importeEuros,
            onValueChange = {importeEuros = it},
            label = { Text(text = "Importe")},
            placeholder = { Text("0,00", style = MaterialTheme.typography.headlineMedium) },
            textStyle = MaterialTheme.typography.headlineMedium,
            suffix = { Text("€", style = MaterialTheme.typography.headlineSmall, color = MaterialTheme.colorScheme.onSurfaceVariant) },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            singleLine = true,
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth()
        )

        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {

            OutlinedTextField(
                value = precioUnidad,
                onValueChange = {precioUnidad = it},
                label = { Text(text = "Precio unidad (€)")},
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.weight(1f)
            )

            OutlinedTextField(
                value = fecha,
                onValueChange = {fecha = it},
                label = { Text(text = "Fecha")},
                placeholder = { Text("dd/MM/aaaa") },
                trailingIcon = { Icon(Icons.Default.DateRange, contentDescription = null) },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.weight(1f)
            )
        }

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

                val importe = importeEuros.replace(',', '.').toDoubleOrNull()
                val precio = precioUnidad.replace(',', '.').toDoubleOrNull()

                val fechaEnMilisegundos: Long? = if (fecha.isBlank()) {
                    System.currentTimeMillis()
                } else {
                    try {
                        val formato = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
                        formato.isLenient = false
                        formato.parse(fecha)?.time
                    } catch (e: Exception) {
                        null
                    }
                }

                if (importe == null || precio == null || precio <= 0.0 || fechaEnMilisegundos == null) {
                    onMensaje("Revisa el importe, el precio y la fecha")
                } else {
                    viewModel.insertarOperacion(
                        nombreCriptomoneda = criptoSeleccionada.name,
                        importeEuros = importe,
                        precioUnidad = precio,
                        fecha = fechaEnMilisegundos,
                        esVenta = esVenta
                    )
                    onMensaje("Operación guardada")
                    importeEuros = ""
                    precioUnidad = ""
                    fecha = ""
                    esVenta = false
                }
            },
            enabled = formularioValido,
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
        ) {
            Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text(text = "Guardar operación", fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun LogoCripto(cripto: Criptomoneda, tamano: Dp = 32.dp) {
    Image(
        painter = painterResource(id = cripto.icono),
        contentDescription = cripto.nombre,
        contentScale = ContentScale.Crop,
        modifier = Modifier
            .size(tamano)
            .clip(CircleShape)
            .background(Color.White)
    )
}
