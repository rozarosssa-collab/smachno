package ua.edu.chnu.kkn.smachno.data.recipes

import kotlin.test.Test
import kotlin.test.assertEquals
import ua.edu.chnu.kkn.smachno.data.local.entity.IngredientEntity
import ua.edu.chnu.kkn.smachno.data.local.entity.RecipeEntity
import ua.edu.chnu.kkn.smachno.data.local.entity.RecipeStatsEntity
import ua.edu.chnu.kkn.smachno.data.local.mapper.mergeSavedRecipes
import ua.edu.chnu.kkn.smachno.data.local.relation.RecipeWithIngredients
import ua.edu.chnu.kkn.smachno.data.local.relation.RecipeWithStats

class MergeSavedRecipesTest {

    private fun entity(id: Int) = RecipeEntity(
        id = id, name = "R$id", cuisine = "c", difficulty = "d",
        prepTimeMinutes = 1, cookTimeMinutes = 2, servings = 3, caloriesPerServing = 4, savedAt = id.toLong(),
    )

    private fun stats(id: Int) = RecipeStatsEntity(recipeId = id, rating = 4.5, reviewCount = 7)

    @Test
    fun recipePresentInOnlyOneOfTheTwoQueries_isSkipped() {
        // Один запит уже побачив новий рецепт, другий ще ні - картку з дірою не показуємо.
        val merged = mergeSavedRecipes(
            withStats = listOf(RecipeWithStats(entity(1), stats(1)), RecipeWithStats(entity(2), stats(2))),
            withIngredients = listOf(RecipeWithIngredients(entity(1), emptyList())),
        )

        assertEquals(listOf(1), merged.map { it.id })
    }

    @Test
    fun recipeWithoutStats_isSkipped() {
        val merged = mergeSavedRecipes(
            withStats = listOf(RecipeWithStats(entity(1), stats = null)),
            withIngredients = listOf(RecipeWithIngredients(entity(1), emptyList())),
        )

        assertEquals(emptyList(), merged)
    }

    @Test
    fun ingredientsAreOrderedByKey_andOrderOfRecipesFollowsTheStatsQuery() {
        val merged = mergeSavedRecipes(
            withStats = listOf(RecipeWithStats(entity(2), stats(2)), RecipeWithStats(entity(1), stats(1))),
            withIngredients = listOf(
                RecipeWithIngredients(
                    entity(1),
                    listOf(IngredientEntity(id = 9, recipeId = 1, name = "b", note = ""), IngredientEntity(id = 3, recipeId = 1, name = "a", note = "")),
                ),
                RecipeWithIngredients(entity(2), emptyList()),
            ),
        )

        assertEquals(listOf(2, 1), merged.map { it.id })
        assertEquals(listOf("a", "b"), merged.last().ingredients)
        assertEquals(3, merged.last().totalTimeMinutes)
    }
}
