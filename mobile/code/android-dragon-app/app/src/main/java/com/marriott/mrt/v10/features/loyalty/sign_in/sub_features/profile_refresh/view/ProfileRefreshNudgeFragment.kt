package com.marriott.mrt.v10.features.loyalty.sign_in.sub_features.profile_refresh.view

import android.content.DialogInterface
import android.os.Bundle
import android.view.View
import androidx.compose.runtime.Composable
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.NavOptions
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import androidx.navigation.navOptions
import com.marriott.mrt.R
import com.marriott.mrt.core.vm.observeEvents
import com.marriott.mrt.v10.core.android_components.view.MarriottBaseComposeBottomSheetDialogFragment
import com.marriott.mrt.v10.features.common.mfa.view.MFAFragmentArgs
import com.marriott.mrt.v10.features.loyalty.sign_in.sub_features.profile_refresh.view_model.ProfileRefreshNudgeEvent
import com.marriott.mrt.v10.features.loyalty.sign_in.sub_features.profile_refresh.view_model.ProfileRefreshNudgeViewModel
import com.marriott.mrt.v10.ui.common.navigation.navigateSafe
import com.marriott.mrt.v10.ui.common.navigation.navigateSafeNestedGraph
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class ProfileRefreshNudgeFragment :
    MarriottBaseComposeBottomSheetDialogFragment<ProfileRefreshNudgeViewModel>() {

    override val viewModel: ProfileRefreshNudgeViewModel by viewModels()
    private val args: ProfileRefreshNudgeFragmentArgs by navArgs()

    @Composable
    override fun Content() {
        ProfileRefreshNudgeView(viewModel = viewModel)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        viewModel.observeEvents(lifecycleScope) { event ->
            when (event) {
                ProfileRefreshNudgeEvent.CloseEvent -> navigateUp()
                ProfileRefreshNudgeEvent.NavigateToMFA -> navigateToMFAPage()
                ProfileRefreshNudgeEvent.NavigateToPersonalInformationEvent -> navigateToPersonalInformation()
                is ProfileRefreshNudgeEvent.NavigateToVerifyMobilePhoneEvent -> navigateToVerifyPhonePage(
                        event.phone
                )
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        viewModel.setData(args.isPhoneNumberAuthEnabled)
    }

    private fun navigateToMFAPage() {
        findNavController().navigateSafeNestedGraph(
                nestedGraphId = R.id.mfa_10,
                resId = R.id.mfaFragment,
                args = MFAFragmentArgs(
                        navigateTo = ProfileRefreshNudgeFragment::class.simpleName.orEmpty(),
                ).toBundle()
        )
    }

    private fun navigateToPersonalInformation() {
        findNavController().navigateSafe(
                ProfileRefreshNudgeFragmentDirections.actionProfileRefreshFragmentToEditPersonalInformationFragment(
                        shouldTriggerProfileRefresh = true
                )
        )
    }

    /**
     *  navigate to verify phone number page
     */
    private fun navigateToVerifyPhonePage(
            phone: String
    ) {
        val navOptions: NavOptions = navOptions {
            popUpTo(R.id.profileRefreshNudgeFragment) {
                inclusive = true
            }
        }
        findNavController().navigateSafe(
                ProfileRefreshNudgeFragmentDirections.actionProfileRefreshFragmentToJoinVerifyCodeDialogFragment(
                        phone = phone,
                        transactionId = "",
                        registerMobilePhone = true,
                        isProfileRefresh = true
                ),
                navOptions
        )
    }

    override fun onDismiss(dialog: DialogInterface) {
        viewModel.handleClosingNudge()
        super.onDismiss(dialog)
    }
}
