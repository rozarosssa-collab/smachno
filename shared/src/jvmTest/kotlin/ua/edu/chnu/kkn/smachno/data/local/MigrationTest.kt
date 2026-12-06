package ua.edu.chnu.kkn.smachno.data.local

import androidx.room3.testing.MigrationTestHelper
import androidx.sqlite.SQLiteConnection
import androidx.sqlite.SQLiteStatement
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import androidx.sqlite.execSQL
import java.nio.file.Files
import java.nio.file.Path
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlinx.coroutines.test.runTest
import org.junit.Rule

/**
 * Міграції перевіряються на справжніх базах старих версій. Помічник будує їх
 * із файлів `shared/schemas/<версія>.json`, тому ці файли мусять лежати в git.
 *
 * Дані у стару базу кладемо сирим SQL: DAO вміють писати лише в найновішу схему.
 */
class MigrationTest {

    private val databasePath = Files.createTempDirectory("migration-test").resolve("test.db")

    @get:Rule
    val helper = MigrationTestHelper(
        schemaDirectoryPath = Path.of("schemas"),
        databasePath = databasePath,
        driver = BundledSQLiteDriver(),
        databaseClass = AppDatabase::class,
        databaseFactory = { AppDatabaseConstructor.initialize() },
    )

    /** Читає один рядок результату й віддає його в [block]. */
    private fun SQLiteConnection.querySingleRow(sql: String, block: SQLiteStatement.() -> Unit) {
        prepare(sql).use { statement ->
            assertTrue(statement.step(), "Запит не повернув жодного рядка: $sql")
            statement.block()
        }
    }

    /** Рецепт у схемі версій 1 і 2 (стовпець калорій тоді ще називався `calories`). */
    private fun SQLiteConnection.insertRecipeV1(id: Int, name: String, calories: Int = 300) = execSQL(
        "INSERT INTO recipes (id, name, cuisine, difficulty, prep_time_minutes, cook_time_minutes, " +
            "servings, calories, saved_at) VALUES ($id, '$name', 'Italian', 'Easy', 10, 20, 4, $calories, ${id * 100})",
    )

    @Test
    fun migrate1To2_oldRowsGetTheDefaultSource() = runTest {
        helper.createDatabase(1).apply {
            insertRecipeV1(id = 1, name = "Pizza")
            insertRecipeV1(id = 2, name = "Pasta")
            execSQL("INSERT INTO recipe_stats (recipe_id, rating, review_count) VALUES (1, 4.5, 10)")
            execSQL("INSERT INTO ingredients (id, recipe_id, text) VALUES (1, 1, 'Dough')")
            close()
        }

        val connection = helper.runMigrationsAndValidate(2)

        connection.querySingleRow("SELECT COUNT(*) FROM recipes WHERE source = 'dummyjson'") {
            assertEquals(2, getLong(0))
        }
        // Решта даних лишилась на місці.
        connection.querySingleRow("SELECT name, calories FROM recipes WHERE id = 1") {
            assertEquals("Pizza", getText(0))
            assertEquals(300, getLong(1))
        }
        connection.querySingleRow("SELECT COUNT(*) FROM recipe_stats") { assertEquals(1, getLong(0)) }
        connection.querySingleRow("SELECT text FROM ingredients WHERE recipe_id = 1") {
            assertEquals("Dough", getText(0))
        }
        connection.close()
    }

    @Test
    fun migrate2To3_renamedColumnKeepsItsValuesAndRelations() = runTest {
        helper.createDatabase(2).apply {
            insertRecipeV1(id = 1, name = "Pizza", calories = 320)
            insertRecipeV1(id = 2, name = "Pasta", calories = 410)
            execSQL("INSERT INTO recipe_stats (recipe_id, rating, review_count) VALUES (1, 4.5, 10)")
            execSQL("INSERT INTO ingredients (id, recipe_id, text) VALUES (1, 1, 'Dough')")
            close()
        }

        val connection = helper.runMigrationsAndValidate(3)

        connection.querySingleRow("SELECT calories_per_serving FROM recipes WHERE id = 1") { assertEquals(320, getLong(0)) }
        connection.querySingleRow("SELECT calories_per_serving FROM recipes WHERE id = 2") { assertEquals(410, getLong(0)) }
        // Таблицю recipes Room може перебудовувати: залежні рядки не мають пропасти.
        connection.querySingleRow("SELECT COUNT(*) FROM recipe_stats WHERE recipe_id = 1") { assertEquals(1, getLong(0)) }
        connection.querySingleRow("SELECT COUNT(*) FROM ingredients WHERE recipe_id = 1") { assertEquals(1, getLong(0)) }
        connection.close()
    }
}
