package ua.edu.chnu.kkn.smachno.di

import androidx.room3.Room
import androidx.room3.RoomDatabase
import kotlin.test.Test
import kotlin.test.assertSame
import org.koin.dsl.koinApplication
import org.koin.dsl.module
import ua.edu.chnu.kkn.smachno.data.local.AppDatabase
import ua.edu.chnu.kkn.smachno.domain.recipes.ObserveSavedRecipeIdsUseCase
import ua.edu.chnu.kkn.smachno.domain.recipes.ObserveSavedRecipesUseCase
import ua.edu.chnu.kkn.smachno.domain.recipes.RemoveSavedRecipeUseCase
import ua.edu.chnu.kkn.smachno.domain.recipes.SaveRecipeUseCase
import ua.edu.chnu.kkn.smachno.domain.recipes.SavedRecipeRepository

/** Граф залежностей збирається з бази в пам'яті: файл на диску тестові запуски не чіпають. */
class KoinGraphTest {

    private val inMemoryPlatform = module {
        single<RoomDatabase.Builder<AppDatabase>> { Room.inMemoryDatabaseBuilder<AppDatabase>() }
    }

    @Test
    fun savedRecipeUseCases_resolveOverOneRepositoryAndOneDatabase() {
        val koin = koinApplication { modules(appModule, inMemoryPlatform) }.koin

        koin.get<ObserveSavedRecipesUseCase>()
        koin.get<ObserveSavedRecipeIdsUseCase>()
        koin.get<SaveRecipeUseCase>()
        koin.get<RemoveSavedRecipeUseCase>()

        assertSame(koin.get<AppDatabase>(), koin.get<AppDatabase>())
        assertSame(koin.get<SavedRecipeRepository>(), koin.get<SavedRecipeRepository>())
        koin.get<AppDatabase>().close()
    }
}
