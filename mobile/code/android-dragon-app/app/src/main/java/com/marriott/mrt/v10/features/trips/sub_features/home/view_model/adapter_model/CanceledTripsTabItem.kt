package com.marriott.mrt.v10.features.trips.sub_features.home.view_model.adapter_model

import androidx.databinding.ViewDataBinding
import androidx.lifecycle.lifecycleScope
import com.marriott.components.generic_adapter.GenericDividerItemDecoration
import com.marriott.components.generic_adapter.GenericItem
import com.marriott.components.generic_adapter.GenericItemViewHolder
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_api.network.LoadingState
import com.marriott.mrt.core.logging.TLogger
import com.marriott.mrt.databinding.TripsItemTripsTab10Binding
import com.marriott.mrt.v10.core.persistence.models.trips.TripStatus
import com.marriott.mrt.v10.core.persistence.models.trips.TripsModel
import com.marriott.mrt.v10.core.repositories.MRTCustomerModelState
import com.marriott.mrt.v10.core.repositories.trips.observeTrips
import com.marriott.mrt.v10.core.util.filterTerminalValues
import com.marriott.mrt.v10.features.trips.sub_features.home.view_model.TripsTabEvents
import com.marriott.mrt.v10.features.trips.sub_features.home.view_model.TripsViewModel
import com.marriott.mrt.v10.features.trips.sub_features.home.view_model.providers.TripDependencyProvider
import com.marriott.mrt.v10.ui.common.recycler_view.adapter_model.SkeletonLoaderItem
import kotlinx.coroutines.flow.collectLatest

/**
 * Canceled Trips Tab will list all canceled Trips for a signed in user in
 * chronological order.
 */
data class CanceledTripsTabItem(
        private val dependencies: TripDependencyProvider,
) : TripsTabItem(), CanceledTripItemActions, TripDependencyProvider by dependencies {

    private val tag: String by lazy { this.javaClass.name }

    private var canceledTripsModelState: MRTCustomerModelState<TripsModel>? = null
    private var canceledTripsModel: TripsModel? = null

    private val canceledTripEmptyTileItem = listOf(
            EmptyTripsItem(
                    tripsTabPosition = TripsViewModel.CANCELED_TAB_POSITION,
                    mainTextResourceId = R.string.NO_CANCELED_TRIPS_LABEL,
                    actions = this@CanceledTripsTabItem
            )
    )

    override fun onItemCreated() {
        super.onItemCreated()
        lifecycleScope.launchWhenResumed {
            loadCanceledTrips()
        }
    }

    override fun refresh() {
        canceledTripsModelState?.forceUpdate()
    }

    override fun buildInitialState(): TripsTabState = TripsTabState(
            tripsList = List(tripsTabSkeletonCount) {
                SkeletonLoaderItem(
                        screenLayoutId = R.layout.trips_item_trips_canceled_skeleton_view_item_10
                )
            }
    )

    override fun bindVariables(binding: ViewDataBinding, holder: GenericItemViewHolder) {
        super.bindVariables(binding, holder)
        (binding as? TripsItemTripsTab10Binding)?.tripsTabItemRecyclerView?.addItemDecoration(
                GenericDividerItemDecoration(
                        context = binding.root.context,
                        dividerResId = R.drawable.divider_horizontal_thin_10,
                        margin = R.dimen.space_xlarge,
                        skipAfterLastItem = true,
                )
        )
    }

    override fun onMissingTripLinkClicked(tripsTabPosition: Int) {} //Not Available in Missing Trips

    override fun onBookAgainClicked(propertyCode: String) {
        sendEvent(TripsTabEvents.OnBookAgainClicked(propertyCode))
    }

    /**
     * Loads data needed to build canceled trips tab then updates UI.
     *
     * When user has canceled trips, there is a second call to load property info.
     */
    private suspend fun loadCanceledTrips() {
        canceledTripsModelState = tripsRepository.getTrips(TripStatus.CANCELLED)
        canceledTripsModelState?.observeTrips()?.filterTerminalValues()
                ?.collectLatest { canceledTrips ->
                    if (canceledTrips is LoadingState.Success) {
                        TLogger.d(tag, "Successfully loaded canceled trips...")
                        canceledTripsModel = canceledTrips.value
                        buildCanceledTripsTab()
                    } else {
                        TLogger.d(
                                tag,
                                "Error loading canceled trips: ${canceledTrips.getApiError()?.message}"
                        )
                        sendEvent(
                                TripsTabEvents.OnErrorEncountered(
                                        contentResolver.getString(R.string.API_ERROR_API_IS_DOWN_MESSAGE)
                                )
                        )
                    }
                }
    }

    /**
     * Builds canceled trips tab items and updates UI.
     */
    private fun buildCanceledTripsTab() {
        // Build out canceled trips tab items
        val canceledTripsItems: List<GenericItem> =
                canceledTripsModel?.trips?.map { trip ->
                    // Create a canceled trips card item
                    LazyCanceledTripItem(
                        confirmationNumber = trip.confirmationNumber,
                        cancellationNumber = trip.cancellationNumber.orEmpty(),
                        startDate = trip.startDate,
                        endDate = trip.endDate,
                        propertyCode = trip.propertyCode,
                        dependencies = this@CanceledTripsTabItem,
                        actions = this@CanceledTripsTabItem
                    )
                }.orEmpty().ifEmpty {
                    canceledTripEmptyTileItem
                }

        sendEvent(TripsTabEvents.OnUpdateComplete)
        updateState {
            copy(tripsList = canceledTripsItems)
        }
    }

}
