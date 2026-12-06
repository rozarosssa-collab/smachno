package ua.edu.chnu.kkn.smachno.data.local

import androidx.room3.AutoMigration
import androidx.room3.ConstructedBy
import androidx.room3.Database
import androidx.room3.RoomDatabase
import androidx.room3.RoomDatabaseConstructor
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import ua.edu.chnu.kkn.smachno.data.local.dao.IngredientDao
import ua.edu.chnu.kkn.smachno.data.local.dao.RecipeDao
import ua.edu.chnu.kkn.smachno.data.local.dao.RecipeStatsDao
import ua.edu.chnu.kkn.smachno.data.local.entity.IngredientEntity
import ua.edu.chnu.kkn.smachno.data.local.entity.RecipeEntity
import ua.edu.chnu.kkn.smachno.data.local.entity.RecipeStatsEntity

internal const val DATABASE_FILE_NAME = "smachno.db"

/**
 * Кожна версія схеми експортується в `shared/schemas/` і лежить у git: за цими
 * файлами Room будує автоматичні міграції, а тести відновлюють старі бази.
 *
 * Історія версій:
 * 1 - початкова схема (лабораторна 9);
 * 2 - у `recipes` додано стовпець `source` (автоматична міграція);
 * 3 - стовпець `calories` перейменовано на `calories_per_serving`
 *     (автоматична міграція зі специфікацією `Migration2To3`);
 * 4 - `ingredients.text` розділено на `name` і `note` (ручна міграція `MIGRATION_3_4`).
 */
@Database(
    entities = [
        RecipeEntity::class,
        RecipeStatsEntity::class,
        IngredientEntity::class,
    ],
    version = 4,
    autoMigrations = [
        AutoMigration(from = 1, to = 2),
        AutoMigration(from = 2, to = 3, spec = Migration2To3::class),
    ],
    exportSchema = true,
)
@ConstructedBy(AppDatabaseConstructor::class)
internal abstract class AppDatabase : RoomDatabase() {
    abstract fun recipeDao(): RecipeDao
    abstract fun recipeStatsDao(): RecipeStatsDao
    abstract fun ingredientDao(): IngredientDao
}

// actual для кожної платформи генерує компілятор Room.
@Suppress("KotlinNoActualForExpect")
internal expect object AppDatabaseConstructor : RoomDatabaseConstructor<AppDatabase> {
    override fun initialize(): AppDatabase
}

/**
 * Спільне налаштування бази. Від платформи залежить лише будівельник,
 * тобто те, де лежить файл, - його і віддають три `getDatabaseBuilder()`.
 */
internal fun getRoomDatabase(builder: RoomDatabase.Builder<AppDatabase>): AppDatabase =
    builder
        // Ручну міграцію Room сам не знайде: без цього рядка база версії 3 не відкриється.
        .addMigrations(MIGRATION_3_4)
        .setDriver(BundledSQLiteDriver())
        .setQueryCoroutineContext(Dispatchers.IO)
        .build()
