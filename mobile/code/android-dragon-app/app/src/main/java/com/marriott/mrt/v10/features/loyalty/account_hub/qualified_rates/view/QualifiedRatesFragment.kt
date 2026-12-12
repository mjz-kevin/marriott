package com.marriott.mrt.v10.features.loyalty.account_hub.qualified_rates.view

import android.os.Bundle
import android.view.View
import androidx.compose.runtime.Composable
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.marriott.mrt.R
import com.marriott.mrt.v10.core.android_components.view.MarriottBaseViewModelComposableFragmentV2
import com.marriott.mrt.v10.features.loyalty.account_hub.qualified_rates.view_model.QualifiedRatesEvent
import com.marriott.mrt.v10.features.loyalty.account_hub.qualified_rates.view_model.QualifiedRatesViewModel
import com.marriott.mrt.v10.features.web.WebController
import com.marriott.mrt.v10.ui.common.navigation.navigateSafe
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class QualifiedRatesFragment : MarriottBaseViewModelComposableFragmentV2<QualifiedRatesViewModel>() {

    override val viewModel: QualifiedRatesViewModel by viewModels()

    @Inject
    lateinit var webController: WebController

    override fun getSignInDestinationId(): Int = R.id.myAccountSignedOutFragment

    @Composable
    override fun Content() {
        QualifiedRatesUI().BuildUI(
            state = viewModel.getCurrentComposeState(),
            processIntent = viewModel::processIntent
        )
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        viewModel.observeEvents(lifecycle) {
            handleEvents(it)
        }
    }

    private fun handleEvents(event: QualifiedRatesEvent) {
        when (event) {
            is QualifiedRatesEvent.NavigateBack -> navigateBack()
            is QualifiedRatesEvent.NavigateToWeb -> navigateToWeb(event.url)
        }
    }

    private fun navigateToWeb(url: String) {
        webController.openWeb(url, this) { destinationUrl ->
            val action = QualifiedRatesFragmentDirections.actionQualifiedRatesFragmentToWebViewFragment(
                destinationUrl
            )
            findNavController().navigateSafe(action)
        }
    }
}
