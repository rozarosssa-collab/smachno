package ua.edu.chnu.kkn.smachno.data.local.relation

import androidx.room3.Embedded
import androidx.room3.Relation
import ua.edu.chnu.kkn.smachno.data.local.entity.IngredientEntity
import ua.edu.chnu.kkn.smachno.data.local.entity.RecipeEntity

/** Зв'язок 1:N: рецепт разом з усіма його інгредієнтами. */
internal data class RecipeWithIngredients(
    @Embedded
    val recipe: RecipeEntity,
    @Relation(parentColumns = ["id"], entityColumns = ["recipe_id"])
    val ingredients: List<IngredientEntity>,
)
