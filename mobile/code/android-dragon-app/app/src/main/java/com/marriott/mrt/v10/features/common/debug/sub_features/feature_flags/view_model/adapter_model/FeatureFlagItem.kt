package com.marriott.mrt.v10.features.common.debug.sub_features.feature_flags.view_model.adapter_model

import androidx.annotation.DrawableRes
import androidx.databinding.ViewDataBinding
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.asFlow
import androidx.lifecycle.lifecycleScope
import com.marriott.components.generic_adapter.GenericItem
import com.marriott.components.generic_adapter.GenericItemActionCallback
import com.marriott.mrt.R
import com.marriott.mrt.databinding.PlatformItemFeatureFlag10Binding
import com.marriott.mrt.v10.core.persistence.models.feature_flag.FLAG_OFF
import com.marriott.mrt.v10.core.persistence.models.feature_flag.FLAG_ON
import com.marriott.mrt.v10.core.persistence.models.feature_flag.FeatureFlagModel
import com.marriott.mrt.v10.core.persistence.models.feature_flag.FlagRemoteSource
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.drop

/**
 * Represents a feature flag used by the app. This is used to display details about the flag such as
 * it's name, raw remote value, currently selected value, and the list of [FlagValueOption]s that
 * can be selected as the flag's value.
 */
data class FeatureFlagItem(
        val featureFlagName: String,
        val remoteSource: String,
        val remoteValue: String?,
        val remoteValueLabel: String?,
        val remoteValueClickEnabled: Boolean,
        @DrawableRes val remoteValueDrawable: Int?,
        val localValue: String?,
        val rulesValue: String?,
        val valueOptions: List<FlagValueOption>,
        val selectedValueIndex: Int,
        private val actions: FeatureFlagActions
) : GenericItem() {

    val valueOptionIndex = MutableLiveData<Int>().apply { value = selectedValueIndex }
    val valueOptionLabels: List<String> = valueOptions.map { it.label }

    override fun onItemCreated() {
        super.onItemCreated()
        lifecycleScope.launchWhenResumed {
            valueOptionIndex.asFlow()
                    .distinctUntilChanged()
                    .drop(1) // ignore initialization
                    .collect { selectedIndex ->
                        val selectedValueOption = valueOptions[selectedIndex]

                        if (selectedValueOption is FlagValueOption.LocalAB) {
                            // If the user selects the A/B option, revert the dropdown selection change
                            // until they complete the A/B value dialog prompt that will be shown
                            valueOptionIndex.value = selectedValueIndex
                        }

                        actions.onFeatureFlagSourceSelected(this@FeatureFlagItem, selectedValueOption)
                    }
        }
    }

    override fun getLayoutId(): Int = R.layout.platform_item_feature_flag_10

    override fun getItemActionCallback() = actions

    override fun bindVariables(binding: ViewDataBinding) {
        super.bindVariables(binding)
        (binding as? PlatformItemFeatureFlag10Binding)?.let { itemBinding ->
            val selectedValueOption: FlagValueOption = valueOptions[selectedValueIndex]
            if (selectedValueOption is FlagValueOption.LocalAB) {
                // A/B value selected - show gear icon to let user change the A/B value
                itemBinding.flagValueTextInputLayout.setEndIconDrawable(R.drawable.ic_settings_10)
                itemBinding.flagValueTextInputLayout.setEndIconOnClickListener {
                    actions.onFeatureFlagSourceSelected(this@FeatureFlagItem, selectedValueOption)
                }
            } else {
                itemBinding.flagValueTextInputLayout.setEndIconDrawable(R.drawable.ic_dropdown_arrow_10)
                itemBinding.flagValueTextInputLayout.setEndIconOnClickListener(null)
            }
        }
    }
}

interface FeatureFlagActions : GenericItemActionCallback {
    /**
     * Called when a [FlagValueOption] has been selected from the dropdown for a [FeatureFlagItem]
     */
    fun onFeatureFlagSourceSelected(item: FeatureFlagItem, selection: FlagValueOption)

    /**
     * Called when the user clicks the remote value. This happens when the value is determined by
     * JSON rule blocks and we want to show them all of the JSON rules.
     */
    fun onRemoteValueSelected(item: FeatureFlagItem)
}

/**
 * Defines the flag value options that can be made available to select from each [FeatureFlagItem]
 * dropdown field.
 *
 * @param label how the option will be shown in the dropdown
 * @param value the actual value that will be checked to determine if the flag is on/off
 * @param isSelected a flag indicating if this is the currently selected option for a given [FeatureFlagItem]
 */
sealed class FlagValueOption(open val label: String, open val value: String? = label, open val isSelected: Boolean) {

    data class Remote(override val label: String, override val value: String, override val isSelected: Boolean) :
            FlagValueOption(label, value, isSelected)

    data class LocalOn(override val isSelected: Boolean) :
            FlagValueOption(FLAG_ON.valueLabel(), value = FLAG_ON, isSelected = isSelected)

    data class LocalOff(override val isSelected: Boolean) :
            FlagValueOption(FLAG_OFF.valueLabel(), value = FLAG_OFF, isSelected = isSelected)

    data class LocalAB(override val value: String?, override val isSelected: Boolean) : FlagValueOption(
            value?.let { "A/B ($it)" } ?: "A/B",
            value,
            isSelected
    )
}

/**
 * Extension used to provide the list of [FlagValueOption] that should appear in the dropdown for
 * each [FeatureFlagItem] based on the data available in item's [FeatureFlagModel]
 */
fun FeatureFlagModel.getFlagValueOptions(rulesValue: String?): List<FlagValueOption> =
        mutableListOf<FlagValueOption>().apply {
            val isRemoteValueAvailable: Boolean = remoteSource != FlagRemoteSource.None &&
                    remoteSource != FlagRemoteSource.Dark
            val hasUserSelectedLocalValue: Boolean = !localValue.isNullOrEmpty()
            val activeLocalValue: String? =
                    if (hasUserSelectedLocalValue) {
                        // user has selected a local value - that's always the active value
                        localValue
                    } else if (!isRemoteValueAvailable) {
                        // remote source not available - flagValue is set to the flag's default value
                        flagValue
                    } else {
                        // no local value available
                        null
                    }
            val localABValue: String? =
                    if (activeLocalValue != FLAG_ON && activeLocalValue != FLAG_OFF) {
                        activeLocalValue
                    } else {
                        null
                    }

            // Add flag options
            if (isRemoteValueAvailable) {
                add(
                        FlagValueOption.Remote(
                                label = "Remote (${rulesValue?.let { it.valueLabel() + "*" } ?: flagValue.valueLabel()})",
                                value = flagValue.orEmpty(),
                                isSelected = !hasUserSelectedLocalValue
                        )
                )
            }
            add(
                    FlagValueOption.LocalOn(
                            isSelected = activeLocalValue == FLAG_ON
                    )
            )
            add(
                    FlagValueOption.LocalOff(
                            isSelected = activeLocalValue == FLAG_OFF
                    )
            )
            add(
                    FlagValueOption.LocalAB(
                            value = localABValue,
                            isSelected = !localABValue.isNullOrEmpty()
                    )
            )
        }

/**
 * Convert "true" and "false" Strings to more user/QA-friendly "On" and "Off" text to display in the
 * debug menu.
 */
private fun String?.valueLabel() = when {
    this == FLAG_ON -> "On"
    this == FLAG_OFF -> "Off"
    else -> this.orEmpty()
}
