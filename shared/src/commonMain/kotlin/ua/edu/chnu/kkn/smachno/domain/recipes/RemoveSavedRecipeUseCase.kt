package ua.edu.chnu.kkn.smachno.domain.recipes

/** Прибирає рецепт із локальної бази разом з усім, що до нього прив'язано. */
internal class RemoveSavedRecipeUseCase(
    private val savedRecipeRepository: SavedRecipeRepository,
) {
    suspend operator fun invoke(recipeId: Int) = savedRecipeRepository.remove(recipeId)
}
