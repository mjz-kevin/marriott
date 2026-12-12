package com.marriott.mrt.v10.features.loyalty.sub_features.settings.ambassador_elite_preferences.sub_menu.personal_info.view_model

import androidx.lifecycle.viewModelScope
import com.marriott.mrt.R
import com.marriott.mrt.core.extensions.getOrDefault
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.core.vm.MarriottBaseViewModel
import com.marriott.mrt.v10.core.persistence.models.ambassador.AmbassadorPersonalInfoLookUpsModel
import com.marriott.mrt.v10.core.persistence.models.ambassador.AmbassadorPersonalInfoModel
import com.marriott.mrt.v10.core.repositories.ambassador.AmbassadorPreferencesRepository
import com.marriott.mrt.v10.core.repositories.ambassador.observedAmbassadorService
import com.marriott.mrt.v10.core.util.filterTerminalValues
import com.marriott.mrt.v10.features.loyalty.sub_features.settings.ambassador_elite_preferences.base.composeBodyText
import com.marriott.mrt.v10.features.loyalty.sub_features.settings.ambassador_elite_preferences.base.isNameValidForOptionalField
import com.marriott.mrt.v10.features.loyalty.sub_features.settings.ambassador_elite_preferences.base.nameValidationErrorResourceId
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * ViewModel Class for Ambassador Personal Information Fragment which handles UI logic,
 * Click handlers etc
 */
