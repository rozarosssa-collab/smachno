package ua.edu.chnu.kkn.smachno.data.recipes

import androidx.room3.withWriteTransaction
import kotlin.time.Clock
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import ua.edu.chnu.kkn.smachno.core.logging.AppLogger
import ua.edu.chnu.kkn.smachno.data.local.AppDatabase
import ua.edu.chnu.kkn.smachno.data.local.dao.IngredientDao
import ua.edu.chnu.kkn.smachno.data.local.dao.RecipeDao
import ua.edu.chnu.kkn.smachno.data.local.dao.RecipeStatsDao
import ua.edu.chnu.kkn.smachno.data.local.mapper.mergeSavedRecipes
import ua.edu.chnu.kkn.smachno.data.local.mapper.toEntity
import ua.edu.chnu.kkn.smachno.data.local.mapper.toIngredientEntities
import ua.edu.chnu.kkn.smachno.data.local.mapper.toStatsEntity
import ua.edu.chnu.kkn.smachno.data.recipes.model.Recipe
import ua.edu.chnu.kkn.smachno.data.recipes.model.SavedRecipe
import ua.edu.chnu.kkn.smachno.domain.recipes.SavedRecipeRepository

internal class AppSavedRecipeRepository(
    private val database: AppDatabase,
    private val recipeDao: RecipeDao,
    private val recipeStatsDao: RecipeStatsDao,
    private val ingredientDao: IngredientDao,
) : SavedRecipeRepository {

    override fun observeSavedIds(): Flow<Set<Int>> =
        recipeDao.observeIds().map { it.toSet() }

    override fun observeSaved(): Flow<List<SavedRecipe>> = combine(
        recipeDao.observeRecipesWithStats(),
        recipeDao.observeRecipesWithIngredients(),
        ::mergeSavedRecipes,
    )

    /**
     * Три таблиці пишемо однією транзакцією: або рецепт потрапляє в базу
     * цілим, або не потрапляє зовсім, навіть якщо застосунок вб'ють посередині.
     */
    override suspend fun save(recipe: Recipe) {
        database.withWriteTransaction {
            recipeDao.insert(recipe.toEntity(savedAt = Clock.System.now().toEpochMilliseconds()))
            recipeStatsDao.insert(recipe.toStatsEntity())
            // Повторне збереження не має дублювати склад.
            ingredientDao.deleteByRecipeId(recipe.id)
            ingredientDao.insertAll(recipe.toIngredientEntities())
        }
        AppLogger.d { "Рецепт ${recipe.id} збережено в базу" }
    }

    /** Оцінка та інгредієнти зникають самі: зовнішні ключі з каскадним видаленням. */
    override suspend fun remove(recipeId: Int) {
        recipeDao.deleteById(recipeId)
        AppLogger.d { "Рецепт $recipeId прибрано з бази" }
    }
}
