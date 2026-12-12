package com.marriott.mrt.v10.features.trips.sub_features.guest_experience.view_model.nested_view_model.stay_info

import com.marriott.components.generic_adapter.GenericItem
import com.marriott.mrt.R
import com.marriott.mrt.core.extensions.contains
import com.marriott.mrt.core.extensions.getOrDefault
import com.marriott.mrt.core.extensions.getOrFalse
import com.marriott.mrt.core.extensions.titleCase
import com.marriott.mrt.core.util.StringConstants
import com.marriott.mrt.core.vm.MarriottNestedViewModel
import com.marriott.mrt.core.vm.NestedVMProvider
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter.CrashReporterConstants.GuestExperienceScreen
import com.marriott.mrt.v10.core.persistence.SharedPreferenceConstants
import com.marriott.mrt.v10.core.persistence.models.config.ConfigModel
import com.marriott.mrt.v10.core.persistence.models.dem.DEMContent
import com.marriott.mrt.v10.core.persistence.models.feature_flag.FeatureFlagEntry
import com.marriott.mrt.v10.core.persistence.models.mobile_key.MobileKeyStatus
import com.marriott.mrt.v10.core.persistence.models.trips.Status
import com.marriott.mrt.v10.core.persistence.models.trips.StayStatus
import com.marriott.mrt.v10.core.persistence.models.trips.Trip
import com.marriott.mrt.v10.core.persistence.models.trips.TripDetailsModel
import com.marriott.mrt.v10.core.persistence.models.trips.isChatSupported
import com.marriott.mrt.v10.core.persistence.models.user.UserInfoModel
import com.marriott.mrt.v10.core.persistence.models.user.UserPromotionsModel
import com.marriott.mrt.v10.core.persistence.models.user.UserRewardsModel
import com.marriott.mrt.v10.core.persistence.models.user.daysSinceJoining
import com.marriott.mrt.v10.core.repositories.dem.DEMParameter
import com.marriott.mrt.v10.core.repositories.dem.TargetMbox
import com.marriott.mrt.v10.core.repositories.properties.observeProperty
import com.marriott.mrt.v10.core.repositories.user.observeUser
import com.marriott.mrt.v10.core.util.DateUtils.isToday
import com.marriott.mrt.v10.core.util.DateUtils.toCalendar
import com.marriott.mrt.v10.core.util.DeviceUtils.px
import com.marriott.mrt.v10.core.util.SonderUtils
import com.marriott.mrt.v10.core.util.filterTerminalValues
import com.marriott.mrt.v10.features.trips.common.adapter_model.BorderedMessageTileItem
import com.marriott.mrt.v10.features.trips.common.adapter_model.BorderedMessageTileItemActions
import com.marriott.mrt.v10.features.trips.common.adapter_model.RoomNumberToggleItem
import com.marriott.mrt.v10.features.trips.common.adapter_model.RoomNumberToggleItemActions
import com.marriott.mrt.v10.features.trips.common.extensions.addTripParams
import com.marriott.mrt.v10.features.trips.common.extensions.getCheckoutTime
import com.marriott.mrt.v10.features.trips.common.extensions.isTripModifiable
import com.marriott.mrt.v10.features.trips.common.toBrandContentTileItem
import com.marriott.mrt.v10.features.trips.common.util.TripUtils
import com.marriott.mrt.v10.features.trips.sub_features.guest_experience.GuestExperienceUtils
import com.marriott.mrt.v10.features.trips.sub_features.guest_experience.GuestExperienceUtils.StayInfo.getSonderMessageType
import com.marriott.mrt.v10.features.trips.sub_features.guest_experience.analytics.GuestExperienceAnalytics
import com.marriott.mrt.v10.features.trips.sub_features.guest_experience.view_model.GuestExperienceDependencyProvider
import com.marriott.mrt.v10.features.trips.sub_features.guest_experience.view_model.GuestExperienceEvents
import com.marriott.mrt.v10.features.trips.sub_features.guest_experience.view_model.nested_view_model.stay_info.GuestExperienceQuickActions.Companion.getDefaultQuickActionsForTripStatus
import com.marriott.mrt.v10.features.trips.sub_features.guest_experience.view_model.nested_view_model.stay_info.adapter_model.GuestExperienceDatesAndCTAActions
import com.marriott.mrt.v10.features.trips.sub_features.guest_experience.view_model.nested_view_model.stay_info.adapter_model.GuestExperienceDatesAndCTAItem
import com.marriott.mrt.v10.features.trips.sub_features.guest_experience.view_model.nested_view_model.stay_info.adapter_model.GuestExperienceHeaderHighlightItem
import com.marriott.mrt.v10.features.trips.sub_features.guest_experience.view_model.nested_view_model.stay_info.adapter_model.GuestExperienceQuickAction
import com.marriott.mrt.v10.features.trips.sub_features.guest_experience.view_model.nested_view_model.stay_info.adapter_model.GuestExperienceQuickActionItem
import com.marriott.mrt.v10.features.trips.sub_features.guest_experience.view_model.nested_view_model.stay_info.adapter_model.GuestExperienceQuickActionsListItem
import com.marriott.mrt.v10.features.trips.sub_features.guest_experience.view_model.nested_view_model.stay_info.adapter_model.PrimaryActionType
import com.marriott.mrt.v10.features.trips.sub_features.sonder_prearrival.TripsSonderAnalytics
import com.marriott.mrt.v10.features.wishlist.common.WishListActionResult
import com.marriott.mrt.v10.features.wishlist.common.WishListInfoActionImpl
import com.marriott.mrt.v10.features.wishlist.common.WishListInfoActions
import com.marriott.mrt.v10.model.property.PropertyInfoModel
import com.marriott.mrt.v10.model.property.PropertyPoliciesModel
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone

