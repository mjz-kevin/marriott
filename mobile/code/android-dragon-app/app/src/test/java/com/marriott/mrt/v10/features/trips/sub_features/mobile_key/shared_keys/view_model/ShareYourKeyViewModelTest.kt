package com.marriott.mrt.v10.features.trips.sub_features.mobile_key.shared_keys.view_model

import android.content.Context
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_api.network.LoadingState
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.core_test.MarriottBaseViewModelTest
import com.marriott.mrt.core_test.isEqualTo
import com.marriott.mrt.v10.core.persistence.models.config.ConfigModel
import com.marriott.mrt.v10.core.persistence.models.config.getFullMobileNativeAppLink
import com.marriott.mrt.v10.core.persistence.models.shared_key.SharedKeyTokenData
import com.marriott.mrt.v10.core.persistence.models.trips.Trip
import com.marriott.mrt.v10.core.persistence.models.trips.TripDetailsModel
import com.marriott.mrt.v10.core.persistence.models.trips.TripStatus
import com.marriott.mrt.v10.core.repositories.MRTCustomerModelState
import com.marriott.mrt.v10.core.repositories.config.ConfigRepository
import com.marriott.mrt.v10.core.repositories.shared_key.SharedKeyRepository
import com.marriott.mrt.v10.core.repositories.trips.TripsRepository
import com.marriott.mrt.v10.core.repositories.trips.observeTrips
import com.marriott.mrt.v10.core.util.date.MRTDateResolver
import com.marriott.mrt.v10.utils.FakeModels
import io.branch.indexing.BranchUniversalObject
import io.branch.referral.Branch
import io.branch.referral.BranchError
import io.branch.referral.util.LinkProperties
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.just
import io.mockk.mockk
import io.mockk.mockkConstructor
import io.mockk.mockkStatic
import io.mockk.runs
import io.mockk.slot
import io.mockk.verify
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.flowOf
import org.junit.Before
import org.junit.Test

class ShareYourKeyViewModelTest : MarriottBaseViewModelTest<ShareYourKeyState, ShareYourKeyEvents, ShareYourKeyViewModel>() {
    private val context: Context = mockk(relaxed = true)
    private val applicationScope: CoroutineScope = testScope
    private val configRepository: ConfigRepository = mockk(relaxed = true)
    private val sharedKeyRepository: SharedKeyRepository = mockk(relaxed = true)
    private val tripsRepository: TripsRepository = mockk(relaxed = true)
    private val contentResolver: MRTContentResolver = mockk(relaxed = true)
    private val dateResolver: MRTDateResolver = mockk(relaxed = true)
    private val shareYourKeyAnalytics: ShareYourKeyAnalytics = mockk(relaxed = true)
    private val tripsDetailsModelState: MRTCustomerModelState<TripDetailsModel> = mockk(relaxed = true)
    private val tripsDetailsModel: TripDetailsModel = mockk(relaxed = true)
    private val configModel: ConfigModel = mockk(relaxed = true)
    private val trip = Trip(
            confirmationNumber = TRIP_ID,
            propertyCode = PROPERTY_CODE,
            itemId = ITEM_ID,
            startDate = START_DATE,
            endDate = END_DATE,
            cancellationNumber = CANCELLATION_NUMBER
    )

    companion object {
        const val TRIP_ID = "00001"
        const val PROPERTY_CODE = "WALDO"
        const val GUEST_NAME = "Daniel"
        const val ITEM_ID = "123456789"
        const val START_DATE = "2021-01-09"
        const val END_DATE = "2021-01-09"
        const val CANCELLATION_NUMBER = "0"
        const val SHARED_TOKEN = "TOKEN"
        const val EXPIRY_TIME = "1/1/1"
        const val SHARED_KEY_INVITATION = "SHARED_KEY_INVITATION_TEXT"
        const val SHARED_KEY_URL = "TEST_SHARED_KEY_URL"
        const val TERMS_OF_USE_URL = "TERMS_OF_USE_URL"
        const val LINK_EXPIRATION_TEXT = "LINK_EXPIRATION_TEXT"
        const val EXPIRATION_TIME_HOURS = "04:00"
        const val EXPIRATION_TIME_MINUTES = "00:40"
    }

    override fun viewModelProvider(): ShareYourKeyViewModel =
            ShareYourKeyViewModel(
                    applicationScope = applicationScope,
                    configRepository = configRepository,
                    sharedKeyRepository = sharedKeyRepository,
                    tripsRepo = tripsRepository,
                    contentResolver = contentResolver,
                    dateResolver = dateResolver,
                    shareYourKeyAnalytics = shareYourKeyAnalytics
            )

