package ua.edu.chnu.kkn.smachno.ui.onboarding

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import ua.edu.chnu.kkn.smachno.FakePreferencesRepository
import ua.edu.chnu.kkn.smachno.domain.onboarding.MarkOnboardingPassedUseCase
import ua.edu.chnu.kkn.smachno.ui.ViewModelTest

/** Лаба 11, п.2. */
class OnboardingViewModelTest : ViewModelTest() {

    @Test
    fun complete_savesTheFlagAndSendsTheEvent() = runTest {
        val preferences = FakePreferencesRepository()
        val viewModel = OnboardingViewModel(MarkOnboardingPassedUseCase(preferences))

        viewModel.onAction(OnboardingAction.Complete)

        assertTrue(preferences.passed)
        assertEquals(OnboardingEvent.OnboardingPassed, viewModel.events.first())
    }
}
