package ua.edu.chnu.kkn.smachno.data.local.dao

import androidx.room3.Dao
import androidx.room3.Insert
import androidx.room3.OnConflictStrategy
import androidx.room3.Query
import kotlinx.coroutines.flow.Flow
import ua.edu.chnu.kkn.smachno.data.local.entity.RecipeStatsEntity

@Dao
internal interface RecipeStatsDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(stats: RecipeStatsEntity): Long

    @Query("DELETE FROM recipe_stats WHERE recipe_id = :recipeId")
    suspend fun deleteById(recipeId: Int): Int

    @Query("SELECT * FROM recipe_stats ORDER BY recipe_id")
    fun observeAll(): Flow<List<RecipeStatsEntity>>
}
