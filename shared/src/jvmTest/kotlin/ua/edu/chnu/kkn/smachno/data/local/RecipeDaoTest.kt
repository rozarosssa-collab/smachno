package ua.edu.chnu.kkn.smachno.data.local

import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import ua.edu.chnu.kkn.smachno.data.local.entity.IngredientEntity
import ua.edu.chnu.kkn.smachno.data.local.entity.RecipeEntity
import ua.edu.chnu.kkn.smachno.data.local.entity.RecipeStatsEntity

class RecipeDaoTest {

    private lateinit var db: AppDatabase

    @BeforeTest
    fun setUp() {
        db = inMemoryDatabase()
    }

    @AfterTest
    fun tearDown() = db.close()

    private fun recipe(id: Int, savedAt: Long = id.toLong()) = RecipeEntity(
        id = id, name = "Recipe $id", cuisine = "Italian", difficulty = "Easy",
        prepTimeMinutes = 10, cookTimeMinutes = 20, servings = 2, caloriesPerServing = 250, savedAt = savedAt,
    )

    @Test
    fun insertAndObserveAll_newestFirst() = runTest {
        val dao = db.recipeDao()
        dao.insert(recipe(1, savedAt = 100))
        dao.insert(recipe(2, savedAt = 300))
        dao.insert(recipe(3, savedAt = 200))

        assertEquals(listOf(2, 3, 1), dao.observeAll().first().map { it.id })
        assertEquals(setOf(1, 2, 3), dao.observeIds().first().toSet())
    }

    @Test
    fun insertSameKeyTwice_keepsTheFirstRowAndItsChildren() = runTest {
        val dao = db.recipeDao()
        dao.insert(recipe(1))
        db.recipeStatsDao().insert(RecipeStatsEntity(recipeId = 1, rating = 4.5, reviewCount = 10))

        // IGNORE: повторна вставка нічого не міняє і не чіпає залежні рядки.
        assertEquals(-1L, dao.insert(recipe(1).copy(name = "Other")))

        assertEquals("Recipe 1", dao.observeAll().first().single().name)
        assertEquals(1, db.recipeStatsDao().observeAll().first().size)
    }

    @Test
    fun oneToOne_recipeWithStats() = runTest {
        db.recipeDao().insert(recipe(1))
        db.recipeDao().insert(recipe(2))
        db.recipeStatsDao().insert(RecipeStatsEntity(recipeId = 1, rating = 4.8, reviewCount = 42))

        val result = db.recipeDao().observeRecipesWithStats().first().associateBy { it.recipe.id }

        assertEquals(4.8, result.getValue(1).stats?.rating)
        assertEquals(42, result.getValue(1).stats?.reviewCount)
        // У другого рецепта оцінки немає - зв'язок 1:1 може бути порожнім.
        assertEquals(null, result.getValue(2).stats)
    }

    @Test
    fun oneToMany_recipeWithIngredients() = runTest {
        db.recipeDao().insert(recipe(1))
        db.recipeDao().insert(recipe(2))
        db.ingredientDao().insertAll(
            listOf(
                IngredientEntity(recipeId = 1, name = "Dough", note = ""),
                IngredientEntity(recipeId = 1, name = "Cheese", note = ""),
                IngredientEntity(recipeId = 2, name = "Rice", note = ""),
            ),
        )

        val result = db.recipeDao().observeRecipesWithIngredients().first().associateBy { it.recipe.id }

        assertEquals(listOf("Dough", "Cheese"), result.getValue(1).ingredients.sortedBy { it.id }.map { it.name })
        assertEquals(listOf("Rice"), result.getValue(2).ingredients.map { it.name })
    }

    @Test
    fun deleteRecipe_cascadesToStatsAndIngredients() = runTest {
        db.recipeDao().insert(recipe(1))
        db.recipeDao().insert(recipe(2))
        db.recipeStatsDao().insert(RecipeStatsEntity(1, 4.0, 1))
        db.recipeStatsDao().insert(RecipeStatsEntity(2, 5.0, 2))
        db.ingredientDao().insertAll(
            listOf(IngredientEntity(recipeId = 1, name = "A", note = ""), IngredientEntity(recipeId = 2, name = "B", note = "")),
        )

        assertEquals(1, db.recipeDao().deleteById(1))

        assertEquals(listOf(2), db.recipeDao().observeIds().first())
        assertEquals(listOf(2), db.recipeStatsDao().observeAll().first().map { it.recipeId })
        assertEquals(listOf("B"), db.ingredientDao().observeAll().first().map { it.name })
    }

    @Test
    fun deleteByEntity_removesTheRow() = runTest {
        val entity = recipe(7)
        db.recipeDao().insert(entity)

        db.recipeDao().delete(entity)

        assertTrue(db.recipeDao().observeAll().first().isEmpty())
    }

    @Test
    fun statsAndIngredientsDaos_deleteTheirOwnRows() = runTest {
        db.recipeDao().insert(recipe(1))
        db.recipeStatsDao().insert(RecipeStatsEntity(1, 4.0, 1))
        db.ingredientDao().insertAll(listOf(IngredientEntity(recipeId = 1, name = "A", note = "")))

        db.recipeStatsDao().deleteById(1)
        db.ingredientDao().deleteByRecipeId(1)

        assertTrue(db.recipeStatsDao().observeAll().first().isEmpty())
        assertTrue(db.ingredientDao().observeAll().first().isEmpty())
        assertEquals(listOf(1), db.recipeDao().observeIds().first())
    }
}
