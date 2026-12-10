package ua.edu.chnu.kkn.smachno

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import ua.edu.chnu.kkn.smachno.data.auth.model.response.RefreshResponse
import ua.edu.chnu.kkn.smachno.data.common.Result
import ua.edu.chnu.kkn.smachno.data.recipes.model.Recipe
import ua.edu.chnu.kkn.smachno.data.recipes.model.SavedRecipe
import ua.edu.chnu.kkn.smachno.domain.PreferencesRepository
import ua.edu.chnu.kkn.smachno.domain.auth.AuthRepository
import ua.edu.chnu.kkn.smachno.domain.recipes.SavedRecipeRepository

/** Підробні репозиторії: ViewModel перевіряється без мережі, бази й сховища. */
internal class FakeAuthRepository(
    var signedIn: Boolean = false,
    var loginResult: Result<Unit> = Result.Success(Unit),
) : AuthRepository {
    val loginCalls = mutableListOf<Pair<String, String>>()
    var signOutCalls = 0

    override suspend fun login(username: String, password: String): Result<Unit> {
        loginCalls += username to password
        return loginResult
    }

    override suspend fun refresh(refreshToken: String): Result<RefreshResponse> =
        Result.Failure("не використовується")

    override suspend fun isSignedIn(): Boolean = signedIn

    override suspend fun signedInUsername(): String = "emilys"

    override suspend fun signOut() {
        signOutCalls++
        signedIn = false
    }
}

internal class FakePreferencesRepository(var passed: Boolean = false) : PreferencesRepository {
    override fun isOnboardingPassed(): Boolean = passed

    override fun setOnboardingPassed(passed: Boolean) {
        this.passed = passed
    }
}

internal class FakeSavedRecipeRepository(var failOnWrite: Boolean = false) : SavedRecipeRepository {
    private val saved = MutableStateFlow<List<Recipe>>(emptyList())

    override fun observeSavedIds(): Flow<Set<Int>> = saved.map { list -> list.map { it.id }.toSet() }

    override fun observeSaved(): Flow<List<SavedRecipe>> = saved.map { list -> list.map { it.asSaved() } }

    override suspend fun save(recipe: Recipe) {
        check(!failOnWrite) { "база недоступна" }
        saved.update { it + recipe }
    }

    override suspend fun remove(recipeId: Int) {
        check(!failOnWrite) { "база недоступна" }
        saved.update { list -> list.filterNot { it.id == recipeId } }
    }

    private fun Recipe.asSaved() = SavedRecipe(
        id = id, name = name, cuisine = cuisine, difficulty = difficulty,
        prepTimeMinutes = prepTimeMinutes, cookTimeMinutes = cookTimeMinutes,
        servings = servings, caloriesPerServing = caloriesPerServing,
        rating = rating, reviewCount = reviewCount, source = "dummyjson", ingredients = ingredients,
    )
}

internal fun testRecipe(id: Int = 1, ingredients: List<String> = listOf("Dough", "Cheese, sliced")) = Recipe(
    id = id,
    name = "Recipe $id",
    cuisine = "Italian",
    difficulty = "Easy",
    prepTimeMinutes = 20,
    cookTimeMinutes = 15,
    servings = 4,
    caloriesPerServing = 300,
    rating = 4.6,
    reviewCount = 98,
    ingredients = ingredients,
)
