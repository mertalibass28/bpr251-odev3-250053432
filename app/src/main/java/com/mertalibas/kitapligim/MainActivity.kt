package com.mertalibas.kitapligim

import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.mertalibas.kitapligim.ui.theme.KitapligimTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        Log.i("ODEV", getString(R.string.kimlik_satiri))
        setContent {
            KitapligimTheme {
                KitapligimNavHost()
            }
        }
    }
}
