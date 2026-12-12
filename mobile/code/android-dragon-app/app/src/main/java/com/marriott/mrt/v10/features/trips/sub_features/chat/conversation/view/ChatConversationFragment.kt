package com.marriott.mrt.v10.features.trips.sub_features.chat.conversation.view

import android.os.Bundle
import android.view.View
import androidx.compose.runtime.Composable
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.marriott.mrt.R
import com.marriott.mrt.core.vm.observeEvents
import com.marriott.mrt.v10.core.android_components.view.MarriottBaseComposeFragment
import com.marriott.mrt.v10.features.trips.sub_features.chat.conversation.view_model.ChatConversationEvent
import com.marriott.mrt.v10.features.trips.sub_features.chat.conversation.view_model.ChatConversationViewModel
import com.marriott.mrt.v10.features.trips.sub_features.chat.conversation.view_model.observeChatPushes
import com.marriott.mrt.v10.ui.common.navigation.navigateSafe
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class ChatConversationFragment :
    MarriottBaseComposeFragment<ChatConversationViewModel>() {

    override val viewModel: ChatConversationViewModel by viewModels()

    override fun getSignInDestinationId(): Int = R.id.tripsSignedOutFragment

    init {
        //We will track the lifecycle and let the viewmodel know so some message checks will get paused when backgrounded.
        lifecycle.addObserver(object : LifecycleEventObserver {
            override fun onStateChanged(source: LifecycleOwner, event: Lifecycle.Event) {
                viewModel.fragmentIsResumed(lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED))
            }
        })
    }

    @Composable
    override fun Content() {
        ChatConversationView(viewModel)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        viewModel.observeEvents(lifecycleScope) {
            when (it) {
                ChatConversationEvent.BackPressed -> navigateBack()
                is ChatConversationEvent.NavigateToChat -> {
                    findNavController().navigateSafe(
                            ChatConversationFragmentDirections.actionConversationToMessage(it.confirmationNumber)
                    )
                }
            }
        }

        //receive pushes using View Lifecycle but pass events back to ViewModel
        viewModel.observeChatPushes(lifecycleScope, viewModel::chatPushReceived)
    }
}
