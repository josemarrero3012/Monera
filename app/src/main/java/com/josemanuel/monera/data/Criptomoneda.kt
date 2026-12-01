package com.josemanuel.monera.data

import androidx.compose.ui.graphics.Color

//Le pido a la IA las criptomonedas que voy a usar
enum class Criptomoneda(val nombre: String, val simbolo: String, val color: Color) {
    BITCOIN("Bitcoin", "BTC", Color(0xFFF7931A)),
    ETHEREUM("Ethereum", "ETH", Color(0xFF627EEA)),
    TETHER("Tether", "USDT", Color(0xFF26A17B)),
    BNB("BNB", "BNB", Color(0xFFF3BA2F)),
    SOLANA("Solana", "SOL", Color(0xFF9945FF)),
    XRP("XRP", "XRP", Color(0xFF000000)),
    USD_COIN("USD Coin", "USDC", Color(0xFF2775CA)),
    CARDANO("Cardano", "ADA", Color(0xFF0033AD)),
    DOGECOIN("Dogecoin", "DOGE", Color(0xFFC2A633)),
    TRON("TRON", "TRX", Color(0xFFEB0029)),
    POLKADOT("Polkadot", "DOT", Color(0xFFE6007A)),
    CHAINLINK("Chainlink", "LINK", Color(0xFF2A5ADA)),
    AVALANCHE("Avalanche", "AVAX", Color(0xFFE84142)),
    LITECOIN("Litecoin", "LTC", Color(0xFF345D9D)),
    POLYGON("Polygon", "POL", Color(0xFF8247E5)),
    SHIBA_INU("Shiba Inu", "SHIB", Color(0xFFFFA409)),
    STELLAR("Stellar", "XLM", Color(0xFF000000)),
    MONERO("Monero", "XMR", Color(0xFFFF6600));
}