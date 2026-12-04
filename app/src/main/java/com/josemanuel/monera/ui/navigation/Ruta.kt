package com.josemanuel.monera.ui.navigation

import androidx.annotation.StringRes
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.ui.graphics.vector.ImageVector

sealed class Ruta(val path: String, val label: String, val icon: ImageVector) {

    object PerfilScreen : Ruta (
        path = "perfil",
        label = "Mi perfil",
        icon = Icons.Default.AccountCircle
    )

    object ListaOperacionesScreen : Ruta (
        path = "operaciones",
        label = "Mis operaciones",
        icon = Icons.Default.List
    )

    object FormularioNuevaOperacionScreen : Ruta (
        path = "formulario",
        label = "Nueva operación",
        icon = Icons.Default.Add
    )

    object DetalleScreen : Ruta (
        path = "detalle/{operacionId}",
        label = "Detalles",
        icon = Icons.Filled.Info
    ) {
        //Función que construye la ruta en base a un id
        fun crearRuta(operacionId: Int) ="detalle/$operacionId"
    }

    object MercadoScreen : Ruta (
        path = "mercado",
        label = "Mercado",
        icon = Icons.Default.ShoppingCart
    )
}