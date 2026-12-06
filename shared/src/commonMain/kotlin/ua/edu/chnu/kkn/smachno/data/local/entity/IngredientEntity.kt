package ua.edu.chnu.kkn.smachno.data.local.entity

import androidx.room3.ColumnInfo
import androidx.room3.Entity
import androidx.room3.ForeignKey
import androidx.room3.Index
import androidx.room3.PrimaryKey

/**
 * Інгредієнт рецепта - зв'язок один до багатьох з [RecipeEntity].
 *
 * Рядок у dummyjson приходить цілим, наприклад "Fresh mozzarella cheese, sliced".
 * До версії 4 він лежав одним стовпцем `text`, відтоді його розділено: `name` -
 * сам продукт, `note` - уточнення після першої коми (порожнє, якщо коми не було).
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
    val name: String,
    val note: String,
)
