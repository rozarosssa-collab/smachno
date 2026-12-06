package ua.edu.chnu.kkn.smachno.data.recipes.model

/**
 * Рецепт, який лежить у локальній базі. Від [Recipe] з мережі відрізняється
 * тим, що тут немає кроків, тегів і типів страви: їх ми не зберігаємо.
 */
internal data class SavedRecipe(
    val id: Int,
    val name: String,
    val cuisine: String,
    val difficulty: String,
    val prepTimeMinutes: Int,
    val cookTimeMinutes: Int,
    val servings: Int,
    val caloriesPerServing: Int,
    val rating: Double,
    val reviewCount: Int,
    val source: String,
    val ingredients: List<String>,
) {
    val totalTimeMinutes: Int get() = prepTimeMinutes + cookTimeMinutes
}
