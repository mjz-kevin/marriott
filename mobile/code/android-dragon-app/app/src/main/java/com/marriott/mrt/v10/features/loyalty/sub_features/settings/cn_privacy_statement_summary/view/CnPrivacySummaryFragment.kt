package com.marriott.mrt.v10.features.loyalty.sub_features.settings.cn_privacy_statement_summary.view

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.View
import androidx.compose.runtime.Composable
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.marriott.mrt.R
import com.marriott.mrt.core.logging.TLogger
import com.marriott.mrt.core.vm.observeEvents
import com.marriott.mrt.v10.core.android_components.view.DESTINATION_NO_SIGN_IN_REQUIRED
import com.marriott.mrt.v10.core.android_components.view.MarriottBaseComposeFragment
import com.marriott.mrt.v10.features.loyalty.sub_features.settings.cn_privacy_statement_summary.view_model.CnPrivacySummaryEvents
import com.marriott.mrt.v10.features.loyalty.sub_features.settings.cn_privacy_statement_summary.view_model.CnPrivacySummaryViewModel
import com.marriott.mrt.v10.features.web.WebController
import com.marriott.mrt.v10.ui.common.navigation.navigateSafe
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class CnPrivacySummaryFragment :
        MarriottBaseComposeFragment<CnPrivacySummaryViewModel>() {

    override val viewModel: CnPrivacySummaryViewModel by viewModels()

    @Composable
    override fun Content() {
        CnPrivacySummaryView(viewModel = viewModel)
    }
    
    @Inject
    lateinit var webController: WebController

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        viewModel.observeEvents(lifecycleScope) { event ->
            when (event) {
                CnPrivacySummaryEvents.NavigateBack -> navigateBack()
                is CnPrivacySummaryEvents.NavigateToCnPrivacySummaryWeb -> openWeb(event.url)
                is CnPrivacySummaryEvents.NavigateToCnPrivacySummaryEmail -> openEmail(event.email)
            }
        }
    }

    override fun getSignInDestinationId(): Int = DESTINATION_NO_SIGN_IN_REQUIRED

    private fun openEmail(email: String) {
        try {
            val uri = Uri.parse("mailto:$email")
            startActivity(Intent(Intent.ACTION_SENDTO, uri))
        } catch (e: Exception) {
            TLogger.e(CnPrivacySummaryFragment::class.java.name, e.toString())
            val msg = getString(R.string.SETTINGS_PAGE_CONTACT_US_WITH_EMAIL, email)
            showAlertSnackbarWithUserDismiss(msg)
        }
    }

    private fun openWeb(url: String) {
        webController.openWeb(url, activity) { weblink ->
            findNavController().navigateSafe(
                    CnPrivacySummaryFragmentDirections.actionCnPrivacySummaryFragmentToWebViewFragment(url = weblink)
            )
        }
    }
}
