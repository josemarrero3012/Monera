package com.josemanuel.monera.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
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
    outlineVariant = BordeVarianteOscuro
)

/*
 * ESQUEMA DE COLORES PARA TEMA CLARO (el de los mockups)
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
 * darkTheme: por defecto sigue el modo claro/oscuro del sistema.
 * dynamicColor: en Android 12+ podría coger los colores del fondo de pantalla del
 * usuario ("Material You"). Lo ponemos en FALSE para que la app se vea siempre
 * con NUESTRO naranja, igual que en los mockups.
 */
@Composable
fun MoneraTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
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