    @Before
    fun initTests() {
        setupViewModel()
        coEvery {
            sharedKeyRepository.addInvitedSharedKey(
                    tripId = TRIP_ID,
                    pendingInvite = any()
            )
        } returns Unit

        every {
            tripsRepository.getTripDetails(TRIP_ID)
        } returns tripsDetailsModelState

        every {
            tripsDetailsModelState.observe(any(), any())
        } returns flowOf(LoadingState.Success(tripsDetailsModel))

        every {
            contentResolver.getString(R.string.MOBILE_KEY_SHARE_KEY_INVITATION_TITLE, any(), any())
        } returns SHARED_KEY_INVITATION
    }

    @Test
    fun `given that the back button is clicked, then a NavigateBack event is sent`() {
        // Actions
        viewModel.navigateBack()

        // Verify
        verifyEvent(ShareYourKeyEvents.NavigateBack)
    }

    @Test
    fun `initial state check - verify default values for initial state`() {
        // Verify
        viewModel.buildInitialState() isEqualTo ShareYourKeyState()
    }

    @Test
    fun `given that init is called, then tripsRepository_getTrips is called`() {
        // Setup
        mockGetTripsCall(isSuccessful = true)

        // Actions
        viewModel.init(TRIP_ID)

        // Verify
        coVerify {
            tripsRepository.getTrips(TripStatus.ACTIVE)
        }
    }

    @Test
    fun `verify display terms of use event`() {
        // Setup
        coEvery { configRepository.config() } returns flowOf(configModel)
        mockkStatic(ConfigModel::getFullMobileNativeAppLink)
        every { configModel.getFullMobileNativeAppLink(any(), any()) } returns TERMS_OF_USE_URL

        // Actions
        viewModel.displayTermsOfUse()

        // Verify
        verifyEvent(ShareYourKeyEvents.DisplayTermsOfUse(TERMS_OF_USE_URL))
    }

    @Test
    fun `given that the user entered an empty name and clicked on the main CTA, then the state should be updated to show an error`() {
        mockGetTripsCall(isSuccessful = true)

        // Actions
        viewModel.init(TRIP_ID)
        viewModel.shareButtonContinue()

        // Verify
        val viewState = viewModel.viewState.value!!
        with(viewState) {
            errorMessage isEqualTo R.string.MOBILE_KEY_SHARE_YOUR_KEY_ERROR
            guestName isEqualTo ""
        }
    }

    @Test
    fun `given that the user failed to load the current trip then we should display an error`() {
        // Setup
        mockGetTripsCall(isSuccessful = false)

        // Actions
        viewModel.init(TRIP_ID)

        // Verify
        verifyEvent(ShareYourKeyEvents.DisplayErrorMessage)
    }

    @Test
    fun `given that the user entered a name, clicked on the main CTA, and the create shared key token API call fails, then we should display an error`() {
        // Setup
        mockGetTripsCall(isSuccessful = true)
        mockCreateSharedKeyTokenCall(isSuccessful = false)
        viewModel.nameTextViewWatcher(GUEST_NAME)

        // Actions
        viewModel.init(TRIP_ID)
        viewModel.shareButtonContinue()

        // Verify
        coVerify {
            sharedKeyRepository.createSharedKeyToken(
                    tripId = TRIP_ID,
                    itemId = ITEM_ID,
                    propertyCode = PROPERTY_CODE,
                    startDate = START_DATE,
                    endDate = END_DATE
            )
        }

        coVerify(atLeast = 0, atMost = 0) {
            sharedKeyRepository.confirmSharedKeyInvitationSent(
                    any(),
                    any(),
                    any(),
                    any(),
                    any()
            )
        }

        verifyEvent(ShareYourKeyEvents.DisplayErrorMessage)

        val viewState = viewModel.viewState.value!!
        with(viewState) {
            guestName isEqualTo GUEST_NAME
            inProgress isEqualTo false
        }
    }

    @Test
    fun `given that the user entered a name, clicked on the main CTA, and binding the shared key to the reservation failed, then we should display an error`() {
        mockGetTripsCall(isSuccessful = true)
        mockCreateSharedKeyTokenCall(isSuccessful = true)
        mockUpdateMpgWithSharedKeyTokenCall(isSuccessful = false)

        viewModel.init(TRIP_ID)
        viewModel.nameTextViewWatcher(GUEST_NAME)
        viewModel.shareButtonContinue()

        // Verify
        verifyEvent(ShareYourKeyEvents.DisplayErrorMessage)

        val viewState = viewModel.viewState.value!!
        with(viewState) {
            guestName isEqualTo GUEST_NAME
            inProgress isEqualTo false
        }
    }

