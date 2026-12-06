package ua.edu.chnu.kkn.smachno.ui.home

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeContentPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyGridState
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.adaptive.ExperimentalMaterial3AdaptiveApi
import androidx.compose.material3.adaptive.layout.AnimatedPane
import androidx.compose.material3.adaptive.layout.ListDetailPaneScaffold
import androidx.compose.material3.adaptive.layout.ListDetailPaneScaffoldRole
import androidx.compose.material3.adaptive.navigation.rememberListDetailPaneScaffoldNavigator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.backhandler.BackHandler
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.paging.LoadState
import androidx.paging.compose.LazyPagingItems
import androidx.paging.compose.collectAsLazyPagingItems
import androidx.paging.compose.itemKey
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import smachno.shared.generated.resources.Res
import smachno.shared.generated.resources.home_append_error
import smachno.shared.generated.resources.home_empty
import smachno.shared.generated.resources.home_greeting
import smachno.shared.generated.resources.home_recipe_calories
import smachno.shared.generated.resources.home_recipe_meta
import smachno.shared.generated.resources.home_recipe_servings
import smachno.shared.generated.resources.home_recipe_time
import smachno.shared.generated.resources.home_retry
import smachno.shared.generated.resources.home_save_recipe
import smachno.shared.generated.resources.home_saved_title
import smachno.shared.generated.resources.home_sign_out
import smachno.shared.generated.resources.home_tab_recipes
import smachno.shared.generated.resources.home_tab_saved
import smachno.shared.generated.resources.home_title
import smachno.shared.generated.resources.home_unsave_recipe
import ua.edu.chnu.kkn.smachno.data.recipes.model.Recipe
import ua.edu.chnu.kkn.smachno.ui.common.ObserveEvents

/** Дві сторінки нижньої навігації: те, що прийшло з мережі, і те, що лежить у базі. */
private enum class HomeTab { Recipes, Saved }

@OptIn(
    ExperimentalMaterial3Api::class,
    ExperimentalMaterial3AdaptiveApi::class,
    ExperimentalComposeUiApi::class,
)
@Composable
internal fun HomeScreen(
    onSignedOut: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: HomeViewModel = koinViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val recipes = viewModel.recipes.collectAsLazyPagingItems()

    // Навігатор тримає, який рецепт зараз відкрито, і сам вирішує, показати
    // панелі поруч чи одну поверх одної - залежно від ширини вікна.
    val navigator = rememberListDetailPaneScaffoldNavigator<Int>()
    val scope = rememberCoroutineScope()

    // Вкладка зберігається як номер: enum у rememberSaveable довелося б окремо описувати для кожної платформи.
    var selectedTab by rememberSaveable { mutableIntStateOf(HomeTab.Recipes.ordinal) }
    val tab = HomeTab.entries[selectedTab]

    // Стан прокрутки живе тут, а не в сітці, - інакше перехід на другу вкладку
    // і назад повертав би список на самий початок.
    val gridState = rememberLazyGridState()

    ObserveEvents(viewModel.events) { event ->
        when (event) {
            HomeEvent.SignedOut -> onSignedOut()
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize().safeContentPadding(),
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = stringResource(
                                when (tab) {
                                    HomeTab.Recipes -> Res.string.home_title
                                    HomeTab.Saved -> Res.string.home_saved_title
                                },
                            ),
                            style = MaterialTheme.typography.titleLarge,
                        )
                        if (state.username.isNotEmpty()) {
                            Text(
                                text = stringResource(Res.string.home_greeting, state.username),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                },
                actions = {
                    TextButton(onClick = { viewModel.onAction(HomeAction.SignOut) }) {
                        Text(stringResource(Res.string.home_sign_out))
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainer,
                ),
            )
        },
        bottomBar = {
            NavigationBar {
                NavigationBarItem(
                    selected = tab == HomeTab.Recipes,
                    onClick = { selectedTab = HomeTab.Recipes.ordinal },
                    icon = { Icon(Icons.AutoMirrored.Filled.List, contentDescription = null) },
                    label = { Text(stringResource(Res.string.home_tab_recipes)) },
                )
                NavigationBarItem(
                    selected = tab == HomeTab.Saved,
                    onClick = { selectedTab = HomeTab.Saved.ordinal },
                    icon = { Icon(Icons.Filled.Favorite, contentDescription = null) },
                    label = { Text(stringResource(Res.string.home_tab_saved)) },
                )
            }
        },
    ) { innerPadding ->
        val selectedId = navigator.currentDestination?.contentKey
        val canGoBackToList = navigator.canNavigateBack()

        // На вузькому вікні системна кнопка "назад" має закривати деталі,
        // а не весь екран зі списком. BackHandler позначений застарілим на
        // користь NavigationEventHandler, але той тягне окремий стан події
        // навігації, якого тут більше ніде не треба.
        @Suppress("DEPRECATION")
        BackHandler(enabled = tab == HomeTab.Recipes && canGoBackToList) {
            scope.launch { navigator.navigateBack() }
        }

        if (tab == HomeTab.Saved) {
            SavedRecipesPane(
                recipes = state.savedRecipes,
                onRemove = { id -> viewModel.onAction(HomeAction.RemoveSaved(id)) },
                modifier = Modifier.fillMaxSize().padding(innerPadding),
            )
            return@Scaffold
        }

        ListDetailPaneScaffold(
            navigator.scaffoldDirective,
            navigator.scaffoldState,
            modifier = Modifier.fillMaxSize().padding(innerPadding),
            listPane = {
                AnimatedPane {
                    RecipeListPane(
                        recipes = recipes,
                        gridState = gridState,
                        selectedId = selectedId,
                        savedIds = state.savedIds,
                        onToggleSaved = { recipe -> viewModel.onAction(HomeAction.ToggleSaved(recipe)) },
                        onRecipeClick = { id ->
                            scope.launch {
                                navigator.navigateTo(ListDetailPaneScaffoldRole.Detail, id)
                            }
                        },
                    )
                }
            },
            detailPane = {
                AnimatedPane {
                    // Деталі беремо з уже завантажених сторінок, без окремого запиту.
                    val snapshot = recipes.itemSnapshotList
                    val recipe = remember(selectedId, snapshot) {
                        snapshot.items.firstOrNull { it.id == selectedId }
                    }
                    RecipeDetailPane(
                        recipe = recipe,
                        // Кнопка потрібна лише там, де панелі не вміщаються поруч.
                        canNavigateBack = canGoBackToList,
                        onBack = { scope.launch { navigator.navigateBack() } },
                    )
                }
            },
        )
    }
}

