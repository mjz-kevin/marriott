package com.marriott.mrt.v10.features.trips.common.actiondialog.view

import android.os.Bundle
import androidx.activity.addCallback
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import com.marriott.mrt.core.vm.observeEvents
import com.marriott.mrt.databinding.TripsFragmentActionDialog10Binding
import com.marriott.mrt.v10.core.android_components.view.Inflater
import com.marriott.mrt.v10.core.android_components.view.MarriottBaseDataBindingBottomSheetDialogFragment
import com.marriott.mrt.v10.features.trips.common.actiondialog.ActionDialogResult
import com.marriott.mrt.v10.features.trips.common.actiondialog.view_model.ActionDialogEvents
import com.marriott.mrt.v10.features.trips.common.actiondialog.view_model.ActionDialogViewModel
import com.marriott.mrt.v10.ui.common.navigation.setNavigationResult
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class ActionDialogFragment :
    MarriottBaseDataBindingBottomSheetDialogFragment<TripsFragmentActionDialog10Binding, ActionDialogViewModel>() {
    private val args: ActionDialogFragmentArgs by navArgs()

    override val viewModel: ActionDialogViewModel by viewModels()

    companion object {
        const val ACTION_DIALOG_RESULT = "ACTION_DIALOG_RESULT"
    }

    override fun bindingInflater(): Inflater<TripsFragmentActionDialog10Binding> =
            TripsFragmentActionDialog10Binding::inflate

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        viewModel.initDialog(
                iconRes = args.iconRes,
                imageRes = args.imageRes,
                titleRes = args.titleRes,
                titleString = args.titleString,
                titleStyle = args.titleStyle,
                subtitleRes = args.subtitleRes,
                buttonRes = args.buttonRes,
                negativeButtonRes = args.negativeButtonRes,
                brandCode = args.brandCode
        )
    }

    override fun onViewCreated(view: android.view.View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        observeBackAndDismiss()
        viewModel.observeEvents(lifecycleScope) {
            when (it) {
                is ActionDialogEvents.NavigateBack -> dismissDialog(it.positiveButtonPressed)
            }
        }
    }

    /**
     * Dismiss dialog to the fragment that invoked this action dialog, passing back the
     * action of the user.
     *
     * @param positiveButtonPressed -
     * true = Positive button was pressed
     * false = Negative button was pressed
     * null = Dialog was dismissed without positive/negative button press
     */
    private fun dismissDialog(positiveButtonPressed: Boolean? = null) {
        findNavController().setNavigationResult(
                ACTION_DIALOG_RESULT,
                ActionDialogResult(
                        positivePressed = positiveButtonPressed,
                        titleRes = args.titleRes,
                        dialogId = args.dialogId
                )
        )
        navigateUp()
    }

    /**
     * Observe for back button click as well as back / down gestures.
     * This allows the navigation result to be set for views that need to perform additional
     * logic when user dismisses.
     */
    private fun observeBackAndDismiss() = (dialog as androidx.activity.ComponentDialog).apply {
        onBackPressedDispatcher.addCallback(viewLifecycleOwner) {
            dismissDialog()
        }

        setOnDismissListener {
            dismissDialog()
        }
    }

}
