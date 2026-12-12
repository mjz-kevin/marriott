package com.marriott.mrt.v10.features.loyalty.sub_features.settings.ambassador_elite_preferences.view_model

import androidx.lifecycle.viewModelScope
import com.marriott.mrt.R
import com.marriott.mrt.core.vm.MarriottBaseViewModel
import com.marriott.mrt.v10.core.persistence.models.ambassador.AmbassadorExperienceModel
import com.marriott.mrt.v10.core.persistence.models.ambassador.AmbassadorPersonalInfoModel
import com.marriott.mrt.v10.core.persistence.models.ambassador.AmbassadorServiceLookUpsModel
import com.marriott.mrt.v10.core.persistence.models.ambassador.AmbassadorServiceModel
import com.marriott.mrt.v10.core.persistence.models.ambassador.AmbassadorUserSelectedExperience
import com.marriott.mrt.v10.core.repositories.ambassador.AmbassadorPreferencesRepository
import com.marriott.mrt.v10.core.repositories.ambassador.observeExperience
import com.marriott.mrt.v10.core.repositories.ambassador.observedAmbassadorService
import com.marriott.mrt.v10.core.repositories.user.UserRepository
import com.marriott.mrt.v10.core.repositories.user.observeUser
import com.marriott.mrt.v10.core.util.filterSuccessfulValues
import com.marriott.mrt.v10.features.loyalty.sub_features.communication_preferences.base.CONSENT_YES
import com.marriott.mrt.v10.features.loyalty.sub_features.communication_preferences.base.getOptedOutPersonalizationModel
import com.marriott.mrt.v10.features.loyalty.sub_features.settings.ambassador_elite_preferences.base.composeBodyText
import com.marriott.mrt.v10.features.loyalty.sub_features.settings.gpc_preferences.view_model.GPCPreferencesItem
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * [AmbassadorElitePreferencesLandingViewModel] ViewModel for the AmbassadorElitePreferencesLandingFragment
 *
 */
