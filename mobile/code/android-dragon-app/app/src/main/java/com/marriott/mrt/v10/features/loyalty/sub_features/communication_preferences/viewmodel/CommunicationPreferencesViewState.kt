package com.marriott.mrt.v10.features.loyalty.sub_features.communication_preferences.viewmodel

import androidx.annotation.StringRes
import com.marriott.mrt.v10.core.persistence.models.user.CommunicationOptionsModel
import com.marriott.mrt.v10.core.persistence.models.user.UserCommunicationPreferencesLanguageModel

data class CommunicationPreferencesViewState(
        val communicationPreferencesSectionList: List<CommunicationPreferencesSection> = emptyList(),
        val availableLanguages: List<UserCommunicationPreferencesLanguageModel> = emptyList(),
        val preferredLanguage: UserCommunicationPreferencesLanguageModel? = null,
        val selectedLanguage: String? = null,
        val showTripNotificationDialog: Boolean = false,
        val showNavigateToAppSettingsDialog: Boolean = false
)

data class CommunicationPreferencesSection(
        @StringRes val title: Int?,
        @StringRes val description: Int?,
        val list: List<CommunicationPreferencesSwitchItem>
)

data class CommunicationPreferencesSwitchItem(
        val type: Type,
        val title: String? = (type as? Type.CommunicationOptions)?.commOptionModel?.label,
        val description: String? = (type as? Type.CommunicationOptions)?.commOptionModel?.typeDescription,
        val section: String?,
        val selected: Boolean
) {
    sealed class Type {
        data class CommunicationOptions(val commOptionModel: CommunicationOptionsModel): Type()
        data class PushNotification(val pushSource: String): Type()
        data class OptOut(val subType: OptOutType): Type()
    }

    enum class OptOutType {
        STAY_EXPERIENCE,
        ADS_ON
    }
}