package ua.edu.chnu.kkn.smachno.data.local

import androidx.room3.RenameColumn
import androidx.room3.migration.AutoMigrationSpec

/**
 * 2 -> 3: `recipes.calories` стало `recipes.calories_per_serving`.
 *
 * Без цієї специфікації Room не відрізнить перейменування від пари "видалити
 * стовпець, додати новий" і збірка падає з вимогою описати такий випадок.
 * Зі специфікацією замість цього виходить `ALTER TABLE ... RENAME COLUMN`,
 * і калорійність уже збережених рецептів лишається на місці.
 */
@RenameColumn(
    tableName = "recipes",
    fromColumnName = "calories",
    toColumnName = "calories_per_serving",
)
internal class Migration2To3 : AutoMigrationSpec
