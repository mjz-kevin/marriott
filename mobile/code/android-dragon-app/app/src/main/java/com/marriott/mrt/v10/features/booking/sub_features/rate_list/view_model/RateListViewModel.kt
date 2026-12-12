package com.marriott.mrt.v10.features.booking.sub_features.rate_list.view_model

import androidx.lifecycle.viewModelScope
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.HotelRoomRateRestrictedType
import com.marriott.mrt.bonvoy_components.core.MarriottBaseComposeViewModel
import com.marriott.mrt.core.extensions.getOrDefault
import com.marriott.mrt.core.extensions.zeroOrNegativeToNull
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.core.util.AuthManager
import com.marriott.mrt.core.util.AuthStatus
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter.CrashReporterConstants.PROPERTY_TIMER_PRIMARY_CONTENT_LOAD
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter.CrashReporterConstants.RateListScreen.TRANSACTION
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter.CrashReporterConstants.TRANSACTION_CANCELLED
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter.CrashReporterConstants.TRANSACTION_COMPLETED
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter.CrashReporterConstants.TRANSACTION_FAILED
import com.marriott.mrt.v10.core.persistence.models.booking.BookingModel
import com.marriott.mrt.v10.core.persistence.models.feature_flag.FeatureFlagEntry
import com.marriott.mrt.v10.core.persistence.models.reservation.NonRoomProduct
import com.marriott.mrt.v10.core.persistence.models.room_product.RateProduct
import com.marriott.mrt.v10.core.persistence.models.room_product.RoomProductModel
import com.marriott.mrt.v10.core.persistence.models.rooms_rates.RoomTypeLowestRate
import com.marriott.mrt.v10.core.repositories.accertify.AccertifyRepository
import com.marriott.mrt.v10.core.repositories.booking.BookingRepository
import com.marriott.mrt.v10.core.repositories.config.ConfigRepository
import com.marriott.mrt.v10.core.repositories.feature_flag.FeatureFlagRepository
import com.marriott.mrt.v10.core.repositories.products.ProductsRepository
import com.marriott.mrt.v10.core.repositories.properties.PropertyRepository
import com.marriott.mrt.v10.core.repositories.properties.observeProperty
import com.marriott.mrt.v10.core.repositories.user.UserRepository
import com.marriott.mrt.v10.core.util.CrashReporterUtils.getSearchDataForRateListMoment
import com.marriott.mrt.v10.core.util.filterTerminalValues
import com.marriott.mrt.v10.features.booking.common.DTTBookingUtils
import com.marriott.mrt.v10.features.booking.common.RateNavEvent
import com.marriott.mrt.v10.features.booking.common.RateTypeCode
import com.marriott.mrt.v10.features.booking.common.RateTypeCode.CODE_GROUP
import com.marriott.mrt.v10.features.booking.common.RateTypeCode.CODE_PACKAGES
import com.marriott.mrt.v10.features.booking.common.RateTypeCode.CODE_PREPAY
import com.marriott.mrt.v10.features.booking.common.RateTypeCode.CODE_REDEMPTION
import com.marriott.mrt.v10.features.booking.common.RateTypeCode.CODE_SPECIAL
import com.marriott.mrt.v10.features.booking.common.RateTypeCode.CODE_STANDARD
import com.marriott.mrt.v10.features.booking.common.RateTypeCode.PACKAGE_RATES
import com.marriott.mrt.v10.features.booking.common.RewardsMessageActions
import com.marriott.mrt.v10.features.booking.common.RewardsMessageUtils
import com.marriott.mrt.v10.features.booking.common.RoomRateUtils
import com.marriott.mrt.v10.features.booking.sub_features.rate_list.view.adapter_items.RateCardItem
import com.marriott.mrt.v10.features.booking.sub_features.rate_list.view.adapter_items.RateListBestRateMessageItem
import com.marriott.mrt.v10.features.booking.sub_features.rate_list.view.adapter_items.RateListComposeItem
import com.marriott.mrt.v10.features.booking.sub_features.rate_list.view.adapter_items.RateListPointsAndFNAListItem
import com.marriott.mrt.v10.features.booking.sub_features.rate_list.view.adapter_items.RateTypeSectionListItem
import com.marriott.mrt.v10.features.booking.sub_features.rate_list.view.adapter_items.RateTypeSectionListSkeletonItem
import com.marriott.mrt.v10.features.booking.sub_features.rate_list.view.adapter_items.TaxesAndFeesToggleItem
import com.marriott.mrt.v10.ui.common.recycler_view.adapter_model.RoomGalleryTileComposeItem
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChangedBy
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.text.DecimalFormat
import javax.inject.Inject

