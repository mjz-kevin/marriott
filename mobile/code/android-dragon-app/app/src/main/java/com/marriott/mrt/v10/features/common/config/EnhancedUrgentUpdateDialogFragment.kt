package com.marriott.mrt.v10.features.common.config

import android.os.Bundle
import android.view.View
import androidx.core.os.bundleOf
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import com.marriott.mrt.core.vm.observeEvents
import com.marriott.mrt.databinding.FragmentEnhancedUrgentUpdateDialog10Binding
import com.marriott.mrt.v10.core.android_components.view.Inflater
import com.marriott.mrt.v10.core.android_components.view.MarriottBaseDataBindingDialogFragment
import com.marriott.mrt.v10.core.util.DeviceUtils.Intents
import dagger.hilt.android.AndroidEntryPoint

/**
 * Displays a dialog that blocks the UI and prompts the user to update the app. The dialog is built
 * so that all data (title, message, iconImageUrl, learnMoreUrl, downloadUrl) is optional and any
 * fields will be hidden if data isn't provided for them.
 *
 * https://marriott.invisionapp.com/console/N.App%E2%80%93Core-Master-ckqn0bo9zgese01y4n19jhbre/ckx6kdue6017k01xl14c2ed7y/play
 */
@AndroidEntryPoint
class EnhancedUrgentUpdateDialogFragment : MarriottBaseDataBindingDialogFragment<FragmentEnhancedUrgentUpdateDialog10Binding, EnhancedUrgentUpdateViewModel>() {

    override val viewModel: EnhancedUrgentUpdateViewModel by viewModels()

    override fun bindingInflater(): Inflater<FragmentEnhancedUrgentUpdateDialog10Binding> = FragmentEnhancedUrgentUpdateDialog10Binding::inflate

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        isCancelable = false
        viewModel.setDialogValues(
                arguments?.getString(ARG_TITLE),
                arguments?.getString(ARG_MESSAGE),
                arguments?.getString(ARG_ICON_IMAGE_URL),
                arguments?.getString(ARG_LEARN_MORE_URL),
                arguments?.getString(ARG_DOWNLOAD_URL)
        )
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        viewModel.observeEvents(lifecycleScope) {
            when (it) {
                is EnhancedUrgentUpdateEvents.NavigateToDownloadNow ->
                    startActivity(Intents.openLink(it.url))

                is EnhancedUrgentUpdateEvents.NavigateToLearnMore ->
                    startActivity(Intents.openLink(it.url))
            }
        }
    }

    companion object {
        val tag: String by lazy { EnhancedUrgentUpdateDialogFragment::class.java.simpleName }
        private const val ARG_TITLE = "arg_title"
        private const val ARG_MESSAGE = "arg_message"
        private const val ARG_ICON_IMAGE_URL = "arg_icon_image_url"
        private const val ARG_LEARN_MORE_URL = "arg_learn_more_url"
        private const val ARG_DOWNLOAD_URL = "arg_download_url"

        fun newInstance(
                title: String?,
                message: String?,
                iconImageUrl: String?,
                learnMoreUrl: String?,
                downloadUrl: String?
        ): EnhancedUrgentUpdateDialogFragment {
            val fragment = EnhancedUrgentUpdateDialogFragment()
            fragment.arguments = bundleOf(
                    ARG_TITLE to title,
                    ARG_MESSAGE to message,
                    ARG_ICON_IMAGE_URL to iconImageUrl,
                    ARG_LEARN_MORE_URL to learnMoreUrl,
                    ARG_DOWNLOAD_URL to downloadUrl
            )
            return fragment
        }
    }
}
