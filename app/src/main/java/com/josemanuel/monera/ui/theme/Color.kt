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

// ===================== TEMA OSCURO (REDISEÑO "APP CRIPTO") =====================
// CAMBIO (rediseño): estos colores salen del mockup "Monera · Rediseño cripto".
// Fondo casi negro y cálido, tarjetas en gris oscuro y el naranja como color principal.
// En oscuro el naranja es MÁS CLARO (#FF9A3D) que en claro (#8B5000) para que destaque
// y se lea bien sobre el fondo negro.

val NaranjaPrimarioOscuro = Color(0xFFFF9A3D)          // botones, cifras destacadas
val SobreNaranjaPrimarioOscuro = Color(0xFF2A1300)     // texto encima del botón naranja
val NaranjaContenedorOscuro = Color(0xFF4A2A0C)        // naranja oscuro para fondos suaves
val SobreNaranjaContenedorOscuro = Color(0xFFFFD9B8)

// NUEVO: en Material 3 la "pastilla" de la pestaña activa de la NavigationBar y los
// FilterChip seleccionados usan el rol SECONDARY CONTAINER. Le damos el mismo naranja
// oscuro para que la pestaña activa se vea naranja, como en el mockup.
val MarronSecundarioOscuro = Color(0xFFE1C1A4)
val SobreMarronSecundarioOscuro = Color(0xFF402C18)
val MarronContenedorOscuro = Color(0xFF4A2A0C)
val SobreMarronContenedorOscuro = Color(0xFFFFD9B8)

val OlivaTerciarioOscuro = Color(0xFFC0CC9A)
val SobreOlivaTerciarioOscuro = Color(0xFF2B3410)
val OlivaContenedorOscuro = Color(0xFF414B24)
val SobreOlivaContenedorOscuro = Color(0xFFDCE8B4)

val RojoErrorOscuro = Color(0xFFFFB4AB)
val SobreRojoErrorOscuro = Color(0xFF690005)
val RojoErrorContenedorOscuro = Color(0xFF5C1A14)      // fondo del botón Eliminar
val SobreRojoErrorContenedorOscuro = Color(0xFFFFDAD5)

val FondoOscuro = Color(0xFF110E0C)                    // fondo casi negro y cálido
val TextoSobreFondoOscuro = Color(0xFFF5EFEA)
val SuperficieVarianteOscuro = Color(0xFF262019)
val TextoSobreSuperficieVarianteOscuro = Color(0xFFB3A89F) // texto gris secundario
val BordeOscuro = Color(0xFF4A413A)                    // borde de los OutlinedTextField
val BordeVarianteOscuro = Color(0xFF332C26)            // divisores y bordes finos

// NUEVO: los "surface container" son los grises de las tarjetas y barras.
// Card usa surfaceContainerHighest y NavigationBar usa surfaceContainer, así que
// cambiando estos roles TODAS las Card de la app pasan a gris oscuro sin tocarlas una a una.
val TarjetaOscuro = Color(0xFF1C1815)                  // Card (surfaceContainerHighest)
val TarjetaAltaOscuro = Color(0xFF262019)              // cajitas dentro de las Card
val BarraOscuro = Color(0xFF1A1613)                    // NavigationBar (surfaceContainer)
val SuperficieBajaOscuro = Color(0xFF161210)

// ===================== COLORES PROPIOS DE LA APP =====================
// Material 3 no tiene roles para "compra", "venta" o "ganancia", así que los
// definimos aparte y los usaremos directamente en las pantallas que los necesiten.
// (Ejemplo: Text(text = "...", color = VerdeGanancia))

val ChipCompra = Color(0xFFD6E3FF)        // fondo de la etiqueta "Compra" (azul suave)
val ChipVenta = Color(0xFFC2EDE3)         // fondo de la etiqueta "Venta" (verde agua suave)
val TextoChip = Color(0xFF1B1B1F)         // texto encima de esos chips

// CAMBIO (rediseño): verde y rojo más claros para que se lean sobre el fondo oscuro.
// Se usan en el importe de la lista: venta en verde (+, dinero que vuelve) y compra en rojo (−).
val VerdeGanancia = Color(0xFF5BD68A)
val RojoPerdida = Color(0xFFFF8A80)

// CAMBIO (rediseño): texto y fondo de la "pastilla" Compra / Venta, versión oscura.
val ColorCompra = Color(0xFF8DB6FF)       // azul claro
val ColorVenta = Color(0xFF4FD1B2)        // verde azulado
val FondoCompra = Color(0xFF1B2740)       // NUEVO: fondo de la pastilla "Compra"
val FondoVenta = Color(0xFF0F3029)        // NUEVO: fondo de la pastilla "Venta"
