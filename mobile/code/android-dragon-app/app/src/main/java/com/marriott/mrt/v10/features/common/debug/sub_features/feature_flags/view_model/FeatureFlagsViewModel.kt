package com.marriott.mrt.v10.features.common.debug.sub_features.feature_flags.view_model

import androidx.lifecycle.viewModelScope
import com.google.gson.GsonBuilder
import com.google.gson.JsonParser
import com.marriott.mrt.R
import com.marriott.mrt.core.vm.MarriottBaseViewModel
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter
import com.marriott.mrt.v10.core.persistence.models.feature_flag.FeatureFlagEntry
import com.marriott.mrt.v10.core.persistence.models.feature_flag.FeatureFlagModel
import com.marriott.mrt.v10.core.repositories.feature_flag.FeatureFlagRepository
import com.marriott.mrt.v10.core.util.KeyFlagUtils
import com.marriott.mrt.v10.features.common.debug.sub_features.feature_flags.view_model.adapter_model.FeatureFlagActions
import com.marriott.mrt.v10.features.common.debug.sub_features.feature_flags.view_model.adapter_model.FeatureFlagItem
import com.marriott.mrt.v10.features.common.debug.sub_features.feature_flags.view_model.adapter_model.FlagValueOption
import com.marriott.mrt.v10.features.common.debug.sub_features.feature_flags.view_model.adapter_model.getFlagValueOptions
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.launch
import javax.inject.Inject

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class FeatureFlagsViewModel @Inject constructor(
        private val featureFlagRepository: FeatureFlagRepository,
        private val keyFlagUtils: KeyFlagUtils
) : MarriottBaseViewModel<FeatureFlagsState, FeatureFlagsEvents>(), FeatureFlagActions {

    private val searchTextFlow = MutableStateFlow<String?>(null)

    val onSearchTextChanged = fun(searchText: String?) {
        searchTextFlow.tryEmit(searchText)
    }

    init {
        // load feature flags, filtering them by flag name based on any search text
        viewModelScope.launch {
            searchTextFlow.flatMapLatest { searchText ->
                featureFlagRepository.featureFlags(
                        FeatureFlagEntry.entries
                                .filter { !it.hideFlag }
                                .filter {
                                    if (searchText.isNullOrEmpty()) {
                                        true
                                    } else {
                                        it.flagName.contains(searchText, true)
                                    }
                                }
                )
            }.collect { featureFlagModels ->
                updateState {
                    copy(
                            featureFlagItems = featureFlagModels
                                    .sortedBy { it.flagName }
                                    .map { featureFlagModel ->
                                        val rulesValue = keyFlagUtils.getValueWithRules(
                                                featureFlagModel.flagValue
                                        )
                                        val flagValueOptions =
                                                featureFlagModel.getFlagValueOptions(rulesValue)
                                        FeatureFlagItem(
                                                featureFlagName = featureFlagModel.flagName,
                                                remoteSource = featureFlagModel.remoteSource.name,
                                                remoteValue = featureFlagModel.flagValue,
                                                remoteValueLabel = if (rulesValue.isNullOrEmpty()) {
                                                    featureFlagModel.flagValue
                                                } else {
                                                    "Rules ($rulesValue)"
                                                },
                                                remoteValueClickEnabled = !rulesValue.isNullOrEmpty(),
                                                remoteValueDrawable = if (rulesValue.isNullOrEmpty()) {
                                                    null
                                                } else {
                                                    R.drawable.ic_arrow_right_10
                                                },
                                                localValue = featureFlagModel.localValue,
                                                rulesValue = rulesValue,
                                                valueOptions = flagValueOptions,
                                                selectedValueIndex = flagValueOptions.indexOfFirst { it.isSelected },
                                                actions = this@FeatureFlagsViewModel
                                        )
                                    }
                    )
                }
            }
        }
    }

    override fun buildInitialState(): FeatureFlagsState = FeatureFlagsState()

    /**
     * Call this to update the [FeatureFlagModel] when a [FlagValueOption] has been selected from
     * the dropdown for a [FeatureFlagItem] or when a local A/B value has been set.
     */
    override fun onFeatureFlagSourceSelected(item: FeatureFlagItem, selection: FlagValueOption) {
        when (selection) {
            is FlagValueOption.LocalAB -> {
                sendEvent(
                        FeatureFlagsEvents.NavigateToFeatureFlagABValuePicker(
                                item.featureFlagName,
                                selection.value
                        )
                )
            }

            else -> {
                updateFeatureFlagLocalValue(
                        flagName = item.featureFlagName,
                        localValue = when (selection) {
                            is FlagValueOption.Remote -> null
                            else -> selection.value
                        }
                )
            }
        }
    }

    override fun onRemoteValueSelected(item: FeatureFlagItem) {
        item.remoteValue?.let { remoteValue ->
            val prettyRemoteValue = try {
                GsonBuilder().setPrettyPrinting().create()
                        .toJson(JsonParser.parseString(remoteValue))
            } catch (e: Exception) {
                CrashReporter.logWarning("Exception parsing flag value", e.message)
                remoteValue
            }
            sendEvent(
                    FeatureFlagsEvents.NavigateToViewRemoteValue(
                            item.featureFlagName,
                            prettyRemoteValue
                    )
            )
        }
    }

    /**
     * Update the [FeatureFlagModel] with the given [flagName] to have the specified [localValue].
     */
    fun updateFeatureFlagLocalValue(flagName: String, localValue: String?) {
        viewModelScope.launch {
            featureFlagRepository.insertOrUpdateFeatureFlag(
                    flagName = flagName,
                    localValue = localValue
            )
        }
    }

    /**
     * Force a refresh of all feature flag data
     */
    fun onRefreshFlagsSelected() {
        viewModelScope.launch {
            val loadingState = featureFlagRepository.forceRefreshAllFeatureFlags()
            if (loadingState.isSuccess) {
                sendEvent(FeatureFlagsEvents.ShowMessage("Successfully refreshed Flag data."))
            } else {
                sendEvent(
                        FeatureFlagsEvents.ShowError(
                                loadingState.getApiError()?.message ?: "Failed to refresh Flag data."
                        )
                )
            }
        }
    }
}
