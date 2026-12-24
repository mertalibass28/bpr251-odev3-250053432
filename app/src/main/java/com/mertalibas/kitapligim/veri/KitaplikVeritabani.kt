package com.mertalibas.kitapligim.veri

import android.content.Context
import androidx.room3.Database
import androidx.room3.Room
import androidx.room3.RoomDatabase
import androidx.sqlite.driver.AndroidSQLiteDriver

@Database(
    entities = [KitapKaydi::class],
    version = 1,
    exportSchema = true
)
abstract class KitaplikVeritabani : RoomDatabase() {
    abstract fun kitapDao(): KitapDao

    companion object {
        @Volatile
        private var ornek: KitaplikVeritabani? = null

        fun ornekAl(context: Context): KitaplikVeritabani {
            return ornek ?: synchronized(this) {
                ornek ?: Room.databaseBuilder<KitaplikVeritabani>(
                    context = context.applicationContext,
                    name = "kitapligim.db"
                )
                    .setDriver(AndroidSQLiteDriver())
                    .build()
                    .also { olusturulan -> ornek = olusturulan }
            }
        }
    }
}
