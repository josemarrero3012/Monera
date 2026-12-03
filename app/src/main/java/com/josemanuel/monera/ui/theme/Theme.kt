package com.josemanuel.monera.ui.theme

import android.os.Build
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext

/*
 * ESQUEMA DE COLORES PARA TEMA OSCURO
 * darkColorScheme() crea el conjunto de colores de Material 3. Le pasamos los
 * colores definidos en Color.kt para cada rol; los que no indiquemos se quedan
 * con el valor por defecto de Material 3.
 */
private val DarkColorScheme = darkColorScheme(
    primary = NaranjaPrimarioOscuro,
    onPrimary = SobreNaranjaPrimarioOscuro,
    primaryContainer = NaranjaContenedorOscuro,
    onPrimaryContainer = SobreNaranjaContenedorOscuro,
    secondary = MarronSecundarioOscuro,
    onSecondary = SobreMarronSecundarioOscuro,
    secondaryContainer = MarronContenedorOscuro,
    onSecondaryContainer = SobreMarronContenedorOscuro,
    tertiary = OlivaTerciarioOscuro,
    onTertiary = SobreOlivaTerciarioOscuro,
    tertiaryContainer = OlivaContenedorOscuro,
    onTertiaryContainer = SobreOlivaContenedorOscuro,
    error = RojoErrorOscuro,
    onError = SobreRojoErrorOscuro,
    errorContainer = RojoErrorContenedorOscuro,
    onErrorContainer = SobreRojoErrorContenedorOscuro,
    background = FondoOscuro,
    onBackground = TextoSobreFondoOscuro,
    surface = FondoOscuro,
    onSurface = TextoSobreFondoOscuro,
    surfaceVariant = SuperficieVarianteOscuro,
    onSurfaceVariant = TextoSobreSuperficieVarianteOscuro,
    outline = BordeOscuro,
    outlineVariant = BordeVarianteOscuro,
    // NUEVO (rediseño): grises de las tarjetas y de la barra inferior (ver Color.kt)
    surfaceContainerLowest = FondoOscuro,
    surfaceContainerLow = SuperficieBajaOscuro,
    surfaceContainer = BarraOscuro,
    surfaceContainerHigh = TarjetaAltaOscuro,
    surfaceContainerHighest = TarjetaOscuro,
    // NUEVO: colores "invertidos". Los usa el Snackbar (aviso de "Operación guardada"):
    // fondo claro y texto oscuro para que destaque sobre la app oscura.
    inverseSurface = TextoSobreFondoOscuro,
    inverseOnSurface = TarjetaOscuro,
    inversePrimary = NaranjaPrimario
)

/*
 * ESQUEMA DE COLORES PARA TEMA CLARO (el de los mockups de la UT1)
 * Se queda definido por si en el futuro se quiere volver a usar.
 */
private val LightColorScheme = lightColorScheme(
    primary = NaranjaPrimario,
    onPrimary = SobreNaranjaPrimario,
    primaryContainer = NaranjaContenedor,
    onPrimaryContainer = SobreNaranjaContenedor,
    secondary = MarronSecundario,
    onSecondary = SobreMarronSecundario,
    secondaryContainer = MarronContenedor,
    onSecondaryContainer = SobreMarronContenedor,
    tertiary = OlivaTerciario,
    onTertiary = SobreOlivaTerciario,
    tertiaryContainer = OlivaContenedor,
    onTertiaryContainer = SobreOlivaContenedor,
    error = RojoError,
    onError = SobreRojoError,
    errorContainer = RojoErrorContenedor,
    onErrorContainer = SobreRojoErrorContenedor,
    background = FondoClaro,
    onBackground = TextoSobreFondoClaro,
    surface = FondoClaro,
    onSurface = TextoSobreFondoClaro,
    surfaceVariant = SuperficieVarianteClaro,
    onSurfaceVariant = TextoSobreSuperficieVarianteClaro,
    outline = BordeClaro,
    outlineVariant = BordeVarianteClaro
)

/*
 * MoneraTheme envuelve toda la app (se llama en MainActivity). Todo lo que esté
 * dentro usa estos colores a través de MaterialTheme.colorScheme.
 *
 * CAMBIO (rediseño): darkTheme ahora vale TRUE por defecto. Antes seguía el modo del
 * sistema (isSystemInDarkTheme()); ahora la app se ve SIEMPRE oscura, como las apps
 * cripto, porque el diseño nuevo está pensado para fondo oscuro.
 * dynamicColor: en Android 12+ podría coger los colores del fondo de pantalla del
 * usuario ("Material You"). Lo dejamos en FALSE para que se vea siempre NUESTRO naranja.
 */
@Composable
fun MoneraTheme(
    darkTheme: Boolean = true,
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    // Elegimos qué esquema usar según las dos opciones anteriores
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }

        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
