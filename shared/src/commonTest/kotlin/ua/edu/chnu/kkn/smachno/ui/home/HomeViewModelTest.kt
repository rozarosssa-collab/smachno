package ua.edu.chnu.kkn.smachno.ui.home

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import ua.edu.chnu.kkn.smachno.FakeAuthRepository
import ua.edu.chnu.kkn.smachno.FakeSavedRecipeRepository
import ua.edu.chnu.kkn.smachno.data.common.Result
import ua.edu.chnu.kkn.smachno.data.recipes.model.RecipePage
import ua.edu.chnu.kkn.smachno.domain.auth.SignOutUseCase
import ua.edu.chnu.kkn.smachno.domain.auth.SignedInUsernameUseCase
import ua.edu.chnu.kkn.smachno.domain.recipes.ObserveSavedRecipeIdsUseCase
import ua.edu.chnu.kkn.smachno.domain.recipes.ObserveSavedRecipesUseCase
import ua.edu.chnu.kkn.smachno.domain.recipes.ObtainRecipePageUseCase
import ua.edu.chnu.kkn.smachno.domain.recipes.RecipeRepository
import ua.edu.chnu.kkn.smachno.domain.recipes.RemoveSavedRecipeUseCase
import ua.edu.chnu.kkn.smachno.domain.recipes.SaveRecipeUseCase
import ua.edu.chnu.kkn.smachno.testRecipe
import ua.edu.chnu.kkn.smachno.ui.ViewModelTest

/** Лаба 11, п.2: чистий unit-тест, без бази (з базою - HomeViewModelSavedTest). */
class HomeViewModelTest : ViewModelTest() {

    private val auth = FakeAuthRepository(signedIn = true)
    private val saved = FakeSavedRecipeRepository()

    private fun viewModel() = HomeViewModel(
        obtainRecipePageUseCase = ObtainRecipePageUseCase(
            object : RecipeRepository {
                override suspend fun recipes(limit: Int, skip: Int) =
                    Result.Success(RecipePage(emptyList(), total = 0, nextSkip = null))
            },
        ),
        observeSavedRecipesUseCase = ObserveSavedRecipesUseCase(saved),
        observeSavedRecipeIdsUseCase = ObserveSavedRecipeIdsUseCase(saved),
        saveRecipeUseCase = SaveRecipeUseCase(saved),
        removeSavedRecipeUseCase = RemoveSavedRecipeUseCase(saved),
        signedInUsernameUseCase = SignedInUsernameUseCase(auth),
        signOutUseCase = SignOutUseCase(auth),
    )

    @Test
    fun startsWithTheSignedInUsername() = assertEquals("emilys", viewModel().state.value.username)

    @Test
    fun toggle_savesThenRemoves() {
        val viewModel = viewModel()

        viewModel.onAction(HomeAction.ToggleSaved(testRecipe(id = 3)))
        assertEquals(setOf(3), viewModel.state.value.savedIds)
        assertEquals(listOf("Recipe 3"), viewModel.state.value.savedRecipes.map { it.name })

        viewModel.onAction(HomeAction.ToggleSaved(testRecipe(id = 3)))
        assertTrue(viewModel.state.value.savedIds.isEmpty())
    }

    @Test
    fun removeSaved_removesOnlyThatRecipe() {
        val viewModel = viewModel()
        viewModel.onAction(HomeAction.ToggleSaved(testRecipe(id = 1)))
        viewModel.onAction(HomeAction.ToggleSaved(testRecipe(id = 2)))

        viewModel.onAction(HomeAction.RemoveSaved(1))

        assertEquals(setOf(2), viewModel.state.value.savedIds)
    }

    @Test
    fun databaseErrorDoesNotCrashTheScreen() {
        saved.failOnWrite = true
        val viewModel = viewModel()

        viewModel.onAction(HomeAction.ToggleSaved(testRecipe(id = 3)))

        assertTrue(viewModel.state.value.savedIds.isEmpty())
    }

    @Test
    fun signOut_clearsTheSessionAndSendsTheEvent() = runTest {
        val viewModel = viewModel()

        viewModel.onAction(HomeAction.SignOut)

        assertEquals(1, auth.signOutCalls)
        assertEquals(HomeEvent.SignedOut, viewModel.events.first())
    }
}
