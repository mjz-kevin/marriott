package com.marriott.mrt.core.vm

import androidx.annotation.LayoutRes
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Base interface that is required to use this pattern. Makes it so that we can easily manage
 * the scope and provide a pattern around sending events to the UI(fragment/activity).
 *
 * Nested VM instances will need to be lazily constructed in order to avoid Exceptions on
 * initialization from usages of the parent VM's [CoroutineScope] in the NestedVM init block.
 */
interface NestedVMProvider<E : Any> {
    fun sendEvent(event: E)
    val nestedScope: CoroutineScope
}

abstract class MarriottNestedViewModel<VS : Any>(
        vmProvider: NestedVMProvider<*>
) {

    /**
     * Pull the scope from the VM to run operations here.
     */
    protected val scope: CoroutineScope = vmProvider.nestedScope

    /**
     * constant used to show the nested VM is not using an include layout
     */
    private val NO_LAYOUT_USED = -1

    /**
     * Layout ID that can be used if you want to use your item as an include
     */
    @LayoutRes
    open fun getLayoutId(): Int = NO_LAYOUT_USED

    private val _viewState: MutableLiveData<VS> by lazy {
        MutableLiveData<VS>().apply {
            value = buildInitialState()
        }
    }

    /**
     * Should be observed by the UI to receive the view state.
     */
    val viewState: LiveData<VS>
        get() = _viewState

    /**
     * quick access to the current state of without having to jump through the LD directly.
     */
    protected val currentState: VS
        get() = viewState.value!!

    /**
     * Abstract function required to be implemented to build the initial UI State Object. This
     * State will automatically be supplied to the viewState.
     *
     * @return ViewState Object
     */
    abstract fun buildInitialState(): VS

    /**
     * Main Thread Updates only
     * The implementing ViewModel can call this to update the LiveData with the provided State Object.
     */
    protected fun updateState(updated: VS) {
        _viewState.value = updated
    }

    /**
     * For updating the state on the background thread.
     *
     * The implementing ViewModel can call this to update the LiveData with the provided State Object.
     */
    protected fun postState(updated: VS) {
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
    protected fun updateState(updateFunction: VS.() -> VS) =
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
    protected suspend fun postState(updateFunction: VS.() -> VS) = runOnUIThread {
        updateState(updateFunction(_viewState.value!!))
    }

    /**
     * Utility import function that allows for a quick switch to the main thread via a coroutine.
     * Use:
     * runOnUIThread {
     *   //do work
     * }
     */
    protected suspend fun runOnUIThread(runnable: suspend () -> Unit) = withContext(Dispatchers.Main.immediate) {
        runnable()
    }
}
