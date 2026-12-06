package ua.edu.chnu.kkn.smachno.data.local.mapper

import ua.edu.chnu.kkn.smachno.data.local.entity.IngredientEntity
import ua.edu.chnu.kkn.smachno.data.local.entity.RECIPE_SOURCE_DEFAULT
import ua.edu.chnu.kkn.smachno.data.local.entity.RecipeEntity
import ua.edu.chnu.kkn.smachno.data.local.entity.RecipeStatsEntity
import ua.edu.chnu.kkn.smachno.data.local.relation.RecipeWithIngredients
import ua.edu.chnu.kkn.smachno.data.local.relation.RecipeWithStats
import ua.edu.chnu.kkn.smachno.data.recipes.model.Recipe
import ua.edu.chnu.kkn.smachno.data.recipes.model.SavedRecipe

internal fun Recipe.toEntity(savedAt: Long) = RecipeEntity(
    id = id,
    name = name,
    cuisine = cuisine,
    difficulty = difficulty,
    prepTimeMinutes = prepTimeMinutes,
    cookTimeMinutes = cookTimeMinutes,
    servings = servings,
    caloriesPerServing = caloriesPerServing,
    savedAt = savedAt,
    source = RECIPE_SOURCE_DEFAULT,
)

internal fun Recipe.toStatsEntity() = RecipeStatsEntity(
    recipeId = id,
    rating = rating,
    reviewCount = reviewCount,
)

internal fun Recipe.toIngredientEntities(): List<IngredientEntity> =
    ingredients.map { IngredientEntity(recipeId = id, text = it) }

/**
 * Збирає картки з двох запитів: оцінки та інгредієнти Room віддає окремими
 * потоками. Беремо лише ті рецепти, що є в обох, - так у проміжку між двома
 * оновленнями не мигне картка з порожнім складом чи без оцінки.
 */
internal fun mergeSavedRecipes(
    withStats: List<RecipeWithStats>,
    withIngredients: List<RecipeWithIngredients>,
): List<SavedRecipe> {
    val ingredientsById = withIngredients.associateBy { it.recipe.id }
    return withStats.mapNotNull { item ->
        val stats = item.stats ?: return@mapNotNull null
        val ingredients = ingredientsById[item.recipe.id] ?: return@mapNotNull null
        SavedRecipe(
            id = item.recipe.id,
            name = item.recipe.name,
            cuisine = item.recipe.cuisine,
            difficulty = item.recipe.difficulty,
            prepTimeMinutes = item.recipe.prepTimeMinutes,
            cookTimeMinutes = item.recipe.cookTimeMinutes,
            servings = item.recipe.servings,
            caloriesPerServing = item.recipe.caloriesPerServing,
            rating = stats.rating,
            reviewCount = stats.reviewCount,
            source = item.recipe.source,
            // Порядок рядків у @Relation не гарантований, тому сортуємо за ключем.
            ingredients = ingredients.ingredients.sortedBy { it.id }.map { it.text },
        )
    }
}
