package ua.edu.chnu.kkn.smachno.data.local.dao

import androidx.room3.Dao
import androidx.room3.Delete
import androidx.room3.Insert
import androidx.room3.OnConflictStrategy
import androidx.room3.Query
import androidx.room3.Transaction
import kotlinx.coroutines.flow.Flow
import ua.edu.chnu.kkn.smachno.data.local.entity.RecipeEntity
import ua.edu.chnu.kkn.smachno.data.local.relation.RecipeWithIngredients
import ua.edu.chnu.kkn.smachno.data.local.relation.RecipeWithStats

@Dao
internal interface RecipeDao {

    // REPLACE тут не підходить: він видаляє старий рядок, а каскад
    // разом з ним знесе оцінку та інгредієнти. IGNORE лишає наявний рядок.
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(recipe: RecipeEntity): Long

    @Delete
    suspend fun delete(recipe: RecipeEntity): Int

    @Query("DELETE FROM recipes WHERE id = :id")
    suspend fun deleteById(id: Int): Int

    @Query("SELECT * FROM recipes ORDER BY saved_at DESC, id DESC")
    fun observeAll(): Flow<List<RecipeEntity>>

    /** Лише ключі: за ними кнопка в списку з мережі знає, яку іконку малювати. */
    @Query("SELECT id FROM recipes")
    fun observeIds(): Flow<List<Int>>

    @Transaction
    @Query("SELECT * FROM recipes ORDER BY saved_at DESC, id DESC")
    fun observeRecipesWithStats(): Flow<List<RecipeWithStats>>

    @Transaction
    @Query("SELECT * FROM recipes ORDER BY saved_at DESC, id DESC")
    fun observeRecipesWithIngredients(): Flow<List<RecipeWithIngredients>>
}
