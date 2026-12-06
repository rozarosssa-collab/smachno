package ua.edu.chnu.kkn.smachno.ui.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import org.jetbrains.compose.resources.stringResource
import smachno.shared.generated.resources.Res
import smachno.shared.generated.resources.home_detail_ingredients
import smachno.shared.generated.resources.home_recipe_calories
import smachno.shared.generated.resources.home_recipe_meta
import smachno.shared.generated.resources.home_recipe_servings
import smachno.shared.generated.resources.home_recipe_time
import smachno.shared.generated.resources.home_saved_count
import smachno.shared.generated.resources.home_saved_empty
import smachno.shared.generated.resources.home_saved_source
import ua.edu.chnu.kkn.smachno.data.recipes.model.SavedRecipe

/**
 * Друга вкладка: результат SQL-запиту до локальної бази. Нічого не качаємо -
 * список читається з файлу і працює без мережі.
 */
@Composable
internal fun SavedRecipesPane(
    recipes: List<SavedRecipe>,
    onRemove: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    if (recipes.isEmpty()) {
        Box(modifier = modifier, contentAlignment = Alignment.Center) {
            Text(
                text = stringResource(Res.string.home_saved_empty),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(24.dp),
            )
        }
        return
    }

    LazyVerticalGrid(
        columns = GridCells.Adaptive(minSize = 280.dp),
        modifier = modifier,
        contentPadding = PaddingValues(16.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item(span = { GridItemSpan(maxLineSpan) }) {
            Text(
                text = stringResource(Res.string.home_saved_count, recipes.size),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        items(items = recipes, key = { it.id }) { recipe ->
            SavedRecipeCard(recipe = recipe, onRemove = { onRemove(recipe.id) })
        }
    }
}

@Composable
private fun SavedRecipeCard(recipe: SavedRecipe, onRemove: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
        ),
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = recipe.name,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )
                Text(
                    text = recipe.rating.toString(),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary,
                )
                // Усі картки тут із бази, тому серце завжди заповнене, а натиск його знімає.
                SaveButton(isSaved = true, onClick = onRemove)
            }
            Text(
                text = stringResource(Res.string.home_recipe_meta, recipe.cuisine, recipe.difficulty),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                Text(
                    text = stringResource(Res.string.home_recipe_time, recipe.totalTimeMinutes),
                    style = MaterialTheme.typography.bodySmall,
                )
                Text(
                    text = stringResource(Res.string.home_recipe_servings, recipe.servings),
                    style = MaterialTheme.typography.bodySmall,
                )
                Text(
                    text = stringResource(Res.string.home_recipe_calories, recipe.caloriesPerServing),
                    style = MaterialTheme.typography.bodySmall,
                )
            }
            Text(
                text = stringResource(Res.string.home_saved_source, recipe.source),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            if (recipe.ingredients.isNotEmpty()) {
                Text(
                    text = stringResource(Res.string.home_detail_ingredients),
                    style = MaterialTheme.typography.titleSmall,
                    modifier = Modifier.padding(top = 6.dp),
                )
                recipe.ingredients.forEach { ingredient ->
                    Text(
                        text = "• $ingredient",
                        style = MaterialTheme.typography.bodySmall,
                    )
                }
            }
        }
    }
}
