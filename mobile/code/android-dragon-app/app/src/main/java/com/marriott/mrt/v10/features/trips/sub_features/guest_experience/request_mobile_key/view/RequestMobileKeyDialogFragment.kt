package com.marriott.mrt.v10.features.trips.sub_features.guest_experience.request_mobile_key.view

import android.os.Bundle
import androidx.compose.runtime.Composable
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import com.marriott.mrt.core.vm.observeEvents
import com.marriott.mrt.v10.core.android_components.view.MarriottBaseComposeBottomSheetDialogFragment
import com.marriott.mrt.v10.features.trips.sub_features.guest_experience.request_mobile_key.view_model.RequestMobileKeyEvents
import com.marriott.mrt.v10.features.trips.sub_features.guest_experience.request_mobile_key.view_model.RequestMobileKeyViewModel
import com.marriott.mrt.v10.features.web.WebController
import com.marriott.mrt.v10.ui.common.navigation.navigateSafe
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class RequestMobileKeyDialogFragment :
    MarriottBaseComposeBottomSheetDialogFragment<RequestMobileKeyViewModel>() {
    //TODO: RENAME THIS TO RequestMobileKeyDialogFragment
    companion object {
        const val REQUEST_MOBILE_KEY_STATE: String = "requestMobileKeyState"
    }

    override val viewModel: RequestMobileKeyViewModel by viewModels()
    @Composable
    override fun Content() {
        StayDetailsRequestMobileKeyDialogView(viewModel)
    }

    @Inject
    lateinit var webController: WebController

    private val args: RequestMobileKeyDialogFragmentArgs by navArgs()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        viewModel.loadTrip(args.tripId)
    }

    override fun onViewCreated(view: android.view.View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        viewModel.observeEvents(lifecycleScope) {
            when (it) {
                is RequestMobileKeyEvents.NavigateBack -> navigateUp()
                is RequestMobileKeyEvents.RequestMobileKey -> requestMobileKeyClicked(it.termsAccepted)
                is RequestMobileKeyEvents.ViewTermsAndConditions -> showTermsAndConditions(it.url)
            }
        }
    }

    private fun requestMobileKeyClicked(termsAccepted: Boolean) {
        val navController = findNavController()
        navController.previousBackStackEntry?.savedStateHandle?.set(
                REQUEST_MOBILE_KEY_STATE,
                termsAccepted
        )
        navigateUp()
    }

    private fun showTermsAndConditions(url: String) {
        webController.openWeb(url, activity) {
            findNavController().navigateSafe(
                    RequestMobileKeyDialogFragmentDirections.actionStayDetailsRequestMobileKeyViewModelFragmentToWebView(
                            url
                    )
            )
        }
    }
}
