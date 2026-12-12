package com.marriott.mrt.v10.features.common.debug

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.marriott.mrt.BuildConfig
import com.marriott.mrt.core.extensions.getOrDefault
import com.marriott.mrt.core.extensions.orNull
import com.marriott.mrt.core.extensions.toBooleanIgnoreCase
import com.marriott.mrt.core.extensions.toBooleanStrictOrNullIgnoreCase
import com.marriott.mrt.core.logging.TLogger
import com.marriott.mrt.v10.core.config.EndpointConstants
import com.marriott.mrt.v10.core.persistence.models.feature_flag.FeatureFlagEntry
import com.marriott.mrt.v10.core.repositories.debug.DebugRepository
import com.marriott.mrt.v10.core.repositories.feature_flag.FeatureFlagRepository
import com.marriott.mrt.v10.features.common.debug.InvisibleDebugActivity.Companion.Segment.DebugEnable.VALUE
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject

/**
 * This activity is designed to support our internal application testing. This activity comes into
 * play when, in some cases, we may be required to set the feature flags or set some other debug
 * options prior to the launch of the Bonvoy application. Currently, this activity offers the
 * following very limited options but can be enhanced and add more features based upon our needs:
 *  1. Enable/disable Debug Menu.
 *  2. Set the feature flags
 *  3. Set and clear Config value overrides
 *  4. Target a different UXL Environment
 *
 * The way this activity works is it accepts the command in the form of a deep link and executes
 * the functionality based on the deep link segment, query parameters, and fragments.
 *
 * Here is some more detail how to use this activity:
 *
 *  [<br><b>1. Set Debug Menu:</b><br><br>]
 *
 *  To activate/deactivate the debug menu we need to fire following deeplink:
 *
 *          marriott://mobile-debug-<BUILD-TYPE/enable?value=TRUE|FALSE#launchdebug
 *
 *  In this deeplink , the value parameter is optional. If 'value' is not available then the
 *  activity enables the debug menu by default. "launchdebug" is a fragment which is also optional.
 *  If present,it instructs the activity to open the debug menu.
 *
 *  [<br><b>2. Set the feature flags:</b><br><br>]
 *  To set the feature flag, we need to fire following deeplink:
 *
 *       marriott://mobile-debug-<BUILD-TYPE>/ff?<FLAG1>=<VALUE1>&<FLAG2>=<VALUE2>&...#launchapp
 *
 *  We can set more than one feature flags in one single call of this deeplink. the fragment "launchapp"
 *  is optional. It instructs the activity to launch the application after feature flags are set.
 *  If the feature flags are not set by  any reason, then, "launchapp" does nothing.
 *
 *  [<br><b>3. Set and Clear Config Value Overrides:</b><br><br>]
 *  To clear all config value overrides, we need to fire the following deeplink:
 *
 *       marriott://mobile-debug-<BUILD-TYPE>/config?clearOverrides=true
 *
 *  To apply overrides to config values, we need to fire the following deeplink:
 *
 *       marriott://mobile-debug-<BUILD-TYPE>/config?<ConfigProperty1>=<ConfigValue1>&<ConfigProperty2>=<ConfigValue2>&...#launchapp
 *
 *  These two commands can be combined too, in which case all existing overrides will be cleared before
 *  the new overrides specified in the deep link are applied:
 *
 *       marriott://mobile-debug-<BUILD-TYPE>/config?clearOverrides=true?<ConfigProperty1>=<ConfigValue1>#launchapp
 *
 *  [<br><b>4. Target a Different UXL Environment via Path Param:</b><br><br>]
 *  We can set a different UXL environment (/v1/graph/*optionalUXLEnvPath*/query") for the app to target
 *  by passing into the optionalUXLEnvPath one of these values (ci, ci-experimental, experimental)
 *
 *        marriott://mobile-debug-<BUILD-TYPE>/config?optionalUXLEnvPath=ci
 *        marriott://mobile-debug-<BUILD-TYPE>/config?optionalUXLEnvPath=ci-experimental
 *        marriott://mobile-debug-<BUILD-TYPE>/config?optionalUXLEnvPath=experimental
 *
 *  The deeplink can be launched either by using
 *  [DeepLink Tester app](https://play.google.com/store/apps/details?id=org.thewheatfield.android.deeplinks&hl=en_US&gl=US&pli=1)
 *  or using the ADB command:
 *
 *       adb shell  'am start -a android.intent.action.VIEW -d "<DEEPLINK>" <PACKAGE-NAME>'
 *
 *  The deep links have "buildType" in their authority so the deep link can uniquely identify the
 *  Bonvoy application build type. The build type is the build flavor of our application - TST,
 *  TST2, UAT, UAT2, PROD, DEV1, DEV2.  The reason why we added build type in the deep link is to
 *  make sure Android is not showing chooser and the debug options are correctly being set for a
 *  particular build if more than one build type is installed on the device.
 *
 * @since August 2023 App Version 10.23.0
 *
 */
@AndroidEntryPoint
class InvisibleDebugActivity : AppCompatActivity() {

    private val tag: String by lazy {
        InvisibleDebugActivity::class.java.simpleName
    }

    @Inject
    lateinit var featureFlagRepository: FeatureFlagRepository

    @Inject
    lateinit var debugMenuRepository: DebugRepository

    companion object {
        sealed class Segment(val key: String) {
            data object DebugEnable : Segment("enable") {
                const val VALUE = "value"
                const val FRAGMENT_LAUNCH = "launchdebug"
            }

            data object FeatureFlag : Segment("ff") {
                const val FRAGMENT_LAUNCH = "launchapp"
            }

            data object ConfigOverride : Segment("config") {
                const val VALUE_CLEAR_OVERRIDES = "clearOverrides"
                const val FRAGMENT_LAUNCH = "launchapp"
            }

            data object UXLControls : Segment("uxl") {
                const val VALUE_ENV_PATH = "optionalUXLEnvPath"
                const val VALUE_USE_SAFELISTING = "useSafelisting"
                const val FRAGMENT_LAUNCH = "launchapp"
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (BuildConfig.IS_GOLD_BUILD) {
            return
        }
        processUri(intent?.data)

    }

    private fun processUri(uri: Uri?) = lifecycleScope.launch {
        var resultString = "Nothing to execute"
        when (uri?.lastPathSegment) {
            Segment.DebugEnable.key -> {
                resultString = processEnableDebugMenuUri(uri)
            }

            Segment.FeatureFlag.key -> {
                resultString = processFeatureFlagUri(uri)
            }

            Segment.ConfigOverride.key -> {
                resultString = processConfigOverrides(uri)
            }

            Segment.UXLControls.key -> {
                resultString = processUXLEnvironment(uri)
            }
        }
        Toast.makeText(applicationContext, "Invisible Debug Menu:$resultString", Toast.LENGTH_LONG)
                .show()
        finishAndRemoveTask()
    }

    private suspend fun processUXLEnvironment(uri: Uri): String {
        var result = "UXL"

        setUXLEnvPath(uri)?.let { optionalUXLEnvPath ->
            result = when (optionalUXLEnvPath) {
                EndpointConstants.GQL.GQL_CI -> "$result | CI on"
                EndpointConstants.GQL.GQL_CI_EXPERIMENTAL -> "$result | CI-Experimental on"
                EndpointConstants.GQL.GQL_EXPERIMENTAL -> "$result | Experimental on"
                else -> "$result | Targeting default UXL environment"
            }
        }

        setUXLSafelisting(uri)?.let { enableUXLSafelisting ->
            result = if (enableUXLSafelisting) {
                "$result | Safelisting on"
            } else {
                "$result | Safelisting off"
            }
        }

        if (uri.encodedFragment == Segment.UXLControls.FRAGMENT_LAUNCH) {
            startBonvoyApp()
            result = "$result | App launched"
        }
        return result
    }

    private suspend fun processConfigOverrides(uri: Uri): String {
        var result = if (setConfigOverrides(uri)) {
            "Config Overrides successfully applied"
        } else {
            "Config Overrides failed to apply"
        }
        if (uri.encodedFragment == Segment.ConfigOverride.FRAGMENT_LAUNCH) {
            startBonvoyApp()
            result = "$result & Bonvoy App launched"
        }
        return result
    }

    private suspend fun processFeatureFlagUri(uri: Uri): String {
        val rows = setFeatureFlags(uri)
        var result = if (rows == 1) " $rows feature flag updated" else "$rows feature flags updated"
        //launch the application only when the change occurs in debug options
        if (uri.encodedFragment == Segment.FeatureFlag.FRAGMENT_LAUNCH && rows > 0) {
            startBonvoyApp()
            result = "$result & Bonvoy App launched"
        }
        return result
    }

    private fun processEnableDebugMenuUri(uri: Uri): String {
        val value = enableDebugMenu(
                uri.getQueryParameter(VALUE)?.toBoolean()
                        ?: true
        )
        if (value && Segment.DebugEnable.FRAGMENT_LAUNCH == uri.encodedFragment) {
            startDebugMenu()
        }
        return "Debug Menu  ${if (value) "Enabled" else "Disabled"}"
    }

    private fun startBonvoyApp() {
        packageManager.getLaunchIntentForPackage(packageName)?.let { intent ->
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
            startActivity(intent)
        }
    }

    private fun startDebugMenu() {
        Intent(this, DebugActivity::class.java).apply {
            action = Intent.ACTION_MAIN
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
        }.run {
            startActivity(this)
        }

    }

    /**
     * Method enables/disables the debug menu
     */
    private fun enableDebugMenu(enabled: Boolean): Boolean {
        debugMenuRepository.setDebugMenuEnabled(enabled)
        return enabled
    }

    /**
     * Updates the feature flags into [FeatureFlagRepository]
     */
    private suspend fun setFeatureFlags(uri: Uri): Int = withContext(Dispatchers.IO) {
        val featureFlags = uri.queryParameterNames
        var rows = 0
        val flagList = FeatureFlagEntry.values()
        featureFlags.iterator().forEach {
            // Check the authenticity of the flag
            flagList.find { entry ->
                entry.flagName == it
            }?.let {
                TLogger.d(tag, "Flag : ${it.flagName}")
                // Update the feature flag which matches with [FeatureFlagEntry] list.
                val value = uri.getQueryParameter(it.flagName)
                if (value?.isNotEmpty() == true) {
                    rows += featureFlagRepository.insertOrUpdateFeatureFlag(it.flagName, value)
                }
            }
        }
        rows
    }

    /**
     * Apply any provided overrides to ConfigModel using [DebugRepository]. The Uri should follow
     * the format:
     * marriott://mobile-debug-<BUILD-TYPE>/config?<ConfigProperty1>=<ConfigValue1>&<ConfigProperty2>=<ConfigValue2>&...#launchapp
     *
     * For example:
     * marriott://mobile-debug-<BUILD-TYPE>/config?softUpdate.minAppVersion=10.23.0#launchapp
     *
     * This can also be used to clear any previously set overrides using the "clearOverrides" parameter:
     * marriott://mobile-debug-<BUILD-TYPE>/config?clearOverrides=true#launchapp
     *
     * If "clearOverrides" is used in combination with new override values, the existing overrides will
     * be cleared before the new overrides values are applied:
     * marriott://mobile-debug-<BUILD-TYPE>/config?clearOverrides=true&softUpdate.minAppVersion=10.23.0#launchapp
     */
    private suspend fun setConfigOverrides(uri: Uri): Boolean = withContext(Dispatchers.IO) {
        val overrides: MutableMap<String, Any?> = mutableMapOf()
        val clearOverrides = uri.getQueryParameter(Segment.ConfigOverride.VALUE_CLEAR_OVERRIDES)
                .getOrDefault("false").toBooleanIgnoreCase()

        val clearOverridesSuccessful = if (clearOverrides) {
            debugMenuRepository.clearConfigOverrides(null)
        } else {
            false
        }

        uri.queryParameterNames
                .filterNot { it.equals(Segment.ConfigOverride.VALUE_CLEAR_OVERRIDES, true) }
                .forEach { keyMapping ->
                    overrides[keyMapping] = uri.getQueryParameter(keyMapping)
                }

        return@withContext if (clearOverridesSuccessful || overrides.isNotEmpty()) {
            val updateOverridesSuccessful =
                    debugMenuRepository.updateConfigOverrides(null, overrides)
            clearOverridesSuccessful || updateOverridesSuccessful
        } else {
            false
        }
    }

    /**
     * If the UXL Environment path parameter is set in the provided [Uri],
     * this will get its value and update the app's UXL environment path setting.
     *
     * @return the value of the optional uxl environment path if it exists
     *         If null then no path param will be appended
     */
    private suspend fun setUXLEnvPath(uri: Uri): String? = withContext(Dispatchers.IO) {
        uri.getQueryParameter(Segment.UXLControls.VALUE_ENV_PATH)?.orNull()
                .let { optionalUXLEnvironmentPath ->
                    debugMenuRepository.setOptionalUXLEnvironmentPath(optionalUXLEnvironmentPath)
                    optionalUXLEnvironmentPath
                } ?: run { null }
    }

    /**
     * If the UXL safelisting parameter is set in the provided [Uri], this will get its value and
     * update the app's UXL safelisting enforcement.
     *
     * @return true if safelisting is enabled, false if safelisting is disabled, or null if the
     * safelisting parameter was not provided.
     */
    private suspend fun setUXLSafelisting(uri: Uri): Boolean? = withContext(Dispatchers.IO) {
        uri.getQueryParameter(Segment.UXLControls.VALUE_USE_SAFELISTING)
                ?.toBooleanStrictOrNullIgnoreCase()
                ?.let { enableUXLSafelisting ->
                    debugMenuRepository.setUXLForceSafelistingEnabled(enableUXLSafelisting)
                    enableUXLSafelisting
                } ?: run { null }
    }
}
