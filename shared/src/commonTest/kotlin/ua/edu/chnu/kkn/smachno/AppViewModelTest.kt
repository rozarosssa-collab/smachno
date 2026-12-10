package ua.edu.chnu.kkn.smachno

import kotlin.test.Test
import kotlin.test.assertEquals
import ua.edu.chnu.kkn.smachno.domain.auth.IsSignedInUseCase
import ua.edu.chnu.kkn.smachno.domain.onboarding.IsOnboardingPassedUseCase
import ua.edu.chnu.kkn.smachno.ui.ViewModelTest

/** Лаба 11, п.2: з якого екрана стартує застосунок. */
class AppViewModelTest : ViewModelTest() {

    private fun start(signedIn: Boolean, onboardingPassed: Boolean) = AppViewModel(
        IsOnboardingPassedUseCase(FakePreferencesRepository(onboardingPassed)),
        IsSignedInUseCase(FakeAuthRepository(signedIn)),
    ).startDestination.value

    @Test
    fun firstLaunchOpensOnboarding() = assertEquals(Onboarding, start(signedIn = false, onboardingPassed = false))

    @Test
    fun afterOnboardingOpensLogin() = assertEquals(Login, start(signedIn = false, onboardingPassed = true))

    @Test
    fun signedInUserOpensHome() = assertEquals(Home, start(signedIn = true, onboardingPassed = true))

    @Test
    fun tokenWinsOverOnboardingFlag() = assertEquals(Home, start(signedIn = true, onboardingPassed = false))
}
