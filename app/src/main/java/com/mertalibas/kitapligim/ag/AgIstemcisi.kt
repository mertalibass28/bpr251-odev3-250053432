package com.mertalibas.kitapligim.ag

import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory

object AgIstemcisi {
    private const val TABAN_ADRES = "https://openlibrary.org/"

    private val jsonAyarlari = Json {
        ignoreUnknownKeys = true
    }

    private val retrofit: Retrofit by lazy {
        Retrofit.Builder()
            .baseUrl(TABAN_ADRES)
            .addConverterFactory(
                jsonAyarlari.asConverterFactory("application/json".toMediaType())
            )
            .build()
    }

    val servis: OpenLibraryServisi by lazy {
        retrofit.create(OpenLibraryServisi::class.java)
    }
}
