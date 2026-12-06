package ua.edu.chnu.kkn.smachno.data.local

import androidx.room3.Room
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
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Rule
import ua.edu.chnu.kkn.smachno.data.local.mapper.splitIngredient
import ua.edu.chnu.kkn.smachno.data.recipes.AppSavedRecipeRepository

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

    /** Усі рядки результату текстом - щоб порівнювати цілі таблиці одним assertEquals. */
    private fun SQLiteConnection.queryRows(sql: String, columns: Int): List<List<String>> =
        prepare(sql).use { statement ->
            buildList {
                while (statement.step()) add((0 until columns).map { statement.getText(it) })
            }
        }

    /** Рецепт у схемі версій 3 і далі: калорії вже `calories_per_serving`, є `source`. */
    private fun SQLiteConnection.insertRecipeV3(id: Int, name: String) = execSQL(
        "INSERT INTO recipes (id, name, cuisine, difficulty, prep_time_minutes, cook_time_minutes, " +
            "servings, calories_per_serving, saved_at, source) " +
            "VALUES ($id, '$name', 'Italian', 'Easy', 10, 20, 4, 300, ${id * 100}, 'dummyjson')",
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

    @Test
    fun migrate3To4_splitsTextIntoNameAndNote_keepsKeysAndLinks() = runTest {
        helper.createDatabase(3).apply {
            insertRecipeV3(id = 1, name = "Pizza")
            insertRecipeV3(id = 2, name = "Pasta")
            execSQL("INSERT INTO ingredients (id, recipe_id, text) VALUES (7, 1, 'Fresh mozzarella cheese, sliced')")
            execSQL("INSERT INTO ingredients (id, recipe_id, text) VALUES (12, 1, 'Pizza dough')")
            execSQL("INSERT INTO ingredients (id, recipe_id, text) VALUES (13, 2, 'Salt, pepper, to taste')")
            close()
        }

        val connection = helper.runMigrationsAndValidate(4, listOf(MIGRATION_3_4))

        // id і recipe_id не змінились, текст розділено за першою комою.
        assertEquals(
            listOf(
                listOf("7", "1", "Fresh mozzarella cheese", "sliced"),
                listOf("12", "1", "Pizza dough", ""),
                listOf("13", "2", "Salt", "pepper, to taste"),
            ),
            connection.queryRows("SELECT id, recipe_id, name, note FROM ingredients ORDER BY id", columns = 4),
        )
        // Зв'язок з Entity1 живий: JOIN знаходить рецепт для кожного інгредієнта.
        connection.querySingleRow("SELECT COUNT(*) FROM ingredients i JOIN recipes r ON r.id = i.recipe_id") {
            assertEquals(3, getLong(0))
        }
        // Стара таблиця прибрана, тимчасова теж.
        assertEquals(
            listOf(listOf("ingredients")),
            connection.queryRows("SELECT name FROM sqlite_master WHERE type = 'table' AND name LIKE 'ingredients%'", columns = 1),
        )
        connection.close()
    }

    @Test
    fun migrate3To4_followsTheSameRuleAsSplitIngredient() = runTest {
        val texts = listOf(
            "Pizza dough",
            "Fresh mozzarella cheese, sliced",
            "Salt, pepper, to taste",
            "Olive oil ,  2 tbsp ",
            ",leading comma",
            "Tomato sauce,",
            "   spaced   ",
        )
        helper.createDatabase(3).apply {
            insertRecipeV3(id = 1, name = "Any")
            texts.forEachIndexed { index, text ->
                execSQL("INSERT INTO ingredients (id, recipe_id, text) VALUES (${index + 1}, 1, '${text.replace("'", "''")}')")
            }
            close()
        }

        val connection = helper.runMigrationsAndValidate(4, listOf(MIGRATION_3_4))

        val migrated = connection.queryRows("SELECT name, note FROM ingredients ORDER BY id", columns = 2)
        assertEquals(texts.map { splitIngredient(it).toList() }, migrated)
        connection.close()
    }

    /** Наскрізний тест: база версії 1 з даними проходить усі міграції до версії 4. */
    @Test
    fun migrateAll_from1To4_keepsEverythingCreatedInVersion1() = runTest {
        helper.createDatabase(1).apply {
            insertRecipeV1(id = 1, name = "Pizza", calories = 320)
            insertRecipeV1(id = 2, name = "Pasta", calories = 410)
            execSQL("INSERT INTO recipe_stats (recipe_id, rating, review_count) VALUES (1, 4.6, 98)")
            execSQL("INSERT INTO ingredients (id, recipe_id, text) VALUES (1, 1, 'Pizza dough')")
            execSQL("INSERT INTO ingredients (id, recipe_id, text) VALUES (2, 1, 'Fresh mozzarella cheese, sliced')")
            execSQL("INSERT INTO ingredients (id, recipe_id, text) VALUES (3, 2, 'Spaghetti')")
            close()
        }

        val connection = helper.runMigrationsAndValidate(4, listOf(MIGRATION_3_4))

        assertEquals(
            listOf(listOf("1", "Pizza", "320", "dummyjson"), listOf("2", "Pasta", "410", "dummyjson")),
            connection.queryRows("SELECT id, name, calories_per_serving, source FROM recipes ORDER BY id", columns = 4),
        )
        assertEquals(
            listOf(
                listOf("1", "1", "Pizza dough", ""),
                listOf("2", "1", "Fresh mozzarella cheese", "sliced"),
                listOf("3", "2", "Spaghetti", ""),
            ),
            connection.queryRows("SELECT id, recipe_id, name, note FROM ingredients ORDER BY id", columns = 4),
        )
        connection.querySingleRow("SELECT rating, review_count FROM recipe_stats WHERE recipe_id = 1") {
            assertEquals(4.6, getDouble(0))
            assertEquals(98, getLong(1))
        }
        connection.close()
    }

    /**
     * Файл версії 1 відкривається так, як це робить застосунок, - через
     * getRoomDatabase() і справжні DAO. Падає, якщо ручну міграцію не
     * зареєстровано, і показує, що після міграції працюють каскад та автоінкремент.
     */
    @Test
    fun appConfiguration_opensVersion1File_andTheNewVersionKeepsWorking() = runTest {
        helper.createDatabase(1).apply {
            insertRecipeV1(id = 1, name = "Pizza", calories = 320)
            execSQL("INSERT INTO recipe_stats (recipe_id, rating, review_count) VALUES (1, 4.6, 98)")
            execSQL("INSERT INTO ingredients (id, recipe_id, text) VALUES (1, 1, 'Pizza dough')")
            execSQL("INSERT INTO ingredients (id, recipe_id, text) VALUES (2, 1, 'Fresh mozzarella cheese, sliced')")
            close()
        }

        val db = getRoomDatabase(Room.databaseBuilder<AppDatabase>(name = databasePath.toString()))
        val repository = AppSavedRecipeRepository(db, db.recipeDao(), db.recipeStatsDao(), db.ingredientDao())
        try {
            val card = repository.observeSaved().first { it.isNotEmpty() }.single()
            assertEquals("Pizza", card.name)
            assertEquals(320, card.caloriesPerServing)
            assertEquals("dummyjson", card.source)
            assertEquals(4.6, card.rating)
            assertEquals(listOf("Pizza dough", "Fresh mozzarella cheese, sliced"), card.ingredients)

            // Новий запис після міграції не повторює старі ключі.
            repository.save(sampleRecipe(id = 2, name = "Pasta", ingredients = listOf("Spaghetti, dry")))
            val newKeys = db.ingredientDao().observeAll().first().filter { it.recipeId == 2 }.map { it.id }
            assertTrue(newKeys.all { it > 2 }, "Ключ $newKeys повторив уже наявний")

            // Каскад працює і на мігрованій таблиці.
            repository.remove(1)
            assertEquals(listOf("Spaghetti"), db.ingredientDao().observeAll().first().map { it.name })
            assertEquals(listOf(2), db.recipeStatsDao().observeAll().first().map { it.recipeId })
        } finally {
            db.close()
        }
    }
}
