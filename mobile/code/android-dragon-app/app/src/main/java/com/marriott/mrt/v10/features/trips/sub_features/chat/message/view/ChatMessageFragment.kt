package com.marriott.mrt.v10.features.trips.sub_features.chat.message.view

import android.os.Bundle
import android.view.View
import androidx.compose.runtime.Composable
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.navArgs
import com.marriott.mrt.core.vm.observeEvents
import com.marriott.mrt.v10.core.android_components.view.MarriottBaseComposeBottomSheetDialogFragment
import com.marriott.mrt.v10.features.trips.sub_features.chat.message.view_model.ChatMessageEvent
import com.marriott.mrt.v10.features.trips.sub_features.chat.message.view_model.ChatMessageViewModel
import com.marriott.mrt.v10.features.trips.sub_features.chat.message.view_model.observeChatPushes
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class ChatMessageFragment :
    MarriottBaseComposeBottomSheetDialogFragment<ChatMessageViewModel>() {
    @Composable
    override fun Content() {
        ChatMessageView(viewModel)
    }

    override val viewModel: ChatMessageViewModel by viewModels()
    private val args: ChatMessageFragmentArgs by navArgs()

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        args.confirmationCode?.let {
            //should never be null, if it is then its a UI resume after being killed and the VM would already have the id.
            viewModel.startChatSessionForTrip(it)
        }

        viewModel.observeEvents(lifecycleScope) {
            when (it) {
                ChatMessageEvent.BackPressed -> {
                    dismissKeyboard()
                    navigateUp()
                }
                is ChatMessageEvent.DisplayErrorMessage -> displayErrorMessage(
                        errorMessage = it.errorMessage,
                        navigateBack = true
                )

                is ChatMessageEvent.AnnounceNewMessage -> {} //currently not supported
            }
        }

        viewModel.observeChatPushes(lifecycleScope, viewModel::chatPushReceived)
    }
}
