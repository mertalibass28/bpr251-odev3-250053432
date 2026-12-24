package com.mertalibas.kitapligim.ekranlar

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.mertalibas.kitapligim.R
import com.mertalibas.kitapligim.bilesenler.KitapKarti
import com.mertalibas.kitapligim.veri.KitapKaydi

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ListeEkrani(
    kitaplar: List<KitapKaydi>,
    seciliTur: String,
    turSecildi: (String) -> Unit,
    kitabaTiklandi: (Int) -> Unit,
    ekleyeTiklandi: () -> Unit,
    kitapBulaTiklandi: () -> Unit
) {
    val turler = listOf(
        stringResource(R.string.tur_tumu),
        stringResource(R.string.tur_roman),
        stringResource(R.string.tur_bilim),
        stringResource(R.string.tur_tarih),
        stringResource(R.string.tur_kisisel_gelisim),
        stringResource(R.string.tur_diger)
    )

    val toplamOkunan = kitaplar.sumOf { it.okunanSayfa }
    val toplamSayfa = kitaplar.sumOf { it.sayfaSayisi }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(text = stringResource(R.string.liste_baslik)) },
                actions = {
                    IconButton(onClick = kitapBulaTiklandi) {
                        Icon(
                            imageVector = Icons.Default.Search,
                            contentDescription = stringResource(R.string.buton_kitap_bul)
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary,
                    actionIconContentColor = MaterialTheme.colorScheme.onPrimary
                )
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = ekleyeTiklandi) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = stringResource(R.string.buton_ekle)
                )
            }
        },
        bottomBar = {
            Surface(
                tonalElevation = 3.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = stringResource(R.string.kimlik_satiri),
                    style = MaterialTheme.typography.labelMedium,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 10.dp, horizontal = 12.dp)
                )
            }
        }
    ) { icBosluk ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(icBosluk)
        ) {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(turler) { tur ->
                    FilterChip(
                        selected = tur == seciliTur,
                        onClick = { turSecildi(tur) },
                        label = { Text(text = tur) }
                    )
                }
            }

            Text(
                text = stringResource(R.string.ozet_satiri, kitaplar.size, toplamOkunan, toplamSayfa),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
            )

            if (kitaplar.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = stringResource(R.string.bos_liste_mesaji),
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(kitaplar, key = { it.id }) { kitap ->
                        KitapKarti(
                            kitap = kitap,
                            tiklandi = { kitabaTiklandi(kitap.id) }
                        )
                    }
                }
            }
        }
    }
}
