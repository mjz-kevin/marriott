package com.marriott.mrt.v10.features.common.debug.sub_features.config_overrides.sub_features.overrides.view

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.databinding.DataBindingUtil
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import com.marriott.components.generic_adapter.GenericDividerItemDecoration
import com.marriott.mrt.R
import com.marriott.mrt.core.extensions.DialogSelection
import com.marriott.mrt.core.extensions.customViewDialog
import com.marriott.mrt.core.vm.observeEvents
import com.marriott.mrt.databinding.FragmentConfigOverrides10Binding
import com.marriott.mrt.databinding.LayoutEditConfigOverride10Binding
import com.marriott.mrt.v10.core.android_components.view.DESTINATION_NO_SIGN_IN_REQUIRED
import com.marriott.mrt.v10.core.android_components.view.Inflater
import com.marriott.mrt.v10.core.android_components.view.MarriottBaseViewDataBindingFragment
import com.marriott.mrt.v10.features.common.debug.sub_features.config_overrides.sub_features.overrides.view_model.ConfigOverridesEvents
import com.marriott.mrt.v10.features.common.debug.sub_features.config_overrides.sub_features.overrides.view_model.ConfigOverridesViewModel
import com.marriott.mrt.v10.features.common.debug.sub_features.config_overrides.sub_features.overrides.view_model.adapter_model.ConfigOverrideItem
import com.marriott.mrt.v10.ui.common.navigation.navigateSafe
import com.marriott.mrt.v10.ui.common.snackbar.MRTSnackbar
import dagger.hilt.android.AndroidEntryPoint

/**
 * Config Overrides screen that allows us to view predefined properties from ConfigModel and apply
 * overrides to those property values.
 */
@AndroidEntryPoint
class ConfigOverridesFragment : MarriottBaseViewDataBindingFragment<FragmentConfigOverrides10Binding, ConfigOverridesViewModel>() {

    override val viewModel: ConfigOverridesViewModel by viewModels()

    private val args: ConfigOverridesFragmentArgs by navArgs()

    override fun bindingInflater(): Inflater<FragmentConfigOverrides10Binding> =
            FragmentConfigOverrides10Binding::inflate

    override fun getSignInDestinationId(): Int = DESTINATION_NO_SIGN_IN_REQUIRED

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        viewModel.init(args.configKeyMapping)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.configOverridesRecyclerView.addItemDecoration(
                GenericDividerItemDecoration(binding.root.context, R.drawable.divider_horizontal_thin_10)
        )

        viewModel.observeEvents(lifecycleScope) {
            when (it) {
                is ConfigOverridesEvents.NavigateToConfigMap -> {
                    findNavController().navigateSafe(
                            resId = R.id.configOverridesFragment,
                            args = ConfigOverridesFragmentArgs(it.configKeyMapping).toBundle(),
                            launchSingleTop = false // we want to navigate to a new instance of this same Fragment
                    )
                }

                is ConfigOverridesEvents.NavigateToEditConfigOverride ->
                    navigateToEditConfigOverride(it.item)

                is ConfigOverridesEvents.ShowMessage ->
                    MRTSnackbar.makeMessageWithUserDismiss(binding.root, it.message).show()

                is ConfigOverridesEvents.ShowErrorMessage ->
                    MRTSnackbar.makeAlertWithUserDismiss(binding.root, it.message).show()

                is ConfigOverridesEvents.NavigateBack -> navigateBack()
            }
        }
    }

    private fun navigateToEditConfigOverride(item: ConfigOverrideItem) {
        val binding: LayoutEditConfigOverride10Binding = DataBindingUtil.inflate(
                LayoutInflater.from(context),
                R.layout.layout_edit_config_override_10,
                view as ViewGroup,
                false
        )
        binding.editConfigOverrideTextInputLayout.hint = item.configKey
        binding.editConfigOverrideEditText.setText(item.configValue)

        context?.customViewDialog(
                title = "Edit Config Override",
                view = binding.root,
                positive = "Apply",
                negative = "Cancel",
                cancelable = true,
                dialogCallback = { dialogSelection ->
                    (dialogSelection as? DialogSelection.Positive)?.let {
                        viewModel.applyOverride(item, binding.editConfigOverrideEditText.text?.toString())
                    }
                }
        )
    }
}
