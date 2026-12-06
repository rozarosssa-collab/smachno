package ua.edu.chnu.kkn.smachno.domain.recipes

import kotlinx.coroutines.flow.Flow
import ua.edu.chnu.kkn.smachno.data.recipes.model.SavedRecipe

/** Потік збережених рецептів для другої вкладки. */
internal class ObserveSavedRecipesUseCase(
    private val savedRecipeRepository: SavedRecipeRepository,
) {
    operator fun invoke(): Flow<List<SavedRecipe>> = savedRecipeRepository.observeSaved()
}
