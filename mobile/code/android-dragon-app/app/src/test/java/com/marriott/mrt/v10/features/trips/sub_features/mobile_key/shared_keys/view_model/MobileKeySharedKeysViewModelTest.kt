package com.marriott.mrt.v10.features.trips.sub_features.mobile_key.shared_keys.view_model

import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_api.network.LoadingState
import com.marriott.mrt.core.extensions.getOrDefault
import com.marriott.mrt.core.push.NotificationTypes
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.core_test.MarriottBaseViewModelTest
import com.marriott.mrt.core_test.isEqualTo
import com.marriott.mrt.core_test.isInstanceOf
import com.marriott.mrt.v10.core.persistence.models.shared_key.PendingInvite
import com.marriott.mrt.v10.core.persistence.models.shared_key.SharedKeyInvitesModel
import com.marriott.mrt.v10.core.persistence.models.shared_key.SharedKeyStatus
import com.marriott.mrt.v10.core.persistence.models.trips.SharedKeyInfoModel
import com.marriott.mrt.v10.core.persistence.models.trips.Status
import com.marriott.mrt.v10.core.persistence.models.trips.Trip
import com.marriott.mrt.v10.core.persistence.models.trips.TripDetailsModel
import com.marriott.mrt.v10.core.persistence.models.trips.TripStatus
import com.marriott.mrt.v10.core.persistence.models.trips.TripsModel
import com.marriott.mrt.v10.core.repositories.MRTCustomerModelState
import com.marriott.mrt.v10.core.repositories.MRTModelState
import com.marriott.mrt.v10.core.repositories.feature_flag.FeatureFlagRepository
import com.marriott.mrt.v10.core.repositories.observeNoCache
import com.marriott.mrt.v10.core.repositories.properties.PropertyRepository
import com.marriott.mrt.v10.core.repositories.shared_key.SharedKeyRepository
import com.marriott.mrt.v10.core.repositories.trips.TripsRepository
import com.marriott.mrt.v10.core.repositories.trips.observeTripDetails
import com.marriott.mrt.v10.core.repositories.trips.observeTrips
import com.marriott.mrt.v10.features.trips.sub_features.mobile_key.shared_keys.adapter.MobileKeySharedKeysEmptyViewItem
import com.marriott.mrt.v10.features.trips.sub_features.mobile_key.shared_keys.adapter.SharedKeyUserItem
import com.marriott.mrt.v10.features.trips.sub_features.mobile_key.shared_keys.adapter.SharedKeysIssuedItem
import com.marriott.mrt.v10.model.property.PropertyInfoModel
import com.marriott.mrt.v10.utils.FakeModels
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.flowOf
import org.junit.Before
import org.junit.Test

