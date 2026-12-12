package com.marriott.mrt.v10.features.trips.sub_features.guest_experience.view_model

import android.content.SharedPreferences
import com.marriott.lockframework.v2.model.MobileKeyVendor
import com.marriott.mrt.MainApplication
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_api.network.LoadingState
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.core.util.AuthManager
import com.marriott.mrt.core_test.DataDefaults.defaultData
import com.marriott.mrt.core_test.DataDefaults.registerDefaultValue
import com.marriott.mrt.core_test.MarriottBaseViewModelTest
import com.marriott.mrt.core_test.isEqualTo
import com.marriott.mrt.core_test.isNotEqualTo
import com.marriott.mrt.v10.core.persistence.models.config.ConfigModel
import com.marriott.mrt.v10.core.persistence.models.config.ConfigModelKeys
import com.marriott.mrt.v10.core.persistence.models.config.getGenericMobileNativeAppPhoneNumbers
import com.marriott.mrt.v10.core.persistence.models.dem.DEMContent
import com.marriott.mrt.v10.core.persistence.models.dem.DEMModel
import com.marriott.mrt.v10.core.persistence.models.feature_flag.FeatureFlagEntry
import com.marriott.mrt.v10.core.persistence.models.mobile_key.DeviceRegistrationStatus
import com.marriott.mrt.v10.core.persistence.models.nightly_upgrade.NUATripStatus
import com.marriott.mrt.v10.core.persistence.models.nightly_upgrade.NUATripStatusModel
import com.marriott.mrt.v10.core.persistence.models.traveler_content.DestinationType
import com.marriott.mrt.v10.core.persistence.models.traveler_content.TravelerDestinationModel
import com.marriott.mrt.v10.core.persistence.models.trips.HousekeepingSelection
import com.marriott.mrt.v10.core.persistence.models.trips.Status
import com.marriott.mrt.v10.core.persistence.models.trips.StayStatus
import com.marriott.mrt.v10.core.persistence.models.trips.Trip
import com.marriott.mrt.v10.core.persistence.models.trips.TripDetailsModel
import com.marriott.mrt.v10.core.persistence.models.trips.TripStatus
import com.marriott.mrt.v10.core.persistence.models.trips.TripsModel
import com.marriott.mrt.v10.core.persistence.models.trips.TripsRoomDetailsModel
import com.marriott.mrt.v10.core.persistence.models.user.UserInfoModel
import com.marriott.mrt.v10.core.persistence.models.user.UserRewardsModel
import com.marriott.mrt.v10.core.repositories.MRTCustomerModelState
import com.marriott.mrt.v10.core.repositories.MRTModelState
import com.marriott.mrt.v10.core.repositories.cobrand.CoBrandRepository
import com.marriott.mrt.v10.core.repositories.config.ConfigRepository
import com.marriott.mrt.v10.core.repositories.dem.DEMContentRepository
import com.marriott.mrt.v10.core.repositories.dem.TargetMbox
import com.marriott.mrt.v10.core.repositories.feature_flag.FeatureFlagRepository
import com.marriott.mrt.v10.core.repositories.mobile_key.MobileKeyRepository
import com.marriott.mrt.v10.core.repositories.nightly_upgrade.NUARepository
import com.marriott.mrt.v10.core.repositories.nightly_upgrade.observeNUAStatus
import com.marriott.mrt.v10.core.repositories.properties.PropertyRepository
import com.marriott.mrt.v10.core.repositories.traveler_content.TravelerContentRepository
import com.marriott.mrt.v10.core.repositories.trips.TripsRepository
import com.marriott.mrt.v10.core.repositories.trips.observeTripDetails
import com.marriott.mrt.v10.core.repositories.trips.observeTrips
import com.marriott.mrt.v10.core.repositories.upsell.RoomUpgradeRepository
import com.marriott.mrt.v10.core.repositories.user.UserRepository
import com.marriott.mrt.v10.core.repositories.user.observeUser
import com.marriott.mrt.v10.core.repositories.wishlist.WishlistRepository
import com.marriott.mrt.v10.core.util.URLUtils
import com.marriott.mrt.v10.core.util.date.MRTDateResolver
import com.marriott.mrt.v10.features.loyalty.actionable_sharing.view_model.ActionableShareAnalytics
import com.marriott.mrt.v10.features.trips.common.CoachMessage
import com.marriott.mrt.v10.features.trips.common.RegistrationResult
import com.marriott.mrt.v10.features.trips.common.VerifyDeviceRegistrationParams
import com.marriott.mrt.v10.features.trips.common.actiondialog.ActionDialogResult
import com.marriott.mrt.v10.features.trips.common.util.TripUtils
import com.marriott.mrt.v10.features.trips.common.util.TripUtils.findReservationUrl
import com.marriott.mrt.v10.features.trips.common.util.TripsContentProvider
import com.marriott.mrt.v10.features.trips.sub_features.guest_experience.analytics.GuestExperienceAnalytics
import com.marriott.mrt.v10.features.trips.sub_features.guest_experience.analytics.GuestExperienceWishlistAnalytics
import com.marriott.mrt.v10.features.trips.sub_features.guest_experience.view_model.GuestExperienceEvents.GuestExperienceNavEvents
import com.marriott.mrt.v10.features.trips.sub_features.guest_experience.view_model.nested_view_model.GuestExperienceSharedData
import com.marriott.mrt.v10.features.trips.sub_features.mobile_key.common.MobileKeyCardAnalytics
import com.marriott.mrt.v10.features.trips.sub_features.sonder_prearrival.TripsSonderAnalytics
import com.marriott.mrt.v10.model.property.PropertyAmenitiesModel
import com.marriott.mrt.v10.model.property.PropertyAttraction
import com.marriott.mrt.v10.model.property.PropertyAttractionsModel
import com.marriott.mrt.v10.model.property.PropertyDining
import com.marriott.mrt.v10.model.property.PropertyDiningModel
import com.marriott.mrt.v10.model.property.PropertyInfoModel
import com.marriott.mrt.v10.model.property.PropertyMediaModel
import com.marriott.mrt.v10.model.property.PropertyPoliciesModel
import com.marriott.mrt.v10.ui.common.brands.BrandInfo
import com.marriott.mrt.v10.utils.FakeModels
import com.marriott.mrt.v10.utils.mockModelStateSuccess
import io.mockk.coEvery
import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkObject
import io.mockk.mockkStatic
import io.mockk.unmockkAll
import io.mockk.verify
import kotlinx.coroutines.flow.flowOf
import org.junit.After
import org.junit.Before
import org.junit.Test
import java.util.Locale

