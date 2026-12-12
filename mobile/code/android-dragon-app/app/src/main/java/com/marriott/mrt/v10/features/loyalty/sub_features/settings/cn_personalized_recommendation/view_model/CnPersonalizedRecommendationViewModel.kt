package com.marriott.mrt.v10.features.loyalty.sub_features.settings.cn_personalized_recommendation.view_model

import com.marriott.mrt.core.vm.MarriottBaseViewModel
import com.marriott.mrt.v10.core.repositories.user.CnPersonalizedRecommendationRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class CnPersonalizedRecommendationViewModel @Inject constructor(
        private val repository: CnPersonalizedRecommendationRepository,
) : MarriottBaseViewModel<CnPersonalizedRecommendationViewState, CnPersonalizedRecommendationEvents>() {

    override fun buildInitialState(): CnPersonalizedRecommendationViewState =
            CnPersonalizedRecommendationViewState(
                    isChecked = repository.isCheckedPersonalizedRecommendation()
            )

    fun onBackClicked() = sendEvent(CnPersonalizedRecommendationEvents.NavigateBack)

    /***
     * save the state of switch
     * @param isChecked the state of switch button.
     */
    fun onCheckedChanged(isChecked: Boolean) {
        updateState { copy(isChecked = isChecked) }
        repository.savePersonalizedRecommendationChecked(isChecked)
    }
}