@HiltViewModel
class RateListViewModel @Inject constructor(
        override val productsRepository: ProductsRepository,
        private val accertifyRepository: AccertifyRepository,
        private val authManager: AuthManager,
        private val userRepository: UserRepository,
        private val configRepository: ConfigRepository,
        private val featureFlagRepository: FeatureFlagRepository,
        private val bookingRepository: BookingRepository,
        private val propertyRepository: PropertyRepository,
        private val contentResolver: MRTContentResolver,
        private val analytics: RateListAnalytics,
        private val tracker: RateListTracker,
        private val roomRateUtils: RoomRateUtils,
        private val dttBookingUtils: DTTBookingUtils
) : MarriottBaseComposeViewModel<RateListState, RateListEvents, RateListIntent>(analytics),
    RateListDependencyProvider,
    RewardsMessageActions by RewardsMessageUtils(
            authManager,
            userRepository,
            bookingRepository,
            featureFlagRepository,
            configRepository
    ) {

    companion object {
        const val POSITION_POINTS_AND_FNAS = 0
    }

    /**
     * allows us to differentiate QRV member rate and standard member rate
     * QRV member rate should navigate back to Room List post sign in
     */
    private var isQrvMemberRateSignIn = false

    private var isAuthenticated: Boolean = false
    private val bookingFlow = bookingRepository.booking()
    private var roomType: String? = null
    private var isFullPrice = false
    private var mandatoryFeeLabel: String? = null

    private val decimalFormatter by lazy {
        DecimalFormat(contentResolver.getString(R.string.DECIMAL_FORMAT_BIG_NUMBERS))
    }

    init {
        viewModelScope.launch {
            // unused but attempting init a screen before it's needed
            accertifyRepository.initializeAccertifySDK()

            async { qrvMemberRateSignIn() }
        }
        processPhotos()
        updateRatesDisplayed()
    }

    override fun processIntent(intent: RateListIntent) {
        when (intent) {
            RateListIntent.OnBackClicked -> onBackClicked()
            is RateListIntent.OnGalleryImageClicked -> onGalleryImageClicked(intent.item)
            is RateListIntent.OnCurrentImageNoChanged -> updateCurrentImageNo(intent.currentImageIndex)
            is RateListIntent.OnTaxesAndFeesToggleChanged -> onToggleChanged(intent.isToggled)
            is RateListIntent.OnPointsAndFNAClicked -> onPointsAndFNAClicked()
            is RateListIntent.OnRateSelected -> onRateSelected(intent.rateCardItem)
            is RateListIntent.OnRateDetailsSelected -> onRateDetailsSelected(intent.rateId)
            is RateListIntent.OnRoomDetailsClicked -> onRoomDetailsClicked()
        }
    }

    private suspend fun qrvMemberRateSignIn() {
        authManager.signInStatusFlow.collectLatest {
            // using AuthStatus.UserSignedIn because we need to wait for SignInDialog to close
            // before navigating back
            if (it is AuthStatus.UserSignedIn && isQrvMemberRateSignIn) {
                isQrvMemberRateSignIn = false
                sendEvent(RateListEvents.NavigateToRoomListAndRefreshRates)
                return@collectLatest
            }
        }
    }

    override fun buildInitialState(): RateListState = RateListState(
            rateCardListItems = listOf(
                RateTypeSectionListSkeletonItem()
            )
    )

    private fun onRateDetailsSelected(rateId: String) {
        viewModelScope.launch {
            saveRate(rateId)
            analytics.trackRateDetailsState()
            sendEvent(RateListEvents.NavigateToRateDetails)
        }
    }

    private fun onRateSelected(rateCardItem: RateCardItem) {
        viewModelScope.launch {
            var nonRoomProducts = emptyList<NonRoomProduct>()
            val bookingModel = bookingRepository.booking().first()
            if (featureFlagRepository.isFlagEnabled(FeatureFlagEntry.ROOM_RATE_NON_ROOM_PRODUCTS)) {
                nonRoomProducts = if (dttBookingUtils.isNRPEligible(
                            bookingModel.propertyCode.orEmpty(),
                            bookingModel.search.numberOfRooms,
                            bookingModel.reservation.isExistingReservation(),
                            bookingModel.search.isGroupEventSearch
                    )
                ) {
                    sendEvent(RateListEvents.DisplayFullScreenProgressLoader(true))
                    val list = roomRateUtils.getNonRoomProductAddOns(
                            productId = rateCardItem.rateId,
                            propertyId = bookingModel.propertyCode.orEmpty()
                    )
                    sendEvent(RateListEvents.DisplayFullScreenProgressLoader(false))
                    list
                } else {
                    emptyList()
                }
            }

            when (
                roomRateUtils.getOnRateSelectedNavEvent(
                        rateCardItem.isMemberRate,
                        rateCardItem.isPointsRate,
                        rateCardItem.totalPointsRate,
                        nonRoomProducts,
                        rateCardItem.qualifiedRateRestriction
                )
            ) {
                RateNavEvent.NAVIGATE_TO_MEMBER_RATE -> sendEvent(RateListEvents.NavigateToMemberRate())

                RateNavEvent.NAVIGATE_TO_QRV_MEMBER_RATE -> {
                    isQrvMemberRateSignIn = true
                    sendEvent(RateListEvents.NavigateToMemberRate(isQrvMemberRateSignIn))
                }

                RateNavEvent.NAVIGATE_TO_QRV_EXPLORE_RATE_VERIFICATION_PAGE -> sendEvent(
                    RateListEvents.NavigateToQrvRateVerification(HotelRoomRateRestrictedType.EXPLORE)
                )

                RateNavEvent.NAVIGATE_TO_QRV_CORPORATE_RATE_VERIFICATION_PAGE -> sendEvent(
                    RateListEvents.NavigateToQrvRateVerification(HotelRoomRateRestrictedType.CORPORATE)
                )

                RateNavEvent.NAVIGATE_TO_REVIEW_RESERVATION -> {
                    saveRateAndNavigate(rateCardItem.rateId)
                }

                RateNavEvent.NAVIGATE_TO_CUSTOMIZE_YOUR_STAY -> {
                    saveRate(rateCardItem.rateId)
                    sendEvent(RateListEvents.NavigateToCustomizeYourStay)
                }

                RateNavEvent.NAVIGATE_TO_WEB -> {
                    showPopupToContinueBookingInBrowser()
                }
            }
        }
        tracker.trackRateSelected()
    }

    override fun onCleared() {
        super.onCleared()
        CrashReporter.endTransactionTimerProperty(TRANSACTION, PROPERTY_TIMER_PRIMARY_CONTENT_LOAD)
        endEmbraceMoment(TRANSACTION_CANCELLED)
    }

    private fun onToggleChanged(isToggled: Boolean) {
        viewModelScope.launch {
            analytics.trackTaxFeeSelection()
            bookingRepository.updateSearch { copy(includeTaxesAndFees = isToggled) }
            currentState.rateCardListItems.forEach {
                if (it is RateTypeSectionListItem) {
                    it.rateCardList.filterIsInstance<RateCardItem>().forEach { rateCardItem ->
                        rateCardItem.setPrice(isToggled)
                    }
                }
            }
        }
    }

    private fun onPointsAndFNAClicked() {
        sendEvent(RateListEvents.NavigateToFreeNightAwardsInfo)
    }

    /**
     * Sends user to the full image view screen
     */
    private fun onGalleryImageClicked(item: RoomGalleryTileComposeItem) {
        analytics.trackGalleryState()
        sendEvent(
                RateListEvents.NavigateToPhotoFragment(
                        category = roomType,
                        imageUrl = item.imageURL
                )
        )
    }

    fun startEmbraceMoment() {
        CrashReporter.startTransaction(tag = TRANSACTION)
        CrashReporter.startTransactionTimerProperty(
                TRANSACTION,
                PROPERTY_TIMER_PRIMARY_CONTENT_LOAD
        )
    }

    /**
     * When review reservation has an error, navigate user back to roomList
     */
    fun reservationErrorNavigateBack() {
        viewModelScope.launch {
            sendEvent(RateListEvents.NavigateBack)
        }
    }

    /**
     * Sends user back to the room list screen
     */
    private fun onBackClicked() = sendEvent(RateListEvents.NavigateBack)

    /**
     * Sends user to the room details screen
     */
     private fun onRoomDetailsClicked() = viewModelScope.launch {
        val selectedRoomType = bookingFlow.first().roomRate.selectedRoom
        bookingRepository.updateRoomRate {
            // just put it in the BookingModel for viewing Room Details screen
            copy(selectedRate = selectedRoomType?.roomProducts?.firstOrNull())
        }
        analytics.trackRoomDetailsState()
        sendEvent(RateListEvents.NavigateToRoomDetails)
    }

    /**
     * updates current image index for carousel indicator & total counts.
     */
    fun updateCurrentImageNo(currentImageIndex: Int) = updateState {
        copy(
                currentImageNo = currentImageIndex + 1
        )
    }

    fun openBrowserAndContinueBookingInBrowser() {
        viewModelScope.launch {
            sendEvent(
                    RateListEvents.CompleteBookingInBrowser(
                            roomRateUtils.getDeepLinkURL()
                    )
            )
        }
    }

    private suspend fun saveRateAndNavigate(rateId: String) {
        saveRate(rateId)
        bookingRepository.saveToDisk(bookingRepository.booking().first())
        analytics.trackRatesSelectionState()
        endEmbraceMoment(TRANSACTION_COMPLETED)
        sendEvent(RateListEvents.NavigateToReviewReservation)
    }

    /**
     * Method for processing and displaying all the rates.
     * Triggers the flow on change in the user authentication status.
     *
     * Also rebuilds the UI if the [booking.roomRate.highlightStandardRates] is changed,
     * in order to feature Standard Rates section higher on the screen when ON.
     */
    private fun updateRatesDisplayed() {
        viewModelScope.launch {
            combine(
                    authManager.customerIdFlow,
                    bookingFlow.distinctUntilChangedBy { it.roomRate.highlightStandardRates }
            ) { customerId, booking ->
                isAuthenticated = customerId.isNotEmpty()
                booking
            }.collectLatest {
                processRateListInfo(it)
            }
        }
    }

    /**
     * Method for processing and displaying selected room rates.
     */
    private fun processRateListInfo(booking: BookingModel) = viewModelScope.launch {
        booking.roomRate.selectedRoom?.let { roomType ->
            val roomProducts: List<RoomProductModel> = roomType.roomProducts
            val clusterCode = booking.search.area.offer?.clusterCode.orEmpty()
            val rewardsInfo = getPointsAndFNAListItem()
            isFullPrice = booking.search.includeTaxesAndFees
            mandatoryFeeLabel =
                    roomType.dailyMandatoryFeeRate?.let { roomRateUtils.getMandatoryFeeLabel(it) }

            val roomName = roomProducts.firstOrNull()?.roomDescription.orEmpty()
            val roomNameContentDescription = "$roomName, ${
                contentResolver.getString(R.string.ROOM_DETAILS_HEADER)
            }"

            val rateCardList = roomProducts
                    // Removes unwanted rates
                    .filterRates()
                    // Gives map of section headers and corresponding rates
                    .groupBy {
                        getCategory(
                                rateCategoryCode = it.rateCategoryCode.orEmpty(),
                                clusterCode = clusterCode,
                                isGroupBooking = booking.search.isGroupEventSearch
                        )
                    }
                    // Builds rate section with sorted price cards
                    .buildRateSections(
                            booking = booking,
                            roomTypeLowestRate = roomType,
                    )
                    //Sort Sections
                    .sortSections(
                            includeTaxesAndFees = booking.search.includeTaxesAndFees,
                            highlightStandardRates = booking.roomRate.highlightStandardRates
                    )
                    // Adds the points & fna data
                    .apply { rewardsInfo?.let { addUserRewardsInfo(it) } }

            val rateCardListItems = mutableListOf<RateListComposeItem>().apply {
                if (rateCardList.isNotEmpty()) {
                    add(
                            TaxesAndFeesToggleItem(
                                    isFullPrice, contentResolver
                            )
                    )
                    addAll(rateCardList)
                    add(RateListBestRateMessageItem())
                }
            }
            updateState {
                copy(
                    roomName = roomName,
                    rateCardListItems = rateCardListItems,
                    isLoading = false,
                    roomNameContentDescription = roomNameContentDescription
                )
            }
            CrashReporter.endTransactionTimerProperty(
                    TRANSACTION, PROPERTY_TIMER_PRIMARY_CONTENT_LOAD
            )
        } ?: run {
            endEmbraceMoment(TRANSACTION_FAILED)
            sendEvent(RateListEvents.NavigateBack)
        }
    }

    private fun endEmbraceMoment(endReason: String) = viewModelScope.launch {
        val properties = bookingFlow.first().getSearchDataForRateListMoment(
                getRatesCount(),
                mandatoryFeeLabel
        )
        CrashReporter.endTransaction(TRANSACTION, endReason, properties)
    }

    /**
     * Method for integrating the points and fna information with redemption rates section header
     * if there is any, else it will be displayed as a separate tile item.
     * When the user is not searching with points or not signed in, we hide the rewards info.
     */
    private fun MutableList<RateListComposeItem>.addUserRewardsInfo(
            rewardsInfo: RateListPointsAndFNAListItem
    ): List<RateListComposeItem> {
        filterIsInstance<RateTypeSectionListItem>().firstOrNull {
            it.rateCategory == RateType.POINTS_MORE
        }?.let { pointsSection ->
            // add the user rewards balance UI to the top of the Points & More section under the header
            this[indexOf(pointsSection)] = pointsSection.copy(
                    rateCardList = pointsSection.rateCardList.toMutableList().apply {
                        add(POSITION_POINTS_AND_FNAS, rewardsInfo)
                    }
            )
        } ?: run {
            // points section doesn't exist because no points rates were returned
            // add empty section just displaying user rewards balance UI
            add(POSITION_POINTS_AND_FNAS, rewardsInfo.copy(headerVisible = true))
        }
        return this
    }

    /**
     * Method filters all the unwanted rates before processing.
     * Ex: non member rates
     */
    private fun List<RoomProductModel>.filterRates(): List<RoomProductModel> = map { room ->
        val isStandardOrPrepayRoom = room.isStandardRatesRoom() || room.isPrepayRoom()
        val displayOnlyMemberRates = isAuthenticated &&
                isStandardOrPrepayRoom && room.productRates.any { it.isMembersOnly }

        if (displayOnlyMemberRates) {
            room.copy(productRates = room.productRates.filter { it.isMembersOnly })
        } else {
            room
        }
    }

    /**
     * Gives formatted section header for the rate category code.
     */
    private fun getCategory(
            rateCategoryCode: String,
            clusterCode: String,
            isGroupBooking: Boolean
    ): RateType = when {
        isGroupBooking -> CODE_GROUP
        clusterCode == rateCategoryCode -> rateCategoryCode
        rateCategoryCode in PACKAGE_RATES -> CODE_PACKAGES
        RateTypeCode.isInAllRedemptionRates(rateCategoryCode) -> CODE_REDEMPTION
        RateTypeCode.isSpecialCategory(rateCategoryCode) -> CODE_SPECIAL
        else -> rateCategoryCode
    }.let { category ->
        mapCategory(category, clusterCode)
    }

    /**
     * Maps categoryCode to Rate Section Header
     */
    private fun mapCategory(categoryCode: String, offerClusterCode: String): RateType {
        return when (categoryCode) {
            offerClusterCode -> RateType.OFFERS
            CODE_REDEMPTION -> RateType.POINTS_MORE
            CODE_STANDARD -> RateType.STANDARD
            CODE_PREPAY -> RateType.PREPAY
            CODE_PACKAGES -> RateType.PACKAGE
            CODE_GROUP -> RateType.GROUP
            else -> RateType.SPECIAL
        }
    }

    private fun processPhotos() = viewModelScope.launch {
        val bookingModel = bookingFlow.first()
        roomType = bookingModel.roomRate.selectedRoom?.roomTypeId
        val propertyCode = bookingModel.search.area.property?.propertyCode.orEmpty()
        analytics.trackState(propertyCode, bookingModel)

        val photos = propertyRepository.getMedia(propertyCode).observeProperty()
                .filterTerminalValues().first().value()

        val matchedPhotos = roomType?.let { photos?.findImagesByRoomType(it) }.orEmpty()
        val currentImageNo = if (matchedPhotos.isNotEmpty()) 1 else null

        val galleryTiles = matchedPhotos.mapIndexed { position, model ->
            RoomRateUtils.imageToGalleryComposeTile(
                    model,
                    position,
                    matchedPhotos.size,
                    propertyCode
            )
        }.ifEmpty {
            listOf(RoomGalleryTileComposeItem(""))
        }

        updateState {
            copy(
                    currentImageNo = currentImageNo,
                    galleryTileItems = galleryTiles
            )
        }
    }

    /**
     * Sort the sections on RateList
     * 1. Standard (if the Standard rates only chip is enabled)
     * 2. Offer
     * 3. Points
     * 4. Lowest Price
     */
    private fun MutableList<RateTypeSectionListItem>.sortSections(
            includeTaxesAndFees: Boolean,
            highlightStandardRates: Boolean
    ): MutableList<RateListComposeItem> = sortedBy {
        when (it.rateCategory) {
            // Standard (if highlighted) -> Offers -> Points -> THEN Sorted by lowest rate
            RateType.STANDARD -> {
                if (highlightStandardRates) { // only bump Standard to the top if highlight turned on
                    RateType.STANDARD.prioritySectionDisplayOrder?.plus(Double.MIN_VALUE)
                } else {
                    it.roomTypeLowestRate.getLowestCashOnlyPrice(includeTaxesAndFees)
                }
            }

            RateType.OFFERS -> {
                RateType.OFFERS.prioritySectionDisplayOrder?.plus(Double.MIN_VALUE)
            }

            RateType.POINTS_MORE -> {
                RateType.POINTS_MORE.prioritySectionDisplayOrder?.plus(Double.MIN_VALUE)
            }

            else -> {
                // everything else sorted by Lowest Rate Ascending
                it.roomTypeLowestRate.getLowestCashOnlyPrice(includeTaxesAndFees)
            }
        }.getOrDefault()
    }.toMutableList()

    /**
     * Builder for Rate Type Section Item
     * Maps all the available rates to the RateCardItem for a specific rate category
     */
    private suspend fun Map<RateType, List<RoomProductModel>>.buildRateSections(
            booking: BookingModel,
            roomTypeLowestRate: RoomTypeLowestRate,
    ): MutableList<RateTypeSectionListItem> = map { roomTypes ->
        val isMarshaGroupBooking = bookingFlow.first().search.isGroupEventSearch && !booking.isACRS
        val isShowGrandTotal = booking.search.isMultiNight() || booking.isMultiRoom()

        RateTypeSectionListItem(
            booking = booking,
            rateCategory = roomTypes.key,
            analytics = analytics,
            expandButtonLabel = roomTypes.getExpandLabel(),
            roomTypeLowestRate = roomTypeLowestRate,
            rateCardList = roomTypes.value.getSortedRates().map { rate ->
                val priceData = roomRateUtils.getPriceData(
                    rateProduct = rate,
                    mandatoryFeeLabel = mandatoryFeeLabel,
                    isShowGrandTotal = isShowGrandTotal
                )
                val cancellationLabel = rate.getCancellationLabel(isMarshaGroupBooking)
                val mandatoryFee =
                    if (rate.taxesFeesRate.dailyMandatoryFees?.originValue.getOrDefault() > 0) mandatoryFeeLabel else null
                RateCardItem(
                    rate = rate,
                    priceData = priceData,
                    rateCategory = roomTypes.key,
                    cancellationLabel = cancellationLabel,
                    mandatoryFeeLabel = mandatoryFee,
                    isFullPrice = isFullPrice,
                    roomRateUtils = roomRateUtils,
                    rateDetailsLabel = contentResolver.getString(R.string.RATE_TYPE),
                    isMarshaGroupBooking = isMarshaGroupBooking,
                    dependencies = this@RateListViewModel,
                    qualifiedRateRestriction = rate.qualifiedRateRestriction,
                )
            }
        )
    }.toMutableList()

    /**
     * @return the number of available rates.
     */
    private fun getRatesCount(): Int = currentState.rateCardListItems
            .filterIsInstance<RateTypeSectionListItem>().sumOf { it.rateCardList.size }

    /**
     * Returns pair of expand/collapse labels when there is more than 2 rates in a section.
     * For offers category we don't need the `Rate` text in label.
     */
    private fun Map.Entry<RateType?, List<RoomProductModel>>.getExpandLabel(): Pair<String, String>? {
        val numRates = value.sumOf { it.productRates.size }
        val rateTitle = key?.let { contentResolver.getString(it.label) }.orEmpty()
        return if (numRates > 2) {
            val expandBaseLabel = Pair(
                    contentResolver.getString(
                            R.string.RATE_SECTION_SHOW_LABEL,
                            (numRates - 2),
                            rateTitle
                    ),
                    contentResolver.getString(
                            R.string.RATE_SECTION_HIDE_LABEL,
                            (numRates - 2),
                            rateTitle
                    )
            )
            val expandRateLabel = if (key != RateType.OFFERS) {
                contentResolver.getString(R.string.RATE_LABEL)
            } else {
                null
            }

            expandRateLabel?.let {
                expandBaseLabel.copy(
                        first = "${expandBaseLabel.first} $it",
                        second = "${expandBaseLabel.second} $it",
                )
            } ?: expandBaseLabel
        } else {
            null
        }
    }

    /**
     * Converts all Room Models of a rate category to a sorted list of rates.
     */
    private fun List<RoomProductModel>.getSortedRates(): List<RateProduct> = flatMap {
        it.productRates
    }.sortedBy {
        it.grandTotalPointsRate?.points?.zeroOrNegativeToNull()
                ?: it.grandTotalRate?.originValue?.toInt()
    }

    /**
     * Converts the cancellation data to display format.
     */
    private fun RateProduct.getCancellationLabel(isMarshaGroupBooking: Boolean): String? =
        roomRateUtils.getCancellationInfoIfEligible(
            dateString = freeCancellationUntil,
            isGroupBooking = isMarshaGroupBooking,
        )

    private suspend fun saveRate(rateId: String) {
        val selectedRoomType = bookingFlow.first().roomRate.selectedRoom
        val selectedRate = selectedRoomType?.roomProducts?.firstOrNull {
            it.productRates.firstOrNull { rate -> rate.id == rateId } != null
        }?.let {
            it.copy(productRates = it.productRates.filter { rate -> rate.id == rateId })
        }
        bookingRepository.updateRoomRate { copy(selectedRate = selectedRate) }
    }

    fun trackRoomInfo() {
        viewModelScope.launch {
            val bookingModel = bookingFlow.first()
            tracker.trackMarshaAndRoom(bookingModel.propertyCode, bookingModel.roomRate.selectedRoom)
        }
    }

    private suspend fun getPointsAndFNAListItem(): RateListPointsAndFNAListItem? {
        val isPointsSearch = bookingFlow.first().search.isSearchingWithPoints()
        val rewardsBalance = getPointsFNAMessages(isPointsSearch) ?: return null

        val pointsMessage: String = contentResolver.getQuantityString(
                R.plurals.REWARD_PTS_PLURAL,
                rewardsBalance.first,
                decimalFormatter.format(rewardsBalance.first)
        )
        val fnaMessage: String? = rewardsBalance.second?.let { numberOfFNAs ->
            contentResolver.getQuantityString(
                    R.plurals.REWARD_FNA_PLURAL,
                    numberOfFNAs,
                    numberOfFNAs
            )
        }

        return RateListPointsAndFNAListItem(
            pointsMessage = pointsMessage,
            fnaMessage = fnaMessage
        )
    }

    private suspend fun showPopupToContinueBookingInBrowser() {
        sendEvent(
                RateListEvents.ShowSnackBarToWebView(
                        roomRateUtils.getDeepLinkURL(),
                        R.string.INSUFFICIENT_POINTS_FOR_REDEMPTION_BOOKING_WINDOW_TITLE_TEXT_SPECIFIC
                )
        )
    }
}
