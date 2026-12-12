package com.marriott.mrt.v10.features.common.message_dialog.generic_message_dialog

import androidx.navigation.NavArgs
import com.marriott.mrt.core.vm.MarriottBaseViewModel
import com.marriott.mrt.v10.features.common.message_dialog.view_model.MessageDialogEvents

/**
 * Generic ViewModel about MessageDialog
 */
interface GenericMessageDialogViewModel<N : NavArgs, S : GenericMessageDialogState> {
    /**
     * build a state instance for this ViewModel
     */
    fun buildInitialState(): S

    /**
     * Pass in parameters NavArgs from outside
     * For example: MessageDialogFragmentArgs
     */
    fun initDialog(navArgs: N)

    /**
     * the click event about the button on the MessageDialog
     * @param buttonRes the resource id of the button text
     */
    fun onButtonPressed(buttonRes: Int)

}

abstract class BaseMessageDialogViewModel<N : NavArgs, S : GenericMessageDialogState> :
        GenericMessageDialogViewModel<N, S>, MarriottBaseViewModel<S, MessageDialogEvents>() {

    override fun onButtonPressed(buttonRes: Int) {
        sendEvent(MessageDialogEvents.DismissDialog(buttonResId = buttonRes))
    }

    fun onButtonPressed(positive: Boolean) = sendEvent(MessageDialogEvents.DismissDialog(positive))
}
