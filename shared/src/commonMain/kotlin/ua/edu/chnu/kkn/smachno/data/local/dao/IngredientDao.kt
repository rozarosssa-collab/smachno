package ua.edu.chnu.kkn.smachno.data.local.dao

import androidx.room3.Dao
import androidx.room3.Insert
import androidx.room3.Query
import kotlinx.coroutines.flow.Flow
import ua.edu.chnu.kkn.smachno.data.local.entity.IngredientEntity

@Dao
internal interface IngredientDao {

    @Insert
    suspend fun insertAll(ingredients: List<IngredientEntity>): List<Long>

    @Query("DELETE FROM ingredients WHERE recipe_id = :recipeId")
    suspend fun deleteByRecipeId(recipeId: Int): Int

    @Query("SELECT * FROM ingredients ORDER BY id")
    fun observeAll(): Flow<List<IngredientEntity>>
}
