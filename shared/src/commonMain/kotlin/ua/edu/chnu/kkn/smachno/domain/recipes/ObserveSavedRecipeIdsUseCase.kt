package ua.edu.chnu.kkn.smachno.domain.recipes

import kotlinx.coroutines.flow.Flow

/** Множина id збережених рецептів: за нею список з мережі малює заповнену чи контурну іконку. */
internal class ObserveSavedRecipeIdsUseCase(
    private val savedRecipeRepository: SavedRecipeRepository,
) {
    operator fun invoke(): Flow<Set<Int>> = savedRecipeRepository.observeSavedIds()
}
