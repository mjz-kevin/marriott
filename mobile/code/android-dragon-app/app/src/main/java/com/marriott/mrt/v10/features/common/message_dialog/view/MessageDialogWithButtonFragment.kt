package com.marriott.mrt.v10.features.common.message_dialog.view

import android.os.Bundle
import android.view.View
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.navArgs
import com.marriott.mrt.core.vm.observeEvents
import com.marriott.mrt.databinding.TripsFragmentMessageDialogWithButton10Binding
import com.marriott.mrt.v10.core.android_components.view.Inflater
import com.marriott.mrt.v10.features.common.message_dialog.generic_message_dialog.GenericMessageDialogFragment
import com.marriott.mrt.v10.features.common.message_dialog.view_model.MessageDialogEvents
import com.marriott.mrt.v10.features.common.message_dialog.view_model.MessageDialogWithButtonViewModel
import dagger.hilt.android.AndroidEntryPoint

/**
 * Bottom sheet fragment that displays a message and cta button.
 */
@AndroidEntryPoint
class MessageDialogWithButtonFragment :
        GenericMessageDialogFragment<
                MessageDialogWithButtonFragmentArgs,
                TripsFragmentMessageDialogWithButton10Binding,
                MessageDialogWithButtonViewModel
                >() {

    override val args: MessageDialogWithButtonFragmentArgs by navArgs()

    override val viewModel: MessageDialogWithButtonViewModel by viewModels()

    override fun bindingInflater(): Inflater<TripsFragmentMessageDialogWithButton10Binding> =
            TripsFragmentMessageDialogWithButton10Binding::inflate

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        viewModel.observeEvents(lifecycleScope) { event ->
            when (event) {
                is MessageDialogEvents.DismissDialog -> dismissDialog(event.positiveButtonPressed, args.buttonRes)
            }
        }
    }
}
