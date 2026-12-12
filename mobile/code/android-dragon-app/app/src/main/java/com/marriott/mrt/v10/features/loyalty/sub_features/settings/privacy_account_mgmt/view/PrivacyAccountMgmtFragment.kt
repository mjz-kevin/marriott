package com.marriott.mrt.v10.features.loyalty.sub_features.settings.privacy_account_mgmt.view

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.compose.runtime.Composable
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.google.android.gms.oss.licenses.OssLicensesMenuActivity
import com.marriott.mrt.R
import com.marriott.mrt.core.vm.observeEvents
import com.marriott.mrt.v10.core.android_components.view.MarriottBaseComposeFragment
import com.marriott.mrt.v10.features.loyalty.sub_features.settings.privacy_account_mgmt.view_model.PrivacyAccountMgmtEvents
import com.marriott.mrt.v10.features.loyalty.sub_features.settings.privacy_account_mgmt.view_model.PrivacyAccountMgmtViewModel
import com.marriott.mrt.v10.features.web.WebController
import com.marriott.mrt.v10.ui.common.navigation.navigateSafe
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class PrivacyAccountMgmtFragment :
        MarriottBaseComposeFragment<PrivacyAccountMgmtViewModel>() {

    @Inject
    lateinit var webController: WebController

    @Composable
    override fun Content() {
        PrivacyAccountMgmtView(viewModel = viewModel)
    }

    override val viewModel: PrivacyAccountMgmtViewModel by viewModels()

    override fun getSignInDestinationId(): Int = R.id.myAccountSignedOutFragment

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        viewModel.observeEvents(lifecycleScope) {
            when (it) {
                PrivacyAccountMgmtEvents.NavigateBack -> navigateBack()
                PrivacyAccountMgmtEvents.NavigateToTermsAndCondition -> findNavController().navigateSafe(
                        R.id.action_privacyAccountMgmtFragment_to_termsAndConditionsFragment
                )

                PrivacyAccountMgmtEvents.NavigateToCancelOrDeleteAccount ->
                    findNavController().navigateSafe(
                            R.id.action_privacyAccountMgmtFragment_to_cancelAndDeleteFragment
                    )

                PrivacyAccountMgmtEvents.NavigateToCnPersonalizedRecommendation ->
                    findNavController().navigateSafe(
                            R.id.action_privacyAccountMgmtFragment_to_cnPersonalizedRecommendationFragment
                    )

                is PrivacyAccountMgmtEvents.NavigateToCnPrivacySummary ->
                    findNavController().navigateSafe(
                            R.id.action_privacyAccountMgmtFragment_to_cnPrivacySummaryFragment
                    )

                is PrivacyAccountMgmtEvents.NavigateToCaliforniaStatement -> openLinkInWebView(it.url)
                is PrivacyAccountMgmtEvents.NavigateToDataPrivacyCenter -> openLinkInWebView(it.url)
                is PrivacyAccountMgmtEvents.NavigateToYourPrivacyRights -> openLinkInWebView(it.url)
                PrivacyAccountMgmtEvents.NavigateOpenSourceLicenses -> {
                    OssLicensesMenuActivity.setActivityTitle(getString(R.string.SETTINGS_PAGE_PRIVACY_OPEN_SOURCE))
                    startActivity(Intent(requireContext(), OssLicensesMenuActivity::class.java))
                }
            }
        }
    }

    private fun openLinkInWebView(url: String) {
        webController.openWeb(url, activity) { destinationUrl ->
            findNavController().navigateSafe(
                    PrivacyAccountMgmtFragmentDirections.actionPrivacyAccountMgmtFragmentToWebViewFragment(
                        destinationUrl
                    )
            )
        }
    }
}
