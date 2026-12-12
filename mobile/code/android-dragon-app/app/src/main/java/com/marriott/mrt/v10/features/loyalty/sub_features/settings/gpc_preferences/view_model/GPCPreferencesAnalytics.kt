package com.marriott.mrt.v10.features.loyalty.sub_features.settings.gpc_preferences.view_model

import com.marriott.mrt.R
import com.marriott.mrt.v10.core.analytics.AnalyticsEvent
import com.marriott.mrt.v10.core.analytics.BaseAnalytics
import com.marriott.mrt.v10.core.analytics.MarriottAnalytics
import javax.inject.Inject

/**
 * [GPCPreferencesAnalytics] class is responsible to track the pages analytics for
 * GPC8 Preferences.
 */
class GPCPreferencesAnalytics @Inject constructor(marriottAnalytics: MarriottAnalytics) : BaseAnalytics(
        marriottAnalytics
) {

    override fun pageName(): String? = null // more than one GPC Preferences screen such as Interests & hobbies, Food & Beverages

    /**
     * This function is responsible to track the page analytics for GPC8 screens
     */
    fun trackPageState(titleResId: Int) {
        trackPageView(getGPCPreferencePageName(titleResId))
        when (titleResId) {
            R.string.PROFILE_HEADER_INTERESTS_PASSIONS_PREFERENCES -> {
                trackPageView("Interests&Passions")
            }

            R.string.PROFILE_HEADER_HOBBIES_PREFERENCES -> {
                trackPageView("Interests&Hobbies")
            }

            R.string.PROFILE_HEADER_FOOD_BEVERAGE_PREFERENCES -> {
                trackPageView("Food&Beverages")
            }

            R.string.GPC_ACTIVITIES_TITLE -> {
                trackPageView("Activities")
            }

            R.string.GPC_HOBBIES_TITLE -> {
                trackPageView("Hobbies")
            }

            R.string.GPC_FITNESS_TITLE -> {
                trackPageView("Fitness")
            }

            R.string.GPC_FOOD_TITLE -> {
                trackPageView("Food")
            }

            R.string.GPC_DIETARY_TITLE -> {
                trackPageView("Dietary")
            }

            R.string.GPC_DIETARY_PREFERENCES_TITLE -> {
                trackPageView("Dietary Preferences")
            }

            R.string.GPC_BEVERAGE_TITLE -> {
                trackPageView("Beverages")
            }

            R.string.GPC_ALCO_BEVERAGE_TITLE -> {
                trackPageView("Beer, Wine and Spirits")
            }

            R.string.GPC_SPA_TITLE -> {
                trackPageView("Spa")
            }

            R.string.GPC_SPA_WELLNESS_TITLE -> {
                trackPageView("Spa and Wellness")
            }

            R.string.GPC_GOLF_TITLE -> {
                trackPageView("Golf")
            }
        }
    }

    /**
     * This function is responsible for retrieving page name by checking with the @param titleResId
     */
    fun getGPCPreferencePageName(titleResId: Int): String {
        when (titleResId) {
            R.string.PROFILE_HEADER_INTERESTS_PASSIONS_PREFERENCES -> {
                return "Interests&Passions"
            }

            R.string.PROFILE_HEADER_HOBBIES_PREFERENCES -> {
                return "Interests&Hobbies"
            }

            R.string.PROFILE_HEADER_FOOD_BEVERAGE_PREFERENCES -> {
                return "Food&Beverages"
            }

            R.string.GPC_ACTIVITIES_TITLE -> {
                return "Activities"
            }

            R.string.GPC_HOBBIES_TITLE -> {
                return "Hobbies"
            }

            R.string.GPC_FITNESS_TITLE -> {
                return "Fitness"
            }

            R.string.GPC_FOOD_TITLE -> {
                return "Food"
            }

            R.string.GPC_DIETARY_TITLE -> {
                return "Dietary"
            }

            R.string.GPC_DIETARY_PREFERENCES_TITLE -> {
                return "Dietary Preferences"
            }

            R.string.GPC_BEVERAGE_TITLE -> {
                return "Beverages"
            }

            R.string.GPC_ALCO_BEVERAGE_TITLE -> {
                return "Beer, Wine and Spirits"
            }

            R.string.GPC_SPA_TITLE -> {
                return "Spa"
            }

            R.string.GPC_SPA_WELLNESS_TITLE -> {
                return "Spa and Wellness"
            }

            R.string.GPC_GOLF_TITLE -> {
                return "Golf"
            }

            else -> {
                return ""
            }
        }
    }

    /**
     * To track whether user clicks on save button
     */
    fun trackSaveButtonCLick(titleResId: Int) {
        marriottAnalytics.trackAction(
                AnalyticsEvent.Action(getGPCPreferencePageName(titleResId), "").apply {
                    uri("SaveCTA", "SavePrefs")
                }
        )
    }
}
