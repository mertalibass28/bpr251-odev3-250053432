package com.mertalibas.kitapligim.ag

sealed interface AramaDurumu {
    data object Bekliyor : AramaDurumu
    data object Yukleniyor : AramaDurumu
    data class Basarili(val sonuclar: List<KitapSonucu>) : AramaDurumu
    data class Hata(val mesaj: String) : AramaDurumu
}
