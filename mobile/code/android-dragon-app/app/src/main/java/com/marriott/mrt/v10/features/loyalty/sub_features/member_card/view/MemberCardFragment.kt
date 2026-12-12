package com.marriott.mrt.v10.features.loyalty.sub_features.member_card.view

import android.app.Dialog
import android.os.Bundle
import android.view.View
import android.view.WindowManager
import androidx.compose.runtime.Composable
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.marriott.mrt.v10.core.android_components.view.MarriottBaseComposeDialogFragmentV2
import com.marriott.mrt.v10.features.loyalty.sub_features.member_card.model.MemberCardEvents
import com.marriott.mrt.v10.features.loyalty.sub_features.member_card.view_model.MemberCardViewModel
import com.marriott.mrt.v10.features.web.WebController
import com.marriott.mrt.v10.ui.common.navigation.navigateSafe
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

/*
*  Fragment which contains the UI for Member Card Screen
* Invision Link: https://marriott.invisionapp.com/console/NApp-Redesign---Loyalty-ckqn0bnyt7gzh01v2q5lyyey3/ckqn0n86i7z5801v21tj60dx2/inspect
* Confluence page: https://confluence.marriott.com/pages/viewpage.action?pageId=190219266
*/

@AndroidEntryPoint
class MemberCardFragment : MarriottBaseComposeDialogFragmentV2<MemberCardViewModel>() {

    private var windowBrightnessCopy: Float = -1F

    @Inject
    lateinit var webController: WebController

    override val viewModel: MemberCardViewModel by viewModels()

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        viewModel.observeEvents(viewLifecycleOwner) { event ->
            when (event) {
                MemberCardEvents.NavigateBack -> navigateUp()
                is MemberCardEvents.NavigateToProgramBenefits -> navigateToBenefits(event.levelCode)
                MemberCardEvents.DisplayTooltipBottomSheet -> displayTooltipBottomSheet()
                is MemberCardEvents.NavigateToWeb -> navigateToWeb(event.url)
            }
        }
    }

    @Composable
    override fun Content() {
        MemberCardUi.BuildUI(
            state = viewModel.getCurrentComposeState(),
            processIntent = viewModel::processIntent,
        )
    }

    override fun onResume() {
        super.onResume()
        //set window brightness to 100%
        setScreenBrightness(1F)
    }

    override fun onPause() {
        super.onPause()
        //reset window brightness to previous state
        setScreenBrightness(windowBrightnessCopy)
    }

    /**
     * This method used to Set Window brightness. Don't forgot to reset window brightness
     * back to previous state. Call setScreenBrightness(windowBrightnessCopy) fun in onDestroyView of your fragment.
     */
    private fun setScreenBrightness(brightness: Float) {
        activity?.let { activity ->
            val windowAttributesCopy = activity.window.attributes
            windowBrightnessCopy = windowAttributesCopy.screenBrightness
            windowAttributesCopy.screenBrightness = brightness
            activity.window.attributes = windowAttributesCopy
            activity.window.addFlags(WindowManager.LayoutParams.FLAGS_CHANGED)
        }
    }

    private fun navigateToBenefits(levelCode: String?) {
        findNavController().navigateSafe(
            directions = MemberCardFragmentDirections.actionMemberCardFragmentToBenefitsFragment(
                benefitsLevel = levelCode.orEmpty(),
            ),
        )
    }

    private fun navigateToWeb(url: String) {
        webController.openWeb(urlStr = url, fragment = this) { url ->
            findNavController().navigateSafe(
                directions = MemberCardFragmentDirections.actionMemberCardFragmentToWebViewFragment(url),
            )
        }
    }

    private fun displayTooltipBottomSheet() {
        findNavController().navigateSafe(
            directions = MemberCardFragmentDirections.actionMemberCardFragmentToHotelOwnerTooltipFragment(),
        )
    }

    override fun onCreateDialog(bundle: Bundle?): Dialog {
        val dialog = super.onCreateDialog(bundle)

        dialog.window?.let { window ->
            window.setDimAmount(0f)
            window.clearFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND)
        }

        return dialog
    }
}
