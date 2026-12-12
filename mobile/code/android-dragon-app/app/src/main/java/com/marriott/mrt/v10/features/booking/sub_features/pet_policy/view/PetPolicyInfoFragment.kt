package com.marriott.mrt.v10.features.booking.sub_features.pet_policy.view

import android.os.Bundle
import android.view.View
import androidx.compose.runtime.Composable
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import com.marriott.mrt.R
import com.marriott.mrt.core.vm.observeEvents
import com.marriott.mrt.v10.core.android_components.view.MarriottBaseComposeBottomSheetDialogFragment
import com.marriott.mrt.v10.features.booking.sub_features.pet_policy.view_model.PetPolicyInfoEvents
import com.marriott.mrt.v10.features.booking.sub_features.pet_policy.view_model.PetPolicyInfoViewModel
import com.marriott.mrt.v10.features.web.WebController
import com.marriott.mrt.v10.ui.common.navigation.navigateSafe
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class PetPolicyInfoFragment :
    MarriottBaseComposeBottomSheetDialogFragment<PetPolicyInfoViewModel>() {

    override val viewModel: PetPolicyInfoViewModel by viewModels()

    @Inject
    lateinit var webController: WebController

    private val args: PetPolicyInfoFragmentArgs by navArgs()

    @Composable
    override fun Content() {
        PetPolicyInfoView(viewModel = viewModel)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        viewModel.initializedPetInfo(args.propertyId)

        viewModel.observeEvents(lifecycleScope) {
            when (it) {
                PetPolicyInfoEvents.NavigateBackEvent -> navigateUp()
                PetPolicyInfoEvents.DisplayErrorMessage -> displayErrorMessage(
                        errorMessageResId = R.string.API_ERROR_API_IS_DOWN_MESSAGE,
                        navigateBack = true
                )

                is PetPolicyInfoEvents.NavigateToWebView -> startWebView(it.url)
            }
        }
    }

    private fun startWebView(url: String) {
        webController.openWeb(url, activity) {
            findNavController().navigateSafe(
                    PetPolicyInfoFragmentDirections.actionPetPolicyInfoFragmentToWebFragment(url)
            )
        }
    }
}
