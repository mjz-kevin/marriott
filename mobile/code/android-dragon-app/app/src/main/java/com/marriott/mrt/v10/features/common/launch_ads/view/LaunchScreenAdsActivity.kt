package com.marriott.mrt.v10.features.common.launch_ads.view

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.lifecycle.lifecycleScope
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.core.vm.observeEvents
import com.marriott.mrt.v10.core.android_components.view.MarriottBaseViewModelActivity
import com.marriott.mrt.v10.core.deep_links.DeepLinkConstants
import com.marriott.mrt.v10.core.deep_links.DeepLinkUtils
import com.marriott.mrt.v10.features.booking.sub_features.offer_details.view.OfferDetailsFragmentArgs
import com.marriott.mrt.v10.features.common.launch_ads.view_model.LaunchScreenAdsViewEvent
import com.marriott.mrt.v10.features.common.launch_ads.view_model.LaunchScreenAdsViewModel
import com.marriott.mrt.v10.features.web.WebController
import com.marriott.mrt.v10.ui.common.navigation.MRTNavigationBuilder
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

/**
 * contains the UI for [LaunchScreenAdsActivity] screen
 */
@AndroidEntryPoint
class LaunchScreenAdsActivity :
    MarriottBaseViewModelActivity<LaunchScreenAdsViewModel>() {

    @Inject
    lateinit var webController: WebController

    override val viewModel: LaunchScreenAdsViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setupNavigationBarEdgeToEdge(window.decorView)
        setContent {
            BonvoyTheme {
                LaunchScreenAdsView(viewModel)
            }
        }
        viewModel.baseAnalytics?.onViewCreated()
        viewModel.observeEvents(lifecycleScope) {
            when (it) {
                is LaunchScreenAdsViewEvent.NavigateBackToApp -> navigateBackToApp()
                is LaunchScreenAdsViewEvent.NavigateToWeb -> navigateToWeb(it.destinationUrl)
                is LaunchScreenAdsViewEvent.NavigateToOfferDetails -> navigateToOfferDetails(
                        it.offerId,
                        it.pageName
                )
            }
        }
    }

    private fun navigateBackToApp() {
        finish()
    }

    private fun navigateToWeb(url: String) {
        if (url.isNotEmpty()) {
            val uri = DeepLinkUtils.createDeepLinkUri(
                    DeepLinkConstants.Value.SCHEME_MARRIOTT_CN_FULL,
                    mapOf(
                            DeepLinkConstants.Param.FUNCTION_ID to DeepLinkConstants.Screen.HOME_PAGE,
                            DeepLinkConstants.Param.URL to url,
                            DeepLinkConstants.Param.TITLE to ""
                    )
            )
            startActivity(
                    MRTNavigationBuilder(uri, R.navigation.home_10)
                            .buildIntent(this)
            )
        } else {
            navigateBackToApp()
        }
    }

    private fun navigateToOfferDetails(offerId: String, pageName: String) {
        startActivity(
                MRTNavigationBuilder(R.navigation.home_10, R.id.offerDetailsFragment)
                        .addExtras(OfferDetailsFragmentArgs(offerId, pageName).toBundle())
                        .buildIntent(this)
        )
    }
}