package com.marriott.mrt.v10.features.booking.sub_features.member_prompt.view

import android.os.Bundle
import android.view.View
import androidx.compose.runtime.Composable
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import com.marriott.mrt.core.vm.observeEvents
import com.marriott.mrt.v10.core.android_components.view.MarriottBaseComposeBottomSheetDialogFragment
import com.marriott.mrt.v10.core.persistence.models.join.PrefillJoinUserInfo
import com.marriott.mrt.v10.features.booking.sub_features.member_prompt.view_model.MemberPromptEvents
import com.marriott.mrt.v10.features.booking.sub_features.member_prompt.view_model.MemberPromptViewModel
import com.marriott.mrt.v10.features.booking.sub_features.member_prompt.view_model.QRV_MEMBER_PROMPT_PAGE_NAME
import com.marriott.mrt.v10.ui.common.navigation.navigateSafe
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MemberPromptFragment :
    MarriottBaseComposeBottomSheetDialogFragment<MemberPromptViewModel>() {

    override val viewModel: MemberPromptViewModel by viewModels()
    override val pageName = QRV_MEMBER_PROMPT_PAGE_NAME

    private val args by navArgs<MemberPromptFragmentArgs>()

    @Composable
    override fun Content() {
        MemberPromptView(viewModel = viewModel)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        viewModel.observeEvents(lifecycleScope) { event ->
            when (event) {
                MemberPromptEvents.NavigateBack -> navigateUp()
                MemberPromptEvents.NavigateToJoinMarriott -> navigateToJoinMarriott(
                        args.prefillJoinUserInfo
                )

                MemberPromptEvents.NavigateToSignIn -> navigateToSignIn()
            }
        }
    }

    private fun navigateToJoinMarriott(prefillJoinUserInfo: PrefillJoinUserInfo?) {
        findNavController().navigateSafe(
                MemberPromptFragmentDirections.memberPromptToJoin(prefillJoinUserInfo)
        )
    }

    private fun navigateToSignIn() {
        findNavController().navigateSafe(MemberPromptFragmentDirections.memberPromptToSignIn())
    }
}
