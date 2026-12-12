package com.marriott.mrt.v10.features.common.message_dialog.generic_message_dialog

import android.os.Bundle
import android.view.View
import androidx.databinding.ViewDataBinding
import androidx.lifecycle.lifecycleScope
import androidx.navigation.NavArgs
import androidx.navigation.fragment.findNavController
import com.marriott.mrt.core.vm.observeEvents
import com.marriott.mrt.v10.core.android_components.view.MarriottBaseDataBindingBottomSheetDialogFragment
import com.marriott.mrt.v10.features.common.message_dialog.MessageDialogResult
import com.marriott.mrt.v10.features.common.message_dialog.view_model.MessageDialogEvents
import com.marriott.mrt.v10.ui.common.navigation.setNavigationResult

/**
 * Bottom sheet Generic fragment that displays a message and optional button or button list.
 */
abstract class GenericMessageDialogFragment<N : NavArgs, T : ViewDataBinding, U : BaseMessageDialogViewModel<N, *>> :
        MarriottBaseDataBindingBottomSheetDialogFragment<T, U>() {

    companion object {
        const val MESSAGE_DIALOG_RESULT = "MESSAGE_DIALOG_RESULT"
    }

    /**
     * navArgs - the subclass have to implement it.
     */
    abstract val args: N

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        viewModel.initDialog(args)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        viewModel.observeEvents(lifecycleScope) { event ->
            when (event) {
                is MessageDialogEvents.DismissDialog -> dismissDialog(event.positiveButtonPressed, event.buttonResId)
            }
        }
    }

    /**
     * Dismiss dialog to the fragment that invoked this message dialog
     *
     * @param buttonPressed -
     * true = General Button was pressed
     * false = Close button was pressed
     *
     * @param buttonResId the resource id of the button.
     */
    fun dismissDialog(buttonPressed: Boolean, buttonResId: Int) {
        findNavController().setNavigationResult(
                MESSAGE_DIALOG_RESULT,
                MessageDialogResult(
                        buttonRes = buttonResId,
                        buttonPressed = buttonPressed
                )
        )
        dismiss()
    }

}
