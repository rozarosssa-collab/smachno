package ua.edu.chnu.kkn.smachno.data.local.entity

import androidx.room3.ColumnInfo
import androidx.room3.Entity
import androidx.room3.ForeignKey
import androidx.room3.PrimaryKey

/**
 * Оцінка рецепта - зв'язок один до одного з [RecipeEntity].
 *
 * Первинний ключ тут водночас і зовнішній, тому на один рецепт припадає
 * щонайбільше один рядок. Видалили рецепт - зникла і його оцінка.
 */
@Entity(
    tableName = "recipe_stats",
    foreignKeys = [
        ForeignKey(
            entity = RecipeEntity::class,
            parentColumns = ["id"],
            childColumns = ["recipe_id"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
)
internal data class RecipeStatsEntity(
    @PrimaryKey
    @ColumnInfo(name = "recipe_id")
    val recipeId: Int,
    val rating: Double,
    @ColumnInfo(name = "review_count")
    val reviewCount: Int,
)