class MobileKeySharedKeysViewModelTest :
        MarriottBaseViewModelTest<MobileKeySharedKeysState, MobileKeySharedKeysEvents, MobileKeySharedKeysViewModel>() {

    private val tripsRepo: TripsRepository = mockk(relaxed = true)
    private val sharedKeyRepo: SharedKeyRepository = mockk(relaxed = true)
    private val propertyRepo: PropertyRepository = mockk(relaxed = true)
    private val featureFlagRepo: FeatureFlagRepository = mockk(relaxed = true)
    private val contentResolver: MRTContentResolver = mockk(relaxed = true)
    private val mobileKeySharedKeysAnalytics: MobileKeySharedKeysAnalytics = mockk(relaxed = true)
    private val tripsModelState: MRTCustomerModelState<TripsModel> = mockk(relaxed = true)
    private val tripDetailsState: MRTCustomerModelState<TripDetailsModel> = mockk(relaxed = true)
    private val propertyInfoState: MRTModelState<PropertyInfoModel> = mockk(relaxed = true)
    private val sharedKeyInviteModel: SharedKeyInvitesModel = mockk(relaxed = true)
    private val sharedKeyInfoModel: SharedKeyInfoModel = mockk(relaxed = true)

    private val tripId = "100"
    private val propertyCode = "BNAAV"
    private val sharedToken = "sharedToken"
    private val actionId = "actionId"
    private val stubbedContent = "Stubbed Content"
    private var trip: Trip = Trip(
            confirmationNumber = tripId,
            propertyCode = propertyCode,
            itemId = "123456789",
            startDate = "2021-01-09",
            endDate = "2021-01-09",
            cancellationNumber = ""
    )

    @Before
    fun testSetUp() {
        setupViewModel()
    }

    override fun viewModelProvider() = MobileKeySharedKeysViewModel(
            tripsRepo = tripsRepo,
            sharedKeyRepo = sharedKeyRepo,
            propertyRepo = propertyRepo,
            featureFlagRepo = featureFlagRepo,
            contentResolver = contentResolver,
            mobileKeySharedKeysAnalytics = mobileKeySharedKeysAnalytics,
    )

    @Test
    fun `test initial state`() {
        viewModel.buildInitialState() isEqualTo MobileKeySharedKeysState()
    }

    @Test
    fun `test successful load trip, verify onUpdate`() {
        mockHappyPathTripsAndPropertyInfoCall()
        viewModel.init(tripId, "", "")
        verifyEvent(MobileKeySharedKeysEvents.OnUpdate)
    }

    @Test
    fun `test onRoomNumberToggle, verify roomNumber state is changed`() {
        assert(currentState.isRoomNumberHidden == true) // Default state true
        viewModel.onRoomNumberToggle(false)
        assert(currentState.isRoomNumberHidden == false)
        coVerify { tripsRepo.updateRoomNumberHidden("", any()) }
    }

    @Test
    fun `test mobileKeySharedKeysItemList isNotEmpty, createItemList with MenuItems`() {
        mockTripsHappyPath()
        mockPropertyInfoHappyPath()
        viewModel.init(tripId, sharedToken, actionId)
        currentState.mobileKeySharedKeysItemList[0].isInstanceOf(SharedKeyUserItem::class.java)
        currentState.mobileKeySharedKeysItemList[1].isInstanceOf(SharedKeysIssuedItem::class.java)
    }

    @Test
    fun `test mobileKeySharedKeysItemList isEmpty, createItemList with EmptyMenuItems`() {
        mockTripsHappyPath(false)
        mockPropertyInfoHappyPath()
        viewModel.init(tripId, "", "")
        currentState.mobileKeySharedKeysItemList[0].isInstanceOf(MobileKeySharedKeysEmptyViewItem::class.java)
    }

    @Test
    fun `test trips Details Failed`() {
        mockPropertyInfoHappyPath()
        every { contentResolver.getString(R.string.API_ERROR_API_IS_DOWN_MESSAGE, false) } returns stubbedContent
        every { tripsRepo.getTrips(TripStatus.ACTIVE) } returns tripsModelState
        every { tripsRepo.getTripDetails(tripId) } returns tripDetailsState
        coEvery { tripDetailsState.observeTripDetails() } returns flowOf(
                LoadingState.Error(
                        FakeModels.tripDetailsMock(
                                confirmationNumber = "confirmationNumber",
                                status = Status.CHECK_IN_ELIGIBLE,
                                isModifiable = true,
                                isCancellable = false,
                                numberOfRooms = 2
                        )
                )
        )
        coEvery { tripsModelState.observeTrips() } returns flowOf(
                LoadingState.Success(
                        FakeModels.tripsModel(
                                status = TripStatus.ACTIVE,
                                trips = listOf(trip)
                        )
                )
        )
        viewModel.init(tripId, "", "")
        verifyEvent(MobileKeySharedKeysEvents.DisplayErrorMessage(stubbedContent), atLeast = 1, atMost = 2)
    }

    @Test
    fun `test load Active Trips Failed`() {
        mockHappyPathTripsAndPropertyInfoCall()
        every { contentResolver.getString(R.string.API_ERROR_API_IS_DOWN_MESSAGE, false) } returns stubbedContent
        coEvery { tripsModelState.observeTrips() } returns flowOf(
                LoadingState.Error()
        )
        viewModel.init(tripId, "", "")
        verifyEvent(MobileKeySharedKeysEvents.DisplayErrorMessage(stubbedContent))
    }

    /**
     * Navigate Back & Up
     */
    @Test
    fun `test navigateBack no deeplink`() {
        mockHappyPathTripsAndPropertyInfoCall()
        viewModel.init(tripId, "", "")
        viewModel.navigateBack()
        verifyEvent(
                MobileKeySharedKeysEvents.NavigateBack
        )
    }

    @Test
    fun `test navigateBack with deeplink`() {
        mockHappyPathTripsAndPropertyInfoCall()
        viewModel.init(tripId, sharedToken, actionId)
        viewModel.navigateBack()
        verifyEvent(
                MobileKeySharedKeysEvents.NavigateUp
        )
    }

    /**
     * Shared Keys
     */
    @Test
    fun `test handleMenuSelection, Review Request status`() {
        mockHappyPathTripsAndPropertyInfoCall()
        mockSharedKeyHappyPath()
        viewModel.init(tripId, sharedToken, actionId)
        viewModel.handleMenuSelection(R.string.MOBILE_KEY_SHARING_REVIEW_REQUEST_STATUS, sharedToken)
        verifyEvent(
                showActionDialog(null)
        )
    }

    @Test
    fun `test handleMenuSelection, Delete Invitation`() {
        mockHappyPathTripsAndPropertyInfoCall()
        mockSharedKeyHappyPath()
        viewModel.init(tripId, sharedToken, actionId)
        viewModel.handleMenuSelection(R.string.MOBILE_KEY_SHARING_DELETE_INVITATION, sharedToken)
        verifyEvent(
                MobileKeySharedKeysEvents.ShowDeleteInvitationConfirmationDialog(sharedToken)
        )
    }

    @Test
    fun `test handleMenuSelection, Resend Invitation no URL`() {
        every { contentResolver.getString(R.string.MOBILE_KEY_SHARING_RESEND_ERROR_TRY_AGAIN) } returns stubbedContent
        mockHappyPathTripsAndPropertyInfoCall()
        mockSharedKeyHappyPath()
        viewModel.init(tripId, sharedToken, actionId)
        viewModel.handleMenuSelection(R.string.MOBILE_KEY_SHARING_RESEND_INVITATION, sharedToken)
        verifyEvent(
                MobileKeySharedKeysEvents.DisplayErrorMessage(stubbedContent)
        )
    }

    @Test
    fun `test handleMenuSelection, Resend Invitation with URL`() {
        mockHappyPathTripsAndPropertyInfoCall()
        mockSharedKeyHappyPath()
        every { sharedKeyInviteModel.pendingInvites } returns listOf(PendingInvite(sharedToken, "URL"))
        viewModel.init(tripId, sharedToken, actionId)
        viewModel.handleMenuSelection(R.string.MOBILE_KEY_SHARING_RESEND_INVITATION, sharedToken)
        verifyEvent(
                MobileKeySharedKeysEvents.NavigateToShare("")
        )
    }

    /**
     * Button clicks
     */
    @Test
    fun `test onShareYourKeyButtonClicked, User can't share keys`() {
        every { contentResolver.getString(R.string.MOBILE_KEY_SHARING_LIMIT_REACHED_MESSAGE) } returns stubbedContent
        mockHappyPathTripsAndPropertyInfoCall()
        viewModel.init(tripId, "", "")
        coEvery { tripDetailsState.observeTripDetails() } returns flowOf(
                LoadingState.Success(
                        FakeModels.tripDetailsMock(
                                // isKeyShareEligible false -> User can't share any more keys
                                isKeyShareEligible = false
                        )
                )
        )
        viewModel.onShareYourKeyButtonClicked()
        verifyEvent(
                MobileKeySharedKeysEvents.DisplayErrorMessage(stubbedContent)
        )
    }

    @Test
    fun `test onShareYourKeyButtonClicked, User can share keys, they are key Eligible`() {
        mockHappyPathTripsAndPropertyInfoCall()
        // isKeyShareEligible: Determines if user has reach max key shares
        coEvery { tripDetailsState.observeTripDetails() } returns flowOf(
                LoadingState.Success(
                        FakeModels.tripDetailsMock(
                                // Adding keyShareEligibile, to validate max key
                                isKeyShareEligible = true
                        )
                )
        )
        viewModel.init(tripId, "", "")
        viewModel.onShareYourKeyButtonClicked()
        verifyEvent(
                MobileKeySharedKeysEvents.ShowShareYourKey(tripId)
        )
    }

    @Test
    fun `test onEducationClicked`() {
        viewModel.onEducationTextClicked()
        verifyEvent(
                MobileKeySharedKeysEvents.NavigateToEducationScreen
        )
    }

    @Test
    fun `test onMoreOptionsClicked`() {
        val sharedKeyUser: SharedKeyUserItem = mockk(relaxed = true)
        viewModel.onMoreOptionsClicked(sharedKeyUser)
        verifyEvent(
                MobileKeySharedKeysEvents.NavigateToSharedMobileKeyMenu(
                        sharedKeyUser.status,
                        sharedKeyUser.sharedKeyToken
                )
        )
    }

    @Test
    fun `test user click onReviewRequested`() {
        val sharedKeyUser: SharedKeyUserItem = mockk(relaxed = true)
        viewModel.onReviewRequestClicked(sharedKeyUser.name.getOrDefault(), sharedKeyUser.sharedKeyToken)
        verifyEvent(
                MobileKeySharedKeysEvents.ShowActionDialog(
                        icon = R.drawable.ic_mobile_key_10,
                        titleString = contentResolver.getString(
                                R.string.MOBILE_KEY_SHARING_REQUEST_ACCESS_DIALOG_TITLE,
                                sharedKeyUser.name.getOrDefault()
                        ),
                        titleStyle = R.style.Text_SubTitle_XLarge,
                        subtitle = R.string.MOBILE_KEY_SHARING_REQUEST_ACCESS_DIALOG_SUBTITLE,
                        button = R.string.LABEL_APPROVE,
                        negativeButton = R.string.LABEL_DONT_ALLOW_OPT_IN,
                        dialogId = sharedKeyUser.sharedKeyToken,
                        brandCode = ""
                )
        )
    }

    // Delete invitation
    @Test
    fun `test Delete invitation, Success`() {
        coEvery { tripDetailsState.observe(any(), any()) } returns flowOf(
                LoadingState.Success(
                        FakeModels.tripDetailsMock(
                                confirmationNumber = "confirmationNumber",
                                status = Status.NONE,
                                isModifiable = true,
                                isCancellable = false,
                                numberOfRooms = 1,
                                sharedKeys = listOf(sharedKeyInfoModel)
                        )
                )
        )
        coEvery {
            sharedKeyRepo.updateSharedMobileKeyStatus(
                    any(),
                    any(),
                    SharedKeyStatus.REMOVED,
                    any()
            )
        } returns LoadingState.Success(Unit)
        mockHappyPathTripsAndPropertyInfoCall()
        viewModel.init(tripId, sharedToken, actionId)
        viewModel.deleteInvitation(sharedToken)
        coVerify {
            sharedKeyRepo.updateSharedMobileKeyStatus(
                    trip,
                    sharedToken,
                    SharedKeyStatus.REMOVED,
                    any()
            )
        }
        verifyEvent(
                MobileKeySharedKeysEvents.DisplayFullScreenProgressLoader(
                        true,
                        ""
                )
        )
        verifyEvent(
                MobileKeySharedKeysEvents.DisplayFullScreenProgressLoader(
                        false
                )
        )
        verifyEvent(
                MobileKeySharedKeysEvents.DisplayToast("")
        )
    }

    @Test
    fun `test Delete invitation, Failed`() {
        every {
            contentResolver.getString(R.string.MOBILE_KEY_SHARING_KEY_DELETE_INVITATION_ERROR_MESSAGE)
        } returns stubbedContent
        coEvery {
            sharedKeyRepo.updateSharedMobileKeyStatus(
                    any(),
                    any(),
                    SharedKeyStatus.EXPIRED,
                    any()
            )
        } returns LoadingState.Error(Unit)
        mockHappyPathTripsAndPropertyInfoCall()
        viewModel.init(tripId, sharedToken, actionId)
        viewModel.deleteInvitation(sharedToken)
        coVerify {
            sharedKeyRepo.updateSharedMobileKeyStatus(
                    trip,
                    sharedToken,
                    SharedKeyStatus.REMOVED,
                    any()
            )
        }
        verifyEvent(
                MobileKeySharedKeysEvents.DisplayFullScreenProgressLoader(
                        false
                )
        )
        verifyEvent(
                MobileKeySharedKeysEvents.DisplayErrorMessage(stubbedContent)
        )
    }

    //Deny Invitation
    @Test
    fun `test Deny Invitation, Success Scenario`() {
        coEvery { tripDetailsState.observe(any(), any()) } returns flowOf(
                LoadingState.Success(
                        FakeModels.tripDetailsMock(
                                confirmationNumber = "confirmationNumber",
                                status = Status.BOOKED,
                                isModifiable = true,
                                isCancellable = false,
                                numberOfRooms = 1,
                                sharedKeys = listOf(sharedKeyInfoModel)
                        )
                )
        )
        coEvery {
            sharedKeyRepo.updateSharedMobileKeyStatus(
                    any(),
                    any(),
                    SharedKeyStatus.DENIED,
                    any()
            )
        } returns LoadingState.Success(Unit)
        mockHappyPathTripsAndPropertyInfoCall()
        viewModel.init(tripId, sharedToken, actionId)
        viewModel.denyInvitation(sharedToken)
        coVerify {
            sharedKeyRepo.updateSharedMobileKeyStatus(
                    trip,
                    sharedToken,
                    SharedKeyStatus.DENIED,
                    any()
            )
        }
        verifyEvent(
                MobileKeySharedKeysEvents.DisplayFullScreenProgressLoader(
                        true,
                        contentResolver.getString(
                                R.string.MOBILE_KEY_SHARING_DENY_ACCESS_LOADING_TITLE
                        )
                )
        )
        verifyEvent(
                MobileKeySharedKeysEvents.DisplayFullScreenProgressLoader(false)
        )
        verifyEvent(
                MobileKeySharedKeysEvents.DisplayToast("")
        )
    }

    @Test
    fun `test deny invitation, Denied, Error Scenario`() {
        every { contentResolver.getString(R.string.MOBILE_KEY_SHARING_DENY_INVITATION_ERROR_MESSAGE) } returns stubbedContent
        coEvery {
            sharedKeyRepo.updateSharedMobileKeyStatus(
                    trip = any(),
                    sharedKeyToken = any(),
                    sharedKeyStatus = SharedKeyStatus.DENIED,
                    any()
            )
        } returns LoadingState.Error(Unit)
        mockHappyPathTripsAndPropertyInfoCall()
        viewModel.init(tripId, sharedToken, actionId)
        viewModel.denyInvitation(sharedToken)
        verifyEvent(
                MobileKeySharedKeysEvents.DisplayFullScreenProgressLoader(
                        true,
                        contentResolver.getString(
                                R.string.MOBILE_KEY_SHARING_DENY_ACCESS_LOADING_TITLE
                        )
                )
        )
        coVerify {
            sharedKeyRepo.updateSharedMobileKeyStatus(
                    trip,
                    sharedToken,
                    SharedKeyStatus.DENIED,
                    any()
            )
        }
        verifyEvent(MobileKeySharedKeysEvents.DisplayFullScreenProgressLoader(false))
        verifyEvent(MobileKeySharedKeysEvents.DisplayErrorMessage(stubbedContent))
    }

    // handleAction
    @Test
    fun `test handleAction, button not pressed`() {
        mockHappyPathTripsAndPropertyInfoCall()
        mockSharedKeyHappyPath()
        viewModel.init(tripId, sharedToken, actionId)
        viewModel.handleAction(sharedToken, false)
        verifyEvent(
                MobileKeySharedKeysEvents.ShowDenyConfirmationDialog(sharedToken)
        )
    }

    @Test
    fun `test handleAction positive press, Approved invitation, Success`() {
        coEvery { tripDetailsState.observe(any(), any()) } returns flowOf(
                LoadingState.Success(
                        FakeModels.tripDetailsMock(
                                confirmationNumber = "confirmationNumber",
                                status = Status.BOOKED,
                                isModifiable = true,
                                isCancellable = false,
                                numberOfRooms = 1,
                                sharedKeys = listOf(sharedKeyInfoModel)
                        )
                )
        )
        coEvery {
            sharedKeyRepo.updateSharedMobileKeyStatus(
                    trip = any(),
                    sharedKeyToken = any(),
                    sharedKeyStatus = any(),
                    any()
            )
        } returns LoadingState.Success(Unit)
        mockHappyPathTripsAndPropertyInfoCall()
        mockSharedKeyHappyPath()
        viewModel.init(tripId, sharedToken, actionId)
        viewModel.handleAction(sharedToken, true)
        verifyEvent(
                MobileKeySharedKeysEvents.DisplayFullScreenProgressLoader(
                        true,
                        ""
                )
        )
        coVerify {
            sharedKeyRepo.updateSharedMobileKeyStatus(
                    trip,
                    sharedToken,
                    SharedKeyStatus.APPROVED,
                    any()
            )
        }
        verifyEvent(MobileKeySharedKeysEvents.DisplayFullScreenProgressLoader(false))
        verifyEvent(MobileKeySharedKeysEvents.DisplayToast(""))
    }

    @Test
    fun `test handleAction positive press, Approved, Status Denied, failed invitation`() {
        every { contentResolver.getString(R.string.MOBILE_KEY_SHARING_KEY_APPROVE_GUEST_ERROR_MESSAGE) } returns stubbedContent
        coEvery {
            sharedKeyRepo.updateSharedMobileKeyStatus(
                    trip = any(),
                    sharedKeyToken = any(),
                    sharedKeyStatus = SharedKeyStatus.APPROVED,
                    any()
            )
        } returns LoadingState.Error()
        mockHappyPathTripsAndPropertyInfoCall()
        mockSharedKeyHappyPath()
        viewModel.init(tripId, sharedToken, actionId)
        viewModel.handleAction(sharedToken, true)
        coVerify {
            sharedKeyRepo.updateSharedMobileKeyStatus(
                    trip,
                    sharedToken,
                    SharedKeyStatus.APPROVED,
                    any()
            )
        }
        verifyEvent(MobileKeySharedKeysEvents.DisplayFullScreenProgressLoader(false))
        verifyEvent(MobileKeySharedKeysEvents.DisplayErrorMessage(stubbedContent))
    }

    @Test
    fun `test handleDeeplink, SharedMobileKeyAccessRequestNotification`() {
        mockHappyPathTripsAndPropertyInfoCall()
        coEvery { tripDetailsState.observeNoCache() } returns
                flowOf(
                        LoadingState.Success(
                                FakeModels.tripDetailsMock(
                                        sharedKeys = listOf(getSharedKeyInfo())
                                )
                        )
                )
        viewModel.init(
                trip.confirmationNumber,
                sharedToken,
                NotificationTypes.SharedMobileKeyAccessRequestNotification.type
        )
        verifyEvent(showActionDialog(""))
    }

    /**
     * Mocked methods
     */
    private fun mockHappyPathTripsAndPropertyInfoCall() {
        mockPropertyInfoHappyPath()
        mockTripsHappyPath()
    }

    private fun mockPropertyInfoHappyPath() {
        every { propertyRepo.getPropertyInformation(propertyCode) } returns propertyInfoState

        coEvery { propertyInfoState.observe(any(), any()) } returns flowOf(
                LoadingState.Success(
                        FakeModels.propertyInfoModel().copy(
                                propertyCode = "BNAAV",
                                propertyName = "Bethesda",
                                brandCode = "TST",
                                addressLine1 = "address1",
                                addressCity = "city",
                                addressStateProvinceCode = "state",
                                addressCountryDescription = "country",
                                addressPostalCode = "000000",
                                phones = listOf("3051112222")
                        )
                )
        )
    }

    private fun mockSharedKeyHappyPath() {
        coEvery { sharedKeyRepo.getPendingSharedKeys(tripId) } returns flowOf(sharedKeyInviteModel)
    }

    private fun mockTripsHappyPath(displaySharedKey: Boolean = true) {
        // Trips Model
        coEvery { tripsModelState.observeTrips() } returns flowOf(
                LoadingState.Success(
                        FakeModels.tripsModel(
                                status = TripStatus.ACTIVE,
                                trips = listOf(trip)
                        )
                )
        )
        coEvery { tripDetailsState.observeNoCache() } returns flowOf(
                LoadingState.Success(
                        FakeModels.tripDetailsMock(
                                confirmationNumber = trip.confirmationNumber,
                                status = Status.CHECK_IN_ELIGIBLE,
                                isModifiable = true,
                                isCancellable = false,
                                numberOfRooms = 2,
                                sharedKeys = if (displaySharedKey) listOf(getSharedKeyInfo()) else emptyList()
                        )
                )
        )
        every { tripsRepo.getTrips(TripStatus.ACTIVE) } returns tripsModelState

        //Trip Details
        every { tripsRepo.getTripDetails(tripId) } returns tripDetailsState
        coEvery { tripDetailsState.observeTripDetails() } returns flowOf(
                LoadingState.Success(
                        FakeModels.tripDetailsMock(
                                confirmationNumber = trip.confirmationNumber,
                                status = Status.CHECK_IN_ELIGIBLE,
                                isModifiable = true,
                                isCancellable = false,
                                numberOfRooms = 2,
                                sharedKeys = if (displaySharedKey) listOf(getSharedKeyInfo()) else emptyList()
                        )
                )
        )
    }

    private fun showActionDialog(brandCode: String?) = MobileKeySharedKeysEvents.ShowActionDialog(
            icon = R.drawable.ic_mobile_key_10,
            titleString = contentResolver.getString(
                    R.string.MOBILE_KEY_SHARING_REQUEST_ACCESS_DIALOG_TITLE,
                    ""
            ),
            titleStyle = R.style.Text_SubTitle_XLarge,
            subtitle = R.string.MOBILE_KEY_SHARING_REQUEST_ACCESS_DIALOG_SUBTITLE,
            button = R.string.LABEL_APPROVE,
            negativeButton = R.string.LABEL_DONT_ALLOW_OPT_IN,
            dialogId = sharedToken,
            brandCode = brandCode ?: "TST"
    )
    private fun getSharedKeyInfo(sharedKeyStatus: SharedKeyStatus = SharedKeyStatus.APPROVED) = SharedKeyInfoModel(
                recipientNickName = "nickName",
                recipientGivenName = "givenName",
                recipientSurname = "surName",
                sharedKeyToken = "sharedToken",
                sharedKeyStatus = sharedKeyStatus,
                sharedKeyDownloaded = false
        )
}
