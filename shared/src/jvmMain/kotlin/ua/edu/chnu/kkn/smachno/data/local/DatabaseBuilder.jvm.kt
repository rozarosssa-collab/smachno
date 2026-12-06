package ua.edu.chnu.kkn.smachno.data.local

import androidx.room3.Room
import androidx.room3.RoomDatabase
import java.io.File

internal fun getDatabaseBuilder(): RoomDatabase.Builder<AppDatabase> {
    val dbFile = File(appDataDir(), DATABASE_FILE_NAME)
    return Room.databaseBuilder<AppDatabase>(name = dbFile.absolutePath)
}

/** Тека в домашньому каталозі: там уже лежить сховище токенів KSafe (див. PlatformModule.jvm). */
private fun appDataDir(): File =
    File(System.getProperty("user.home"), ".smachno").apply { mkdirs() }
