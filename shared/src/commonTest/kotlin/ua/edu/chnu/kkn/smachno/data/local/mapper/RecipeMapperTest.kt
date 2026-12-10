package ua.edu.chnu.kkn.smachno.data.local.mapper

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import ua.edu.chnu.kkn.smachno.data.local.entity.IngredientEntity
import ua.edu.chnu.kkn.smachno.data.local.entity.RECIPE_SOURCE_DEFAULT
import ua.edu.chnu.kkn.smachno.data.local.relation.RecipeWithIngredients
import ua.edu.chnu.kkn.smachno.data.local.relation.RecipeWithStats
import ua.edu.chnu.kkn.smachno.testRecipe

/** Лаба 11, п.1: функції перетворення однієї структури даних в іншу. */
class RecipeMapperTest {

    @Test
    fun toEntity_copiesEveryFieldAndAddsSavedAtAndSource() {
        val recipe = testRecipe(id = 7)

        val entity = recipe.toEntity(savedAt = 1_000L)

        assertEquals(7, entity.id)
        assertEquals("Recipe 7", entity.name)
        assertEquals("Italian", entity.cuisine)
        assertEquals("Easy", entity.difficulty)
        assertEquals(20, entity.prepTimeMinutes)
        assertEquals(15, entity.cookTimeMinutes)
        assertEquals(4, entity.servings)
        assertEquals(300, entity.caloriesPerServing)
        assertEquals(1_000L, entity.savedAt)
        assertEquals(RECIPE_SOURCE_DEFAULT, entity.source)
    }

    @Test
    fun toStatsEntity_takesRatingAndReviewCount() {
        val stats = testRecipe(id = 7).toStatsEntity()

        assertEquals(7, stats.recipeId)
        assertEquals(4.6, stats.rating)
        assertEquals(98, stats.reviewCount)
    }

    @Test
    fun toIngredientEntities_keepsOrderAndRecipeId() {
        val entities = testRecipe(id = 7).toIngredientEntities()

        assertEquals(listOf("Dough" to "", "Cheese" to "sliced"), entities.map { it.name to it.note })
        assertTrue(entities.all { it.recipeId == 7 })
    }

    @Test
    fun toIngredientEntities_emptyListGivesNoRows() {
        assertTrue(testRecipe(ingredients = emptyList()).toIngredientEntities().isEmpty())
    }

    @Test
    fun splitIngredient_splitsByTheFirstCommaOnly() {
        assertEquals("Tomatoes" to "peeled, chopped", splitIngredient("Tomatoes, peeled, chopped"))
    }

    @Test
    fun splitIngredient_withoutCommaHasEmptyNoteAndIsTrimmed() {
        assertEquals("Olive oil" to "", splitIngredient("  Olive oil  "))
    }

    @Test
    fun splitIngredient_leadingCommaIsNotASeparator() {
        assertEquals(", to taste" to "", splitIngredient(", to taste"))
    }

    @Test
    fun toDisplayText_restoresTheOriginalLine() {
        val original = "Fresh mozzarella cheese, sliced"
        val (name, note) = splitIngredient(original)

        assertEquals(original, IngredientEntity(recipeId = 1, name = name, note = note).toDisplayText())
        assertEquals("Salt", IngredientEntity(recipeId = 1, name = "Salt", note = "").toDisplayText())
    }

    @Test
    fun mergeSavedRecipes_buildsTheCardAndSortsIngredientsById() {
        val recipe = testRecipe(id = 7)
        val entity = recipe.toEntity(savedAt = 1L)

        val saved = mergeSavedRecipes(
            withStats = listOf(RecipeWithStats(entity, recipe.toStatsEntity())),
            withIngredients = listOf(
                RecipeWithIngredients(
                    entity,
                    listOf(
                        IngredientEntity(id = 2, recipeId = 7, name = "Cheese", note = "sliced"),
                        IngredientEntity(id = 1, recipeId = 7, name = "Dough", note = ""),
                    ),
                ),
            ),
        ).single()

        assertEquals("Recipe 7", saved.name)
        assertEquals(4.6, saved.rating)
        assertEquals(35, saved.totalTimeMinutes)
        assertEquals(listOf("Dough", "Cheese, sliced"), saved.ingredients)
    }

    @Test
    fun mergeSavedRecipes_skipsRecipeWithoutStats() {
        val entity = testRecipe().toEntity(savedAt = 1L)

        val saved = mergeSavedRecipes(
            withStats = listOf(RecipeWithStats(entity, null)),
            withIngredients = listOf(RecipeWithIngredients(entity, emptyList())),
        )

        assertTrue(saved.isEmpty())
    }
}
