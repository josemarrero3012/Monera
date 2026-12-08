package com.josemanuel.monera.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.josemanuel.monera.data.Criptomoneda
import com.josemanuel.monera.data.remote.MonedaMercado
import com.josemanuel.monera.ui.theme.RojoPerdida
import com.josemanuel.monera.ui.theme.VerdeGanancia
import com.josemanuel.monera.viewmodel.MercadoUiState
import com.josemanuel.monera.viewmodel.MercadoViewModel

@Composable
fun MercadoScreen(viewModel: MercadoViewModel) {

    val estado by viewModel.uiState.collectAsStateWithLifecycle()

    Column(modifier = Modifier.fillMaxSize()) {

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            contentAlignment = Alignment.Center
        ) {
            when (val e = estado) {
                is MercadoUiState.Cargando -> {
                    CircularProgressIndicator()
                }

                is MercadoUiState.Error -> {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(text = e.mensaje)
                        Button(
                            onClick = { viewModel.cargarMonedas() },
                            modifier = Modifier.padding(top = 8.dp)
                        ) {
                            Text("Reintentar")
                        }
                    }
                }

                is MercadoUiState.Exito -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = androidx.compose.foundation.layout.PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(e.monedas) { moneda ->
                            TarjetaMoneda(moneda)
                        }
                    }
                }
            }
        }

        Text(
            text = "Datos de CoinGecko",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier
                .align(Alignment.CenterHorizontally)
                .padding(8.dp)
        )
    }
}

@Composable
fun TarjetaMoneda(moneda: MonedaMercado) {
    val colorCambio = if (moneda.porcentajeCambio24h >= 0) VerdeGanancia else RojoPerdida
    val cripto = Criptomoneda.desdeIdCoinGecko(moneda.id)

    Card(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (cripto != null) {
                LogoCripto(cripto = cripto, tamano = 40.dp)
                Spacer(modifier = Modifier.width(12.dp))
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(text = moneda.nombre, style = MaterialTheme.typography.titleMedium)
                Text(
                    text = moneda.simbolo,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = "%.2f €".format(moneda.precioActual),
                    style = MaterialTheme.typography.titleMedium
                )
                Text(
                    text = "%+.2f %%".format(moneda.porcentajeCambio24h),
                    color = colorCambio,
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }
    }
}