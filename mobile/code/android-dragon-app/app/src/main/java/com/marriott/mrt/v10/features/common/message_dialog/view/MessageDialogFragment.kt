package com.marriott.mrt.v10.features.common.message_dialog.view

import androidx.compose.runtime.Composable
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.navArgs
import com.marriott.mrt.v10.features.common.message_dialog.generic_message_dialog.GenericComposeMessageDialogFragment
import com.marriott.mrt.v10.features.common.message_dialog.view_model.MessageDialogViewModel
import dagger.hilt.android.AndroidEntryPoint

/**
 * Bottom sheet fragment that displays a message and optional button.
 */
@AndroidEntryPoint
class MessageDialogFragment :
        GenericComposeMessageDialogFragment<
                MessageDialogFragmentArgs,
                MessageDialogViewModel
                >() {

    override val args: MessageDialogFragmentArgs by navArgs()

    override val viewModel: MessageDialogViewModel by viewModels()

    @Composable
    override fun Content() {
        MessageDialogView(viewModel)
    }
}
