package ua.edu.chnu.kkn.smachno.data.recipes

import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import ua.edu.chnu.kkn.smachno.data.local.AppDatabase
import ua.edu.chnu.kkn.smachno.data.local.inMemoryDatabase
import ua.edu.chnu.kkn.smachno.data.local.sampleRecipe

class AppSavedRecipeRepositoryTest {

    private lateinit var db: AppDatabase
    private lateinit var repository: AppSavedRecipeRepository

    @BeforeTest
    fun setUp() {
        db = inMemoryDatabase()
        repository = AppSavedRecipeRepository(db, db.recipeDao(), db.recipeStatsDao(), db.ingredientDao())
    }

    @AfterTest
    fun tearDown() = db.close()

    @Test
    fun save_putsAllThreeTablesAndBuildsTheCard() = runTest {
        repository.save(sampleRecipe(id = 5))

        val card = repository.observeSaved().first { it.isNotEmpty() }.single()
        assertEquals(5, card.id)
        assertEquals("Margherita Pizza", card.name)
        assertEquals(35, card.totalTimeMinutes)
        assertEquals(300, card.caloriesPerServing)
        assertEquals(4.6, card.rating)
        assertEquals(98, card.reviewCount)
        assertEquals(listOf("Pizza dough", "Fresh mozzarella cheese, sliced", "Olive oil"), card.ingredients)
        assertEquals(setOf(5), repository.observeSavedIds().first())
    }

    @Test
    fun saveTwice_doesNotDuplicateIngredients() = runTest {
        repository.save(sampleRecipe(id = 1))
        repository.save(sampleRecipe(id = 1))

        assertEquals(3, db.ingredientDao().observeAll().first().size)
        assertEquals(1, repository.observeSaved().first { it.isNotEmpty() }.size)
    }

    @Test
    fun remove_dropsTheRecipeWithItsRelatedRows() = runTest {
        repository.save(sampleRecipe(id = 1))
        repository.save(sampleRecipe(id = 2, name = "Pasta", ingredients = listOf("Spaghetti")))

        repository.remove(1)

        assertEquals(setOf(2), repository.observeSavedIds().first())
        assertEquals(listOf("Pasta"), repository.observeSaved().first { it.size == 1 }.map { it.name })
        assertEquals(1, db.recipeStatsDao().observeAll().first().size)
        assertEquals(listOf("Spaghetti"), db.ingredientDao().observeAll().first().map { it.name })
    }

    @Test
    fun observeSaved_newestFirst() = runTest {
        repository.save(sampleRecipe(id = 1, name = "First"))
        // savedAt береться з годинника в мілісекундах, тому між збереженнями треба зачекати.
        kotlinx.coroutines.delay(5)
        repository.save(sampleRecipe(id = 2, name = "Second"))

        assertEquals(listOf("Second", "First"), repository.observeSaved().first { it.size == 2 }.map { it.name })
    }

    @Test
    fun emptyDatabase_givesEmptyLists() = runTest {
        assertTrue(repository.observeSaved().first().isEmpty())
        assertTrue(repository.observeSavedIds().first().isEmpty())
    }
}
