package com.marriott.mrt.v10.model.property

import androidx.annotation.StringRes
import androidx.room.Entity
import androidx.room.PrimaryKey
import com.marriott.mrt.R
import com.marriott.mrt.v10.core.persistence.models.BaseModel

/**
 * Used to parse out Housekeeping related data from Property Basic Info GQL call.
 */
const val HOUSEKEEPING_TYPE_CODE = "HACKOR.50"

/**
 * Data model to hold the property housekeeping info.
 */
@Entity
data class PropertyHousekeepingModel(
        @PrimaryKey
        val propertyCode: String,
        val housekeepingList: List<PropertyHousekeeping>
) : BaseModel(currentModelVersion = 1) {

    companion object {
        const val FREQUENCY_VALUE_DAILY = "Daily"
        const val FREQUENCY_VALUE_EVERY_OTHER_DAY = "Every Other Day"

        /**
         * Submitted as the add-on ID if the hotel offers plan A housekeeping
         * (which is enabled by default) and the user manually opts-OUT.
         */
        const val PLAN_A_OPT_OUT_ID = "J8"
        const val DTT_PLAN_A_OPT_OUT_ID = "HD"

        /**
         * Submitted as the add-on ID if the hotel offers plan B housekeeping
         * (which is disabled by default) and the user manually opts-IN.
         */
        const val PLAN_B_OPT_IN_ID = "J9"
        const val DTT_PLAN_B_OPT_IN_ID = "HA"

        /**
         * Fake add-on ID used to display Housekeeping preferences on-app
         * but NOT submitted to API.
         */
        const val PLAN_A_OPT_IN_ID_FAKE = "PLAN_A_OPT_IN_ID_FAKE"
        const val PLAN_B_OPT_OUT_ID_FAKE = "PLAN_B_OPT_OUT_ID_FAKE"

        /**
         * List of all IDs for Housekeeping Add-Ons.
         */
        val HOUSEKEEPING_ADD_ONS_IDS: List<String> = listOf(
                PLAN_A_OPT_IN_ID_FAKE,
                PLAN_A_OPT_OUT_ID,
                DTT_PLAN_A_OPT_OUT_ID,
                PLAN_B_OPT_IN_ID,
                PLAN_B_OPT_OUT_ID_FAKE,
                DTT_PLAN_B_OPT_IN_ID
        )

        /**
         * API values to parse out the Housekeeping plan type and
         * Use "lookupId" instead of "Key". Key's data may get changed when we switch the app lang.
         * (ex. for english- "key": "Housekeeping Baseline", for other- "key": "Hòôùûsèêkèêèêpíìng Båàsèêlíìnèê")
         * where lookupId returning same response(ex. 2069,2071) for all different languages.
         */
        private const val FREQUENCY_LOOKUP_ID = "2069"
        private const val BASELINE_LOOKUP_ID = "2071"
        private const val BASELINE_VALUE_PLAN_A = "Yes - Housekeeping provided"
        private const val BASELINE_VALUE_PLAN_B = "Yes - No Scheduled Service"
    }

    /**
     * Returns housekeeping type for properties according to [HousekeepingType] enum
     */
    fun getHousekeepingType(): HousekeepingType? =
            // Use "lookupId" instead of "Key". Key's data may get changed when we switch the app lang.
            when (housekeepingList.firstOrNull { it.lookupId == BASELINE_LOOKUP_ID }?.value?.lowercase()) {
                BASELINE_VALUE_PLAN_A.lowercase() -> {
                    when (
                        housekeepingList.firstOrNull {
                            it.lookupId == FREQUENCY_LOOKUP_ID
                        }?.value?.lowercase()
                    ) {
                        HousekeepingType.PLAN_A_DAILY.frequency?.lowercase() -> HousekeepingType.PLAN_A_DAILY
                        HousekeepingType.PLAN_A_EVERY_OTHER_DAY.frequency?.lowercase() -> HousekeepingType.PLAN_A_EVERY_OTHER_DAY
                        else -> null
                    }
                }

                BASELINE_VALUE_PLAN_B.lowercase() -> HousekeepingType.PLAN_B
                else -> null
            }
}

