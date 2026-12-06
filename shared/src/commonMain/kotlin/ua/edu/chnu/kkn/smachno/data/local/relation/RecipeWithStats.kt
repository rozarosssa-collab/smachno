package ua.edu.chnu.kkn.smachno.data.local.relation

import androidx.room3.Embedded
import androidx.room3.Relation
import ua.edu.chnu.kkn.smachno.data.local.entity.RecipeEntity
import ua.edu.chnu.kkn.smachno.data.local.entity.RecipeStatsEntity

/** Зв'язок 1:1: рецепт разом із його оцінкою. */
internal data class RecipeWithStats(
    @Embedded
    val recipe: RecipeEntity,
    @Relation(parentColumns = ["id"], entityColumns = ["recipe_id"])
    val stats: RecipeStatsEntity?,
)
