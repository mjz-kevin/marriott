package com.marriott.mrt.v10.features.loyalty.sub_features.settings.gpc_preferences.sub_screen.grid_component.view_model

import androidx.annotation.StringRes
import androidx.lifecycle.viewModelScope
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.ConsumerFeatureTypes
import com.marriott.mrt.core.extensions.getOrDefault
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.core.vm.MarriottBaseViewModel
import com.marriott.mrt.v10.core.persistence.models.feature_flag.FeatureFlagEntry
import com.marriott.mrt.v10.core.persistence.models.gpc_lookup.DataItems
import com.marriott.mrt.v10.core.persistence.models.gpc_lookup.GPCLookupsModel
import com.marriott.mrt.v10.core.repositories.feature_flag.FeatureFlagRepository
import com.marriott.mrt.v10.core.repositories.gpc_lookups.GPCLookupsRepository
import com.marriott.mrt.v10.core.repositories.gpc_lookups.observeGPCLookup
import com.marriott.mrt.v10.core.repositories.user.CustomerFeatureInput
import com.marriott.mrt.v10.core.repositories.user.UserRepository
import com.marriott.mrt.v10.core.repositories.user.observeUser
import com.marriott.mrt.v10.core.util.filterSuccessfulValues
import com.marriott.mrt.v10.core.util.filterTerminalValues
import com.marriott.mrt.v10.features.loyalty.sub_features.settings.gpc_preferences.base.GPCViewType
import com.marriott.mrt.v10.features.loyalty.sub_features.settings.gpc_preferences.base.USER_FEATURE_BEVERAGE_ALCOHOLIC_CODE
import com.marriott.mrt.v10.features.loyalty.sub_features.settings.gpc_preferences.base.USER_FEATURE_BEVERAGE_NON_ALCOHOLIC_CODE
import com.marriott.mrt.v10.features.loyalty.sub_features.settings.gpc_preferences.base.USER_FEATURE_DIETARY_CODE
import com.marriott.mrt.v10.features.loyalty.sub_features.settings.gpc_preferences.base.USER_FEATURE_FITNESS_CODE
import com.marriott.mrt.v10.features.loyalty.sub_features.settings.gpc_preferences.base.USER_FEATURE_FOOD_CODE
import com.marriott.mrt.v10.features.loyalty.sub_features.settings.gpc_preferences.base.USER_FEATURE_HOBBIES_CODE
import com.marriott.mrt.v10.features.loyalty.sub_features.settings.gpc_preferences.base.loadActivitiesOptions
import com.marriott.mrt.v10.features.loyalty.sub_features.settings.gpc_preferences.base.loadAlcoholOptions
import com.marriott.mrt.v10.features.loyalty.sub_features.settings.gpc_preferences.base.loadDietaryOptions
import com.marriott.mrt.v10.features.loyalty.sub_features.settings.gpc_preferences.base.loadFitnessOptions
import com.marriott.mrt.v10.features.loyalty.sub_features.settings.gpc_preferences.base.loadFoodOptions
import com.marriott.mrt.v10.features.loyalty.sub_features.settings.gpc_preferences.base.loadHobbiesOptions
import com.marriott.mrt.v10.features.loyalty.sub_features.settings.gpc_preferences.base.loadNonAlcoholOptions
import com.marriott.mrt.v10.features.loyalty.sub_features.settings.gpc_preferences.view_model.GPCPreferencesAnalytics
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class GPCPreferencesGridViewModel @Inject constructor(
        private val gpcLookupsRepository: GPCLookupsRepository,
        private val userInfoRepository: UserRepository,
        private val contentResolver: MRTContentResolver,
        private val featureFlagRepository: FeatureFlagRepository,
        private val analytics: GPCPreferencesAnalytics,
) : MarriottBaseViewModel<GPCPreferencesGridItemState, GPCPreferencesGridItemEvents>() {

    private var isGPC8FeatureEnabled: Boolean = FeatureFlagEntry.MRT_GPC8_FEATURE.defaultValueAsBoolean

    private val userInfoModelCall = viewModelScope.async {
        userInfoRepository.userInfo.observeUser().filterSuccessfulValues()
    }

    private val gpcLookups: MutableList<GPCLookupsModel> by lazy { mutableListOf() }
    private var initialSelectedPreferences: Pair<String, List<String>>? = null

    override fun buildInitialState() = GPCPreferencesGridItemState()

    /**
     * Here creating the `gridListItems` as per checking with
     * @param titleResId
     * coming from
     * @see GPCPreferencesFragment
     */
    fun buildScreenDetails(
            @StringRes titleResId: Int
    ) {
        if (currentState.list.isNotEmpty()) {
            return
        }

        viewModelScope.launch {
            isGPC8FeatureEnabled = featureFlagRepository.isFlagEnabled(FeatureFlagEntry.MRT_GPC8_FEATURE)

            gpcLookupsRepository.loadGPCLookups(
                    GPCViewType.PreferenceGrid
            ).observeGPCLookup().filterTerminalValues().first().let {
                if (it.isSuccess) {
                    it.value()?.let { lookupList ->
                        gpcLookups.addAll(lookupList)

                        when (titleResId) {
                            R.string.GPC_ACTIVITIES_TITLE -> {
                                fetchAndUpdateActivitiesList(lookupList, titleResId)
                            }

                            R.string.GPC_HOBBIES_TITLE -> {
                                fetchAndUpdateHobbiesList(lookupList, titleResId)
                            }

                            R.string.GPC_FITNESS_TITLE -> {
                                fetchAndUpdateFitnessList(lookupList, titleResId)
                            }

                            R.string.GPC_FOOD_TITLE -> {
                                fetchAndUpdateFoodList(lookupList, titleResId)
                            }

                            R.string.GPC_DIETARY_TITLE, R.string.GPC_DIETARY_PREFERENCES_TITLE -> {
                                fetchAndUpdateDietaryList(lookupList, titleResId)
                            }

                            R.string.GPC_BEVERAGE_TITLE -> {
                                fetchAndUpdateBeveragesList(lookupList, titleResId)
                            }

                            R.string.GPC_ALCO_BEVERAGE_TITLE -> {
                                fetchAndUpdateAlcoholList(lookupList, titleResId)
                            }
                        }
                    }
                    initialSelectedPreferences = fetchingMultipleSelectedPreferences()
                } else {
                    sendEvent(GPCPreferencesGridItemEvents.ShowErrorEvent(it.getApiError()?.message.orEmpty()))
                }
            }
        }
        analytics.trackPageState(titleResId)
    }

    fun onTileItemSelected(item: GPCPreferencesGridTileItem) {
        updateState {
            copy(list = list.map {
                if (item == it) {
                    it.copy(isOptIn = !item.isOptIn)
                } else it
            })
        }
    }

    private suspend fun GPCPreferencesGridViewModel.fetchAndUpdateAlcoholList(lookupList: List<GPCLookupsModel>, titleResId: Int) {
        val alcoholList = lookupList.loadAlcoholOptions(
                isGPC8FeatureEnabled
        )?.dataItem?.map { dataItems ->
            findSelectedItem(dataItems, USER_FEATURE_BEVERAGE_ALCOHOLIC_CODE)
        }
        updateState(
                titleResId = titleResId,
                subTitleResId = R.string.GPC_ALCO_BEVERAGE_SUB_TITLE,
                gpcPreferencesGridTileList = alcoholList.orEmpty()
        )
    }

    private suspend fun GPCPreferencesGridViewModel.fetchAndUpdateBeveragesList(lookupList: List<GPCLookupsModel>, titleResId: Int) {
        val beveragesList = lookupList.loadNonAlcoholOptions(
                isGPC8FeatureEnabled
        )?.dataItem?.map { dataItems ->
            findSelectedItem(dataItems, USER_FEATURE_BEVERAGE_NON_ALCOHOLIC_CODE)
        }
        updateState(
                titleResId = titleResId,
                subTitleResId = R.string.GPC_BEVERAGE_SUB_TITLE,
                gpcPreferencesGridTileList = beveragesList.orEmpty()
        )
    }

    private suspend fun GPCPreferencesGridViewModel.fetchAndUpdateDietaryList(lookupList: List<GPCLookupsModel>, titleResId: Int) {
        val dietaryList = lookupList.loadDietaryOptions(
                isGPC8FeatureEnabled
        )?.dataItem?.map { dataItems ->
            findSelectedItem(dataItems, USER_FEATURE_DIETARY_CODE)
        }
        updateState(
                titleResId = titleResId,
                subTitleResId = R.string.GPC_DIETARY_SUB_TITLE,
                gpcPreferencesGridTileList = dietaryList.orEmpty()
        )
    }

    private suspend fun GPCPreferencesGridViewModel.fetchAndUpdateFoodList(lookupList: List<GPCLookupsModel>, titleResId: Int) {
        val foodList = lookupList.loadFoodOptions(isGPC8FeatureEnabled)?.dataItem?.map { dataItems ->
            findSelectedItem(dataItems, USER_FEATURE_FOOD_CODE)
        }
        updateState(
                titleResId = titleResId,
                subTitleResId = R.string.GPC_FOOD_SUB_TITLE,
                gpcPreferencesGridTileList = foodList.orEmpty()
        )
    }

    private suspend fun GPCPreferencesGridViewModel.fetchAndUpdateFitnessList(lookupList: List<GPCLookupsModel>, titleResId: Int) {
        val fitnessList = lookupList.loadFitnessOptions(
                isGPC8FeatureEnabled
        )?.dataItem?.map { dataItems ->
            findSelectedItem(dataItems, USER_FEATURE_FITNESS_CODE)
        }
        updateState(
                titleResId = titleResId,
                subTitleResId = R.string.GPC_FITNESS_GPC8_SUB_TITLE,
                gpcPreferencesGridTileList = fitnessList.orEmpty()
        )
    }

    private suspend fun GPCPreferencesGridViewModel.fetchAndUpdateHobbiesList(lookupList: List<GPCLookupsModel>, titleResId: Int) {
        val hobbiesList = lookupList.loadHobbiesOptions()?.dataItem?.map { dataItems ->
            findSelectedItem(dataItems, USER_FEATURE_HOBBIES_CODE)
        }
        updateState(
                titleResId = titleResId,
                subTitleResId = R.string.GPC_HOBBIES_SUB_TITLE,
                gpcPreferencesGridTileList = hobbiesList.orEmpty()
        )
    }

    private suspend fun GPCPreferencesGridViewModel.fetchAndUpdateActivitiesList(lookupList: List<GPCLookupsModel>, titleResId: Int) {
        val activitiesList = lookupList.loadActivitiesOptions(
                isGPC8FeatureEnabled
        )?.dataItem?.map { dataItems ->
            findSelectedItem(dataItems, USER_FEATURE_HOBBIES_CODE)
        }
        updateState(
                titleResId = titleResId,
                subTitleResId = R.string.GPC_ACTIVITIES_GPC8_SUB_TITLE,
                gpcPreferencesGridTileList = activitiesList.orEmpty()
        )
    }

    /**
     * On BackButton clicked to navigate back
     */
    fun onBackClicked() {
        sendEvent(GPCPreferencesGridItemEvents.BackEvents)
    }

    /**
     * On SaveButton clicked to save the GPC Preferences
     */
    fun onSaveButtonClicked() {
        viewModelScope.launch {
            if (currentState.list.isNotEmpty()) {
                val selectedPreference = fetchingMultipleSelectedPreferences()
                if (initialSelectedPreferences?.equals(selectedPreference) == true) {
                    sendEvent(GPCPreferencesGridItemEvents.BackEvents)
                } else {
                    selectedPreference
                            ?.also { pair ->
                                updateState { copy(isSaveButtonLoading = true) }
                                /**
                                 * DIETARY_CODE value should be separated by ; separator and other CODE's value should be
                                 * separated by : separator
                                 */
                                val lovValue = if (pair.first.equals(USER_FEATURE_DIETARY_CODE, ignoreCase = true)) {
                                    pair.second.joinToString(";")
                                } else {
                                    pair.second.joinToString(":")
                                }
                                // DESC value's should be separated by :| separator
                                val descValue = pair.second.joinToString(":|")

                                val lovCode = pair.first
                                //Below line prepares DESC codes by replacing "_LOV" with "_DESC"
                                val descCode = pair.first.replace("_LOV", "_DESC")

                                val listOfFeatureInput = getFeatureInputList(lovValue, lovCode, descValue, descCode)

                                updateCustomerFeatures(listOfFeatureInput)
                            }

                    currentState.titleResId?.let { analytics.trackSaveButtonCLick(it) }
                }
            }
        }
    }

    private suspend fun updateCustomerFeatures(listOfFeatureInput: List<CustomerFeatureInput>) {
        userInfoRepository.updateCustomerFeatures(listOfFeatureInput).filterTerminalValues()
                .first()
                .let { loadingState ->
                    if (loadingState.isSuccess) {
                        sendEvent(
                                GPCPreferencesGridItemEvents.ShowSuccessEvent(
                                        contentResolver.getString(R.string.OTP_MANAGE_PROFILE_SUCCESS_HEADER_TEXT) + "\n" + contentResolver.getString(R.string.OTP_MANAGE_PROFILE_SUCCESS_DETAIL_TEXT)
                                )
                        )
                    } else {
                        sendEvent(
                                GPCPreferencesGridItemEvents.ShowErrorEvent(
                                        loadingState.getApiError()?.message
                                )
                        )
                    }
                    updateState {
                        copy(isSaveButtonLoading = false)
                    }
                }
    }

    /**
     * Method Prepares Input List to be updated to API
     */
    private fun getFeatureInputList(
            lovValue: String?,
            lovCode: String?,
            descValue: String,
            descCode: String?
    ): List<CustomerFeatureInput> {
        val lovCustomerFeatureInput = CustomerFeatureInput(
                value = lovValue.getOrDefault(),
                code = lovCode.getOrDefault()
        )
        var descCustomerFeatureInput: CustomerFeatureInput? = null
        // No need to send *_DESC for ALERTS, below logic filters out
        if (lovCode != descCode) {
            descCustomerFeatureInput = CustomerFeatureInput(value = descValue.getOrDefault(), code = descCode.getOrDefault())
        }

        return if (descCustomerFeatureInput == null) {
            listOf(lovCustomerFeatureInput)
        } else {
            listOf(lovCustomerFeatureInput, descCustomerFeatureInput)
        }
    }

    private suspend fun findSelectedItem(dataItems: DataItems, selectedCode: String): GPCPreferencesGridTileItem {
        val userInfoModel = userInfoModelCall.await().first()
        val toggleSelected = userInfoModel.featuresByGroup?.preferencesFeatures?.find {
            it.feature?.code.equals(selectedCode)
        }.let { featureModel ->
            featureModel?.value?.split(
                    if (selectedCode.equals(USER_FEATURE_DIETARY_CODE, ignoreCase = true)) ";" else ":"
            )?.firstOrNull { selectedCode ->
                dataItems.code.equals(selectedCode, ignoreCase = true)
            }.let {
                !it.isNullOrBlank()
            }
        }

        return GPCPreferencesGridTileItem(labelTile = dataItems.label.getOrDefault(), isOptIn = toggleSelected)

    }

    /**
     * fetching all selected preferences by filtering the List using
     * @see GPCPreferencesGridTileItem.isOptedIn
     */
    private suspend fun fetchingMultipleSelectedPreferences() = currentState.list.filter { it.isOptIn }
            .map { it.labelTile }.let {
                when (currentState.titleResId) {
                    R.string.GPC_ACTIVITIES_TITLE ->
                        getActivitiesPreferences(it)

                    R.string.GPC_HOBBIES_TITLE ->
                        getHobbiesPreferences(it)

                    R.string.GPC_FITNESS_TITLE ->
                        getFitnessPreferences(it)

                    R.string.GPC_FOOD_TITLE ->
                        getFoodPreferences(it)

                    R.string.GPC_DIETARY_TITLE, R.string.GPC_DIETARY_PREFERENCES_TITLE ->
                        getDietaryPreferences(it)

                    R.string.GPC_BEVERAGE_TITLE ->
                        getNonAlcoholicBeveragesPreferences(it)

                    R.string.GPC_ALCO_BEVERAGE_TITLE ->
                        getAlcoholicBeveragesPreferences(it)

                    else -> {
                        null
                    }
                }
            }

    private suspend fun getAlcoholicBeveragesPreferences(it: List<String>) =
            getSelectedPreferencesFor(
                    preferenceCode = ConsumerFeatureTypes.BEVERAGE_ALCOHOLIC_LOV.rawValue,
                    selectedPreferences = it,
                    remotePreferences = gpcLookups.loadAlcoholOptions(
                            isGPC8FeatureEnabled
                    )?.dataItem.orEmpty()
            )

    private suspend fun getNonAlcoholicBeveragesPreferences(it: List<String>) =
            getSelectedPreferencesFor(
                    preferenceCode = ConsumerFeatureTypes.BEVERAGE_NON_ALCOHOLIC_LOV.rawValue,
                    selectedPreferences = it,
                    remotePreferences = gpcLookups.loadNonAlcoholOptions(
                            isGPC8FeatureEnabled
                    )?.dataItem.orEmpty()
            )

    private suspend fun getDietaryPreferences(it: List<String>) =
            getSelectedPreferencesFor(
                    preferenceCode = ConsumerFeatureTypes.ALERTS.rawValue,
                    selectedPreferences = it,
                    remotePreferences = gpcLookups.loadDietaryOptions(
                            isGPC8FeatureEnabled
                    )?.dataItem.orEmpty()
            )

    private suspend fun getFoodPreferences(it: List<String>) =
            getSelectedPreferencesFor(
                    preferenceCode = ConsumerFeatureTypes.FOOD_LOV.rawValue,
                    selectedPreferences = it,
                    remotePreferences = gpcLookups.loadFoodOptions(isGPC8FeatureEnabled)?.dataItem.orEmpty()
            )

    private suspend fun getFitnessPreferences(it: List<String>) =
            getSelectedPreferencesFor(
                    preferenceCode = ConsumerFeatureTypes.FITNESS_LOV.rawValue,
                    selectedPreferences = it,
                    remotePreferences = gpcLookups.loadFitnessOptions(
                            isGPC8FeatureEnabled
                    )?.dataItem.orEmpty()
            )

    private suspend fun getHobbiesPreferences(it: List<String>) =
            getSelectedPreferencesFor(
                    preferenceCode = ConsumerFeatureTypes.INTERESTS_AND_HOBBIES_LOV.rawValue,
                    selectedPreferences = it,
                    remotePreferences = gpcLookups.loadHobbiesOptions()?.dataItem.orEmpty()
            )

    private suspend fun getActivitiesPreferences(it: List<String>) =
            getSelectedPreferencesFor(
                    preferenceCode = ConsumerFeatureTypes.INTERESTS_AND_HOBBIES_LOV.rawValue,
                    selectedPreferences = it,
                    remotePreferences = gpcLookups.loadActivitiesOptions(
                            isGPC8FeatureEnabled
                    )?.dataItem.orEmpty()
            )

    /**
     * Returns the selected preferences that are still available from remote source.
     *
     * If user selects any preferences that are not available from remote, those preferences will
     * not be returned.
     *
     * This function is used to build the request body for saving the selected preference.
     *
     * @param preferenceCode the group code that the preferences are assigned to
     * @param selectedPreferences the selected preferences from the user
     * @param remotePreferences the list of all preferences from the remote source
     *
     * @return the filtered selected preferences that are supported from remote
     */
    private suspend fun getSelectedPreferencesFor(
            preferenceCode: String,
            selectedPreferences: List<String>,
            remotePreferences: List<DataItems>,
    ): Pair<String, List<String>> {
        val filteredSelectedPreferences: MutableList<String> = mutableListOf<String>().apply {
            selectedPreferences.forEach { selectedPreference ->
                remotePreferences.firstOrNull { remotePreference ->
                    selectedPreference.equals(remotePreference.label, ignoreCase = true)
                }?.let { remotePreference ->
                    add(remotePreference.code)
                }
            }
        }

        val titleResId = currentState.titleResId
        val shouldAppendActivitiesHobbiesPreferences =
                isGPC8FeatureEnabled.not() && (titleResId == R.string.GPC_ACTIVITIES_TITLE || titleResId == R.string.GPC_HOBBIES_TITLE)

        return if (shouldAppendActivitiesHobbiesPreferences) {
            // Appending selected preferences for activities and hobbies into a singular response body
            // is a limitation of GPC3 (pre-GPC8). This code block and subsequent calls shall
            // be removed when GPC8 is 100% rolled out and we no longer need the GPC8 feature flag
            Pair(preferenceCode, filteredSelectedPreferences.plus(findActivitiesHobbiesSelectedPref()).distinct())
        } else {
            Pair(preferenceCode, filteredSelectedPreferences)
        }
    }

    /**
     * Update the state by passing
     * @param titleResId
     * @param subTitleResId
     * @param gpcPreferencesGridTileList
     */
    private fun updateState(
            titleResId: Int,
            subTitleResId: Int,
            gpcPreferencesGridTileList: List<GPCPreferencesGridTileItem>
    ) {
        updateState {
            copy(
                    titleResId = titleResId,
                    subTitleResId = subTitleResId,
                    list = gpcPreferencesGridTileList,
                    isGPC8FeatureEnabled = isGPC8FeatureEnabled
            )
        }
    }

    /**
     * Implementation note:
     * Activities and Hobbies preferences clubbed together by API hence we need to remember codes.
     * Rol of this function is to get the codes of Hobbies if you selected Activities vice versa.
     * Let's say if we selected ACTIVITIES preference then we need to get HOBBIES preferences and while updating remote we need to pass both Activities + Hobbies
     */
    private suspend fun findActivitiesHobbiesSelectedPref(): List<String> {
        val dataItem = when (currentState.titleResId) {
            R.string.GPC_ACTIVITIES_TITLE -> {
                gpcLookups.loadHobbiesOptions()
            }

            R.string.GPC_HOBBIES_TITLE -> {
                gpcLookups.loadActivitiesOptions(isGPC8FeatureEnabled)
            }

            else -> return emptyList()
        }

        val userInfoModel = userInfoModelCall.await().first()

        val selectedCodes = userInfoModel.featuresByGroup?.preferencesFeatures?.find {
            it.feature?.code.equals(USER_FEATURE_HOBBIES_CODE)
        }?.value?.split(":")

        return selectedCodes?.filter { selectedCode ->
            dataItem?.dataItem?.find {
                it.code.equals(selectedCode, ignoreCase = true)
            }?.code?.isNotEmpty() ?: false
        } ?: emptyList()
    }

}