/**
 * Data Class to hold property housekeeping detail information
 */
data class PropertyHousekeeping(
        val key: String?,
        val value: String?,
        val lookupId: String?
)

/**
 * Enum class to define the different possible values of housekeeping preference.
 *
 * @param frequency used to map from API response to which frequency should be used for this housekeeping plan
 * @param serviceDescription string to describe the level housekeeping service offered on Hotel Details
 * @param preferenceDescription displayed on preference screen when opting-in to this plan on Room Preferences
 * @param defaultSelection whether or not the user is enrolled in housekeeping by default
 * @param optInId the add-on ID for this housekeeping plan type + opt-IN
 * @param optOutId the add-on ID for this housekeeping plan type + opt-OUT
 */
enum class HousekeepingType(
        val frequency: String?,
        @StringRes val serviceDescription: Int,
        @StringRes val preferenceDescription: Int,
        val defaultSelection: Boolean,
        val optInId: String,
        val optOutId: String,
        val dttOptInId: String,
        val dttOptOutId: String
) {
    PLAN_A_DAILY(
            frequency = PropertyHousekeepingModel.FREQUENCY_VALUE_DAILY,
            serviceDescription = R.string.PROPERTY_DETAILS_HOUSEKEEPING_DESCRIPTION_DAILY,
            preferenceDescription = R.string.HOUSEKEEPING_PREFERENCE_PROVIDE_EVERYDAY_BODY,
            defaultSelection = true,
            optInId = PropertyHousekeepingModel.PLAN_A_OPT_IN_ID_FAKE,
            optOutId = PropertyHousekeepingModel.PLAN_A_OPT_OUT_ID,
            dttOptInId = PropertyHousekeepingModel.PLAN_A_OPT_IN_ID_FAKE,
            dttOptOutId = PropertyHousekeepingModel.DTT_PLAN_A_OPT_OUT_ID
    ),
    PLAN_A_EVERY_OTHER_DAY(
            frequency = PropertyHousekeepingModel.FREQUENCY_VALUE_EVERY_OTHER_DAY,
            serviceDescription = R.string.PROPERTY_DETAILS_HOUSEKEEPING_DESCRIPTION_EVERY_OTHER_DAY,
            preferenceDescription = R.string.HOUSEKEEPING_PREFERENCE_PROVIDE_EVERY_OTHER_DAY_BODY,
            defaultSelection = true,
            optInId = PropertyHousekeepingModel.PLAN_A_OPT_IN_ID_FAKE,
            optOutId = PropertyHousekeepingModel.PLAN_A_OPT_OUT_ID,
            dttOptInId = PropertyHousekeepingModel.PLAN_A_OPT_IN_ID_FAKE,
            dttOptOutId = PropertyHousekeepingModel.DTT_PLAN_A_OPT_OUT_ID
    ),
    PLAN_B(
            frequency = null, // not specified by api
            serviceDescription = R.string.PROPERTY_DETAILS_HOUSEKEEPING_DESCRIPTION_NOT_SCHEDULED,
            preferenceDescription = R.string.HOUSEKEEPING_PREFERENCE_PROVIDE_BODY,
            defaultSelection = false,
            optInId = PropertyHousekeepingModel.PLAN_B_OPT_IN_ID,
            optOutId = PropertyHousekeepingModel.PLAN_B_OPT_OUT_ID_FAKE,
            dttOptInId = PropertyHousekeepingModel.DTT_PLAN_B_OPT_IN_ID,
            dttOptOutId = PropertyHousekeepingModel.PLAN_B_OPT_OUT_ID_FAKE
    );

    /**
     * @return true if this [HousekeepingType] is Plan A
     */
    fun isPlanA(): Boolean = this == PLAN_A_DAILY || this == PLAN_A_EVERY_OTHER_DAY

    /**
     * @return true if this [HousekeepingType] is Plan B
     */
    fun isPlanB(): Boolean = this == PLAN_B
}
