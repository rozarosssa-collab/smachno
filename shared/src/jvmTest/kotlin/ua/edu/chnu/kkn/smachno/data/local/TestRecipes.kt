package ua.edu.chnu.kkn.smachno.data.local

import androidx.room3.Room
import ua.edu.chnu.kkn.smachno.data.recipes.model.Recipe

/** База в пам'яті зі справжнім SQLite-драйвером: кожен тест починає з порожньої. */
internal fun inMemoryDatabase(): AppDatabase =
    getRoomDatabase(Room.inMemoryDatabaseBuilder<AppDatabase>())

internal fun sampleRecipe(
    id: Int = 1,
    name: String = "Margherita Pizza",
    ingredients: List<String> = listOf("Pizza dough", "Fresh mozzarella cheese, sliced", "Olive oil"),
) = Recipe(
    id = id,
    name = name,
    cuisine = "Italian",
    difficulty = "Easy",
    prepTimeMinutes = 20,
    cookTimeMinutes = 15,
    servings = 4,
    caloriesPerServing = 300,
    rating = 4.6,
    reviewCount = 98,
    ingredients = ingredients,
    instructions = listOf("Preheat the oven.", "Bake."),
    tags = listOf("Pizza"),
    mealType = listOf("Dinner"),
)
