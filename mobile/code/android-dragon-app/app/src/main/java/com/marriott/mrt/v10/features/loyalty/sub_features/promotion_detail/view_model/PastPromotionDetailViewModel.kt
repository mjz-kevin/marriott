package com.marriott.mrt.v10.features.loyalty.sub_features.promotion_detail.view_model

import androidx.lifecycle.viewModelScope
import com.marriott.mrt.R
import com.marriott.mrt.core.vm.MarriottBaseViewModel
import com.marriott.mrt.v10.core.persistence.models.feature_flag.FeatureFlagEntry
import com.marriott.mrt.v10.core.repositories.feature_flag.FeatureFlagRepository
import com.marriott.mrt.v10.core.repositories.user.UserRepository
import com.marriott.mrt.v10.core.repositories.user.observeUserPromotion
import com.marriott.mrt.v10.core.util.filterSuccessfulValues
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * ViewModel for the details promotion screen
 */
@HiltViewModel
class PastPromotionDetailViewModel @Inject constructor(
        private val userRepository: UserRepository,
        private val analytics: PromotionsDetailsAnalytics,
        private val featureFlagRepository: FeatureFlagRepository
) : MarriottBaseViewModel<PastPromotionDetailState, PastPromotionDetailEvents>(analytics),
        PromotionDetailsItemActions {

    private var promotionId: String = ""
    private var isBypassInterruptEnabled: Boolean = FeatureFlagEntry.MRT_BYPASS_INTERRUPT_DEEPLINK_FEATURE.defaultValueAsBoolean

    init {
        loadFeatureFlags()
    }

    override fun buildInitialState() = PastPromotionDetailState()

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
                        userRepository.promotions.observeUserPromotion().filterSuccessfulValues().first()
                val promotionModel = promotion.promotions.firstOrNull {
                    it.promotionId == promotionId
                }

                if (promotionModel != null) {
                    updateState {
                        copy(
                                promotionDetailTitle = promotionModel.promotionName,
                                promotionDetailSubTitle = promotionModel.shortDescription,
                                promotionDetailBody = promotionModel.maxDescription,
                                promotionDetailSubBody = promotionModel.description,
                                promotionDetailImageUrl = promotionModel.imageUrl,
                                promotionDetailImageADA = promotionModel.imageAlternateText,
                                promotionDetailEarnedPoints = promotionModel.pointsEarned.toString(),
                                promotionDetailEarnedTitle = R.string.BONUS_POINTS_EARNED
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
        currentState.promotionDetailTitle?.let {
            sendEvent(
                    PastPromotionDetailEvents.OnSharePromotions(
                            it,
                            promotionId,
                            currentState.promotionDetailImageUrl,
                            isBypassInterruptEnabled,
                            analytics.pageName()
                    )
            )
        }
    }

    override fun onBackClicked() {
        sendEvent(PastPromotionDetailEvents.OnBackClicked)
    }

    override fun onDetailsClicked() {
        //Todo
    }

    private fun loadFeatureFlags() =
            viewModelScope.launch {
                isBypassInterruptEnabled = featureFlagRepository.isFlagEnabled(FeatureFlagEntry.MRT_BYPASS_INTERRUPT_DEEPLINK_FEATURE)
            }

}
