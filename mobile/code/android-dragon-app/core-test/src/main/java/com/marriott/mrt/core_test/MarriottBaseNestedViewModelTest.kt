package com.marriott.mrt.core_test

import androidx.lifecycle.Observer
import com.marriott.mrt.core.vm.MarriottNestedViewModel
import io.mockk.mockk
import io.mockk.verify

/**
 * Base ViewModel Test. Provides set up functions for ViewModels and for the observers of
 * events and state. This class also comes with some helpful functions for verifying events and
 * state after/during testing.
 *
 * Simply extend this class when you are testing a ViewModel. Provide the state object, Event Object,
 * and ViewModel as types.
 *
 * SearchOptionsViewModelTest : MarriottBaseViewModelTest<SearchOptionsState, SearchOptionsEvents, SearchOptionsViewModel>()
 */
abstract class MarriottBaseNestedViewModelTest<VS : Any, T : MarriottNestedViewModel<VS>> :
        MarriottBaseTest() {

    protected lateinit var viewModel: T
    protected val stateObserver: Observer<VS> = mockk(relaxed = true)

    /**
     * Function to be implemented by Test class to instantiate the ViewModel.
     */
    abstract fun viewModelProvider(): T

    /**
     * Utility to quickly grabbing the current state to run assertions on.
     */
    protected val currentState: VS
        get() = viewModel.viewState.value!!

    /**
     * Should be called near the beginning of your test. This needs to be called manually or you can
     * place it in your overridden set up function.
     *
     * This has to be run after all your mocks are set up.  If you are setting up mocks specific to
     * your test then this method should be called after those mocks and NOT put in the
     * @Before fun setup()
     *
     * This runs separately from setup as at times you need to stub out functions/classes that would
     * otherwise be called during the init. The only way to do this is to stub those BEFORE we
     * instantiate the ViewModel
     */
    open fun setupViewModel() {
        viewModel = viewModelProvider()
        viewModel.viewState.observeForever(stateObserver)
    }

    /**
     * Always removes observers from state
     */
    override fun tearDown() {
        super.tearDown()
        viewModel.viewState.removeObserver(stateObserver)
    }

    /**
     * Verify that stateObserver just received updated state expected.
     */
    fun verifyState(expected: VS) {
        verify {
            stateObserver.onChanged(expected)
        }
    }
}
