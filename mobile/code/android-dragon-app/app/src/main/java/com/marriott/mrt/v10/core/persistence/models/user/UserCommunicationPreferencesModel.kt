package com.marriott.mrt.v10.core.persistence.models.user

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.marriott.mrt.v10.core.persistence.models.BaseModel
import com.marriott.mrt.v10.features.loyalty.sub_features.communication_preferences.viewmodel.COMMUNICATION_PREFERENCE_METHOD_CODE_EMAIL
import com.marriott.mrt.v10.features.loyalty.sub_features.communication_preferences.viewmodel.COMMUNICATION_PREFERENCE_METHOD_CODE_MR
import com.marriott.mrt.v10.features.loyalty.sub_features.communication_preferences.viewmodel.COMMUNICATION_PREFERENCE_METHOD_CODE_POST
import com.marriott.mrt.v10.features.loyalty.sub_features.communication_preferences.viewmodel.COMMUNICATION_PREFERENCE_METHOD_CODE_PS
import com.marriott.mrt.v10.features.loyalty.sub_features.communication_preferences.viewmodel.COMMUNICATION_PREFERENCE_METHOD_CODE_SMS
import com.marriott.mrt.v10.features.loyalty.sub_features.communication_preferences.viewmodel.COMMUNICATION_PREFERENCE_TYPE_CODE_GNRL
import com.marriott.mrt.v10.features.loyalty.sub_features.communication_preferences.viewmodel.COMMUNICATION_PREFERENCE_TYPE_CODE_HTLDS
import com.marriott.mrt.v10.features.loyalty.sub_features.communication_preferences.viewmodel.COMMUNICATION_PREFERENCE_TYPE_CODE_MRKT
import com.marriott.mrt.v10.features.loyalty.sub_features.communication_preferences.viewmodel.COMMUNICATION_PREFERENCE_TYPE_CODE_PRGRM
import com.marriott.mrt.v10.features.loyalty.sub_features.communication_preferences.viewmodel.COMMUNICATION_PREFERENCE_TYPE_CODE_PRTNR
import com.marriott.mrt.v10.features.loyalty.sub_features.communication_preferences.viewmodel.COMMUNICATION_PREFERENCE_TYPE_CODE_PSERVICES
import com.marriott.mrt.v10.features.loyalty.sub_features.communication_preferences.viewmodel.COMMUNICATION_PREFERENCE_TYPE_CODE_RSRCH
import com.marriott.mrt.v10.features.loyalty.sub_features.communication_preferences.viewmodel.COMMUNICATION_PREFERENCE_TYPE_CODE_SURVEY
import com.marriott.mrt.v10.features.loyalty.sub_features.communication_preferences.viewmodel.COMMUNICATION_PREFERENCE_TYPE_CODE_TRNS

@Entity
data class UserCommunicationPreferencesModel(
        @PrimaryKey val customerId: String,
        val communicationTypes: List<UserCommunicationTypes> = emptyList(),
        val availableLanguages: List<UserCommunicationPreferencesLanguageModel> = emptyList()
) : BaseModel(currentModelVersion = 1)

/**
 * This class holds the code, label and description of different types of Communication Options
 * Eg:
 * "code": "PRGRM","label": "News & program information",
 * "description": "Get details about your benefits, account statements and member promotions."
 */
data class UserCommunicationTypes(
        val code: String,
        val label: String,
        val description: String
)

data class UserCommunicationPreferencesLanguageModel(
        val code: String, // For example "en" for English, or "zh" for Simplified Chinese. Used when posting language to backend API
        val name: String, // For example "English" or "Simplified Chinese". Use for displaying available languages in UI.
)

/**
 * Retaining this as this is used in other place also after release will remove this I do not want to do bigger changes now
 * @property value - Communication Type
 */
enum class CommPrefDisplayOrder(val value: String) {
    EMAIL(COMMUNICATION_PREFERENCE_METHOD_CODE_EMAIL),
    SMS(COMMUNICATION_PREFERENCE_METHOD_CODE_SMS),
    MR(COMMUNICATION_PREFERENCE_METHOD_CODE_MR),
    PS(COMMUNICATION_PREFERENCE_METHOD_CODE_PS),
    POST(COMMUNICATION_PREFERENCE_METHOD_CODE_POST)
}

/**
 * Enum to map between the communication preference and type codes and determine sort order.
 *
 * @param value from API to map to the [CommunicationPreference] type
 * @param sortOrder that the preferences should be displayed
 * @param communicationTypeCodes list of communication type codes that this preference represents
 */
enum class CommunicationPreference(
        val value: String,
        val sortOrder: Int,
        val communicationTypeCodes: List<String>
) {
    EMAIl(
            COMMUNICATION_PREFERENCE_METHOD_CODE_EMAIL,
            CommPrefDisplayOrder.EMAIL.ordinal,
            listOf(
                    COMMUNICATION_PREFERENCE_TYPE_CODE_HTLDS,
                    COMMUNICATION_PREFERENCE_TYPE_CODE_PRGRM,
                    COMMUNICATION_PREFERENCE_TYPE_CODE_PRTNR,
                    COMMUNICATION_PREFERENCE_TYPE_CODE_SURVEY
            )
    ),
    SMS(
            COMMUNICATION_PREFERENCE_METHOD_CODE_SMS,
            CommPrefDisplayOrder.SMS.ordinal,
            listOf(
                    COMMUNICATION_PREFERENCE_TYPE_CODE_TRNS,
                    COMMUNICATION_PREFERENCE_TYPE_CODE_MRKT
            )
    ),
    MR(
            COMMUNICATION_PREFERENCE_METHOD_CODE_MR,
            CommPrefDisplayOrder.MR.ordinal,
            listOf(
                    COMMUNICATION_PREFERENCE_TYPE_CODE_RSRCH
            )
    ),
    PS(
            COMMUNICATION_PREFERENCE_METHOD_CODE_PS,
            CommPrefDisplayOrder.PS.ordinal,
            listOf(
                    COMMUNICATION_PREFERENCE_TYPE_CODE_PSERVICES
            )
    ),
    POST(
            COMMUNICATION_PREFERENCE_METHOD_CODE_POST,
            CommPrefDisplayOrder.POST.ordinal,
            listOf(
                    COMMUNICATION_PREFERENCE_TYPE_CODE_GNRL
            )
    );

    companion object {

        /**
         * Get method code from the communication type code.
         *
         * ex. PRGRM -> EML
         * ex. GNRL -> POST
         */
        fun getMethodCodeFromCommunicationTypeCode(code: String?): String? =
                entries.firstOrNull { it.communicationTypeCodes.contains(code) }?.value
    }
}
