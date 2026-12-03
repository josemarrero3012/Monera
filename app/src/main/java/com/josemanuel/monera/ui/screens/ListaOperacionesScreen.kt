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
import androidx.compose.material3.CardDefaults // NUEVO (resumen): para cambiar el color de la Card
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
// NUEVO (pantalla vacía): imports para el icono, el botón y centrar el contenido
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.ui.text.style.TextAlign
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
// CAMBIO: onOperacionClick es una lambda que recibe el id pulsado (event hoisting).
// La lista no navega: solo avisa "han pulsado la operación X" y el NavHost decide qué hacer.
// NUEVO: onNuevaOperacionClick es otra lambda (también event hoisting), para el botón de la
// pantalla vacía. Igual que onOperacionClick, la lista NO sabe navegar: solo avisa
// "han pulsado Añadir" y es el NavHost de MainActivity quien decide a qué pantalla ir.
fun PantallaPrincipal(
    viewModel: OperacionViewModel,
    onOperacionClick: (Int) -> Unit,
    onNuevaOperacionClick: () -> Unit
) {

    // Escucha la lista de Room; cada cambio redibuja la pantalla
    val operaciones by viewModel.listaOperaciones.collectAsStateWithLifecycle()

    // NUEVO: ¿hay operaciones o no? Como "operaciones" es estado (viene de Room),
    // cuando el usuario guarde la primera operación la lista deja de estar vacía,
    // Compose vuelve a ejecutar este if y pasa a dibujar la LazyColumn automáticamente.
    if (operaciones.isEmpty()) {
        // Lista vacía: en vez de una pantalla en blanco, mostramos un mensaje que
        // explica qué pasa y un botón para crear la primera operación.
        EstadoVacio(onNuevaOperacionClick = onNuevaOperacionClick)
    } else {
        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.padding(16.dp)
        ) {
            // NUEVO: la Card de resumen va DENTRO de la LazyColumn como primer elemento.
            // item { } añade UN elemento suelto (items(...) añade uno por cada operación).
            // Al estar dentro, el resumen sube con el scroll junto a la lista en vez de
            // quedarse fijo y quitar espacio en pantallas pequeñas.
            // Solo se ve cuando HAY operaciones, porque estamos en la rama "else" del if.
            item {
                TarjetaResumen(operaciones = operaciones)
            }

            // Una tarjeta por operación; el ID identifica cada una
            items(operaciones, key = { it.id }) { operacion ->
                // Cuando se pulse la tarjeta, avisamos hacia arriba con el id de ESTA operación
                TarjetaOperacion(operacion = operacion, onClick = { onOperacionClick(operacion.id) })
            }
        }
    }
}

// NUEVO: Card de resumen de la pantalla "Mis operaciones".
// Recibe la lista que la pantalla YA tiene (la que viene de Room a través del ViewModel)
// y calcula los totales aquí mismo. No hace falta tocar el DAO ni hacer otra consulta:
// como la lista es estado, cada vez que se guarda una operación se recalcula sola.
@Composable
fun TarjetaResumen(operaciones: List<OperacionEntity>) {

    // count { condición } cuenta cuántos elementos cumplen la condición.
    // Una operación es venta si esVenta es true; si no, es una compra.
    val numCompras = operaciones.count { !it.esVenta }
    val numVentas = operaciones.count { it.esVenta }

    // filter { } se queda solo con las compras y sumOf { } suma su importe en euros.
    // Solo las compras cuentan como dinero invertido (las ventas son dinero que recuperas).
    val totalInvertido = operaciones.filter { !it.esVenta }.sumOf { it.importeEuros }

    // Mismo formato español que en TarjetaOperacion: "1.234,50 €"
    val totalTexto = String.format(Locale.forLanguageTag("es-ES"), "%,.2f €", totalInvertido)

    Card(
        modifier = Modifier.fillMaxWidth(),
        // CardDefaults.cardColors permite cambiar el color de fondo de la Card.
        // primaryContainer es el naranja claro del tema y onPrimaryContainer el color de
        // texto pensado para leerse bien encima. Así destaca sobre las tarjetas normales
        // y se adapta solo al modo oscuro (por eso no uso un Color(0x...) fijo).
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer,
            contentColor = MaterialTheme.colorScheme.onPrimaryContainer
        )
    ) {
        Column(modifier = Modifier.padding(16.dp)) {

            // Dato principal: el total invertido, en grande y en negrita
            Text(
                text = "Total invertido",
                style = MaterialTheme.typography.labelLarge
            )
            Text(
                text = totalTexto,
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Fila con los tres contadores. Cada uno lleva weight(1f), así los tres
            // se reparten el ancho a partes iguales (un tercio cada uno).
            Row(modifier = Modifier.fillMaxWidth()) {
                DatoResumen(titulo = "Operaciones", valor = operaciones.size.toString(), modifier = Modifier.weight(1f))
                DatoResumen(titulo = "Compras", valor = numCompras.toString(), modifier = Modifier.weight(1f))
                DatoResumen(titulo = "Ventas", valor = numVentas.toString(), modifier = Modifier.weight(1f))
            }
        }
    }
}

