package com.marriott.mrt.v10.features.common.debug.sub_features.config_overrides.sub_features.overrides.view_model

import android.text.Spannable
import android.text.SpannableStringBuilder
import androidx.core.text.bold
import androidx.core.text.toSpannable
import androidx.lifecycle.viewModelScope
import com.marriott.mrt.core.vm.MarriottBaseViewModel
import com.marriott.mrt.v10.core.persistence.models.config.ConfigModel
import com.marriott.mrt.v10.core.repositories.config.ConfigRepository
import com.marriott.mrt.v10.core.repositories.debug.DebugRepository
import com.marriott.mrt.v10.features.common.debug.sub_features.config_overrides.sub_features.overrides.view_model.adapter_model.ConfigOverrideActions
import com.marriott.mrt.v10.features.common.debug.sub_features.config_overrides.sub_features.overrides.view_model.adapter_model.ConfigOverrideItem
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * Config Overrides ViewModel that allows us to view predefined properties from ConfigModel and apply
 * overrides to those property values.
 */
@HiltViewModel
class ConfigOverridesViewModel @Inject constructor(
        private val configRepository: ConfigRepository,
        private val debugRepository: DebugRepository
) : MarriottBaseViewModel<ConfigOverridesState, ConfigOverridesEvents>(), ConfigOverrideActions {

    /**
     * The list of config properties/keys to show in the override UI. They will appear on the screen
     * in the order defined here so we can group related items as needed. Nested properties/keys
     * should be defined using their full key mapping (ex. the minAppVersion property inside of
     * softUpdate would be added as softUpdate.minAppVersion).
     */
    private val configOverrideOptions = listOf(
            "softUpdate",
            "softUpdate.minAppVersion",
            "softUpdate.message",
            "lastShownSoftUpdateVersion",
            "urgentUpdate",
            "urgentUpdate.minAppVersion",
            "urgentUpdate.message",
            "enhancedUrgentUpdate",
            "enhancedUrgentUpdate.minAppVersion",
            "enhancedUrgentUpdate.title",
            "enhancedUrgentUpdate.message",
            "enhancedUrgentUpdate.iconUrl",
            "enhancedUrgentUpdate.learnMoreUrl",
            "enhancedUrgentUpdate.storeUrl"
    )

    private val maxDisplayValues = 3
    private val maxDisplayCharacters = 80
    private var configKeyMapping: String = ""
    private lateinit var existingConfigModel: ConfigModel

    private val searchTextFlow = MutableStateFlow<String?>(null)

    val onSearchTextChanged = fun(searchText: String?) {
        searchTextFlow.tryEmit(searchText)
    }

    /**
     * Initialize the Config Override UI based on the provided [configKeyMapping].
     * @param configKeyMapping the key mapping to the Map/Model last selected by the user. If the
     * user has just opened the screen and not selected anything, this will be empty. If the user
     * has selected a nested model/Map, this will be the key (or chain of keys) to that model. For
     * example if the user selected the "softUpdate" model/Map, [configKeyMapping] would be
     * "softUpdate".
     */
    fun init(configKeyMapping: String) {
        this.configKeyMapping = configKeyMapping

        updateState {
            copy(searchHint = if (configKeyMapping.isEmpty()) "Search Config" else "Search $configKeyMapping")
        }

        viewModelScope.launch {
            searchTextFlow.collectLatest { searchText ->
                configRepository.config().collect { configModel ->
                    existingConfigModel = configModel
                    val configMap = debugRepository.getConfigModelMap(configModel, configKeyMapping)

                    // build items from config model map
                    val configOverridesItems: List<ConfigOverrideItem> = configMap
                            .filterKeys {
                                // only show the elements allowed in configOverrideOptions
                                configOverrideOptions.contains(getKeyMapping(it))
                            }
                            .filter {
                                // filter based on any search text
                                if (searchText.isNullOrEmpty()) {
                                    true
                                } else {
                                    (
                                            it.key.contains(searchText, true) ||
                                                    it.value.toString().contains(searchText, true)
                                            )
                                }
                            }
                            .map {
                                // convert remaining Config properties to configOverrideItems for display
                                (it.value as? Map<String, Any?>)?.let { valueMap ->
                                    // nested models/Maps can be clicked to navigate into that model to edit it
                                    ConfigOverrideItem(
                                            configKey = it.key,
                                            configValue = getMapItemDisplayValue(valueMap),
                                            configValueRaw = it.value?.toString(),
                                            isEditable = false,
                                            actions = this@ConfigOverridesViewModel
                                    )
                                } ?: run {
                                    ConfigOverrideItem(
                                            configKey = it.key,
                                            configValue = it.value.toString().toSpannable(),
                                            configValueRaw = it.value?.toString(),
                                            isEditable = true,
                                            actions = this@ConfigOverridesViewModel
                                    )
                                }
                            }.let { configOverrides ->
                                // sort items to match the order defined by configOverrideOptions
                                val associatedResults = configOverrides.associateBy { getKeyMapping(it.configKey) }
                                configOverrideOptions.mapNotNull { associatedResults[it] }
                            }

                    updateState {
                        copy(configOverridesItems = configOverridesItems)
                    }
                }
            }
        }
    }

    override fun buildInitialState() = ConfigOverridesState()

    override fun onConfigOverrideSelected(item: ConfigOverrideItem) {
        if (item.isEditable) {
            sendEvent(ConfigOverridesEvents.NavigateToEditConfigOverride(item))
        } else {
            sendEvent(ConfigOverridesEvents.NavigateToConfigMap(getKeyMapping(item.configKey)))
        }
    }

    fun onNavigateBackSelected() {
        sendEvent(ConfigOverridesEvents.NavigateBack)
    }

    /**
     * Force an immediate network fetch of the ConfigModel. This can be useful if a change was just
     * made to config values in the backend that we want to see/test in the app without waiting
     * for the cache to expire.
     */
    fun onRefreshConfigModelSelected() {
        viewModelScope.launch {
            if (configRepository.forceRefreshConfig() != null) {
                sendEvent(ConfigOverridesEvents.ShowMessage("Successfully refreshed Config data."))
            }
        }
    }

    /**
     * Apply the provided [overrideValue] to the property represented by [item].
     */
    fun applyOverride(item: ConfigOverrideItem, overrideValue: String?) {
        if (item.configValueRaw != overrideValue) {
            viewModelScope.launch {
                if (debugRepository.updateConfigOverrides(
                                existingConfigModel,
                                mapOf(getKeyMapping(item.configKey) to overrideValue)
                        )
                ) {
                    sendEvent(ConfigOverridesEvents.ShowMessage("Successfully applied overrides."))
                } else {
                    sendEvent(ConfigOverridesEvents.ShowErrorMessage("Failed to apply overrides."))
                }
            }
        }
    }

    /**
     * Clear any and all overrides.
     */
    fun clearOverrides() {
        viewModelScope.launch {
            if (debugRepository.clearConfigOverrides(existingConfigModel)) {
                sendEvent(
                        ConfigOverridesEvents.ShowMessage(
                                "Overrides successfully cleared."
                        )
                )
            } else {
                sendEvent(
                        ConfigOverridesEvents.ShowErrorMessage(
                                "No overrides cleared. There may not be any overrides to clear."
                        )
                )
            }
        }
    }

    /**
     * Format nested models/map values to display nicely. This will show the individual keys and
     * their values while limiting the maximum number of entries and characters that are shown to
     * keep the UI readable.
     */
    private fun getMapItemDisplayValue(valueMap: Map<String, Any?>): Spannable {
        val spannableBuilder = SpannableStringBuilder()
        valueMap.entries.take(maxDisplayValues).forEach { entry ->
            if (spannableBuilder.isNotEmpty()) {
                spannableBuilder.append("\n")
            }
            spannableBuilder
                    .bold { append("• ${entry.key}\n") }
                    .apply {
                        append(entry.value.toString().take(maxDisplayCharacters))
                        if (entry.value.toString().length >= maxDisplayCharacters) {
                            append("...")
                        }
                    }
        }
        if (valueMap.entries.size > maxDisplayValues) {
            spannableBuilder.bold { append("...") }
        }
        return spannableBuilder.toSpannable()
    }

    /**
     * Get the full key mapping for the given key based on the screen we're on. For example, if
     * in the "softUpdate" Map and trying to edit the "minAppVersion" value in that map, the full
     * key would be "softUpdate.minAppVersion".
     */
    private fun getKeyMapping(key: String): String =
            if (configKeyMapping.isEmpty()) key else "$configKeyMapping.$key"
}
