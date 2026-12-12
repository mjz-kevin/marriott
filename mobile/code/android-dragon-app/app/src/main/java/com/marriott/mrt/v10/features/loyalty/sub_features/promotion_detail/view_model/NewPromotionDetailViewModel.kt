package com.marriott.mrt.v10.features.loyalty.sub_features.promotion_detail.view_model

import androidx.lifecycle.viewModelScope
import com.marriott.components.generic_adapter.GenericItemActionCallback
import com.marriott.mrt.bonvoy_api.network.LoadingState
import com.marriott.mrt.core.extensions.getOrDefault
import com.marriott.mrt.core.vm.MarriottBaseViewModel
import com.marriott.mrt.v10.core.persistence.models.feature_flag.FeatureFlagEntry
import com.marriott.mrt.v10.core.repositories.feature_flag.FeatureFlagRepository
import com.marriott.mrt.v10.core.repositories.user.UserRepository
import com.marriott.mrt.v10.core.repositories.user.observeUserPromotion
import com.marriott.mrt.v10.core.util.filterSuccessfulValues
import com.marriott.mrt.v10.core.util.filterTerminalValues
import com.marriott.mrt.v10.features.loyalty.sub_features.promotion_detail.tracker.RegisteredPromotionDetailsMarketingTracker
import com.marriott.mrt.v10.features.loyalty.sub_features.promotions.common.PromotionUtils
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * ViewModel for the details promotion screen
 */
@HiltViewModel
class NewPromotionDetailViewModel @Inject constructor(
        private val userRepository: UserRepository,
        private val analytics: PromotionsDetailsAnalytics,
        private val marketingTracker: RegisteredPromotionDetailsMarketingTracker,
        private val featureFlagRepository: FeatureFlagRepository
) : MarriottBaseViewModel<NewPromotionDetailState, NewPromotionDetailEvents>(analytics),
        PromotionDetailsItemActions {

    private var promotionId: String = ""
    private var isBypassInterruptEnabled: Boolean = FeatureFlagEntry.MRT_BYPASS_INTERRUPT_DEEPLINK_FEATURE.defaultValueAsBoolean

    init {
        loadFeatureFlags()
    }

    override fun buildInitialState() = NewPromotionDetailState()

    /**
     * Share the promotion to the social media or others sharing platform
     */
    fun onSharePromotions() {
        currentState.promotionDetailTitle?.let {
            sendEvent(
                    NewPromotionDetailEvents.OnSharePromotions(
                            currentState.promotionDetailTitle.orEmpty(),
                            promotionId,
                            currentState.promotionDetailImageUrl,
                            isBypassInterruptEnabled,
                            analytics.pageName()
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
    fun getPromotions(promoId: String, registerNewPromotion: Boolean) {
        if (promotionId.isEmpty()) {
            promotionId = promoId
            viewModelScope.launch {
                val promotion =
                        userRepository.promotions.observeUserPromotion().filterSuccessfulValues().first()
                val promotionModel = promotion.promotions.firstOrNull {
                    it.promotionId == promotionId
                }
                if (promotionModel != null) {
                    marketingTracker.trackPromoPage()
                    updateState {
                        copy(
                                promotionDetailTitle = promotionModel.titleText,
                                promotionDetailSubTitle = promotionModel.shortDescription,
                                promotionDetailBody = promotionModel.description.toString(),
                                promotionDetailSubBody = promotionModel.termsAndConditions.toString(),
                                promotionDetailImageUrl = promotionModel.imageUrl,
                                promotionDetailImageADA = promotionModel.imageAlternateText,
                                promotionBaseUrl = PromotionUtils.getBaseUrlForPromotions()
                        )
                    }

                    // Register new promotion automatically while we come from deeplink
                    if (registerNewPromotion) {
                        onRegisterClicked()
                    }
                }
            }
        }
    }

    override fun onBackClicked() {
        sendEvent(NewPromotionDetailEvents.OnBackClicked)
    }

    override fun onDetailsClicked() {
        //Todo
    }

    fun onRegisterClicked() {
        analytics.trackRegisterClick(currentState.promotionDetailTitle.getOrDefault(), promotionId)
        marketingTracker.trackRegisterButtonClick()
        viewModelScope.launch {
            val promotionsState = userRepository.registerPromotion(promotionId).filterTerminalValues().first()
            if (promotionsState.isSuccess) {
                updateState {
                    copy(
                            isRegistered = true
                    )
                }
                marketingTracker.trackPromotionRegistration()
                sendEvent(NewPromotionDetailEvents.OnRegisterSuccess)
            } else if (promotionsState.isError) {
                sendEvent(
                        NewPromotionDetailEvents.OnRegisterFailed(
                                (promotionsState as LoadingState.Error).error?.message ?: ""
                        )
                )
            }
        }
    }

    private fun loadFeatureFlags() = viewModelScope.launch {
        isBypassInterruptEnabled = featureFlagRepository.isFlagEnabled(FeatureFlagEntry.MRT_BYPASS_INTERRUPT_DEEPLINK_FEATURE)
    }

    interface PromotionDetailsItemActions : GenericItemActionCallback {
        fun onBackClicked()
        fun onDetailsClicked()
    }
}
