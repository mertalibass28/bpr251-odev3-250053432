package com.mertalibas.kitapligim.veri

import androidx.room3.Dao
import androidx.room3.Delete
import androidx.room3.Insert
import androidx.room3.Query
import androidx.room3.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface KitapDao {
    @Query("SELECT * FROM kitaplar ORDER BY ad ASC")
    fun tumKitaplariGetir(): Flow<List<KitapKaydi>>

    @Query("SELECT COUNT(*) FROM kitaplar")
    suspend fun kitapSayisi(): Int

    @Query("SELECT * FROM kitaplar WHERE openLibraryAnahtari = :anahtar LIMIT 1")
    suspend fun anahtaraGoreKitapGetir(anahtar: String): KitapKaydi?

    @Insert
    suspend fun ekle(kitap: KitapKaydi)

    @Update
    suspend fun guncelle(kitap: KitapKaydi)

    @Delete
    suspend fun sil(kitap: KitapKaydi)
}
