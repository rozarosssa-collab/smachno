package ua.edu.chnu.kkn.smachno.data.local.entity

import androidx.room3.ColumnInfo
import androidx.room3.Entity
import androidx.room3.PrimaryKey

/**
 * Збережений рецепт - головна таблиця, до якої прив'язані решта.
 *
 * Ключ - це id із dummyjson, а не автоінкремент: так за одним числом видно,
 * чи рецепт зі списку з мережі вже лежить у базі.
 *
 * Списки тегів і типів страви та кроки приготування свідомо не зберігаємо:
 * офлайн-копії достатньо назви, часу, калорійності й складу.
 */
@Entity(tableName = "recipes")
internal data class RecipeEntity(
    @PrimaryKey
    val id: Int,
    val name: String,
    val cuisine: String,
    val difficulty: String,
    @ColumnInfo(name = "prep_time_minutes")
    val prepTimeMinutes: Int,
    @ColumnInfo(name = "cook_time_minutes")
    val cookTimeMinutes: Int,
    val servings: Int,
    val calories: Int,
    /** Коли рецепт додали в збережені, мілісекунди Unix. За цим сортується друга вкладка. */
    @ColumnInfo(name = "saved_at")
    val savedAt: Long,
)
