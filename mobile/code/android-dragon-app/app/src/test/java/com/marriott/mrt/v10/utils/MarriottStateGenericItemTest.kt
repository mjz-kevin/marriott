package com.marriott.mrt.v10.utils

import androidx.lifecycle.Lifecycle
import androidx.lifecycle.Observer
import com.marriott.mrt.core_test.MarriottBaseTest
import com.marriott.mrt.v10.core.android_components.MarriottStateGenericItem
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
abstract class MarriottStateGenericItemTest<VS : Any, T : MarriottStateGenericItem<VS>> :
        MarriottBaseTest() {

    protected lateinit var genericItem: T
    protected val stateObserver: Observer<VS> = mockk(relaxed = true)

    /**
     * Function to be implemented by Test class to instantiate the GenericItem.
     */
    abstract fun genericItemProvider(): T

    /**
     * Utility to quickly grabbing the current state to run assertions on.
     */
    protected val currentState: VS
        get() = genericItem.viewState.value!!

    /**
     * Should be called near the beginning of your test. This needs to be called manually or you can
     * place it in your overridden set up function.
     *
     * This runs separately from setup as at times you need to stub out functions/classes that would
     * otherwise be called during the init. The only way to do this is to stub those BEFORE we
     * instantiate the ViewModel
     */
    open fun setupGenericItem() {
        genericItem = genericItemProvider()
        genericItem.getLifecycleRegistry().currentState = Lifecycle.State.CREATED
        genericItem.onItemCreated()
        genericItem.getLifecycleRegistry().currentState = Lifecycle.State.RESUMED
        genericItem.viewState.observeForever(stateObserver)
    }

    /**
     * Always removes observers from state
     */
    override fun tearDown() {
        super.tearDown()
        genericItem.viewState.removeObserver(stateObserver)
        genericItem.getLifecycleRegistry().currentState = Lifecycle.State.DESTROYED
        genericItem.onItemDestroyed()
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
