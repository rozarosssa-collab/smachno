package ua.edu.chnu.kkn.smachno.data.local

import androidx.room3.RenameColumn
import androidx.room3.migration.AutoMigrationSpec
import androidx.room3.migration.Migration
import androidx.sqlite.SQLiteConnection
import androidx.sqlite.execSQL

/**
 * 2 -> 3: `recipes.calories` стало `recipes.calories_per_serving`.
 *
 * Без цієї специфікації Room не відрізнить перейменування від пари "видалити
 * стовпець, додати новий" і збірка падає з вимогою описати такий випадок.
 * Зі специфікацією замість цього виходить `ALTER TABLE ... RENAME COLUMN`,
 * і калорійність уже збережених рецептів лишається на місці.
 */
@RenameColumn(
    tableName = "recipes",
    fromColumnName = "calories",
    toColumnName = "calories_per_serving",
)
internal class Migration2To3 : AutoMigrationSpec

/**
 * 3 -> 4: `ingredients.text` розділено на `name` і `note`.
 *
 * Тут Room сам нічого не вирахує: дані треба перетворити, а не просто
 * перенести, - тож міграція ручна. SQLite не вміє міняти склад стовпців
 * "на місці", тому таблицю перебудовуємо: нова таблиця, `INSERT ... SELECT`
 * з перетворенням, видалення старої, перейменування нової, індекс.
 *
 * Текст `CREATE TABLE` скопійовано з `shared/schemas/.../4.json`, лише назву
 * таблиці замінено на тимчасову: схема після міграції має збігатися з
 * експортованою до символу, інакше Room відмовиться відкривати базу.
 *
 * Ключі рядків `id` переносяться як є, тож зв'язки з `recipes` не рвуться.
 * Правило поділу - за першою комою - те саме, що в `splitIngredient()`.
 */
internal val MIGRATION_3_4: Migration = object : Migration(3, 4) {
    override suspend fun migrate(connection: SQLiteConnection) {
        connection.execSQL(
            "CREATE TABLE IF NOT EXISTS `ingredients_new` (" +
                "`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                "`recipe_id` INTEGER NOT NULL, " +
                "`name` TEXT NOT NULL, " +
                "`note` TEXT NOT NULL, " +
                "FOREIGN KEY(`recipe_id`) REFERENCES `recipes`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE )",
        )
        // Кома на першій позиції не ділить рядок: назва вийшла б порожньою.
        connection.execSQL(
            "INSERT INTO `ingredients_new` (`id`, `recipe_id`, `name`, `note`) " +
                "SELECT `id`, `recipe_id`, " +
                "CASE WHEN instr(`text`, ',') > 1 " +
                "THEN trim(substr(`text`, 1, instr(`text`, ',') - 1)) ELSE trim(`text`) END, " +
                "CASE WHEN instr(`text`, ',') > 1 " +
                "THEN trim(substr(`text`, instr(`text`, ',') + 1)) ELSE '' END " +
                "FROM `ingredients`",
        )
        connection.execSQL("DROP TABLE `ingredients`")
        connection.execSQL("ALTER TABLE `ingredients_new` RENAME TO `ingredients`")
        connection.execSQL("CREATE INDEX IF NOT EXISTS `index_ingredients_recipe_id` ON `ingredients` (`recipe_id`)")
    }
}
