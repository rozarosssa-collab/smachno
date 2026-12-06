package ua.edu.chnu.kkn.smachno.di

import androidx.room3.RoomDatabase
import eu.anifantakis.lib.ksafe.KSafe
import eu.anifantakis.lib.ksafe.KSafeConfig
import org.koin.dsl.module
import ua.edu.chnu.kkn.smachno.data.local.AppDatabase
import ua.edu.chnu.kkn.smachno.data.local.getDatabaseBuilder
import java.io.File

actual val platformModule = module {
    single {
        KSafe(
            baseDir = File(System.getProperty("user.home"), ".smachno"),
            config = KSafeConfig(appNamespace = "ua.edu.chnu.kkn.smachno"),
        )
    }
    single<RoomDatabase.Builder<AppDatabase>> { getDatabaseBuilder() }
}
