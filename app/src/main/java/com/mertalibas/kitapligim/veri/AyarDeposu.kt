package com.mertalibas.kitapligim.veri

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

// DataStore dosya seviyesinde, sinif disinda tanimlanmalidir (tek ornek kurali).
val Context.ayarDataStore by preferencesDataStore(name = "ayarlar")

class AyarDeposu(private val context: Context) {
    private val seciliTurAnahtari = stringPreferencesKey("secili_tur")

    val seciliTurAkisi: Flow<String> = context.ayarDataStore.data.map { tercihler ->
        tercihler[seciliTurAnahtari] ?: VARSAYILAN_TUR
    }

    suspend fun seciliTuruKaydet(tur: String) {
        context.ayarDataStore.edit { tercihler ->
            tercihler[seciliTurAnahtari] = tur
        }
    }

    companion object {
        const val VARSAYILAN_TUR = "Tümü"
    }
}
