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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.josemanuel.monera.R
import com.josemanuel.monera.data.OperacionEntity // NUEVO: para recibir la lista de operaciones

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

    // Como "operaciones" viene de un Flow de Room, cuando guardas o borras una operación
    // Compose vuelve a llamar a esta función y los dos números se recalculan solos.
    Column (
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Image(
            painter = painterResource(id = R.drawable.avatar),
            contentDescription = "Avatar del usuario",
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .size(120.dp)
                .clip(CircleShape)
                .border(3.dp, MaterialTheme.colorScheme.primary, CircleShape)
        )
        Spacer(modifier = Modifier.height(16.dp)) //deja un espacio de 16 unidades con el siguiente elemento

        Text(
            text = "José Manuel",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = "Principiante en criptomonedas",
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant //color secundario del tema
        )
        Spacer(modifier = Modifier.height(24.dp))

        // CAMBIO: antes eran números fijos de prueba ("0" y "5"); ahora son los calculados arriba
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = numeroOperaciones.toString(), // NUEVO: Int -> String para el Text
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Operaciones registradas",
                    style = MaterialTheme.typography.bodyMedium,
                    textAlign = TextAlign.Center
                )
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = numeroCriptomonedas.toString(), // NUEVO
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Criptomonedas registradas",
                    style = MaterialTheme.typography.bodyMedium,
                    textAlign = TextAlign.Center
                )
            }
        }
        Spacer(modifier = Modifier.height(24.dp))

        //Ficha de bienvenida (Card de Material 3)
        Card(modifier = Modifier.fillMaxWidth()) { //a todo el ancho, con fondo y esquinas redondeadas
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "Bienvenido a Monera, tu aplicación de criptomonedas",
                    style = MaterialTheme.typography.titleMedium
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Consulta en tiempo real el precio de las principales criptomonedas, revisa su evolución con gráficos y guarda tus favoritas para tenerlas siempre a mano. Monera reúne en un solo lugar toda la información que necesitas para seguir el mercado de forma sencilla y rápida.",
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }
    }
}