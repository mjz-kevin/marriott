package com.marriott.mrt.v10.features.trips.sub_features.home.view_model.adapter_model

import com.marriott.components.generic_adapter.GenericItem
import com.marriott.mrt.R
import com.marriott.mrt.v10.core.android_components.MarriottStateGenericItem
import com.marriott.mrt.v10.features.trips.sub_features.home.view_model.TripsTabEvents
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.receiveAsFlow

abstract class TripsTabItem : MarriottStateGenericItem<TripsTabState>(), EmptyTripsItemActions {

    private val tabItemEventsChannel = Channel<TripsTabEvents>(Channel.UNLIMITED)
    protected val tripsTabSkeletonCount: Int = 2

    /**
     * Flow for observing the trip tab events
     */
    val tripsTabEvents: Flow<TripsTabEvents>
        get() = tabItemEventsChannel.receiveAsFlow()

    override fun getLayoutId(): Int = R.layout.trips_item_trips_tab_10

    override fun onBookTripClicked() {
        sendEvent(TripsTabEvents.OnBookTripClicked)
    }

    protected fun sendEvent(event: TripsTabEvents) = tabItemEventsChannel.trySend(event)

    abstract fun refresh()

}

data class TripsTabState(
        val tripsList: List<GenericItem> = listOf()
)
