package com.marriott.mrt.v10.core.repositories.debug

import android.annotation.SuppressLint
import android.content.SharedPreferences
import com.google.gson.GsonBuilder
import com.google.gson.reflect.TypeToken
import com.marriott.mrt.core.logging.TLogger
import com.marriott.mrt.v10.core.persistence.SharedPreferenceConstants.DebugPrefs
import com.marriott.mrt.v10.core.persistence.models.config.ConfigModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.lang.Exception
import javax.inject.Inject
import javax.inject.Named

/**
 * Builder that encapsulates the logic needed to create, persist, and access config overrides.
 */
class ConfigOverridesBuilder @Inject constructor(
        @Named(DebugPrefs.NAME) private val debugSharedPrefs: SharedPreferences
) {

    private val tag = ConfigOverridesBuilder::class.simpleName
    private val gson = GsonBuilder().serializeNulls().create()

    /**
     * Convert the provided [existingModel] into a Map where the map keys are the [ConfigModel]
     * property/variable names and the map values are the values of those properties. If there are
     * nested models/maps inside of [ConfigModel], [configKeyMapping] can be used to traverse the
     * map generated from [existingModel] to return the desired nested map.
     */
    suspend fun getConfigModelMap(
            existingModel: ConfigModel,
            configKeyMapping: String?
    ): MutableMap<String, Any?> = withContext(
            Dispatchers.IO
    ) {
        var modelMap = getModelMap(existingModel)
        configKeyMapping?.split(".")?.forEach { key ->
            (modelMap[key] as? MutableMap<String, Any?>)?.let { modelMap = it }
        }
        return@withContext modelMap
    }

    /**
     * Apply any existing overrides to the provided [ConfigModel] and then return the modified
     * [ConfigModel]. This can be called whenever the model is built to update it with previously
     * set overrides before the model is persisted again. Storing the overrides in shared prefs
     * separately from the model ensures that the overrides will persist even after an app
     * update/model DB migration.
     *
     * @return the updated [existingModel]/[ConfigModel] with any previously saved overrides applied
     */
    suspend fun applyExistingOverrides(existingModel: ConfigModel): ConfigModel? = withContext(Dispatchers.IO) {
        return@withContext updateOverride(
                existingModel,
                getSavedModelOverrides(existingModel::class.java.simpleName)
                        .mapValues { it.value.overrideValue }
        )
    }

    /**
     * Clear all overrides from the provided [ConfigModel].
     *
     * @return the updated [existingModel]/[ConfigModel] or null if there were no overrides to clear.
     */
    suspend fun clearOverrides(existingModel: ConfigModel): ConfigModel? = withContext(Dispatchers.IO) {
        val overrides = getSavedModelOverrides(existingModel::class.java.simpleName).mapValues { null }
        return@withContext if (overrides.isEmpty()) {
            null
        } else {
            updateOverride(existingModel, overrides)
        }
    }

    /**
     * Apply the provided new or modified overrides to the provided [ConfigModel] and then store
     * those overrides in Shared Preferences so they can be applied later if the model is built again.
     *
     * @param existingModel the [ConfigModel] to update with the provided [overrides].
     * @param overrides the Map of overrides to apply to the provided [ConfigModel]. The Key is the
     * key mapping to the element that the override should be applied to, and the value is the
     * override value to apply.
     * @return true if [ConfigModel] was updated
     */
    suspend fun updateOverride(existingModel: ConfigModel, overrides: Map<String, Any?>): ConfigModel? = withContext(
            Dispatchers.IO
    ) {
        val configModelMap = getModelMap(existingModel)
        val existingOverrides = getSavedModelOverrides(existingModel::class.java.simpleName).toMutableMap()

        overrides.forEach { override ->
            val keyMapping: List<String> = override.key.split(".")

            // traverse the key mapping to find the field we want to update
            var modelMap = configModelMap
            keyMapping.forEachIndexed { index, key ->
                if (index == keyMapping.size - 1) {
                    if (override.value == null) {
                        // remove override
                        existingOverrides.remove(override.key)?.let { existingOverride ->
                            modelMap[key] = existingOverride.originalValue
                        }
                    } else {
                        // update existing overrides to track this override
                        existingOverrides[override.key] = existingOverrides[override.key]
                                ?.copy(
                                        overrideValue = override.value
                                )
                                ?: ModelOverride(
                                        overrideValue = override.value,
                                        originalValue = modelMap[key]
                                )
                        // update model with override
                        modelMap[key] = override.value
                    }
                } else {
                    // not yet at the last key in the mapping - keep traversing down the map
                    (modelMap[key] as? MutableMap<String, Any?>)
                            ?.let { modelMap = it }
                            ?: run { TLogger.w(tag, "Unable to traverse model - value is not a Map") }
                }
            }
        }

        val updateConfigModel: ConfigModel? =
                try {
                    val model = gson.fromJson(gson.toJson(configModelMap), ConfigModel::class.java)
                    saveModelOverrides(existingModel::class.java.simpleName, existingOverrides)
                    model
                } catch (e: Exception) {
                    TLogger.e(tag, "Failed to update ConfigModel with overrides:\n$e", e)
                    null
                }

        return@withContext updateConfigModel
    }

    /**
     * Get any previously saved overrides out of shared preferences.
     */
    private fun getSavedModelOverrides(modelClassName: String): Map<String, ModelOverride> =
            debugSharedPrefs.getString(DebugPrefs.Keys.getModelOverrides(modelClassName), null)
                    ?.let { modelOverridesJson ->
                        gson.fromJson(modelOverridesJson, object : TypeToken<Map<String, ModelOverride>>() {}.type)
                    } ?: run { emptyMap() }

    /**
     * Save the provided [modelOverrides] in Shared Preferences so they can be accessed and reaplied
     * later if needed. These are persisted separately from the model in shared preferences for
     * several reasons. First, it ensures that any Model DB migration won't lose the overrides if
     * the app is updated. Second, this pattern allows us to set overrides on the model without
     * requiring changes to the actual model itself.
     */
    @SuppressLint("ApplySharedPref")
    private fun saveModelOverrides(modelClassName: String, modelOverrides: Map<String, ModelOverride>) {
        debugSharedPrefs.edit().putString(
                DebugPrefs.Keys.getModelOverrides(modelClassName),
                gson.toJson(modelOverrides)
        ).commit()
    }

    /**
     * Convert the provided [existingModel] into a Map where the map keys are the model's
     * property/variable names and the map values are the values of those properties.
     */
    private fun getModelMap(existingModel: ConfigModel): MutableMap<String, Any?> =
            gson.fromJson(
                    gson.toJson(existingModel),
                    object : TypeToken<MutableMap<String, Any?>>() {}.type
            )
}

/**
 * Representation of an override that's used to persist the override and its original value in
 * shared preferences. The original value is stored so that if desired, the override can be removed
 * and the original value can be restored in the model.
 */
data class ModelOverride(
        val overrideValue: Any?,
        val originalValue: Any?
)