    @Test
    fun `given that the user clicks on the main CTA, entered a name, and BranchIO failed to generate a short URL, then we should display an error`() {
        mockGetTripsCall(isSuccessful = true)
        mockCreateSharedKeyTokenCall(isSuccessful = true)
        mockUpdateMpgWithSharedKeyTokenCall(isSuccessful = true)
        mockkConstructor(BranchUniversalObject::class)
        val capturedCallback = slot<Branch.BranchLinkCreateListener>()
        every {
            anyConstructed<BranchUniversalObject>().generateShortUrl(any<Context>(), any<LinkProperties>(), capture(capturedCallback))
        } just runs

        viewModel.init(TRIP_ID)
        viewModel.nameTextViewWatcher(GUEST_NAME)
        viewModel.shareButtonContinue()
        capturedCallback.captured.onLinkCreate("", BranchError("", 1))

        // Verify
        verifyEvent(ShareYourKeyEvents.DisplayErrorMessage)

        val viewState = viewModel.viewState.value!!
        with(viewState) {
            guestName isEqualTo GUEST_NAME
            inProgress isEqualTo false
        }
    }

    @Test
    fun `given that the user entered a name, clicked on the main CTA, and BranchIO generated an empty URL, then we should display an error`() {
        // Setup
        mockGetTripsCall(isSuccessful = true)
        mockCreateSharedKeyTokenCall(isSuccessful = true)
        mockUpdateMpgWithSharedKeyTokenCall(isSuccessful = true)

        mockkConstructor(BranchUniversalObject::class)
        val capturedCallback = slot<Branch.BranchLinkCreateListener>()
        every {
            anyConstructed<BranchUniversalObject>().generateShortUrl(any<Context>(), any<LinkProperties>(), capture(capturedCallback))
        } just runs

        every {
            tripsDetailsModel.sharedKeyTokenExpirationPeriod
        } returns (EXPIRATION_TIME_HOURS)
        viewModel.nameTextViewWatcher(GUEST_NAME)

        // Actions
        viewModel.init(TRIP_ID)
        viewModel.shareButtonContinue()
        capturedCallback.captured.onLinkCreate("", null)

        // Verify
        verifyEvent(ShareYourKeyEvents.DisplayErrorMessage)

        val viewState = viewModel.viewState.value!!
        with(viewState) {
            guestName isEqualTo GUEST_NAME
            inProgress isEqualTo false
        }
    }

    @Test
    fun `given that the user entered a name, clicked on the main CTA, and all API calls were successful, then the state should be updated as expected`() {
        // Setup
        mockGetTripsCall(isSuccessful = true)
        mockCreateSharedKeyTokenCall(isSuccessful = true)
        mockUpdateMpgWithSharedKeyTokenCall(isSuccessful = true)

        mockkConstructor(BranchUniversalObject::class)
        val capturedCallback = slot<Branch.BranchLinkCreateListener>()
        every {
            anyConstructed<BranchUniversalObject>().generateShortUrl(any<Context>(), any<LinkProperties>(), capture(capturedCallback))
        } just runs

        every {
            tripsDetailsModel.sharedKeyTokenExpirationPeriod
        } returns (EXPIRATION_TIME_HOURS)
        viewModel.nameTextViewWatcher(GUEST_NAME)

        // Actions
        viewModel.init(TRIP_ID)
        viewModel.shareButtonContinue()
        capturedCallback.captured.onLinkCreate(SHARED_KEY_URL, null)

        // Verify
        coVerify {
            sharedKeyRepository.createSharedKeyToken(
                    tripId = TRIP_ID,
                    itemId = ITEM_ID,
                    propertyCode = PROPERTY_CODE,
                    startDate = START_DATE,
                    endDate = END_DATE
            )
        }

        verify {
            shareYourKeyAnalytics.trackInvitationButtonClicked(any())
        }

        coVerify {
            sharedKeyRepository.confirmSharedKeyInvitationSent(
                    trip = trip,
                    acceptedSharedKeyTermsAndConditions = true,
                    recipientNickName = GUEST_NAME,
                    sharedKeyToken = SHARED_TOKEN,
                    tokenExpiryTime = EXPIRY_TIME
            )
        }

        coVerify {
            tripsRepository.forceRefreshTripDetails(TRIP_ID)
        }

        verify {
            contentResolver.getString(R.string.MOBILE_KEY_SHARE_KEY_INVITATION_TITLE, any(), any())
        }

        coVerify {
            sharedKeyRepository.addInvitedSharedKey(
                    tripId = TRIP_ID,
                    pendingInvite = any()
            )
        }
        verifyEvent(ShareYourKeyEvents.NavigateToShare(SHARED_KEY_INVITATION))
        verifyEvents(ShareYourKeyEvents.NavigateBack)

        val viewState = viewModel.viewState.value!!
        with(viewState) {
            guestName isEqualTo GUEST_NAME
            inProgress isEqualTo false
        }
    }

