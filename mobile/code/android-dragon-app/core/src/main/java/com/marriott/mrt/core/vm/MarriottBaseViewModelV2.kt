package com.marriott.mrt.core.vm

import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleCoroutineScope
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.ViewModel
import androidx.lifecycle.coroutineScope
import androidx.lifecycle.repeatOnLifecycle
import com.marriott.mrt.core.analytics.BaseAnalyticsContract
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch

/**
 * Base ViewModel that extends [ViewModel] and provides support for state objects
 * that each ViewModel exposes with [androidx.lifecycle.LiveData] or [kotlinx.coroutines.flow.StateFlow].
 * All data should be mapped to this state object and updated using the provided updateState() method.
 * A data class can be used to easily define the state object.
 */
abstract class MarriottBaseViewModelV2<VST, VS : Any, E : Any>(
    val baseAnalytics: BaseAnalyticsContract? = null,
) :
    ViewModel() {

    /**
     * Event Channel for sending one time events to the View
     */
    private val eventsChannel = Channel<E>(Channel.UNLIMITED)

    /**
     * Flow of Events that the View can observe and react to.
     */
    val events: Flow<E>
        get() = eventsChannel.receiveAsFlow()

    /**
     * Should be observed by the UI to receive the view state.
     */
    open val viewState: VST? = null

    /**
     * Can be called by the implementing ViewModel to get the current view state.
     */
    open val currentState: VS? = null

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
    abstract fun updateState(updated: VS)

    /**
     * For updating the state on the background thread.
     *
     * The implementing ViewModel can call this to update the LiveData with the provided State Object.
     */
    abstract fun postState(updated: VS)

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
    abstract fun updateState(updateFunction: VS.() -> VS)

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
    abstract suspend fun postState(updateFunction: VS.() -> VS)

    /**
     * Function to track DEM Tile Impressions
     */
    abstract fun trackDEMTileImpressions(viewLifecycleOwner: LifecycleOwner)
}

/**
 * Observe events emitted by the event channel for [MarriottBaseViewModelV2].
 * The same instance of ReceivedChannel is returned each time for the observation.
 *
 * This way of observing does not close the ReceiveChannel emitted when the scope is cancelled.
 * This is important to handle the lifecycle of the UI correctly and allow the channel to remain open.
 *
 * @param scope: LifecycleCoroutineScope - Scope to be collecting items on. Will collect when in
 * resumed state.
 */
inline fun <VST, VS : Any, E : Any> MarriottBaseViewModelV2<VST, VS, E>.observeEvents(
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
 * Observe events emitted by the event channel for [MarriottBaseViewModelV2].
 * The same instance of ReceivedChannel is returned each time for the observation.
 *
 * This way of observing does not close the ReceiveChannel emitted when the scope is cancelled.
 * This is important to handle the lifecycle of the UI correctly and allow the channel to remain open.
 *
 * @param scope: CoroutineScope - Scope to be collecting items on.
 */
inline fun <VST, VS : Any, E : Any> MarriottBaseViewModelV2<VST, VS, E>.observeEvents(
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
 * Observe events emitted by the event channel for [MarriottBaseViewModelV2].
 * The same instance of ReceivedChannel is returned each time for the observation.
 *
 * This way of observing closes the job and reopens a new one every time the lifecycle enters/exits
 * the defined lifecycle below.
 *
 * @param lifeCycle: ViewLifecycle
 */
inline fun <VST, VS : Any, E : Any> MarriottBaseViewModelV2<VST, VS, E>.observeEvents(
    lifeCycle: Lifecycle,
    crossinline eventFunction: (E) -> Unit
) {
    lifeCycle.coroutineScope.launch {
        lifeCycle.repeatOnLifecycle(Lifecycle.State.STARTED) {
            events.collect {
                eventFunction(it)
            }
        }
    }
}
