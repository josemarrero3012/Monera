package com.josemanuel.monera.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.josemanuel.monera.R
import com.josemanuel.monera.data.OperacionEntity // NUEVO: para recibir la lista de operaciones
import com.josemanuel.monera.ui.theme.ColorVenta

// NUEVO: la pantalla recibe la lista de operaciones como parámetro.
// No le paso el ViewModel: el perfil solo necesita LEER datos para mostrarlos, así que
// MainActivity (que ya tiene la lista de Room) se la da hecha. Así PerfilScreen sigue
// siendo una pantalla "tonta" que solo dibuja, y es más fácil de probar en una Preview.
// Por defecto emptyList() para que funcione aunque no le pasen nada.
@Composable
fun PerfilScreen(
    operaciones: List<OperacionEntity> = emptyList(),
    modifier: Modifier = Modifier
) {
    // NUEVO: estadísticas calculadas con los datos reales de Room.
    // size = cuántas operaciones hay en la lista.
    val numeroOperaciones = operaciones.size

    // map { } se queda solo con el nombre de la cripto de cada operación,
    // p. ej. [BITCOIN, ETHEREUM, BITCOIN]; distinct() quita los repetidos
    // -> [BITCOIN, ETHEREUM]; y size cuenta cuántas quedan -> 2.
    // uppercase() es por seguridad: así "bitcoin" y "BITCOIN" cuentan como la misma.
    val numeroCriptomonedas = operaciones
        .map { it.nombreCriptomoneda.uppercase() }
        .distinct()
        .size

    // NUEVO (rediseño): dinero invertido (compras) y recuperado (ventas), igual que en la lista
    val totalInvertido = operaciones.filter { !it.esVenta }.sumOf { it.importeEuros }
    val totalRecuperado = operaciones.filter { it.esVenta }.sumOf { it.importeEuros }

    // Como "operaciones" viene de un Flow de Room, cuando guardas o borras una operación
    // Compose vuelve a llamar a esta función y los números se recalculan solos.
    Column (
        modifier = modifier
            .fillMaxSize()
            // NUEVO (rediseño): ahora hay más contenido, así que dejamos hacer scroll
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // CAMBIO (rediseño): foto a la izquierda y nombre a la derecha (antes iba todo centrado)
        Row(verticalAlignment = Alignment.CenterVertically) {
            Image(
                painter = painterResource(id = R.drawable.avatar),
                contentDescription = "Avatar del usuario",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(84.dp)
                    .clip(CircleShape)
                    .border(3.dp, MaterialTheme.colorScheme.primary, CircleShape)
            )
            Spacer(modifier = Modifier.width(16.dp))
            Column {
                Text(
                    text = "José Manuel",
                    style = MaterialTheme.typography.titleLarge
                )
                Spacer(modifier = Modifier.height(6.dp))
                // NUEVO: el "nivel" ahora es una pastilla naranja
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                ) {
                    Text(
                        text = "Principiante en cripto",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }
        }

        // CAMBIO (rediseño): 4 estadísticas en una cuadrícula de 2x2 (dos Row de dos Card).
        // weight(1f) hace que las dos Card de cada fila midan lo mismo.
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            TarjetaEstadistica(numeroOperaciones.toString(), "Operaciones", MaterialTheme.colorScheme.primary, Modifier.weight(1f))
            TarjetaEstadistica(numeroCriptomonedas.toString(), "Criptomonedas", MaterialTheme.colorScheme.primary, Modifier.weight(1f))
        }
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            TarjetaEstadistica(formatearEuros(totalInvertido), "Invertido", MaterialTheme.colorScheme.onSurface, Modifier.weight(1f))
            TarjetaEstadistica(formatearEuros(totalRecuperado), "Recuperado", ColorVenta, Modifier.weight(1f))
        }

        // NUEVO (rediseño): "Mis criptomonedas", solo si hay alguna compra
        if (totalInvertido > 0) {
            MisCriptomonedas(operaciones = operaciones, totalInvertido = totalInvertido)
        }

        // Ficha de bienvenida (Card de Material 3)
        // CAMBIO (rediseño): el texto anterior prometía precios en tiempo real, gráficos y
        // favoritas, que la app NO tiene. Ahora explica lo que Monera hace de verdad.
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.primaryContainer,
                contentColor = MaterialTheme.colorScheme.onPrimaryContainer
            )
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "Bienvenido a Monera",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Tu diario de criptomonedas: apunta cada compra y venta, consulta su detalle y lleva la cuenta de lo que has invertido. Todo se guarda en tu móvil.",
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }
    }
}

// NUEVO (rediseño): Card pequeña "número grande + texto". Se repite 4 veces, por eso es una función.
@Composable
fun TarjetaEstadistica(valor: String, titulo: String, colorValor: Color, modifier: Modifier = Modifier) {
    Card(modifier = modifier, shape = RoundedCornerShape(18.dp)) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(
                text = valor,
                style = MaterialTheme.typography.titleLarge,
                color = colorValor
            )
            Text(
                text = titulo,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

// NUEVO (rediseño): cuánto has invertido en cada cripto y qué % es del total.
// Usa solo las COMPRAS guardadas en Room (no precios de mercado).
@Composable
fun MisCriptomonedas(operaciones: List<OperacionEntity>, totalInvertido: Double) {
    // Mismo agrupado que la barra de la lista: cripto -> dinero comprado, de mayor a menor
    val porCripto = operaciones
        .filter { !it.esVenta }
        .groupBy { it.nombreCriptomoneda.uppercase() }
        .mapValues { (_, compras) -> compras.sumOf { it.importeEuros } }
        .toList()
        .sortedByDescending { it.second }

    Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(20.dp)) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(text = "Mis criptomonedas", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)

            porCripto.forEach { (nombre, importe) ->
                val cripto = buscarCripto(nombre) // función segura de ListaOperacionesScreen.kt
                // Fracción entre 0 y 1 (lo que pide la barra de progreso)
                val fraccion = (importe / totalInvertido).toFloat()

                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (cripto != null) LogoCripto(cripto = cripto, tamano = 36.dp)
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Row {
                            Text(
                                text = cripto?.nombre ?: nombre,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.weight(1f)
                            )
                            Text(
                                text = "${formatearEuros(importe)} · ${(fraccion * 100).toInt()} %",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        // LinearProgressIndicator de Material 3: barra que se rellena según "progress".
                        // progress se pasa como lambda { } (así lo pide la versión actual de Material 3).
                        LinearProgressIndicator(
                            progress = { fraccion },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp),
                            color = MaterialTheme.colorScheme.primary,
                            trackColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                            strokeCap = StrokeCap.Round,
                            gapSize = 0.dp,          // sin hueco entre la parte llena y la vacía
                            drawStopIndicator = {}   // sin el puntito final que M3 dibuja por defecto
                        )
                    }
                }
            }
        }
    }
}
