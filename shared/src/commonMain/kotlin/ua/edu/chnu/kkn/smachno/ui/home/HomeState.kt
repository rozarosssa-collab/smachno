package ua.edu.chnu.kkn.smachno.ui.home

import androidx.compose.runtime.Immutable
import ua.edu.chnu.kkn.smachno.data.recipes.model.Recipe
import ua.edu.chnu.kkn.smachno.data.recipes.model.SavedRecipe

/**
 * Сам список рецептів з мережі в стані не лежить: ним керує Paging і віддає
 * його окремим потоком. Тут лишається те, що до пагінації не стосується, -
 * ім'я користувача і все, що приходить з локальної бази.
 */
@Immutable
internal data class HomeState(
    val username: String = "",
    /** Ключі збережених рецептів: за ними картка в списку з мережі обирає іконку. */
    val savedIds: Set<Int> = emptySet(),
    /** Результат запиту до бази для другої вкладки. */
    val savedRecipes: List<SavedRecipe> = emptyList(),
)

internal sealed interface HomeAction {
    data object SignOut : HomeAction

    /** Натиснули на серце біля рецепта з мережі: збережений - прибираємо, інакше зберігаємо. */
    data class ToggleSaved(val recipe: Recipe) : HomeAction

    /** Натиснули на серце на другій вкладці: рецепт вже в базі, його лише прибираємо. */
    data class RemoveSaved(val recipeId: Int) : HomeAction
}

internal sealed interface HomeEvent {
    data object SignedOut : HomeEvent
}
