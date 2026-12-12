package com.marriott.mrt.v10.features.trips.sub_features.home.view_model

import androidx.lifecycle.viewModelScope
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_api.network.proceedOnSuccess
import com.marriott.mrt.core.extensions.getOrDefault
import com.marriott.mrt.core.push.NotificationTypes
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.core.vm.MarriottBaseViewModel
import com.marriott.mrt.v10.core.persistence.models.config.ConfigModelKeys
import com.marriott.mrt.v10.core.persistence.models.config.getFullMobileNativeAppLink
import com.marriott.mrt.v10.core.persistence.models.feature_flag.FeatureFlagEntry
import com.marriott.mrt.v10.core.persistence.models.trips.TripDetailsModel
import com.marriott.mrt.v10.core.persistence.models.trips.TripStatus
import com.marriott.mrt.v10.core.persistence.models.trips.getTripById
import com.marriott.mrt.v10.core.repositories.booking.BookingRepository
import com.marriott.mrt.v10.core.repositories.chat.ChatRepository
import com.marriott.mrt.v10.core.repositories.config.ConfigRepository
import com.marriott.mrt.v10.core.repositories.feature_flag.FeatureFlagRepository
import com.marriott.mrt.v10.core.repositories.folio.FolioRepository
import com.marriott.mrt.v10.core.repositories.mobile_key.MobileKeyRepository
import com.marriott.mrt.v10.core.repositories.nightly_upgrade.NUARepository
import com.marriott.mrt.v10.core.repositories.properties.PropertyRepository
import com.marriott.mrt.v10.core.repositories.properties.observeProperty
import com.marriott.mrt.v10.core.repositories.shared_key.SharedKeyRepository
import com.marriott.mrt.v10.core.repositories.shared_key.observeSharedKeys
import com.marriott.mrt.v10.core.repositories.trips.ReservationRepository
import com.marriott.mrt.v10.core.repositories.trips.TripsRepository
import com.marriott.mrt.v10.core.repositories.trips.observeTrips
import com.marriott.mrt.v10.core.repositories.user.UserRepository
import com.marriott.mrt.v10.core.repositories.wishlist.WishlistRepository
import com.marriott.mrt.v10.core.util.ActionableSharingUtils
import com.marriott.mrt.v10.core.util.ActionableSharingUtils.sharePropertyDetailsWithTripInfo
import com.marriott.mrt.v10.core.util.date.MRTDateResolver
import com.marriott.mrt.v10.core.util.filterTerminalValues
import com.marriott.mrt.v10.features.loyalty.actionable_sharing.view_model.ActionableShareAnalytics
import com.marriott.mrt.v10.features.trips.common.CurrentTripAction
import com.marriott.mrt.v10.features.trips.common.util.TripsContentProvider
import com.marriott.mrt.v10.features.trips.sub_features.home.view_model.adapter_model.CanceledTripsTabItem
import com.marriott.mrt.v10.features.trips.sub_features.home.view_model.adapter_model.CurrentTripsTabItem
import com.marriott.mrt.v10.features.trips.sub_features.home.view_model.adapter_model.PastTripsTabItem
import com.marriott.mrt.v10.features.trips.sub_features.home.view_model.providers.CurrentTripsTabDependencyProvider
import com.marriott.mrt.v10.features.trips.sub_features.home.view_model.providers.PastTripTabDependencyProvider
import com.marriott.mrt.v10.features.trips.sub_features.home.view_model.providers.TripDependencyProvider
import com.marriott.mrt.v10.features.trips.sub_features.mobile_key.shared_keys.view_model.SharedMobileKeyAnalytics
import com.marriott.mrt.v10.features.trips.sub_features.sonder_prearrival.TripsSonderAnalytics
import com.marriott.mrt.v10.features.wishlist.common.WishListActionResult
import com.marriott.mrt.v10.features.wishlist.common.WishListInfoActionImpl
import com.marriott.mrt.v10.features.wishlist.common.WishListInfoActions
import com.marriott.mrt.v10.features.wishlist.create_wishlist.CreateWishlistAnalytics
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.merge
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * ViewModel for Trips Screen
 */
