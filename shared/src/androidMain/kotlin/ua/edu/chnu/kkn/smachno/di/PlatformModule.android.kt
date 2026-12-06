package ua.edu.chnu.kkn.smachno.di

import androidx.room3.RoomDatabase
import eu.anifantakis.lib.ksafe.KSafe
import org.koin.android.ext.koin.androidApplication
import org.koin.dsl.module
import ua.edu.chnu.kkn.smachno.data.local.AppDatabase
import ua.edu.chnu.kkn.smachno.data.local.getDatabaseBuilder

actual val platformModule = module {
    single { KSafe(androidApplication()) }
    single<RoomDatabase.Builder<AppDatabase>> { getDatabaseBuilder(androidApplication()) }
}
