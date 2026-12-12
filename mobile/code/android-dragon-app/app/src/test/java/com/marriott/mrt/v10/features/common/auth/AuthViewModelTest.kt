package com.marriott.mrt.v10.features.common.auth

import android.content.SharedPreferences
import com.marriott.mrt.bonvoy_api.network.LoadingState
import com.marriott.mrt.core.util.AdobeUtils
import com.marriott.mrt.core.util.AuthManager
import com.marriott.mrt.core.util.AuthStatus
import com.marriott.mrt.core_test.MarriottBaseViewModelTest
import com.marriott.mrt.v10.core.android_components.view_models.auth.AuthEvents
import com.marriott.mrt.v10.core.android_components.view_models.auth.AuthState
import com.marriott.mrt.v10.core.android_components.view_models.auth.AuthViewModel
import com.marriott.mrt.v10.core.persistence.SharedPreferenceConstants
import com.marriott.mrt.v10.core.push_notification.base.PushNotificationRepository
import com.marriott.mrt.v10.core.repositories.MRTModelStateManager
import com.marriott.mrt.v10.core.repositories.ambassador.AmbassadorPreferencesRepository
import com.marriott.mrt.v10.core.repositories.celebration.CelebrationRepository
import com.marriott.mrt.v10.core.repositories.dem.DEMContentRepository
import com.marriott.mrt.v10.core.repositories.giftcards.GiftCardsRepository
import com.marriott.mrt.v10.core.repositories.offers.OfferRepository
import com.marriott.mrt.v10.core.repositories.paymentmethods.PaymentMethodsRepository
import com.marriott.mrt.v10.core.repositories.program_partner.PartnerSessionRepository
import com.marriott.mrt.v10.core.repositories.shared_key.SharedKeyRepository
import com.marriott.mrt.v10.core.repositories.signin.SignInRepository
import com.marriott.mrt.v10.core.repositories.trips.ReservationRepository
import com.marriott.mrt.v10.core.repositories.trips.TripsRepository
import com.marriott.mrt.v10.core.repositories.upsell.RoomUpgradeRepository
import com.marriott.mrt.v10.core.repositories.user.UserRepository
import com.marriott.mrt.v10.core.repositories.wishlist.WishlistRepository
import com.marriott.mrt.v10.core.util.DeviceUtils
import io.mockk.coEvery
import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkObject
import io.mockk.unmockkAll
import io.mockk.verify
import junit.framework.TestCase.assertEquals
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runTest
import org.junit.Test
import javax.inject.Named

class AuthViewModelTest : MarriottBaseViewModelTest<AuthState, AuthEvents, AuthViewModel>() {

    private val authManager: AuthManager = mockk(relaxed = true)
    private val signInRepository: SignInRepository = mockk(relaxed = true)
    private val userRepository: UserRepository = mockk(relaxed = true)
    private val paymentMethodsRepository: PaymentMethodsRepository = mockk(relaxed = true)
    private val sharedKeyRepository: SharedKeyRepository = mockk(relaxed = true)
    private val tripsRepository: TripsRepository = mockk(relaxed = true)
    private val pushNotificationRepository: PushNotificationRepository = mockk(relaxed = true)
    private val celebrationRepository: CelebrationRepository = mockk(relaxed = true)
    private val demContentRepository: DEMContentRepository = mockk(relaxed = true)
    private val ambassadorPreferencesRepository: AmbassadorPreferencesRepository =
            mockk(relaxed = true)
    private val wishlistRepository: WishlistRepository = mockk(relaxed = true)
    private val partnerSessionRepository: PartnerSessionRepository = mockk(relaxed = true)
    private val offerRepository: OfferRepository = mockk(relaxed = true)
    private val roomUpgradeRepository: RoomUpgradeRepository = mockk(relaxed = true)
    private val reservationRepository: ReservationRepository = mockk(relaxed = true)
    private val modelStateManager: MRTModelStateManager = mockk(relaxed = true)
    private val giftCardsRepository: GiftCardsRepository = mockk(relaxed = true)

    @Named(SharedPreferenceConstants.KoreanConsentPrefs.NAME)
    private val koreanSharedPrefs: SharedPreferences = mockk(relaxed = true)

    /**
     * Data
     */
    private val deviceId = "88493cabe0d44b81bdb5ba72b0d95abc"
    private val guestServiceId = "88493cabe0d44b81bdb5ba72b0"
    private val pair = Pair("RandomRegistrationToken", true)
    private val customerId = "901E6F7AF7A4FC329C31587DEF1211A34.U1"

    override fun viewModelProvider(): AuthViewModel = AuthViewModel(
            authManager = authManager,
            signInRepository = signInRepository,
            userRepository = userRepository, paymentMethodsRepository = paymentMethodsRepository,
            sharedKeyRepository = sharedKeyRepository, tripsRepository = tripsRepository,
            pushNotificationRepository = pushNotificationRepository,
            celebrationRepository = celebrationRepository,
            demContentRepository = demContentRepository,
            ambassadorPreferencesRepository = ambassadorPreferencesRepository,
            wishlistRepository = wishlistRepository, koreanSharedPrefs = koreanSharedPrefs,
            partnerSessionRepository = partnerSessionRepository,
            offerRepository = offerRepository,
            giftCardsRepository = giftCardsRepository,
            reservationRepository = reservationRepository,
            modelStateManager = modelStateManager,
            roomUpgradeRepository = roomUpgradeRepository
    )

    override fun tearDown() {
        unmockkAll()
        super.tearDown()
    }

