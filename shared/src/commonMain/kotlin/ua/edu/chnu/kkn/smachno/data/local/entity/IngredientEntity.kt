package ua.edu.chnu.kkn.smachno.data.local.entity

import androidx.room3.ColumnInfo
import androidx.room3.Entity
import androidx.room3.ForeignKey
import androidx.room3.Index
import androidx.room3.PrimaryKey

/**
 * Інгредієнт рецепта - зв'язок один до багатьох з [RecipeEntity].
 *
 * Рядок у dummyjson приходить цілим, наприклад "Fresh mozzarella cheese, sliced",
 * тому поки що він лежить одним стовпцем `text`.
 */
@Entity(
    tableName = "ingredients",
    foreignKeys = [
        ForeignKey(
            entity = RecipeEntity::class,
            parentColumns = ["id"],
            childColumns = ["recipe_id"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    // Зовнішній ключ завжди індексуємо, інакше каскадне видалення читає всю таблицю.
    indices = [Index(value = ["recipe_id"])],
)
internal data class IngredientEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    @ColumnInfo(name = "recipe_id")
    val recipeId: Int,
    val text: String,
)
