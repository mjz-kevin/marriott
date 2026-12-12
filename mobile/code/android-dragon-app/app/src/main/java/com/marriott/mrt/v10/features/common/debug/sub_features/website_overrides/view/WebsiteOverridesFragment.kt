package com.marriott.mrt.v10.features.common.debug.sub_features.website_overrides.view

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.databinding.DataBindingUtil
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import com.marriott.components.generic_adapter.GenericDividerItemDecoration
import com.marriott.mrt.R
import com.marriott.mrt.core.extensions.DialogSelection
import com.marriott.mrt.core.extensions.customViewDialog
import com.marriott.mrt.core.vm.observeEvents
import com.marriott.mrt.databinding.FragmentWebsiteOverrides10Binding
import com.marriott.mrt.databinding.PlatformLayoutCreateWebviewOverride10Binding
import com.marriott.mrt.v10.core.android_components.view.DESTINATION_NO_SIGN_IN_REQUIRED
import com.marriott.mrt.v10.core.android_components.view.Inflater
import com.marriott.mrt.v10.core.android_components.view.MarriottBaseViewDataBindingFragment
import com.marriott.mrt.v10.core.deep_links.DeepLinkConstants.Param.DEBUG_CREATE_WEB_OVERRIDE_URL
import com.marriott.mrt.v10.features.common.debug.sub_features.website_overrides.view_model.WebsiteOverridesEvents
import com.marriott.mrt.v10.features.common.debug.sub_features.website_overrides.view_model.WebsiteOverridesViewModel
import dagger.hilt.android.AndroidEntryPoint

/**
 * Shows the developer the list of set up website overrides with options to edit them or create new
 * overrides.
 */
@AndroidEntryPoint
class WebsiteOverridesFragment : MarriottBaseViewDataBindingFragment<FragmentWebsiteOverrides10Binding, WebsiteOverridesViewModel>() {

    override val viewModel: WebsiteOverridesViewModel by viewModels()

    override fun getSignInDestinationId(): Int = DESTINATION_NO_SIGN_IN_REQUIRED

    override fun bindingInflater(): Inflater<FragmentWebsiteOverrides10Binding> = FragmentWebsiteOverrides10Binding::inflate

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        activity?.intent?.getStringExtra(DEBUG_CREATE_WEB_OVERRIDE_URL)?.let { deepLinkUrl ->
            viewModel.handleDeepLink(deepLinkUrl)
            activity?.intent = null
        }

        binding.websiteOverrideRecyclerView.addItemDecoration(
                GenericDividerItemDecoration(binding.root.context, R.drawable.divider_horizontal_thin_10)
        )

        viewModel.observeEvents(lifecycleScope) {
            when (it) {
                is WebsiteOverridesEvents.NavigateToCreateWebsiteOverride ->
                    navigateToCreateWebsiteOverride(it.originalUrl, it.overrideUrl)

                is WebsiteOverridesEvents.NavigateBack ->
                    navigateBack()
            }
        }
    }

    private fun navigateToCreateWebsiteOverride(originalUrl: String?, overrideUrl: String?) {
        val binding: PlatformLayoutCreateWebviewOverride10Binding = DataBindingUtil.inflate(
                LayoutInflater.from(context),
                R.layout.platform_layout_create_webview_override_10,
                view as ViewGroup,
                false
        )
        binding.originalUrlInputEditText.setText(originalUrl)
        binding.overrideUrlInputEditText.setText(overrideUrl)

        context?.customViewDialog(
                title = if (originalUrl.isNullOrEmpty()) "Create Website Override" else "Edit Website Override",
                view = binding.root,
                positive = "Apply",
                negative = if (originalUrl.isNullOrEmpty()) "Cancel" else "Delete",
                cancelable = true,
                dialogCallback = { dialogSelection ->
                    when (dialogSelection) {
                        DialogSelection.Positive ->
                            viewModel.createWebsiteOverride(
                                    originalUrl,
                                    binding.originalUrlInputEditText.text.toString(),
                                    binding.overrideUrlInputEditText.text.toString()
                            )

                        DialogSelection.Negative -> {
                            if (!originalUrl.isNullOrEmpty()) {
                                viewModel.deleteWebsiteOverride(originalUrl)
                            }
                        }

                        DialogSelection.Cancel -> {}
                    }
                }
        )
    }
}
