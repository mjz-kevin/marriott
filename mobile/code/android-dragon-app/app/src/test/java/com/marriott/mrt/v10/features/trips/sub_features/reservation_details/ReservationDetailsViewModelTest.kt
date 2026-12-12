package com.marriott.mrt.v10.features.trips.sub_features.reservation_details

import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_api.apollo.marriott.fragment.AndroidDttMonetaryAmount
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.CommerceNrpAddOnType
import com.marriott.mrt.bonvoy_api.network.LoadingState
import com.marriott.mrt.core.extensions.getOrDefault
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.core.util.AuthManager
import com.marriott.mrt.core_test.DataDefaults.defaultData
import com.marriott.mrt.core_test.DataDefaults.registerDefaultValue
import com.marriott.mrt.core_test.MarriottBaseViewModelTest
import com.marriott.mrt.core_test.isEqualTo
import com.marriott.mrt.v10.core.persistence.models.booking.cancel.CancelOrderCost
import com.marriott.mrt.v10.core.persistence.models.booking.cancel.DTTCancelTripParams
import com.marriott.mrt.v10.core.persistence.models.config.ConfigModel
import com.marriott.mrt.v10.core.persistence.models.config.ConfigModelKeys
import com.marriott.mrt.v10.core.persistence.models.config.getGenericMobileNativeAppPhoneNumbers
import com.marriott.mrt.v10.core.persistence.models.dem.DEMModel
import com.marriott.mrt.v10.core.persistence.models.feature_flag.FLAG_RECIPE_A
import com.marriott.mrt.v10.core.persistence.models.feature_flag.FeatureFlagEntry
import com.marriott.mrt.v10.core.persistence.models.join.PrefillJoinUserInfo
import com.marriott.mrt.v10.core.persistence.models.nightly_upgrade.NUATripStatus
import com.marriott.mrt.v10.core.persistence.models.nightly_upgrade.NUATripStatusModel
import com.marriott.mrt.v10.core.persistence.models.payment.PaymentMethodsModel
import com.marriott.mrt.v10.core.persistence.models.reservation.NonRoomProduct
import com.marriott.mrt.v10.core.persistence.models.reservation.NonRoomProductRate
import com.marriott.mrt.v10.core.persistence.models.reservation.RatePrice
import com.marriott.mrt.v10.core.persistence.models.reservation.RateSegment
import com.marriott.mrt.v10.core.persistence.models.reservation.toRatePrice
import com.marriott.mrt.v10.core.persistence.models.trips.ProductRateSource
import com.marriott.mrt.v10.core.persistence.models.trips.TripDetailsModel
import com.marriott.mrt.v10.core.persistence.models.trips.TripStatus
import com.marriott.mrt.v10.core.persistence.models.trips.TripsModel
import com.marriott.mrt.v10.core.persistence.models.trips.TripsPrimaryGuestInfo
import com.marriott.mrt.v10.core.persistence.models.trips.TripsProductDetailsModel
import com.marriott.mrt.v10.core.persistence.models.upsell.RoomUpgradeModel
import com.marriott.mrt.v10.core.persistence.models.upsell.RoomUpgradeOptionsModel
import com.marriott.mrt.v10.core.persistence.models.user.UserEmailModel
import com.marriott.mrt.v10.core.persistence.models.user.UserInfoModel
import com.marriott.mrt.v10.core.persistence.models.user.UserRewardsModel
import com.marriott.mrt.v10.core.repositories.booking.BookingRepository
import com.marriott.mrt.v10.core.repositories.booking.cancel.CancelRepository
import com.marriott.mrt.v10.core.repositories.cobrand.CoBrandRepository
import com.marriott.mrt.v10.core.repositories.config.ConfigRepository
import com.marriott.mrt.v10.core.repositories.dem.DEMContentRepository
import com.marriott.mrt.v10.core.repositories.feature_flag.FeatureFlagRepository
import com.marriott.mrt.v10.core.repositories.nightly_upgrade.NUARepository
import com.marriott.mrt.v10.core.repositories.paymentmethods.PaymentMethodsRepository
import com.marriott.mrt.v10.core.repositories.paymentmethods.observePaymentMethods
import com.marriott.mrt.v10.core.repositories.properties.PropertyRepository
import com.marriott.mrt.v10.core.repositories.trips.OrderIds
import com.marriott.mrt.v10.core.repositories.trips.TripsRepository
import com.marriott.mrt.v10.core.repositories.upsell.RoomUpgradeRepository
import com.marriott.mrt.v10.core.repositories.user.UserRepository
import com.marriott.mrt.v10.core.repositories.user.observeUser
import com.marriott.mrt.v10.core.util.DTTUtils
import com.marriott.mrt.v10.core.util.date.MRTDateResolver
import com.marriott.mrt.v10.features.booking.common.ReservationUtils
import com.marriott.mrt.v10.features.trips.common.util.TripUtils
import com.marriott.mrt.v10.features.trips.common.util.TripsContentProvider
import com.marriott.mrt.v10.features.trips.sub_features.reservation_details.adapter_model.ReservationDetailsChannelRestrictionItem
import com.marriott.mrt.v10.features.trips.sub_features.reservation_details.adapter_model.ReservationDetailsLinksItemTypes
import com.marriott.mrt.v10.features.trips.sub_features.reservation_details.adapter_model.ReservationDetailsModifyCancelSectionItem
import com.marriott.mrt.v10.features.trips.sub_features.reservation_details.adapter_model.RoomDetailsListLinkItem
import com.marriott.mrt.v10.features.trips.sub_features.reservation_details.view_model.ResDetailsEvents
import com.marriott.mrt.v10.features.trips.sub_features.reservation_details.view_model.ResDetailsEvents.ResDetailsNavEvents
import com.marriott.mrt.v10.features.trips.sub_features.reservation_details.view_model.ReservationDetailsAnalytics
import com.marriott.mrt.v10.features.trips.sub_features.reservation_details.view_model.ReservationDetailsState
import com.marriott.mrt.v10.features.trips.sub_features.reservation_details.view_model.ReservationDetailsTracker
import com.marriott.mrt.v10.features.trips.sub_features.reservation_details.view_model.ReservationDetailsViewModel
import com.marriott.mrt.v10.model.property.ImageModel
import com.marriott.mrt.v10.model.property.PropertyHousekeepingModel
import com.marriott.mrt.v10.model.property.PropertyInfoModel
import com.marriott.mrt.v10.model.property.PropertyMediaModel
import com.marriott.mrt.v10.model.property.PropertyMessage
import com.marriott.mrt.v10.model.property.PropertyMessageCategory
import com.marriott.mrt.v10.model.property.PropertyMessagesModel
import com.marriott.mrt.v10.model.property.PropertyPoliciesModel
import com.marriott.mrt.v10.model.property.PropertyTransportation
import com.marriott.mrt.v10.model.property.PropertyTransportationModel
import com.marriott.mrt.v10.ui.common.recycler_view.adapter_model.RoomGalleryTileComposeItem
import com.marriott.mrt.v10.ui.common.recycler_view.adapter_model.SkeletonLoaderItem
import com.marriott.mrt.v10.utils.FakeModels
import com.marriott.mrt.v10.utils.mockCustomerModelStateError
import com.marriott.mrt.v10.utils.mockCustomerModelStateSuccess
import com.marriott.mrt.v10.utils.mockModelStateSuccess
import io.mockk.clearAllMocks
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkObject
import io.mockk.unmockkAll
import io.mockk.verify
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Before
import org.junit.Test

