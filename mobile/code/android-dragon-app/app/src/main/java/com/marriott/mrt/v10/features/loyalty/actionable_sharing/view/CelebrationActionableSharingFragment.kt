package com.marriott.mrt.v10.features.loyalty.actionable_sharing.view

import android.graphics.Bitmap
import android.net.Uri
import android.os.Bundle
import android.view.View
import androidx.compose.runtime.Composable
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.navArgs
import com.marriott.mrt.core.extensions.shareImageIntent
import com.marriott.mrt.core.vm.observeEvents
import com.marriott.mrt.v10.core.actionable_share.ActionableShareReceiver
import com.marriott.mrt.v10.core.analytics.MarriottAnalyticsConstants
import com.marriott.mrt.v10.core.android_components.view.MarriottBaseComposeBottomSheetDialogFragment
import com.marriott.mrt.v10.features.loyalty.actionable_sharing.view_model.CelebrationActionableSharingEvents
import com.marriott.mrt.v10.features.loyalty.actionable_sharing.view_model.CelebrationActionableSharingViewModel
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class CelebrationActionableSharingFragment :
        MarriottBaseComposeBottomSheetDialogFragment<CelebrationActionableSharingViewModel>() {

    private val args by navArgs<CelebrationActionableSharingFragmentArgs>()

    override val viewModel: CelebrationActionableSharingViewModel by viewModels()

    @Composable
    override fun Content() {
        CelebrationActionableSharingView(viewModel = viewModel)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        viewModel.observeEvents(lifecycleScope) {
            when (it) {
                CelebrationActionableSharingEvents.NavigateCloseEvent -> dismiss()
                is CelebrationActionableSharingEvents.ShareEvent -> {
                    startShareImage(it.pageName, it.description, it.bitmap)
                }
            }
        }

        viewModel.setCelebrationTypeAndUpdateUI(args.celebrationType)
    }

    private fun startShareImage(pageName: String, description: String, bitmap: Bitmap) {
        val path = viewModel.getBitmapUri(bitmap)
        val screenshotUri = Uri.parse(path.toString())
        requireDialog().context.shareImageIntent(
                intentType = viewModel.viewState.value?.intentType,
                screenshotUri = screenshotUri,
                subject = viewModel.viewState.value?.subject,
                text = viewModel.viewState.value?.text,
                chooserTitle = viewModel.viewState.value?.chooserTitle,
                pageName = pageName,
                description = description,
                location = MarriottAnalyticsConstants.Common.Value.LOC_FOOTER,
                broadcastReceiver = ActionableShareReceiver()
        )
    }
}