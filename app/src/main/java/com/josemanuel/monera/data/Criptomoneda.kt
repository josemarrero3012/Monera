package com.josemanuel.monera.data

import androidx.compose.ui.graphics.Color

enum class Criptomoneda(val nombre: String, val simbolo: String, val color: Color) {
    BITCOIN("Bitcoin", "BTC", Color(0xFFF7931A)),
    ETHEREUM("Ethereum", "ETH", Color(0xFF627EEA)),
    SOLANA("Solana", "SOL", Color(0xFF9945FF)),
    XRP("XRP", "XRP", Color(0xFF000000))
}