@HiltViewModel
class TripsViewModel @Inject constructor(
        override val dateResolver: MRTDateResolver,
        override val contentResolver: MRTContentResolver,
        override val tripsRepository: TripsRepository,
        override val reservationRepository: ReservationRepository,
        override val propertyRepository: PropertyRepository,
        override val mobileKeyRepository: MobileKeyRepository,
        override val sharedKeyRepository: SharedKeyRepository,
        override val folioRepository: FolioRepository,
        override val userRepository: UserRepository,
        override val featureFlagRepository: FeatureFlagRepository,
        override val sharedKeyAnalytics: SharedMobileKeyAnalytics,
        override val configRepository: ConfigRepository,
        override val wishlistRepository: WishlistRepository,
        override val nuaRepository: NUARepository,
        override val wishlistAnalytics: CreateWishlistAnalytics,
        override val tripsContentProvider: TripsContentProvider,
        private val chatRepository: ChatRepository,
        private val bookingRepository: BookingRepository,
        private val tripsAnalytics: TripsAnalytics,
        private val sonderAnalytics: TripsSonderAnalytics,
        private val actionableShareAnalytics: ActionableShareAnalytics,
) : MarriottBaseViewModel<TripState, TripEvents>(tripsAnalytics),
        PastTripTabDependencyProvider,
        TripDependencyProvider,
        CurrentTripsTabDependencyProvider,
        ActionableSharingUtils.ActionableSharingUtilsActionsForPast,
        ActionableSharingUtils.ActionableSharingUtilsActionsForCurrent,
        WishListInfoActions by WishListInfoActionImpl(
                wishlistRepository,
                userRepository,
                contentResolver,
                featureFlagRepository
        ) {

    companion object {
        const val CURRENT_TAB_POSITION: Int = 0 // Current tab list Trips (Active, In stay)
        const val PAST_TAB_POSITION: Int = 1 // Past tab lists all Completed Stays
        const val CANCELED_TAB_POSITION: Int = 2 // Cancelled tab Cancelled trips
        const val GUEST_CHAT_SERVICE_CATEGORY_CODE: String = "1.AES" // Category code to determine availability of chat services
    }

    private val currentTripsTabItem: CurrentTripsTabItem
        get() = currentState.tripsListItems.getOrNull(CURRENT_TAB_POSITION) as CurrentTripsTabItem
    private val pastTripsTabItem: PastTripsTabItem
        get() = currentState.tripsListItems.getOrNull(PAST_TAB_POSITION) as PastTripsTabItem
    private val canceledTripsTabItem: CanceledTripsTabItem
        get() = currentState.tripsListItems.getOrNull(CANCELED_TAB_POSITION) as CanceledTripsTabItem

    private var selectedPage = CURRENT_TAB_POSITION
    private var sharedKeyToken: String? = null //SharedKey Token from Deeplink
    private var currentAnalyticsPageName: String = ""
    private var isGeFadeNavigationEnabled = false

    /**
     * Callback to be called after Sharing Message is built to send the event to Fragment
     */
    private val onSharingMessageCallback: (
            String,
            String,
            String,
            String
    ) -> Unit = { message: String, _: String, _: String, emailSubject: String ->
        sendEvent(TripEvents.NavigateToShare(message, emailSubject, currentAnalyticsPageName))
    }

    init {
        sendEvent(TripEvents.OnLoading)
        //Observe the Chat Repo for unread messages
        observeForNewChats()
        //Observe all tabs for events
        observeTripsTabEvents()
        //Fetch Feature Flag
        viewModelScope.launch {
            isGeFadeNavigationEnabled = featureFlagRepository.isFlagEnabled(
                    FeatureFlagEntry.MRT_GUEST_EXPERIENCE_FADE_ANIMATION
            )
        }
    }

    override fun buildInitialState(): TripState = TripState(
            tripsListItems = listOf(
                    CurrentTripsTabItem(
                            dependencies = this@TripsViewModel,
                            tripsContentProvider = tripsContentProvider
                    ),
                    PastTripsTabItem(
                            dependencies = this@TripsViewModel,
                            tripsContentProvider = tripsContentProvider,
                            wishlistDependency = this@TripsViewModel
                    ),
                    CanceledTripsTabItem(dependencies = this@TripsViewModel)
            ),
            chatContentDescription = contentResolver.getString(R.string.CHAT_WITH_US_TITLE)
    )


    override fun onShareClickedPast(propertyCode: String, startDate: String, endDate: String) {
        shareReservationDetailsStringPast(
                propertyCode = propertyCode,
                startDate = startDate,
                endDate = endDate
        )
    }

    override fun onShareClickedCurrent(confirmationNumber: String, propertyCode: String) {
        shareReservationDetails(confirmationNumber, propertyCode)
    }

    override fun onSaveToWishlistClicked(propertyCode: String) {
        onWishlistClicked(propertyCode)
    }

    override fun navigateToHotelDetails(propertyCode: String) {
        viewModelScope.launch {
            bookingRepository.clearBooking()
            sendEvent(TripEvents.NavigateToHotelDetails(propertyCode))
        }
    }

    /**
     * init for sharedMobileKey Notification
     */
    fun handleSharedMobileKeyNotification(
            sharedToken: String?,
            fid: String?,
            isFromPushNotification: Boolean
    ) = viewModelScope.launch {
        if (isFromPushNotification && !sharedToken.isNullOrEmpty() && !fid.isNullOrEmpty()) {
            currentTripsTabItem.setFromPushNotification()
            sharedKeyRepository.getRecipientSharedKeys()
                    .observeSharedKeys().filterTerminalValues().first().value()?.sharedKeys
                    ?.firstOrNull { it.sharedKeyToken == sharedToken }
                    ?.let {
                        val propertyInfo = propertyRepository.getPropertyInformation(propertyCode = it.propertyCode)
                                .observeProperty().filterTerminalValues().first().value(filterExpired = false)
                        sharedKeyToken = it.sharedKeyToken
                        displaySharedMobileKeyDialogs(
                                tripId = it.tripId,
                                brandCode = propertyInfo?.brandCode.orEmpty(),
                                sharedKeyFID = fid
                        )
                    }
        }
    }

    /**
     * Callback when Current, Cancelled, or Past Trips tab is selected.
     */
    fun onPageSelected(position: Int) {
        selectedPage = position
        when (position) {
            CURRENT_TAB_POSITION -> {
                wishlistAnalytics.trackingPageName = TripsPageName.CURRENT_TRIP.key
                tripsAnalytics.trackTripsPageView(TripsPageName.CURRENT_TRIP)
                currentAnalyticsPageName = TripsPageName.CURRENT_TRIP.key
            }

            PAST_TAB_POSITION -> {
                wishlistAnalytics.trackingPageName = TripsPageName.PAST_TRIP.key
                tripsAnalytics.trackTripsPageView(TripsPageName.PAST_TRIP)
                currentAnalyticsPageName = TripsPageName.PAST_TRIP.key
            }

            CANCELED_TAB_POSITION -> {
                tripsAnalytics.trackTripsPageView(TripsPageName.CANCELLED_TRIP)
                currentAnalyticsPageName = TripsPageName.CANCELLED_TRIP.key
            }
        }
    }

    /**
     * Callback when swipe-to-refresh is performed.
     */
    fun onRefresh() {
        currentState.tripsListItems.getOrNull(selectedPage)?.refresh()
        //Force Refresh to check any updates in rewards to Display Celebration Dialogs.
        userRepository.rewards.forceUpdate()
    }

    /**
     * Refresh active trips whenever a guest
     * reservation is added to the user's
     * profile
     */
    fun refreshActiveTrips() {
        sendEvent(TripEvents.OnLoading)
        currentTripsTabItem.forceRefreshActiveTrips()
    }

    /**
     * Function called by button in toolbar to navigate to conversation tab
     */
    fun onNavigateToChatConversations() = sendEvent(TripEvents.NavigateToChatConversation)

    fun handleAction(titleRes: Int?, positivePressed: Boolean?, dialogId: String?) {
        if (positivePressed != true || dialogId.isNullOrEmpty()) {
            return
        }

        when (titleRes) {
            R.string.TRIPS_MOBILE_KEY_READY_TITLE -> {
                navigateToMobileKey(
                        confirmationNumber = dialogId,
                        sharedKeyToken = sharedKeyToken.getOrDefault()
                )
            }
        }
    }

    fun handleMessage(buttonRes: Int?, buttonPressed: Boolean?) = viewModelScope.launch {
        if (buttonPressed == true) {
            when (buttonRes) {
                R.string.REPORT_A_MISSING_STAY -> {
                    configRepository.config().first().let { configModel ->
                        tripsAnalytics.trackTripsAction(
                                TripsPageName.PAST_TRIP_MISSING_STAY,
                                TripsActions.FIND_MISSING_STAY
                        )
                        processUrl(
                                url = configModel.getFullMobileNativeAppLink(
                                        key = ConfigModelKeys.KEY_MISSING_PAST_STAY_URL,
                                        contentResolver = contentResolver
                                )
                        )
                    }
                }

                R.string.RESERVATION_SEARCH_VIEW_CONTROLLER_TITLE -> {
                    sendEvent(TripEvents.NavigateToFindReservation)
                }
            }
        }
    }

    /**
     * This fun is for analytics when clicking on Popup Menu items for past trips
     */
    fun onPastTripsPopupMenuItemClickAnalytics(linkDescription: String) {
        actionableShareAnalytics.trackActionPopupMenu(TripsPageName.PAST_TRIP.key, linkDescription = linkDescription)
    }

    /**
     * This fun is for analytics when clicking on Popup Menu items for current trips
     */
    fun onCurrentTripsPopupMenuItemClickAnalytics(linkDescription: String) {
        actionableShareAnalytics.trackActionPopupMenu(TripsPageName.CURRENT_TRIP.key, linkDescription = linkDescription)
    }

    private fun processUrl(url: String) {
        sendEvent(TripEvents.NavigateToWebView(url))
    }

    private fun onWishlistClicked(propertyId: String) = viewModelScope.launch {
        if (featureFlagRepository.isFlagEnabled(FeatureFlagEntry.MRT_WISHLIST_FEATURE)) {
            wishlistAnalytics.propertyHeartClicked()

            addPropertyToWishlist(propertyId).let {
                when (it) {
                    is WishListActionResult.LaunchBottomSheet -> sendEvent(
                            TripEvents.NavigateToCreateWishList(propertyCode = propertyId)
                    )

                    is WishListActionResult.Complete -> sendEvent(
                            TripEvents.DisplayConfirmationMessage(it.message, propertyId)
                    )
                }
            }
            return@launch
        }
    }

    private fun observeTripsTabEvents() = viewModelScope.launch {
        merge(
                currentTripsTabItem.tripsTabEvents,
                pastTripsTabItem.tripsTabEvents,
                canceledTripsTabItem.tripsTabEvents
        ).collect { tabEvent ->
            when (tabEvent) {
                TripsTabEvents.OnUpdateComplete -> sendEvent(TripEvents.OnUpdate)
                TripsTabEvents.OnBookTripClicked -> navigateToSearchLocation()
                is TripsTabEvents.OnErrorEncountered -> {
                    sendEvent(TripEvents.DisplayErrorMessage(tabEvent.error))
                    sendEvent(TripEvents.OnUpdate)
                }

                is TripsTabEvents.OnBookAgainClicked -> navigateToHotelDetails(tabEvent.propertyCode)
                is CurrentTripsTabEvents -> handleCurrentTripEvents(tabEvent)
                is PastTripsTabEvents -> handlePastTripEvents(tabEvent)
            }
        }
    }

    private suspend fun handleCurrentTripEvents(currentTripEvent: CurrentTripsTabEvents) {
        when (currentTripEvent) {
            CurrentTripsTabEvents.OnActiveTripMissingClicked -> sendEvent(TripEvents.NavigateToFindReservation)
            CurrentTripsTabEvents.ScrollToShowMessageTile -> sendEvent(TripEvents.ScrollToTop)
            CurrentTripsTabEvents.OnClickMissingUpcomingTripInfo -> displayMissingUpcomingStayMessageDialogModal()
            is CurrentTripsTabEvents.OnSharedKeyHotelDetailsClicked -> sendEvent(
                    TripEvents.NavigateToHotelDetails(currentTripEvent.propertyCode)
            )

            is CurrentTripsTabEvents.OnSharedKeyClicked -> navigateToMobileKey(
                            confirmationNumber = currentTripEvent.confirmationNumber,
                            sharedKeyToken = currentTripEvent.sharedKeyToken
                    )

            is CurrentTripsTabEvents.ChatWithFrontDeskClicked -> sendEvent(
                    TripEvents.NavigateToChatMessage(currentTripEvent.confirmationNumber)
            )

            is CurrentTripsTabEvents.ServiceRequestsClicked -> sendEvent(
                    TripEvents.NavigateToServiceRequests(currentTripEvent.confirmationNumber)
            )

            is CurrentTripsTabEvents.OnSharedKeyShowIdInfoClicked -> displaySharedMobileKeyShowYourIdDialog(
                    currentTripEvent.brandCode
            )

            is CurrentTripsTabEvents.OnClickTripAlerts -> navigateToTripUpdates(currentTripEvent.confirmationNumber)
            is CurrentTripsTabEvents.CheckInClicked -> {
                sendEvent(
                        TripEvents.NavigateToCheckIn(
                                confirmationNumber = currentTripEvent.confirmationNumber,
                                pageName = TripsPageName.CURRENT_TRIP.key,
                                isRedesignEnabled = featureFlagRepository.isFlagEnabled(
                                        FeatureFlagEntry.MRT_CHECK_IN_REFRESH_FEATURE
                                ),
                        )
                )
            }

            is CurrentTripsTabEvents.UnlockDoorClicked -> navigateToMobileKey(
                    confirmationNumber = currentTripEvent.confirmationNumber,
                    shouldTriggerUnlock = true
            )

            is CurrentTripsTabEvents.CheckOutClicked -> sendEvent(
                    TripEvents.NavigateToCheckOut(currentTripEvent.confirmationNumber)
            )

            is CurrentTripsTabEvents.CurrentTripItemClicked -> {
                sendEvent(
                    TripEvents.NavigateToGuestExperience(currentTripEvent.confirmationNumber, isGeFadeNavigationEnabled)
                )
            }

            //TODO: Delete this when trip alerts ff goes live
            is CurrentTripsTabEvents.OnTripActionClicked -> {
                when (currentTripEvent.tripAction) {
                    CurrentTripAction.CHECK_IN -> sendEvent(
                            TripEvents.NavigateToCheckIn(
                                    confirmationNumber = currentTripEvent.confirmationNumber,
                                    pageName = TripsPageName.CURRENT_TRIP.key,
                                    isRedesignEnabled = featureFlagRepository.isFlagEnabled(
                                        FeatureFlagEntry.MRT_CHECK_IN_REFRESH_FEATURE
                                    )
                            )
                    )

                    CurrentTripAction.CHECK_OUT -> sendEvent(
                            TripEvents.NavigateToCheckOut(currentTripEvent.confirmationNumber)
                    )

                    CurrentTripAction.MOBILE_KEY -> navigateToMobileKey(currentTripEvent.confirmationNumber)

                    else -> {}
                }
            }

            is CurrentTripsTabEvents.OnSonderCurrentStayClicked -> {
                sonderAnalytics.trackCurrentStayClicked(
                        pageName = currentAnalyticsPageName,
                        uriLoc = TripsSonderAnalytics.Cta.URI_LOC_TRIPS_CARD
                )
                sendEvent(TripEvents.NavigateToWebView(url = currentTripEvent.url))
            }

            is CurrentTripsTabEvents.OnSonderUpcomingStayClicked -> {
                sonderAnalytics.trackUpcomingStayClicked(
                        pageName = currentAnalyticsPageName,
                        uriLoc = TripsSonderAnalytics.Cta.URI_LOC_TRIPS_CARD
                )
                sendEvent(
                    TripEvents.NavigateToPreArrivalSonderBottomSheet(
                        confirmationNumber = currentTripEvent.confirmationNumber
                    )
                )
            }
        }
    }

    fun navigateToMobileKey(
            confirmationNumber: String,
            sharedKeyToken: String? = null,
            shouldTriggerUnlock: Boolean = false
    ) {
            sendEvent(
                    TripEvents.NavigateToMobileKey(
                            confirmationNumber = confirmationNumber,
                            sharedKeyToken = sharedKeyToken,
                            shouldTriggerUnlock = shouldTriggerUnlock
                    )
            )
    }

    private suspend fun handlePastTripEvents(pastTripsTabEvents: PastTripsTabEvents) {
        when (pastTripsTabEvents) {
            PastTripsTabEvents.OnClickMissingPastStayInfo -> displayMissingPastStayMessageDialogModal()
            is PastTripsTabEvents.PropertyClicked -> navigateToHotelDetails(pastTripsTabEvents.propertyCode)
            is PastTripsTabEvents.HotelBillClicked -> {
                sendEvent(
                        TripEvents.NavigateToHotelBill(
                                startDate = pastTripsTabEvents.startDate,
                                endDate = pastTripsTabEvents.endDate,
                                propertyCode = pastTripsTabEvents.propertyCode
                        )
                )
            }

            is PastTripsTabEvents.HotelBillUnavailable -> navigateToHotelBillUnavailable(
                    propertyName = pastTripsTabEvents.propertyName,
                    phoneNumber = pastTripsTabEvents.phoneNumber,
                    brandCode = pastTripsTabEvents.brandCode,
                    endDate = pastTripsTabEvents.endDate
            )

            is PastTripsTabEvents.DisplayConfirmationMessage -> displayWishlistConfirmationMessage(
                    pastTripsTabEvents.defaultWishList,
                    pastTripsTabEvents.propertyId
            )

            is PastTripsTabEvents.NavigateToCreateWishList -> sendEvent(
                    TripEvents.NavigateToCreateWishList(propertyCode = pastTripsTabEvents.propertyCode)
            )

        }
    }

    private suspend fun displayWishlistConfirmationMessage(message: String, propertyId: String) {
        val primaryImageUrl = propertyRepository.getPropertyInformation(propertyId)
                .observeProperty()
                .filterTerminalValues()
                .first()
                .value()?.getPrimaryImage()?.imageUrl.orEmpty()
        sendEvent(TripEvents.DisplayConfirmationMessage(message, propertyId, primaryImageUrl))
    }

    private fun observeForNewChats() = viewModelScope.launch {
        chatRepository.observeUnreadMessages().distinctUntilChanged().collect {
            updateState {
                val chatCD = if (it) {
                    contentResolver.getString(R.string.CHAT_ADA_NEW_MESSAGE)
                } else {
                    contentResolver.getString(R.string.CHAT_WITH_US_TITLE)
                }
                copy(newChat = it, chatContentDescription = chatCD)
            }
        }
    }

    private fun navigateToTripUpdates(confirmationNumber: String) {
        tripsAnalytics.trackTripsAction(TripsPageName.CURRENT_TRIP, TripsActions.TRIP_UPDATES)
        sendEvent(TripEvents.NavigateToTripAlerts(confirmationNumber))
    }

    private fun navigateToSearchLocation() = viewModelScope.launch {
        val isMGPRedesignLocationSearchEnabled = featureFlagRepository.isFlagEnabled(
            FeatureFlagEntry.MGP_SEARCH_LOCATION_REDESIGN
        )
        bookingRepository.clearBooking()
        sendEvent(TripEvents.NavigateToBookSearchLocation(isMGPRedesignLocationSearchEnabled))
    }

    private fun navigateToHotelBillUnavailable(
            propertyName: String,
            phoneNumber: String,
            brandCode: String,
            endDate: String
    ) = sendEvent(
            TripEvents.NavigateToHotelBillUnavailable(
                    propertyName = propertyName,
                    phoneNumber = phoneNumber,
                    brandCode = brandCode,
                    endDate = endDate
            )
    )

    /**
     * This function displays Shared Mobile key "Show your Id" dialog
     */
    private fun displaySharedMobileKeyShowYourIdDialog(brandCode: String) = sendEvent(
            TripEvents.NavigateToActionDialog(
                    icon = R.drawable.ic_identification_10,
                    title = R.string.TRIPS_SHOW_YOUR_ID_TITLE,
                    subtitle = R.string.TRIPS_SHOW_YOUR_ID_SUBTITLE,
                    button = R.string.GOT_IT,
                    brandCode = brandCode
            )
    )

    /**
     * This function displays Shared Mobile key "Mobile Key Ready" dialog
     */
    private fun displaySharedMobileKeyReadyDialog(confirmationNumber: String, brandCode: String) = sendEvent(
            TripEvents.NavigateToActionDialog(
                    icon = R.drawable.ic_mobile_key_10,
                    title = R.string.TRIPS_MOBILE_KEY_READY_TITLE,
                    subtitle = R.string.TRIPS_MOBILE_KEY_READY_SUBTITLE,
                    button = R.string.TRIPS_VIEW_MOBILE_KEY_BUTTON_TITLE,
                    dialogId = confirmationNumber,
                    brandCode = brandCode
            )
    )

    /**
     * This function displays a message dialog modal for missing a past stay.
     */
    private fun displayMissingUpcomingStayMessageDialogModal() {
        sendEvent(
                TripEvents.DisplayMessageModalWithButton(
                        titleRes = R.string.TRIPS_MISSING_A_TRIP_LABEL,
                        bodyRes = R.string.TRIPS_NOT_LISTED,
                        detailResList = listOf(
                                R.string.TRIPS_NOT_LISTED_NOT_SIGNED_IN,
                                R.string.TRIPS_NOT_LISTED_THIRD_PARTY_SITE
                        ),
                        buttonRes = R.string.RESERVATION_SEARCH_VIEW_CONTROLLER_TITLE
                )
        )
    }

    /**
     * This function displays a message dialog modal for missing a past stay.
     */
    private fun displayMissingPastStayMessageDialogModal() {
        tripsAnalytics.trackTripsPageView(TripsPageName.PAST_TRIP_MISSING_STAY)
        sendEvent(
                TripEvents.DisplayMessageModal(
                        titleRes = R.string.TRIPS_MISSING_A_PAST_STAY,
                        bodyRes = R.string.MISSING_TRIP_HAPPY_TO_HELP,
                        detailResList = listOf(
                                R.string.PAST_STAY_TWO_WEEK_APPEAR,
                                R.string.PAST_STAY_POINTS_EARNING_STAYS_TWELVE_MONTHS,
                                R.string.BOOKING_CONDITIONS_NOT_ELIGIBLE_FOR_POINTS
                        ),
                        buttonRes = R.string.REPORT_A_MISSING_STAY
                )
        )
    }

    /**
     * This function will show the correct dialog as provided by mobile key notification
     */
    private fun displaySharedMobileKeyDialogs(tripId: String, brandCode: String, sharedKeyFID: String) =
            when (NotificationTypes.getNotificationType(sharedKeyFID)) {
                NotificationTypes.SharedMobileKeyIdRequiredNotification -> {
                    displaySharedMobileKeyShowYourIdDialog(brandCode)
                }

                NotificationTypes.SharedMobileKeyReadyNotification -> {
                    displaySharedMobileKeyReadyDialog(tripId, brandCode)
                }

                else -> {}
            }

    /**
     * On Click of share option in popup menu, Getting hotel detail uri and property info.
     * Retrieves the [TripDetailsModel] for the reservation we are trying to view.
     */
    private fun shareReservationDetails(confirmationNumber: String, propertyCode: String) = viewModelScope.launch {
        val activeTripsDeferred = async {
            tripsRepository.getTrips(status = TripStatus.ACTIVE).observeTrips()
                    .filterTerminalValues().first()
        }

        val propertyInfoDeferred = async {
            propertyRepository.getPropertyInformation(propertyCode = propertyCode)
                    .observeProperty().filterTerminalValues().first()
        }

        proceedOnSuccess(
                activeTripsDeferred.await(),
                propertyInfoDeferred.await(),
                onSuccessCallback = { activeTrips, propertyInfo ->
                    val selectedTrip = activeTrips.getTripById(confirmationNumber)
                    sharePropertyDetailsWithTripInfo(
                            propertyInfoModel = propertyInfo,
                            startDate = selectedTrip?.startDate.orEmpty(),
                            endDate = selectedTrip?.endDate.orEmpty(),
                            isBypassInterruptEnabled = featureFlagRepository.isFlagEnabled(
                                    FeatureFlagEntry.MRT_BYPASS_INTERRUPT_DEEPLINK_FEATURE
                            ),
                            onSharingCallback = onSharingMessageCallback,
                            contentResolver = contentResolver,
                            dateResolver = dateResolver
                    )
                },
                onFailureCallback = {
                    sendEvent(
                            TripEvents.DisplayErrorMessage(
                                    contentResolver.getString(R.string.API_ERROR_API_IS_DOWN_MESSAGE)
                            )
                    )
                }
        )
        tripsAnalytics.trackTripsAction(TripsPageName.CURRENT_TRIP, TripsActions.SHARE_CURRENT)
    }

    private fun shareReservationDetailsStringPast(propertyCode: String, startDate: String, endDate: String) = viewModelScope.launch {
        propertyRepository.getPropertyInformation(propertyCode = propertyCode)
                .observeProperty().filterTerminalValues().first().value()?.let {
                    sharePropertyDetailsWithTripInfo(
                            propertyInfoModel = it,
                            startDate = startDate,
                            endDate = endDate,
                            isBypassInterruptEnabled = featureFlagRepository.isFlagEnabled(
                                    FeatureFlagEntry.MRT_BYPASS_INTERRUPT_DEEPLINK_FEATURE
                            ),
                            onSharingCallback = onSharingMessageCallback,
                            contentResolver = contentResolver,
                            dateResolver = dateResolver
                    )
                }
        tripsAnalytics.trackTripsAction(TripsPageName.PAST_TRIP, TripsActions.SHARE_PAST)
    }

}
