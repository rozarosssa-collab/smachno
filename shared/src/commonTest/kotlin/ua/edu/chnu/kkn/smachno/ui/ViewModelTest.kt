package ua.edu.chnu.kkn.smachno.ui

import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain

/**
 * Основа для тестів ViewModel: viewModelScope працює на Dispatchers.Main, якого
 * в тестах немає, тому підставляємо тестовий диспетчер.
 */
@OptIn(ExperimentalCoroutinesApi::class)
abstract class ViewModelTest {

    @BeforeTest
    fun setMainDispatcher() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @AfterTest
    fun resetMainDispatcher() = Dispatchers.resetMain()
}
