package com.josemanuel.monera.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.josemanuel.monera.data.Criptomoneda
import com.josemanuel.monera.data.OperacionEntity
import com.josemanuel.monera.ui.theme.ColorCompra
import com.josemanuel.monera.ui.theme.ColorVenta
import com.josemanuel.monera.ui.theme.FondoCompra
import com.josemanuel.monera.ui.theme.FondoVenta
import com.josemanuel.monera.ui.theme.MoneraTheme
import com.josemanuel.monera.ui.theme.RojoPerdida
import com.josemanuel.monera.ui.theme.VerdeGanancia
import com.josemanuel.monera.viewmodel.OperacionViewModel
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

// NUEVO (rediseño): los tres filtros de la lista. Uso un enum (como con Criptomoneda) en
// vez de un String suelto: así solo puede valer una de estas tres opciones y el "when"
// de abajo me obliga a tratar todas.
enum class FiltroOperaciones(val etiqueta: String) {
    TODAS("Todas"),
    COMPRAS("Compras"),
    VENTAS("Ventas")
}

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

    // NUEVO (rediseño): qué filtro está marcado. Es estado de la PANTALLA (no son datos de
    // Room), por eso va en un remember aquí y no en el ViewModel. Empieza en "Todas".
    var filtro by remember { mutableStateOf(FiltroOperaciones.TODAS) }

    // NUEVO: ¿hay operaciones o no? Como "operaciones" es estado (viene de Room),
    // cuando el usuario guarde la primera operación la lista deja de estar vacía,
    // Compose vuelve a ejecutar este if y pasa a dibujar la LazyColumn automáticamente.
    if (operaciones.isEmpty()) {
        // Lista vacía: en vez de una pantalla en blanco, mostramos un mensaje que
        // explica qué pasa y un botón para crear la primera operación.
        EstadoVacio(onNuevaOperacionClick = onNuevaOperacionClick)
    } else {
        // NUEVO (rediseño): 1) nos quedamos solo con las del filtro elegido...
        val filtradas = when (filtro) {
            FiltroOperaciones.TODAS -> operaciones
            FiltroOperaciones.COMPRAS -> operaciones.filter { !it.esVenta }
            FiltroOperaciones.VENTAS -> operaciones.filter { it.esVenta }
        }
        // 2) ...las ordenamos de la más nueva a la más antigua...
        // 3) ...y las agrupamos por mes. groupBy devuelve un mapa "mes -> lista de operaciones"
        //    y respeta el orden, así que los meses salen también del más nuevo al más antiguo.
        val porMes = filtradas
            .sortedByDescending { it.fecha }
            .groupBy { formatearMes(it.fecha) }

        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(8.dp),
            // CAMBIO: contentPadding en vez de Modifier.padding, para que al hacer scroll
            // las tarjetas no se corten de golpe en el borde.
            contentPadding = PaddingValues(16.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            // NUEVO: la Card de resumen va DENTRO de la LazyColumn como primer elemento.
            // item { } añade UN elemento suelto (items(...) añade uno por cada operación).
            // Al estar dentro, el resumen sube con el scroll junto a la lista en vez de
            // quedarse fijo y quitar espacio en pantallas pequeñas.
            // El resumen usa SIEMPRE todas las operaciones (no las filtradas).
            item {
                TarjetaResumen(operaciones = operaciones)
            }

            // NUEVO (rediseño): fila de chips de filtro
            item {
                FiltrosOperaciones(
                    operaciones = operaciones,
                    filtro = filtro,
                    onFiltroChange = { filtro = it } // el chip avisa y aquí cambiamos el estado
                )
            }

            // NUEVO (rediseño): si el filtro deja la lista vacía (p. ej. "Ventas" sin ventas)
            if (filtradas.isEmpty()) {
                item {
                    Text(
                        text = "No hay operaciones con este filtro.",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }

            // NUEVO (rediseño): por cada mes, una cabecera y luego sus tarjetas.
            // forEach recorre el mapa: "mes" es la clave y "opsDelMes" su lista.
            porMes.forEach { (mes, opsDelMes) ->
                item(key = "mes_$mes") {
                    CabeceraMes(mes = mes)
                }
                // Una tarjeta por operación; el ID identifica cada una
                items(opsDelMes, key = { it.id }) { operacion ->
                    // Cuando se pulse la tarjeta, avisamos hacia arriba con el id de ESTA operación
                    TarjetaOperacion(operacion = operacion, onClick = { onOperacionClick(operacion.id) })
                }
            }
        }
    }
}

// NUEVO: Card de resumen de la pantalla "Mis operaciones".
// Recibe la lista que la pantalla YA tiene (la que viene de Room a través del ViewModel)
// y calcula los totales aquí mismo. No hace falta tocar el DAO ni hacer otra consulta:
// como la lista es estado, cada vez que se guarda una operación se recalcula sola.
// CAMBIO (rediseño): ahora también enseña lo recuperado con ventas, el neto y la barra de reparto.
@Composable
fun TarjetaResumen(operaciones: List<OperacionEntity>) {

    // filter { } se queda solo con las compras y sumOf { } suma su importe en euros.
    // Solo las compras cuentan como dinero invertido (las ventas son dinero que recuperas).
    val totalInvertido = operaciones.filter { !it.esVenta }.sumOf { it.importeEuros }
    // NUEVO: lo mismo, pero con las ventas
    val totalRecuperado = operaciones.filter { it.esVenta }.sumOf { it.importeEuros }
    // NUEVO: lo que sigue "metido" = invertido − recuperado. No es ganancia ni pérdida
    // (para eso harían falta precios en tiempo real, que la app no tiene).
    val netoInvertido = totalInvertido - totalRecuperado

    // Card sin colores propios: coge el gris oscuro del tema (surfaceContainerHighest).
    // Le redondeamos más las esquinas (24dp) para el aire "app cripto".
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp)
    ) {
        Column(modifier = Modifier.padding(20.dp)) {

            // Fila de arriba: título a la izquierda y "pastilla" con nº de operaciones a la derecha
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "Total invertido",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.weight(1f)
                )
                // Surface es una "caja" de Material con forma y color: la uso como pastilla
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                ) {
                    Text(
                        text = "${operaciones.size} operaciones",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Dato principal: el total invertido, en grande (estilo displaySmall de Type.kt)
            Text(
                text = formatearEuros(totalInvertido),
                style = MaterialTheme.typography.displaySmall
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Dos cajitas iguales. Cada una lleva weight(1f): se reparten el ancho a medias.
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                DatoResumen(
                    titulo = "Recuperado (ventas)",
                    valor = formatearEuros(totalRecuperado),
                    colorValor = ColorVenta,
                    modifier = Modifier.weight(1f)
                )
                DatoResumen(
                    titulo = "Neto invertido",
                    valor = formatearEuros(netoInvertido),
                    colorValor = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f)
                )
            }

            // NUEVO: la barra de reparto solo tiene sentido si hay alguna compra
            if (totalInvertido > 0) {
                Spacer(modifier = Modifier.height(16.dp))
                BarraReparto(operaciones = operaciones)
            }
        }
    }
}

