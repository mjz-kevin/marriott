package com.marriott.mrt.v10.features.common.message_dialog.view_model

import com.marriott.mrt.v10.features.common.message_dialog.generic_message_dialog.BaseMessageDialogViewModel
import com.marriott.mrt.v10.features.common.message_dialog.view.MessageDialogWithButtonFragmentArgs
import com.marriott.mrt.v10.ui.common.recycler_view.adapter_model.BulletTileItem
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

/**
 *  A viewModel used in MessageDialogWithButtonFragment
 */
@HiltViewModel
class MessageDialogWithButtonViewModel @Inject constructor() :
        BaseMessageDialogViewModel<MessageDialogWithButtonFragmentArgs, MessageDialogState>() {

    override fun buildInitialState() = MessageDialogState()

    override fun initDialog(navArgs: MessageDialogWithButtonFragmentArgs) {
        updateState {
            copy(
                    titleRes = navArgs.titleRes,
                    bodyRes = navArgs.bodyRes,
                    detailsListItems = navArgs.detailsResList?.map {
                        BulletTileItem(it)
                    } ?: emptyList(),
                    buttonRes = navArgs.buttonRes,
            )
        }
    }
}
