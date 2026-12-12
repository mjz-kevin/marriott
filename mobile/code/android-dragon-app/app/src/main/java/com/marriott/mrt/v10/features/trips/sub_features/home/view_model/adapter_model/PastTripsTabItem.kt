package com.marriott.mrt.v10.features.trips.sub_features.home.view_model.adapter_model

import androidx.databinding.ViewDataBinding
import androidx.lifecycle.lifecycleScope
import com.marriott.components.generic_adapter.GenericItem
import com.marriott.components.generic_adapter.GenericSectionDecorator
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_api.network.LoadingState
import com.marriott.mrt.core.logging.TLogger
import com.marriott.mrt.databinding.TripsItemTripsTab10Binding
import com.marriott.mrt.v10.core.persistence.models.feature_flag.FeatureFlagEntry
import com.marriott.mrt.v10.core.persistence.models.user.AccountActivityDetails
import com.marriott.mrt.v10.core.persistence.models.user.UserAccountActivityModel
import com.marriott.mrt.v10.core.repositories.MRTCustomerModelState
import com.marriott.mrt.v10.core.repositories.observe
import com.marriott.mrt.v10.core.repositories.user.observeUser
import com.marriott.mrt.v10.core.util.DeviceUtils.px
import com.marriott.mrt.v10.core.util.filterTerminalValues
import com.marriott.mrt.v10.features.trips.common.adapter_model.InfoMessageTileAction
import com.marriott.mrt.v10.features.trips.common.adapter_model.InfoMessageTileItem
import com.marriott.mrt.v10.features.trips.common.util.TripsContentProvider
import com.marriott.mrt.v10.features.trips.sub_features.home.view_model.PastTripsTabEvents
import com.marriott.mrt.v10.features.trips.sub_features.home.view_model.TripsTabEvents
import com.marriott.mrt.v10.features.trips.sub_features.home.view_model.TripsViewModel
import com.marriott.mrt.v10.features.trips.sub_features.home.view_model.providers.PastTripTabDependencyProvider
import com.marriott.mrt.v10.features.trips.sub_features.home.view_model.providers.TripDependencyProvider
import com.marriott.mrt.v10.features.wishlist.common.WishListActionResult
import com.marriott.mrt.v10.features.wishlist.common.WishListInfoActions
import com.marriott.mrt.v10.ui.common.recycler_view.adapter_model.SkeletonLoaderItem
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

/**
 * Past Trips Tab will list all completed Trips for a signed in user in
 *  chronological order.
 *  Note -- Only points earning stay will be listed here.
 */