// NUEVO (rediseño): barra horizontal partida en trozos, uno por cripto comprada.
// El ancho de cada trozo es el % del dinero invertido en esa cripto.
// No es un gráfico de mercado: usa SOLO los datos que el usuario ha guardado en Room.
@Composable
fun BarraReparto(operaciones: List<OperacionEntity>) {
    // 1) Solo compras. 2) groupBy agrupa por cripto -> mapa "BITCOIN -> [compras de BTC]".
    // 3) mapValues suma el importe de cada grupo -> "BITCOIN -> 100.0".
    // 4) toList() + sortedByDescending: de la que más dinero tiene a la que menos.
    val repartos = operaciones
        .filter { !it.esVenta && it.importeEuros > 0 }
        .groupBy { it.nombreCriptomoneda.uppercase() }
        .mapValues { (_, compras) -> compras.sumOf { it.importeEuros } }
        .toList()
        .sortedByDescending { it.second }
    val total = repartos.sumOf { it.second }

    Column {
        // La barra: un Row de 8dp de alto. Cada trozo es una Box con weight = su porcentaje.
        // weight reparte el ancho en proporción: si BTC pesa 0.33 y ETH 0.67, ETH ocupa el doble.
        Row(
            horizontalArrangement = Arrangement.spacedBy(3.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
        ) {
            repartos.forEach { (nombre, importe) ->
                Box(
                    modifier = Modifier
                        .weight((importe / total).toFloat())
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(4.dp))
                        .background(buscarCripto(nombre)?.color ?: Color.Gray)
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Leyenda: solo las 3 primeras (take(3)) para que quepa en una línea
        Row(horizontalArrangement = Arrangement.spacedBy(14.dp), verticalAlignment = Alignment.CenterVertically) {
            repartos.take(3).forEach { (nombre, importe) ->
                val cripto = buscarCripto(nombre)
                val porcentaje = (importe / total * 100).toInt()
                Row(verticalAlignment = Alignment.CenterVertically) {
                    // Puntito de color
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .background(cripto?.color ?: Color.Gray, CircleShape)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "${cripto?.simbolo ?: nombre} $porcentaje %",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

// NUEVO: pequeño composable reutilizable para "texto pequeño + número debajo".
// Lo saco a una función porque se repite: si quiero cambiar el estilo,
// lo cambio en un solo sitio. El modifier lo recibe de fuera para poder pasarle el weight.
// CAMBIO (rediseño): ahora es una cajita gris con esquinas redondeadas y el valor puede ir en color.
@Composable
fun DatoResumen(titulo: String, valor: String, colorValor: Color, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(MaterialTheme.colorScheme.surfaceContainerHigh)
            .padding(horizontal = 12.dp, vertical = 10.dp)
    ) {
        Text(
            text = titulo,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = valor,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = colorValor
        )
    }
}

// NUEVO (rediseño): fila de FilterChip de Material 3 (Todas / Compras / Ventas).
// No guarda el filtro: lo recibe y avisa con onFiltroChange (event hoisting).
@Composable
fun FiltrosOperaciones(
    operaciones: List<OperacionEntity>,
    filtro: FiltroOperaciones,
    onFiltroChange: (FiltroOperaciones) -> Unit
) {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        // entries = todos los valores del enum, igual que en el selector de criptos
        FiltroOperaciones.entries.forEach { opcion ->
            // Contador al lado del texto: "Compras · 2"
            val numero = when (opcion) {
                FiltroOperaciones.TODAS -> null // en "Todas" no ponemos número
                FiltroOperaciones.COMPRAS -> operaciones.count { !it.esVenta }
                FiltroOperaciones.VENTAS -> operaciones.count { it.esVenta }
            }
            val seleccionado = filtro == opcion

            FilterChip(
                selected = seleccionado,
                onClick = { onFiltroChange(opcion) },
                label = { Text(if (numero == null) opcion.etiqueta else "${opcion.etiqueta} · $numero") },
                // El chip marcado lleva un ✓ delante
                leadingIcon = if (seleccionado) {
                    { Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(16.dp)) }
                } else {
                    null
                },
                // El chip marcado, relleno de naranja como en el mockup
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = MaterialTheme.colorScheme.primary,
                    selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                    selectedLeadingIconColor = MaterialTheme.colorScheme.onPrimary
                ),
                shape = RoundedCornerShape(18.dp)
            )
        }
    }
}

// NUEVO (rediseño): título de cada grupo de la lista, p. ej. "DICIEMBRE 2026"
@Composable
fun CabeceraMes(mes: String) {
    Text(
        text = mes.uppercase(),
        style = MaterialTheme.typography.labelMedium,
        fontWeight = FontWeight.SemiBold,
        letterSpacing = 0.8.sp,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(start = 4.dp, top = 12.dp, bottom = 2.dp)
    )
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
        // CAMBIO (rediseño): el icono va dentro de un círculo naranja oscuro
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(112.dp)
                .background(MaterialTheme.colorScheme.primaryContainer, CircleShape)
        ) {
            // Icono de "lista" (el mismo concepto que la pestaña "Mis operaciones").
            // Es de material-icons-core, que ya está en el proyecto: no añadimos librerías.
            Icon(
                imageVector = Icons.AutoMirrored.Filled.List,
                // contentDescription = null porque es decorativo: el texto de debajo ya explica
                // lo que pasa, así el lector de pantalla (accesibilidad) no lo lee dos veces.
                contentDescription = null,
                modifier = Modifier.size(52.dp),
                tint = MaterialTheme.colorScheme.primary
            )
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Título: el mensaje principal, más grande y en negrita
        Text(
            text = "Empieza tu cartera",
            style = MaterialTheme.typography.titleLarge,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(8.dp))

        // Subtítulo: le dice al usuario qué puede hacer. Más pequeño y en gris (secundario).
        // textAlign = Center para que, si ocupa dos líneas, ambas queden centradas.
        Text(
            text = "Registra tu primera compra o venta de criptomonedas y aquí verás tu resumen y tu historial.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(24.dp))

        // Botón que lleva al formulario. No navega él mismo: llama a la lambda que
        // le pasaron, y el NavHost (MainActivity) es quien hace el navigate().
        // Button usa por defecto el color primary del tema (nuestro naranja).
        Button(onClick = onNuevaOperacionClick, modifier = Modifier.height(48.dp)) {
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
    // CAMBIO (rediseño): esa búsqueda segura ahora está en buscarCripto() (abajo), porque
    // también la usan el resumen, el detalle y el perfil.
    val criptomoneda = buscarCripto(operacion.nombreCriptomoneda)
    // Si no se encuentra, mostramos el texto tal cual se guardó
    val nombre = criptomoneda?.nombre ?: operacion.nombreCriptomoneda
    val simbolo = criptomoneda?.simbolo ?: ""

    // NUEVO (rediseño): importe con signo y color.
    // Compra = sale dinero (−, rojo). Venta = vuelve dinero (+, verde).
    // Las unidades al revés: en una compra ENTRAN criptos (+) y en una venta SALEN (−).
    val signoEuros = if (operacion.esVenta) "+" else "−"
    val signoUnidades = if (operacion.esVenta) "−" else "+"
    val colorImporte = if (operacion.esVenta) VerdeGanancia else RojoPerdida

    // CAMBIO: Card(onClick = ...) hace que toda la tarjeta sea pulsable (con efecto de pulsación)
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Logo: reutilizamos LogoCripto (definido en FormularioNuevaOperacionScreen.kt)
            // para que el logo sea igual en el formulario y en la lista.
            if (criptomoneda != null) {
                LogoCripto(cripto = criptomoneda, tamano = 44.dp)
            } else {
                // Cripto desconocida: círculo gris con "?"
                Box(
                    modifier = Modifier
                        .size(44.dp)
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
                    .padding(start = 12.dp)
            ) {
                Text(
                    text = nombre,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(modifier = Modifier.height(4.dp))
                // Pastilla "Compra"/"Venta" + fecha corta ("03 dic")
                Row(verticalAlignment = Alignment.CenterVertically) {
                    EtiquetaTipo(esVenta = operacion.esVenta)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = formatearFechaCorta(operacion.fecha),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Columna derecha: importe con signo y color, y debajo las unidades
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = signoEuros + formatearEuros(operacion.importeEuros),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = colorImporte
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "$signoUnidades${formatearUnidades(operacion.totalUnidades)} $simbolo",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

// NUEVO (rediseño): "pastilla" de color con el texto Compra o Venta.
// La uso en la lista y en el detalle, por eso está en su propia función.
@Composable
fun EtiquetaTipo(esVenta: Boolean) {
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = if (esVenta) FondoVenta else FondoCompra,
        contentColor = if (esVenta) ColorVenta else ColorCompra
    ) {
        Text(
            text = if (esVenta) "Venta" else "Compra",
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
        )
    }
}

// ===================== FUNCIONES DE AYUDA (no dibujan nada) =====================

// NUEVO (rediseño): búsqueda SEGURA de la cripto a partir del texto guardado en Room.
// find {} recorre la lista de criptos y devuelve null si no encuentra ninguna (no cierra la app).
fun buscarCripto(nombreGuardado: String): Criptomoneda? =
    Criptomoneda.entries.find {
        it.name.equals(nombreGuardado, ignoreCase = true) ||
            it.nombre.equals(nombreGuardado, ignoreCase = true)
    }

// Formato español de dinero: "1.234,50 €" (punto de miles y coma decimal)
fun formatearEuros(importe: Double): String =
    String.format(Locale.forLanguageTag("es-ES"), "%,.2f €", importe)

// NUEVO (rediseño): formato ÚNICO para las unidades de cripto, usado en la lista Y en el
// detalle (antes la lista ponía 3 decimales y el detalle 6, y no coincidían).
// El patrón "#,##0.######" muestra HASTA 6 decimales pero quita los ceros del final:
// 0.0016666 -> "0,001667", 0.001 -> "0,001", 0.08 -> "0,08".
fun formatearUnidades(cantidad: Double): String {
    val simbolos = DecimalFormatSymbols(Locale.forLanguageTag("es-ES")) // coma decimal
    return DecimalFormat("#,##0.######", simbolos).format(cantidad)
}

// Convierte la fecha guardada en milisegundos a texto "dd/MM/yyyy"
fun formatearFecha(fecha: Long): String {
    val formato = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
    return formato.format(Date(fecha))
}

// NUEVO (rediseño): fecha corta para la lista, "03 dic" (el mes ya sale en la cabecera)
fun formatearFechaCorta(fecha: Long): String {
    val formato = SimpleDateFormat("dd MMM", Locale.forLanguageTag("es-ES"))
    return formato.format(Date(fecha))
}

// NUEVO (rediseño): "diciembre 2026", para agrupar la lista por mes
fun formatearMes(fecha: Long): String {
    val formato = SimpleDateFormat("MMMM yyyy", Locale.forLanguageTag("es-ES"))
    return formato.format(Date(fecha))
}

// ===================== PREVIEWS =====================
// CAMBIO (rediseño): las envuelvo en MoneraTheme para verlas con los colores oscuros

// NUEVO: Preview de la Card de resumen con dos operaciones de ejemplo (una compra y una venta)
@Preview(showBackground = true)
@Composable
fun TarjetaResumenPreview() {
    MoneraTheme {
        TarjetaResumen(
            operaciones = listOf(
                OperacionEntity(nombreCriptomoneda = "BITCOIN", importeEuros = 100.0, precioUnidad = 50000.0,
                    fecha = 0L, esVenta = false, totalUnidades = 0.002),
                OperacionEntity(nombreCriptomoneda = "ETHEREUM", importeEuros = 40.0, precioUnidad = 2000.0,
                    fecha = 0L, esVenta = true, totalUnidades = 0.02)
            )
        )
    }
}

// NUEVO: Preview para ver la pantalla vacía en Android Studio sin ejecutar la app.
// Le pasamos {} al botón porque en la Preview no hay navegación.
@Preview(showBackground = true)
@Composable
fun EstadoVacioPreview() {
    MoneraTheme {
        Surface { EstadoVacio(onNuevaOperacionClick = {}) }
    }
}

@Preview(showBackground = true)
@Composable
fun TarjetaOperacionPreview() {
    MoneraTheme {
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
}
