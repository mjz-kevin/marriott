package com.marriott.mrt.v10.features.common.message_dialog.view_model

import androidx.annotation.StringRes
import com.marriott.components.generic_adapter.GenericItem
import com.marriott.mrt.v10.features.common.message_dialog.generic_message_dialog.GenericMessageDialogState

/**
 * It is a state about the UI on MessageDialogFragment page
 */
data class MessageDialogState(
        @StringRes val titleRes: Int? = null,
        @StringRes val bodyRes: Int? = null,
        @StringRes val buttonRes: Int? = null,
        @StringRes val button2Res: Int? = null,
        val titleString: String? = null,
        val bodyString: String? = null,
        val isTitleCenterAligned: Boolean = false,
        // for compose page
        val detailListRes: List<Int> = emptyList(),
        // for RecycleView
        val detailsListItems: List<GenericItem> = emptyList()
) : GenericMessageDialogState
