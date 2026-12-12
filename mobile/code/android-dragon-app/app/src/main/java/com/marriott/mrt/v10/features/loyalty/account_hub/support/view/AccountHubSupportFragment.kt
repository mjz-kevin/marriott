package com.marriott.mrt.v10.features.loyalty.account_hub.support.view

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.telephony.TelephonyManager
import android.view.View
import androidx.compose.runtime.Composable
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.marriott.mrt.BuildConfig
import com.marriott.mrt.R
import com.marriott.mrt.core.vm.observeEvents
import com.marriott.mrt.v10.core.android_components.view.MarriottBaseComposeFragment
import com.marriott.mrt.v10.features.loyalty.account_hub.support.view_model.AccountHubSupportEvent
import com.marriott.mrt.v10.features.loyalty.account_hub.support.view_model.AccountHubSupportTileItem
import com.marriott.mrt.v10.features.loyalty.account_hub.support.view_model.AccountHubSupportTileItemTypes
import com.marriott.mrt.v10.features.loyalty.account_hub.support.view_model.AccountHubSupportViewModel
import com.marriott.mrt.v10.features.web.WebController
import com.marriott.mrt.v10.ui.common.navigation.navigateSafe
import dagger.hilt.android.AndroidEntryPoint
import java.util.Locale
import javax.inject.Inject

@AndroidEntryPoint
class AccountHubSupportFragment : MarriottBaseComposeFragment<AccountHubSupportViewModel>() {

    override val viewModel: AccountHubSupportViewModel by viewModels()

    @Composable
    override fun Content() {
        AccountHubSupportView(viewModel = viewModel)
    }

    override fun getSignInDestinationId(): Int = R.id.myAccountSignedOutFragment

    @Inject
    lateinit var webController: WebController

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        viewModel.observeEvents(lifecycleScope) {
            when (it) {
                is AccountHubSupportEvent.OnBackClicked -> navigateBack()
                is AccountHubSupportEvent.SupportTileClicked -> handleSupportNavigation(it.tile)
                is AccountHubSupportEvent.MakeAmbSupportRequest -> navigateToDialerOrEmail(it.emailOrNumber)
                is AccountHubSupportEvent.NavigateToWebsite -> openLinkInWebView(it.url)
            }
        }

    }

    private fun handleSupportNavigation(tile: AccountHubSupportTileItem) {
        when (tile.tileType) {
            AccountHubSupportTileItemTypes.VISIT_HELP_CENTER -> navigateToHelpCenter(viewModel.getHelpCenterUrl())
            AccountHubSupportTileItemTypes.FEEDBACK -> navigateToFeedbackForm()
            AccountHubSupportTileItemTypes.TITANIUM_SUPPORT -> navigateToDialerOrEmail(tile.bodyPhoneNumber)
        }
    }

    private fun navigateToHelpCenter(url: String) {
        webController.openWeb(url, activity) { destinationUrl ->
            findNavController().navigateSafe(
                    AccountHubSupportFragmentDirections.actionAccountHubSupportFragmentToWebViewFragment(destinationUrl)
            )
        }
    }

    // need to implement once find the replacement of medallia
    private fun navigateToFeedbackForm() = Unit

    private fun navigateToDialerOrEmail(emailOrNumber: String?) {
        if (emailOrNumber?.contains("[@]".toRegex()) == true) {
            //Send Email action
            val intent = Intent(Intent.ACTION_SENDTO).apply {
                data = Uri.parse("mailto:") // only email apps should handle this
                putExtra(Intent.EXTRA_EMAIL, arrayOf(emailOrNumber))
            }
            if (intent.resolveActivity(requireContext().packageManager) != null) {
                startActivity(intent)
            }
        } else {
            val numberUri = Uri.parse("tel:$emailOrNumber")
            val dialIntent = Intent(Intent.ACTION_DIAL, numberUri)
            // Start an activity if it's safe
            if (dialIntent.resolveActivity(requireContext().packageManager) != null) {
                requireContext().startActivity(dialIntent)
            }
        }
    }

    private fun feedbackEmailBody(): String {
        val operatorName =
                (activity?.getSystemService(Context.TELEPHONY_SERVICE) as? TelephonyManager)
                        ?.networkOperatorName

        val appVersion = getString(
                R.string.CONTACT_EMAIL_BODY_APP_VERSION,
                BuildConfig.VERSION_NAME
        ) + "\n"
        val androidVersion =
                getString(R.string.CONTACT_EMAIL_BODY_ANDROID_VERSION, Build.VERSION.RELEASE) + "\n"
        val deviceType = getString(
                R.string.CONTACT_EMAIL_BODY_DEVICE_TYPE,
                "${Build.MANUFACTURER} ${Build.MODEL}"
        ) + "\n"
        val operator = if (operatorName.isNullOrEmpty()) {
            getString(
                    R.string.CONTACT_EMAIL_BODY_PROVIDER,
                    "N/A"
            )
        } else {
            getString(
                    R.string.CONTACT_EMAIL_BODY_PROVIDER,
                    operatorName
            )
        } + "\n"
        val locale = getString(R.string.CONTACT_EMAIL_BODY_LOCALE, Locale.getDefault())

        return appVersion +
                androidVersion +
                deviceType +
                operator +
                locale
    }

    /**
     * To open a web page
     */
    private fun openLinkInWebView(url: String) {
        webController.openWeb(url, activity) { destinationUrl ->
            findNavController().navigateSafe(
                    AccountHubSupportFragmentDirections.actionAccountHubSupportFragmentToWebViewFragment(
                            destinationUrl
                    )
            )
        }
    }
}