class GuestExperienceViewModelTest :
    MarriottBaseViewModelTest<GuestExperienceState, GuestExperienceEvents, GuestExperienceViewModel>() {

    private val mainApplication: MainApplication = mockk(relaxed = true)
    private val userRepository: UserRepository = mockk(relaxed = true)
    private val configRepository: ConfigRepository = mockk(relaxed = true)
    private val tripsRepository: TripsRepository = mockk(relaxed = true)
    private val featureFlagRepository: FeatureFlagRepository = mockk(relaxed = true)
    private val demRepository: DEMContentRepository = mockk(relaxed = true)
    private val propertyRepository: PropertyRepository = mockk(relaxed = true)
    private val wishlistRepository: WishlistRepository = mockk(relaxed = true)
    private val roomUpgradeRepository: RoomUpgradeRepository = mockk(relaxed = true)
    private val travelerContentRepository: TravelerContentRepository = mockk(relaxed = true)
    private val brandInfo: BrandInfo = mockk(relaxed = true)
    private val dateResolver: MRTDateResolver = mockk(relaxed = true)
    private val contentResolver: MRTContentResolver = mockk(relaxed = true)
    private val tripsContentProvider: TripsContentProvider = mockk(relaxed = true)
    private val guestExperienceAnalytics: GuestExperienceAnalytics = mockk(relaxed = true)
    private val wishlistAnalytics: GuestExperienceWishlistAnalytics = mockk(relaxed = true)
    private val authManager: AuthManager = mockk(relaxed = true)
    private val sharedPrefs: SharedPreferences = mockk(relaxed = true)
    private val nuaRepository: NUARepository = mockk(relaxed = true)
    private val actionableShareAnalytics: ActionableShareAnalytics = mockk(relaxed = true)
    private val mobileKeyAnalytics: MobileKeyCardAnalytics = mockk(relaxed = true)
    private val mobileKeyRepository: MobileKeyRepository = mockk(relaxed = true)
    private val nuaTripStatusModel: MRTModelState<NUATripStatusModel> = mockk(relaxed = true)
    private val tripsModelState: MRTCustomerModelState<TripsModel> = mockk(relaxed = true)
    private val userInfoModelState: MRTCustomerModelState<UserInfoModel> = mockk(relaxed = true)
    private val actionDialogResult: ActionDialogResult = mockk(relaxed = true)
    private val tripsDetailsModelState: MRTCustomerModelState<TripDetailsModel> =
            mockk(relaxed = true)
    private val sonderAnalytics: TripsSonderAnalytics = mockk(relaxed = true)
    private val coBrandRepository: CoBrandRepository = mockk(relaxed = true)

    private val tripId = "999999999"
    private val propertyCode = "BOSLW"
    private val propertyName = "propertyName"
    private val countryCode = "US"
    private val addressCity = "addressCity"
    private val sharedKeyToken = "sharedToken"
    private val roomNumber = "101A"
    private val startDate = "2024-01-02"
    private val endDate = "2024-01-09"
    private var itemId: String = "2021-01-09"
    private var cancellationNumber: String = ""
    private val brandCode = "JW"

    override fun viewModelProvider(): GuestExperienceViewModel =
            GuestExperienceViewModel(
                    userRepository = userRepository,
                    tripsRepository = tripsRepository,
                    configRepository = configRepository,
                    demRepository = demRepository,
                    propertyRepository = propertyRepository,
                    wishlistRepository = wishlistRepository,
                    featureFlagRepository = featureFlagRepository,
                    roomUpgradeRepository = roomUpgradeRepository,
                    travelerContentRepository = travelerContentRepository,
                    brandInfo = brandInfo,
                    dateResolver = dateResolver,
                    contentResolver = contentResolver,
                    tripsContentProvider = tripsContentProvider,
                    guestExperienceAnalytics = guestExperienceAnalytics,
                    wishlistAnalytics = wishlistAnalytics,
                    sonderAnalytics = sonderAnalytics,
                    authManager = authManager,
                    sharedPrefs = sharedPrefs,
                    nuaRepository = nuaRepository,
                    actionableShareAnalytics = actionableShareAnalytics,
                    mobileKeyAnalytics = mobileKeyAnalytics,
                    mobileKeyRepository = mobileKeyRepository,
                    coBrandRepository = coBrandRepository
            )

    @Before
    fun setUp() {
        super.setup()
        mockDataForInit()
    }

    @After
    override fun tearDown() {
        super.tearDown()
        unmockkAll()
    }

    @Test
    fun `given viewModel is initialized when building initial state then initial state is built correctly`() {
        setupViewModel()

        viewModel.initTrip(tripId, "", "")
        currentState.propertyName isEqualTo "propertyName"
        currentState.status = Status.CHECK_IN_ELIGIBLE
        currentState.heroItem isNotEqualTo null
    }

    @Test
    fun `when onHeroViewClicked() is clicked then navigate to hotel details`() {
        setupViewModel()
        viewModel.initTrip(tripId, "", "")
        viewModel.onHeroViewClicked()

        verifyEvent(
                GuestExperienceNavEvents.NavigateToHotelDetails(
                        propertyCode
                )
        )
    }

    @Test
    fun `given onModifyReservation() is clicked when nua status is empty then Display ModifyReservationConfirmation dialog`() {
        val modifyText = "ModifyText"
        every {
            tripsContentProvider.getUnableToModifyReservationTextForNUA(
                    any(), any(), any()
            )
        } returns ""
        every {
            tripsContentProvider.modifyReservationDialogBody(any(), any())
        } returns modifyText

        setupViewModel()
        viewModel.initTrip(tripId, "", "")
        viewModel.onModifyReservationClicked()

        verifyEvent(
                GuestExperienceEvents.DisplayModifyBookingConfirmationDialog(modifyText)
        )
    }

    @Test
    fun `given modify reservation is clicked calls when isRedemption is true then validate action navigate to web`() {
        val testUrl = "www.resUrl.com"
        every { tripsDetailsModelState.observeTripDetails() } returns flowOf(
                LoadingState.Success(
                        defaultData<TripDetailsModel>().copy(
                                isRedemption = true
                        )
                )
        )
        every { tripsRepository.getTripDetails(tripId) } returns tripsDetailsModelState

        val configModel = FakeModels.configModel()
        coEvery { configRepository.config() } returns flowOf(configModel)
        every { configModel.findReservationUrl(any()) } returns testUrl

        setupViewModel()
        viewModel.initTrip(tripId, "", "")
        viewModel.onModifyReservationClicked()

        verifyEvent(
                GuestExperienceNavEvents.NavigateToWeb(testUrl)
        )
    }

    @Test
    fun `given modify reservation is clicked calls when isVistana is false then display confirmation dialog`() {
        val modifyText = "notVistana"

        every {
            tripsContentProvider.modifyReservationDialogBody(any(), any())
        } returns modifyText

        setupViewModel()
        viewModel.initTrip(tripId, "", "")
        viewModel.onModifyReservationClicked()

        verifyEvent(
                GuestExperienceEvents.DisplayModifyBookingConfirmationDialog(modifyText)
        )
    }

    @Test
    fun `given modify reservation is clicked when isVistana is true then validate action navigate to NavigateToDialer`() {
        every { tripsDetailsModelState.observeTripDetails() } returns flowOf(
                LoadingState.Success(
                        defaultData<TripDetailsModel>().copy(
                                isVistana = true
                        )
                )
        )
        every { tripsRepository.getTripDetails(tripId) } returns tripsDetailsModelState

        val phoneNumber = "123456"
        val configModel = FakeModels.configModel()
        coEvery { configRepository.config() } returns flowOf(configModel)
        mockkStatic(ConfigModel::getGenericMobileNativeAppPhoneNumbers)
        every {
            configModel.getGenericMobileNativeAppPhoneNumbers(
                    key = ConfigModelKeys.KEY_VISTANA_DIRECT_NUMBER,
                    contentResolver = contentResolver
            )
        } returns phoneNumber

        setupViewModel()
        viewModel.initTrip(tripId, "", "")
        viewModel.onModifyReservationClicked()
        verifyEvent(
                GuestExperienceNavEvents.NavigateToDialer(phoneNumber)
        )
    }

    @Test
    fun `given onModifyReservation() is clicked when nua status is not empty then Display Toast`() {
        coEvery {
            featureFlagRepository.isFlagEnabled(
                    FeatureFlagEntry.MRT_GUEST_EXPERIENCE_COACH_MARKS
            )
        } returns false
        every { tripsRepository.getBellIconCoachMarkShownForUserKey() } returns true
        registerDefaultValue(
                Trip::class,
                defaultData<Trip>().copy(
                        propertyCode = propertyCode
                )
        )

        every {
            tripsContentProvider.getUnableToModifyReservationTextForNUA(
                    any(), any(), any()
            )
        } returns "nuaStatus"
        setupViewModel()
        viewModel.initTrip(tripId, "", "")
        viewModel.onModifyReservationClicked()

        verifyEvent(
                GuestExperienceEvents.DisplayToast("nuaStatus", true)
        )
    }

    @Test
    fun `when onRequestMobileKeyClicked() is clicked then validate action Show mobile Key access prompts`() {
        registerDefaultValue(
                PropertyInfoModel::class,
                defaultData<PropertyInfoModel>().copy(
                        brandCode = brandCode
                )
        )
        setupViewModel()
        viewModel.initTrip(tripId, "", "")
        viewModel.onRequestMobileKeyClicked()

        verifyEvent(
                GuestExperienceEvents.ShowMobileKeyAccessPrompts(
                        brandCode = brandCode,
                        analyticsPageName = guestExperienceAnalytics.pageName()
                )
        )
    }

    @Test
    fun `when navAction is External DeepLink Notification then validate action ShowActionDialog`() {
        setupViewModel()
        viewModel.initTrip(tripId, "EL", "surveyId")

        verifyEvent(
                GuestExperienceEvents.ShowActionDialog(
                        title = R.string.PLAN_YOUR_STAY_TITLE,
                        subtitle = R.string.PLAN_YOUR_STAY_DESCRIPTION,
                        button = R.string.LEARN_MORE,
                        brandCode = brandCode
                )
        )
    }

    @Test
    fun `when navAction is Proactive Survey Notification then validate action ShowActionDialog`() {
        setupViewModel()
        viewModel.initTrip(tripId, "ISS", "surveyId")

        verifyEvent(
                GuestExperienceEvents.ShowInStaySurvey(
                        surveyId = "surveyId"

                )
        )
    }

    @Test
    fun `given handleWhatToExpectLinkClick() is clicked when isHvmbFeatureEnabled true and isBrowserAuthRequired true then validate action NavigateToBrowserAuth`() {
        every { URLUtils.isBrowserAuthRequired(any()) } returns true
        setupViewModel()
        viewModel.initTrip(tripId, "", "")
        viewModel.handleWhatToExpectLinkClick()

        verifyEvent(
                GuestExperienceNavEvents.NavigateToWeb("BOSLW?mimdevice=app")
        )
    }

    @Test
    fun `given handleWhatToExpectLinkClick() is clicked when isHvmbFeatureEnabled is false and isBrowserAuthRequired is false then validate action NavigateToWeb`() {
        registerDefaultValue(
                GuestExperienceSharedData::class,
                defaultData<GuestExperienceSharedData>().copy(
                        planYourStayUrl = "url"
                )
        )
        every { URLUtils.isBrowserAuthRequired(any()) } returns false
        setupViewModel()
        viewModel.initTrip(tripId, "", "")
        viewModel.handleWhatToExpectLinkClick()

        verifyEvent(
                GuestExperienceNavEvents.NavigateToWeb("BOSLW?mimdevice=app")
        )
    }

    @Test
    fun `when navAction is return false then track analytics for trackAJOPageOpen`() {
        every { TripUtils.shouldTriggerPreArrivalAJO(any(), any(), any()) } returns true

        setupViewModel()
        viewModel.initTrip(tripId, "", "")

        verify {
            guestExperienceAnalytics.trackAJOPageOpen(
                    propertyName = propertyName,
                    propertyCode = propertyCode,
                    brandCode = brandCode
            )
        }
    }

    @Test
    fun `when onBackPressed() is clicked and track analytics then validate action`() {
        setupViewModel()
        viewModel.initTrip(tripId, "", "")
        viewModel.onBackPressed()

        verify {
            guestExperienceAnalytics.trackGuestExperienceAction(
                    GuestExperienceAnalytics.GuestExperienceActions.HERO_BACK
            )
        }

        verifyEvent(
                GuestExperienceNavEvents.NavigateBack
        )

    }

    @Test
    fun `when onClickTripUpdates() is clicked and track TripUpdates analytics then validate action`() {
        setupViewModel()
        viewModel.initTrip(tripId, "", "")
        viewModel.onClickTripUpdates()

        verify {
            guestExperienceAnalytics.trackTripUpdatesClick(
                    currentState.hasTripUpdate
            )
        }

        verifyEvent(
                GuestExperienceNavEvents.NavigateToTripUpdates(tripId)
        )
    }

    @Test
    fun `when tripDetails response is error then validate action DisplayToast`() {
        every { tripsDetailsModelState.observeTripDetails() } returns flowOf(
                LoadingState.Error()
        )
        every { tripsRepository.getTripDetails(tripId) } returns tripsDetailsModelState

        setupViewModel()
        viewModel.initTrip(tripId, "", "")

        verifyEvent(
                GuestExperienceEvents.DisplayToast(
                        contentResolver.getString(R.string.API_ERROR_API_IS_DOWN_MESSAGE),
                        true
                )
        )
    }

    @Test
    fun `when Bell icon coachMark shown for userKey is returning false then validate event DisplayCoachMarks`() {
        every { tripsRepository.getBellIconCoachMarkShownForUserKey() } returns false

        setupViewModel()
        viewModel.initTrip(tripId, "", "")

        verifyEvent(
                GuestExperienceEvents.DisplayCoachMarks(
                        listOf(
                                CoachMessage(
                                        anchorId = R.id.guest_experience_trip_updates_button,
                                        title = R.string.GUEST_EXPERIENCE_BELL_ICON_COACH_MARK_TITLE,
                                        body = R.string.GUEST_EXPERIENCE_BELL_ICON_COACH_MARK_BODY,
                                        button = R.string.GENERAL_OK_BUTTON
                                )
                        )
                )
        )

    }

    @Test
    fun `when onMobileKeyPermissions Granted then validate action navigate mobile key term and conditions`() {
        setupViewModel()
        viewModel.onMobileKeyPermissionsGranted()

        verifyEvent(GuestExperienceNavEvents.NavigateToMobileKeyTermsAndConditions)
    }

    @Test
    fun `when handleDialogResultAction calls and actionDialogResult is positivePressed then validate what to expect link click`() {
        setupViewModel()
        every { actionDialogResult.titleRes } returns R.string.PLAN_YOUR_STAY_TITLE
        every { actionDialogResult.positivePressed } returns true
        viewModel.handleDialogResultAction(actionDialogResult)
        viewModel.initTrip(tripId, "", "")
        viewModel.handleWhatToExpectLinkClick()

        verifyEvent(
                GuestExperienceNavEvents.NavigateToWeb("BOSLW?mimdevice=app")
        )
    }

    @Test
    fun `when handleDialogResultAction calls and actionDialogResult is not positivePressed then validate showPreArrivalAJO`() {
        every { TripUtils.shouldTriggerPreArrivalAJO(any(), any(), any()) } returns true
        every { actionDialogResult.titleRes } returns R.string.PLAN_YOUR_STAY_TITLE
        every { actionDialogResult.positivePressed } returns false

        setupViewModel()
        viewModel.handleDialogResultAction(actionDialogResult)
        viewModel.initTrip(tripId, "", "")

        verify {
            guestExperienceAnalytics.trackAJOPageOpen(
                    propertyName = propertyName,
                    propertyCode = propertyCode,
                    brandCode = brandCode
            )
        }
    }

    @Test
    fun `when propertyInfoModel in not null then track analytics addPropertyData`() {
        setupViewModel()
        viewModel.initTrip(tripId, "", "")

        verify {
            guestExperienceAnalytics.addPropertyData(
                    brandCode = brandCode,
                    propertyCode = propertyCode,
                    propertyCity = addressCity,
                    propertyCountry = countryCode
            )
        }
    }

    @Test
    fun `given attemptMobileKeyRegistration is call when RegistrationResult result is error then validate action`() {
        setupViewModel()
        viewModel.initTrip(tripId, "", "")
        coEvery {
            viewModel.verifyDeviceRegistration(
                    VerifyDeviceRegistrationParams(
                            any(),
                            any(),
                            any(),
                            any(),
                            any(),
                            sharedKeyToken = sharedKeyToken,
                            roomNumber = roomNumber,
                            any(),
                            any()
                    )
            )
        } returns RegistrationResult.Error(errorMessage = "error", isMaxAttempt = true)
        viewModel.attemptMobileKeyRegistration()

        verifyEvent(
                GuestExperienceEvents.DisplayMobileKeyDownloadError("3051112222")
        )
    }

    private fun mockDataForInit() {
        mockObjects()
        mockFeatureFlags()
        mockTripDetails()
        mockTripUnReadUpdates()
        mockTripNUAStatus()
        mockTripAndPropertyInfo()
        mockUserInfo()
        mockUserRewards()
        mockConfigRepo()
        mockPropertyInformation()
        mockDemContentList()
        mockDemContent()
        mockPolicyInformation()
        mockDiningAndActivities()
        mockTravelDestination()
        mockPropertyAmenities()
    }

    private fun mockTravelDestination() {
        coEvery {
            travelerContentRepository.getTravelerDestination(
                    latitude = any(),
                    longitude = any(),
                    regionCode = any(),
                    countryCode = any()
            ).value()
        } returns defaultData<TravelerDestinationModel>()
    }

    private fun mockObjects() {
        mockkObject(MainApplication)
        every { MainApplication.instance } returns mainApplication
        mockkObject(TripUtils)
        mockkObject(URLUtils)
        Locale.setDefault(Locale.ENGLISH)
        registerDefaultDataForSharedData()
    }

    private fun mockDiningAndActivities() {
        every {
            propertyRepository.getDining(
                    propertyCode = propertyCode
            )
        } returns mockModelStateSuccess(
                defaultData<PropertyDiningModel>().copy(
                        diningList = listOf(
                                defaultData<PropertyDining>().copy(
                                        name = "testString",
                                        onProperty = false
                                )
                        )
                )
        )
        every {
            propertyRepository.getMedia(
                    propertyCode = propertyCode
            )
        } returns mockModelStateSuccess(
                defaultData<PropertyMediaModel>().copy(
                        propertyCode = propertyCode,
                )
        )
        every {
            propertyRepository.getAttractions(
                    propertyCode = propertyCode
            )
        } returns mockModelStateSuccess(
                defaultData<PropertyAttractionsModel>().copy(
                        propertyCode = propertyCode,
                        attractionsList = listOf(
                                defaultData<PropertyAttraction>().copy(name = "first"),
                        ),
                        total = 1
                )
        )
    }

    private fun mockDemContent() {
        coEvery {
            demRepository.fetchDynamicContent(
                    targetKey = any(),
                    cachePolicy = any(),
                    targetExpPolicy = any()
            )
        } returns flowOf(
                LoadingState.Success(
                        ArrayList<DEMModel>(
                                listOf(
                                        defaultData<DEMModel>().copy(
                                                adobeTargetKey = TargetMbox.Trips.STAY_DETAILS_BRAND_CONTENT.mbox,
                                                demContentList = mutableListOf(
                                                        defaultData<DEMContent>().copy(
                                                                headLineText = "headlineText",
                                                                destinationUrl = "destinationUrl",
                                                                adobeTargetKey = TargetMbox.Trips.STAY_DETAILS_BRAND_CONTENT.mbox
                                                        )
                                                )
                                        )
                                )
                        )
                )
        )
    }

    private fun mockUserInfo() {
        every { userRepository.userInfo } returns userInfoModelState
        every { userInfoModelState.observeUser() } returns
                flowOf(
                        LoadingState.Success(
                                defaultData<UserInfoModel>().copy(
                                        customerId = "id",
                                        lastName = "lname"
                                )
                        )
                )
    }

    private fun mockPolicyInformation() {
        every {
            propertyRepository.getPolicyInformation(propertyCode).observe(any(), any())
        } returns flowOf(
                LoadingState.Success(
                        PropertyPoliciesModel(
                                propertyCode = propertyCode
                        )
                )
        )
    }

    private fun mockDemContentList() {
        coEvery {
            demRepository.fetchDynamicContent(
                    demList = any(),
                    any(),
                    any()
            )
        } returns flowOf(
                LoadingState.Success(
                        arrayListOf(
                                defaultData<DEMModel>().copy(
                                        adobeTargetKey = TargetMbox.Trips.STAY_DETAILS_SHOPPING.mbox,
                                        demContentList = mutableListOf(
                                                defaultData<DEMContent>().copy(
                                                        adobeTargetKey = TargetMbox.Trips.STAY_DETAILS_SHOPPING.mbox
                                                )
                                        )
                                )
                        )

                )
        )
    }

    private fun mockPropertyInformation() {
        every {
            propertyRepository.getPropertyInformation(
                    propertyCode
            )
        } returns mockModelStateSuccess(
                defaultData<PropertyInfoModel>().copy(
                        propertyCode = propertyCode,
                        propertyName = propertyName,
                        brandCode = brandCode,
                        countryCode = countryCode,
                        addressCity = addressCity,
                        phones = listOf("3051112222")
                )
        )
    }

    private fun mockConfigRepo() {
        every { configRepository.config() } returns flowOf(
                defaultData<ConfigModel>()
        )
    }

    private fun mockUserRewards() {
        every { userRepository.rewards.observeUser() } returns
                flowOf(
                        LoadingState.Success(
                                defaultData<UserRewardsModel>().copy(
                                        altCustomerId = ""
                                )
                        )
                )
    }

    private fun mockTripAndPropertyInfo() {
        val trip = Trip(
                confirmationNumber = tripId,
                propertyCode = propertyCode,
                itemId = itemId,
                startDate = startDate,
                endDate = endDate,
                cancellationNumber = cancellationNumber
        )
        coEvery { tripsModelState.observeTrips() } returns flowOf(
                LoadingState.Success(
                        FakeModels.tripsModel(
                                status = TripStatus.ACTIVE,
                                trips = listOf(trip)
                        )
                )
        )
        every { tripsRepository.getTrips(TripStatus.ACTIVE) } returns tripsModelState
    }

    private fun mockTripNUAStatus() {
        every { nuaTripStatusModel.observeNUAStatus() } returns flowOf(
                LoadingState.Success(
                        defaultData<NUATripStatusModel>().copy(
                                status = NUATripStatus.ELIGIBLE
                        )
                )
        )
        every { nuaRepository.getTripNUAStatus(tripId) } returns nuaTripStatusModel
    }

    private fun mockTripUnReadUpdates() {
        every { tripsRepository.hasUnreadTripUpdate(tripId) } returns
                flowOf(true)
    }

    private fun mockTripDetails() {
        registerDefaultValue(
                HousekeepingSelection::class,
                HousekeepingSelection.NONE
        )
        every { tripsDetailsModelState.observeTripDetails() } returns flowOf(
                LoadingState.Success(
                        defaultData<TripDetailsModel>().copy(
                                status = Status.CHECK_IN_ELIGIBLE,
                                roomDetails = defaultData<TripsRoomDetailsModel>().copy(
                                        isRoomNumberHidden = false,
                                        roomName = "roomName",
                                        roomNumber = roomNumber,
                                        lockVendor = defaultData<MobileKeyVendor>()
                                ),
                                mobileKeyRegistrationStatus = DeviceRegistrationStatus.REGISTERED
                        )
                )
        )
        every { tripsRepository.getTripDetails(tripId) } returns tripsDetailsModelState
    }

    private fun mockFeatureFlags() {
        coEvery {
            featureFlagRepository.isFlagEnabled(
                    FeatureFlagEntry.MRT_GUEST_EXPERIENCE_COACH_MARKS
            )
        } returns true
    }

    private fun mockPropertyAmenities() {
        every {
            propertyRepository.getAmenitiesInformation(
                    propertyCode
            )
        } returns mockModelStateSuccess(
                listOf(
                        defaultData<PropertyAmenitiesModel>()
                )
        )
    }

    private fun registerDefaultDataForSharedData() {
        registerDefaultValue(
                DestinationType::class,
                DestinationType.CITY
        )
        registerDefaultValue(
                NUATripStatus::class,
                NUATripStatus.ELIGIBLE
        )
        registerDefaultValue(
                Status::class,
                Status.NONE
        )
        registerDefaultValue(
                StayStatus::class,
                StayStatus.NONE
        )
        registerDefaultValue(
                GuestExperienceSharedData::class,
                defaultData<GuestExperienceSharedData>().copy(
                        planYourStayUrl = "url"
                )
        )
        registerDefaultValue(
                Trip::class,
                defaultData<Trip>().copy(
                        confirmationNumber = tripId,
                        propertyCode = propertyCode
                )
        )
        registerDefaultValue(
                MobileKeyVendor::class,
                MobileKeyVendor.ONITY
        )
    }
}
