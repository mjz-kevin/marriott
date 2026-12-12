package com.marriott.mrt.v10.features.common.debug.sub_features.feature_flags.view

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.AutoCompleteTextView
import androidx.databinding.DataBindingUtil
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import com.marriott.components.generic_adapter.GenericDividerItemDecoration
import com.marriott.mrt.R
import com.marriott.mrt.core.extensions.DialogSelection
import com.marriott.mrt.core.extensions.customViewDialog
import com.marriott.mrt.core.extensions.simpleDialog
import com.marriott.mrt.core.vm.observeEvents
import com.marriott.mrt.databinding.LayoutFeatureFlagValuePicker10Binding
import com.marriott.mrt.databinding.PlatformFragmentFeatureFlags10Binding
import com.marriott.mrt.v10.core.android_components.view.DESTINATION_NO_SIGN_IN_REQUIRED
import com.marriott.mrt.v10.core.android_components.view.Inflater
import com.marriott.mrt.v10.core.android_components.view.MarriottBaseViewDataBindingFragment
import com.marriott.mrt.v10.core.persistence.models.feature_flag.FLAG_RECIPE_A
import com.marriott.mrt.v10.core.persistence.models.feature_flag.FLAG_RECIPE_B
import com.marriott.mrt.v10.core.persistence.models.feature_flag.FLAG_RECIPE_C
import com.marriott.mrt.v10.core.persistence.models.feature_flag.FLAG_RECIPE_D
import com.marriott.mrt.v10.features.common.debug.sub_features.feature_flags.view_model.FeatureFlagsEvents
import com.marriott.mrt.v10.features.common.debug.sub_features.feature_flags.view_model.FeatureFlagsViewModel
import com.marriott.mrt.v10.ui.common.auto_complete_text_view.setItems
import com.marriott.mrt.v10.ui.common.snackbar.MRTSnackbar
import dagger.hilt.android.AndroidEntryPoint

/**
 * Search, reading details about, and override feature flags. All
 * feature flags are defined as a FeatureFlagEntry and are persisted as a FeatureFlagModel.
 */
@AndroidEntryPoint
class FeatureFlagsFragment :
    MarriottBaseViewDataBindingFragment<PlatformFragmentFeatureFlags10Binding, FeatureFlagsViewModel>() {

    override val viewModel: FeatureFlagsViewModel by viewModels()

    override fun getSignInDestinationId(): Int = DESTINATION_NO_SIGN_IN_REQUIRED

    override fun bindingInflater(): Inflater<PlatformFragmentFeatureFlags10Binding> =
            PlatformFragmentFeatureFlags10Binding::inflate

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding.featureFlagRecyclerView.addItemDecoration(
                GenericDividerItemDecoration(
                        binding.root.context,
                        R.drawable.divider_horizontal_thin_10
                )
        )

        viewModel.observeEvents(lifecycleScope) {
            when (it) {
                is FeatureFlagsEvents.NavigateToFeatureFlagABValuePicker ->
                    navigateToFeatureFlagABValuePicker(it.flagName, it.abValue)

                is FeatureFlagsEvents.NavigateToViewRemoteValue ->
                    navigateToViewRemoteValue(it.flagName, it.remoteValue)

                is FeatureFlagsEvents.ShowMessage ->
                    MRTSnackbar.makeMessageWithUserDismiss(binding.root.rootView, it.message).show()

                is FeatureFlagsEvents.ShowError ->
                    MRTSnackbar.makeAlertWithUserDismiss(binding.root.rootView, it.message).show()
            }
        }
    }

    private fun navigateToFeatureFlagABValuePicker(flagName: String, abValue: String?) {
        val pickerBinding: LayoutFeatureFlagValuePicker10Binding = DataBindingUtil.inflate(
                LayoutInflater.from(context),
                R.layout.layout_feature_flag_value_picker_10,
                view as ViewGroup,
                false
        )
        pickerBinding.flagNameTextView.text = flagName

        pickerBinding.flagLocalValueAutoCompleteTextView.setItems(
                listOf(FLAG_RECIPE_A, FLAG_RECIPE_B, FLAG_RECIPE_C, FLAG_RECIPE_D)
        )
        pickerBinding.flagLocalValueAutoCompleteTextView.threshold = 0
        pickerBinding.flagLocalValueAutoCompleteTextView.onFocusChangeListener =
                View.OnFocusChangeListener { view, hasFocus ->
                    // show suggestions as soon as the field takes focus rather than waiting
                    // for text input
                    if (hasFocus) {
                        (view as? AutoCompleteTextView)?.showDropDown()
                    }
                }
        pickerBinding.flagLocalValueTextInputLayout.editText?.setText(abValue)

        context?.customViewDialog(
                title = "Set Flag A/B Value",
                view = pickerBinding.root,
                positive = "Apply",
                negative = "Cancel",
                cancelable = true,
                dialogCallback = { dialogSelection ->
                    (dialogSelection as? DialogSelection.Positive)?.let {
                        viewModel.updateFeatureFlagLocalValue(
                                flagName,
                                pickerBinding.flagLocalValueTextInputLayout.editText?.text?.toString()
                                        ?.trim()
                        )
                    }
                }
        )
    }

    private fun navigateToViewRemoteValue(flagName: String, remoteValue: String) {
        context?.simpleDialog(
                title = flagName,
                body = remoteValue,
                positive = "OK"
        )
    }
}
