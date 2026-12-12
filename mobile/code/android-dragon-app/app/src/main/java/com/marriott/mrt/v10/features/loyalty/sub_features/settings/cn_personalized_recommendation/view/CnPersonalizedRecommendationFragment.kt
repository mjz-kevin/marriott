package com.marriott.mrt.v10.features.loyalty.sub_features.settings.cn_personalized_recommendation.view

import android.os.Bundle
import android.view.View
import androidx.compose.runtime.Composable
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import com.marriott.mrt.core.vm.observeEvents
import com.marriott.mrt.v10.core.android_components.view.DESTINATION_NO_SIGN_IN_REQUIRED
import com.marriott.mrt.v10.core.android_components.view.MarriottBaseComposeFragment
import com.marriott.mrt.v10.features.loyalty.sub_features.settings.cn_personalized_recommendation.view_model.CnPersonalizedRecommendationEvents
import com.marriott.mrt.v10.features.loyalty.sub_features.settings.cn_personalized_recommendation.view_model.CnPersonalizedRecommendationViewModel
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class CnPersonalizedRecommendationFragment :
        MarriottBaseComposeFragment<CnPersonalizedRecommendationViewModel>() {

    override val viewModel: CnPersonalizedRecommendationViewModel by viewModels()

    @Composable
    override fun Content() {
        CnPersonalizedRecommendationView(viewModel = viewModel)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        viewModel.observeEvents(lifecycleScope) { event ->
            when (event) {
                CnPersonalizedRecommendationEvents.NavigateBack -> navigateBack()
            }
        }
    }

    override fun getSignInDestinationId(): Int = DESTINATION_NO_SIGN_IN_REQUIRED
    
}
