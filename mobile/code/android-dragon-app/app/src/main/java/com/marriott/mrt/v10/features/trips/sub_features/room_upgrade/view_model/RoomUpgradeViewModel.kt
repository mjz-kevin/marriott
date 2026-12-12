package com.marriott.mrt.v10.features.trips.sub_features.room_upgrade.view_model

import androidx.lifecycle.viewModelScope
import com.marriott.components.generic_adapter.GenericItem
import com.marriott.mrt.R
import com.marriott.mrt.core.extensions.getOrDefault
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.core.vm.MarriottBaseViewModel
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter.CrashReporterConstants.RoomUpgradeScreen
import com.marriott.mrt.v10.core.persistence.models.room_product.ProductRateDetailsModel
import com.marriott.mrt.v10.core.persistence.models.trips.TripStatus
import com.marriott.mrt.v10.core.persistence.models.trips.getTripById
import com.marriott.mrt.v10.core.persistence.models.upsell.RoomUpgradeModel
import com.marriott.mrt.v10.core.persistence.models.upsell.RoomUpgradeOptionsModel
import com.marriott.mrt.v10.core.persistence.models.upsell.getEmbracePropertiesMap
import com.marriott.mrt.v10.core.persistence.models.upsell.getRoomProductModel
import com.marriott.mrt.v10.core.repositories.MRTModelState
import com.marriott.mrt.v10.core.repositories.booking.BookingRepository
import com.marriott.mrt.v10.core.repositories.cachePolicyFiveMinutes
import com.marriott.mrt.v10.core.repositories.products.ProductsRepository
import com.marriott.mrt.v10.core.repositories.products.observeProducts
import com.marriott.mrt.v10.core.repositories.properties.PropertyRepository
import com.marriott.mrt.v10.core.repositories.properties.observeProperty
import com.marriott.mrt.v10.core.repositories.trips.TripsRepository
import com.marriott.mrt.v10.core.repositories.trips.observeTripDetails
import com.marriott.mrt.v10.core.repositories.trips.observeTrips
import com.marriott.mrt.v10.core.repositories.upsell.RoomUpgradeRepository
import com.marriott.mrt.v10.core.repositories.upsell.observeRoomUpgradeOptions
import com.marriott.mrt.v10.core.util.filterTerminalValues
import com.marriott.mrt.v10.features.booking.sub_features.upsell.room_upgrade.view_model.RoomUpgradeAnalytics
import com.marriott.mrt.v10.features.booking.sub_features.upsell.room_upgrade.view_model.RoomUpgradeAnalyticsModel
import com.marriott.mrt.v10.features.booking.sub_features.upsell.room_upgrade.view_model.adapter_model.RoomUpgradeCardActions
import com.marriott.mrt.v10.features.booking.sub_features.upsell.room_upgrade.view_model.adapter_model.RoomUpgradeCardItem
import com.marriott.mrt.v10.features.common.header_tile.HeaderTileItem
import com.marriott.mrt.v10.features.trips.sub_features.room_upgrade.adapter.RoomUpgradeCurrentItemActions
import com.marriott.mrt.v10.features.trips.sub_features.room_upgrade.adapter.RoomUpgradeCurrentRoomItem
import com.marriott.mrt.v10.model.property.PropertyMediaModel
import com.marriott.mrt.v10.ui.common.recycler_view.adapter_model.SkeletonLoaderItem
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class RoomUpgradeViewModel @Inject constructor(
        private val tripsRepo: TripsRepository,
        private val propertyRepo: PropertyRepository,
        private val roomUpgradeRepo: RoomUpgradeRepository,
        private val contentResolver: MRTContentResolver,
        private val roomUpgradeAnalytics: RoomUpgradeAnalytics,
        private val bookingRepository: BookingRepository,
        private val productsRepository: ProductsRepository
) : MarriottBaseViewModel<RoomUpgradeState, RoomUpgradeEvents>(),
    RoomUpgradeCurrentItemActions,
    RoomUpgradeCardActions {

    companion object {
        private const val ROOM_UPGRADE_OPTIONS_SECTION_MATCHER = 2
        private const val UPGRADE_OPTIONS_SKELETON_ITEM_COUNT = 3
        private const val PAGE_NAME = "Active Stay|Room Upgrade"
    }

    private var tripId: String? = null
    private var propertyPhotos: PropertyMediaModel? = null
    private var propertyCode: String? = null
    private var startDate: String? = null
    private var endDate: String? = null
    private var defaultPropertyImage: String? = null
    private var currentRoomItem: RoomUpgradeCurrentRoomItem? = null
    private var roomUpgradeListItems: List<RoomUpgradeCardItem>? = null
    private var roomUpgradeModelState: MRTModelState<RoomUpgradeOptionsModel>? = null
    private val loaderItems by lazy {
        val loaderItems = mutableListOf<SkeletonLoaderItem>()
        repeat(UPGRADE_OPTIONS_SKELETON_ITEM_COUNT) {
            loaderItems += SkeletonLoaderItem(
                    screenLayoutId = R.layout.trips_room_upgrade_card_skeleton_view_10
            )
        }
        loaderItems
    }

    override fun buildInitialState() = RoomUpgradeState(
            roomUpgradeList = loaderItems
    )

    override fun onRoomUpgradeButtonClicked(model: RoomUpgradeModel, cardPosition: Int) {
        viewModelScope.launch {
            CrashReporter.startTransaction(
                    tag = CrashReporter.CrashReporterConstants.RoomUpgrade.TRANSACTION_MODIFY
            )
            productsRepository.getProductRateDetails(model.productId)
                    .observeProducts().filterTerminalValues().first().successValue()?.let {
                        // only proceed with Room Upgrade flow IF we successfully got product details
                        initiateRoomUpgradeModifyFlow(model, it, cardPosition)
                    } ?: run {
                sendEvent(
                        RoomUpgradeEvents.DisplayError(
                                contentResolver.getString(R.string.API_ERROR_API_IS_DOWN_MESSAGE)
                        )
                )
                CrashReporter.failTransaction(
                        tag = CrashReporter.CrashReporterConstants.RoomUpgrade.TRANSACTION_MODIFY,
                        reason = "Failed to fetch Product Details",
                        properties = model.getEmbracePropertiesMap(
                                tripId.orEmpty()
                        )
                )
            }
        }
    }

    override fun onRoomDetailsClicked() =
            sendEvent(RoomUpgradeEvents.NavigateToRoomDetails(tripId = tripId.orEmpty()))

    override fun onRoomUpgradeImageClicked(
            roomType: String,
            imageURL: String,
            propertyCode: String,
            propertyName: String
    ) = sendEvent(
            RoomUpgradeEvents.NavigateToPhotoFragment(
                    roomType = roomType,
                    imageUrl = imageURL,
                    propertyCode = propertyCode,
                    propertyName = propertyName
            )
    )

    override fun onRoomUpgradeDetailsClicked(propertyCode: String, roomType: String) =
            sendEvent(
                    RoomUpgradeEvents.NavigateToRoomDetails(
                            propertyCode = propertyCode,
                            roomType = roomType
                    )
            )

    /**
     * Back pressed selected from UI
     */
    fun onBackPressed() = sendEvent(RoomUpgradeEvents.BackPressed)

    /**
     * Called from the Fragment once args are received from Fragment.
     */
    fun setTripInfo(tripId: String, propertyCode: String) {
        if (this.tripId == tripId) return
        CrashReporter.startTransaction(RoomUpgradeScreen.TRANSACTION)
        this.tripId = tripId
        this.propertyCode = propertyCode
        loadRoomUpgradeInfo()
    }

    fun onRefresh() = roomUpgradeModelState?.forceUpdate()

    /**
     * Retrieves Room Upgrade data for the trip
     */
    suspend fun loadRoomUpgradeOptions() {
        CrashReporter.startTransactionTimerProperty(
                RoomUpgradeScreen.TRANSACTION,
                RoomUpgradeScreen.PROPERTY_TIMER_LOAD_ROOM_UPGRADE_DATA
        )

        // fetch available room upgrades - null: error, 0: none available
        roomUpgradeModelState = roomUpgradeRepo.getRoomUpgradeOptionsForTrip(
                tripId.orEmpty(),
                true
        )
        roomUpgradeModelState?.observeRoomUpgradeOptions(
                roomUpgradeCachePolicy = cachePolicyFiveMinutes //using 5 minutes here so that we pull latest available upgrades.
        )?.filterTerminalValues(false)?.collect { ls ->
            if (ls.isSuccess) {
                val roomUpgradeModels: List<RoomUpgradeModel>? =
                        ls.value()?.roomUpgradeOptions
                roomUpgradeListItems = roomUpgradeModels.orEmpty()
                        .mapIndexed { index, model ->
                            model.toCardView(index)
                        }

                roomUpgradeListItems?.first()?.let {
                    roomUpgradeAnalytics.trackInitialRoomUpgradeImpression(
                            propertyCode = propertyCode.getOrDefault(),
                            upsellCardAnalyticsInfo = "Card 1|${it.description}",
                            pageName = PAGE_NAME
                    )
                }
            } else {
                sendEvent(
                        RoomUpgradeEvents.DisplayError(
                                contentResolver.getString(
                                        R.string.API_ERROR_API_IS_DOWN_MESSAGE
                                )
                        )
                )
                CrashReporter.failTransaction(
                        tag = RoomUpgradeScreen.TRANSACTION,
                        reason = ls.getApiError()?.message.orEmpty()
                )
            }
            CrashReporter.endTransactionTimerProperty(
                    RoomUpgradeScreen.TRANSACTION,
                    RoomUpgradeScreen.PROPERTY_TIMER_LOAD_ROOM_UPGRADE_DATA
            )
            updateState {
                copy(
                        isRefreshLoaderVisible = false,
                )
            }
            buildListItems()
        }
    }

    private fun loadRoomUpgradeInfo() {
        sendEvent(RoomUpgradeEvents.LoadRoomUpgradeOptions)
        loadCurrentTripInfo()
    }

    private fun buildListItems() {
        val currentRoom = currentRoomItem ?: return
        val upgradeItems = roomUpgradeListItems ?: return
        CrashReporter.startTransactionTimerProperty(
                transactionTag = RoomUpgradeScreen.TRANSACTION,
                timePropertyKey = RoomUpgradeScreen.PROPERTY_TIMER_BUILD_ITEMS
        )
        //Current Room
        val itemList = mutableListOf<GenericItem>(currentRoom)

        //Your Upgrade Options Header
        itemList += HeaderTileItem(
                titleRes = R.string.SNA_REQUEST_OPTIONS_HEADER,
                sectionMatcher = ROOM_UPGRADE_OPTIONS_SECTION_MATCHER,
                sectionDividerLayoutRes = R.layout.platform_item_divider_section_header_10,
                action = null,
        )

        itemList += upgradeItems

        updateState {
            copy(
                    roomUpgradeList = itemList,
            )
        }
        CrashReporter.endTransactionTimerProperty(
                transactionTag = RoomUpgradeScreen.TRANSACTION,
                timePropertyKey = RoomUpgradeScreen.PROPERTY_TIMER_BUILD_ITEMS
        )
        CrashReporter.endTransaction(RoomUpgradeScreen.TRANSACTION)
    }

    /**
     * Loads Property Info and property Photos
     */
    private suspend fun loadPropertyInfo() = coroutineScope {
        val propertyCode = propertyCode ?: return@coroutineScope
        CrashReporter.startTransactionTimerProperty(
                RoomUpgradeScreen.TRANSACTION,
                RoomUpgradeScreen.PROPERTY_TIMER_LOAD_PROPERTY_DATA
        )

        val propertyPrimaryImageUrlDeferred = async {
            propertyRepo.getPropertyInformation(propertyCode)
                    .observeProperty()
                    .filterTerminalValues()
                    .first().value(false)?.getPrimaryImage()?.imageUrl
        }

        val propertyMediaDeferred = async {
            propertyRepo.getMedia(propertyCode)
                    .observeProperty().filterTerminalValues()
                    .first().value(false)
        }

        defaultPropertyImage = propertyPrimaryImageUrlDeferred.await()
        propertyPhotos = propertyMediaDeferred.await()
        CrashReporter.endTransactionTimerProperty(
                RoomUpgradeScreen.TRANSACTION,
                RoomUpgradeScreen.PROPERTY_TIMER_LOAD_PROPERTY_DATA
        )
    }

    /**
     * Loads current Trip Info
     */
    private fun loadCurrentTripInfo() = viewModelScope.launch {
        val propertyInfoDeferred = async {
            loadPropertyInfo()
        }
        CrashReporter.startTransactionTimerProperty(
                RoomUpgradeScreen.TRANSACTION,
                RoomUpgradeScreen.PROPERTY_TIMER_LOAD_CURRENT_ROOM_DATA
        )
        val tripDetailsDeferred = async {
            tripsRepo.getTripDetails(
                    tripId.orEmpty()
            ).observeTripDetails().filterTerminalValues().first().value(false)
        }

        val tripsDeferred = async {
            tripsRepo.getTrips(status = TripStatus.ACTIVE).observeTrips()
                .filterTerminalValues().first().value(
                    filterExpired = false
                )?.getTripById(tripId.orEmpty())
        }

        startDate = tripsDeferred.await()?.startDate
        endDate = tripsDeferred.await()?.endDate

        tripDetailsDeferred.await()?.let { tripDetails ->
            val details = tripDetails.roomDetails.getRoomNameAndDescription()
            propertyInfoDeferred.await()
            currentRoomItem = RoomUpgradeCurrentRoomItem(
                    roomImage = findRoomImage(tripDetails.roomDetails.roomType),
                    roomName = details,
                    action = this@RoomUpgradeViewModel
            )
            CrashReporter.endTransactionTimerProperty(
                    RoomUpgradeScreen.TRANSACTION,
                    RoomUpgradeScreen.PROPERTY_TIMER_LOAD_CURRENT_ROOM_DATA
            )
            buildListItems()
        }
    }

    /**
     * Retrieves RoomImage for the given room type
     */
    private fun findRoomImage(roomType: String) = propertyPhotos?.findImageByRoomType(roomType)
            ?.imageUrl ?: defaultPropertyImage.orEmpty()

    /**
     * Populates RoomUpgrade Card Item for Room Upgrade Option
     */
    private fun RoomUpgradeModel.toCardView(index: Int) = RoomUpgradeCardItem(
            model = this,
            contentResolver = contentResolver,
            actions = this@RoomUpgradeViewModel,
            cardPosition = index,
            analytics = roomUpgradeAnalytics,
            applyHorizontalMargin = true,
            trackingPageName = PAGE_NAME
    )

    /**
     * Creates Booking Model, populate the required data for RoomUpgrade and navigates to ReviewReservation screen.
     */
    private fun initiateRoomUpgradeModifyFlow(
            roomUpgrade: RoomUpgradeModel,
            productRateDetails: ProductRateDetailsModel,
            cardPosition: Int
    ) = viewModelScope.launch {
        val loadingState = bookingRepository.createDeepLinkBookingModelFromTrip(
                confirmationNumber = tripId.orEmpty()
        ).filterTerminalValues().first()

        if (loadingState.isSuccess) {
            val roomModel = roomUpgrade.getRoomProductModel(
                productRateDetails.rateSegments,
                startDate.getOrDefault(),
                endDate.getOrDefault()
            )
            bookingRepository.updateBooking {
                copy(
                        reservation = this.reservation.copy(
                                confirmation = this.reservation.confirmation?.copy(
                                        roomUpgradeAnalyticsModel = RoomUpgradeAnalyticsModel(
                                                roomUpgradeCardPosition = cardPosition,
                                                roomUpgradeCardAnalyticsInfo = "Card $cardPosition|${roomUpgrade.description}",
                                                isFromTrips = true
                                        )
                                )
                        ),
                        roomRate = this.roomRate.copy(
                                selectedRate = roomModel,
                                productId = roomUpgrade.productId
                        )
                )
            }
            bookingRepository.saveToDisk(bookingRepository.booking().first())
            stopUpgradeItemProgress(cardPosition - 1)
            sendEvent(RoomUpgradeEvents.NavigateToReviewReservation)
        } else {
            CrashReporter.failTransaction(
                    tag = CrashReporter.CrashReporterConstants.RoomUpgrade.TRANSACTION_MODIFY,
                    reason = "Failed to create BookingModel from existing reservation",
                    properties = roomUpgrade.getEmbracePropertiesMap(
                            tripId.orEmpty()
                    )
            )
            stopUpgradeItemProgress(cardPosition - 1)
            sendEvent(
                    RoomUpgradeEvents.DisplayError(
                            contentResolver.getString(
                                    R.string.API_ERROR_API_IS_DOWN_MESSAGE
                            )
                    )
            )
        }
    }

    /**
     * Stops button progress on RoomUpgrade card
     */
    private fun stopUpgradeItemProgress(cardPosition: Int) {
        roomUpgradeListItems?.getOrNull(cardPosition)?.updateProcessingState(false)
    }
}
