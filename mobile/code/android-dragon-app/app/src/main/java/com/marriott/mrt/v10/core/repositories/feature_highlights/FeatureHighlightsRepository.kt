package com.marriott.mrt.v10.core.repositories.feature_highlights

import android.content.SharedPreferences
import com.marriott.mrt.R
import com.marriott.mrt.core.util.AuthManager
import com.marriott.mrt.v10.core.deep_links.DeepLinkConstants
import com.marriott.mrt.v10.core.persistence.SharedPreferenceConstants.FeatureHighlightsPrefs
import com.marriott.mrt.v10.core.persistence.SharedPreferenceConstants.FeatureHighlightsPrefs.IS_BYPASS_INTERRUPT_SET
import com.marriott.mrt.v10.core.util.DeviceUtils
import com.marriott.mrt.v10.features.common.feature_highlights.view_model.adapter_model.AppSource
import com.marriott.mrt.v10.features.common.feature_highlights.view_model.adapter_model.FeatureHighlightsItem
import javax.inject.Inject
import javax.inject.Named
import javax.inject.Singleton

/**
 * Repository that supports the Feature Highlights feature of the app.
 */
@Singleton
class FeatureHighlightsRepository @Inject constructor(
        private val authManager: AuthManager,
        @Named(FeatureHighlightsPrefs.NAME) private val featureHighlightsPrefs: SharedPreferences
) {
    // Change this list to add/remove features that we want to highlight to the user
    // NOTE: REMEMBER TO REMOVE UNUSED RESOURCES (Images, Strings, etc.)
    private val featureHighlightItems: List<FeatureHighlightsItem> = listOf(
            FeatureHighlightsItem(
                    null,
                    R.raw.loyalty_feature_highlight_account,
                    R.string.ACCOUNT_HUB_WHAT_NEW_FRESH_LOOK_TITLE,
                    R.string.ACCOUNT_HUB_WHAT_NEW_FRESH_LOOK_BODY,
                    "10.44.0",
                    AppSource.ACCOUNT
            ),
            FeatureHighlightsItem(
                    null,
                    R.raw.loyalty_feature_highlight_rewards,
                    R.string.ACCOUNT_HUB_WHAT_NEW_DISCOVER_REWARDS_TITLE,
                    R.string.ACCOUNT_HUB_WHAT_NEW_DISCOVER_REWARDS_BODY,
                    "10.44.0",
                    AppSource.ACCOUNT
            ),
            FeatureHighlightsItem(
                    null,
                    R.raw.loyalty_feature_highlight_benefits,
                    R.string.ACCOUNT_HUB_WHAT_NEW_EXPLORE_BENEFITS_TITLE,
                    R.string.ACCOUNT_HUB_WHAT_NEW_EXPLORE_BENEFITS_BODY,
                    "10.44.0",
                    AppSource.ACCOUNT
            )
    )

    /**
     * Get the Bypass Interrupt status.
     */
    val shouldBypassInterrupt: Boolean get() = featureHighlightsPrefs.getString(
            IS_BYPASS_INTERRUPT_SET,
            DeepLinkConstants.Value.BYPASS_INTERRUPT_NO
    ).equals(DeepLinkConstants.Value.BYPASS_INTERRUPT_YES, true)

    /**
     * Checks the list of feature highlights and returns true if any of them have not yet been
     * shown to the user.
     */
    fun hasUnshownFeatureHighlights(
        appDestination: AppSource = AppSource.DEFAULT
    ): Boolean = getFeatureHighlightsToShow(
            appDestination
    ).isNotEmpty()

    /**
     * Get the filtered list of feature highlights that have not yet been shown to the user.
     *
     * @param appDestination for the account hub refresh onboarding we only want to show the
     * onboarding dialog when the user navigates to the account tab for the first time.
     * This allows us to bypass the check from MainViewModel and only show when the AppSource.Account is passed
     */
    fun getFeatureHighlightsToShow(
        appDestination: AppSource = AppSource.DEFAULT
    ): List<FeatureHighlightsItem> {
        val appVersionLastOpened: String? = featureHighlightsPrefs.getString(
                FeatureHighlightsPrefs.Keys.getKeyLastShownFeatureHighlightsAppVersion(authManager.encryptedCustomerId),
                null
        )
        return if (appVersionLastOpened == null) {
            // this is a fresh install that hasn't been upgraded yet
            // set lastShownFeatureHighlightsAppVersion to the current app version so only future
            // highlights will be shown to the user after upgrades
            updateLastShownFeatureHighlightsVersion()
            emptyList()
        } else {
            featureHighlightItems.filter { whatsNewItem ->
                DeviceUtils.Versions.isNewerVersion(
                        newVersion = whatsNewItem.appVersion,
                        currVersion = appVersionLastOpened
                ) && whatsNewItem.appDestination == appDestination
            }
        }
    }

    /**
     * Call after the feature highlights have been presented to the user so we'll know what the
     * last highlights they've seen are.
     */
    fun updateLastShownFeatureHighlightsVersion() {
        featureHighlightsPrefs.edit().putString(
                FeatureHighlightsPrefs.Keys.getKeyLastShownFeatureHighlightsAppVersion(authManager.encryptedCustomerId),
                DeviceUtils.Versions.getSimpleVersionName()
        )
                .apply()
    }

    /**
     * This method sets the value "Y"/"N" based on the [bypassInterrupts]
     */
    fun updateBypassInterrupt(bypassInterrupts: String) {
        featureHighlightsPrefs.edit().putString(
                IS_BYPASS_INTERRUPT_SET,
                bypassInterrupts
        ).apply()
    }

    /**
     * This method will remove the shared pref. This method should be called while launch of the
     * application, so that any previously stored value will be removed.
     */

    fun resetBypassInterrupt() {
        featureHighlightsPrefs.edit().remove(IS_BYPASS_INTERRUPT_SET).apply()
    }
}
