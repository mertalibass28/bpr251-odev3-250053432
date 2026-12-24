package com.mertalibas.kitapligim

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.mertalibas.kitapligim.ekranlar.DetayEkrani
import com.mertalibas.kitapligim.ekranlar.EkleEkrani
import com.mertalibas.kitapligim.ekranlar.KitapBulEkrani
import com.mertalibas.kitapligim.ekranlar.ListeEkrani

@Composable
fun KitapligimNavHost(
    viewModel: KitapViewModel = viewModel()
) {
    val navController = rememberNavController()
    val tumKitaplar by viewModel.tumKitaplar.collectAsStateWithLifecycle()
    val filtrelenmisKitaplar by viewModel.filtrelenmisKitaplar.collectAsStateWithLifecycle()
    val seciliTur by viewModel.seciliTur.collectAsStateWithLifecycle()
    val aramaDurumu by viewModel.aramaDurumu.collectAsStateWithLifecycle()

    NavHost(
        navController = navController,
        startDestination = ListeRota
    ) {
        composable<ListeRota> {
            ListeEkrani(
                kitaplar = filtrelenmisKitaplar,
                seciliTur = seciliTur,
                turSecildi = viewModel::turSec,
                kitabaTiklandi = { kitapId ->
                    navController.navigate(DetayRota(kitapId = kitapId))
                },
                ekleyeTiklandi = {
                    navController.navigate(EkleRota)
                },
                kitapBulaTiklandi = {
                    navController.navigate(KitapBulRota)
                }
            )
        }

        composable<DetayRota> { backStackEntry ->
            val rota = backStackEntry.toRoute<DetayRota>()
            val kitap = tumKitaplar.find { it.id == rota.kitapId }
            DetayEkrani(
                kitap = kitap,
                guncelle = { hedef, okunan, puan ->
                    viewModel.kitapGuncelle(hedef, okunan, puan)
                },
                sil = { hedef ->
                    viewModel.kitapSil(hedef)
                    navController.popBackStack()
                },
                geriDon = { navController.popBackStack() }
            )
        }

        composable<EkleRota> {
            EkleEkrani(
                kaydet = { ad, yazar, tur, sayfa ->
                    viewModel.kitapEkle(ad, yazar, tur, sayfa)
                    navController.popBackStack()
                },
                geriDon = { navController.popBackStack() }
            )
        }

        composable<KitapBulRota> {
            val mevcutAnahtarlar = tumKitaplar
                .mapNotNull { it.openLibraryAnahtari }
                .toSet()
            KitapBulEkrani(
                aramaDurumu = aramaDurumu,
                mevcutAnahtarlar = mevcutAnahtarlar,
                ara = viewModel::kitapAra,
                tekrarDene = viewModel::tekrarDene,
                kitapligaEkle = viewModel::openLibraryKitapEkle,
                geriDon = { navController.popBackStack() }
            )
        }
    }
}
