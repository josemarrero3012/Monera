package com.josemanuel.monera.ui.theme

import androidx.compose.ui.graphics.Color

/*
 * PALETA DE COLORES DE MONERA
 * ---------------------------
 * Basada en los mockups de la UT1: color principal NARANJA (tono tostado #8B5000).
 *
 * Material 3 trabaja con "roles" de color (primary, surface, error...), no con
 * colores sueltos. Cada rol tiene su pareja "on..." que es el color del texto o
 * icono que va ENCIMA de ese fondo (por ejemplo onPrimary = texto sobre un botón
 * primary). Así se garantiza que siempre haya buen contraste.
 *
 * Definimos dos juegos: uno para tema claro y otro para tema oscuro.
 * Formato: Color(0xAARRGGBB) -> AA = opacidad (FF = opaco), luego rojo, verde, azul.
 */

// ===================== TEMA CLARO =====================

// Primario: botones, barra inferior seleccionada, elementos más importantes
val NaranjaPrimario = Color(0xFF8B5000)
val SobreNaranjaPrimario = Color(0xFFFFFFFF)
val NaranjaContenedor = Color(0xFFFFDCBE)        // fondo suave (Card de resumen, chips)
val SobreNaranjaContenedor = Color(0xFF2C1600)

// Secundario: elementos de apoyo (tono marrón, de la misma familia que el naranja)
val MarronSecundario = Color(0xFF725A42)
val SobreMarronSecundario = Color(0xFFFFFFFF)
val MarronContenedor = Color(0xFFFFDDC1)
val SobreMarronContenedor = Color(0xFF2A1706)

// Terciario: color de acento que contrasta (verde oliva)
val OlivaTerciario = Color(0xFF58633A)
val SobreOlivaTerciario = Color(0xFFFFFFFF)
val OlivaContenedor = Color(0xFFDCE8B4)
val SobreOlivaContenedor = Color(0xFF161E01)

// Error: mensajes de error en formularios, botón eliminar
val RojoError = Color(0xFFBA1A1A)
val SobreRojoError = Color(0xFFFFFFFF)
val RojoErrorContenedor = Color(0xFFFFDAD6)
val SobreRojoErrorContenedor = Color(0xFF410002)

// Fondos y superficies (blanco ligeramente cálido, como en los mockups)
val FondoClaro = Color(0xFFFFF8F4)
val TextoSobreFondoClaro = Color(0xFF201B16)
val SuperficieVarianteClaro = Color(0xFFF2DFD1)
val TextoSobreSuperficieVarianteClaro = Color(0xFF51453A)
val BordeClaro = Color(0xFF837468)                // borde de los OutlinedTextField
val BordeVarianteClaro = Color(0xFFD5C3B5)        // divisores

// ===================== TEMA OSCURO =====================
// En oscuro se usan tonos MÁS CLAROS de los mismos colores para que destaquen
// sobre el fondo oscuro.

val NaranjaPrimarioOscuro = Color(0xFFFFB870)
val SobreNaranjaPrimarioOscuro = Color(0xFF4A2800)
val NaranjaContenedorOscuro = Color(0xFF693C00)
val SobreNaranjaContenedorOscuro = Color(0xFFFFDCBE)

val MarronSecundarioOscuro = Color(0xFFE1C1A4)
val SobreMarronSecundarioOscuro = Color(0xFF402C18)
val MarronContenedorOscuro = Color(0xFF59422C)
val SobreMarronContenedorOscuro = Color(0xFFFFDDC1)

val OlivaTerciarioOscuro = Color(0xFFC0CC9A)
val SobreOlivaTerciarioOscuro = Color(0xFF2B3410)
val OlivaContenedorOscuro = Color(0xFF414B24)
val SobreOlivaContenedorOscuro = Color(0xFFDCE8B4)

val RojoErrorOscuro = Color(0xFFFFB4AB)
val SobreRojoErrorOscuro = Color(0xFF690005)
val RojoErrorContenedorOscuro = Color(0xFF93000A)
val SobreRojoErrorContenedorOscuro = Color(0xFFFFDAD6)

val FondoOscuro = Color(0xFF18120C)
val TextoSobreFondoOscuro = Color(0xFFEDE0D6)
val SuperficieVarianteOscuro = Color(0xFF51453A)
val TextoSobreSuperficieVarianteOscuro = Color(0xFFD5C3B5)
val BordeOscuro = Color(0xFF9D8E81)
val BordeVarianteOscuro = Color(0xFF51453A)

// ===================== COLORES PROPIOS DE LA APP =====================
// Material 3 no tiene roles para "compra", "venta" o "ganancia", así que los
// definimos aparte y los usaremos directamente en las pantallas que los necesiten.
// (Ejemplo: Text(text = "...", color = VerdeGanancia))

val ChipCompra = Color(0xFFD6E3FF)        // fondo de la etiqueta "Compra" (azul suave)
val ChipVenta = Color(0xFFC2EDE3)         // fondo de la etiqueta "Venta" (verde agua suave)
val TextoChip = Color(0xFF1B1B1F)         // texto encima de esos chips

val VerdeGanancia = Color(0xFF2E7D32)     // balance positivo
val RojoPerdida = Color(0xFFBA1A1A)       // balance negativo (mismo rojo que el error)

// Texto/flecha del tipo de operación en la tarjeta de la lista (variante 1 del mockup)
val ColorCompra = Color(0xFF2B5EA7)       // azul: dinero que entra en cripto
val ColorVenta = Color(0xFF00796B)        // verde azulado: venta
