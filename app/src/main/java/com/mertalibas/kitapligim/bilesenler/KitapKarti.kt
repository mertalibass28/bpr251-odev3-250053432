package com.mertalibas.kitapligim.bilesenler

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.mertalibas.kitapligim.R
import com.mertalibas.kitapligim.veri.KitapKaydi

@Composable
fun KitapKarti(
    kitap: KitapKaydi,
    tiklandi: () -> Unit,
    modifier: Modifier = Modifier
) {
    val ilerleme = if (kitap.sayfaSayisi > 0) {
        (kitap.okunanSayfa.toFloat() / kitap.sayfaSayisi.toFloat()).coerceIn(0f, 1f)
    } else {
        0f
    }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = tiklandi),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = kitap.ad,
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text(
                        text = kitap.yazar,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                SuggestionChip(
                    onClick = tiklandi,
                    label = { Text(text = kitap.tur, style = MaterialTheme.typography.labelMedium) }
                )
            }

            Spacer(modifier = Modifier.height(8.dp))
            LinearProgressIndicator(
                progress = { ilerleme },
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(6.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = stringResource(R.string.sayfa_bilgisi, kitap.okunanSayfa, kitap.sayfaSayisi),
                    style = MaterialTheme.typography.labelMedium
                )
                Text(
                    text = kitap.puan?.let { stringResource(R.string.puan_bilgisi, it) }
                        ?: stringResource(R.string.puan_yok),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}
