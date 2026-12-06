package ua.edu.chnu.kkn.smachno.di

import com.russhwolf.settings.Settings
import org.koin.core.module.dsl.bind
import org.koin.core.module.dsl.factoryOf
import org.koin.core.module.dsl.singleOf
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module
import ua.edu.chnu.kkn.smachno.AppViewModel
import ua.edu.chnu.kkn.smachno.data.local.AppDatabase
import ua.edu.chnu.kkn.smachno.data.local.getRoomDatabase
import ua.edu.chnu.kkn.smachno.data.preferences.AppPreferencesRepository
import ua.edu.chnu.kkn.smachno.data.recipes.AppSavedRecipeRepository
import ua.edu.chnu.kkn.smachno.domain.PreferencesRepository
import ua.edu.chnu.kkn.smachno.domain.auth.IsSignedInUseCase
import ua.edu.chnu.kkn.smachno.domain.auth.LoginUseCase
import ua.edu.chnu.kkn.smachno.domain.auth.SignOutUseCase
import ua.edu.chnu.kkn.smachno.domain.auth.SignedInUsernameUseCase
import ua.edu.chnu.kkn.smachno.domain.onboarding.IsOnboardingPassedUseCase
import ua.edu.chnu.kkn.smachno.domain.recipes.ObserveSavedRecipeIdsUseCase
import ua.edu.chnu.kkn.smachno.domain.recipes.ObserveSavedRecipesUseCase
import ua.edu.chnu.kkn.smachno.domain.recipes.ObtainRecipePageUseCase
import ua.edu.chnu.kkn.smachno.domain.recipes.RemoveSavedRecipeUseCase
import ua.edu.chnu.kkn.smachno.domain.recipes.SaveRecipeUseCase
import ua.edu.chnu.kkn.smachno.domain.recipes.SavedRecipeRepository
import ua.edu.chnu.kkn.smachno.domain.onboarding.MarkOnboardingPassedUseCase
import ua.edu.chnu.kkn.smachno.ui.home.HomeViewModel
import ua.edu.chnu.kkn.smachno.ui.login.LoginViewModel
import ua.edu.chnu.kkn.smachno.ui.onboarding.OnboardingViewModel

/** Рівень даних: налаштування користувача та локальна база Room. */
private val dataModule = module {
    single<Settings> { Settings() }
    singleOf(::AppPreferencesRepository) { bind<PreferencesRepository>() }

    // Будівельник бази кожна платформа віддає у platformModule, бо від неї залежить шлях до файлу.
    // Екземпляр бази у застосунку лише один: Room не любить кілька з'єднань з одним файлом.
    single { getRoomDatabase(get()) }
    single { get<AppDatabase>().recipeDao() }
    single { get<AppDatabase>().recipeStatsDao() }
    single { get<AppDatabase>().ingredientDao() }
    singleOf(::AppSavedRecipeRepository) { bind<SavedRecipeRepository>() }
}

/** Галузевий рівень: варіанти використання. */
private val domainModule = module {
    factoryOf(::IsOnboardingPassedUseCase)
    factoryOf(::MarkOnboardingPassedUseCase)
    factoryOf(::LoginUseCase)
    factoryOf(::IsSignedInUseCase)
    factoryOf(::SignOutUseCase)
    factoryOf(::SignedInUsernameUseCase)
    factoryOf(::ObtainRecipePageUseCase)
    factoryOf(::ObserveSavedRecipesUseCase)
    factoryOf(::ObserveSavedRecipeIdsUseCase)
    factoryOf(::SaveRecipeUseCase)
    factoryOf(::RemoveSavedRecipeUseCase)
}

/** Презентаційний рівень: моделі екранів. */
private val presentationModule = module {
    viewModelOf(::AppViewModel)
    viewModelOf(::OnboardingViewModel)
    viewModelOf(::LoginViewModel)
    viewModelOf(::HomeViewModel)
}

val appModule = module {
    includes(networkModule, dataModule, domainModule, presentationModule)
}
