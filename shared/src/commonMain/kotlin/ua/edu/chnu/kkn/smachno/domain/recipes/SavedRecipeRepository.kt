package ua.edu.chnu.kkn.smachno.domain.recipes

import kotlinx.coroutines.flow.Flow
import ua.edu.chnu.kkn.smachno.data.recipes.model.Recipe
import ua.edu.chnu.kkn.smachno.data.recipes.model.SavedRecipe

/** Рецепти, які користувач залишив собі в локальній базі. */
internal interface SavedRecipeRepository {
    /** Ключі збережених рецептів - щоб у списку з мережі підсвітити відповідну іконку. */
    fun observeSavedIds(): Flow<Set<Int>>

    /** Повні картки збережених, нові зверху. Потік оновлюється при кожній зміні в базі. */
    fun observeSaved(): Flow<List<SavedRecipe>>

    suspend fun save(recipe: Recipe)

    suspend fun remove(recipeId: Int)
}