class GuestExperienceStayInfoNestedViewModel(
        val dependencyProvider: GuestExperienceDependencyProvider,
        val actions: GuestExperienceStayInfoActions
) : MarriottNestedViewModel<GuestExperienceStayInfoState>(actions),
        GuestExperienceDependencyProvider by dependencyProvider,
        GuestExperienceDatesAndCTAActions,
        RoomNumberToggleItemActions,
        GuestExperienceQuickAction,
        WishListInfoActions by WishListInfoActionImpl(
                dependencyProvider.wishlistRepository,
                dependencyProvider.userRepository,
                dependencyProvider.contentResolver,
                dependencyProvider.featureFlagRepository
        ),
        BorderedMessageTileItemActions {

    companion object {
        private const val PROPERTY_POLICIES_DEFAULT_CHECKOUT_TIME = "12:00:00"
        private const val MIDNIGHT_TIME_UPPER_LIMIT = 4
        private const val MGM_MBOX_TOP_MARGIN = 32
        private const val MGM_MBOX_BOTTOM_MARGIN = 0
    }

    private var isWishlistEnabled: Boolean = false
    private var isSavedProperty: Boolean = false
    private var isUberReserveEnabled: Boolean = false
    private var isSonderFeatureFlagEnabled = false
    private var isCheckInRefreshFeatureFlagEnabled = false

    private var wishListItem: GuestExperienceQuickActionItem? = null

    private var sharedData = SharedStayData()
    private var propertyPoliciesModel: PropertyPoliciesModel? = null
    private var userInfoModel: UserInfoModel? = null
    private var configModel: ConfigModel? = null

    init {
        scope.launch {
            CrashReporter.startTrace(
                    GuestExperienceScreen.StayInfoTrace.CHILD_TRACE_LOAD_SHARED_DATA,
                    GuestExperienceScreen.TRACE_PARENT
            )
            isWishlistEnabled = featureFlagRepository.isFlagEnabled(
                    FeatureFlagEntry.MRT_WISHLIST_FEATURE
            )
            isUberReserveEnabled = featureFlagRepository.isFlagEnabled(
                    FeatureFlagEntry.MRT_UBER_RESERVE_ENABLED
            )
            isSonderFeatureFlagEnabled = featureFlagRepository.isFlagEnabled(
                    FeatureFlagEntry.MRT_TRIPS_SONDER_FEATURE
            )
            isCheckInRefreshFeatureFlagEnabled = featureFlagRepository.isFlagEnabled(
                    FeatureFlagEntry.MRT_CHECK_IN_REFRESH_FEATURE
            )
            configModel = configRepository.config().first()
            observeSharedData()
        }
    }

    override fun buildInitialState() = GuestExperienceStayInfoState()

    override fun onPrimaryCTAClicked(primaryActionType: PrimaryActionType) {
        when (primaryActionType) {
            PrimaryActionType.CHECK_IN,
            PrimaryActionType.EDIT_CHECK_IN,
            PrimaryActionType.CHECK_IN_REFRESH -> {
                if (primaryActionType == PrimaryActionType.CHECK_IN || primaryActionType == PrimaryActionType.CHECK_IN_REFRESH) {
                    guestExperienceAnalytics.trackGuestExperienceAction(
                            GuestExperienceAnalytics.GuestExperienceActions.CHECK_IN_CTA
                    )
                } else {
                    guestExperienceAnalytics.trackGuestExperienceAction(
                            GuestExperienceAnalytics.GuestExperienceActions.EDIT_CHECK_IN_CTA
                    )
                }
                actions.sendEvent(
                        GuestExperienceEvents.GuestExperienceNavEvents.NavigateToCheckIn(
                                tripId = tripId,
                                pageName = guestExperienceAnalytics.pageName(),
                                isRedesignEnabled = isCheckInRefreshFeatureFlagEnabled
                        )
                )
            }

            PrimaryActionType.CHECK_OUT -> {
                guestExperienceAnalytics.trackGuestExperienceAction(
                        GuestExperienceAnalytics.GuestExperienceActions.CHECK_OUT_CTA
                )
                actions.sendEvent(
                        GuestExperienceEvents.GuestExperienceNavEvents.NavigateToCheckOut(tripId)
                )
            }

            else -> {}
        }
    }

    override fun onRoomNumberToggle(isHidden: Boolean) {
        scope.launch {
            guestExperienceAnalytics.trackRoomNumberToggle(!isHidden)
            tripsRepository.updateRoomNumberHidden(tripId, isHidden)
        }
    }

    override fun onBorderedMessageTileLinkClicked(item: BorderedMessageTileItem) {
        // TODO: APP-38919, APP-39805: Link out to Sonder 'My Stays' or display Sonder bottom sheet
        val propertyInfo = sharedData.propertyInfo
        val trip = sharedData.trip
        val tripDetails = sharedData.tripDetails

        if (propertyInfo != null && trip != null && tripDetails != null && TripUtils.isBrandSonder(propertyInfo)) {
            handleSonderMessageClick(
                    trip = trip,
                    tripDetails = tripDetails,
                    propertyInfo = propertyInfo,
            )
        }
    }

    override fun onQuickActionClicked(itemType: GuestExperienceQuickActions) {
        when (itemType) {
            GuestExperienceQuickActions.ADD_TO_WISHLIST -> updateWishlist()

            GuestExperienceQuickActions.CALL -> sharedData.propertyInfo?.phones?.firstOrNull()
                    ?.let {
                        actions.sendEvent(
                                GuestExperienceEvents.GuestExperienceNavEvents.NavigateToDialer(
                                        it
                                )
                        )
                    }

            GuestExperienceQuickActions.ADD_TO_CALENDAR -> addTripToCalendar()
            GuestExperienceQuickActions.GET_DIRECTIONS -> navigateToMap()
            GuestExperienceQuickActions.MESSAGE -> actions.sendEvent(
                    GuestExperienceEvents.GuestExperienceNavEvents.NavigateToChatMessage(tripId)
            )

            GuestExperienceQuickActions.ORDER_FOOD -> handleOrderFoodClick()
            GuestExperienceQuickActions.TRACK_SHUTTLE -> actions.sendEvent(
                    GuestExperienceEvents.GuestExperienceNavEvents.NavigateToShuttleTracker(
                            TripUtils.getShuttleTrackerUrl(
                                    sharedData.trip?.propertyCode.orEmpty()
                            )
                    )
            )

            GuestExperienceQuickActions.REQUEST_SERVICES -> actions.sendEvent(
                    GuestExperienceEvents.GuestExperienceNavEvents.NavigateToRequestServices(tripId)
            )

            GuestExperienceQuickActions.SHARE -> onShareClick()
            GuestExperienceQuickActions.UNLOCK_DOOR -> onUnlockDoorClicked()
            GuestExperienceQuickActions.MODIFY_RESERVATION -> actions.onModifyReservationClicked()
            GuestExperienceQuickActions.RESERVE_RIDE -> onReserveRideClicked()
            GuestExperienceQuickActions.CONTACT_SONDER -> onContactSonderClicked()
        }
        guestExperienceAnalytics.trackQuickActionClick(
                action = itemType,
                isPrimaryAction = GuestExperienceQuickActions.UNLOCK_DOOR == itemType,
                isWishListed = isSavedProperty
        )
    }

    private fun handleSonderMessageClick(
            trip: Trip,
            tripDetails: TripDetailsModel,
            propertyInfo: PropertyInfoModel,
    ) {
        if (TripUtils.isSonderUpcomingStay(
                        tripStartDate = trip.startDate,
                        propertyTimeZone = propertyInfo.timeZone ?: TimeZone.getDefault(),
                        dateResolver = dateResolver
                )
        ) {
            sonderAnalytics.trackUpcomingStayClicked(
                    pageName = guestExperienceAnalytics.pageName(),
                    uriLoc = TripsSonderAnalytics.Cta.URI_LOC_HIGHLIGHT_HUB
            )
            actions.sendEvent(
                    GuestExperienceEvents.GuestExperienceNavEvents.NavigateToSonderPreArrivalBottomSheet(
                            confirmationNumber = trip.confirmationNumber
                    )
            )
        } else {
            sonderAnalytics.trackCurrentStayClicked(
                    pageName = guestExperienceAnalytics.pageName(),
                    uriLoc = TripsSonderAnalytics.Cta.URI_LOC_HIGHLIGHT_HUB
            )
            SonderUtils.createPreArrivalUrl(
                    confirmationNumber = trip.confirmationNumber,
                    firstName = tripDetails.primaryGuestInfo.firstName,
                    lastName = tripDetails.primaryGuestInfo.lastName,
                    checkInDate = trip.startDate
            )?.let { sonderUrl ->
                actions.sendEvent(
                    GuestExperienceEvents.GuestExperienceNavEvents.NavigateToWeb(
                        url = sonderUrl
                    )
                )
            }
        }
    }

    /**
     * Loads the trip details, property info and property policies models.
     */
    private suspend fun observeSharedData() {
        sharedDataFlow.map { dataProvider ->
            SharedStayData(
                    trip = dataProvider.trip,
                    tripDetails = dataProvider.tripDetailsModel,
                    userRewards = dataProvider.userRewardsModel,
                    propertyInfo = dataProvider.propertyInfoModel,
                    promotions = dataProvider.promotionsModel
            )
        }.distinctUntilChanged().collect { stayData ->
            val propertyDataChanged =
                    stayData.propertyInfo != null && sharedData.propertyInfo != stayData.propertyInfo
            sharedData = stayData
            if (propertyDataChanged) {
                val propertyCode = sharedData.propertyInfo?.propertyCode.orEmpty()
                if (isWishlistEnabled) {
                    observeWishlistForProperty(propertyCode)
                }
                loadPropertyPolicyAndUserInfo(propertyCode)
            } else {
                buildItems()
            }
            loadMaxPropertyPromotions()
        }
    }

    private fun loadPropertyPolicyAndUserInfo(propertyCode: String) = scope.launch {
        val propertyPolicyDeferred = async {
            propertyRepository.getPolicyInformation(
                    propertyCode
            ).observeProperty().filterTerminalValues().first().value(false)
        }
        val userInfoDeferred = async {
            userRepository.userInfo.observeUser().filterTerminalValues().first().value()
        }

        propertyPoliciesModel = propertyPolicyDeferred.await()
        userInfoModel = userInfoDeferred.await()

        buildItems()
    }

    private fun loadMaxPropertyPromotions() = scope.launch {
        sharedData.trip ?: return@launch
        sharedData.tripDetails ?: return@launch
        val userRewards = sharedData.userRewards ?: return@launch
        val propertyInfo = sharedData.propertyInfo ?: return@launch
        if (propertyInfo.isMaxHotel) {
            CrashReporter.startTrace(
                    GuestExperienceScreen.StayInfoTrace.CHILD_TRACE_LOAD_DEM_MAX_DATA,
                    GuestExperienceScreen.TRACE_PARENT
            )

            val daysSinceJoining = userRewards.daysSinceJoining(dateResolver).getOrDefault()
            val promotionId = sharedPrefs.getString(
                    SharedPreferenceConstants.LoyaltyPrefs.Keys.REGISTERED_PROMOTION,
                    null
            )

            val demParam = DEMParameter.Builder()
                    .setMbox(TargetMbox.Trips.STAY_DETAILS_BRAND_CONTENT)
                    .addGuestExperienceMboxParams(daysSinceJoining, promotionId)
                    .build()

            demRepository.fetchDynamicContent(demParam, { true }, { true })
                    .filterTerminalValues().first().value()?.firstOrNull()
                    ?.demContentList?.firstOrNull()?.let {
                        CrashReporter.stopTrace(
                                GuestExperienceScreen.StayInfoTrace.CHILD_TRACE_LOAD_DEM_MAX_DATA,
                                GuestExperienceScreen.TRACE_PARENT
                        )
                        buildMaxDEMBrandContentTile(it)
                    }

        }
    }

    /**
     * Build brand content for Max properties
     */
    private fun buildMaxDEMBrandContentTile(demContent: DEMContent) {
        CrashReporter.startTrace(
                GuestExperienceScreen.StayInfoTrace.CHILD_TRACE_BUILD_MAX_ITEMS,
                GuestExperienceScreen.TRACE_PARENT
        )

        val brandContentItem = demContent.toBrandContentTileItem(
                marginTop = MGM_MBOX_TOP_MARGIN.px(),
                marginBottom = MGM_MBOX_BOTTOM_MARGIN.px(),
                analytics = guestExperienceAnalytics
        ) { demTile ->
            scope.launch {
                demTile.destinationUrl?.let {
                    actions.sendEvent(
                            GuestExperienceEvents.GuestExperienceNavEvents.NavigateToWeb(
                                    it,
                                    demTile.headlineText.orEmpty()
                            )
                    )
                }
            }
        }

        updateState {
            copy(brandContentItem = brandContentItem)
        }

        CrashReporter.stopTrace(
                GuestExperienceScreen.StayInfoTrace.CHILD_TRACE_BUILD_MAX_ITEMS,
                GuestExperienceScreen.TRACE_PARENT
        )
    }

    private fun buildRoomNumberItem(tripDetails: TripDetailsModel): RoomNumberToggleItem? = if (
            GuestExperienceUtils.StayInfo.shouldShowRoomNumber(tripDetails)
    ) {
        RoomNumberToggleItem(
                header = tripDetails.roomDetails.roomName.titleCase(),
                roomNumber = tripDetails.roomDetails.roomNumber,
                isRoomNumberObscured = tripDetails.roomDetails.isRoomNumberHidden,
                isDividerVisible = true,
                action = this
        )
    } else {
        null
    }

    private fun buildItems() {
        val trip = sharedData.trip
        val tripDetails = sharedData.tripDetails
        val propertyInfo = sharedData.propertyInfo

        if (trip == null || tripDetails == null || propertyInfo == null) {
            return
        }

        CrashReporter.stopTrace(
                GuestExperienceScreen.StayInfoTrace.CHILD_TRACE_LOAD_SHARED_DATA,
                GuestExperienceScreen.TRACE_PARENT
        )
        CrashReporter.startTrace(
                traceName = GuestExperienceScreen.StayInfoTrace.CHILD_TRACE_BUILD_ITEMS,
                parentTraceName = GuestExperienceScreen.TRACE_PARENT
        )

        updateState {
            copy(
                    headerHighlightItem = buildHighlightItem(trip, tripDetails),
                    datesAndCtaItem = buildDatesAndPrimaryCtaItem(
                            trip = trip,
                            tripDetails = tripDetails
                    ),
                    roomNumberToggleItem = buildRoomNumberItem(tripDetails),
                    borderedMessageItem = buildBorderedMessageItem(trip, propertyInfo),
                    quickActionListItem = buildQuickActionItems(
                            trip = trip,
                            tripDetails = tripDetails,
                            propertyInfo = propertyInfo
                    )
            )
        }

        if (currentState.isLoadComplete) {
            CrashReporter.stopTrace(
                    traceName = GuestExperienceScreen.StayInfoTrace.CHILD_TRACE_BUILD_ITEMS,
                    parentTraceName = GuestExperienceScreen.TRACE_PARENT
            )
        }
    }

    /**
     * Builds the highlight item on Guest Experience
     */
    private fun buildHighlightItem(
            trip: Trip,
            tripDetails: TripDetailsModel
    ): GuestExperienceHeaderHighlightItem {
        val isInStayExcludingStartDate = TripUtils.isInStayExcludingStartDate(
                startDate = trip.startDate,
                endDate = trip.endDate,
                dateResolver = dateResolver
        )

        val isDayOfCheckOut = dateResolver.genericDateParse(trip.endDate)?.isToday().getOrFalse()

        val statusBookedOrUnknown = tripDetails.status == Status.NONE ||
                tripDetails.status == Status.RESERVED ||
                tripDetails.status == Status.BOOKED
        //https://marriottcloud.atlassian.net/wiki/spaces/DBU4/pages/506726764/New+Guest+Experience+-+Header+CTA+Logic+for+MVP
        val message = when {
            tripDetails.status == Status.CHECK_IN_ELIGIBLE &&
                    tripDetails.stayStatus != StayStatus.PHYSICAL_CHECKED_IN -> {
                if (isCheckInRefreshFeatureFlagEnabled) {
                    R.string.GUEST_EXPERIENCE_HIGHLIGHT_CHECK_IN_REFRESH_TITLE
                } else {
                    R.string.GUEST_EXPERIENCE_HIGHLIGHT_CHECK_IN_ELIGIBLE_TITLE
                }
            }

            !isInStayExcludingStartDate && (
                    tripDetails.status == Status.CHECK_IN_MODIFIABLE ||
                            tripDetails.stayStatus == StayStatus.PHYSICAL_CHECKED_IN
                    ) -> R.string.GUEST_EXPERIENCE_HIGHLIGHT_CHECK_IN_MODIFIABLE_TITLE

            tripDetails.status == Status.CHECK_OUT_ELIGIBLE ||
                    tripDetails.status == Status.CHECK_OUT_MODIFIABLE ||
                    tripDetails.stayStatus == StayStatus.PHYSICAL_CHECKED_OUT ||
                    (
                            isDayOfCheckOut && statusBookedOrUnknown
                            )
            -> R.string.GUEST_EXPERIENCE_HIGHLIGHT_CHECK_OUT_TITLE

            //Checked In & Day 1+
            isInStayExcludingStartDate -> R.string.GUEST_EXPERIENCE_HIGHLIGHT_IN_STAY_TITLE

            //Pre-arrival
            else -> R.string.GUEST_EXPERIENCE_HIGHLIGHT_PREARRIVAL_TITLE
        }

        return GuestExperienceHeaderHighlightItem(contentResolver.getString(message))
    }

    /**
     * Sets Date and PrimaryCTA - check-in, checkout etc
     */
    private fun buildDatesAndPrimaryCtaItem(
            trip: Trip,
            tripDetails: TripDetailsModel
    ): GenericItem {
        propertyPoliciesModel ?: return currentState.datesAndCtaItem

        val checkInDate = getCheckInDate(
                startDate = trip.startDate,
                timeOfArrival = tripDetails.estimatedTimeOfArrival
        )
        val numOfNights = contentResolver.getQuantityString(
                R.plurals.TRIPS_NIGHTS_PLURAL,
                tripDetails.lengthOfStay
        )

        //Check-In Date
        val checkInDateFormatted =
                if (checkInDate.isEmpty()) {
                    null
                } else {
                    dateResolver.dateFormatter(date = checkInDate, displayToday = false)
                }

        //CheckOut Date
        val checkOutDateFormatted = if (trip.endDate.isEmpty()) {
            null
        } else {
            dateResolver.dateFormatter(date = trip.endDate)
        }

        val propertyCheckOutTime = if (tripDetails.isLateCheckoutConfirmed) {
            tripDetails.estimatedTimeOfDeparture
        } else {
            propertyPoliciesModel?.getCheckoutTime(contentResolver)?.time?.let {
                SimpleDateFormat(
                        contentResolver.getString(
                                R.string.TIME_24H_FORMAT_HOURS_MINUTES_AND_SECONDS
                        ),
                        Locale.ROOT
                ).format(it)
            } ?: PROPERTY_POLICIES_DEFAULT_CHECKOUT_TIME
        }

        val primaryActionType = getPrimaryActionType(tripDetails.status, tripDetails.stayStatus)

        return GuestExperienceDatesAndCTAItem(
                checkInDate = checkInDateFormatted,
                checkInTime = dateResolver.timeFormatter(tripDetails.estimatedTimeOfArrival),
                checkOutDate = checkOutDateFormatted,
                checkOutTime = dateResolver.timeFormatter(propertyCheckOutTime),
                numberOfNights = tripDetails.lengthOfStay,
                nightsLabel = numOfNights,
                brandCode = sharedData.propertyInfo?.brandCode.orEmpty(),
                primaryActionType = primaryActionType,
                action = this@GuestExperienceStayInfoNestedViewModel
        )
    }

    /**
     * Builds a bordered card view item to present relevant messages to the guest.
     * This is only used for Sonder brand messages right now, but can be extended for
     * future use cases.
     */
    private fun buildBorderedMessageItem(
            trip: Trip,
            propertyInfo: PropertyInfoModel
    ): BorderedMessageTileItem? {
        return when {
            TripUtils.isBrandSonder(propertyInfo) && isSonderFeatureFlagEnabled -> {
                // If this is a Sonder reservation we might need to show a message to the guest.
                getSonderMessageType(trip, propertyInfo, dateResolver)?.let { sonderMessage ->
                    BorderedMessageTileItem(
                            iconRes = sonderMessage.iconRes,
                            titleRes = sonderMessage.titleRes,
                            bodyRes = sonderMessage.bodyRes,
                            linkRes = sonderMessage.linkRes,
                            brandCode = propertyInfo.brandCode,
                            actions = this@GuestExperienceStayInfoNestedViewModel,
                            topMargin = R.dimen.space_demi_xlarge,
                            bottomMargin = R.dimen.space_none
                    )
                }
            }

            else -> {
                null
            }
        }
    }

    private fun buildQuickActionItems(
            trip: Trip,
            tripDetails: TripDetailsModel,
            propertyInfo: PropertyInfoModel
    ): GuestExperienceQuickActionsListItem {
        val quickActions = getDefaultQuickActionsForTripStatus(
                tripDetails = tripDetails,
                startDate = trip.startDate,
                endDate = trip.endDate,
                dateResolver = dateResolver
        ).filter { action ->
            // Omit services not supported by the property
            isActionSupported(
                    action = action,
                    trip = trip,
                    tripDetails = tripDetails,
                    propertyInfo = propertyInfo
            )
        }

        val quickActionItems = buildQuickActionGenericItems(
                quickActions = quickActions,
                brandCode = sharedData.propertyInfo?.brandCode.orEmpty(),
        )

        return GuestExperienceQuickActionsListItem(
                quickActionItems = quickActionItems
        )
    }

    /**
     * The guest's arrival date.
     *
     * @return the start date or next day if after midnight check-in.
     */
    private fun getCheckInDate(
            startDate: String,
            timeOfArrival: String,
    ): String {
        val arrivalHourOfDay = dateResolver.genericTimeParse(timeOfArrival)
                ?.toCalendar()?.get(Calendar.HOUR_OF_DAY)
        return if (arrivalHourOfDay in 0..MIDNIGHT_TIME_UPPER_LIMIT) {
            // check-in after midnight
            val startDateObj = dateResolver.genericDateParse(startDate)?.toCalendar()?.apply {
                add(Calendar.DAY_OF_YEAR, 1)
                set(Calendar.HOUR_OF_DAY, 0)
                set(Calendar.DST_OFFSET, 0)
                clear(Calendar.MINUTE)
                clear(Calendar.SECOND)
                clear(Calendar.MILLISECOND)
            }
            startDateObj?.time?.let { date -> dateResolver.dateToString(date) }
                    ?: startDate

        } else {
            // check-in before midnight
            startDate
        }
    }

    /**
     * Returns the text to be displayed for Primary CTA button based on TripStatus and StayStatus.
     * https://marriottcloud.atlassian.net/wiki/spaces/DBU4/pages/506726764/WIP+-+New+Guest+Experience+-+Header+CTA+Logic
     *
     * @param tripStatus - the trip status
     * @param stayStatus - the stay status
     * @return the string res id for CTA
     */
    private fun getPrimaryActionType(tripStatus: Status, stayStatus: StayStatus) = when {
        tripStatus == Status.CHECK_IN_ELIGIBLE &&
                stayStatus != StayStatus.PHYSICAL_CHECKED_IN -> {
                    if (isCheckInRefreshFeatureFlagEnabled) {
                        PrimaryActionType.CHECK_IN_REFRESH
                    } else {
                        PrimaryActionType.CHECK_IN
                    }
                }

        tripStatus == Status.CHECK_IN_MODIFIABLE &&
                stayStatus != StayStatus.PHYSICAL_CHECKED_IN -> PrimaryActionType.EDIT_CHECK_IN

        tripStatus == Status.CHECK_OUT_ELIGIBLE &&
                stayStatus != StayStatus.PHYSICAL_CHECKED_OUT -> PrimaryActionType.CHECK_OUT

        else -> PrimaryActionType.NONE
    }

    private fun buildQuickActionGenericItems(
            quickActions: List<GuestExperienceQuickActions>,
            brandCode: String?
    ): List<GenericItem> {
        val quickActionItems = quickActions.map { actionType ->
            val qacItem = GuestExperienceQuickActionItem(
                    actionType = actionType,
                    titleString = contentResolver.getString(actionType.textResId),
                    imageRes = actionType.iconResId,
                    brandCode = brandCode.orEmpty(),
                    action = this@GuestExperienceStayInfoNestedViewModel,
                    isPrimaryAction = actionType == GuestExperienceQuickActions.UNLOCK_DOOR
            )

            if (actionType == GuestExperienceQuickActions.ADD_TO_WISHLIST) {
                wishListItem = qacItem
                updateWishListItem()
            }
            qacItem
        }
        return quickActionItems
    }

    /**
     * Returns a [Boolean] indicating if the [GuestExperienceQuickActions] is supported by the property.
     *
     * @param action The trip action item [GuestExperienceQuickActions] to verify.
     * @return true if this action is supported. false if it should be filtered from the list
     */
    private fun isActionSupported(
            action: GuestExperienceQuickActions,
            trip: Trip,
            tripDetails: TripDetailsModel,
            propertyInfo: PropertyInfoModel
    ): Boolean =
            when (action) {
                GuestExperienceQuickActions.ADD_TO_WISHLIST -> isWishlistEnabled
                GuestExperienceQuickActions.TRACK_SHUTTLE -> isHotelShuttleSupported().getOrFalse()
                GuestExperienceQuickActions.UNLOCK_DOOR -> isUnlockDoorSupported(tripDetails)
                GuestExperienceQuickActions.MESSAGE -> tripDetails.isChatSupported()
                GuestExperienceQuickActions.REQUEST_SERVICES -> tripDetails.guestServices.isNotEmpty()
                GuestExperienceQuickActions.MODIFY_RESERVATION -> tripDetails.isTripModifiable(
                        trip.startDate,
                        trip.endDate,
                        dateResolver
                )

                GuestExperienceQuickActions.ORDER_FOOD -> TripUtils.isMobileDiningAvailable(
                        startDate = trip.startDate,
                        endDate = trip.endDate,
                        tripDetails = tripDetails,
                        propertyInfo = propertyInfo,
                        dateResolver = dateResolver
                )

                GuestExperienceQuickActions.RESERVE_RIDE -> isReserveRideAvailable(
                        countryCode = propertyInfo.countryCode.orEmpty()
                )
                GuestExperienceQuickActions.CALL -> !TripUtils.isBrandSonder(propertyInfo)
                GuestExperienceQuickActions.CONTACT_SONDER -> isContactSonderAvailable(propertyInfo)

                else -> true
            }

    /**
     *  Determines if hotel shuttle services are available at the trip's property.
     */
    private fun isHotelShuttleSupported(): Boolean? = configModel?.let { config ->
        sharedData.propertyInfo?.propertyCode?.let {
            config.hotelShuttleTrackerProperties.contains(it, ignoreCase = true).getOrFalse()
        } == true
    }

    /**
     * Determines if we are in the correct trip state to show "Unlock Door" as a quick action.
     *
     *  @param tripDetails - this [TripDetailsModel] object contains needed mobile key status
     */
    private fun isUnlockDoorSupported(tripDetails: TripDetailsModel): Boolean =
            tripDetails.roomDetails.mobileKeyStatus == MobileKeyStatus.KEY_READY

    private fun observeWishlistForProperty(propertyCode: String) = scope.launch {
        collectWishListStatus(this, propertyCode) { isAdded ->
            isSavedProperty = isAdded
            updateWishListItem()
        }
    }

    private fun updateWishlist() = scope.launch {
        val propertyCode = sharedData.trip?.propertyCode ?: return@launch
        wishlistAnalytics.propertyHeartClicked()
        addPropertyToWishlist(propertyCode).let {
            when (it) {
                is WishListActionResult.LaunchBottomSheet -> actions.sendEvent(
                        GuestExperienceEvents.GuestExperienceNavEvents.NavigateToCreateWishlist(
                                propertyCode
                        )
                )

                is WishListActionResult.Complete -> displayWishlistConfirmationMessage(
                        it.message,
                        propertyCode
                )
            }
        }
    }

    private fun updateWishListItem() = wishListItem?.apply {
        val iconResId = if (isSavedProperty) {
            R.drawable.ic_heart_filled_10
        } else {
            R.drawable.ic_heart_outlined_10
        }

        val titleResId = if (isSavedProperty) {
            R.string.REMOVE_FROM_WISHLIST_TITLE
        } else {
            R.string.GUEST_EXPERIENCE_ADD_TO_WISHLIST_TITLE
        }

        setIcon(iconResId)
        setTitle(contentResolver.getString(titleResId))
    }

    /**
     * Sends an event to add this trip to guest's calendar.
     */
    private fun addTripToCalendar() = sharedData.trip?.let { trip ->
        val startTime = dateResolver.genericDateParse(trip.startDate)
        val endTime = dateResolver.genericDateParse(trip.endDate)

        if (startTime != null && endTime != null) {
            actions.sendEvent(
                    GuestExperienceEvents.AddToCalendar(
                            title = contentResolver.getString(
                                    R.string.STAY_CALENDAR_EVENT_TITLE,
                                    sharedData.propertyInfo?.propertyName.orEmpty()
                            ),
                            location = sharedData.propertyInfo?.fullAddress().orEmpty(),
                            startMillis = startTime.time,
                            endMillis = endTime.time
                    )
            )
        }
    }

    private fun navigateToMap() = sharedData.propertyInfo?.let { propertyInfo ->
        actions.sendEvent(
                GuestExperienceEvents.GuestExperienceNavEvents.NavigateToMap(
                        lat = propertyInfo.latitude.getOrDefault(),
                        long = propertyInfo.longitude.getOrDefault(),
                        name = propertyInfo.propertyName,
                        address = propertyInfo.fullAddress(),
                        countryCode = propertyInfo.countryCode.orEmpty()
                )
        )
    }

    private fun handleOrderFoodClick() = scope.launch {
        val trip = sharedData.trip ?: return@launch
        val tripDetails = sharedData.tripDetails ?: return@launch
        val userInfo = userInfoModel ?: return@launch

        showProgressLoader(isVisible = true)
        val mobileDiningData = tripsRepository.getMobileDiningData(
                tripDetails = tripDetails,
                currentLevelCode = sharedData.userRewards?.currentLevelCode.orEmpty(),
                customerId = userInfo.customerId,
                lastName = userInfo.lastName,
                brandCode = sharedData.propertyInfo?.brandCode.orEmpty(),
                propertyCode = trip.propertyCode,
                trip = trip,
        )
        showProgressLoader(isVisible = false)

        val mobileDiningURL = mobileDiningData.value()?.url
        val token = mobileDiningData.value()?.token
        if (mobileDiningData.isSuccess && !mobileDiningURL.isNullOrEmpty() && !token.isNullOrEmpty()) {
            actions.sendEvent(
                    GuestExperienceEvents.GuestExperienceNavEvents.NavigateToMobileDining(
                            url = mobileDiningURL,
                            token = token
                    )
            )
        } else {
            displayGenericAPIErrorToast()
        }
    }

    private fun onShareClick() = scope.launch {
        val propertyInfo = sharedData.propertyInfo ?: return@launch
        showProgressLoader(true)
        runCatching {
            tripsContentProvider.buildShareReservationDetails(
                    title = R.string.RESERVATION_SHARE_TEXT_TITLE,
                    guest = sharedData.tripDetails?.primaryGuestInfo,
                    propertyInfoModel = propertyInfo,
                    startDate = sharedData.trip?.startDate.orEmpty(),
                    endDate = sharedData.trip?.endDate.orEmpty(),
                    isBypassInterruptEnabled = featureFlagRepository.isFlagEnabled(
                            FeatureFlagEntry.MRT_BYPASS_INTERRUPT_DEEPLINK_FEATURE
                    ),
                    onSharingCallback = onSharingMessageCallback
            )
        }.onFailure {
            showProgressLoader(false)
        }
    }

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
    ).addPromotionsParams(userPromotionsModel = sharedData.promotions)

    /**
     * Toggles the visibility of the fullscreen progress loader.
     *
     * @param isVisible whether the progress loader should be visible.
     */
    private fun showProgressLoader(isVisible: Boolean) = actions.sendEvent(
            GuestExperienceEvents.DisplayFullScreenProgressLoader(isVisible = isVisible)
    )

    private fun displayGenericAPIErrorToast() = actions.sendEvent(
            GuestExperienceEvents.DisplayToast(
                    contentResolver.getString(R.string.STAY_MOBILE_DINING_UNAVAILABLE_MESSAGE),
                    true
            )
    )

    private fun displayWishlistConfirmationMessage(
            wishlistName: String,
            propertyCode: String
    ) = actions.sendEvent(
            GuestExperienceEvents.DisplayWishlistConfirmationMessage(
                    wishlistName,
                    propertyCode
            )
    )

    /**
     * Navigates to mobile key screen and triggers automatic unlock once we get there
     */
    private fun onUnlockDoorClicked() = actions.sendEvent(
            GuestExperienceEvents.GuestExperienceNavEvents.NavigateToMobileKey(
                    tripId = tripId,
                    shouldTriggerUnlock = true
            )
    )

    /**
     * Initiates showing the reserve ride bottom sheet and passes the required
     * latitude, longitude, and address for the deeplink
     */
    private fun onReserveRideClicked() {
        val propertyInfo = sharedData.propertyInfo
        val latitude: String = propertyInfo?.latitude.toString()
        val longitude: String = propertyInfo?.longitude.toString()
        val address: String = propertyInfo?.addressLine1.orEmpty()
        actions.sendEvent(
                GuestExperienceEvents.ShowRideShareBottomSheet(
                        latitude = latitude,
                        longitude = longitude,
                        address = address
                )
        )
    }

    /**
     * Navigates to the Sonder Contact page in a web view
     */
    private fun onContactSonderClicked() {
        val propertyInfo = sharedData.propertyInfo
        val propertyCode = propertyInfo?.propertyCode.orEmpty()
        actions.sendEvent(
                GuestExperienceEvents.GuestExperienceNavEvents.NavigateToWeb(
                        url = SonderUtils.createSonderSupportUrl(propertyCode).orEmpty()
                )
        )
    }

    /**
     * Determines if we should show the Reserve Ride quick action
     *
     * @param countryCode: country code of the property that is tied to the reservation
     * @return true if...
     * 1) the country code is "US" which means it is located within the USA
     * 2) Uber Reserve Feature Flag is enabled
     */
    private fun isReserveRideAvailable(countryCode: String): Boolean {
        return countryCode == StringConstants.UNITED_STATES_COUNTRY_CODE && isUberReserveEnabled
    }

    /**
     * Determines if we should show the Contact Sonder quick action
     *
     * @param propertyInfo: details about the property
     * @return true if...
     * 1) the property is a Sonder property (SN Brand Code)
     * 2) The Sonder Feature Flag is enabled
     *
     */
    private fun isContactSonderAvailable(propertyInfo: PropertyInfoModel): Boolean {
        return TripUtils.isBrandSonder(propertyInfo) && isSonderFeatureFlagEnabled
    }

    /**
     * Callback to be called after Sharing Message is built to send the event to Fragment
     */
    private val onSharingMessageCallback: (String, String, String, String) -> Unit =
            { message: String, pageName: String, _: String, emailSubject: String ->
                showProgressLoader(false)
                actions.sendEvent(
                        GuestExperienceEvents.GuestExperienceNavEvents.NavigateToShare(
                                message,
                                pageName,
                                emailSubject
                        )
                )
            }
}

data class SharedStayData(
        val trip: Trip? = null,
        val tripDetails: TripDetailsModel? = null,
        val propertyInfo: PropertyInfoModel? = null,
        val userRewards: UserRewardsModel? = null,
        val promotions: UserPromotionsModel? = null
)

interface GuestExperienceStayInfoActions : NestedVMProvider<GuestExperienceEvents> {
    fun onModifyReservationClicked()
}
