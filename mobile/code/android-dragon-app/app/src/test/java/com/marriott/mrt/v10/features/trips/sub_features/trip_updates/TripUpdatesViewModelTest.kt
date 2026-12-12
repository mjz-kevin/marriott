package com.marriott.mrt.v10.features.trips.sub_features.trip_updates

import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_api.network.LoadingState
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.core_test.DataDefaults.defaultData
import com.marriott.mrt.core_test.DataDefaults.registerDefaultValue
import com.marriott.mrt.core_test.MarriottBaseViewModelTest
import com.marriott.mrt.core_test.isEqualTo
import com.marriott.mrt.v10.core.persistence.models.nightly_upgrade.NUATripStatus
import com.marriott.mrt.v10.core.persistence.models.nightly_upgrade.NUATripStatus.PENDING
import com.marriott.mrt.v10.core.persistence.models.nightly_upgrade.NUATripStatusModel
import com.marriott.mrt.v10.core.persistence.models.nightly_upgrade.UpgradeOption
import com.marriott.mrt.v10.core.persistence.models.trips.Trip
import com.marriott.mrt.v10.core.persistence.models.trips.TripDetailsModel
import com.marriott.mrt.v10.core.persistence.models.trips.TripStatus
import com.marriott.mrt.v10.core.persistence.models.trips.TripUpdate
import com.marriott.mrt.v10.core.persistence.models.trips.TripUpdateModel
import com.marriott.mrt.v10.core.persistence.models.trips.TripUpdateType
import com.marriott.mrt.v10.core.persistence.models.trips.TripsModel
import com.marriott.mrt.v10.core.persistence.models.user.UserRewardsModel
import com.marriott.mrt.v10.core.repositories.MRTCustomerModelState
import com.marriott.mrt.v10.core.repositories.MRTModelState
import com.marriott.mrt.v10.core.repositories.feature_flag.FeatureFlagRepository
import com.marriott.mrt.v10.core.repositories.nightly_upgrade.NUARepository
import com.marriott.mrt.v10.core.repositories.nightly_upgrade.observeNUAStatus
import com.marriott.mrt.v10.core.repositories.properties.PropertyRepository
import com.marriott.mrt.v10.core.repositories.trips.ReservationRepository
import com.marriott.mrt.v10.core.repositories.trips.TripsRepository
import com.marriott.mrt.v10.core.repositories.trips.observeTripDetails
import com.marriott.mrt.v10.core.repositories.user.UserRepository
import com.marriott.mrt.v10.core.util.date.MRTDateResolver
import com.marriott.mrt.v10.features.trips.common.extensions.lateCheckOutString
import com.marriott.mrt.v10.features.trips.common.util.TripsContentProvider
import com.marriott.mrt.v10.features.trips.sub_features.trip_updates.view_model.TripUpdateItem
import com.marriott.mrt.v10.features.trips.sub_features.trip_updates.view_model.TripUpdatesAnalytics
import com.marriott.mrt.v10.features.trips.sub_features.trip_updates.view_model.TripUpdatesEvents
import com.marriott.mrt.v10.features.trips.sub_features.trip_updates.view_model.TripUpdatesEvents.DisplayFullScreenProgressLoader
import com.marriott.mrt.v10.features.trips.sub_features.trip_updates.view_model.TripUpdatesEvents.DisplayToast
import com.marriott.mrt.v10.features.trips.sub_features.trip_updates.view_model.TripUpdatesEvents.NavigateBack
import com.marriott.mrt.v10.features.trips.sub_features.trip_updates.view_model.TripUpdatesEvents.NavigateToMobileKeyTutorial
import com.marriott.mrt.v10.features.trips.sub_features.trip_updates.view_model.TripUpdatesEvents.NavigateToNUAModify
import com.marriott.mrt.v10.features.trips.sub_features.trip_updates.view_model.TripUpdatesEvents.NavigateToNUARequest
import com.marriott.mrt.v10.features.trips.sub_features.trip_updates.view_model.TripUpdatesEvents.NavigateToSharedMobileKeys
import com.marriott.mrt.v10.features.trips.sub_features.trip_updates.view_model.TripUpdatesState
import com.marriott.mrt.v10.features.trips.sub_features.trip_updates.view_model.TripUpdatesViewModel
import com.marriott.mrt.v10.model.property.PropertyInfoModel
import com.marriott.mrt.v10.model.property.PropertyMessage
import com.marriott.mrt.v10.model.property.PropertyMessageCategory
import com.marriott.mrt.v10.model.property.PropertyMessagesModel
import com.marriott.mrt.v10.model.property.PropertyPoliciesModel
import com.marriott.mrt.v10.utils.FakeModels
import com.marriott.mrt.v10.utils.mockCustomerModelStateSuccess
import com.marriott.mrt.v10.utils.mockModelStateSuccess
import io.mockk.clearAllMocks
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.justRun
import io.mockk.mockk
import io.mockk.unmockkAll
import io.mockk.verify
import kotlinx.coroutines.flow.flowOf
import org.junit.After
import org.junit.Before
import org.junit.Test

