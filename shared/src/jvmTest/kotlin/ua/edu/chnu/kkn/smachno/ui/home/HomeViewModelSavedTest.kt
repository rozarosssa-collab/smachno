package ua.edu.chnu.kkn.smachno.ui.home

import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.job
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import kotlinx.coroutines.withTimeout
import ua.edu.chnu.kkn.smachno.data.auth.model.response.RefreshResponse
import ua.edu.chnu.kkn.smachno.data.common.Result
import ua.edu.chnu.kkn.smachno.data.local.AppDatabase
import ua.edu.chnu.kkn.smachno.data.local.inMemoryDatabase
import ua.edu.chnu.kkn.smachno.data.local.sampleRecipe
import ua.edu.chnu.kkn.smachno.data.recipes.AppSavedRecipeRepository
import ua.edu.chnu.kkn.smachno.data.recipes.model.RecipePage
import ua.edu.chnu.kkn.smachno.domain.auth.AuthRepository
import ua.edu.chnu.kkn.smachno.domain.auth.SignOutUseCase
import ua.edu.chnu.kkn.smachno.domain.auth.SignedInUsernameUseCase
import ua.edu.chnu.kkn.smachno.domain.recipes.ObserveSavedRecipeIdsUseCase
import ua.edu.chnu.kkn.smachno.domain.recipes.ObserveSavedRecipesUseCase
import ua.edu.chnu.kkn.smachno.domain.recipes.ObtainRecipePageUseCase
import ua.edu.chnu.kkn.smachno.domain.recipes.RecipeRepository
import ua.edu.chnu.kkn.smachno.domain.recipes.RemoveSavedRecipeUseCase
import ua.edu.chnu.kkn.smachno.domain.recipes.SaveRecipeUseCase

/**
 * Модель екрана разом зі справжньою базою в пам'яті: перевіряємо весь шлях
 * "натиснули на серце -> запис у Room -> новий стан екрана".
 */
@OptIn(ExperimentalCoroutinesApi::class)
class HomeViewModelSavedTest {

    private lateinit var db: AppDatabase
    private lateinit var viewModel: HomeViewModel

    private object NoNetwork : RecipeRepository {
        override suspend fun recipes(limit: Int, skip: Int) =
            Result.Success(RecipePage(recipes = emptyList(), total = 0, nextSkip = null))
    }

    private object FakeAuth : AuthRepository {
        override suspend fun login(username: String, password: String) = Result.Success(Unit)
        override suspend fun refresh(refreshToken: String): Result<RefreshResponse> =
            Result.Failure("не потрібно")
        override suspend fun isSignedIn() = true
        override suspend fun signedInUsername() = "emilys"
        override suspend fun signOut() = Unit
    }

    @BeforeTest
    fun setUp() {
        Dispatchers.setMain(Dispatchers.Unconfined)
        db = inMemoryDatabase()
        val repository = AppSavedRecipeRepository(db, db.recipeDao(), db.recipeStatsDao(), db.ingredientDao())
        viewModel = HomeViewModel(
            obtainRecipePageUseCase = ObtainRecipePageUseCase(NoNetwork),
            observeSavedRecipesUseCase = ObserveSavedRecipesUseCase(repository),
            observeSavedRecipeIdsUseCase = ObserveSavedRecipeIdsUseCase(repository),
            saveRecipeUseCase = SaveRecipeUseCase(repository),
            removeSavedRecipeUseCase = RemoveSavedRecipeUseCase(repository),
            signedInUsernameUseCase = SignedInUsernameUseCase(FakeAuth),
            signOutUseCase = SignOutUseCase(FakeAuth),
        )
    }

    @AfterTest
    fun tearDown() {
        // Модель підписана на запити до бази. Закрити базу, поки вони ще працюють,
        // не можна: обрив нативного з'єднання посеред запиту валить усю JVM.
        runBlocking { viewModel.viewModelScope.coroutineContext.job.cancelAndJoin() }
        db.close()
        Dispatchers.resetMain()
    }

    /** Чекає, поки стан задовольнить умову: Room віддає результат з іншого потоку. */
    private fun awaitState(condition: (HomeState) -> Boolean): HomeState = runBlocking {
        withTimeout(10_000) { viewModel.state.first(condition) }
    }

    @Test
    fun toggleOnce_savesTheRecipe_andTheCardAppearsOnTheSecondTab() {
        val recipe = sampleRecipe(id = 3)

        viewModel.onAction(HomeAction.ToggleSaved(recipe))

        val state = awaitState { 3 in it.savedIds && it.savedRecipes.isNotEmpty() }
        assertEquals(listOf("Margherita Pizza"), state.savedRecipes.map { it.name })
        assertEquals(3, state.savedRecipes.single().ingredients.size)
    }

    @Test
    fun toggleTwice_removesTheRecipeAgain() {
        val recipe = sampleRecipe(id = 3)
        viewModel.onAction(HomeAction.ToggleSaved(recipe))
        awaitState { 3 in it.savedIds }

        viewModel.onAction(HomeAction.ToggleSaved(recipe))

        val state = awaitState { it.savedIds.isEmpty() && it.savedRecipes.isEmpty() }
        assertTrue(state.savedRecipes.isEmpty())
    }

    @Test
    fun removeFromTheSecondTab_leavesOtherRecipes() {
        viewModel.onAction(HomeAction.ToggleSaved(sampleRecipe(id = 1, name = "One")))
        awaitState { 1 in it.savedIds }
        viewModel.onAction(HomeAction.ToggleSaved(sampleRecipe(id = 2, name = "Two")))
        awaitState { it.savedIds == setOf(1, 2) && it.savedRecipes.size == 2 }

        viewModel.onAction(HomeAction.RemoveSaved(1))

        val state = awaitState { it.savedIds == setOf(2) && it.savedRecipes.size == 1 }
        assertEquals(listOf("Two"), state.savedRecipes.map { it.name })
    }

    @Test
    fun usernameIsLoaded() {
        assertEquals("emilys", awaitState { it.username.isNotEmpty() }.username)
    }
}