@Composable
private fun RecipeListPane(
    recipes: LazyPagingItems<Recipe>,
    gridState: LazyGridState,
    selectedId: Int?,
    savedIds: Set<Int>,
    onToggleSaved: (Recipe) -> Unit,
    onRecipeClick: (Int) -> Unit,
) {
    val refreshState = recipes.loadState.refresh

    Box(modifier = Modifier.fillMaxSize()) {
        when {
            // Перше завантаження або перезавантаження з нуля.
            refreshState is LoadState.Loading -> CircularProgressIndicator(
                Modifier.align(Alignment.Center),
            )

            refreshState is LoadState.Error -> ErrorBlock(
                message = refreshState.error.message.orEmpty(),
                onRetry = recipes::retry,
                modifier = Modifier.align(Alignment.Center),
            )

            recipes.itemCount == 0 -> Text(
                text = stringResource(Res.string.home_empty),
                modifier = Modifier.align(Alignment.Center),
            )

            else -> RecipeGrid(
                recipes = recipes,
                gridState = gridState,
                selectedId = selectedId,
                savedIds = savedIds,
                onToggleSaved = onToggleSaved,
                onRecipeClick = onRecipeClick,
            )
        }
    }
}

@Composable
private fun RecipeGrid(
    recipes: LazyPagingItems<Recipe>,
    gridState: LazyGridState,
    selectedId: Int?,
    savedIds: Set<Int>,
    onToggleSaved: (Recipe) -> Unit,
    onRecipeClick: (Int) -> Unit,
) {
    // Колонки рахуються від ширини самої панелі, тому сітка однаково
    // доречна і на телефоні, і на половині екрана десктопа.
    LazyVerticalGrid(
        columns = GridCells.Adaptive(minSize = 280.dp),
        state = gridState,
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        items(
            count = recipes.itemCount,
            // Стабільний ключ: під час довантаження вже показані картки не перемальовуються.
            key = recipes.itemKey { it.id },
        ) { index ->
            val recipe = recipes[index]
            if (recipe != null) {
                RecipeCard(
                    recipe = recipe,
                    isSelected = recipe.id == selectedId,
                    isSaved = recipe.id in savedIds,
                    onToggleSaved = { onToggleSaved(recipe) },
                    onClick = { onRecipeClick(recipe.id) },
                )
            }
        }

        // Підвал списку: що відбувається з наступною сторінкою.
        when (val appendState = recipes.loadState.append) {
            is LoadState.Loading -> item(span = { GridItemSpan(maxLineSpan) }) {
                Box(Modifier.fillMaxWidth().padding(16.dp), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(Modifier.size(28.dp))
                }
            }

            is LoadState.Error -> item(span = { GridItemSpan(maxLineSpan) }) {
                ErrorBlock(
                    message = appendState.error.message
                        ?: stringResource(Res.string.home_append_error),
                    onRetry = recipes::retry,
                    modifier = Modifier.fillMaxWidth(),
                )
            }

            is LoadState.NotLoading -> Unit
        }
    }
}

@Composable
private fun RecipeCard(
    recipe: Recipe,
    isSelected: Boolean,
    isSaved: Boolean,
    onToggleSaved: () -> Unit,
    onClick: () -> Unit,
) {
    Card(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick),
        colors = CardDefaults.cardColors(
            containerColor = if (isSelected) {
                MaterialTheme.colorScheme.secondaryContainer
            } else {
                MaterialTheme.colorScheme.surfaceContainerHigh
            },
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
                SaveButton(isSaved = isSaved, onClick = onToggleSaved)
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
        }
    }
}

@Composable
internal fun ErrorBlock(message: String, onRetry: () -> Unit, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(
            text = message,
            style = MaterialTheme.typography.bodyMedium,
            textAlign = TextAlign.Center,
        )
        Button(onClick = onRetry) {
            Text(stringResource(Res.string.home_retry))
        }
    }
}

/**
 * Серце біля картки: заповнене, якщо рецепт уже лежить у базі, і контурне,
 * якщо ще ні. Спільне для обох вкладок.
 */
@Composable
internal fun SaveButton(isSaved: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier) {
    IconButton(onClick = onClick, modifier = modifier) {
        Icon(
            imageVector = if (isSaved) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
            contentDescription = stringResource(
                if (isSaved) Res.string.home_unsave_recipe else Res.string.home_save_recipe,
            ),
            tint = MaterialTheme.colorScheme.primary,
        )
    }
}
