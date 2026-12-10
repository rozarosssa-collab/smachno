package ua.edu.chnu.kkn.smachno.data.recipes

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertNull
import kotlinx.coroutines.test.runTest
import ua.edu.chnu.kkn.smachno.data.common.Result
import ua.edu.chnu.kkn.smachno.data.common.map
import ua.edu.chnu.kkn.smachno.data.recipes.model.RecipesResponse
import ua.edu.chnu.kkn.smachno.data.recipes.service.RecipeApiService
import ua.edu.chnu.kkn.smachno.testRecipe

/** Лаба 11, п.1: відповідь сервера -> сторінка рецептів, та функція Result.map. */
class RecipePageMappingTest {

    private fun repository(result: Result<RecipesResponse>) = AppRecipeRepository(
        object : RecipeApiService {
            override suspend fun recipes(limit: Int, skip: Int) = result
        },
    )

    private fun response(count: Int, total: Int) =
        RecipesResponse(recipes = (1..count).map { testRecipe(id = it) }, total = total)

    @Test
    fun nextSkipPointsAfterTheLoadedItems() = runTest {
        val page = repository(Result.Success(response(count = 10, total = 50))).recipes(limit = 10, skip = 20)

        assertEquals(30, page.map { it.nextSkip }.data())
    }

    @Test
    fun lastPageHasNoNextSkip() = runTest {
        val page = repository(Result.Success(response(count = 10, total = 50))).recipes(limit = 10, skip = 40)

        assertNull(page.map { it.nextSkip }.data())
    }

    @Test
    fun emptyAnswerEndsTheList() = runTest {
        val page = repository(Result.Success(response(count = 0, total = 50))).recipes(limit = 10, skip = 20)

        assertNull(page.map { it.nextSkip }.data())
    }

    @Test
    fun failureIsPassedThroughMapUntouched() = runTest {
        val page = repository(Result.Failure("Немає зв'язку")).recipes(limit = 10, skip = 0)

        assertEquals("Немає зв'язку", assertIs<Result.Failure>(page).errorMessage)
    }

    private fun <T> Result<T>.data(): T = assertIs<Result.Success<T>>(this).data
}
