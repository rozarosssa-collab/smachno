package ua.edu.chnu.kkn.smachno.ui.login

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import smachno.shared.generated.resources.Res
import smachno.shared.generated.resources.login_error_password_short
import smachno.shared.generated.resources.login_error_required
import smachno.shared.generated.resources.login_error_username_short
import ua.edu.chnu.kkn.smachno.FakeAuthRepository
import ua.edu.chnu.kkn.smachno.data.common.Result
import ua.edu.chnu.kkn.smachno.domain.auth.LoginUseCase
import ua.edu.chnu.kkn.smachno.ui.ViewModelTest

/** Лаба 11, п.2: стан, валідація та події екрана входу. */
class LoginViewModelTest : ViewModelTest() {

    private val auth = FakeAuthRepository()
    private fun viewModel() = LoginViewModel(LoginUseCase(auth))

    private fun LoginViewModel.signIn(username: String, password: String) {
        onAction(LoginAction.UsernameChanged(username))
        onAction(LoginAction.PasswordChanged(password))
        onAction(LoginAction.SignIn)
    }

    @Test
    fun emptyFields_showRequiredErrorsAndDoNotCallTheServer() {
        val viewModel = viewModel()

        viewModel.onAction(LoginAction.SignIn)

        assertEquals(Res.string.login_error_required, viewModel.state.value.usernameError)
        assertEquals(Res.string.login_error_required, viewModel.state.value.passwordError)
        assertTrue(auth.loginCalls.isEmpty())
    }

    @Test
    fun shortValues_showLengthErrors() {
        val viewModel = viewModel()

        viewModel.signIn("ab", "12345")

        assertEquals(Res.string.login_error_username_short, viewModel.state.value.usernameError)
        assertEquals(Res.string.login_error_password_short, viewModel.state.value.passwordError)
        assertTrue(auth.loginCalls.isEmpty())
    }

    @Test
    fun typingClearsTheError() {
        val viewModel = viewModel()
        viewModel.onAction(LoginAction.SignIn)

        viewModel.onAction(LoginAction.UsernameChanged("e"))

        assertNull(viewModel.state.value.usernameError)
    }

    @Test
    fun success_trimsTheNameAndSendsSignedIn() = runTest {
        val viewModel = viewModel()

        viewModel.signIn("  emilys ", "emilyspass")

        assertEquals(listOf("emilys" to "emilyspass"), auth.loginCalls)
        assertEquals(LoginEvent.SignedIn, viewModel.events.first())
        assertFalse(viewModel.state.value.isLoading)
    }

    @Test
    fun failure_sendsTheErrorMessage() = runTest {
        auth.loginResult = Result.Failure("Invalid credentials")
        val viewModel = viewModel()

        viewModel.signIn("emilys", "wrong-password")

        assertEquals(LoginEvent.ShowError("Invalid credentials"), viewModel.events.first())
        assertFalse(viewModel.state.value.isLoading)
    }

    @Test
    fun passwordVisibilityToggles() {
        val viewModel = viewModel()

        viewModel.onAction(LoginAction.TogglePasswordVisibility)

        assertTrue(viewModel.state.value.isPasswordVisible)
    }

    @Test
    fun demoButtonFillsBothFields() {
        val viewModel = viewModel()

        viewModel.onAction(LoginAction.FillDemoCredentials)

        assertEquals("emilys", viewModel.state.value.username)
        assertEquals("emilyspass", viewModel.state.value.password)
    }
}
