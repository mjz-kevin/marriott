package com.marriott.mrt.v10.features.common.message_dialog.view_model

/**
 * View Model events for Message Dialog.
 */
sealed class MessageDialogEvents {
    data class DismissDialog(
        val positiveButtonPressed: Boolean = true,
        val buttonResId: Int = 0
    ) : MessageDialogEvents()
}
