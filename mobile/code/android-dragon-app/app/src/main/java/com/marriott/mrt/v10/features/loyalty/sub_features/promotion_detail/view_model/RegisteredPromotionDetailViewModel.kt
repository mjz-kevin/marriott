package com.marriott.mrt.v10.features.loyalty.sub_features.promotion_detail.view_model

import android.content.SharedPreferences
import androidx.lifecycle.viewModelScope
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_api.network.LoadingState
import com.marriott.mrt.core.extensions.getOrDefault
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.core.util.AuthManager
import com.marriott.mrt.core.vm.MarriottBaseViewModel
import com.marriott.mrt.v10.core.persistence.SharedPreferenceConstants
import com.marriott.mrt.v10.core.persistence.models.feature_flag.FeatureFlagEntry
import com.marriott.mrt.v10.core.persistence.models.user.PromotionsModel
import com.marriott.mrt.v10.core.repositories.feature_flag.FeatureFlagRepository
import com.marriott.mrt.v10.core.repositories.observe
import com.marriott.mrt.v10.core.repositories.user.UserRepository
import com.marriott.mrt.v10.core.repositories.user.observeUserPromotion
import com.marriott.mrt.v10.core.util.filterSignedIn
import com.marriott.mrt.v10.core.util.filterSuccessfulValues
import com.marriott.mrt.v10.core.util.filterTerminalValues
import com.marriott.mrt.v10.features.loyalty.sub_features.promotion_detail.tracker.RegisteredPromotionDetailsMarketingTracker
import com.marriott.mrt.v10.features.loyalty.sub_features.promotions.common.PromotionUtils
import com.marriott.mrt.v10.features.loyalty.sub_features.promotions.common.PromotionUtils.formatPointsEarned
import com.marriott.mrt.v10.features.loyalty.sub_features.promotions.common.PromotionUtils.getBaseUrlForPromotions
import com.marriott.mrt.v10.features.loyalty.sub_features.promotions.common.PromotionUtils.getPromotionTitleText
import com.marriott.mrt.v10.features.loyalty.sub_features.promotions.common.PromotionUtils.isNightsPromotion
import com.marriott.mrt.v10.features.loyalty.sub_features.promotions.common.PromotionUtils.shouldShowBonusEliteNightCredits
import com.marriott.mrt.v10.features.loyalty.sub_features.promotions.common.PromotionUtils.shouldShowPromotionDetailsDescription
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject
import javax.inject.Named

