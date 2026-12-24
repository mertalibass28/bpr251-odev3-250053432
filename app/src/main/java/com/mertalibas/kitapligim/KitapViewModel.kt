package com.mertalibas.kitapligim

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.mertalibas.kitapligim.ag.AgIstemcisi
import com.mertalibas.kitapligim.ag.AramaDurumu
import com.mertalibas.kitapligim.ag.KitapSonucu
import com.mertalibas.kitapligim.veri.AyarDeposu
import com.mertalibas.kitapligim.veri.KitapKaydi
import com.mertalibas.kitapligim.veri.KitaplikVeritabani
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.serialization.SerializationException
import retrofit2.HttpException
import java.io.IOException

class KitapViewModel(application: Application) : AndroidViewModel(application) {
    private val kitapDao = KitaplikVeritabani.ornekAl(application).kitapDao()
    private val ayarDeposu = AyarDeposu(application)

    // Tek dogruluk kaynagi: Room'dan gelen tum kitap akisi
    val tumKitaplar: StateFlow<List<KitapKaydi>> = kitapDao.tumKitaplariGetir()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList()
        )

    // DataStore'da kalici olarak saklanan secili tur
    val seciliTur: StateFlow<String> = ayarDeposu.seciliTurAkisi
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = AyarDeposu.VARSAYILAN_TUR
        )

    // Room kitap akisi ile DataStore secili tur akisinin birlesimi
    val filtrelenmisKitaplar: StateFlow<List<KitapKaydi>> = combine(
        kitapDao.tumKitaplariGetir(),
        ayarDeposu.seciliTurAkisi
    ) { kitaplar, tur ->
        if (tur == AyarDeposu.VARSAYILAN_TUR) {
            kitaplar
        } else {
            kitaplar.filter { it.tur == tur }
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = emptyList()
    )

    private val _aramaDurumu = MutableStateFlow<AramaDurumu>(AramaDurumu.Bekliyor)
    val aramaDurumu: StateFlow<AramaDurumu> = _aramaDurumu.asStateFlow()

    private var sonAramaSorgusu: String = ""

    init {
        ornekVerileriKontrolEtVeEkle()
    }

    private fun ornekVerileriKontrolEtVeEkle() {
        viewModelScope.launch {
            if (kitapDao.kitapSayisi() == 0) {
                ornekKitaplar().forEach { kitap ->
                    kitapDao.ekle(kitap)
                }
            }
        }
    }

    fun turSec(yeniTur: String) {
        viewModelScope.launch {
            ayarDeposu.seciliTuruKaydet(yeniTur)
        }
    }

    fun kitapEkle(ad: String, yazar: String, tur: String, sayfaSayisi: Int) {
        viewModelScope.launch {
            kitapDao.ekle(
                KitapKaydi(
                    ad = ad.trim(),
                    yazar = yazar.trim(),
                    tur = tur,
                    sayfaSayisi = sayfaSayisi
                )
            )
        }
    }

    fun openLibraryKitapEkle(sonuc: KitapSonucu, sayfaSayisi: Int) {
        viewModelScope.launch {
            val mevcut = kitapDao.anahtaraGoreKitapGetir(sonuc.key)
            if (mevcut != null) return@launch

            val yazarMetni = sonuc.yazarlar
                ?.filter { it.isNotBlank() }
                ?.takeIf { it.isNotEmpty() }
                ?.joinToString(", ")
                ?: "Yazar bilinmiyor"

            kitapDao.ekle(
                KitapKaydi(
                    ad = sonuc.title.trim(),
                    yazar = yazarMetni,
                    tur = "Diğer",
                    sayfaSayisi = sayfaSayisi,
                    openLibraryAnahtari = sonuc.key
                )
            )
        }
    }

    fun kitapGuncelle(kitap: KitapKaydi, yeniOkunanSayfa: Int, yeniPuan: Int?) {
        viewModelScope.launch {
            val guvenliSayfa = yeniOkunanSayfa.coerceIn(0, kitap.sayfaSayisi)
            val guncellenmis = kitap.copy(
                okunanSayfa = guvenliSayfa,
                puan = yeniPuan
            )
            kitapDao.guncelle(guncellenmis)
        }
    }

    fun kitapSil(kitap: KitapKaydi) {
        viewModelScope.launch {
            kitapDao.sil(kitap)
        }
    }

    fun kitapAra(sorgu: String) {
        val temiz = sorgu.trim()
        if (temiz.length < 2) return
        sonAramaSorgusu = temiz

        viewModelScope.launch {
            _aramaDurumu.value = AramaDurumu.Yukleniyor
            try {
                val yanit = AgIstemcisi.servis.kitapAra(sorgu = temiz)
                _aramaDurumu.value = AramaDurumu.Basarili(yanit.docs)
            } catch (_: IOException) {
                _aramaDurumu.value = AramaDurumu.Hata("Bağlantı kurulamadı")
            } catch (e: HttpException) {
                _aramaDurumu.value = AramaDurumu.Hata("İstek hatalı (kod ${e.code()})")
            } catch (_: SerializationException) {
                _aramaDurumu.value = AramaDurumu.Hata("Beklenmeyen yanıt")
            }
        }
    }

    fun tekrarDene() {
        if (sonAramaSorgusu.length >= 2) {
            kitapAra(sonAramaSorgusu)
        }
    }

    private fun ornekKitaplar(): List<KitapKaydi> = listOf(
        KitapKaydi(ad = "Kürk Mantolu Madonna", yazar = "Sabahattin Ali", tur = "Roman", sayfaSayisi = 160, okunanSayfa = 160, puan = 5),
        KitapKaydi(ad = "İnce Memed", yazar = "Yaşar Kemal", tur = "Roman", sayfaSayisi = 436, okunanSayfa = 120, puan = null),
        KitapKaydi(ad = "Kozmos", yazar = "Carl Sagan", tur = "Bilim", sayfaSayisi = 396, okunanSayfa = 50, puan = null),
        KitapKaydi(ad = "Zamanın Kısa Tarihi", yazar = "Stephen Hawking", tur = "Bilim", sayfaSayisi = 256, okunanSayfa = 80, puan = null),
        KitapKaydi(ad = "Nutuk", yazar = "Mustafa Kemal Atatürk", tur = "Tarih", sayfaSayisi = 600, okunanSayfa = 200, puan = 5),
        KitapKaydi(ad = "Sapiens", yazar = "Yuval Noah Harari", tur = "Tarih", sayfaSayisi = 412, okunanSayfa = 412, puan = 4),
        KitapKaydi(ad = "Atomik Alışkanlıklar", yazar = "James Clear", tur = "Kişisel Gelişim", sayfaSayisi = 320, okunanSayfa = 95, puan = null),
        KitapKaydi(ad = "Simyacı", yazar = "Paulo Coelho", tur = "Roman", sayfaSayisi = 184, okunanSayfa = 184, puan = 4)
    )
}
