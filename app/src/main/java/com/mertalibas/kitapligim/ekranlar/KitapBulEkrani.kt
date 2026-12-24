package com.mertalibas.kitapligim.ekranlar

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.mertalibas.kitapligim.R
import com.mertalibas.kitapligim.ag.AramaDurumu
import com.mertalibas.kitapligim.ag.KitapSonucu

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun KitapBulEkrani(
    aramaDurumu: AramaDurumu,
    mevcutAnahtarlar: Set<String>,
    ara: (String) -> Unit,
    tekrarDene: () -> Unit,
    kitapligaEkle: (KitapSonucu, Int) -> Unit,
    geriDon: () -> Unit
) {
    var sorgu by remember { mutableStateOf("") }
    var sorguHatasi by remember { mutableStateOf(false) }
    var secilenSonuc by remember { mutableStateOf<KitapSonucu?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(text = stringResource(R.string.kitap_bul_baslik)) },
                navigationIcon = {
                    IconButton(onClick = geriDon) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.geri_don)
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary,
                    navigationIconContentColor = MaterialTheme.colorScheme.onPrimary
                )
            )
        }
    ) { icBosluk ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(icBosluk)
                .padding(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.Top
            ) {
                OutlinedTextField(
                    value = sorgu,
                    onValueChange = {
                        sorgu = it
                        sorguHatasi = false
                    },
                    placeholder = { Text(text = stringResource(R.string.arama_ipucu)) },
                    isError = sorguHatasi,
                    supportingText = if (sorguHatasi) {
                        { Text(text = stringResource(R.string.hata_en_az_2_karakter)) }
                    } else null,
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )

                Button(
                    onClick = {
                        if (sorgu.trim().length < 2) {
                            sorguHatasi = true
                        } else {
                            ara(sorgu)
                        }
                    },
                    modifier = Modifier.padding(top = 4.dp)
                ) {
                    Text(text = stringResource(R.string.buton_ara))
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            when (aramaDurumu) {
                AramaDurumu.Bekliyor -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text(
                            text = stringResource(R.string.bekliyor_mesaji),
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.padding(16.dp)
                        )
                    }
                }

                AramaDurumu.Yukleniyor -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            CircularProgressIndicator()
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(text = stringResource(R.string.yukleniyor_mesaji))
                        }
                    }
                }

                is AramaDurumu.Hata -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text(
                                text = aramaDurumu.mesaj,
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.error
                            )
                            Button(onClick = tekrarDene) {
                                Text(text = stringResource(R.string.buton_tekrar_dene))
                            }
                        }
                    }
                }

                is AramaDurumu.Basarili -> {
                    if (aramaDurumu.sonuclar.isEmpty()) {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Text(text = stringResource(R.string.sonuc_bulunamadi))
                        }
                    } else {
                        LazyColumn(
                            contentPadding = PaddingValues(vertical = 4.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.fillMaxSize()
                        ) {
                            items(aramaDurumu.sonuclar, key = { it.key }) { sonuc ->
                                val kitapliktaMi = sonuc.key in mevcutAnahtarlar
                                AramaSonucKarti(
                                    sonuc = sonuc,
                                    kitapliktaMi = kitapliktaMi,
                                    ekleTiklandi = { secilenSonuc = sonuc }
                                )
                            }
                        }
                    }
                }
            }
        }

        val hedef = secilenSonuc
        if (hedef != null) {
            SayfaSayisiDialog(
                kitapBasligi = hedef.title,
                kapat = { secilenSonuc = null },
                onayla = { sayfa ->
                    kitapligaEkle(hedef, sayfa)
                    secilenSonuc = null
                }
            )
        }
    }
}

@Composable
private fun AramaSonucKarti(
    sonuc: KitapSonucu,
    kitapliktaMi: Boolean,
    ekleTiklandi: () -> Unit
) {
    val yazarMetni = sonuc.yazarlar
        ?.filter { it.isNotBlank() }
        ?.takeIf { it.isNotEmpty() }
        ?.joinToString(", ")
        ?: stringResource(R.string.yazar_bilinmiyor)

    val yilMetni = sonuc.ilkYayinYili?.toString() ?: stringResource(R.string.yil_bilinmiyor)

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(text = sonuc.title, style = MaterialTheme.typography.titleMedium)
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = yazarMetni,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = stringResource(R.string.ilk_yayin_yili, yilMetni),
                style = MaterialTheme.typography.labelMedium
            )
            Spacer(modifier = Modifier.height(8.dp))

            if (kitapliktaMi) {
                Text(
                    text = stringResource(R.string.zaten_kitaplikta),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.tertiary
                )
            } else {
                OutlinedButton(onClick = ekleTiklandi) {
                    Text(text = stringResource(R.string.buton_kitapliga_ekle))
                }
            }
        }
    }
}

@Composable
private fun SayfaSayisiDialog(
    kitapBasligi: String,
    kapat: () -> Unit,
    onayla: (Int) -> Unit
) {
    var sayfaMetni by remember { mutableStateOf("") }
    var hatali by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = kapat,
        title = { Text(text = stringResource(R.string.dialog_sayfa_baslik)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(text = stringResource(R.string.dialog_sayfa_aciklama, kitapBasligi))
                OutlinedTextField(
                    value = sayfaMetni,
                    onValueChange = {
                        sayfaMetni = it
                        hatali = false
                    },
                    label = { Text(text = stringResource(R.string.etiket_toplam_sayfa)) },
                    isError = hatali,
                    supportingText = if (hatali) {
                        { Text(text = stringResource(R.string.hata_sayfa_1_5000)) }
                    } else null,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    val sayi = sayfaMetni.toIntOrNull()
                    if (sayi == null || sayi !in 1..5000) {
                        hatali = true
                    } else {
                        onayla(sayi)
                    }
                }
            ) {
                Text(text = stringResource(R.string.buton_kaydet))
            }
        },
        dismissButton = {
            TextButton(onClick = kapat) {
                Text(text = stringResource(R.string.iptal))
            }
        }
    )
}
