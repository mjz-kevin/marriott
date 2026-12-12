package com.marriott.mrt.v10.features.trips.sub_features.guest_experience.view_model.nested_view_model.travel_info

import com.marriott.components.generic_adapter.GenericItem
import com.marriott.mrt.R
import com.marriott.mrt.core.extensions.getOrDefault
import com.marriott.mrt.core.extensions.getOrFalse
import com.marriott.mrt.core.vm.MarriottNestedViewModel
import com.marriott.mrt.core.vm.NestedVMProvider
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter.CrashReporterConstants.GuestExperienceScreen
import com.marriott.mrt.v10.core.persistence.SharedPreferenceConstants
import com.marriott.mrt.v10.core.persistence.models.dem.DEMContent
import com.marriott.mrt.v10.core.persistence.models.dem.DEMModel
import com.marriott.mrt.v10.core.persistence.models.feature_flag.FeatureFlagEntry
import com.marriott.mrt.v10.core.persistence.models.mobile_key.MobileKeyStatus
import com.marriott.mrt.v10.core.persistence.models.nightly_upgrade.NUATripStatus
import com.marriott.mrt.v10.core.persistence.models.nightly_upgrade.NUATripStatusModel
import com.marriott.mrt.v10.core.persistence.models.traveler_content.DestinationType
import com.marriott.mrt.v10.core.persistence.models.traveler_content.TravelerDestinationModel
import com.marriott.mrt.v10.core.persistence.models.trips.Trip
import com.marriott.mrt.v10.core.persistence.models.trips.TripDetailsModel
import com.marriott.mrt.v10.core.persistence.models.user.UserPromotionsModel
import com.marriott.mrt.v10.core.persistence.models.user.UserRewardsModel
import com.marriott.mrt.v10.core.persistence.models.user.daysSinceJoining
import com.marriott.mrt.v10.core.repositories.dem.DEMParameter
import com.marriott.mrt.v10.core.repositories.dem.TargetMbox
import com.marriott.mrt.v10.core.repositories.properties.observeProperty
import com.marriott.mrt.v10.core.repositories.upsell.observeRoomUpgradeOptions
import com.marriott.mrt.v10.core.util.DTTUtils
import com.marriott.mrt.v10.core.util.LocaleUtils
import com.marriott.mrt.v10.core.util.filterTerminalValues
import com.marriott.mrt.v10.features.common.header_tile.HeaderTileItem
import com.marriott.mrt.v10.features.trips.common.CoachMessage
import com.marriott.mrt.v10.features.trips.common.extensions.addTripParams
import com.marriott.mrt.v10.features.trips.common.extensions.isFliggyOrWmpReservation
import com.marriott.mrt.v10.features.trips.common.extensions.isGroupReservation
import com.marriott.mrt.v10.features.trips.common.extensions.isStayCustomizable
import com.marriott.mrt.v10.features.trips.common.util.TripUtils
import com.marriott.mrt.v10.features.trips.sub_features.guest_experience.GuestExperienceUtils
import com.marriott.mrt.v10.features.trips.sub_features.guest_experience.analytics.GuestExperienceAnalytics
import com.marriott.mrt.v10.features.trips.sub_features.guest_experience.view_model.GuestExperienceDependencyProvider
import com.marriott.mrt.v10.features.trips.sub_features.guest_experience.view_model.GuestExperienceEvents
import com.marriott.mrt.v10.features.trips.sub_features.guest_experience.view_model.GuestExperienceEvents.GuestExperienceNavEvents
import com.marriott.mrt.v10.features.trips.sub_features.guest_experience.view_model.nested_view_model.travel_info.adapter_model.GuestExperienceReservationHubActions
import com.marriott.mrt.v10.features.trips.sub_features.guest_experience.view_model.nested_view_model.travel_info.adapter_model.GuestExperienceReservationHubItem
import com.marriott.mrt.v10.features.trips.sub_features.guest_experience.view_model.nested_view_model.travel_info.adapter_model.GuestExperienceTravelerActions
import com.marriott.mrt.v10.features.trips.sub_features.guest_experience.view_model.nested_view_model.travel_info.adapter_model.GuestExperienceTravelerCardItem
import com.marriott.mrt.v10.model.property.PropertyInfoModel
import com.marriott.mrt.v10.model.property.PropertyMediaModel
import com.marriott.mrt.v10.ui.common.recycler_view.adapter_model.base.CarouselBaseTileListItem
import com.marriott.mrt.v10.ui.common.recycler_view.adapter_model.toStandardCardItems
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

