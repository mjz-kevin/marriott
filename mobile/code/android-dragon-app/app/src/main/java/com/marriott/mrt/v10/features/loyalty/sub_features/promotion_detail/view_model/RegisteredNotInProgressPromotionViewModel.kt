package com.marriott.mrt.v10.features.loyalty.sub_features.promotion_detail.view_model

import androidx.lifecycle.viewModelScope
import com.marriott.mrt.R
import com.marriott.mrt.core.extensions.getOrDefault
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.core.vm.MarriottBaseViewModel
import com.marriott.mrt.v10.core.persistence.models.feature_flag.FeatureFlagEntry
import com.marriott.mrt.v10.core.repositories.feature_flag.FeatureFlagRepository
import com.marriott.mrt.v10.core.repositories.user.UserRepository
import com.marriott.mrt.v10.core.repositories.user.observeUserPromotion
import com.marriott.mrt.v10.core.util.filterTerminalValues
import com.marriott.mrt.v10.features.loyalty.sub_features.promotions.common.PromotionUtils.formatPointsEarned
import com.marriott.mrt.v10.features.loyalty.sub_features.promotions.common.PromotionUtils.getBaseUrlForPromotions
import com.marriott.mrt.v10.features.loyalty.sub_features.promotions.common.PromotionUtils.getPromotionTitleText
import com.marriott.mrt.v10.features.loyalty.sub_features.promotions.common.PromotionUtils.shouldHideBonusPoints
import com.marriott.mrt.v10.features.loyalty.sub_features.promotions.common.PromotionUtils.shouldShowBonusEliteNightCredits
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class RegisteredNotInProgressPromotionViewModel @Inject constructor(
        private val userRepository: UserRepository,
        private val mrtContentResolver: MRTContentResolver,
        private val featureFlagRepository: FeatureFlagRepository,
        private val analytics: PromotionsDetailsAnalytics
) : MarriottBaseViewModel<RegisteredNotInProgressPromotionViewState, RegisteredNotInProgressPromotionEvents>() {

    private var promotionId: String = ""
    private var isBypassInterruptEnabled: Boolean = FeatureFlagEntry.MRT_BYPASS_INTERRUPT_DEEPLINK_FEATURE.defaultValueAsBoolean

    init {
        loadFeatureFlags()
    }

    override fun buildInitialState(): RegisteredNotInProgressPromotionViewState = RegisteredNotInProgressPromotionViewState()

    /**
     * Fetch the promotion from DB
     * Fetch the promotions only if promotionId is not initialised, this avoid multiple call since it is getting
     * called in onViewCreated
     * @param promoId Promotion ID
     */
    fun getPromotions(promoId: String) {
        if (promotionId.isEmpty()) {
            promotionId = promoId
            viewModelScope.launch {
                val promotion =
                        userRepository.promotions.observeUserPromotion().filterTerminalValues().first()
                val promotionModel = promotion.value()?.promotions?.firstOrNull {
                    it.promotionId == promotionId
                }
                if (promotionModel != null) {
                    updateState {
                        copy(
                                promotionDetailTitle = getPromotionTitleText(
                                    promotionModel,
                                    mrtContentResolver
                                ).getOrDefault(),
                                promotionDetailSubTitle = promotionModel.shortDescription.getOrDefault(),
                                promotionDetailBody = promotionModel.description.toString(),
                                promotionDetailSubBody = promotionModel.termsAndConditions.toString(),
                                promotionDetailImageUrl = promotionModel.imageUrl.getOrDefault(),
                                promotionDetailImageADA = promotionModel.imageAlternateText.getOrDefault(),
                                promotionDetailEarnedPoints = formatPointsEarned(promotionModel.pointsEarned),
                                promotionDetailHurdleAchieved = promotionModel.hurdleAchieved.toString(),
                                promotionDetailEarnedPointsTitle = R.string.BONUS_POINTS_EARNED,
                                isGlobalPromotion = shouldShowBonusEliteNightCredits(
                                        promotionModel.promotionId
                                ),
                                isTasteOfGoldPromotion = shouldHideBonusPoints(
                                        promotionModel.promotionId
                                ),
                                promotionBaseUrl = getBaseUrlForPromotions()
                        )
                    }
                }
            }
        }
    }

    /**
     * Share the promotion to the social media or others sharing platform
     */
    fun onSharePromotions() {
        sendEvent(
                RegisteredNotInProgressPromotionEvents.OnSharePromotions(
                        currentState.promotionDetailTitle,
                        promotionId,
                        currentState.promotionDetailImageUrl,
                        isBypassInterruptEnabled = isBypassInterruptEnabled,
                        analyticsPageName = analytics.pageName()
                )
        )
    }

    fun onBackClicked() {
        sendEvent(RegisteredNotInProgressPromotionEvents.OnBackClicked)
    }

    private fun loadFeatureFlags() = viewModelScope.launch {
        isBypassInterruptEnabled = featureFlagRepository.isFlagEnabled(FeatureFlagEntry.MRT_BYPASS_INTERRUPT_DEEPLINK_FEATURE)
    }
}
