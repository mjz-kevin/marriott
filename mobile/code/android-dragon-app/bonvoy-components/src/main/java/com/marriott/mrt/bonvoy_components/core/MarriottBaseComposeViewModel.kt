package com.marriott.mrt.bonvoy_components.core

import androidx.annotation.RestrictTo
import androidx.compose.runtime.Composable
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.coroutineScope
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.marriott.mrt.core.analytics.BaseAnalyticsContract
import com.marriott.mrt.core.vm.MarriottBaseViewModelV2
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * ViewModel that extends our MarriottBaseViewModel in core. It provides handling for Intents
 * since Composables will need to interact with the VM through the use of Intents and not direct
 * access like the legacy UI framework.
 */
abstract class MarriottBaseComposeViewModel<VS : Any, E : Any, I : Any>(
    baseAnalytics: BaseAnalyticsContract? = null
) : MarriottBaseViewModelV2<StateFlow<VS>, VS, E>(baseAnalytics) {
    /**
     * StateFlow to hold the current View State for Compose
     */
    private val _composeState by lazy {
        MutableStateFlow(buildInitialState())
    }

    /**
     * Should be observed by the UI to receive the view state.
     */
    override val viewState: StateFlow<VS>
        get() = _composeState.asStateFlow()

    /**
     * Can be called by the implementing ViewModel to get the current view state.
     */
    override val currentState: VS
        get() = _composeState.value

    /**
     * All Compose interactions with the VM will be provided through this function via
     * sealed classes that work similarly to our Events. Intents are user interactions such as
     * button clicks, typing, etc. The VM will then use these to call the appropriate functions.
     *
     * @param intent - Intent to be handled by the VM
     */
    abstract fun processIntent(intent: I)

    /**
     * Main Thread Updates only
     * The implementing ViewModel can call this to update the StateFlow with the provided State Object
     */
    override fun updateState(updated: VS) {
        _composeState.value = updated
    }

    /**
     * Main Thread Updates only
     *
     * The implementing ViewModel can call this to update the StateFlow with the value output by the
     * provided function. A common use for this would be to copy the existing state object and
     * modify only certain fields in the new object.
     */
    override fun updateState(updateFunction: VS.() -> VS) {
        _composeState.value = updateFunction(_composeState.value)
    }

    /**
     * For updating the state on the background thread.
     *
     * The implementing ViewModel can call this to update the StateFlow with the provided State Object.
     */
    @RestrictTo(RestrictTo.Scope.TESTS)
    override fun postState(updated: VS) {
        // Not yet implemented
    }

    /**
     * For updating the state on the background thread.
     *
     * The implementing ViewModel can call this to update the StateFlow with the value output by the
     * provided function. A common use for this would be to copy the existing state object and
     * modify only certain fields in the new object.
     */
    @RestrictTo(RestrictTo.Scope.TESTS)
    override suspend fun postState(updateFunction: VS.() -> VS) {
        // Not yet implemented
    }

    /**
     * Function to be called from a Composable to get the current View State as a
     * Compose State object.
     */
    @Composable
    fun getCurrentComposeState(): VS = viewState.collectAsStateWithLifecycle().value

    /**
     * Function to observe Events from the ViewModel. This should be called from
     * the Fragment or Activity that is hosting the Composable.
     */
    fun observeEvents(
        scope: LifecycleOwner,
        eventFunction: (E) -> Unit
    ) {
        scope.lifecycleScope.launch {
            scope.repeatOnLifecycle(Lifecycle.State.RESUMED) {
                events.collect {
                    eventFunction(it)
                }
            }
        }
    }

    /**
     * Function to observe Events from the ViewModel. This should be called from
     * the Fragment or Activity that is hosting the Composable.
     */
    @Deprecated("use observeEvents(scope: LifecycleOwner, ...)")
    fun observeEvents(
        lifeCycle: Lifecycle,
        eventFunction: (E) -> Unit
    ) {
        lifeCycle.coroutineScope.launch {
            lifeCycle.repeatOnLifecycle(Lifecycle.State.RESUMED) {
                events.collect {
                    eventFunction(it)
                }
            }
        }
    }

    /**
     * Tracks DEM Tile Impressions
     */
    override fun trackDEMTileImpressions(viewLifecycleOwner: LifecycleOwner) {
        viewLifecycleOwner.lifecycleScope.launch {
            viewState.collect {
                baseAnalytics?.trackDEMTileImpressions()
            }
        }
    }
}