/**
 * Nested View Model for the Reservation Hub, Traveler's Content, and Promotions lanes
 * on Guest Experience
 */
class GuestExperienceTravelInfoNestedViewModel(
        val dependencyProvider: GuestExperienceDependencyProvider,
        val actions: GuestExperienceTravelInfoActions
) : MarriottNestedViewModel<GuestExperienceTravelInfoState>(actions),
    GuestExperienceDependencyProvider by dependencyProvider,
    GuestExperienceReservationHubActions,
    GuestExperienceTravelerActions {

    companion object {
        const val GUEST_EXPERIENCE_SECTION_EXCLUSIVE_OFFERS = 4
    }

    val analyticsPageName by lazy { guestExperienceAnalytics.pageName() }

    private var isNewReservationDetailsEnabled: Boolean =
            FeatureFlagEntry.MRT_NEW_RESERVATION_DETAILS.defaultValueAsBoolean
    private var isEditMobileKeyFlagEnabled: Boolean =
            FeatureFlagEntry.EDIT_MOBILE_KEY_OPT_IN.defaultValueAsBoolean
    private var isRoomUpgradeEnabled =
            FeatureFlagEntry.MRT_TRIPS_ROOM_UPGRADE_FEATURE.defaultValueAsBoolean
    private var isCustomizeYourStayEnabled =
            FeatureFlagEntry.MRT_TRIPS_CUSTOMIZE_YOUR_STAY.defaultValueAsBoolean

    private var sharedData = SharedTravelData()
    private var propertyMediaModel: PropertyMediaModel? = null
    private var travelerDestination: TravelerDestinationModel? = null
    private var isRoomUpgradeVisible: Boolean = false
    private var isRoomUpgradeRefreshNeeded: Boolean = false

    init {
        scope.launch {
            CrashReporter.startTrace(
                    GuestExperienceScreen.TravelInfoTrace.CHILD_TRACE_LOAD_SHARED_DATA,
                    GuestExperienceScreen.TRACE_PARENT
            )
            isNewReservationDetailsEnabled = featureFlagRepository.isFlagEnabled(
                    FeatureFlagEntry.MRT_NEW_RESERVATION_DETAILS
            )
            isEditMobileKeyFlagEnabled = featureFlagRepository.isFlagEnabled(
                    FeatureFlagEntry.EDIT_MOBILE_KEY_OPT_IN
            )
            isRoomUpgradeEnabled = featureFlagRepository.isFlagEnabled(
                    FeatureFlagEntry.MRT_TRIPS_ROOM_UPGRADE_FEATURE
            )
            isCustomizeYourStayEnabled = featureFlagRepository.isFlagEnabled(
                    FeatureFlagEntry.MRT_TRIPS_CUSTOMIZE_YOUR_STAY
            )
            observeSharedData()
        }
        observeShownCoachMessages()
    }

    /**
     * This loads the Room Upgrade Options.
     * This method will be called from fragment with viewscope, so that the job to collect
     * can be paused when we navigate away from GE screen in some scenario. This avoids further n/w
     * call triggered in ModelState when the RoomUpgradeModel is deleted on Modifying the reservation.
     */
    suspend fun loadUpgradeOptions() {
        CrashReporter.startTrace(
                GuestExperienceScreen.TravelInfoTrace.CHILD_TRACE_LOAD_ROOM_UPGRADE_DATA,
                GuestExperienceScreen.TRACE_PARENT
        )
        roomUpgradeRepository.getRoomUpgradeOptionsForTrip(
                tripId,
                true
        ).observeRoomUpgradeOptions().filterTerminalValues().collect { ls ->
            ls.value()?.roomUpgradeOptions?.let { upgradeOptions ->
                setRoomUpgradeVisibility(
                        isVisible = upgradeOptions.isNotEmpty()
                )
            }
            CrashReporter.stopTrace(
                    GuestExperienceScreen.TravelInfoTrace.CHILD_TRACE_LOAD_ROOM_UPGRADE_DATA,
                    GuestExperienceScreen.TRACE_PARENT
            )
        }
    }

    override fun buildInitialState() = GuestExperienceTravelInfoState()

    override fun onReservationHubViewDetailsClicked() {
        guestExperienceAnalytics.trackReservationHubLinkClick(
                GuestExperienceAnalytics.RESERVATION_HUB_VIEW_DETAILS
        )
        navigateToReservationDetails()
    }

    override fun onModifyOrCancelReservationLinkClicked() {
        guestExperienceAnalytics.trackReservationHubLinkClick(
                GuestExperienceAnalytics.RESERVATION_HUB_MODIFY_OR_CANCEL_RESERVATION
        )
        navigateToReservationDetails()
    }

    override fun onRequestUpgradeLinkClicked() {
        guestExperienceAnalytics.trackReservationHubLinkClick(
                GuestExperienceAnalytics.RESERVATION_HUB_REQUEST_UPGRADE
        )
        if (sharedData.nuaTripStatus?.status == NUATripStatus.ELIGIBLE) {
            actions.sendEvent(
                    GuestExperienceNavEvents.NavigateToNUARequest(tripId)
            )
        }
    }

    override fun onRoomUpgradeClicked() {
        guestExperienceAnalytics.trackReservationHubLinkClick(
                GuestExperienceAnalytics.RESERVATION_HUB_ROOM_UPGRADE
        )
        actions.sendEvent(
                GuestExperienceNavEvents.NavigateToRoomUpgrade(
                        tripId = tripId,
                        propertyCode = sharedData.propertyInfo?.propertyCode.orEmpty()
                )
        )
    }

    override fun onCustomizeYourStayClicked() {
        guestExperienceAnalytics.trackReservationHubLinkClick(
                GuestExperienceAnalytics.RESERVATION_HUB_CUSTOMIZE_YOUR_STAY
        )
        actions.sendEvent(
                GuestExperienceNavEvents.NavigateToCustomizeYourStay(
                        tripId = tripId,
                        propertyCode = sharedData.propertyInfo?.propertyCode.orEmpty(),
                        brandCode = sharedData.propertyInfo?.brandCode.orEmpty()
                )
        )
    }

    override fun onTravelerCardClicked(webUrl: String) {
        travelerDestination?.let {
            guestExperienceAnalytics.trackTravelersContentClick(
                    location = it.name,
                    isCityDestination = DestinationType.CITY == it.destinationType
            )
        }
        actions.sendEvent(
                GuestExperienceNavEvents.NavigateToWeb(url = webUrl)
        )
    }

    override fun onRequestMobileKeyLinkClicked() {
        guestExperienceAnalytics.trackReservationHubLinkClick(
                GuestExperienceAnalytics.RESERVATION_HUB_REQUEST_MOBILE_KEY
        )
        actions.onRequestMobileKeyClicked()
    }

    override fun onMobileKeyLinkClicked() {
        guestExperienceAnalytics.trackReservationHubLinkClick(
                GuestExperienceAnalytics.RESERVATION_HUB_MOBILE_KEY
        )
        actions.sendEvent(
                GuestExperienceNavEvents.NavigateToMobileKey(
                        tripId = tripId,
                        shouldTriggerUnlock = false
                )
        )
    }

    /**
     * Loads the trip details, property info and property policies models.
     */
    private suspend fun observeSharedData() {
        sharedDataFlow.map { dataProvider ->
            SharedTravelData(
                    trip = dataProvider.trip,
                    tripDetails = dataProvider.tripDetailsModel,
                    propertyInfo = dataProvider.propertyInfoModel,
                    userRewards = dataProvider.userRewardsModel,
                    nuaTripStatus = dataProvider.nuaTripStatusModel
            )
        }.distinctUntilChanged().collect { travelData ->
            val propertyDataChanged =
                    travelData.propertyInfo != null && sharedData.propertyInfo != travelData.propertyInfo
            if (!isRoomUpgradeRefreshNeeded) {
                isRoomUpgradeRefreshNeeded =
                        travelData.tripDetails != null && travelData.nuaTripStatus != null &&
                                (sharedData.tripDetails != travelData.tripDetails || travelData.nuaTripStatus.status != sharedData.nuaTripStatus?.status)
            }
            sharedData = travelData
            if (sharedData.isLoadComplete()) {
                CrashReporter.stopTrace(
                        GuestExperienceScreen.TravelInfoTrace.CHILD_TRACE_LOAD_SHARED_DATA,
                        GuestExperienceScreen.TRACE_PARENT
                )
            }

            if (isRoomUpgradeRefreshNeeded) {
                getRoomUpgradeData()
            }
            if (propertyDataChanged) {
                loadPropertyMediaAndDestination()
            } else {
                buildItems()
            }
            loadPromotions()
        }
    }

    /**
     * Loads the property media & traveler info
     */
    private fun loadPropertyMediaAndDestination() = scope.launch {
        val propertyInfo = sharedData.propertyInfo ?: return@launch

        CrashReporter.startTrace(
                GuestExperienceScreen.TravelInfoTrace.CHILD_TRACE_LOAD_PROPERTY_DATA,
                GuestExperienceScreen.TRACE_PARENT
        )

        val propertyMediaDeferred = async {
            propertyRepository.getMedia(propertyInfo.propertyCode)
                    .observeProperty().filterTerminalValues().first().value(false)
        }
        val travelerDestinationDeferred = async {
            loadTravelerDestination(propertyInfo)
        }

        propertyMediaModel = propertyMediaDeferred.await()
        travelerDestination = travelerDestinationDeferred.await()

        CrashReporter.stopTrace(
                GuestExperienceScreen.TravelInfoTrace.CHILD_TRACE_LOAD_PROPERTY_DATA,
                GuestExperienceScreen.TRACE_PARENT
        )
        buildItems()
    }

    /**
     * Retrieves Room Upgrade data for the trip if the TripsRoomUpgrade FeatureFlag is enabled and
     * it is EligibleForUpgrade
     */
    private fun getRoomUpgradeData() = scope.launch {
        if (isRoomUpgradeEnabled && isEligibleForRoomUpgrade()
        ) {
            isRoomUpgradeRefreshNeeded = false
            //send event to loadUpgradeOptions through the fragment's lifecyclescope
            actions.sendEvent(GuestExperienceEvents.LoadUpgradeOptionsWithViewScope)
        } else {
            setRoomUpgradeVisibility(false)
        }
    }

    private fun setRoomUpgradeVisibility(isVisible: Boolean) {
        isRoomUpgradeVisible = isVisible
        (currentState.reservationHubItem as? GuestExperienceReservationHubItem)?.apply {
            setRoomUpgradeVisibility(isVisible)
        }
    }

    /**
     * Check if the reservation is eligible for Room Upgrade
     */
    private fun isEligibleForRoomUpgrade(): Boolean =
            TripUtils.isEligibleForRoomUpgrade(
                    dateResolver = dateResolver,
                    startAndEndDates = Pair(
                            sharedData.trip?.startDate.orEmpty(),
                            sharedData.trip?.endDate.orEmpty()
                    ),
                    nuaStatus = sharedData.nuaTripStatus?.status,
                    propertyInfo = sharedData.propertyInfo,
                    tripDetail = sharedData.tripDetails,
                    isAuthenticated = authManager.customerIdOrEmpty.isNotBlank(),
                    isDTT = DTTUtils.getDTTMigrationStatus(
                            sharedData.tripDetails?.uxlMigrationStatus.getOrDefault()
                    )
            )

    private fun buildItems() {
        val tripDetails = sharedData.tripDetails ?: return

        CrashReporter.startTrace(
                traceName = GuestExperienceScreen.TravelInfoTrace.CHILD_TRACE_BUILD_ITEMS,
                parentTraceName = GuestExperienceScreen.TRACE_PARENT
        )

        val reservationHubItem = buildReservationHub(
                tripDetailsModel = tripDetails
        ) ?: currentState.reservationHubItem

        val travelerContentItem = currentState.travelerContentItem ?: buildTravelerContent()

        updateState {
            copy(
                    reservationHubItem = reservationHubItem,
                    travelerContentItem = travelerContentItem
            )
        }

        if (currentState.isLoadComplete) {
            CrashReporter.stopTrace(
                    traceName = GuestExperienceScreen.TravelInfoTrace.CHILD_TRACE_BUILD_ITEMS,
                    parentTraceName = GuestExperienceScreen.TRACE_PARENT
            )
        }
    }

    /**
     * Sets the room name/description, guests/nights and room photo.
     */
    private fun buildReservationHub(
            tripDetailsModel: TripDetailsModel
    ): GuestExperienceReservationHubItem? {
        if (sharedData.propertyInfo == null || propertyMediaModel == null) {
            return null
        }

        val nuaStatus = sharedData.nuaTripStatus
        val imageUrl = propertyMediaModel?.findImagesByRoomType(
                tripDetailsModel.roomDetails.roomType
        )?.firstOrNull()?.imageUrl

        val isRequestMobileKeyVisible = GuestExperienceUtils.MobileKey.shouldAllowInStayMKRequest(
                tripDetails = tripDetailsModel,
                isEditMobileKeyFlagEnabled = isEditMobileKeyFlagEnabled
        )
        val isMobileKeyVisible =
                tripDetailsModel.roomDetails.mobileKeyStatus == MobileKeyStatus.KEY_READY

        return GuestExperienceReservationHubItem(
                brandCode = sharedData.propertyInfo?.brandCode,
                roomImage = imageUrl,
                nightsGuestsInfo = tripsContentProvider.getGuestsAndNightsLabel(
                        guests = tripDetailsModel.primaryGuestInfo.numberInParty,
                        lengthOfStay = tripDetailsModel.lengthOfStay
                ),
                roomName = tripDetailsModel.roomDetails.getRoomNameAndDescription(),
                isMobileKeyVisible = isMobileKeyVisible,
                isRequestMobileKeyVisible = isRequestMobileKeyVisible,
                isInitialRoomUpgradeVisible = isRoomUpgradeVisible,
                isCustomizeYourStayVisible = isStayCustomizable(),
                nonRoomProducts = tripsContentProvider.mapNrpToBulletedString(
                        sharedData.tripDetails?.nonRoomProductsSelected
                ),
                isRequestUpgradeVisible = nuaStatus?.status == NUATripStatus.ELIGIBLE &&
                    !nuaStatus.hideNUAStatus &&
                    !tripDetailsModel.isGroupReservation() &&
                    !tripDetailsModel.isFliggyOrWmpReservation(),
                action = this@GuestExperienceTravelInfoNestedViewModel,
                message = resHubCoachMessage()
        )
    }

    private fun buildTravelerContent(): GuestExperienceTravelerCardItem? =
            travelerDestination?.let {
                val locationText = contentResolver
                        .getString(
                                R.string.TRAVELER_CONTENT_CARD_BUTTON_TEXT,
                                it.name
                        )

                GuestExperienceTravelerCardItem(
                        locationText = locationText,
                        webUrl = it.linkUrl,
                        imageUrl = it.imageUrl,
                        action = this@GuestExperienceTravelInfoNestedViewModel
                )
            }

    private suspend fun loadTravelerDestination(
            propertyInfo: PropertyInfoModel
    ): TravelerDestinationModel? = if (LocaleUtils.isEnglishLocale()) {
        travelerContentRepository.getTravelerDestination(
                propertyInfo.countryCode.getOrDefault(),
                propertyInfo.addressStateProvinceCode,
                propertyInfo.latitude,
                propertyInfo.longitude
        ).value()
    } else {
        null
    }

    private fun loadPromotions() = scope.launch {
        sharedData.trip ?: return@launch
        sharedData.tripDetails ?: return@launch
        sharedData.propertyInfo ?: return@launch
        val userRewards = sharedData.userRewards ?: return@launch

        val daysSinceJoining = userRewards.daysSinceJoining(dateResolver).getOrDefault()
        val promotionId = sharedPrefs.getString(
                SharedPreferenceConstants.LoyaltyPrefs.Keys.REGISTERED_PROMOTION,
                null
        )

        val demParams = mutableListOf(
                DEMParameter.Builder()
                        .setMbox(TargetMbox.Trips.STAY_DETAILS_SHOPPING)
                        .addGuestExperienceMboxParams(daysSinceJoining, promotionId)
                        .build()
        )

        demRepository.fetchDynamicContent(demList = demParams, { true }, { true })
                .first().value()?.let {
                    buildCarouselDEMContentTiles(it)
                }
    }

    private fun buildCarouselDEMContentTiles(
            demModels: List<DEMModel>
    ) = demModels.mapNotNull { demModel ->
        when (demModel.adobeTargetKey) {
            TargetMbox.Trips.STAY_DETAILS_SHOPPING.mbox -> CarouselBaseTileListItem.TileItemType.STAY_DETAILS_SHOPPING
            else -> null
        }?.let {
            buildStandardCardCarousel(
                    model = demModel.demContentList,
                    carouselType = it,
                    showHeaderDivider = it == CarouselBaseTileListItem.TileItemType.STAY_DETAILS_PROMOTIONS
            )
        }
    }.let { demTiles ->
        if (demTiles.isNotEmpty()) {
            val demItems = mutableListOf<GenericItem>(
                    HeaderTileItem(
                            titleRes = R.string.GUEST_EXPERIENCE_EXCLUSIVE_OFFERS_TITLE,
                            sectionMatcher = GUEST_EXPERIENCE_SECTION_EXCLUSIVE_OFFERS,
                            sectionDividerLayoutRes = R.layout.platform_item_divider_section_header_10,
                            action = null,
                            isViewAllVisible = false
                    )
            )
            demItems.addAll(demTiles)

            updateState {
                copy(
                        promotionsItems = demItems
                )
            }
        }
    }

    /**
     * Function to build Generic Standard Carousel
     */
    private fun buildStandardCardCarousel(
            model: List<DEMContent>,
            carouselType: CarouselBaseTileListItem.TileItemType,
            compact: Boolean = false,
            showHeaderDivider: Boolean
    ) = CarouselBaseTileListItem(
            tileItemType = carouselType,
            carouselTileList = model.toStandardCardItems(
                    isCompact = compact,
                    analytics = guestExperienceAnalytics
            ) { demTile ->
                demTile.destinationUrl?.let {
                    actions.processUrl(it, demTile.headlineText.orEmpty())
                }
            },
            contentResolver = contentResolver,
            includeHeader = false,
            showHeaderDivider = showHeaderDivider,
            isDividerVisible = true
    )

    private fun DEMParameter.Builder.addGuestExperienceMboxParams(
            daysSinceJoining: Int,
            promotionId: String?
    ) = this.addTargetParams(
            daysSinceJoining = daysSinceJoining,
            userRewards = sharedData.userRewards,
            promotionId = promotionId
    ).addTripParams(
            userRewardsModel = sharedData.userRewards,
            trip = sharedData.trip,
            propertyInfoModel = sharedData.propertyInfo,
            tripDetailsModel = sharedData.tripDetails,
            dateResolver = dateResolver
    ).addPromotionsParams(userPromotionsModel = sharedData.promotionsModel)

    private fun resHubCoachMessage(): CoachMessage? =
            if (!tripsRepository.getResHubCoachMarkShownForUserKey()) {
                CoachMessage(
                        anchorId = R.id.guest_experience_res_hub_title_text_view,
                        title = R.string.GUEST_EXPERIENCE_RES_HUB_COACH_MARK_TITLE,
                        body = R.string.GUEST_EXPERIENCE_RES_HUB_COACH_MARK_BODY
                )
            } else {
                null
            }

    private fun observeShownCoachMessages() = scope.launch {
        coachShownEvents.collect {
            when (it.anchorId) {
                R.id.guest_experience_res_hub_title_text_view -> {
                    tripsRepository.setResHubCoachMarkShownForUserKey()
                }
            }
        }
    }

    private fun navigateToReservationDetails() = if (isNewReservationDetailsEnabled) {
        GuestExperienceNavEvents.NavigateToReservationDetails(tripId)
    } else {
        GuestExperienceNavEvents.NavigateToLegacyReservationDetails(
                tripId
        )
    }.run {
        actions.sendEvent(this)
    }

    private fun isStayCustomizable(): Boolean {
        return isCustomizeYourStayEnabled && sharedData.tripDetails?.isStayCustomizable()
                .getOrFalse()
    }

}

data class SharedTravelData(
        val trip: Trip? = null,
        val tripDetails: TripDetailsModel? = null,
        val propertyInfo: PropertyInfoModel? = null,
        val userRewards: UserRewardsModel? = null,
        val nuaTripStatus: NUATripStatusModel? = null,
        val promotionsModel: UserPromotionsModel? = null
) {
    fun isLoadComplete() = trip != null && tripDetails != null && propertyInfo != null &&
            userRewards != null && nuaTripStatus != null
}

interface GuestExperienceTravelInfoActions : NestedVMProvider<GuestExperienceEvents> {
    fun onRequestMobileKeyClicked()
    fun processUrl(url: String, title: String? = null)
}
