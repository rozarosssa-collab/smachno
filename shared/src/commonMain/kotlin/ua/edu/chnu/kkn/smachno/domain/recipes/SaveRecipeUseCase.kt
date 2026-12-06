package ua.edu.chnu.kkn.smachno.domain.recipes

import ua.edu.chnu.kkn.smachno.data.recipes.model.Recipe

/** Кладе рецепт з мережі в локальну базу. */
internal class SaveRecipeUseCase(
    private val savedRecipeRepository: SavedRecipeRepository,
) {
    suspend operator fun invoke(recipe: Recipe) = savedRecipeRepository.save(recipe)
}
