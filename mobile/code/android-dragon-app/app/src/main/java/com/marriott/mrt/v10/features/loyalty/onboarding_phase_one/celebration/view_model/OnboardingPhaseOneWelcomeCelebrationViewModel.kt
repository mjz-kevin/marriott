package com.marriott.mrt.v10.features.loyalty.onboarding_phase_one.celebration.view_model

import android.content.SharedPreferences
import androidx.lifecycle.viewModelScope
import com.marriott.mrt.R
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.core.vm.MarriottBaseViewModel
import com.marriott.mrt.v10.core.persistence.SharedPreferenceConstants
import com.marriott.mrt.v10.core.persistence.models.dem.DEMContent
import com.marriott.mrt.v10.core.persistence.models.feature_flag.FeatureFlagEntry
import com.marriott.mrt.v10.core.persistence.models.user.UserInfoModel
import com.marriott.mrt.v10.core.persistence.models.user.daysSinceJoiningFromZero
import com.marriott.mrt.v10.core.repositories.celebration.CelebrationRepository
import com.marriott.mrt.v10.core.repositories.dem.DEMContentRepository
import com.marriott.mrt.v10.core.repositories.dem.DEMParameter
import com.marriott.mrt.v10.core.repositories.dem.TargetMbox
import com.marriott.mrt.v10.core.repositories.feature_flag.FeatureFlagRepository
import com.marriott.mrt.v10.core.repositories.user.UserRepository
import com.marriott.mrt.v10.core.repositories.user.observeUser
import com.marriott.mrt.v10.core.util.filterTerminalValues
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject
import javax.inject.Named

@HiltViewModel
class OnboardingPhaseOneWelcomeCelebrationViewModel @Inject constructor(
        userRepository: UserRepository,
        celebrationRepository: CelebrationRepository,
        private val demContentRepository: DEMContentRepository,
        private val mrtContentResolver: MRTContentResolver,
        private val onboardingPhaseOneWelcomeAnalytics: OnboardingPhaseOneWelcomeAnalytics,
        private val featureFlagRepository: FeatureFlagRepository,
        @Named(SharedPreferenceConstants.LoyaltyPrefs.NAME) private val loyaltySharedPrefs: SharedPreferences
) : MarriottBaseViewModel<OnboardingPhaseOneWelcomeCelebrationViewState, OnboardingPhaseOneWelcomeCelebrationEvents>(
        onboardingPhaseOneWelcomeAnalytics
) {

    private val userInfo = userRepository.userInfo.observeUser().filterTerminalValues()
    private val isJoiningFromTrips: Boolean = celebrationRepository.getIsNewJoinerFromTrips()
    private val rewards = userRepository.rewards.observeUser().filterTerminalValues()
    private val promotions = userRepository.promotions.observeUser().filterTerminalValues()

    private var demLoadName: String? = null
    private var demJob: Job? = null
    private var mboxDeeplink: String? = null
    private var isMGPLocationSearchRedesignEnabled: Boolean = false

    init {
        finalizeInitialState()
    }

    override fun buildInitialState(): OnboardingPhaseOneWelcomeCelebrationViewState = OnboardingPhaseOneWelcomeCelebrationViewState()

    /**
     * This fun is for updating the UI of the screen and loads the Mbox data to be displayed
     */
    private fun finalizeInitialState() {
        viewModelScope.launch {
            isMGPLocationSearchRedesignEnabled = featureFlagRepository.isFlagEnabled(FeatureFlagEntry.MGP_SEARCH_LOCATION_REDESIGN)

            updateState {
                copy(
                        buttonTitle = if (isJoiningFromTrips) {
                            mrtContentResolver.getString(
                                    R.string.BOOK_A_TRIP_BUTTON_TITLE
                            )
                        } else {
                            mrtContentResolver.getString(R.string.ONBOARDING_WELCOME_BUTTON_TITLE)
                        }
                )
            }
            sendEvent(OnboardingPhaseOneWelcomeCelebrationEvents.StartConfetti)

            userInfo.first().value()?.let { userInfoModel ->
                updateState {
                    copy(
                            welcomeTitle = mrtContentResolver.getString(
                                    R.string.ONBOARDING_WELCOME_TITLE_TEXT,
                                    userInfoModel.getUserFirstName()
                            )
                    )
                }

                loadDEMOnboardOffer(userInfo = userInfoModel)
            }

        }
    }

    // Navigate back to previous screen
    fun onClickCloseDialog() {
        sendEvent(OnboardingPhaseOneWelcomeCelebrationEvents.NavigateBack)
    }

    // Navigate to Booking or Search Location depending on isJoiningFromTrips
    fun onClickExploreHotels() {
        if (isJoiningFromTrips) {
            sendEvent(
                OnboardingPhaseOneWelcomeCelebrationEvents.NavigateToBookATrip(isMGPLocationSearchRedesignEnabled)
            )
        } else {
            onboardingPhaseOneWelcomeAnalytics.trackSaveButtonClick()
            sendEvent(OnboardingPhaseOneWelcomeCelebrationEvents.NavigateToHome)
        }
    }

    private fun onClickMBOX() {
        mboxDeeplink?.let {
            sendEvent(OnboardingPhaseOneWelcomeCelebrationEvents.MboxNavigation(it))
        }
    }

    /**
     * Load DEM Tiles needed for Onboarding Welcome screen.
     */
    private fun loadDEMOnboardOffer(userInfo: UserInfoModel) {
        if (demLoadName == userInfo.customerId) {
            return
        }

        //we only need to re-load DEM if the user has changed
        demLoadName = userInfo.customerId
        demJob?.cancel()

        demJob = viewModelScope.launch {
            val userPromotionsModel = promotions.first().value()
            val userRewardsModel = rewards.first().value()
            val daysSinceJoining = userRewardsModel?.daysSinceJoiningFromZero()
            val promotionId = loyaltySharedPrefs.getString(SharedPreferenceConstants.LoyaltyPrefs.Keys.REGISTERED_PROMOTION, null)

            val params = listOf(
                    DEMParameter.Builder()
                            .setMbox(TargetMbox.Onboarding.ONBOARDING_OFFER)
                            .addTargetParams(daysSinceJoining = daysSinceJoining, userRewards = userRewardsModel, promotionId = promotionId)
                            .addPromotionsParams(userPromotionsModel = userPromotionsModel)
                            .build()
            )

            demContentRepository.fetchDynamicContent(params).collect { res ->
                if (res.isSuccess) {
                    val offerDEMItem = res.value()?.firstOrNull()
                    offerDEMItem?.let { demModel ->
                        if (demModel.demContentList.isNotEmpty()) {
                            demModel.demContentList.firstOrNull { demContent ->
                                demContent.headLineText.isNotEmpty()
                            }?.let { demContent ->
                                mboxDeeplink = demContent.destinationUrl
                                val tile = demContent.toCelebrationTileItem()

                                updateState {
                                    copy(
                                            tileItem = tile
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    private fun DEMContent.toCelebrationTileItem(): CelebrationTileItem {
        return CelebrationTileItem(
                adobeTargetKey = adobeTargetKey,
                headlineText = headLineText,
                imageUrl = imageUrl,
                endImageUrl = callToActionImageName,
                analytics = onboardingPhaseOneWelcomeAnalytics,
                metaTags = metaTag,
                category = category,
                analyticsName = analyticsName,
                event = {
                    onClickMBOX()
                }
        )
    }

}
