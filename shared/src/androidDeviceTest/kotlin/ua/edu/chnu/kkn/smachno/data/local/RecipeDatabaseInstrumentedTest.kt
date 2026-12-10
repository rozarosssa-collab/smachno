package ua.edu.chnu.kkn.smachno.data.local

import android.content.Context
import androidx.room3.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import ua.edu.chnu.kkn.smachno.data.recipes.AppSavedRecipeRepository
import ua.edu.chnu.kkn.smachno.data.recipes.model.Recipe

/**
 * Лаба 11, п.3: перевірка бази на пристрої. Це справжній Android: файл лежить
 * у приватній теці застосунку, а не на комп'ютері розробника.
 */
@RunWith(AndroidJUnit4::class)
class RecipeDatabaseInstrumentedTest {

    private val context: Context = ApplicationProvider.getApplicationContext()
    private val fileName = "instrumented-test.db"
    private lateinit var db: AppDatabase
    private lateinit var repository: AppSavedRecipeRepository

    private fun openDatabase() {
        db = getRoomDatabase(
            Room.databaseBuilder<AppDatabase>(
                context = context,
                name = context.getDatabasePath(fileName).absolutePath,
            ),
        )
        repository = AppSavedRecipeRepository(db, db.recipeDao(), db.recipeStatsDao(), db.ingredientDao())
    }

    @Before
    fun setUp() {
        context.deleteDatabase(fileName)
        openDatabase()
    }

    @After
    fun tearDown() {
        db.close()
        context.deleteDatabase(fileName)
    }

    private fun recipe(id: Int) = Recipe(
        id = id,
        name = "Recipe $id",
        cuisine = "Italian",
        difficulty = "Easy",
        prepTimeMinutes = 20,
        cookTimeMinutes = 15,
        servings = 4,
        caloriesPerServing = 300,
        rating = 4.6,
        reviewCount = 98,
        ingredients = listOf("Pizza dough", "Fresh mozzarella cheese, sliced"),
    )

    @Test
    fun savedRecipeIsReadBackFromAllThreeTables() = runBlocking {
        repository.save(recipe(1))

        val card = repository.observeSaved().first { it.isNotEmpty() }.single()

        assertEquals("Recipe 1", card.name)
        assertEquals(4.6, card.rating)
        assertEquals(listOf("Pizza dough", "Fresh mozzarella cheese, sliced"), card.ingredients)
    }

    @Test
    fun dataSurvivesClosingAndReopeningTheDatabase() = runBlocking {
        repository.save(recipe(1))
        db.close()

        openDatabase()

        assertEquals(setOf(1), repository.observeSavedIds().first())
        assertTrue(context.getDatabasePath(fileName).exists())
    }

    @Test
    fun savingTwiceDoesNotDuplicateIngredients() = runBlocking {
        repository.save(recipe(1))
        repository.save(recipe(1))

        assertEquals(2, db.ingredientDao().observeAll().first().size)
    }

    @Test
    fun removingARecipeCascadesToStatsAndIngredients() = runBlocking {
        repository.save(recipe(1))
        repository.save(recipe(2))

        repository.remove(1)

        assertEquals(setOf(2), repository.observeSavedIds().first())
        assertEquals(listOf(2), db.recipeStatsDao().observeAll().first().map { it.recipeId })
        assertTrue(db.ingredientDao().observeAll().first().all { it.recipeId == 2 })
    }
}
