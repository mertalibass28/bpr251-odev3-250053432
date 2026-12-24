package com.mertalibas.kitapligim.ag

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class AramaYaniti(
    val docs: List<KitapSonucu> = emptyList()
)

@Serializable
data class KitapSonucu(
    val key: String,
    val title: String,
    @SerialName("author_name")
    val yazarlar: List<String>? = null,
    @SerialName("first_publish_year")
    val ilkYayinYili: Int? = null
)
