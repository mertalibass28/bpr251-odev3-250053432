package com.mertalibas.kitapligim.ekranlar

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.mertalibas.kitapligim.R

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EkleEkrani(
    kaydet: (ad: String, yazar: String, tur: String, sayfaSayisi: Int) -> Unit,
    geriDon: () -> Unit
) {
    val turler = listOf(
        stringResource(R.string.tur_roman),
        stringResource(R.string.tur_bilim),
        stringResource(R.string.tur_tarih),
        stringResource(R.string.tur_kisisel_gelisim),
        stringResource(R.string.tur_diger)
    )

    var ad by remember { mutableStateOf("") }
    var yazar by remember { mutableStateOf("") }
    var seciliTur by remember { mutableStateOf(turler.first()) }
    var sayfaGirdisi by remember { mutableStateOf("") }

    var adHatasi by remember { mutableStateOf(false) }
    var yazarHatasi by remember { mutableStateOf(false) }
    var sayfaHatasi by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(text = stringResource(R.string.ekle_baslik)) },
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
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedTextField(
                value = ad,
                onValueChange = {
                    ad = it
                    adHatasi = false
                },
                label = { Text(text = stringResource(R.string.etiket_kitap_adi)) },
                isError = adHatasi,
                supportingText = if (adHatasi) {
                    { Text(text = stringResource(R.string.hata_bos_alan)) }
                } else null,
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = yazar,
                onValueChange = {
                    yazar = it
                    yazarHatasi = false
                },
                label = { Text(text = stringResource(R.string.etiket_yazar)) },
                isError = yazarHatasi,
                supportingText = if (yazarHatasi) {
                    { Text(text = stringResource(R.string.hata_bos_alan)) }
                } else null,
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Text(text = stringResource(R.string.etiket_tur), style = MaterialTheme.typography.labelMedium)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(turler) { tur ->
                    FilterChip(
                        selected = seciliTur == tur,
                        onClick = { seciliTur = tur },
                        label = { Text(text = tur) }
                    )
                }
            }

            OutlinedTextField(
                value = sayfaGirdisi,
                onValueChange = {
                    sayfaGirdisi = it
                    sayfaHatasi = false
                },
                label = { Text(text = stringResource(R.string.etiket_toplam_sayfa)) },
                isError = sayfaHatasi,
                supportingText = if (sayfaHatasi) {
                    { Text(text = stringResource(R.string.hata_sayfa_1_5000)) }
                } else null,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Button(
                onClick = {
                    val sayfa = sayfaGirdisi.toIntOrNull()
                    adHatasi = ad.isBlank()
                    yazarHatasi = yazar.isBlank()
                    sayfaHatasi = sayfa == null || sayfa !in 1..5000

                    if (!adHatasi && !yazarHatasi && !sayfaHatasi && sayfa != null) {
                        kaydet(ad, yazar, seciliTur, sayfa)
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(text = stringResource(R.string.buton_kaydet))
            }
        }
    }
}