class TripUpdatesViewModelTest :
    MarriottBaseViewModelTest<TripUpdatesState, TripUpdatesEvents, TripUpdatesViewModel>() {

    private val tripsRepository: TripsRepository = mockk(relaxed = true)
    private val reservationRepository: ReservationRepository = mockk(relaxed = true)
    private val propertyRepository: PropertyRepository = mockk(relaxed = true)
    private val userRepository: UserRepository = mockk(relaxed = true)
    private val nuaRepository: NUARepository = mockk(relaxed = true)
    private val featureFlagRepository: FeatureFlagRepository = mockk(relaxed = true)
    private val tripUpdatesAnalytics: TripUpdatesAnalytics = mockk(relaxed = true)
    private val dateResolver: MRTDateResolver = mockk(relaxed = true)
    private val contentResolver: MRTContentResolver = mockk(relaxed = true)
    private val tripsContentProvider: TripsContentProvider = mockk(relaxed = true)
    private val nuaStatusModelState: MRTModelState<NUATripStatusModel> = mockk(relaxed = true)
    private val tripDetailsModelState: MRTCustomerModelState<TripDetailsModel> =
            mockk(relaxed = true)
    private val tripDetailsModel: TripDetailsModel = mockk(relaxed = true)

    private val confirmationCode = "confirmationCode"
    private val propertyCode = "propertyCode"
    private val startDate = "startDate"
    private val endDate = "endDate"
    private val itemId = "itemId"
    private val rewardsNumber = "rewardsNumber"
    private val brandCode = "brandCode"
    private val propertyName = "propertyName"
    private val roomId = "roomId"
    private val newConfirmationCode = "newConfirmationCode"
    private val message = "message"

    override fun viewModelProvider(): TripUpdatesViewModel = TripUpdatesViewModel(
            tripsRepository = tripsRepository,
            reservationRepository = reservationRepository,
            propertyRepository = propertyRepository,
            userRepository = userRepository,
            nuaRepository = nuaRepository,
            tripUpdatesAnalytics = tripUpdatesAnalytics,
            dateResolver = dateResolver,
            contentResolver = contentResolver,
            tripsContentProvider = tripsContentProvider,
            applicationScope = testScope,
            featureFlagRepository = featureFlagRepository
    )

    @Before
    fun setUp() {
        super.setup()
        clearAllMocks()
        unmockkAll()
        registerDefaultValues()
        setupInitialMocks()
    }

    @After
    override fun tearDown() {
        clearAllMocks()
        unmockkAll()
        super.tearDown()
    }

    @Test
    fun `build initial state`() {
        //given
        setupViewModel()

        //when
        viewModel.buildInitialState()

        //then
        currentState.propertyName isEqualTo null
        currentState.brandCode isEqualTo null
        currentState.listItems.isEmpty() isEqualTo true
    }

    @Test
    fun `verify basic event`() {
        //given
        setupViewModel()

        //when
        viewModel.navigateBack()

        //then
        verifyEvent(NavigateBack)
    }

    @Test
    fun `verify onHotelMessagesClicked event`() {
        //given
        justRun {
            tripUpdatesAnalytics.trackMessageCTAClicks(TripUpdatesAnalytics.HOTEL_MESSAGES)
        }
        setupViewModel()

        //when
        viewModel.init(confirmationCode = confirmationCode, fromPush = false)
        viewModel.onHotelMessagesClicked()

        //then
        verifyEvent(TripUpdatesEvents.DisplayHotelMessages(message))
        verify {
            tripUpdatesAnalytics.trackMessageCTAClicks(TripUpdatesAnalytics.HOTEL_MESSAGES)
        }
    }

    @Test
    fun `given buttonTextRes is LEARN_MORE when calling onTripUpdateClicked then verify events and function calls`() {
        //given
        val tripUpdateItem = defaultData<TripUpdateItem>().copy(
                buttonTitleRes = R.string.LEARN_MORE,
                tripUpdateType = TripUpdateType.INFO
        )

        justRun {
            tripUpdatesAnalytics.trackMessageCTAClicks(
                    TripUpdatesAnalytics.LEARN_MORE
            )
        }

        setupViewModel()

        //when
        viewModel.init(confirmationCode = confirmationCode, fromPush = false)
        viewModel.onTripUpdateClicked(tripUpdateItem)

        //then
        verifyEvent(
                NavigateToMobileKeyTutorial
        )

        verify {
            tripUpdatesAnalytics.trackMessageCTAClicks(
                    TripUpdatesAnalytics.LEARN_MORE
            )
        }

        coVerify {
            tripsRepository.setReadForTripUpdateType(confirmationCode, TripUpdateType.INFO)
        }
    }

    @Test
    fun `given buttonTextRes is MOBILE_KEY_STATIC_SHARE_LINK_TITLE when calling onTripUpdateClicked then verify events and function calls`() {
        //given
        val tripUpdateItem = defaultData<TripUpdateItem>().copy(
                buttonTitleRes = R.string.MOBILE_KEY_STATIC_SHARE_LINK_TITLE,
                tripUpdateType = TripUpdateType.INFO
        )

        justRun {
            tripUpdatesAnalytics.trackMessageCTAClicks(
                    TripUpdatesAnalytics.START_SHARING
            )
        }

        setupViewModel()

        //when
        viewModel.init(confirmationCode = confirmationCode, fromPush = false)
        viewModel.onTripUpdateClicked(tripUpdateItem)

        //then
        verifyEvent(
                NavigateToSharedMobileKeys(confirmationCode)
        )

        verify {
            tripUpdatesAnalytics.trackMessageCTAClicks(
                    TripUpdatesAnalytics.START_SHARING
            )
        }

        coVerify {
            tripsRepository.setReadForTripUpdateType(confirmationCode, TripUpdateType.INFO)
        }
    }

    @Test
    fun `given buttonTextRes is SNA_STATUS_BUTTON_ELIGIBLE and status is ELIGIBLE when calling onTripUpdateClicked then verify events and function calls`() {
        //given
        val tripUpdateItem = defaultData<TripUpdateItem>().copy(
                buttonTitleRes = R.string.SNA_STATUS_BUTTON_ELIGIBLE,
                tripUpdateType = TripUpdateType.INFO
        )

        justRun {
            tripUpdatesAnalytics.trackMessageCTAClicks(
                    TripUpdatesAnalytics.REQUEST_NUA
            )
        }

        setupViewModel()

        //when
        viewModel.init(confirmationCode = confirmationCode, fromPush = false)
        viewModel.onTripUpdateClicked(tripUpdateItem)

        //then
        verifyEvent(
                NavigateToNUARequest(confirmationCode)
        )

        verify {
            tripUpdatesAnalytics.trackMessageCTAClicks(
                    TripUpdatesAnalytics.REQUEST_NUA
            )
        }

        coVerify {
            tripsRepository.setReadForTripUpdateType(confirmationCode, TripUpdateType.INFO)
        }
    }

    @Test
    fun `given buttonTextRes is SNA_STATUS_BUTTON_ELIGIBLE, status is PENDING and nuaAlertText is null when calling onTripUpdateClicked then verify events and function calls`() {
        //given
        every { nuaStatusModelState.observeNUAStatus() } returns flowOf(
                LoadingState.Success(
                        defaultData<NUATripStatusModel>().copy(
                                status = PENDING
                        )
                )
        )

        val tripUpdateItem = defaultData<TripUpdateItem>().copy(
                buttonTitleRes = R.string.SNA_STATUS_BUTTON_ELIGIBLE,
                tripUpdateType = TripUpdateType.INFO
        )

        justRun {
            tripUpdatesAnalytics.trackMessageCTAClicks(
                    TripUpdatesAnalytics.REQUEST_NUA
            )
        }

        setupViewModel()

        //when
        viewModel.init(confirmationCode = confirmationCode, fromPush = false)
        viewModel.onTripUpdateClicked(tripUpdateItem)

        //then
        verifyEvent(
                NavigateToNUAModify(brandCode)
        )

        verify {
            tripUpdatesAnalytics.trackMessageCTAClicks(
                    TripUpdatesAnalytics.REQUEST_NUA
            )
        }

        coVerify {
            tripsRepository.setReadForTripUpdateType(confirmationCode, TripUpdateType.INFO)
        }
    }

    @Test
    fun `given buttonTextRes is SNA_STATUS_BUTTON_ELIGIBLE, status is PENDING and nuaAlertText is not null when calling onTripUpdateClicked then verify events and function calls`() {
        //given
        every { nuaStatusModelState.observeNUAStatus() } returns flowOf(
                LoadingState.Success(
                        defaultData<NUATripStatusModel>().copy(
                                status = PENDING
                        )
                )
        )

        every {
            tripsContentProvider.getUnableToModifyReservationTextForNUA(
                    nuaStatus = PENDING,
                    propertyTimezone = null,
                    startDateString = startDate
            )
        } returns "nuaAlertText"

        val tripUpdateItem = defaultData<TripUpdateItem>().copy(
                buttonTitleRes = R.string.SNA_STATUS_BUTTON_ELIGIBLE,
                tripUpdateType = TripUpdateType.INFO
        )

        justRun {
            tripUpdatesAnalytics.trackMessageCTAClicks(
                    TripUpdatesAnalytics.REQUEST_NUA
            )
        }

        setupViewModel()

        //when
        viewModel.init(confirmationCode = confirmationCode, fromPush = false)
        viewModel.onTripUpdateClicked(tripUpdateItem)

        //then
        verifyEvent(
                TripUpdatesEvents.DisplayError("nuaAlertText")
        )

        verify {
            tripUpdatesAnalytics.trackMessageCTAClicks(
                    TripUpdatesAnalytics.REQUEST_NUA
            )
        }

        coVerify {
            tripsRepository.setReadForTripUpdateType(confirmationCode, TripUpdateType.INFO)
        }
    }

    @Test
    fun `given fromPush is false when calling init then verify state and event`() {
        //given
        setupViewModel()

        //when
        viewModel.init(confirmationCode = confirmationCode, fromPush = false)

        //then
        currentState.propertyName isEqualTo propertyName
        currentState.brandCode isEqualTo brandCode
        currentState.loading isEqualTo false
    }

    @Test
    fun `given fromPush is true when calling init then verify function calls and state`() {
        //given
        setupViewModel()

        //when
        viewModel.init(confirmationCode = confirmationCode, fromPush = false)
        viewModel.init(confirmationCode = confirmationCode, fromPush = true)

        //then
        verify {
            nuaStatusModelState.forceUpdate()
        }

        verify {
            tripDetailsModelState.forceUpdate()
        }

        currentState.propertyName isEqualTo propertyName
        currentState.brandCode isEqualTo brandCode
    }

    @Test
    fun `given nuaCancelResult is success when calling cancelNUARequest then verify events and function calls`() {
        //given
        setupViewModel()

        //when
        viewModel.init(confirmationCode = confirmationCode, fromPush = false)
        viewModel.cancelNUARequest()

        //then
        verifyEvents(
                DisplayFullScreenProgressLoader(true)
        )

        verify {
            nuaStatusModelState.forceUpdate()
        }
    }

    @Test
    fun `given nuaCancelResult is error when calling cancelNUARequest then verify events and function calls`() {
        //given
        coEvery {
            nuaRepository.cancelNUARequest(
                    tripId = confirmationCode, propertyId = propertyCode
            )
        } returns LoadingState.Error()

        every {
            contentResolver.getString(R.string.SNA_CANCEL_FAILURE)
        } returns "SNA_CANCEL_FAILURE"

        setupViewModel()

        //when
        viewModel.init(confirmationCode = confirmationCode, fromPush = false)
        viewModel.cancelNUARequest()

        //then
        verifyEvents(
                DisplayFullScreenProgressLoader(true),
                DisplayFullScreenProgressLoader(false),
                DisplayToast(contentResolver.getString(R.string.SNA_CANCEL_FAILURE))
        )
    }

    @Test
    fun `given nuaCancelResult is success and isFromCancelNUA is true when calling cancelNUARequest and init then verify events`() {
        //given
        every {
            contentResolver.getString(R.string.SNA_CANCEL_SUCCESS)
        } returns "SNA_CANCEL_SUCCESS"

        setupViewModel()

        //when
        viewModel.init(
                confirmationCode = confirmationCode,
                fromPush = false
        )
        viewModel.cancelNUARequest()
        viewModel.init(
                confirmationCode = newConfirmationCode,
                fromPush = false
        )

        //then
        verifyEvents(
                DisplayFullScreenProgressLoader(true),
                DisplayFullScreenProgressLoader(false),
                DisplayToast(contentResolver.getString(R.string.SNA_CANCEL_SUCCESS))
        )
    }

    @Test
    fun `given there is a trip when editNUARequest is called then verify event`() {
        //given
        setupViewModel()

        //when
        viewModel.init(confirmationCode = confirmationCode, fromPush = false)
        viewModel.editNUARequest()

        //then
        verifyEvent(NavigateToNUARequest(confirmationNumber = confirmationCode, isEdit = true))
    }

    @Test
    fun `given there is a trip when setUpdatesToRead is called then verify function call`() {
        //given
        coEvery {
            tripsRepository.setTripUpdatesRead(confirmationNumber = confirmationCode)
        } returns Unit

        setupViewModel()

        //when
        viewModel.init(confirmationCode = confirmationCode, fromPush = false)
        viewModel.setUpdatesToRead()

        //then
        coVerify {
            tripsRepository.setTripUpdatesRead(confirmationNumber = confirmationCode)
        }
    }

    @Test
    fun `given there is a trip when observeTripDetails is called then verify event`() {
        //given
        setupViewModel()

        //when
        viewModel.init(confirmationCode = confirmationCode, fromPush = false)

        //then
        currentState.loading isEqualTo false
    }

    @Test
    fun `given shouldRefresh is true and there is a trip when observeTripDetails is called then verify event`() {
        //given
        coEvery {
            tripsRepository.setTripUpdatesRead(confirmationNumber = confirmationCode)
        } returns Unit

        setupViewModel()

        //when
        viewModel.init(confirmationCode = confirmationCode, fromPush = false)
        viewModel.refreshUpdates(setUpdatesToRead = true)
        viewModel.init(confirmationCode = newConfirmationCode, fromPush = false)

        //then
        coVerify {
            tripsRepository.setTripUpdatesRead(confirmationNumber = confirmationCode)
        }

        verify {
            tripDetailsModelState.forceUpdate()
        }

        currentState.loading isEqualTo false
    }

    @Test
    fun `given there are no trip updates when calling buildUpdateTiles then verify state`() {
        //given
        every {
            tripDetailsModelState.observeTripDetails()
        } returns flowOf(
                LoadingState.Success(
                        defaultData<TripDetailsModel>().copy(
                                updates = emptyMap()
                        )
                )
        )

        setupViewModel()

        //when
        viewModel.init(confirmationCode = confirmationCode, fromPush = false)

        //then
        currentState.listItems.isEmpty() isEqualTo  true
    }

    @Test
    fun `given updateMessage is InfoTripUpdateMessage when calling init then verify state`() {
        //given
        every {
            contentResolver.getString(R.string.STAY_CHECKED_OUT_GREETING_HEADING2)
        } returns "STAY_CHECKED_OUT_GREETING_HEADING2"

        every {
            contentResolver.getString(R.string.STAY_CHECKED_OUT_GREETING_BASELINE_BODY)
        } returns "STAY_CHECKED_OUT_GREETING_BASELINE_BODY"

        setupViewModel()

        //when
        viewModel.init(confirmationCode = confirmationCode, fromPush = false)

        //then
        val tripUpdateItem = currentState.listItems[0] as TripUpdateItem

        tripUpdateItem.title isEqualTo "STAY_CHECKED_OUT_GREETING_HEADING2"
        tripUpdateItem.description isEqualTo "STAY_CHECKED_OUT_GREETING_BASELINE_BODY"
        tripUpdateItem.iconRes isEqualTo R.drawable.ic_more_points_on_stays_10
        tripUpdateItem.tripUpdateType isEqualTo TripUpdateType.INFO
        tripUpdateItem.brandCode isEqualTo brandCode
        tripUpdateItem.isRead isEqualTo false
        tripUpdateItem.buttonTitleRes isEqualTo null
        tripUpdateItem.memberLevelType isEqualTo null
    }

    @Test
    fun `given updateMessage is MobileKeyUpdateMessage when calling init then verify state`() {
        //given
        registerDefaultValue(
                TripUpdate::class,
                TripUpdate.SHARE_MOBILE_KEY
        )

        every {
            tripDetailsModelState.observeTripDetails()
        } returns flowOf(
                LoadingState.Success(
                        defaultData<TripDetailsModel>().copy(
                                updates = mapOf(
                                        Pair(
                                                TripUpdateType.MOBILE_KEY,
                                                defaultData<TripUpdateModel>().copy(
                                                        isRead = false,
                                                        tripUpdate = TripUpdate.SHARE_MOBILE_KEY
                                                )
                                        )
                                )
                        )
                )
        )

        every {
            contentResolver.getString(R.string.MOBILE_KEY_STATIC_SHARE_HEADLINE_TITLE)
        } returns "MOBILE_KEY_STATIC_SHARE_HEADLINE_TITLE"

        every {
            contentResolver.getString(R.string.MOBILE_KEY_STATIC_SHARE_BODY_TITLE)
        } returns "MOBILE_KEY_STATIC_SHARE_BODY_TITLE"

        setupViewModel()

        //when
        viewModel.init(confirmationCode = confirmationCode, fromPush = false)

        //then
        val tripUpdateItem = currentState.listItems[0] as TripUpdateItem

        tripUpdateItem.title isEqualTo "MOBILE_KEY_STATIC_SHARE_HEADLINE_TITLE"
        tripUpdateItem.description isEqualTo "MOBILE_KEY_STATIC_SHARE_BODY_TITLE"
        tripUpdateItem.iconRes isEqualTo R.drawable.ic_mobile_key_10
        tripUpdateItem.tripUpdateType isEqualTo TripUpdateType.MOBILE_KEY
        tripUpdateItem.brandCode isEqualTo brandCode
        tripUpdateItem.isRead isEqualTo false
        tripUpdateItem.buttonTitleRes isEqualTo R.string.MOBILE_KEY_STATIC_SHARE_LINK_TITLE
        tripUpdateItem.memberLevelType isEqualTo null
    }

    @Test
    fun `given updateMessage is LateCheckOutUpdateMessage when calling init then verify state`() {
        //given
        registerDefaultValue(
                TripUpdate::class,
                TripUpdate.REQUESTED_CHECK_IN_MODIFIABLE
        )

        every {
            tripDetailsModelState.observeTripDetails()
        } returns flowOf(
                LoadingState.Success(
                        defaultData<TripDetailsModel>().copy(
                                updates = mapOf(
                                        Pair(
                                                TripUpdateType.LATE_CHECK_OUT,
                                                defaultData<TripUpdateModel>().copy(
                                                        isRead = false,
                                                        tripUpdate = TripUpdate.REQUESTED_CHECK_IN_MODIFIABLE
                                                )
                                        )
                                )
                        )
                )
        )

        every {
            contentResolver.getString(R.string.ELITE_LCO_REQUESTED_TITLE)
        } returns "ELITE_LCO_REQUESTED_TITLE"

        every {
            contentResolver.getString(
                    R.string.ELITE_LCO_REQUESTED_MESSAGE,
                    tripDetailsModel.lateCheckOutString(dateResolver)
            )
        } returns "ELITE_LCO_REQUESTED_MESSAGE"

        setupViewModel()

        //when
        viewModel.init(confirmationCode = confirmationCode, fromPush = false)

        //then
        val tripUpdateItem = currentState.listItems[0] as TripUpdateItem

        tripUpdateItem.title isEqualTo "ELITE_LCO_REQUESTED_TITLE"
        tripUpdateItem.description isEqualTo "ELITE_LCO_REQUESTED_MESSAGE"
        tripUpdateItem.iconRes isEqualTo R.drawable.ic_priority_late_checkout_10
        tripUpdateItem.tripUpdateType isEqualTo TripUpdateType.LATE_CHECK_OUT
        tripUpdateItem.brandCode isEqualTo brandCode
        tripUpdateItem.isRead isEqualTo false
        tripUpdateItem.buttonTitleRes isEqualTo null
        tripUpdateItem.memberLevelType isEqualTo null
    }

    @Test
    fun `given updateMessage is NUATripUpdateMessage when calling init then verify state`() {
        //given
        registerDefaultValue(
                TripUpdate::class,
                TripUpdate.ELIGIBLE
        )

        every {
            tripDetailsModelState.observeTripDetails()
        } returns flowOf(
                LoadingState.Success(
                        defaultData<TripDetailsModel>().copy(
                                updates = mapOf(
                                        Pair(
                                                TripUpdateType.SUITE_NIGHT_AWARD,
                                                defaultData<TripUpdateModel>().copy(
                                                        isRead = false,
                                                        tripUpdate = TripUpdate.ELIGIBLE
                                                )
                                        )
                                )
                        )
                )
        )

        every {
            contentResolver.getString(R.string.SNA_STATUS_HEADER_ELIGIBLE)
        } returns "SNA_STATUS_HEADER_ELIGIBLE"

        every {
            contentResolver.getString(
                    R.string.NUA_STATUS_BODY_ELIGIBLE,
            )
        } returns "NUA_STATUS_BODY_ELIGIBLE"

        setupViewModel()

        //when
        viewModel.init(confirmationCode = confirmationCode, fromPush = false)

        //then
        val tripUpdateItem = currentState.listItems[0] as TripUpdateItem

        tripUpdateItem.title isEqualTo "SNA_STATUS_HEADER_ELIGIBLE"
        tripUpdateItem.description isEqualTo "NUA_STATUS_BODY_ELIGIBLE"
        tripUpdateItem.iconRes isEqualTo R.drawable.ic_suite_night_awards_10
        tripUpdateItem.tripUpdateType isEqualTo TripUpdateType.SUITE_NIGHT_AWARD
        tripUpdateItem.brandCode isEqualTo brandCode
        tripUpdateItem.isRead isEqualTo false
        tripUpdateItem.buttonTitleRes isEqualTo R.string.SNA_STATUS_BUTTON_ELIGIBLE
        tripUpdateItem.memberLevelType isEqualTo "currentLevelType"
    }

    @Test
    fun `given the property has messages when calling init then verify state`() {
        //given
        setupViewModel()

        //when
        viewModel.init(confirmationCode = confirmationCode, fromPush = false)

        //then
        currentState.hotelMessages isEqualTo message
    }

    @Test
    fun `given the property has no messages when calling init then verify state`() {
        //given
        every {
            propertyRepository.getMessages(propertyCode = propertyCode)
        } returns mockModelStateSuccess(
                defaultData<PropertyMessagesModel>().copy(
                        propertyMessages = listOf(defaultData<PropertyMessage>().copy(message = ""))
                )
        )

        setupViewModel()

        //when
        viewModel.init(confirmationCode = confirmationCode, fromPush = false)

        //then
        currentState.hotelMessages isEqualTo null
    }

    @Suppress("LongMethod")
    private fun registerDefaultValues() {
        registerDefaultValue(
                Trip::class,
                FakeModels.tripModel().copy(
                        confirmationNumber = confirmationCode,
                        propertyCode = propertyCode,
                        startDate = startDate,
                        endDate = endDate,
                        itemId = itemId
                )
        )

        registerDefaultValue(
                TripsModel::class,
                FakeModels.tripsModel().copy(
                        status = TripStatus.ACTIVE,
                        trips = listOf(
                                defaultData<Trip>(),
                                defaultData<Trip>().copy(confirmationNumber = newConfirmationCode)
                        )
                )
        )

        registerDefaultValue(
                UserRewardsModel::class,
                defaultData<UserRewardsModel>().copy(
                        rewardsNumber = rewardsNumber,
                        currentLevelType = "currentLevelType"
                )
        )

        registerDefaultValue(
                PropertyInfoModel::class,
                defaultData<PropertyInfoModel>().copy(
                        propertyName = propertyName,
                        propertyCode = propertyCode,
                        brandCode = brandCode,
                        timeZone = null
                )
        )

        registerDefaultValue(
                UpgradeOption::class,
                defaultData<UpgradeOption>().copy(
                        roomId = roomId,
                        previouslyRequested = false
                )
        )

        registerDefaultValue(
                NUATripStatusModel::class,
                FakeModels.snaStatus().copy(
                        tripId = confirmationCode,
                        status = NUATripStatus.ELIGIBLE,
                        upgradeOptions = listOf(defaultData<UpgradeOption>()),
                        hideNUAStatus = false
                )
        )

        registerDefaultValue(
                TripUpdateType::class,
                TripUpdateType.INFO
        )

        registerDefaultValue(
                TripUpdateItem::class,
                defaultData<TripUpdateItem>().copy(
                        tripUpdateType = TripUpdateType.INFO
                )
        )

        registerDefaultValue(
                TripUpdate::class,
                TripUpdate.THANKS_FOR_STAYING
        )

        registerDefaultValue(
                TripUpdateModel::class,
                defaultData<TripUpdateModel>().copy(
                        tripUpdate = TripUpdate.THANKS_FOR_STAYING

                )
        )

        registerDefaultValue(
                TripDetailsModel::class,
                FakeModels.tripDetailsMock().copy(
                        updates = mapOf(
                                Pair(
                                        TripUpdateType.LATE_CHECK_OUT,
                                        defaultData<TripUpdateModel>().copy(isRead = false)
                                )
                        )
                )
        )

        registerDefaultValue(
                PropertyPoliciesModel::class,
                defaultData<PropertyPoliciesModel>()
        )

        registerDefaultValue(
                PropertyMessageCategory::class,
                defaultData<PropertyMessageCategory>().copy(
                        code = "alerts"
                )
        )

        registerDefaultValue(
                PropertyMessage::class,
                defaultData<PropertyMessage>().copy(
                        message = message,
                        categories = listOf(defaultData<PropertyMessageCategory>())
                )
        )

        registerDefaultValue(
                PropertyMessagesModel::class,
                defaultData<PropertyMessagesModel>().copy(
                        propertyMessages = listOf(defaultData<PropertyMessage>())
                )
        )
    }

    @Suppress("LongMethod")
    private fun setupInitialMocks() {
        every {
            tripsRepository.getTrips(
                    status = TripStatus.ACTIVE
            )
        } returns mockCustomerModelStateSuccess(defaultData<TripsModel>())

        every {
            userRepository.rewards
        } returns mockCustomerModelStateSuccess(defaultData<UserRewardsModel>())

        every {
            propertyRepository.getPropertyInformation(
                    propertyCode = propertyCode
            )
        } returns mockModelStateSuccess(
                defaultData<PropertyInfoModel>()
        )

        coEvery {
            nuaRepository.getNUAStatusFromDao(tripId = confirmationCode)
        } returns defaultData<NUATripStatusModel>()

        every {
            nuaRepository.getTripNUAStatus(confirmationCode)
        } returns nuaStatusModelState

        every {
            nuaRepository.getTripNUAStatus(newConfirmationCode)
        } returns nuaStatusModelState

        every {
            nuaStatusModelState.observeNUAStatus()
        } returns flowOf(
                LoadingState.Success(
                        defaultData<NUATripStatusModel>()
                )
        )

        coEvery {
            nuaRepository.cancelNUARequest(
                    tripId = confirmationCode, propertyId = propertyCode
            )
        } returns LoadingState.Success(Unit)

        every {
            tripsRepository.getTripDetails(confirmationCode)
        } returns tripDetailsModelState

        every {
            tripsRepository.getTripDetails(newConfirmationCode)
        } returns tripDetailsModelState

        every {
            tripDetailsModelState.observeTripDetails()
        } returns flowOf(
                LoadingState.Success(
                        defaultData<TripDetailsModel>()
                )
        )

        justRun {
            tripDetailsModelState.forceUpdate()
        }

        justRun {
            nuaStatusModelState.forceUpdate()
        }

        coEvery {
            tripsRepository.setReadForTripUpdateType(confirmationCode, TripUpdateType.INFO)
        } returns Unit

        every {
            propertyRepository.getPolicyInformation(propertyCode = propertyCode)
        } returns mockModelStateSuccess(defaultData<PropertyPoliciesModel>())

        every {
            propertyRepository.getMessages(propertyCode = propertyCode)
        } returns mockModelStateSuccess(defaultData<PropertyMessagesModel>())
    }
}
