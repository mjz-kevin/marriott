package com.marriott.mrt.v10.features.common.message_dialog.view_model

import com.marriott.mrt.v10.features.common.message_dialog.generic_message_dialog.BaseMessageDialogViewModel
import com.marriott.mrt.v10.features.common.message_dialog.view.MessageDialogFragmentArgs
import com.marriott.mrt.v10.ui.common.recycler_view.adapter_model.BulletTileItem
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

/**
 * A viewModel used in MessageDialogFragment
 */
@HiltViewModel
class MessageDialogViewModel @Inject constructor() :
        BaseMessageDialogViewModel<MessageDialogFragmentArgs, MessageDialogState>() {

    override fun buildInitialState() = MessageDialogState()

    override fun initDialog(navArgs: MessageDialogFragmentArgs) {
        updateState {
            copy(
                    titleRes = navArgs.titleRes,
                    bodyRes = navArgs.bodyRes,
                    titleString = navArgs.titleString,
                    bodyString = navArgs.bodyString,
                    detailListRes = navArgs.detailsResList?.toList() ?: emptyList(),
                    detailsListItems = navArgs.detailsResList?.map {
                        BulletTileItem(it)
                    } ?: emptyList(),
                    buttonRes = navArgs.buttonRes,
                    button2Res = navArgs.button2Res,
                    isTitleCenterAligned = navArgs.isTitleCenterAligned
            )
        }
    }
}
