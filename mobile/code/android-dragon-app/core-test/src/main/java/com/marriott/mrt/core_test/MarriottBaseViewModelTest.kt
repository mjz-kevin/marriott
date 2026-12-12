package com.marriott.mrt.core_test

import androidx.lifecycle.Observer
import com.marriott.mrt.core.vm.MarriottBaseViewModel
import com.marriott.mrt.core.vm.observeEvents
import io.mockk.Called
import io.mockk.mockk
import io.mockk.verify
import io.mockk.verifyOrder
import kotlinx.coroutines.launch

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
abstract class MarriottBaseViewModelTest<VS : Any, E : Any, T : MarriottBaseViewModel<VS, E>> :
    MarriottBaseTest() {

    private var _viewModel: T? = null
    protected val viewModel: T by lazy {
        _viewModel!!
    }
    protected val stateObserver: Observer<VS> = mockk(relaxed = true)
    private val eventObserver: (E) -> Unit = mockk(relaxed = true)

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
     * This runs separately from setup as at times you need to stub out functions/classes that would
     * otherwise be called during the init. The only way to do this is to stub those BEFORE we
     * instantiate the ViewModel
     */
    open fun setupViewModel() {
        _viewModel = viewModelProvider()
        _viewModel?.viewState?.observeForever(stateObserver)
        testScope.launch { _viewModel?.observeEvents(this, eventObserver) }
    }

    /**
     * Always removes observers from state
     */
    override fun tearDown() {
        super.tearDown()
        _viewModel?.viewState?.removeObserver(stateObserver)
    }

    /**
     * Verifies one to many events are called. They must be called in the order they are provided
     */
    fun verifyEvents(vararg e: E) {
        verifyOrder {
            e.forEach {
                eventObserver.invoke(it)
            }
        }
    }

    /**
     * Verifies a single event. You can pass in a variable for "exactly" if you wish to ensure
     * your event is called one or no times.
     */
    fun verifyEvent(e: E, exactly: Int = 1) {
        verify(exactly = exactly) {
            eventObserver.invoke(e)
        }
    }

    /**
     * Verifies that no event was emitted by the ViewModel.
     */
    fun verifyNoEvents() {
        verify { eventObserver wasNot Called }
    }

    /**
     * Verify that stateObserver just received updated state expected.
     */
    fun verifyState(expected: VS) {
        verify {
            stateObserver.onChanged(expected)
        }
    }

    /**
     * Verifies an event than can happen 1 or many times. You can pass in a variable for "atLeast" and "atMost"
     * for verifications that happen multiple times.
     */
    fun verifyEvent(e: E, atLeast: Int, atMost: Int) {
        verify(atLeast = atLeast, atMost = atMost) {
            eventObserver.invoke(e)
        }
    }
}