data class PastTripsTabItem(
        override val tripsContentProvider: TripsContentProvider,
        private val dependencies: PastTripTabDependencyProvider,
        private val wishlistDependency: WishListInfoActions
) : TripsTabItem(),
        TripDependencyProvider,
    InfoMessageTileAction,
        PastTripItemActionCallBack,
        PastTripTabDependencyProvider by dependencies {

    companion object {
        private const val INFO_MSG_EMPTY_TRIP_MARGIN = 4
    }

    private val tag: String by lazy { this.javaClass.name }
    private var accountActivityModelState: MRTCustomerModelState<UserAccountActivityModel>? = null
    private val missingPastStayTileItem = InfoMessageTileItem(
            titleRes = R.string.TRIPS_MISSING_A_PAST_STAY,
            actions = this@PastTripsTabItem
    )
    private val pastTripEmptyTileItems = listOf(
            missingPastStayTileItem,
            EmptyTripsItem(
                    tripsTabPosition = TripsViewModel.PAST_TAB_POSITION,
                    mainTextResourceId = R.string.NO_PAST_TRIPS_LABEL,
                    guidelineMargin = INFO_MSG_EMPTY_TRIP_MARGIN.px(),
                    actions = this@PastTripsTabItem
            )
    )
    private var isWishlistEnabled = FeatureFlagEntry.MRT_WISHLIST_FEATURE.defaultValueAsBoolean

    override fun onItemCreated() {
        super.onItemCreated()
        lifecycleScope.launchWhenResumed {
            isWishlistEnabled = featureFlagRepository.isFlagEnabled(FeatureFlagEntry.MRT_WISHLIST_FEATURE)
            loadPastTrips()

        }
    }

    override fun onMissingTripLinkClicked(tripsTabPosition: Int) {} //Not Available in Past Trips

    override fun buildInitialState(): TripsTabState = TripsTabState(
            tripsList = List(tripsTabSkeletonCount) {
                SkeletonLoaderItem(
                        screenLayoutId = R.layout.trips_item_trips_landing_skeleton_view_10
                )
            }
    )

    override fun bindVariables(binding: ViewDataBinding) {
        super.bindVariables(binding)
        (binding as? TripsItemTripsTab10Binding)?.run {
            if (tripsTabItemRecyclerView.itemDecorationCount == 0) {
                tripsTabItemRecyclerView.addItemDecoration(GenericSectionDecorator(false))
            }
        }
    }

    override fun refresh() {
        accountActivityModelState?.forceUpdate()
    }

    override fun onPastTripImageClicked(propertyCode: String) {
        sendEvent(PastTripsTabEvents.PropertyClicked(propertyCode))
    }

    override fun onClickInfo() {
        sendEvent(PastTripsTabEvents.OnClickMissingPastStayInfo)
    }

    override fun onHotelBillClicked(
            propertyName: String,
            brandCode: String,
            startDate: String,
            endDate: String,
            propertyCode: String,
            phoneNumber: String
    ) {
        lifecycleScope.launch {
            val rewards = dependencies.userRepository.rewards.observeUser()
                    .filterTerminalValues().first().value()
            rewards?.rewardsNumber?.let { user ->
                val folioLoadingState = folioRepository.getFolio(
                        user,
                        startDate,
                        endDate,
                        propertyCode
                )

                val event = folioLoadingState.value()?.first()?.let {
                    if (it.tripsItemBasicInformation.isNotEmpty()) {
                        PastTripsTabEvents.HotelBillClicked(
                                startDate = startDate,
                                endDate = endDate,
                                propertyCode = propertyCode
                        )
                    } else {
                        null
                    }
                } ?: PastTripsTabEvents.HotelBillUnavailable(
                        propertyName = propertyName,
                        phoneNumber = phoneNumber,
                        brandCode = brandCode,
                        endDate = endDate
                )
                sendEvent(event)
            }
        }
    }

    override fun onHeartIconClicked(propertyCode: String) {
        lifecycleScope.launch {
            wishlistAnalytics.propertyHeartClicked()
            wishlistDependency.addPropertyToWishlist(propertyCode).let {
                when (it) {
                    is WishListActionResult.LaunchBottomSheet -> sendEvent(
                            PastTripsTabEvents.NavigateToCreateWishList(propertyCode)
                    )

                    is WishListActionResult.Complete -> sendEvent(
                            PastTripsTabEvents.DisplayConfirmationMessage(it.message, propertyCode)
                    )
                }
            }

            return@launch
        }
    }

    /**
     * Loads data needed to build past trips tab then updates UI.
     */
    private suspend fun loadPastTrips() {
        accountActivityModelState = dependencies.userRepository.accountActivity
        accountActivityModelState?.observe()?.filterTerminalValues()
                ?.collectLatest { userAccountActivity ->
                    if (userAccountActivity is LoadingState.Success) {
                        TLogger.d(tag, "Successfully loaded user account activity...")
                        buildPastTripsTab(userAccountActivity.value()?.pastTripDetails)
                    } else {
                        TLogger.d(
                                tag,
                                "Error loading user account activity: ${userAccountActivity.getApiError()?.message}"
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
     * Builds past trips tab items and updates UI.
     */
    private fun buildPastTripsTab(pastTripDetails: List<AccountActivityDetails>?) {
        val pastTrips = pastTripDetails?.sortedByDescending { it.startDate }
                ?.mapNotNull { pastTrip ->
                    pastTrip.propertyId?.let { propertyCode ->
                        LazyPastTripItem(
                                startDate = pastTrip.startDate,
                                endDate = pastTrip.endDate,
                                pointsEarned = pastTrip.pointsEarned,
                                propertyCode = propertyCode,
                                dependencies = this@PastTripsTabItem,
                                actions = this@PastTripsTabItem,
                                isWishListFFEnabled = isWishlistEnabled,
                                wishlistInfoActions = wishlistDependency
                        )
                    }
                }.orEmpty()

        val pastTripTiles = if (pastTrips.isNotEmpty()) {
            mutableListOf<GenericItem>().apply {
                this += missingPastStayTileItem
                this += pastTrips
            }
        } else {
            pastTripEmptyTileItems
        }

        sendEvent(TripsTabEvents.OnUpdateComplete)
        updateState { copy(tripsList = pastTripTiles) }
    }

}
