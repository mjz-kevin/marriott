package com.marriott.mrt.v10.core.android_components.view_models.auth

import android.content.SharedPreferences
import androidx.core.content.edit
import androidx.lifecycle.viewModelScope
import com.marriott.mrt.core.util.AdobeUtils
import com.marriott.mrt.core.util.AuthManager
import com.marriott.mrt.core.util.AuthStatus
import com.marriott.mrt.core.vm.MarriottBaseViewModel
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
import com.marriott.mrt.v10.core.util.filterTerminalValues
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject
import javax.inject.Named

/**
 * Core ViewModel that handles observing and exposing authenticated
 * state to MarriottBaseViewModelFragment. This can be used to navigate
 * the user to a sign-in screen for features/screens that require
 * authentication.
 */
@HiltViewModel
class AuthViewModel @Inject constructor(
    private val authManager: AuthManager,
    private val signInRepository: SignInRepository,
    private val userRepository: UserRepository,
    private val paymentMethodsRepository: PaymentMethodsRepository,
    private val sharedKeyRepository: SharedKeyRepository,
    private val tripsRepository: TripsRepository,
    private val roomUpgradeRepository: RoomUpgradeRepository,
    private val pushNotificationRepository: PushNotificationRepository,
    private val celebrationRepository: CelebrationRepository,
    private val demContentRepository: DEMContentRepository,
    private val ambassadorPreferencesRepository: AmbassadorPreferencesRepository,
    private val wishlistRepository: WishlistRepository,
    private val partnerSessionRepository: PartnerSessionRepository,
    private val reservationRepository: ReservationRepository,
    private val modelStateManager: MRTModelStateManager,
    private val offerRepository: OfferRepository,
    private val giftCardsRepository: GiftCardsRepository,
    @Named(SharedPreferenceConstants.KoreanConsentPrefs.NAME) val koreanSharedPrefs: SharedPreferences
) :
    MarriottBaseViewModel<AuthState, AuthEvents>() {

    val tag: String? by lazy {
        AuthViewModel::class.simpleName
    }

    init {
        viewModelScope.launch {
            authManager.signInStatusFlow.collect {
                when (it) {
                    AuthStatus.UserNotSignedIn -> {
                        updateState {
                            copy(isSignedIn = false)
                        }
                    }

                    AuthStatus.UserSignedIn -> {
                        updateState {
                            copy(isSignedIn = true)
                        }
                    }

                    AuthStatus.UserSignedInSuccess -> {
                        clearGuestData()
                    }

                    AuthStatus.SignInRequired -> {
                        // show the sign in screen after a short delay so that the current screen
                        // can perform any actions (like navigate back after an API failure)
                        delay(1000)
                        sendEvent(AuthEvents.SignInDialogRequiredEvent)
                    }

                    AuthStatus.UserSignedOut -> {
                        signOutEveryone(false)
                    }

                    AuthStatus.UserSignedOutManually -> {
                        signOutEveryone(true)
                    }

                    is AuthStatus.ElevatedTokenRequired -> {
                        sendEvent(AuthEvents.ElevatedTokenRequiredEvent(it.hrtRequiredModel))
                    }

                    else -> {
                        // ignore AuthStatus' AuthViewModel doesn't need to handle
                    }
                }
            }
        }
        viewModelScope.launch {
            pushNotificationRepository.onTokenRefreshedEvent().collect {
                userRepository.toggleStayPush(
                        it.second,
                        deviceId = DeviceUtils.Application.getDeviceId(),
                        guestServiceId = pushNotificationRepository.getGuestServiceId()
                ).filterTerminalValues().first()
            }
        }
    }

    private fun clearGuestData() = viewModelScope.launch {
        modelStateManager.clearCache()
        demContentRepository.clearData()
        authManager.postSignInStatus(AuthStatus.UserSignedIn)
    }

    override fun buildInitialState(): AuthState {
        return AuthState(true)
    }

    private suspend fun signOutEveryone(isManualSignOut: Boolean) = viewModelScope.launch {
        sendEvent(AuthEvents.LoadingIndicatorEvent(isVisible = true))
        AdobeUtils.clearIdentityMap()
        if (isManualSignOut) {
            signOutPush()
        }
        signInRepository.invalidateRefreshToken()
        authManager.userSignedOut()
        modelStateManager.clearCache()
        userRepository.signOut()
        tripsRepository.signOut()
        reservationRepository.signOut()
        roomUpgradeRepository.signOut()
        sharedKeyRepository.signOut()
        paymentMethodsRepository.signOut()
        celebrationRepository.signOut()
        demContentRepository.clearData()
        ambassadorPreferencesRepository.signOut()
        wishlistRepository.signOut()
        partnerSessionRepository.signOut()
        offerRepository.signOut()
        giftCardsRepository.signOut()
        koreanSharedPrefs.edit {
            putBoolean(
                    SharedPreferenceConstants.KoreanConsentPrefs.Keys.IS_ALL_TERMS_ACCEPTED,
                    false
            )
        }
        authManager.postSignInStatus(AuthStatus.UserNotSignedIn)
        sendEvent(AuthEvents.LoadingIndicatorEvent(isVisible = false))
        sendEvent(AuthEvents.SignedOutEvent)

    }

    private suspend fun signOutPush() {
        // After signing out from all push services , we need to sign out from MPG too
        if (pushNotificationRepository.onSignOut()) {
            userRepository.toggleStayPush(
                    stayPushInd = false,
                    deviceId = DeviceUtils.Application.getDeviceId(),
                    guestServiceId = pushNotificationRepository.getGuestServiceId()
            ).filterTerminalValues().first()
        }
    }
}