@HiltViewModel
class AmbassadorPersonalInfoViewModel @Inject constructor(
        private val analytics: AmbassadorPersonalInfoAnalytics,
        private val ambassadorPreferencesRepository: AmbassadorPreferencesRepository,
        private val contentResolver: MRTContentResolver
) : MarriottBaseViewModel<PersonalInformationState, PersonalInformationEvent>(analytics) {

    companion object {
        internal const val INITIAL_OCCUPATION_SELECTION_INDEX = 0
        private const val EXTRA_OCCUPATION_INDEX = 1
        private const val OCCUPATION_NONE_SELECTED = "NONE"
        private const val INDUSTRIAL_EMPTY_LABEL = ""
    }

    private var personalInfoLookupData: AmbassadorPersonalInfoLookUpsModel? = null
    private var pets: List<AmbassadorPersonalInfoModel.Pet>? = null
    private var children: List<AmbassadorPersonalInfoModel.Children>? = null
    private var initialAmbassadorPersonalInfo: AmbassadorPersonalInfoModel? = null
    private var existingAmbassadorPersonalInfo: AmbassadorPersonalInfoModel? = null

    /**
     * Fetching Ambassador PersonalInfo Preferences
     */
    private val ambassadorPersonalInfoPreferences by lazy {
        ambassadorPreferencesRepository.personalInfoPreference.observedAmbassadorService()
    }

    /**
     * Fetching Ambassador PersonalInfo LookUps
     */
    private val ambassadorPersonalInfoLookUps by lazy {
        ambassadorPreferencesRepository.personalInfoLookups.observedAmbassadorService()
    }

    init {
        populatingDataToScreen()
    }

    private fun populatingDataToScreen() {
        viewModelScope.launch {
            updateState {
                copy(isLoading = true)
            }
            combine(ambassadorPersonalInfoLookUps, ambassadorPersonalInfoPreferences) { lookUps, preferences ->
                Pair(lookUps, preferences)
            }.collect { pair ->
                when {
                    pair.first.isSuccess -> {
                        personalInfoLookupData = pair.first.value()
                        val personalInfoPreferenceData = pair.second.value()

                        /* Set preferred name */
                        updateState { copy(preferredName = personalInfoPreferenceData?.preferredName.orEmpty()) }

                        /* Populating Industry/Occupation dropdown */
                        personalInfoLookupData?.industryOccupationList?.let {
                            val occupationLabelList = it.map { occupation ->
                                occupation.label.toString()
                            }.toMutableList().also { list ->
                                list.add(
                                        INITIAL_OCCUPATION_SELECTION_INDEX,
                                        contentResolver.getString(R.string.AMBASSADOR_ELITE_PREFERENCES_SELECT_TITLE)
                                )
                            }.toList()
                            updateState {
                                copy(occupationList = occupationLabelList)
                            }
                        }
                        val occupationSelection =
                                if (personalInfoPreferenceData?.industryOccupation?.code == null ||
                                    personalInfoPreferenceData.industryOccupation.code == OCCUPATION_NONE_SELECTED
                                ) {
                                    INITIAL_OCCUPATION_SELECTION_INDEX
                                } else {
                                    personalInfoLookupData?.industryOccupationList?.indexOfFirst {
                                        it.code == personalInfoPreferenceData.industryOccupation.code
                                    }?.plus(EXTRA_OCCUPATION_INDEX)
                                }

                        /* Spouse or Partner's Name */
                        updateState {
                            copy(
                                    partnerName = personalInfoPreferenceData?.partner.orEmpty(),
                                    selectedOccupation = occupationSelection
                            )
                        }

                        /* Building initial and existing cached states */
                        initialAmbassadorPersonalInfo = personalInfoPreferenceData
                        existingAmbassadorPersonalInfo = personalInfoPreferenceData

                        updateState {
                            copy(
                                    additionalInfoPetsSubText = composeSummaryText(
                                            summaryList = petsSummaryText(personalInfoPreferenceData?.pets),
                                            isChildren = false
                                    ),
                                    additionalInfoChildrenSubText = composeSummaryText(
                                            summaryList = childrenSummaryText(personalInfoPreferenceData?.children)
                                    ),
                                    isLoading = false
                            )
                        }
                    }

                    pair.first.isError -> {
                        pair.first.getApiError()?.let {
                            sendEvent(PersonalInformationEvent.DisplayErrorEvent(it.message.getOrDefault()))
                        }
                    }
                }
            }
        }
    }

    override fun buildInitialState(): PersonalInformationState {
        return PersonalInformationState()
    }

    fun onFirstNameChanged(name: String) {
        existingAmbassadorPersonalInfo = existingAmbassadorPersonalInfo?.copy(
                preferredName = name
        )
        val isNameValid = isNameValidForOptionalField(name)
        updateState {
            copy(
                    firstNameErrorMsg = when {
                        isNameValid.not() -> nameValidationErrorResourceId(name)
                        else -> null
                    },
                    preferredName = name,
                    isPreferredNameInputValid = isNameValid
            )
        }
        setOccupationType()
    }

    fun onPartnerNameChanged(name: String) {
        existingAmbassadorPersonalInfo = existingAmbassadorPersonalInfo?.copy(
                partner = name
        )
        val isNameValid = isNameValidForOptionalField(name)
        updateState {
            copy(
                    partnerNameErrorMsg = when {
                        isNameValid.not() -> nameValidationErrorResourceId(name)
                        else -> null
                    },
                    partnerName = name,
                    isPreferredNameInputValid = isNameValid
            )
        }
        setOccupationType()
    }

    fun onOccupationSelected(index: Int) {
        updateState { copy(selectedOccupation = index) }
    }

    fun onBackClicked() = sendEvent(PersonalInformationEvent.NavigateBackEvent)

    fun onChildrenClicked() = sendEvent(PersonalInformationEvent.NavigateToAmbassadorChildrenFragment(children))

    fun onPetsClicked() = sendEvent(PersonalInformationEvent.NavigateToAmbassadorPetsFragment(pets))

    /**
     * Detect current UI changes; currently not comparing with initial state.
     */
    fun hasUIChanges(): Boolean {
        copyUpdatedIndustrialOccupation()
        return initialAmbassadorPersonalInfo != existingAmbassadorPersonalInfo
    }

    /*
     * On SaveButton clicked to save the Ambassador Personal Info.
     */
    fun onSaveClicked() {
        copyUpdatedIndustrialOccupation()
        if (initialAmbassadorPersonalInfo != existingAmbassadorPersonalInfo) {
            viewModelScope.launch {
                updateState { copy(isSaveButtonLoading = true) }
                existingAmbassadorPersonalInfo?.let {
                    ambassadorPreferencesRepository.updateAmbassadorPersonalInfoRequest(personalInfoModel = it)
                            .filterTerminalValues().collect { loadingState ->
                                updateState { copy(isSaveButtonLoading = false) }
                                if (loadingState.isSuccess) {
                                    sendEvent(PersonalInformationEvent.ShowSuccessEvent)
                                } else {
                                    sendEvent(
                                            PersonalInformationEvent.DisplayErrorEvent(
                                                    loadingState.getApiError()?.message.orEmpty()
                                            )
                                    )
                                }
                            }
                }
            }
        } else {
            onBackClicked()
        }
        analytics.trackSaveButtonClick()
    }

    fun updatePets(pets: List<AmbassadorPersonalInfoModel.Pet>?) {
        existingAmbassadorPersonalInfo = existingAmbassadorPersonalInfo?.copy(
                pets = pets
        )
        this.pets = pets
        updateState {
            copy(
                    additionalInfoPetsSubText = composeSummaryText(
                            summaryList = petsSummaryText(pets),
                            isChildren = false
                    )
            )
        }
    }

    fun updateChildren(children: List<AmbassadorPersonalInfoModel.Children>?) {
        existingAmbassadorPersonalInfo = existingAmbassadorPersonalInfo?.copy(
                children = children
        )
        this.children = children
        updateState {
            copy(
                    additionalInfoChildrenSubText = composeSummaryText(summaryList = childrenSummaryText(children))
            )
        }
    }

    private fun copyUpdatedIndustrialOccupation() {
        existingAmbassadorPersonalInfo = existingAmbassadorPersonalInfo?.copy(
                industryOccupation = mapSelectedOccupationToIndustrialOccupation(
                        currentState.selectedOccupation
                )
        )
        //intentionally setting empty label since we don't have Selected label at this moment.
        initialAmbassadorPersonalInfo = initialAmbassadorPersonalInfo?.copy(
                industryOccupation = initialAmbassadorPersonalInfo?.industryOccupation?.copy(
                        value = INDUSTRIAL_EMPTY_LABEL
                )
        )
    }

    private fun mapSelectedOccupationToIndustrialOccupation(selectedValue: Int?): AmbassadorPersonalInfoModel.IndustryOccupation? =

            selectedValue.takeUnless {
                it == INITIAL_OCCUPATION_SELECTION_INDEX
            }?.let {
                personalInfoLookupData?.industryOccupationList?.get(
                        it - EXTRA_OCCUPATION_INDEX
                ).let { customerIndustrialOccupation ->
                    //Setting empty since we are not posting Occupation label and to compare cached objects effectively.
                    AmbassadorPersonalInfoModel.IndustryOccupation(
                            INDUSTRIAL_EMPTY_LABEL,
                            customerIndustrialOccupation?.code.orEmpty()
                    )
                }
            }

    /**
     * When both Preferred name and Partner name's are empty clear occupation type.
     */
    private fun setOccupationType() {
        if (currentState.preferredName?.isEmpty() == true && currentState.partnerName?.isEmpty() == true) {
            updateState { copy(selectedOccupation = INITIAL_OCCUPATION_SELECTION_INDEX) }
        }
    }

    private fun composeSummaryText(summaryList: MutableList<String?>, isChildren: Boolean = true): String =
            if (summaryList.any { it?.isNotBlank() == true }) {
                composeBodyText(summaryList)
            } else {
                if (isChildren) {
                    contentResolver.getString(
                            R.string.AMBASSADOR_ELITE_PREFERENCES_PERSONAL_INFO_CHILDREN_SUB_TEXT
                    )
                } else {
                    contentResolver.getString(R.string.AMBASSADOR_ELITE_PREFERENCES_PERSONAL_INFO_PETS_SUB_TITLE)
                }
            }

    /**
     * Building children summary text
     */
    private fun childrenSummaryText(children: List<AmbassadorPersonalInfoModel.Children>?): MutableList<String?> {
        val childrenBodyText = mutableListOf<String?>()
        children?.onEach { it ->
            childrenBodyText += it.name
        }
        return childrenBodyText
    }

    /**
     * Building pets summary text
     */
    private fun petsSummaryText(pets: List<AmbassadorPersonalInfoModel.Pet>?): MutableList<String?> {
        val petsBodyText = mutableListOf<String?>()
        pets?.onEach { it ->
            petsBodyText += it.name
        }
        return petsBodyText
    }
}