// NUEVO: pequeño composable reutilizable para "número grande + texto debajo".
// Lo saco a una función porque se repite 3 veces: si quiero cambiar el estilo,
// lo cambio en un solo sitio. El modifier lo recibe de fuera para poder pasarle el weight.
@Composable
fun DatoResumen(titulo: String, valor: String, modifier: Modifier = Modifier) {
    Column(modifier = modifier) {
        Text(
            text = valor,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = titulo,
            style = MaterialTheme.typography.bodySmall
        )
    }
}

// NUEVO: composable de la "pantalla vacía". Lo separo en su propia función para que
// PantallaPrincipal se lea fácil y para poder verlo solo en una Preview.
// Recibe la lambda del botón; no recibe el ViewModel porque no necesita datos.
@Composable
fun EstadoVacio(onNuevaOperacionClick: () -> Unit) {
    Column(
        // fillMaxSize: la columna ocupa TODO el hueco entre la barra de arriba y la de abajo.
        // Si no, mediría solo lo que su contenido y no se podría centrar en la pantalla.
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        // Centra los hijos en vertical (arriba/abajo) ...
        verticalArrangement = Arrangement.Center,
        // ... y en horizontal (izquierda/derecha)
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Icono grande de "lista" (el mismo concepto que la pestaña "Mis operaciones").
        // Es de material-icons-core, que ya está en el proyecto: no añadimos librerías.
        // Uso la versión AutoMirrored, que se da la vuelta sola en idiomas que se escriben
        // de derecha a izquierda (la versión Icons.Default.List está marcada como obsoleta).
        Icon(
            imageVector = Icons.AutoMirrored.Filled.List,
            // contentDescription = null porque es decorativo: el texto de debajo ya explica
            // lo que pasa, así el lector de pantalla (accesibilidad) no lo lee dos veces.
            contentDescription = null,
            modifier = Modifier.size(96.dp),
            // onSurfaceVariant es el "gris" del tema: se ve apagado (secundario) y además
            // se adapta solo al modo oscuro. Por eso no uso un Color.Gray fijo.
            tint = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Título: el mensaje principal, más grande y en negrita
        Text(
            text = "Aún no tienes operaciones",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(8.dp))

        // Subtítulo: le dice al usuario qué puede hacer. Más pequeño y en gris (secundario).
        // textAlign = Center para que, si ocupa dos líneas, ambas queden centradas.
        Text(
            text = "Registra tu primera compra o venta de criptomonedas para verla aquí.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(24.dp))

        // Botón que lleva al formulario. No navega él mismo: llama a la lambda que
        // le pasaron, y el NavHost (MainActivity) es quien hace el navigate().
        // Button usa por defecto el color primary del tema (nuestro naranja).
        Button(onClick = onNuevaOperacionClick) {
            // Un Button puede llevar varios hijos en fila: icono "+" y texto
            Icon(
                imageVector = Icons.Default.Add,
                contentDescription = null, // decorativo: el texto ya dice lo que hace
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.size(8.dp))
            Text(text = "Añadir operación")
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


// NUEVO: Preview de la Card de resumen con dos operaciones de ejemplo (una compra y una venta)
@Preview(showBackground = true)
@Composable
fun TarjetaResumenPreview() {
    TarjetaResumen(
        operaciones = listOf(
            OperacionEntity(nombreCriptomoneda = "BITCOIN", importeEuros = 100.0, precioUnidad = 50000.0,
                fecha = 0L, esVenta = false, totalUnidades = 0.002),
            OperacionEntity(nombreCriptomoneda = "ETHEREUM", importeEuros = 40.0, precioUnidad = 2000.0,
                fecha = 0L, esVenta = true, totalUnidades = 0.02)
        )
    )
}

// NUEVO: Preview para ver la pantalla vacía en Android Studio sin ejecutar la app.
// Le pasamos {} al botón porque en la Preview no hay navegación.
@Preview(showBackground = true)
@Composable
fun EstadoVacioPreview() {
    EstadoVacio(onNuevaOperacionClick = {})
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

