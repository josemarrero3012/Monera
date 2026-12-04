package com.josemanuel.monera.ui.theme

import android.os.Build
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext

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
    surfaceContainerLowest = FondoOscuro,
    surfaceContainerLow = SuperficieBajaOscuro,
    surfaceContainer = BarraOscuro,
    surfaceContainerHigh = TarjetaAltaOscuro,
    surfaceContainerHighest = TarjetaOscuro,
    inverseSurface = TextoSobreFondoOscuro,
    inverseOnSurface = TarjetaOscuro,
    inversePrimary = NaranjaPrimario
)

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

@Composable
fun MoneraTheme(
    darkTheme: Boolean = true,
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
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