@HiltViewModel
class AmbassadorElitePreferencesLandingViewModel @Inject constructor(
        userRepository: UserRepository,
        private val analytics: AmbassadorElitePreferencesAnalytics,
        private val ambassadorPreferencesRepository: AmbassadorPreferencesRepository
) : MarriottBaseViewModel<AmbassadorElitePreferencesState, AmbassadorElitePreferencesEvent>(analytics) {

    private val userInfo = userRepository.userInfo.observeUser().filterSuccessfulValues()

    init {
        viewModelScope.launch {
            sendPersonalizationNudgeEventForOptOutUser()

            combine(
                    ambassadorPreferencesRepository.personalInfoPreference.observedAmbassadorService().filterSuccessfulValues(),
                    ambassadorPreferencesRepository.ambassadorServicesPreferences.observedAmbassadorService().filterSuccessfulValues(),
                    ambassadorPreferencesRepository.ambassadorServiceLookUps.observedAmbassadorService().filterSuccessfulValues(),
                    ambassadorPreferencesRepository.getUserSelectedExperiences.observeExperience().filterSuccessfulValues(),
                    ambassadorPreferencesRepository.getExperiencesLookUp.observeExperience().filterSuccessfulValues(),
            ) {
                ambassadorPreferenceModel,
                ambassadorServicePrefModel,
                ambassadorServiceLookup,
                ambassadorExperienceModel,
                ambassadorExperienceLookup,
                ->

                listOf(
                        getPersonalInfoItem(ambassadorPreferenceModel),
                        getServiceInfoItem(ambassadorServicePrefModel, ambassadorServiceLookup),
                        getExperiencesInfoItem(ambassadorExperienceModel, ambassadorExperienceLookup),
                )
            }.collectLatest { list ->
                updateState {
                    copy(preferenceList = list, showSkeletonLoader = false)
                }
            }
        }
    }

    override fun buildInitialState(): AmbassadorElitePreferencesState = AmbassadorElitePreferencesState(
            preferenceList = listOf(
                    GPCPreferencesItem(R.string.AMBASSADOR_ELITE_PREFERENCES_PERSONAL_INFO_HEADER),
                    GPCPreferencesItem(R.string.AMBASSADOR_ELITE_PREFERENCES_AMBASSADOR_SERVICES_HEADER),
                    GPCPreferencesItem(R.string.AMBASSADOR_ELITE_PREFERENCES_EXPERIENCES_HEADER)
            )
    )

    fun onAmbassadorElitePreferencesItemClick(labelResId: Int) {
        when (labelResId) {
            R.string.AMBASSADOR_ELITE_PREFERENCES_PERSONAL_INFO_HEADER -> {
                analytics.trackPersonalInfoClick()
                sendEvent(AmbassadorElitePreferencesEvent.NavigateToAmbassadorElitePersonalInfoPreferences)
            }

            R.string.AMBASSADOR_ELITE_PREFERENCES_AMBASSADOR_SERVICES_HEADER -> {
                analytics.trackAmbassadorServicesClick()
                sendEvent(AmbassadorElitePreferencesEvent.NavigateToAmbassadorEliteAmbassadorServicesPreferences)
            }

            R.string.AMBASSADOR_ELITE_PREFERENCES_EXPERIENCES_HEADER -> {
                analytics.trackExperiencesClick()
                sendEvent(AmbassadorElitePreferencesEvent.NavigateToAmbassadorEliteExperiencesPreferences)
            }
        }
    }

    fun onBackNavigation() {
        sendEvent(AmbassadorElitePreferencesEvent.BackEvent)
    }

    private suspend fun sendPersonalizationNudgeEventForOptOutUser() {
        userInfo.firstOrNull()?.let {
            it.getOptedOutPersonalizationModel()?.let { featureModel ->
                if (featureModel.value == CONSENT_YES) {
                    sendEvent(AmbassadorElitePreferencesEvent.NavigateToOptOutPersonalizationNudgeDialog)
                }
            }
        }
    }

    private fun getPersonalInfoItem(selectedModel: AmbassadorPersonalInfoModel): GPCPreferencesItem {
        val bodyText = mutableListOf<String?>()

        if (selectedModel.preferredName?.isNotEmpty() == true) {
            bodyText += selectedModel.preferredName
        }
        if (selectedModel.partner?.isNotEmpty() == true) {
            bodyText += selectedModel.partner
        }
        selectedModel.children?.onEach { children ->
            bodyText += children.name
        }
        selectedModel.pets?.onEach { pet ->
            bodyText += pet.name
        }

        return GPCPreferencesItem(
                labelResId = R.string.AMBASSADOR_ELITE_PREFERENCES_PERSONAL_INFO_HEADER,
                bodyText = composeBodyText(bodyText).ifEmpty { null }
        )
    }

    private fun getServiceInfoItem(selectedModel: AmbassadorServiceModel, ambServiceLookup: AmbassadorServiceLookUpsModel): GPCPreferencesItem {
        val contactMethodOptions = ambServiceLookup.contactMethodOptions
        val contactTypeOptions = ambServiceLookup.contactTimeOptions
        val bodyText = mutableListOf<String?>()

        contactMethodOptions.find {
            it.baseLookUpsModel.code == selectedModel.contactMethod?.baseServiceModel?.code
        }?.baseLookUpsModel?.label?.let {
            bodyText += it
        }

        selectedModel.contactTimes.forEach { selectedTimeModel ->
            contactTypeOptions.find { lookUpTimeOptions ->
                selectedTimeModel.baseServiceModel.code == lookUpTimeOptions.baseLookUpsModel.code
            }?.baseLookUpsModel?.label?.let {
                bodyText += it
            }
        }

        return GPCPreferencesItem(
                labelResId = R.string.AMBASSADOR_ELITE_PREFERENCES_AMBASSADOR_SERVICES_HEADER,
                bodyText = composeBodyText(bodyText).ifEmpty { null }
        )
    }

    private fun getExperiencesInfoItem(selectedModel: List<AmbassadorUserSelectedExperience>, lookUpModel: List<AmbassadorExperienceModel>): GPCPreferencesItem {
        val bodyText = mutableListOf<String?>()
        selectedModel.onEach { model ->
            model.events.onEach { selectedEvent ->
                lookUpModel.onEach { dataItemList ->
                    bodyText += dataItemList.experienceItems.filter { dataItem ->
                        dataItem.code == selectedEvent.code
                    }.mapNotNull { it.label }
                }
            }
        }

        return GPCPreferencesItem(
                labelResId = R.string.AMBASSADOR_ELITE_PREFERENCES_EXPERIENCES_HEADER,
                bodyText = composeBodyText(bodyText).ifEmpty { null }
        )
    }
}
