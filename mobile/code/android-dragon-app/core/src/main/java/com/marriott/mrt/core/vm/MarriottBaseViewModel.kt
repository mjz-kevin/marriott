package com.marriott.mrt.core.vm

import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleCoroutineScope
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.coroutineScope
import androidx.lifecycle.repeatOnLifecycle
import com.marriott.mrt.core.analytics.BaseAnalyticsContract
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * Base ViewModel that extends [ViewModel] and provides support for state objects
 * that each ViewModel exposes with [LiveData]. All data should be mapped to this state object and
 * updated using the provided updateState() method. A data class can be used to easily define the
 * state object.
 */
@Deprecated(
    "use MarriottBaseViewModelV2",
)
abstract class MarriottBaseViewModel<VS : Any, E : Any>(
        val baseAnalytics: BaseAnalyticsContract? = null
) : ViewModel() {

    private val eventsChannel = Channel<E>(Channel.UNLIMITED)

    val events: Flow<E>
        get() = eventsChannel.receiveAsFlow()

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
     * Can be called by the implementing ViewModel to get the current view state.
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
     * Function to post an Event to the Event Channel. An Event is something that we only want
     * to observe once (like navigating after the user clicks a button).
     *
     * @param event - the Event to post to the channel.
     */
    fun sendEvent(event: E) {
        eventsChannel.trySend(event)
    }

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
    @SuppressWarnings("kotlin:S6313") // This is not an issue.We don't allow Views to call suspend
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
    @SuppressWarnings("kotlin:S6310", "kotlin:S6311")
    protected suspend fun runOnUIThread(runnable: suspend () -> Unit) =
            withContext(Dispatchers.Main.immediate) {
                runnable()
            }
}

/**
 * Utility to quickly launch a coroutine on IO Dispatcher. This is the same as calling scope.launch(Dispatchers.IO){}
 */
@Deprecated(
        "Deprecated because this method cannot be easily tested in our unit tests.",
        ReplaceWith(
                "Inject the IO Dispatcher and provide it to the launch(dispatcherIO) method: " +
                        "@Named(CoreModule.DISPATCHER_IO)\n" +
                        "        private val dispatcherIO: CoroutineDispatcher"
        )
)
@SuppressWarnings("kotlin:S6311")
fun CoroutineScope.launchIO(
        block: suspend CoroutineScope.() -> Unit
) = launch(Dispatchers.IO) { block() }

/**
 * Observe events emitted by the event channel. The same instance of ReceivedChannel
 * is returned each time for the observation.
 *
 * This way of observing does not close the ReceiveChannel emitted when the scope is cancelled.
 * This is important to handle the lifecycle of the UI correctly and allow the channel to remain
 * open
 *
 * @param scope: LifecycleCoroutineScope - Scope to be collecting items on. Will collect when in
 * resumed state.
 */
inline fun <E : Any> MarriottBaseViewModel<*, E>.observeEvents(
        scope: LifecycleCoroutineScope,
        crossinline eventFunction: (E) -> Unit
) {
    scope.launchWhenResumed {
        events.collect {
            eventFunction(it)
        }
    }
}

/**
 * Observe events emitted by the event channel. The same instance of ReceivedChannel
 * is returned each time for the observation.
 *
 * This way of observing does not close the ReceiveChannel emitted when the scope is cancelled.
 * This is important to handle the lifecycle of the UI correctly and allow the channel to remain
 * open
 *
 * @param scope: CoroutineScope - Scope to be collecting items on.
 */
inline fun <E : Any> MarriottBaseViewModel<*, E>.observeEvents(
        scope: CoroutineScope,
        crossinline eventFunction: (E) -> Unit
) {
    scope.launch {
        events.collect {
            eventFunction(it)
        }
    }
}

/**
 * Observe events emitted by the event channel. The same instance of ReceivedChannel
 * is returned each time for the observation.
 *
 * This way of observing closes the job and reopens a new one every time the lifecycle enters/exits
 * the defined lifecycle below.
 *
 * @param lifeCycle: ViewLifecycle
 */
inline fun <E : Any> MarriottBaseViewModel<*, E>.observeEvents(
        lifeCycle: Lifecycle,
        crossinline eventFunction: (E) -> Unit
) {
    lifeCycle.coroutineScope.launch {
        lifeCycle.repeatOnLifecycle(androidx.lifecycle.Lifecycle.State.STARTED) {
            events.collect {
                eventFunction(it)
            }
        }
    }
}
