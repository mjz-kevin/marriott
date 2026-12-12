package com.marriott.mrt.v10.core.android_components

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.marriott.components.generic_adapter.GenericItem

/**
 * Generic Base Item that abstracts away a state like pattern like we do for our ViewModels.
 * This way our Generic Item can have states and make other long running calls.
 */
abstract class MarriottStateGenericItem<T : Any> : GenericItem() {

    private val _viewState: MutableLiveData<T> by lazy {
        MutableLiveData<T>().apply {
            value = buildInitialState()
        }
    }

    /**
     * Should be observed by the UI to receive the view state.
     */
    val viewState: LiveData<T>
        get() = _viewState

    /**
     * Can be called by the implementing ViewModel to get the current view state.
     */
    protected val currentState: T
        get() = viewState.value!!

    /**
     * Abstract function required to be implemented to build the initial UI State Object. This
     * State will automatically be supplied to the viewState.
     *
     * @return ViewState Object
     */
    abstract fun buildInitialState(): T

    /**
     * Main Thread Updates only
     * The implementing ViewModel can call this to update the LiveData with the provided State Object.
     */
    protected fun updateState(updated: T) {
        _viewState.value = updated
    }

    /**
     * For updating the state on the background thread.
     *
     * The implementing ViewModel can call this to update the LiveData with the provided State Object.
     */
    protected fun postState(updated: T) {
        _viewState.postValue(updated)
    }

    /**
     * Main Thread Updates only
     *
     * The implementing ViewModel can call this to update the LiveData with the value output by the
     * provided function. A common use for this would be to copy the existing state object and
     * change the necessary fields.
     *
     * For example:
     *
     *     updateState {
     *         copy(title = newTitle)
     *     }
     */
    protected fun updateState(updateFunction: T.() -> T) =
            updateState(updateFunction(_viewState.value!!))

    /**
     * For updating the state on the background thread.
     *
     * The implementing ViewModel can call this to update the LiveData with the value output by the
     * provided function. A common use for this would be to copy the existing state object and
     * change the necessary fields.
     *
     * For example:
     *
     *     updateState {
     *         copy(title = newTitle)
     *     }
     *
     */
    protected fun postState(updateFunction: T.() -> T) =
            postState(updateFunction(_viewState.value!!))
}
