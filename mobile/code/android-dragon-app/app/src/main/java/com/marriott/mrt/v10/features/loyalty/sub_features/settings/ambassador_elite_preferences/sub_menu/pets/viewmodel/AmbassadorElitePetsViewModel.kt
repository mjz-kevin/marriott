package com.marriott.mrt.v10.features.loyalty.sub_features.settings.ambassador_elite_preferences.sub_menu.pets.viewmodel

import androidx.lifecycle.viewModelScope
import com.marriott.mrt.R
import com.marriott.mrt.core.extensions.getOrDefault
import com.marriott.mrt.core.extensions.replace
import com.marriott.mrt.core.logging.TLogger
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.core.vm.MarriottBaseViewModel
import com.marriott.mrt.v10.core.persistence.models.ambassador.AmbassadorPersonalInfoLookUpsModel
import com.marriott.mrt.v10.core.persistence.models.ambassador.AmbassadorPersonalInfoModel
import com.marriott.mrt.v10.core.repositories.ambassador.AmbassadorPreferencesRepository
import com.marriott.mrt.v10.core.repositories.ambassador.observedAmbassadorService
import com.marriott.mrt.v10.core.util.filterTerminalValues
import com.marriott.mrt.v10.features.loyalty.sub_features.settings.ambassador_elite_preferences.base.isNameValidForOptionalField
import com.marriott.mrt.v10.features.loyalty.sub_features.settings.ambassador_elite_preferences.base.nameValidationErrorResourceId
import com.marriott.mrt.v10.features.loyalty.sub_features.settings.ambassador_elite_preferences.sub_menu.pets.viewmodel.adapter_model.AmbassadorElitePetsItem
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * [AmbassadorElitePetsViewModel] ViewModel for the AmbassadorElitePetsFragment
 *
 */
