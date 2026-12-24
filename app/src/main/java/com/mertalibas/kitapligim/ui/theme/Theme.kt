package com.mertalibas.kitapligim.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val AcikRenkSemasi = lightColorScheme(
    primary = LacivertAna,
    onPrimary = Color.White,
    secondary = TurkuazVurgu,
    onSecondary = Color.White,
    tertiary = BasariliYesil,
    background = AcikZemin,
    surface = KartZemin,
    error = HataKirmizi
)

private val KoyuRenkSemasi = darkColorScheme(
    primary = Color(0xFF90CDF4),
    onPrimary = LacivertKoyu,
    secondary = Color(0xFF63B3ED),
    tertiary = Color(0xFF68D391),
    background = KoyuZemin,
    surface = KoyuKart,
    error = Color(0xFFFCA5A5)
)

@Composable
fun KitapligimTheme(
    koyuTema: Boolean = isSystemInDarkTheme(),
    icerik: @Composable () -> Unit
) {
    val sema = if (koyuTema) KoyuRenkSemasi else AcikRenkSemasi
    MaterialTheme(
        colorScheme = sema,
        typography = KitapligimTypography,
        content = icerik
    )
}