    @Test
    fun `given that the expiration in hours is less than 1, then we should show the expiration in minutes`() {
        // Setup
        mockGetTripsCall(isSuccessful = true)
        mockCreateSharedKeyTokenCall(isSuccessful = true)
        mockUpdateMpgWithSharedKeyTokenCall(isSuccessful = true)

        mockkConstructor(BranchUniversalObject::class)
        val capturedCallback = slot<Branch.BranchLinkCreateListener>()
        every {
            anyConstructed<BranchUniversalObject>().generateShortUrl(any<Context>(), any<LinkProperties>(), capture(capturedCallback))
        } just runs

        val capturedExpirationStringResource = slot<Int>()
        every {
            contentResolver.getQuantityString(capture(capturedExpirationStringResource), any(), any())
        } answers {
            LINK_EXPIRATION_TEXT
        }

        every {
            tripsDetailsModel.sharedKeyTokenExpirationPeriod
        } returns (EXPIRATION_TIME_MINUTES)
        viewModel.nameTextViewWatcher(GUEST_NAME)

        // Actions
        viewModel.init(TRIP_ID)
        viewModel.shareButtonContinue()
        capturedCallback.captured.onLinkCreate(SHARED_KEY_URL, null)

        // Verify
        capturedExpirationStringResource.captured isEqualTo R.plurals.MOBILE_KEY_SHARE_KEY_INVITE_EXPIRATION_MINUTES
    }

    @Test
    fun `given that the expiration in hours is greater than or equal to 1, then we should show the expiration in hours`() {
        // Setup
        mockGetTripsCall(isSuccessful = true)
        mockCreateSharedKeyTokenCall(isSuccessful = true)
        mockUpdateMpgWithSharedKeyTokenCall(isSuccessful = true)

        mockkConstructor(BranchUniversalObject::class)
        val capturedCallback = slot<Branch.BranchLinkCreateListener>()
        every {
            anyConstructed<BranchUniversalObject>().generateShortUrl(any<Context>(), any<LinkProperties>(), capture(capturedCallback))
        } just runs

        val capturedExpirationStringResource = slot<Int>()
        every {
            contentResolver.getQuantityString(capture(capturedExpirationStringResource), any(), any())
        } answers {
            LINK_EXPIRATION_TEXT
        }

        every {
            tripsDetailsModel.sharedKeyTokenExpirationPeriod
        } returns (EXPIRATION_TIME_HOURS)
        viewModel.nameTextViewWatcher(GUEST_NAME)

        // Actions
        viewModel.init(TRIP_ID)
        viewModel.shareButtonContinue()
        capturedCallback.captured.onLinkCreate(SHARED_KEY_URL, null)

        // Verify
        capturedExpirationStringResource.captured isEqualTo R.plurals.MOBILE_KEY_SHARE_KEY_INVITE_EXPIRATION_HOURS
    }

    private fun mockGetTripsCall(isSuccessful: Boolean) {
        val loadingStateOutput = if (isSuccessful) {
            LoadingState.Success(
                    FakeModels.tripsModel(
                            status = TripStatus.ACTIVE,
                            trips = listOf(trip)
                    )
            )
        } else {
            LoadingState.Error()
        }
        coEvery {
            tripsRepository.getTrips(status = TripStatus.ACTIVE).observeTrips()
        } returns flowOf(
                loadingStateOutput
        )
    }

    private fun mockCreateSharedKeyTokenCall(isSuccessful: Boolean) {
        val loadingStateOutput = if (isSuccessful) {
            LoadingState.Success(SharedKeyTokenData(SHARED_TOKEN, EXPIRY_TIME))
        } else {
            LoadingState.Error()
        }
        coEvery {
            sharedKeyRepository.createSharedKeyToken(
                    tripId = TRIP_ID,
                    itemId = ITEM_ID,
                    propertyCode = PROPERTY_CODE,
                    startDate = START_DATE,
                    endDate = END_DATE
            )
        } returns loadingStateOutput
    }

    private fun mockUpdateMpgWithSharedKeyTokenCall(isSuccessful: Boolean) {
        val loadingStateOutput = if (isSuccessful) {
            LoadingState.Success(Unit)
        } else {
            LoadingState.Error()
        }

        coEvery {
            sharedKeyRepository.confirmSharedKeyInvitationSent(
                    trip = trip,
                    acceptedSharedKeyTermsAndConditions = true,
                    recipientNickName = GUEST_NAME,
                    sharedKeyToken = SHARED_TOKEN,
                    tokenExpiryTime = EXPIRY_TIME
            )
        } returns loadingStateOutput
    }
}