/** ViewModel for the details promotion screen */
@HiltViewModel
class RegisteredPromotionDetailViewModel @Inject constructor(
        private val userRepository: UserRepository,
        private val contentResolver: MRTContentResolver,
        private val authManager: AuthManager,
        private val analytics: PromotionsDetailsAnalytics,
        private val marketingTracker: RegisteredPromotionDetailsMarketingTracker,
        private val featureFlagRepository: FeatureFlagRepository,
        @Named(SharedPreferenceConstants.LoyaltyPrefs.NAME) private val loyaltySharedPrefs: SharedPreferences
) : MarriottBaseViewModel<RegisteredPromotionDetailState, RegisteredPromotionDetailEvents>(analytics),
        PromotionDetailsItemActions {

    private var promotionId: String = ""
    private var isBypassInterruptEnabled: Boolean = FeatureFlagEntry.MRT_BYPASS_INTERRUPT_DEEPLINK_FEATURE.defaultValueAsBoolean

    init {
        loadFeatureFlags()
    }

    override fun buildInitialState() = RegisteredPromotionDetailState()

    override fun onBackClicked() {
        sendEvent(RegisteredPromotionDetailEvents.OnBackClicked)
    }

    override fun onDetailsClicked() {
        //Todo
    }

    /**
     * Share the promotion to the social media or others sharing platform
     */
    fun onSharePromotions() {
        currentState.promotionDetailTitle?.let {
            sendEvent(
                    RegisteredPromotionDetailEvents.OnSharePromotions(
                            promotionTitle = it,
                            promotionId = promotionId,
                            promotionImageUrl = currentState.promotionDetailImageUrl,
                            isBypassInterruptEnabled = isBypassInterruptEnabled,
                            analyticsPageName = analytics.pageName()
                    )
            )
        }

    }

    /**
     * Fetch the promotion from DB
     * Fetch the promotions only if promotionId is not initialised, this avoid multiple call since it is getting
     * called in onViewCreated
     * @param promoId Promotion ID
     */
    fun getPromotions(promoId: String, isRegisteredButtonClicked: Boolean) {
        if (promotionId.isEmpty()) {
            promotionId = promoId
            viewModelScope.launch {
                val promotion =
                        userRepository.promotions.observeUserPromotion().filterSuccessfulValues().first()
                val promotionModel = promotion.promotions.firstOrNull {
                    it.promotionId == promotionId
                }

                val rewards = userRepository.rewards.observe().filterTerminalValues().filterSignedIn(authManager)
                val rewardsModel = rewards.first().value()

                if (promotionModel != null) {
                    marketingTracker.trackPromoPage()
                    updateState {
                        copy(
                                promotionDetailTitle = getPromotionTitleText(
                                        promotionModel,
                                    contentResolver
                                ),
                                promotionDetailSubTitle = promotionModel.shortDescription,
                                promotionDetailBody = promotionModel.description.getOrDefault(),
                                promotionDetailSubBody = promotionModel.termsAndConditions.toString(),
                                promotionDetailImageUrl = promotionModel.imageUrl,
                                promotionDetailImageADA = promotionModel.imageAlternateText,
                                promotionDetailEarnedPoints = formatPointsEarned(
                                        promotionModel.pointsEarned
                                ),
                                promotionDetailIsProgressTracked = getPromotionTrackingVisibility(
                                        promotionModel
                                ),
                                promotionDetailHurdleAchieved = promotionModel.hurdleAchieved,
                                promotionDetailHurdleAchievedString = promotionModel.hurdleAchieved.toString(),
                                rewardLevelType = rewardsModel?.currentLevelType,
                                promotionNoOfStays = getNoOfStays(promotionModel),
                                promotionDetailMaxHurdle = promotionModel.maxHurdle.toInt(),
                                shouldDisplayPromotionDetailBody = shouldShowPromotionDetailsDescription(
                                        promotionModel
                                ),
                                promotionDetailEarnedPointsTitle = R.string.BONUS_POINTS_EARNED,
                                isGlobalPromotion = shouldShowBonusEliteNightCredits(
                                        promotionModel.promotionId
                                ),
                                promotionBaseUrl = getBaseUrlForPromotions()
                        )
                    }
                }
            }
        }
        if (isRegisteredButtonClicked) {
            sendEvent(RegisteredPromotionDetailEvents.DisplayFullScreenProgressLoader(true))
            analytics.trackRegisterClick(currentState.promotionDetailTitle.orEmpty(), promotionId)
            viewModelScope.launch {
                val promotionsState =
                        userRepository.registerPromotion(promotionId).filterTerminalValues()
                                .first()
                if (promotionsState.isSuccess) {
                    loyaltySharedPrefs.edit().putString(
                            SharedPreferenceConstants.LoyaltyPrefs.Keys.REGISTERED_PROMOTION,
                            promotionId
                    ).apply()
                    sendEvent(
                            RegisteredPromotionDetailEvents.DisplayFullScreenProgressLoader(false)
                    )
                    sendEvent(RegisteredPromotionDetailEvents.OnRegisterSuccess)
                    marketingTracker.trackPromotionRegistration()
                } else {
                    sendEvent(
                            RegisteredPromotionDetailEvents.DisplayFullScreenProgressLoader(false)
                    )
                    sendEvent(
                            RegisteredPromotionDetailEvents.OnRegisterFailed(
                                    (promotionsState as LoadingState.Error).error?.message
                                            ?: contentResolver.getString(
                                                    R.string.API_ERROR_API_IS_DOWN_MESSAGE
                                            )
                            )
                    )

                }
            }
        }
    }

    private fun loadFeatureFlags() = viewModelScope.launch {
        isBypassInterruptEnabled = featureFlagRepository.isFlagEnabled(FeatureFlagEntry.MRT_BYPASS_INTERRUPT_DEEPLINK_FEATURE)
    }

    private fun getNoOfStays(promotionModel: PromotionsModel): String =
            if (isNightsPromotion(promotionModel)) {
                contentResolver.getString(
                        R.string.PROMOTIONS_NIGHTS_MAXIMUM,
                        promotionModel.maxHurdle
                )
            } else {
                contentResolver.getString(
                        R.string.NUM_OF_STAYS,
                        promotionModel.maxHurdle,
                        promotionModel.hurdleAchieved
                )
            }

    private fun getPromotionTrackingVisibility(promotionModel: PromotionsModel): Boolean {
        if (PromotionUtils.shouldHideBonusPoints(promotionModel.promotionId)) {
            return false
        }

        if (promotionModel.isProgressTracked.getOrDefault()) {
            return true
        }

        return false
    }
}
