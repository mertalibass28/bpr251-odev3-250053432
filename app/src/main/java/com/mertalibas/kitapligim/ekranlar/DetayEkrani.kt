package com.mertalibas.kitapligim.ekranlar

import android.content.Intent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.mertalibas.kitapligim.R
import com.mertalibas.kitapligim.veri.KitapKaydi

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetayEkrani(
    kitap: KitapKaydi?,
    guncelle: (KitapKaydi, Int, Int?) -> Unit,
    sil: (KitapKaydi) -> Unit,
    geriDon: () -> Unit
) {
    val context = LocalContext.current

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(text = stringResource(R.string.detay_baslik)) },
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
        if (kitap == null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(icBosluk),
                contentAlignment = Alignment.Center
            ) {
                Text(text = stringResource(R.string.kitap_bulunamadi))
            }
            return@Scaffold
        }

        var sayfaGirdisi by remember(kitap.id, kitap.okunanSayfa) {
            mutableStateOf(kitap.okunanSayfa.toString())
        }
        var seciliPuan by remember(kitap.id, kitap.puan) {
            mutableStateOf(kitap.puan)
        }
        var sayfaHatasi by remember { mutableStateOf(false) }
        var silmeDialogAcik by remember { mutableStateOf(false) }
        val paylasMetni = stringResource(
            R.string.paylas_sablon,
            kitap.ad,
            kitap.yazar,
            kitap.okunanSayfa,
            kitap.sayfaSayisi
        )
        val paylasBaslik = stringResource(R.string.paylas_baslik)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(icBosluk)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(text = kitap.ad, style = MaterialTheme.typography.titleLarge)
            Text(
                text = "${stringResource(R.string.etiket_yazar)}: ${kitap.yazar}",
                style = MaterialTheme.typography.bodyMedium
            )
            Text(
                text = "${stringResource(R.string.etiket_tur)}: ${kitap.tur}",
                style = MaterialTheme.typography.bodyMedium
            )

            OutlinedTextField(
                value = sayfaGirdisi,
                onValueChange = { yeni ->
                    sayfaGirdisi = yeni
                    sayfaHatasi = false
                },
                label = { Text(text = stringResource(R.string.etiket_okunan_sayfa, kitap.sayfaSayisi)) },
                isError = sayfaHatasi,
                supportingText = if (sayfaHatasi) {
                    { Text(text = stringResource(R.string.hata_sayfa_araligi, kitap.sayfaSayisi)) }
                } else {
                    null
                },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Text(text = stringResource(R.string.etiket_puan), style = MaterialTheme.typography.labelMedium)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                (1..5).forEach { puan ->
                    FilterChip(
                        selected = seciliPuan == puan,
                        onClick = { seciliPuan = if (seciliPuan == puan) null else puan },
                        label = { Text(text = puan.toString()) }
                    )
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            Button(
                onClick = {
                    val sayi = sayfaGirdisi.toIntOrNull()
                    if (sayi == null || sayi !in 0..kitap.sayfaSayisi) {
                        sayfaHatasi = true
                    } else {
                        guncelle(kitap, sayi, seciliPuan)
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(text = stringResource(R.string.buton_guncelle))
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedButton(
                    onClick = {
                        val intent = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(Intent.EXTRA_TEXT, paylasMetni)
                        }
                        context.startActivity(Intent.createChooser(intent, paylasBaslik))
                    },
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(imageVector = Icons.Default.Share, contentDescription = null)
                    Text(text = " ${stringResource(R.string.buton_paylas)}")
                }

                OutlinedButton(
                    onClick = { silmeDialogAcik = true },
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(imageVector = Icons.Default.Delete, contentDescription = null)
                    Text(text = " ${stringResource(R.string.buton_sil)}")
                }
            }
        }

        if (silmeDialogAcik) {
            AlertDialog(
                onDismissRequest = { silmeDialogAcik = false },
                title = { Text(text = stringResource(R.string.silme_onay_baslik)) },
                text = { Text(text = stringResource(R.string.silme_onay_mesaj, kitap.ad)) },
                confirmButton = {
                    TextButton(
                        onClick = {
                            silmeDialogAcik = false
                            sil(kitap)
                        }
                    ) {
                        Text(text = stringResource(R.string.evet_sil))
                    }
                },
                dismissButton = {
                    TextButton(onClick = { silmeDialogAcik = false }) {
                        Text(text = stringResource(R.string.iptal))
                    }
                }
            )
        }
    }
}