@HiltViewModel
class AmbassadorElitePetsViewModel @Inject constructor(
        private val mrtContentResolver: MRTContentResolver,
        private val analytics: AmbassadorElitePetsAnalytics,
        private val ambassadorPreferencesRepository: AmbassadorPreferencesRepository
) : MarriottBaseViewModel<AmbassadorElitePetsState, AmbassadorElitePetsEvent>(analytics) {

    override fun buildInitialState(): AmbassadorElitePetsState = AmbassadorElitePetsState(isLoading = true)

    companion object {
        const val PETS_INITIAL_INDEX = 0
        const val PET_ONE_INDEX = 0
        const val PET_THREE_INDEX = 2
        const val ADD_PET_MAX_LENGTH = 2
    }

    private var personalInfoLookupData: AmbassadorPersonalInfoLookUpsModel? = null
    private val TAG: String by lazy { AmbassadorElitePetsViewModel::class.java.simpleName }

    /**
     * Fetching Ambassador PersonalInfo Preferences
     */
    private val ambassadorPersonalInfoPreferences =
            ambassadorPreferencesRepository.personalInfoPreference.observedAmbassadorService().filterTerminalValues()

    /**
     * Fetching Ambassador PersonalInfo LookUps
     */
    private val ambassadorPersonalInfoLookUps =
            ambassadorPreferencesRepository.personalInfoLookups.observedAmbassadorService().filterTerminalValues()

    fun initPets(savedPets: List<AmbassadorPersonalInfoModel.Pet>?) {
        /**
         * Calling GQL for getting personalInfo preference and lookups
         */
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
                        populateDataToPets(
                                petTypeLookUpList = personalInfoLookupData?.petTypeList,
                                petOptionsLookUpList = personalInfoLookupData?.petOptions,
                                savedPetsList = savedPets ?: personalInfoPreferenceData?.pets
                        )
                    }

                    pair.first.isError -> {
                        pair.first.getApiError()?.let {
                            sendEvent(AmbassadorElitePetsEvent.ApiFailureEvent(it.message.getOrDefault()))
                        }
                    }
                }
            }
        }
    }

    fun onBackClicked() {
        sendEvent(AmbassadorElitePetsEvent.NavigateBack)
    }

    /**
     * On SaveButton clicked to save the Ambassador Pets Info
     * case 1 :- if pet name is not empty , pet type should be "others" and travel with pet should be "Sometimes"
     * case 2 :- if pet name, pet type and travelWithPets is empty send empty array
     *
     */
    fun onSaveClicked() {
        if (personalInfoLookupData != null) {
            val ambassadorPets: MutableList<AmbassadorPersonalInfoModel.Pet> = mutableListOf()

            currentState.pets.forEachIndexed { _, ambassadorElitePetItem ->
                ambassadorPets.add(
                        createAmbassadorPetInfo(
                                petName = ambassadorElitePetItem.petName,
                                petType = ambassadorElitePetItem.petTypeListSelection,
                                travelWithPet = ambassadorElitePetItem.petTravelsWithYouListSelection
                        )
                )
            }

            sendEvent(AmbassadorElitePetsEvent.SavePetsEvent(ambassadorPets))
            analytics.trackSaveButtonClick()
        }
    }

    /**
     * @param petName user input pet name
     * @param petType user selection from dropdown
     * @param travelWithPet user selection from dropdown
     * if user is not selecting pet type by default we are sending label Others
     * if user is not selecting travelWithPet by default we are sending code NA (label: something)
     */
    private fun createAmbassadorPetInfo(petName: String, petType: Int?, travelWithPet: Int?) =
            AmbassadorPersonalInfoModel.Pet(
                    name = petName,
                    type = if (petType == PETS_INITIAL_INDEX) {
                        null
                    } else {
                        // We have added "Select" to drop down, so lookup position will one minus of dropdown position.
                        mapToAmbassadorPetType(
                                personalInfoLookupData?.petTypeList?.get(petType.getOrDefault(PET_ONE_INDEX).minus(1))
                        )
                    },
                    travelWithPet = if (travelWithPet == PETS_INITIAL_INDEX) {
                        null
                    } else {
                        // We have added "Select" to drop down, so lookup position will one minus of dropdown position.
                        mapToAmbassadorPetTravelPreference(
                                personalInfoLookupData?.petOptions?.get(
                                        travelWithPet.getOrDefault(PET_ONE_INDEX).minus(1)
                                )!!
                        )
                    }
            )

    private fun mapToAmbassadorPetType(petTypeLookup: AmbassadorPersonalInfoLookUpsModel.PetTypeLookup?) =
            petTypeLookup?.let {
                AmbassadorPersonalInfoModel.PetType(
                        code = petTypeLookup.code.orEmpty(),
                        value = petTypeLookup.label.orEmpty()
                )
            }

    private fun mapToAmbassadorPetTravelPreference(petOptionsLookup: AmbassadorPersonalInfoLookUpsModel.PetOptionsLookup) =
            AmbassadorPersonalInfoModel.TravelsWithPet(
                    code = petOptionsLookup.code.orEmpty(),
                    value = petOptionsLookup.label.orEmpty()
            )

    /**
     * @param petTypeLookUpList is using for populating pet type to dropdown
     * @param petOptionsLookUpList is using for populating data to travels with you dropdown
     * @param savedPetsList saved pets list was created to pass between fragments
     */
    private fun populateDataToPets(
            petTypeLookUpList: List<AmbassadorPersonalInfoLookUpsModel.PetTypeLookup>?,
            petOptionsLookUpList: List<AmbassadorPersonalInfoLookUpsModel.PetOptionsLookup>?,
            savedPetsList: List<AmbassadorPersonalInfoModel.Pet>?
    ) {
        val items: MutableList<AmbassadorElitePetsItem> = ArrayList()

        for (petIndex in 1..ADD_PET_MAX_LENGTH) {
            val petTypeList: MutableList<String>? = petTypeLookUpList?.map {
                it.label.toString()
            }?.toMutableList()
            petTypeList?.add(0, mrtContentResolver.getString(R.string.AMBASSADOR_ELITE_PREFERENCES_SELECT_TITLE))

            val petOptionList: MutableList<String>? = petOptionsLookUpList?.map {
                it.label.toString()
            }?.toMutableList()
            petOptionList?.add(0, mrtContentResolver.getString(R.string.AMBASSADOR_ELITE_PREFERENCES_SELECT_TITLE))

            items.add(
                    AmbassadorElitePetsItem(
                            petNameHint = mrtContentResolver.getString(
                                    R.string.AMBASSADOR_ELITE_PREFERENCES_PET_NAME_HINT,
                                    petIndex
                            ),
                            petTypeHint = mrtContentResolver.getString(
                                    R.string.AMBASSADOR_ELITE_PREFERENCES_PET_TYPE_HINT,
                                    petIndex
                            ),
                            petName = getPetName(petIndex, savedPetsList),
                            petTypes = petTypeList,
                            petOptions = petOptionList,
                            petTypeListSelection = getSelectedPetType(petTypeLookUpList, savedPetsList, petIndex) ?: 0,
                            petTravelsWithYouListSelection = getSelectedPetOption(
                                    petOptionsLookUpList,
                                    savedPetsList,
                                    petIndex
                            ) ?: 0
                    )
            )
        }
        updateState {
            copy(pets = items, isLoading = false)
        }

    }

    private fun getSelectedPetType(petTypeLookUpList: List<AmbassadorPersonalInfoLookUpsModel.PetTypeLookup>?, savedPetsList: List<AmbassadorPersonalInfoModel.Pet>?, petIndex: Int): Int? {
        return try {
            petTypeLookUpList?.let {
                if (petIndex - 1 in 0..petTypeLookUpList.lastIndex) {
                    // We have added "Select" to drop down, so adding 1 to position
                    petTypeLookUpList.indexOfFirst { savedPetsList?.get(petIndex - 1)?.type?.code == it.code }.plus(1)
                } else {
                    PETS_INITIAL_INDEX
                }
            } ?: PETS_INITIAL_INDEX
        } catch (exception: IndexOutOfBoundsException) {
            TLogger.e(TAG, exception.message, exception)
            return PETS_INITIAL_INDEX
        }
    }

    private fun getSelectedPetOption(petOptionsLookUpList: List<AmbassadorPersonalInfoLookUpsModel.PetOptionsLookup>?, savedPetsList: List<AmbassadorPersonalInfoModel.Pet>?, petIndex: Int): Int? {
        return try {
            petOptionsLookUpList?.let {
                if (petIndex - 1 in 0..petOptionsLookUpList.lastIndex) {
                    // We have added "Select" to drop down, so adding 1 to position
                    petOptionsLookUpList.indexOfFirst { savedPetsList?.get(petIndex - 1)?.travelWithPet?.code == it.code }.plus(1)
                } else {
                    PETS_INITIAL_INDEX
                }
            } ?: PETS_INITIAL_INDEX
        } catch (exception: IndexOutOfBoundsException) {
            TLogger.e(TAG, exception.message, exception)
            return PETS_INITIAL_INDEX
        }
    }

    private fun getPetName(petIndex: Int, savedPetsList: List<AmbassadorPersonalInfoModel.Pet>?): String {
        return try {
            savedPetsList?.get(petIndex - 1)?.name.orEmpty()
        } catch (exception: IndexOutOfBoundsException) {
            ""
        }
    }

    fun onPetNameChanged(name: String, item: AmbassadorElitePetsItem) {
        val errorMessage = if (isNameValidForOptionalField(name)) {
            null
        } else {
            nameValidationErrorResourceId(name)
        }
        updateState { copy(
                pets = currentState.pets.replace(
                        item, item.copy(
                        petName = name,
                        errorMessage = errorMessage
                ))
        ).validateInputs() }
    }

    private fun AmbassadorElitePetsState.validateInputs(): AmbassadorElitePetsState {
        return copy(
                areAllInputsValid = this.pets.all { it.errorMessage == null }
        )
    }

    fun onPetTypeChanged(index: Int, item: AmbassadorElitePetsItem) {
        updateState {
            copy(pets = pets.replace(item, item.copy(
                    petTypeListSelection = index
            )))
        }
    }

    fun onPetTravelOptionChanged(index: Int, item: AmbassadorElitePetsItem) {
        updateState {
            copy(pets = pets.replace(item, item.copy(
                    petTravelsWithYouListSelection = index
            )))
        }
    }
}