class ReservationDetailsViewModelTest :
    MarriottBaseViewModelTest<ReservationDetailsState, ResDetailsEvents, ReservationDetailsViewModel>() {
    private val propertyRepository: PropertyRepository = mockk(relaxed = true)
    private val tripsRepository: TripsRepository = mockk(relaxed = true)
    private val userRepository: UserRepository = mockk(relaxed = true)
    private val bookingRepository: BookingRepository = mockk(relaxed = true)
    private val demRepository: DEMContentRepository = mockk(relaxed = true)
    private val nuaRepository: NUARepository = mockk(relaxed = true)
    private val configRepository: ConfigRepository = mockk(relaxed = true)
    private val paymentMethodsRepository: PaymentMethodsRepository = mockk(relaxed = true)
    private val roomUpgradeRepository: RoomUpgradeRepository = mockk(relaxed = true)
    private val reservationUtils: ReservationUtils = mockk(relaxed = true)
    private val dateResolver: MRTDateResolver = mockk(relaxed = true)
    private val contentResolver: MRTContentResolver = mockk(relaxed = true)
    private val tripsContentProvider: TripsContentProvider = mockk(relaxed = true)
    private val authManager: AuthManager = mockk(relaxed = true)
    private val coBrandRepository: CoBrandRepository = mockk(relaxed = true)
    private val reservationDetailsAnalytics: ReservationDetailsAnalytics = mockk(relaxed = true)
    private val reservationDetailsTracker: ReservationDetailsTracker = mockk(relaxed = true)
    private val featureFlagRepository: FeatureFlagRepository = mockk(relaxed = true)
    private val cancelRepository: CancelRepository = mockk()
    private val configModel: ConfigModel = mockk(relaxed = true)

    override fun viewModelProvider(): ReservationDetailsViewModel = ReservationDetailsViewModel(
            applicationScope = testScope,
            propertyRepository = propertyRepository,
            tripsRepository = tripsRepository,
            userRepository = userRepository,
            bookingRepository = bookingRepository,
            demRepository = demRepository,
            nuaRepository = nuaRepository,
            configRepository = configRepository,
            paymentMethodsRepository = paymentMethodsRepository,
            roomUpgradeRepository = roomUpgradeRepository,
            reservationUtils = reservationUtils,
            dateResolver = dateResolver,
            contentResolver = contentResolver,
            tripsContentProvider = tripsContentProvider,
            authManager = authManager,
            coBrandRepository = coBrandRepository,
            reservationDetailsAnalytics = reservationDetailsAnalytics,
            reservationDetailsTracker = reservationDetailsTracker,
            featureFlagRepository = featureFlagRepository,
            cancelRepository = cancelRepository
    )

    private val orderId = "123"
    private val confirmationNumber = "confirmationNumber"
    private val propertyCode = "propertyCode"
    private val brandCode = "brandCode"
    private val propertyName = "propertyName"
    private val startDate = "startDate"
    private val endDate = "endDate"
    private val itemId = "itemId"
    private val emailAddress = "emailAddress"
    private val firstName = "givenName"
    private val lastName = "lastName"
    private val phoneNumber = "1234567890"
    private val countryCode = "US"
    private val uxlMigrationStatusHeader = "uxlMigrationStatusHeader"
    private val monetaryAmount = AndroidDttMonetaryAmount(
            amount = 10,
            currency = "currency",
            decimalPoint = 1
    )
    private val id = "id"
    private val descriptions = "descriptions"
    private val inventoryTypeCode = "ROLLAWAY"
    private val name = "name"
    private val ratePlanCode = "ratePlanCode"
    private val freeCancellationUntil = "freeCancellationUntil"
    private val rollawayBed = "Rollaway Bed"
    private val hasRedemption = false

    private val nonRoomProduct = NonRoomProduct(
            id = id,
            descriptions = listOf(descriptions),
            endDate = endDate,
            startDate = startDate,
            inventoryTypeCode = inventoryTypeCode,
            minimumQuantityAvailable = 1,
            name = name,
            nonRoomProductRate = NonRoomProductRate(
                    freeCancellationUntil = freeCancellationUntil,
                    cancelFee = monetaryAmount.toRatePrice(),
                    fee = monetaryAmount.toRatePrice(),
                    grandTotal = monetaryAmount.toRatePrice(),
                    subTotalRate = monetaryAmount.toRatePrice(),
                    taxes = monetaryAmount.toRatePrice()
            ),
            nonRoomProductType = CommerceNrpAddOnType.ANCILLARY.name,
            ordinal = 1,
            ratePlanCode = ratePlanCode
    )

    private val originCurrency = "originCurrency"
    private val localCurrency = "localCurrency"
    private val adobeTargetKey = "adobeTargetKey"

    @After
    override fun tearDown() {
        clearAllMocks()
        unmockkAll()
        super.tearDown()
    }

    @Before
    fun setUp() {
        super.setup()
        clearAllMocks()
        unmockkAll()
    }

    @Test
    fun `given viewModel is initialized when building initial state then initial state is built correctly`() {
        // given
        setupViewModel()

        // when
        val reservationDetailsState = viewModel.buildInitialState()

        // then
        reservationDetailsState.detailsList isEqualTo listOf(
                SkeletonLoaderItem(
                        screenLayoutId = R.layout.trips_item_reservation_detail_skeleton_view_10
                )
        )
    }

    @Test
    fun `verify basic events`() {
        setupInitialMocks()

        setupViewModel()

        initResDetails()

        viewModel.onRoomDetailsClicked(confirmationNumber)
        viewModel.onSummaryOfChargesClicked()
        viewModel.onPaymentInfoClicked()
        viewModel.onBackClicked()

        verifyEvents(
                ResDetailsNavEvents.NavigateToRoomDetails(
                        tripId = confirmationNumber
                ),
                ResDetailsEvents.DisplaySummaryOfChargesMessageDialog(
                        tripId = confirmationNumber
                ),
                ResDetailsNavEvents.NavigateToModifyPayment(confirmationNumber),
                ResDetailsEvents.NavigateBackEvent
        )
    }

    @Test
    fun `given view model is setup when onGalleryImageClicked is called then send event`() {
        // given
        setupInitialMocks()
        setupViewModel()

        initResDetails()

        // when
        viewModel.onGalleryImageClicked(
                RoomGalleryTileComposeItem(
                        roomType = "roomType",
                        imageURL = "imageUrl"
                )
        )

        // then
        verify(exactly = 1) {
            reservationDetailsAnalytics.trackResDetailsSectionClick(
                    ReservationDetailsAnalytics.RES_DETAILS_GALLERY_IMAGE
            )
        }
        verifyEvent(
                ResDetailsNavEvents.NavigateToPhotoFragment(
                        roomType = "roomType",
                        imageUrl = "imageUrl",
                        propertyCode = propertyCode,
                        propertyName = propertyName
                )
        )
    }

    @Test
    fun `given item type is book another room when onModifyCancelSectionItemClicked is called then verify function calls and event`() {
        // given
        val itemType = ReservationDetailsLinksItemTypes.BOOK_ANOTHER_ROOM

        setupInitialMocks()

        setupViewModel()

        initResDetails()

        // when
        viewModel.onModifyCancelSectionItemClicked(itemType)

        // then
        coVerify(exactly = 1) {
            bookingRepository.clearBooking()
        }
        verify(exactly = 1) {
            reservationDetailsAnalytics.trackCancelModifyLinkClick(
                    ReservationDetailsAnalytics.BOOK_ANOTHER_ROOM
            )
        }
        verifyEvent(ResDetailsNavEvents.NavigateToHotelDetail(propertyCode))
    }

    @Test
    fun `given item type is modify reservation, SNA is not approved and isRedemption when onModifyCancelSectionItemClicked is called then verify function calls and event`() {
        // given
        val itemType = ReservationDetailsLinksItemTypes.MODIFY_RESERVATION

        setupInitialMocks()

        mockTripDetailsModel(
                FakeModels.tripDetailsMock().copy(
                        confirmationNumber = confirmationNumber,
                        serviceRequests = emptyList(),
                        isRedemption = true
                )
        )

        every {
            tripsContentProvider.getUnableToModifyReservationTextForNUA(
                    any(), any(), any()
            )
        } returns null

        setupViewModel()

        // when
        initResDetails()
        viewModel.onModifyCancelSectionItemClicked(itemType)

        // then
        verify(exactly = 1) {
            reservationDetailsAnalytics.trackCancelModifyLinkClick(
                    ReservationDetailsAnalytics.MODIFY_RESERVATION
            )
        }
        verifyEvent(ResDetailsNavEvents.NavigateToWeb("/loyalty/findReservationList.mi"))
    }

    @Test
    fun `given item type is modify reservation, SNA is not approved and isVistana when onModifyCancelSectionItemClicked is called then verify function calls and event`() {
        // given
        val itemType = ReservationDetailsLinksItemTypes.MODIFY_RESERVATION

        setupInitialMocks()

        mockTripDetailsModel(
                FakeModels.tripDetailsMock().copy(
                        confirmationNumber = confirmationNumber,
                        serviceRequests = emptyList(),
                        isVistana = true
                )
        )

        every {
            tripsContentProvider.getUnableToModifyReservationTextForNUA(
                    any(), any(), any()
            )
        } returns null

        setupViewModel()

        // when
        initResDetails()
        viewModel.onModifyCancelSectionItemClicked(itemType)

        // then
        verify(exactly = 1) {
            reservationDetailsAnalytics.trackCancelModifyLinkClick(
                    ReservationDetailsAnalytics.MODIFY_RESERVATION
            )
        }
        verifyEvent(
                ResDetailsNavEvents.NavigateToDialer(
                        configModel
                                .getGenericMobileNativeAppPhoneNumbers(
                                        key = ConfigModelKeys.KEY_VISTANA_DIRECT_NUMBER,
                                        contentResolver = contentResolver
                                )
                )
        )
    }

    @Test
    fun `given item type is modify reservation, SNA is not approved, CYS FF is true, isRedemption and isVistana are false when onModifyCancelSectionItemClicked is called then verify function calls and event`() {
        // given
        val itemType = ReservationDetailsLinksItemTypes.MODIFY_RESERVATION

        setupInitialMocks()

        coEvery {
            featureFlagRepository.isFlagEnabled(FeatureFlagEntry.MRT_TRIPS_CUSTOMIZE_YOUR_STAY)
        } returns true

        every {
            contentResolver.getString(
                    R.string.EDIT_ROOM_PREFERENCES_ROLLAWAY_BED
            )
        } returns rollawayBed

        every { tripsContentProvider.mapNrpToBulletedString(any()) } returns rollawayBed

        mockTripDetailsModel(
                FakeModels.tripDetailsMock().copy(
                        confirmationNumber = confirmationNumber,
                        isRedemption = false,
                        isVistana = false,
                        isModifiable = true,
                        numberOfRooms = 1,
                        sourceOfRate = ProductRateSource.ACRS,
                        nonRoomProductsAvailable = listOf(
                                nonRoomProduct
                        ),
                        nonRoomProductsSelected = listOf(
                                defaultData<NonRoomProduct>().copy(
                                        inventoryTypeCode = inventoryTypeCode
                                )
                        )
                )
        )

        every {
            tripsContentProvider.getUnableToModifyReservationTextForNUA(
                    any(), any(), any()
            )
        } returns null

        setupViewModel()

        // when
        initResDetails()
        viewModel.onModifyCancelSectionItemClicked(itemType)

        // then
        verify(exactly = 1) {
            reservationDetailsAnalytics.trackCancelModifyLinkClick(
                    ReservationDetailsAnalytics.MODIFY_RESERVATION
            )
        }
        verifyEvent(
                ResDetailsEvents.DisplayModifyBookingConfirmationDialog(
                        contentResolver.getString(
                                R.string.NRP_CUSTOMIZATIONS_DIALOG_TEXT
                        ),
                )
        )
    }

    @Test
    fun `given item type is modify reservation, SNA is not approved, CYS FF is false, isRedemption and isVistana are false when onModifyCancelSectionItemClicked is called then verify function calls and event`() {
        // given
        val itemType = ReservationDetailsLinksItemTypes.MODIFY_RESERVATION

        setupInitialMocks()

        coEvery {
            featureFlagRepository.isFlagEnabled(FeatureFlagEntry.MRT_TRIPS_CUSTOMIZE_YOUR_STAY)
        } returns false

        every {
            tripsContentProvider.getUnableToModifyReservationTextForNUA(
                    any(), any(), any()
            )
        } returns null

        setupViewModel()

        // when
        initResDetails()
        viewModel.onModifyCancelSectionItemClicked(itemType)

        // then
        verify(exactly = 1) {
            reservationDetailsAnalytics.trackCancelModifyLinkClick(
                    ReservationDetailsAnalytics.MODIFY_RESERVATION
            )
        }
        verifyEvent(
                ResDetailsEvents.DisplayModifyBookingConfirmationDialog(
                        contentResolver.getString(
                                R.string.MODIFY_RESERVATION_CONFIRMATION_DIALOG_BODY
                        ),
                )
        )
    }

    @Test
    fun `given item type is modify reservation, isGroupReservation is true, when onModifyCancelSectionItemClicked is called then verify function calls and event`() {
        val modifyText = "ModifyText"
        // given
        val itemType = ReservationDetailsLinksItemTypes.MODIFY_RESERVATION

        every {
            tripsContentProvider.modifyReservationDialogBody(any(), any())
        } returns modifyText

        setupInitialMocks()

        mockTripDetailsModel(
                FakeModels.tripDetailsMock().copy(
                        confirmationNumber = confirmationNumber,
                        isRedemption = false,
                        isVistana = false,
                        isModifiable = true,
                        numberOfRooms = 1,
                        sourceOfRate = ProductRateSource.ACRS,
                        nonRoomProductsAvailable = listOf(
                                nonRoomProduct
                        ),
                        nonRoomProductsSelected = listOf(
                                defaultData<NonRoomProduct>().copy(
                                        inventoryTypeCode = inventoryTypeCode
                                )
                        ),
                        miniHotelCode = "GROUP_RESERVATION_CODE"
                )
        )

        setupViewModel()

        // when
        initResDetails()
        viewModel.onModifyCancelSectionItemClicked(itemType)

        // then
        verify(exactly = 1) {
            reservationDetailsAnalytics.trackCancelModifyLinkClick(
                    ReservationDetailsAnalytics.MODIFY_RESERVATION
            )
        }
        verifyEvent(
                ResDetailsEvents.DisplayModifyBookingConfirmationDialog(modifyText)
        )
    }

    @Test
    fun `given item type is modify reservation, SNA is approved when onModifyCancelSectionItemClicked is called then verify function calls and event`() {
        // given
        val itemType = ReservationDetailsLinksItemTypes.MODIFY_RESERVATION

        setupInitialMocks()

        every {
            tripsContentProvider.getUnableToModifyReservationTextForNUA(
                    any(), any(), any()
            )
        } returns "test"

        setupViewModel()

        // when
        initResDetails()
        viewModel.onModifyCancelSectionItemClicked(itemType)

        // then
        verifyEvent(ResDetailsEvents.DisplayToast("test", true))
    }

    @Test
    fun `given item type is cancel reservation and isVistana is true when onModifyCancelSectionItemClicked is called then verify function calls and event`() {
        // given
        val itemType = ReservationDetailsLinksItemTypes.CANCEL_RESERVATION

        setupInitialMocks()

        mockTripDetailsModel(
                FakeModels.tripDetailsMock().copy(
                        confirmationNumber = confirmationNumber,
                        serviceRequests = emptyList(),
                        isVistana = true
                )
        )

        setupViewModel()

        // when
        initResDetails()
        viewModel.onModifyCancelSectionItemClicked(itemType)

        // then
        verify(exactly = 1) {
            reservationDetailsAnalytics.trackCancelModifyLinkClick(
                    ReservationDetailsAnalytics.CANCEL_RESERVATION
            )
        }
        verify(exactly = 0) {
            reservationDetailsTracker.trackReservationCancellation(any(), any(), any(), any())
        }
        verifyEvent(
                ResDetailsNavEvents.NavigateToDialer(
                        configModel
                                .getGenericMobileNativeAppPhoneNumbers(
                                        key = ConfigModelKeys.KEY_VISTANA_DIRECT_NUMBER,
                                        contentResolver = contentResolver
                                )
                )
        )
    }

    @Test
    fun `given item type is cancel reservation when onModifyCancelSectionItemClicked is called then verify function calls and event`() {
        // given
        val itemType = ReservationDetailsLinksItemTypes.CANCEL_RESERVATION

        setupInitialMocks()

        setupViewModel()

        // when
        initResDetails()
        viewModel.onModifyCancelSectionItemClicked(itemType)

        // then
        verify(exactly = 1) {
            reservationDetailsAnalytics.trackCancelModifyLinkClick(
                    ReservationDetailsAnalytics.CANCEL_RESERVATION
            )
        }
        verify(exactly = 0) {
            reservationDetailsTracker.trackReservationCancellation(any(), any(), any(), any())
        }
        verifyEvent(
                ResDetailsNavEvents.NavigateToCancellationConfirmationDialog(
                        tripsContentProvider.getCancelReservationAlertTitle(
                                nuaTripStatus = NUATripStatus.NO_NUA
                        ),
                        tripsContentProvider.getCancelReservationAlertBody(
                                nuaTripStatus = NUATripStatus.NO_NUA,
                                startDateString = "startDate",
                                timeZone = null,
                                multiRoom = true
                        )
                )
        )
    }

    @Test
    fun `given user is signed in, there is cancellation cost and no error when onCancelReservationConfirmed is called then verify function calls and event`() {
        // given
        setupInitialMocks()

        coEvery {
            cancelRepository.cancelTripRequest(
                params = DTTCancelTripParams(
                    confirmationNumber = confirmationNumber,
                    checkInDate = startDate,
                    itemId = itemId,
                    firstName = firstName,
                    lastName = lastName,
                    emailAddress = emailAddress,
                    isMultiRoomBooking = false,
                    tripIds = setOf(confirmationNumber),
                    propertyId = propertyCode,
                    orderId = orderId,
                    uxlMigrationStatusHeader = uxlMigrationStatusHeader,
                    isRedemption = hasRedemption,
                    migratedTripIdByTripId = mapOf(confirmationNumber to ""),
                    requestedBy = null
                )
            )
        } returns Pair(
                defaultData<CancelOrderCost>().copy(
                        amount = 15.5,
                        currency = "currency"
                ),
                false
        )

        setupViewModel()

        // when
        initResDetails()
        viewModel.onCancelReservationConfirmed()

        // then
        verify(exactly = 0) {
            reservationDetailsTracker.trackReservationCancellation(any(), any(), any(), any())
        }
        verifyEvent(
                ResDetailsNavEvents.NavigateToCancellationFeeDialog(
                        fee = 15.5,
                        currency = "currency"
                )
        )
    }

    @Test
    fun `given user is signed in, there is no cancellation cost and there is an error when onCancelReservationConfirmed is called then verify function calls and event`() {
        // given
        setupInitialMocks()

        coEvery {
            cancelRepository.cancelTripRequest(
                params = DTTCancelTripParams(
                    confirmationNumber = confirmationNumber,
                    checkInDate = startDate,
                    itemId = itemId,
                    firstName = firstName,
                    lastName = lastName,
                    emailAddress = emailAddress,
                    isMultiRoomBooking = false,
                    tripIds = setOf(confirmationNumber),
                    propertyId = propertyCode,
                    orderId = orderId,
                    uxlMigrationStatusHeader = uxlMigrationStatusHeader,
                    isRedemption = hasRedemption,
                    migratedTripIdByTripId = mapOf(confirmationNumber to ""),
                    requestedBy = null
                )
            )
        } returns Pair(
                null, true
        )

        setupViewModel()

        // when
        initResDetails()
        viewModel.onCancelReservationConfirmed()

        // then
        verify(exactly = 1) {
            reservationDetailsTracker.trackReservationCancellation(any(), any(), any(), false)
        }
        verifyEvent(
                ResDetailsEvents.DisplayErrorMessage(
                        isCancellationMessage = true,
                        phoneNumber = ""
                )
        )
    }

    @Test
    fun `given user is signed in, there is no cancellation cost and no error when onCancelReservationConfirmed is called then verify function calls and event`() {
        // given
        setupInitialMocks()

        coEvery {
            cancelRepository.cancelTripRequest(
                params = DTTCancelTripParams(
                    confirmationNumber = confirmationNumber,
                    checkInDate = startDate,
                    itemId = itemId,
                    firstName = firstName,
                    lastName = lastName,
                    emailAddress = emailAddress,
                    isMultiRoomBooking = false,
                    tripIds = setOf(confirmationNumber),
                    propertyId = propertyCode,
                    orderId = orderId,
                    uxlMigrationStatusHeader = uxlMigrationStatusHeader,
                    isRedemption = hasRedemption,
                    migratedTripIdByTripId = mapOf(confirmationNumber to ""),
                    requestedBy = null
                )
            )
        } returns Pair(
                null, false
        )

        cancellationDataRefreshMocks()

        setupViewModel()

        // when
        initResDetails()
        viewModel.onCancelReservationConfirmed()

        // then
        verify(exactly = 1) {
            reservationDetailsTracker.trackReservationCancellation(any(), any(), any(), true)
        }
        verifyEvent(
                ResDetailsEvents.DisplayToast(
                        contentResolver.getString(
                                R.string.CANCEL_TRIP_SUCCESS_MESSAGE
                        )
                )
        )

        verifyEvent(ResDetailsNavEvents.NavigateToCancelledTripsTab)

        cancellationDataRefreshVerify()
    }

    @Test
    fun `given user is signed in, there is no cancellation cost, no error and isRedemption when onCancelReservationConfirmed is called then verify function calls and event`() {
        // given
        setupInitialMocks()

        mockTripDetailsModel(
                FakeModels.tripDetailsMock().copy(
                        primaryGuestInfo = defaultData<TripsPrimaryGuestInfo>(),
                        confirmationNumber = confirmationNumber,
                        serviceRequests = emptyList(),
                        numberOfRooms = 2,
                        isRedemption = true,
                        migratedTripIdByTripId = mapOf(confirmationNumber to ""),
                        uxlMigrationStatus = uxlMigrationStatusHeader
                )
        )

        coEvery {
            cancelRepository.cancelTripRequest(
                params = DTTCancelTripParams(
                    confirmationNumber = confirmationNumber,
                    checkInDate = startDate,
                    itemId = itemId,
                    firstName = firstName,
                    lastName = lastName,
                    emailAddress = emailAddress,
                    isMultiRoomBooking = true,
                    tripIds = setOf(confirmationNumber),
                    propertyId = propertyCode,
                    orderId = orderId,
                    uxlMigrationStatusHeader = uxlMigrationStatusHeader,
                    migratedTripIdByTripId = mapOf(confirmationNumber to ""),
                    isRedemption = true,
                    requestedBy = null
                )
            )
        } returns Pair(
                null, false
        )

        cancellationDataRefreshMocks()

        setupViewModel()

        // when
        initResDetails()
        viewModel.onCancelReservationConfirmed()

        // then
        verify(exactly = 1) {
            reservationDetailsTracker.trackReservationCancellation(any(), any(), any(), true)
        }
        verifyEvent(
                ResDetailsEvents.DisplayToast(
                        contentResolver.getString(
                                R.string.CANCEL_TRIP_SUCCESS_MESSAGE
                        )
                )
        )

        verifyEvent(ResDetailsNavEvents.NavigateToCancelledTripsTab)

        cancellationDataRefreshVerify()
    }

    @Test
    fun `given user is signed in, there is a loading state success when onCancellationFeeConfirmed is called then verify function calls and event`() {
        // given
        setupInitialMocks()

        confirmCancelTripRequestMock(false, isRedemption = false)

        cancellationDataRefreshMocks()

        setupViewModel()

        // when
        initResDetails()
        viewModel.onCancellationFeeConfirmed()

        // then
        verify(exactly = 1) {
            reservationDetailsTracker.trackReservationCancellation(any(), any(), any(), true)
        }
        verifyEvent(
                ResDetailsEvents.DisplayToast(
                        contentResolver.getString(
                                R.string.CANCEL_TRIP_SUCCESS_MESSAGE
                        )
                )
        )

        verifyEvent(ResDetailsNavEvents.NavigateToCancelledTripsTab)

        cancellationDataRefreshVerify()
    }

    @Test
    fun `given user is signed in, there is a loading state success and isRedemption when onCancellationFeeConfirmed is called then verify function calls and event`() {
        // given
        setupInitialMocks()

        mockTripDetailsModel(
                FakeModels.tripDetailsMock().copy(
                        primaryGuestInfo = defaultData<TripsPrimaryGuestInfo>(),
                        confirmationNumber = confirmationNumber,
                        serviceRequests = emptyList(),
                        numberOfRooms = 2,
                        isRedemption = true,
                        migratedTripIdByTripId = mapOf(confirmationNumber to ""),
                        uxlMigrationStatus = uxlMigrationStatusHeader
                )
        )

        confirmCancelTripRequestMock(isError = false, isRedemption = true)

        cancellationDataRefreshMocks()

        setupViewModel()

        // when
        initResDetails()
        viewModel.onCancellationFeeConfirmed()

        // then
        verify(exactly = 1) {
            reservationDetailsTracker.trackReservationCancellation(any(), any(), any(), true)
        }
        verifyEvent(
                ResDetailsEvents.DisplayToast(
                        contentResolver.getString(
                                R.string.CANCEL_TRIP_SUCCESS_MESSAGE
                        )
                )
        )

        verifyEvent(ResDetailsNavEvents.NavigateToCancelledTripsTab)

        cancellationDataRefreshVerify()
    }

    @Test
    fun `given user is signed in, there is a loading state error when onCancellationFeeConfirmed is called then verify function calls and event`() {
        // given
        setupInitialMocks()

        confirmCancelTripRequestMock(isError = true, isRedemption = false)

        setupViewModel()

        // when
        initResDetails()
        viewModel.onCancellationFeeConfirmed()

        // then
        verify(exactly = 1) {
            reservationDetailsTracker.trackReservationCancellation(any(), any(), any(), false)
        }
        verifyEvent(
                ResDetailsEvents.DisplayErrorMessage(
                        isCancellationMessage = true,
                        phoneNumber = ""
                )
        )
    }

    @Test
    fun `given isTripInProfile is false and user is signed in and addOrderToProfile returns an error and paymentMethodsModel is not null when addOrViewTripsClicked is called then verify function calls and event`() {
        // given
        val newResId = "NotInProfile123"
        setupInitialMocks()

        mockTripsModel(
                FakeModels.tripsModel().copy(
                        status = TripStatus.ACTIVE,
                        trips = listOf(
                                FakeModels.tripModel().copy(
                                        orderId = orderId,
                                        confirmationNumber = confirmationNumber,
                                        propertyCode = propertyCode,
                                        startDate = startDate,
                                        itemId = itemId
                                )
                        )
                )
        )

        getTripDetailsFromDBMock(newResId)

        coEvery {
            tripsRepository.addOrderToProfile(
                orderIds = OrderIds(
                    orderId = orderId,
                    orderTransactionTripId = newResId,
                    lineItemId = itemId
                ),
                rewardsNumber = "rewardsNumber",
                firstAndLastName = Pair(firstName, lastName),
                checkInDate = startDate,
                propertyCode = propertyCode,
                reservationAndOrderRevisionNumbers = any(),
                requestedBy = any(),
                uxlMigrationStatus = any()
            )
        } returns LoadingState.Error()

        coEvery {
            TripUtils.getGlobalReservationSupportNumber(
                    configRepository, userRepository, authManager, contentResolver
            )
        } returns "supportNumber"

        setupViewModel()

        // when
        initResDetails(newResId)

        viewModel.addOrViewTripsClicked()

        // then
        verifyEvent(
                ResDetailsEvents.DisplayErrorMessage(
                        isCancellationMessage = false,
                        phoneNumber = "supportNumber"
                )
        )
    }

    @Suppress("LongMethod")
    @Test
    fun `given isTripInProfile is false and user is signed in and addOrderToProfile returns success and paymentMethodsModel is not null when addOrViewTripsClicked is called then verify function calls and event`() {
        // given
        setupInitialMocks()

        mockTripsModel(
                FakeModels.tripsModel().copy(
                        status = TripStatus.ACTIVE,
                        trips = listOf(
                                FakeModels.tripModel().copy(
                                        confirmationNumber = "notConfirmationNumber",
                                        propertyCode = propertyCode,
                                        startDate = startDate,
                                        itemId = itemId
                                )
                        )
                )
        )

        coEvery {
            tripsRepository.getTripDetailsFromDB(
                    confirmationNumber
            )
        } returns FakeModels.tripDetailsMock().copy(
                primaryGuestInfo = defaultData<TripsPrimaryGuestInfo>(),
                confirmationNumber = confirmationNumber,
                serviceRequests = emptyList(),
                numberOfRooms = 2,
                isOTA = false,
                agentId = "agentId",
                creatorId = "creatorId"
        )

        coEvery {
            tripsRepository.addOrderToProfile(
                orderIds = OrderIds(
                    orderId = orderId,
                    orderTransactionTripId = confirmationNumber,
                    lineItemId = itemId
                ),
                rewardsNumber = "rewardsNumber",
                firstAndLastName = Pair(firstName, lastName),
                propertyCode = propertyCode,
                checkInDate = startDate,
                reservationAndOrderRevisionNumbers = any(),
                requestedBy = any(),
                uxlMigrationStatus = any()
            )
        } returns LoadingState.Success("Success")

        cancellationDataRefreshMocks()

        every { contentResolver.getString(R.string.RESERVATION_WAS_ADDED_TO_TRIPS) } returns "test"

        setupViewModel()

        // when
        initResDetails()

        viewModel.addOrViewTripsClicked()

        // then
        coVerify(exactly = 1) {
            tripsRepository.forceRefreshTripsData(TripStatus.ACTIVE)
        }

        coVerify(exactly = 1) {
            tripsRepository.forceRefreshTripDetails(confirmationNumber)
        }

        verify(exactly = 1) {
            reservationDetailsAnalytics.trackAddToTripsSuccess(
                    false,
                    "agentId",
                    "creatorId"
            )
        }

        verifyEvent(
                ResDetailsNavEvents.NavigateToCurrentTripsTab(
                        contentResolver.getString(R.string.RESERVATION_WAS_ADDED_TO_TRIPS)
                )
        )
    }

    @Test
    fun `given isTripInProfile is false and user not is signed in and trip is found when addOrViewTripsClicked is called then verify function calls and event`() {
        // given
        setupInitialMocks()

        every { authManager.customerIdOrEmpty } returns ""

        getTripDetailsFromDBMock()

        setupViewModel()

        // when
        initResDetails()

        viewModel.addOrViewTripsClicked()

        // then
        verifyEvent(
                ResDetailsNavEvents.NavigateToMemberPrompt(
                        PrefillJoinUserInfo(
                                emailAddress = emailAddress,
                                firstName = firstName,
                                lastName = lastName,
                                phoneNumber = phoneNumber,
                                countryCode = countryCode,
                                postalCode = "19973"
                        )
                )
        )
    }

    @Test
    fun `given getTrips returns an error when calling loadActiveTrips then send event`() {
        // given
        setupInitialMocks()

        every {
            tripsRepository.getTrips(
                    status = TripStatus.ACTIVE
            )
        } returns mockCustomerModelStateError()

        apiIsDownMessageMock()

        setupViewModel()

        // when
        initResDetails()

        // then
        verifyEvent(
                ResDetailsEvents.DisplayToast(
                        contentResolver.getString(
                                R.string.API_ERROR_API_IS_DOWN_MESSAGE
                        ),
                        true
                )
        )
    }

    @Test
    fun `given customerPaymentMethods returns an error when calling loadCustomerPaymentMethods then send event`() {
        // given
        setupInitialMocks()

        every {
            paymentMethodsRepository.customerPaymentMethods.observePaymentMethods()
        } returns flowOf(LoadingState.Error())

        apiIsDownMessageMock()

        setupViewModel()

        // when
        initResDetails()

        // then
        verifyEvent(
                ResDetailsEvents.DisplayToast(
                        contentResolver.getString(
                                R.string.API_ERROR_API_IS_DOWN_MESSAGE
                        ),
                        true
                )
        )
    }

    @Test
    fun `given NUA status is ELIGIBLE when calling onRequestNUALinkClicked then verify event`() {
        //Given

        setupInitialMocks()

        mockTripDetailsModel(
                FakeModels.tripDetailsMock().copy(
                        primaryGuestInfo = defaultData<TripsPrimaryGuestInfo>(),
                        confirmationNumber = confirmationNumber,
                        serviceRequests = emptyList(),
                        numberOfRooms = 2,
                        productDetails = listOf(
                                defaultData<TripsProductDetailsModel>().copy(
                                        rateName = "rateName",
                                        rateSegment = defaultData<RateSegment>().copy(
                                                isGuestViewable = true
                                        )
                                )
                        ),
                        migratedTripIdByTripId = mapOf(confirmationNumber to ""),
                        isVistana = true
                )
        )

        setupViewModel()
        initResDetails()

        //when
        viewModel.onRequestNUALinkClicked()

        //then
        verifyEvent(
                ResDetailsNavEvents.NavigateToNUARequest(confirmationNumber)
        )
    }

    @Test
    fun `given user is signed in and NUA is ELIGIBLE when calling buildRoomDetailsListLinkItem() then verify isRequestNUAVisible is true `() {
        //Given

        setupInitialMocks()
        mockTripDetailsModel(
                FakeModels.tripDetailsMock().copy(
                        primaryGuestInfo = defaultData<TripsPrimaryGuestInfo>(),
                        confirmationNumber = confirmationNumber,
                        serviceRequests = emptyList(),
                        numberOfRooms = 2,
                        productDetails = listOf(
                                defaultData<TripsProductDetailsModel>().copy(
                                        rateName = "rateName",
                                        rateSegment = defaultData<RateSegment>().copy(
                                                isGuestViewable = true
                                        )
                                )
                        ),
                        migratedTripIdByTripId = mapOf(confirmationNumber to ""),
                        isVistana = true
                )
        )
        //when
        setupViewModel()
        initResDetails()

        //then
        (currentState.detailsList[2] as RoomDetailsListLinkItem).isRequestNUAVisible.value isEqualTo true
    }

    @Test
    fun `given WMP reservation when reservation details loads then show restriction banner and hide cancel modify policy`() {
        setupInitialMocks()
        every {
            contentResolver.getString(R.string.OTA_RESERVATION_MANAGEMENT_WMP_TITLE)
        } returns "Mini Program Reservation"
        every {
            contentResolver.getString(R.string.OTA_RESERVATION_MANAGEMENT_WMP_MESSAGE)
        } returns "WMP restriction message"
        mockTripDetailsModel(
                FakeModels.tripDetailsMock().copy(
                        primaryGuestInfo = defaultData<TripsPrimaryGuestInfo>(),
                        confirmationNumber = confirmationNumber,
                        serviceRequests = emptyList(),
                        numberOfRooms = 1,
                        isCancellable = true,
                        isModifiable = true,
                        creatorId = "WWWDS",
                        productDetails = listOf(
                                defaultData<TripsProductDetailsModel>().copy(
                                        rateName = "rateName",
                                        rateSegment = defaultData<RateSegment>().copy(
                                                isGuestViewable = true
                                        )
                                )
                        ),
                        migratedTripIdByTripId = mapOf(confirmationNumber to "")
                )
        )

        setupViewModel()
        initResDetails()

        val restrictionItem = currentState.detailsList
                .filterIsInstance<ReservationDetailsChannelRestrictionItem>()
                .first()
        restrictionItem.headerText isEqualTo "Mini Program Reservation"
        restrictionItem.bodyText isEqualTo "WMP restriction message"

        val modifyCancelItem = currentState.detailsList
                .filterIsInstance<ReservationDetailsModifyCancelSectionItem>()
                .first()
        modifyCancelItem.showCancelModifyPolicy isEqualTo false
        modifyCancelItem.isModifiable isEqualTo false
        modifyCancelItem.isCancellable isEqualTo false
    }

    @Test
    fun `given Fliggy reservation when reservation details loads then show Fliggy restriction banner and hide cancel modify policy`() {
        setupInitialMocks()
        every {
            contentResolver.getString(R.string.OTA_RESERVATION_MANAGEMENT_FLIGGY_TITLE)
        } returns "Fliggy Reservation"
        every {
            contentResolver.getString(R.string.OTA_RESERVATION_MANAGEMENT_FLIGGY_MESSAGE)
        } returns "Fliggy restriction message"
        mockTripDetailsModel(
                FakeModels.tripDetailsMock().copy(
                        primaryGuestInfo = defaultData<TripsPrimaryGuestInfo>(),
                        confirmationNumber = confirmationNumber,
                        serviceRequests = emptyList(),
                        numberOfRooms = 1,
                        isCancellable = true,
                        isModifiable = true,
                        isFliggyReservation = true,
                        productDetails = listOf(
                                defaultData<TripsProductDetailsModel>().copy(
                                        rateName = "rateName",
                                        rateSegment = defaultData<RateSegment>().copy(
                                                isGuestViewable = true
                                        )
                                )
                        ),
                        migratedTripIdByTripId = mapOf(confirmationNumber to "")
                )
        )

        setupViewModel()
        initResDetails()

        val restrictionItem = currentState.detailsList
                .filterIsInstance<ReservationDetailsChannelRestrictionItem>()
                .first()
        restrictionItem.headerText isEqualTo "Fliggy Reservation"
        restrictionItem.bodyText isEqualTo "Fliggy restriction message"

        val modifyCancelItem = currentState.detailsList
                .filterIsInstance<ReservationDetailsModifyCancelSectionItem>()
                .first()
        modifyCancelItem.showCancelModifyPolicy isEqualTo false
        modifyCancelItem.isModifiable isEqualTo false
        modifyCancelItem.isCancellable isEqualTo false
    }

    @Test
    fun `given NUA status is ELIGIBLE when calling onRoomUpgradeLinkClicked then verify event`() {
        //Given

        setupInitialMocks()

        mockTripDetailsModel(
                FakeModels.tripDetailsMock().copy(
                        primaryGuestInfo = defaultData<TripsPrimaryGuestInfo>(),
                        confirmationNumber = confirmationNumber,
                        serviceRequests = emptyList(),
                        numberOfRooms = 2,
                        productDetails = listOf(
                                defaultData<TripsProductDetailsModel>().copy(
                                        rateName = "rateName",
                                        rateSegment = defaultData<RateSegment>().copy(
                                                isGuestViewable = true
                                        )
                                )
                        ),
                        migratedTripIdByTripId = mapOf(confirmationNumber to ""),
                        isVistana = true
                )
        )

        setupViewModel()
        initResDetails()

        //when
        viewModel.onRoomUpgradeLinkClicked()

        //then
        verifyEvent(
                ResDetailsNavEvents.NavigateToRoomUpgrade(
                        tripId = confirmationNumber,
                        propertyCode = propertyCode
                )
        )
    }

    @Test
    fun `given NRPs are available, and on calling onCustomizeYourStayClicked then verify event`() {
        //Given

        setupInitialMocks()

        setupViewModel()
        initResDetails()

        //when
        viewModel.onCustomizeYourStayClicked()

        //then
        verifyEvent(
                ResDetailsNavEvents.NavigateToCustomizeYourStay(
                        tripId = confirmationNumber,
                        brandCode = brandCode,
                        propertyCode = propertyCode
                )
        )
    }

    @Test
    fun `given there is a user signed in and NUA is ELIGIBLE when calling buildRoomDetailsListLinkItem() then verify isRoomUpgradeVisible is true `() {
        //Given

        setupInitialMocks()
        mockTripDetailsModel(
                FakeModels.tripDetailsMock().copy(
                        primaryGuestInfo = defaultData<TripsPrimaryGuestInfo>(),
                        confirmationNumber = confirmationNumber,
                        serviceRequests = emptyList(),
                        numberOfRooms = 2,
                        productDetails = listOf(
                                defaultData<TripsProductDetailsModel>().copy(
                                        rateName = "rateName",
                                        rateSegment = defaultData<RateSegment>().copy(
                                                isGuestViewable = true
                                        )
                                )
                        ),
                        migratedTripIdByTripId = mapOf(confirmationNumber to ""),
                        isVistana = true
                )
        )

        //when
        setupViewModel()
        initResDetails()
        runTest {
            viewModel.loadUpgradeOptions()
        }
        viewModel.onRoomUpgradeLinkClicked()

        //then
        (currentState.detailsList[2] as RoomDetailsListLinkItem).isRoomUpgradeVisible.value isEqualTo true
    }

    @Test
    fun `given a room has NRPs available when loading res details then verify CYS CTA is visible`() {
        setupInitialMocks()
        mockTripDetailsModel(
                FakeModels.tripDetailsMock().copy(
                        primaryGuestInfo = defaultData<TripsPrimaryGuestInfo>(),
                        confirmationNumber = confirmationNumber,
                        serviceRequests = emptyList(),
                        numberOfRooms = 1,
                        productDetails = listOf(
                                defaultData<TripsProductDetailsModel>().copy(
                                        rateName = "rateName",
                                        rateSegment = defaultData<RateSegment>().copy(
                                                isGuestViewable = true
                                        )
                                )
                        ),
                        migratedTripIdByTripId = mapOf(confirmationNumber to ""),
                        isVistana = true,
                        isModifiable = true,
                        sourceOfRate = ProductRateSource.ACRS,
                        nonRoomProductsAvailable = listOf(
                                nonRoomProduct
                        ),
                )
        )

        //when
        setupViewModel()
        initResDetails()

        //then
        (currentState.detailsList[2] as RoomDetailsListLinkItem).isInitialCustomizeYourStayVisible isEqualTo true
    }

    @Test
    fun `given a room has NRPs selected when loading res details then verify CYS CTA is visible with NRPs`() {
        every {
            contentResolver.getString(
                    R.string.EDIT_ROOM_PREFERENCES_ROLLAWAY_BED
            )
        } returns rollawayBed
        every { tripsContentProvider.mapNrpToBulletedString(any()) } returns rollawayBed
        setupInitialMocks()
        mockTripDetailsModel(
                FakeModels.tripDetailsMock().copy(
                        primaryGuestInfo = defaultData<TripsPrimaryGuestInfo>(),
                        confirmationNumber = confirmationNumber,
                        serviceRequests = emptyList(),
                        numberOfRooms = 1,
                        productDetails = listOf(
                                defaultData<TripsProductDetailsModel>().copy(
                                        rateName = "rateName",
                                        rateSegment = defaultData<RateSegment>().copy(
                                                isGuestViewable = true
                                        )
                                )
                        ),
                        migratedTripIdByTripId = mapOf(confirmationNumber to ""),
                        isVistana = true,
                        isModifiable = true,
                        sourceOfRate = ProductRateSource.ACRS,
                        nonRoomProductsAvailable = listOf(
                                nonRoomProduct
                        ),
                        nonRoomProductsSelected = listOf(
                                defaultData<NonRoomProduct>().copy(
                                        inventoryTypeCode = "ROLLAWAY"
                                )
                        )
                )
        )

        //when
        setupViewModel()
        initResDetails()

        //then
        (currentState.detailsList[2] as RoomDetailsListLinkItem).nonRoomProducts isEqualTo rollawayBed
    }

    @Suppress("LongMethod")
    private fun registerDefaultValues() {
        registerDefaultValue(
                PropertyInfoModel::class,
                defaultData<PropertyInfoModel>().copy(
                        propertyCode = propertyCode,
                        brandCode = brandCode,
                        propertyName = propertyName,
                        phones = listOf(phoneNumber),
                        countryCode = countryCode,
                        primaryImageModel = defaultData<ImageModel>()
                )
        )

        registerDefaultValue(
                PropertyMediaModel::class,
                defaultData<PropertyMediaModel>().copy(
                        propertyCode = propertyCode
                )
        )

        registerDefaultValue(
                PropertyHousekeepingModel::class,
                defaultData<PropertyHousekeepingModel>().copy(
                        propertyCode = propertyCode,
                )
        )

        registerDefaultValue(
                PropertyMessagesModel::class,
                defaultData<PropertyMessagesModel>().copy(
                        propertyCode = propertyCode,
                        propertyMessages = listOf(
                                defaultData<PropertyMessage>().copy(
                                        message = "message",
                                        categories = listOf(
                                                defaultData<PropertyMessageCategory>().copy(
                                                        code = "alerts"
                                                )
                                        )
                                )
                        )
                )
        )

        registerDefaultValue(
                PropertyTransportationModel::class,
                defaultData<PropertyTransportationModel>().copy(
                        propertyCode = propertyCode,
                        transportationList = listOf(
                                defaultData<PropertyTransportation>().copy(
                                        attribute = "HAC.63"
                                )
                        )
                )
        )

        registerDefaultValue(
                PropertyPoliciesModel::class,
                defaultData<PropertyPoliciesModel>().copy(
                        propertyCode = propertyCode,
                        petsAllowed = true
                )
        )

        registerDefaultValue(
                UserInfoModel::class,
                defaultData<UserInfoModel>().copy(
                        givenName = "givenName",
                        lastName = "lastName",
                        emails = listOf(
                                defaultData<UserEmailModel>().copy(emailAddress = emailAddress)
                        )
                )
        )

        registerDefaultValue(
                UserRewardsModel::class,
                defaultData<UserRewardsModel>().copy(
                        rewardsNumber = "rewardsNumber"
                )
        )

        registerDefaultValue(
                PaymentMethodsModel::class,
                defaultData<PaymentMethodsModel>().copy(
                        id = "id"
                )
        )

        registerDefaultValue(
                TripsPrimaryGuestInfo::class,
                defaultData<TripsPrimaryGuestInfo>().copy(
                        emailAddress = emailAddress,
                        firstName = firstName,
                        lastName = lastName,
                        phoneNumber = phoneNumber,
                        countryCode = countryCode,
                        postalCode = "19973"
                )
        )

        registerDefaultValue(
                NUATripStatus::class,
                NUATripStatus.ELIGIBLE
        )

        registerDefaultValue(
                NUATripStatusModel::class,
                defaultData<NUATripStatusModel>().copy(
                        tripId = confirmationNumber,
                        status = NUATripStatus.ELIGIBLE,
                )
        )

        registerDefaultValue(
                RoomUpgradeModel::class,
                defaultData<RoomUpgradeModel>()
        )

        registerDefaultValue(
                RoomUpgradeOptionsModel::class,
                defaultData<RoomUpgradeOptionsModel>().copy(
                        tripId = confirmationNumber,
                        roomUpgradeOptions = listOf(defaultData<RoomUpgradeModel>())
                )
        )

        registerDefaultValue(
                RatePrice::class,
                defaultData<RatePrice>().copy(
                        originCurrency = originCurrency,
                        localCurrency = localCurrency,
                        originValue = 0.0,
                        localValue = 0.0
                )
        )

        registerDefaultValue(
                DEMModel::class,
                defaultData<DEMModel>().copy(
                        adobeTargetKey = adobeTargetKey
                )
        )

    }

    @Suppress("LongMethod")
    private fun setupInitialMocks() {
        registerDefaultValues()

        mockkObject(TripUtils)
        mockkObject(DTTUtils)

        every {
            propertyRepository.getPropertyInformation(
                    propertyCode
            )
        } returns mockModelStateSuccess(
                defaultData<PropertyInfoModel>()
        )

        every {
            propertyRepository.getMedia(
                    propertyCode
            )
        } returns mockModelStateSuccess(
                defaultData<PropertyMediaModel>()
        )

        every {
            propertyRepository.getHousekeeping(
                    propertyCode
            )
        } returns mockModelStateSuccess(
                defaultData<PropertyHousekeepingModel>()
        )

        every {
            propertyRepository.getMessages(
                    propertyCode
            )
        } returns mockModelStateSuccess(
                defaultData<PropertyMessagesModel>()
        )

        every {
            propertyRepository.getTransportation(
                    propertyCode
            )
        } returns mockModelStateSuccess(
                defaultData<PropertyTransportationModel>()
        )

        every {
            propertyRepository.getPolicyInformation(
                    propertyCode
            )
        } returns mockModelStateSuccess(
                defaultData<PropertyPoliciesModel>()
        )

        every {
            configRepository.config()
        } returns flowOf(configModel)

        every {
            userRepository.userInfo.observeUser()
        } returns flowOf(LoadingState.Success(defaultData<UserInfoModel>()))

        every {
            userRepository.rewards.observeUser()
        } returns flowOf(LoadingState.Success(defaultData<UserRewardsModel>()))

        coEvery {
            coBrandRepository.loadCoBrandContent(
                    any(),
                    confirmationNumber
            )
        } returns LoadingState.Success(defaultData<DEMModel>())

        every { authManager.customerIdOrEmpty } returns "customerId"

        every {
            paymentMethodsRepository.customerPaymentMethods.observePaymentMethods()
        } returns flowOf(LoadingState.Success(defaultData<PaymentMethodsModel>()))

        coEvery {
            nuaRepository.getTripNUAStatus(confirmationNumber)
        } returns mockModelStateSuccess(defaultData<NUATripStatusModel>())

        coEvery {
            featureFlagRepository.isFlagEnabled(
                    FeatureFlagEntry.MRT_TRIPS_ROOM_UPGRADE_FEATURE
            )
        } returns true

        coEvery {
            featureFlagRepository.isFlagEnabled(FeatureFlagEntry.MRT_TRIPS_CUSTOMIZE_YOUR_STAY)
        } returns true

        coEvery {
            featureFlagRepository.isFlagEnabled(FeatureFlagEntry.ROOM_RATE_NON_ROOM_PRODUCTS)
        } returns true

        coEvery {
            featureFlagRepository.isFlagEnabled(
                    FeatureFlagEntry.MRT_DTT_TRIPS_DOMAIN_ENABLED, FLAG_RECIPE_A
            )
        } returns false

        coEvery {
            featureFlagRepository.isFlagEnabled(
                    FeatureFlagEntry.MRT_DTT_BOOKING_FEATURE
            )
        } returns true

        every {
            DTTUtils.getDTTMigrationStatus(any())
        } returns true

        every {
            TripUtils.isEligibleForRoomUpgrade(
                    dateResolver = dateResolver,
                    startAndEndDates = any(),
                    nuaStatus = NUATripStatus.ELIGIBLE,
                    propertyInfo = any(),
                    tripDetail = any(),
                    isAuthenticated = authManager.customerIdOrEmpty.isNotBlank(),
                    isDTT = DTTUtils.getDTTMigrationStatus(any())
            )
        } returns true

        coEvery {
            roomUpgradeRepository.getRoomUpgradeOptionsForTrip(
                    confirmationNumber,
                    true
            )
        } returns mockModelStateSuccess(defaultData<RoomUpgradeOptionsModel>())

        mockTripsModel(
                FakeModels.tripsModel().copy(
                        status = TripStatus.ACTIVE,
                        trips = listOf(
                                FakeModels.tripModel().copy(
                                        orderId = orderId,
                                        confirmationNumber = confirmationNumber,
                                        propertyCode = propertyCode,
                                        startDate = startDate,
                                        itemId = itemId,
                                )
                        )
                )
        )

        mockTripDetailsModel(
                FakeModels.tripDetailsMock().copy(
                        primaryGuestInfo = defaultData<TripsPrimaryGuestInfo>(),
                        confirmationNumber = confirmationNumber,
                        serviceRequests = emptyList(),
                        numberOfRooms = 1,
                        productDetails = listOf(
                                defaultData<TripsProductDetailsModel>().copy(
                                        rateName = "rateName",
                                        rateSegment = defaultData<RateSegment>().copy(
                                                isGuestViewable = true
                                        )
                                )
                        ),
                        migratedTripIdByTripId = mapOf(confirmationNumber to ""),
                        uxlMigrationStatus = uxlMigrationStatusHeader,
                        grandTotal = defaultData<RatePrice>()
                )
        )
    }

    private fun mockTripDetailsModel(tripDetailsModel: TripDetailsModel) {
        every {
            tripsRepository.getTripDetails(
                    confirmationNumber,
                    any()
            )
        } returns mockCustomerModelStateSuccess(
                tripDetailsModel
        )
    }

    private fun mockTripsModel(tripsModel: TripsModel) {
        every {
            tripsRepository.getTrips(
                    status = TripStatus.ACTIVE
            )
        } returns mockCustomerModelStateSuccess(
                tripsModel
        )
    }

    private fun cancellationDataRefreshMocks() {
        every {
            contentResolver.getString(
                    R.string.CANCEL_TRIP_SUCCESS_MESSAGE
            )
        } returns "CANCEL_TRIP_SUCCESS_MESSAGE"

        coEvery { tripsRepository.forceRefreshTripsData(TripStatus.ACTIVE) } returns Unit

        coEvery { tripsRepository.forceRefreshTripsData(TripStatus.CANCELLED) } returns Unit

        coEvery { tripsRepository.deleteTripDetails(confirmationNumber) } returns Unit
    }

    private fun cancellationDataRefreshVerify() {
        coVerify {
            tripsRepository.forceRefreshTripsData(TripStatus.ACTIVE)
        }

        coVerify {
            tripsRepository.forceRefreshTripsData(TripStatus.CANCELLED)
        }

        coVerify {
            tripsRepository.deleteTripDetails(confirmationNumber)
        }
    }

    private fun confirmCancelForNoErrorNoRedemption(isRedemption: Boolean) {
        coEvery {
            cancelRepository.confirmCancelTripRequest(
                params = DTTCancelTripParams(
                    confirmationNumber = confirmationNumber,
                    checkInDate = startDate,
                    itemId = itemId,
                    firstName = firstName,
                    lastName = lastName,
                    emailAddress = emailAddress,
                    isMultiRoomBooking = false,
                    tripIds = setOf(confirmationNumber),
                    propertyId = propertyCode,
                    orderId = orderId,
                    uxlMigrationStatusHeader = uxlMigrationStatusHeader,
                    isRedemption = isRedemption,
                    migratedTripIdByTripId = mapOf(confirmationNumber to ""),
                    requestedBy = null
                )
            )
        } returns LoadingState.Success(Unit)
    }

    private fun confirmCancelIsRedemptionNoError(isRedemption: Boolean) = coEvery {
        cancelRepository.confirmCancelTripRequest(
            params = DTTCancelTripParams(
                confirmationNumber = confirmationNumber,
                checkInDate = startDate,
                itemId = itemId,
                firstName = firstName,
                lastName = lastName,
                emailAddress = emailAddress,
                isMultiRoomBooking = true,
                tripIds = setOf(confirmationNumber),
                propertyId = propertyCode,
                orderId = orderId,
                uxlMigrationStatusHeader = uxlMigrationStatusHeader,
                isRedemption = isRedemption,
                migratedTripIdByTripId = mapOf(confirmationNumber to ""),
                requestedBy = null
            )
        )
    } returns LoadingState.Success(Unit)

    private fun confirmCancelElseCondition(isRedemption: Boolean) = coEvery {
        cancelRepository.confirmCancelTripRequest(
            params = DTTCancelTripParams(
                confirmationNumber = confirmationNumber,
                checkInDate = startDate,
                itemId = itemId,
                firstName = firstName,
                lastName = lastName,
                emailAddress = emailAddress,
                isMultiRoomBooking = false,
                tripIds = setOf(confirmationNumber),
                propertyId = propertyCode,
                orderId = orderId,
                uxlMigrationStatusHeader = uxlMigrationStatusHeader,
                isRedemption = isRedemption,
                migratedTripIdByTripId = mapOf(confirmationNumber to ""),
                requestedBy = null
            )
        )
    } returns LoadingState.Error(Unit)

    /**
     * NOTE: This function calls 3 separate functions to shorten the function in order
     * for it to pass the gitHub checks
     */
    private fun confirmCancelTripRequestMock(isError: Boolean, isRedemption: Boolean) {
        if (!isError && !isRedemption) {
            confirmCancelForNoErrorNoRedemption(isRedemption)
        } else if (isRedemption && !isError) {
            confirmCancelIsRedemptionNoError(isRedemption)
        } else {
            confirmCancelElseCondition(isRedemption)
        }
    }

    private fun getTripDetailsFromDBMock(tripId: String? = null) {
        val effectiveTripId = tripId.getOrDefault(confirmationNumber)
        coEvery {
            tripsRepository.getTripDetailsFromDB(
                    effectiveTripId
            )
        } returns FakeModels.tripDetailsMock().copy(
                primaryGuestInfo = defaultData<TripsPrimaryGuestInfo>(),
                confirmationNumber = effectiveTripId,
                serviceRequests = emptyList(),
                numberOfRooms = 2,
                migratedTripIdByTripId = mapOf(effectiveTripId to ""),
                uxlMigrationStatus = uxlMigrationStatusHeader
        )
    }

    private fun apiIsDownMessageMock() {
        every {
            contentResolver.getString(
                    R.string.API_ERROR_API_IS_DOWN_MESSAGE
            )
        } returns "API_ERROR_API_IS_DOWN_MESSAGE"
    }

    private fun initResDetails(tripId: String? = null) = viewModel.init(
            confirmationNumber = tripId.getOrDefault(confirmationNumber),
            orderId = orderId,
            startDate = startDate,
            endDate = endDate,
            itemId = itemId,
            propertyCode = propertyCode
    )
}
