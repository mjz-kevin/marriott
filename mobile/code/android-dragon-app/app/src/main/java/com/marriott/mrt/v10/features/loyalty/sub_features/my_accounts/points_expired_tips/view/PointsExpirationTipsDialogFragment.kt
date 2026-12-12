package com.marriott.mrt.v10.features.loyalty.sub_features.my_accounts.points_expired_tips.view

import androidx.compose.runtime.Composable
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.navArgs
import com.marriott.mrt.v10.features.common.message_dialog.generic_message_dialog.GenericComposeMessageDialogFragment
import com.marriott.mrt.v10.features.loyalty.sub_features.my_accounts.points_expired_tips.view_model.PointsExpirationTipsDialogViewModel
import dagger.hilt.android.AndroidEntryPoint

/**
 * Bottom sheet fragment that displays a message and optional button.
 */
@AndroidEntryPoint
class PointsExpirationTipsDialogFragment : GenericComposeMessageDialogFragment<
        PointsExpirationTipsDialogFragmentArgs,
        PointsExpirationTipsDialogViewModel
        >() {

    override val args by navArgs<PointsExpirationTipsDialogFragmentArgs>()

    @Composable
    override fun Content() {
        PointsExpirationTipsDialogView(viewModel)
    }

    override val viewModel by viewModels<PointsExpirationTipsDialogViewModel>()
}