    @Test
    fun `Test tag`() {
        every { authManager.signInStatusFlow } returns MutableStateFlow(AuthStatus.UserNotSignedIn)
        setupViewModel()
        assertEquals(viewModel.tag, AuthViewModel::class.simpleName)
    }

    @Test
    fun `Test init when user is not signed in`() {
        every { authManager.signInStatusFlow } returns MutableStateFlow(AuthStatus.UserNotSignedIn)
        setupViewModel()
        verifyState(AuthState(isSignedIn = false))
    }

    @Test
    fun `Test init when user is  signed in`() {
        every { authManager.signInStatusFlow } returns MutableStateFlow(AuthStatus.UserSignedIn)
        setupViewModel()
        verifyState(AuthState(isSignedIn = true))
    }

    @Test
    fun `Test init when user sign-in success`() {
        every { authManager.signInStatusFlow } returns MutableStateFlow(
                AuthStatus.UserSignedInSuccess
        )
        setupViewModel()
        verify {
            authManager.postSignInStatus(AuthStatus.UserSignedIn)
        }
    }

    @Test
    fun `Test init when user sign-in required`() {
        every { authManager.signInStatusFlow } returns MutableStateFlow(AuthStatus.SignInRequired)
        setupViewModel()
        runTest {
            advanceTimeBy(1200)//advance past the delay
            verifyEvent(AuthEvents.SignInDialogRequiredEvent)
        }
    }

    @Test
    fun `Test init when user sign out`() {
        mockkObject(AdobeUtils)
        every { authManager.signInStatusFlow } returns MutableStateFlow(AuthStatus.UserSignedOut)
        setupViewModel()
        verify {
            AdobeUtils.clearIdentityMap()
        }
        verify {
            authManager.postSignInStatus(AuthStatus.UserNotSignedIn)
        }
        verifyEvents(
                AuthEvents.LoadingIndicatorEvent(isVisible = true),
                AuthEvents.LoadingIndicatorEvent(isVisible = false),
                AuthEvents.SignedOutEvent
        )
    }

    @Test
    fun `Test init when user sign out manually`() {
        mockkObject(AdobeUtils)
        every { authManager.signInStatusFlow } returns MutableStateFlow(
                AuthStatus.UserSignedOutManually
        )
        mockkObject(DeviceUtils.Application)
        every { DeviceUtils.Application.getDeviceId() } returns deviceId
        coEvery { pushNotificationRepository.getGuestServiceId() } returns guestServiceId
        every { authManager.customerId } returns customerId
        coEvery { pushNotificationRepository.onSignOut() } returns true

        every {
            userRepository.toggleStayPush(
                    any(),
                    deviceId = any(),
                    guestServiceId = any()
            )
        } returns flowOf(LoadingState.Success(Unit))
        setupViewModel()
        verify {
            AdobeUtils.clearIdentityMap()
        }

        verify {
            userRepository.toggleStayPush(
                    stayPushInd = false,
                    deviceId = deviceId,
                    guestServiceId = guestServiceId
            )
        }
        verify {
            authManager.postSignInStatus(AuthStatus.UserNotSignedIn)
        }

        verifyEvents(
                AuthEvents.LoadingIndicatorEvent(isVisible = true),
                AuthEvents.LoadingIndicatorEvent(isVisible = false),
                AuthEvents.SignedOutEvent
        )
    }

    @Test
    fun `given user is subscribed to consent with device id when signed out then expect de-consent with device id`() {
        mockkObject(AdobeUtils)
        mockkObject(DeviceUtils.Application)

        // given
        every { authManager.signInStatusFlow } returns MutableStateFlow(
                AuthStatus.UserSignedOutManually
        )
        every { DeviceUtils.Application.getDeviceId() } returns deviceId
        coEvery { pushNotificationRepository.getGuestServiceId() } returns guestServiceId
        every { authManager.customerId } returns customerId
        coEvery { pushNotificationRepository.onSignOut() } returns true

        every {
            userRepository.toggleStayPush(
                    any(),
                    deviceId = any(),
                    guestServiceId = any()
            )
        } returns flowOf(LoadingState.Success(Unit))

        // when
        setupViewModel()

        // then
        verify {
            userRepository.toggleStayPush(
                    stayPushInd = false,
                    deviceId = deviceId,
                    guestServiceId = guestServiceId
            )
        }
    }

    @Test
    fun `Test init when an elevated token is required`() {
        every { authManager.signInStatusFlow } returns MutableStateFlow(
                AuthStatus.ElevatedTokenRequired(null)
        )
        setupViewModel()
        runTest {
            advanceTimeBy(1200)//advance past the delay
            verifyEvent(AuthEvents.ElevatedTokenRequiredEvent(null))
        }
    }

    @Test
    fun `Test init when token Received`() {
        // given
        every { authManager.signInStatusFlow } returns MutableStateFlow(AuthStatus.UserNotSignedIn)
        mockkObject(DeviceUtils.Application)
        every { DeviceUtils.Application.getDeviceId() } returns deviceId
        coEvery { pushNotificationRepository.getGuestServiceId() } returns guestServiceId
        every { pushNotificationRepository.onTokenRefreshedEvent() } returns flowOf(pair)
        coEvery {
            userRepository.toggleStayPush(
                    any(),
                    any(),
                    any()
            )
        } returns flowOf(LoadingState.Success(Unit))

        // when
        setupViewModel()

        // then
        verify {
            userRepository.toggleStayPush(
                    pair.second,
                    deviceId = deviceId,
                    guestServiceId = guestServiceId
            )
        }
    }
}
