package com.marriott.mrt.v10.features.loyalty.sub_features.settings.gpc_preferences.view_model

import androidx.lifecycle.viewModelScope
import com.marriott.mrt.R
import com.marriott.mrt.core.extensions.orNull
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.core.vm.MarriottBaseViewModel
import com.marriott.mrt.v10.core.persistence.models.feature_flag.FeatureFlagEntry
import com.marriott.mrt.v10.core.persistence.models.gpc_lookup.GPCLookupsModel
import com.marriott.mrt.v10.core.persistence.models.user.UserInfoModel
import com.marriott.mrt.v10.core.repositories.feature_flag.FeatureFlagRepository
import com.marriott.mrt.v10.core.repositories.gpc_lookups.GPCLookupsRepository
import com.marriott.mrt.v10.core.repositories.gpc_lookups.observeGPCLookup
import com.marriott.mrt.v10.core.repositories.user.UserRepository
import com.marriott.mrt.v10.core.repositories.user.observeUser
import com.marriott.mrt.v10.core.util.filterSuccessfulValues
import com.marriott.mrt.v10.core.util.filterTerminalValues
import com.marriott.mrt.v10.features.loyalty.sub_features.communication_preferences.base.CONSENT_YES
import com.marriott.mrt.v10.features.loyalty.sub_features.communication_preferences.base.getOptedOutPersonalizationModel
import com.marriott.mrt.v10.features.loyalty.sub_features.settings.gpc_preferences.base.GPCViewType
import com.marriott.mrt.v10.features.loyalty.sub_features.settings.gpc_preferences.base.USER_FEATURE_BEVERAGE_ALCOHOLIC_CODE
import com.marriott.mrt.v10.features.loyalty.sub_features.settings.gpc_preferences.base.USER_FEATURE_BEVERAGE_NON_ALCOHOLIC_CODE
import com.marriott.mrt.v10.features.loyalty.sub_features.settings.gpc_preferences.base.USER_FEATURE_DIETARY_CODE
import com.marriott.mrt.v10.features.loyalty.sub_features.settings.gpc_preferences.base.USER_FEATURE_FITNESS_CODE
import com.marriott.mrt.v10.features.loyalty.sub_features.settings.gpc_preferences.base.USER_FEATURE_FOOD_CODE
import com.marriott.mrt.v10.features.loyalty.sub_features.settings.gpc_preferences.base.USER_FEATURE_GOLF_CODE
import com.marriott.mrt.v10.features.loyalty.sub_features.settings.gpc_preferences.base.USER_FEATURE_HOBBIES_CODE
import com.marriott.mrt.v10.features.loyalty.sub_features.settings.gpc_preferences.base.USER_FEATURE_SPA_CODE
import com.marriott.mrt.v10.features.loyalty.sub_features.settings.gpc_preferences.base.loadActivitiesOptions
import com.marriott.mrt.v10.features.loyalty.sub_features.settings.gpc_preferences.base.loadAlcoholOptions
import com.marriott.mrt.v10.features.loyalty.sub_features.settings.gpc_preferences.base.loadDietaryOptions
import com.marriott.mrt.v10.features.loyalty.sub_features.settings.gpc_preferences.base.loadFitnessOptions
import com.marriott.mrt.v10.features.loyalty.sub_features.settings.gpc_preferences.base.loadFoodOptions
import com.marriott.mrt.v10.features.loyalty.sub_features.settings.gpc_preferences.base.loadGolfOptions
import com.marriott.mrt.v10.features.loyalty.sub_features.settings.gpc_preferences.base.loadHobbiesOptions
import com.marriott.mrt.v10.features.loyalty.sub_features.settings.gpc_preferences.base.loadNonAlcoholOptions
import com.marriott.mrt.v10.features.loyalty.sub_features.settings.gpc_preferences.base.loadSpaOptions
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class GPCPreferencesViewModel @Inject constructor(
        val userRepository: UserRepository,
        private val contentResolver: MRTContentResolver,
        private val gpcLookupsRepository: GPCLookupsRepository,
        private val analytics: GPCPreferencesAnalytics,
        private val featureFlagRepository: FeatureFlagRepository,
) : MarriottBaseViewModel<GPCPreferencesState, GPCPreferencesEvent>(analytics) {

    private var isGPC8FeatureEnabled: Boolean = FeatureFlagEntry.MRT_GPC8_FEATURE.defaultValueAsBoolean

    private val userInfo = userRepository.userInfo.observeUser().filterSuccessfulValues()

    private val interestAndHobbiesList: List<GPCPreferencesItem> by lazy {
        listOfNotNull(
                GPCPreferencesItem(
                        labelResId = if (isGPC8FeatureEnabled) R.string.GPC_SPA_TITLE else R.string.GPC_SPA_WELLNESS_TITLE
                ),
                GPCPreferencesItem(
                        labelResId = R.string.GPC_GOLF_TITLE
                ),
                GPCPreferencesItem(
                        labelResId = R.string.GPC_ACTIVITIES_TITLE
                ),
                GPCPreferencesItem(
                        labelResId = R.string.GPC_HOBBIES_TITLE
                ).let {
                    if (isGPC8FeatureEnabled) null else it
                },
                GPCPreferencesItem(
                        labelResId = R.string.GPC_FITNESS_TITLE
                )
        )
    }

    private val foodAndBeveragesList: List<GPCPreferencesItem> by lazy {
        listOf(
                GPCPreferencesItem(
                        labelResId = R.string.GPC_FOOD_TITLE
                ),
                GPCPreferencesItem(
                        labelResId = if (isGPC8FeatureEnabled) R.string.GPC_DIETARY_PREFERENCES_TITLE else R.string.GPC_DIETARY_TITLE
                ),
                GPCPreferencesItem(
                        labelResId = R.string.GPC_BEVERAGE_TITLE
                ),
                GPCPreferencesItem(
                        labelResId = R.string.GPC_ALCO_BEVERAGE_TITLE
                )
        )
    }

    init {
        sendPersonalizationNudgeEventForOptOutUser()
    }

    override fun buildInitialState(): GPCPreferencesState =
            GPCPreferencesState(
                    title = contentResolver.getString(R.string.PROFILE_HEADER_INTERESTS_PASSIONS_PREFERENCES),
                    subTitle = R.string.GPC_DIR_INTEREST_PASSIONS_SUBTITLE
            )

    fun onPickerTileClicked(labelResId: Int) {
        sendEvent(GPCPreferencesEvent.NavigateToSubScreen(labelResId))
    }

    fun onBackClicked() {
        sendEvent(GPCPreferencesEvent.BackEvent)
    }

    /**
     * Set title, sub title and preference list by getting title from SettingsFragment.
     */
    fun getLabel(labelResId: Int) {
        updateState {
            copy(title = contentResolver.getString(labelResId))
        }

        viewModelScope.launch {
            isGPC8FeatureEnabled = featureFlagRepository.isFlagEnabled(FeatureFlagEntry.MRT_GPC8_FEATURE)

            userInfo.collect { userInfoModel ->

                if (labelResId == R.string.PROFILE_HEADER_INTERESTS_PASSIONS_PREFERENCES || labelResId == R.string.PROFILE_HEADER_HOBBIES_PREFERENCES) {
                    updateState {
                        copy(
                                list = interestAndHobbiesList,
                                subTitle = if (isGPC8FeatureEnabled) R.string.GPC_DIR_INTEREST_PASSIONS_SUBTITLE else R.string.GPC_DIR_INTEREST_HOBBIES_SUBTITLE
                        )
                    }
                    buildLookupData(GPCViewType.InterestAndHobbies, userInfoModel, isGPC8FeatureEnabled)
                } else {
                    updateState {
                        copy(
                                list = foodAndBeveragesList,
                                subTitle = if (isGPC8FeatureEnabled) R.string.GPC_DIR_FOOD_BEVERAGE_GPC8_SUBTITLE else R.string.GPC_DIR_FOOD_BEVERAGE_SUBTITLE
                        )
                    }
                    buildLookupData(GPCViewType.FoodAndBeverage, userInfoModel, isGPC8FeatureEnabled)
                }
                analytics.trackPageState(labelResId)
            }
        }
    }

    private fun sendPersonalizationNudgeEventForOptOutUser() {
        viewModelScope.launch {
            userInfo.firstOrNull()?.let {
                it.getOptedOutPersonalizationModel()?.let { featureModel ->
                    if (featureModel.value == CONSENT_YES) {
                        sendEvent(GPCPreferencesEvent.NavigateToOptOutPersonalizationNudgeDialog)
                    }
                }
            }
        }
    }

    private fun updateFoodAndBeverageTile(userInfoModel: UserInfoModel, lookupList: List<GPCLookupsModel>, isGPC8FFEnabled: Boolean) {
        /**
         * foodModel List favorites food types ex: Chicken, Pizza
         * dietaryModel List of dietary preferences ex: Low Sugar, No Eggs
         * alcoholModel List of alcoholic beverages ex: Beer, Vodka
         * nonAlcoholModel List of non alcoholic beverages ex: Juice, Milk
         */

        val foodModel = lookupList.loadFoodOptions(isGPC8FFEnabled)
        val dietaryModel = lookupList.loadDietaryOptions(isGPC8FFEnabled)
        val alcoholModel = lookupList.loadAlcoholOptions(isGPC8FFEnabled)
        val nonAlcoholModel = lookupList.loadNonAlcoholOptions(isGPC8FFEnabled)

        val list = currentState.list.map {
            when (it.labelResId) {
                R.string.GPC_FOOD_TITLE ->  it.copy(
                        bodyText = buildBodyDescription(
                                    userInfoModel,
                                    USER_FEATURE_FOOD_CODE,
                                    foodModel
                            )
                    )

                R.string.GPC_DIETARY_PREFERENCES_TITLE, R.string.GPC_DIETARY_TITLE ->  it.copy(
                        bodyText = buildBodyDescription(
                                    userInfoModel,
                                    USER_FEATURE_DIETARY_CODE,
                                    dietaryModel
                            )
                    )
                R.string.GPC_BEVERAGE_TITLE ->  it.copy(
                        bodyText = buildBodyDescription(
                                    userInfoModel,
                                    USER_FEATURE_BEVERAGE_NON_ALCOHOLIC_CODE,
                                    nonAlcoholModel
                            )
                    )

                R.string.GPC_ALCO_BEVERAGE_TITLE ->  it.copy(
                        bodyText = buildBodyDescription(
                                    userInfoModel,
                                    USER_FEATURE_BEVERAGE_ALCOHOLIC_CODE,
                                    alcoholModel
                            )
                    )
                else -> it
            }
        }
        updateState {
            copy(list = list)
        }
    }

    private fun updateInterestAndHobbiesTile(userInfoModel: UserInfoModel, lookupList: List<GPCLookupsModel>, isGPC8FFEnabled: Boolean) {
        /**
         * activitiesModel List of activities preferences ex: Reading, Bird Watching
         * hobbiesModel List of hobbies preferences ex:Baking, Cooking
         * fitnessModel List of fitness preferences ex: Hiking
         * spaModel List of spa options ex: Enthusiast, Casual
         * golfModel List of golf options ex: Enthusiast, Casual
         */

        val activitiesModel = lookupList.loadActivitiesOptions(isGPC8FFEnabled)
        val hobbiesModel = lookupList.loadHobbiesOptions()
        val fitnessModel = lookupList.loadFitnessOptions(isGPC8FFEnabled)
        val spaModel = lookupList.loadSpaOptions(isGPC8FFEnabled)
        val golfModel = lookupList.loadGolfOptions(isGPC8FFEnabled)

        val list = currentState.list.map {
            when (it.labelResId) {
                R.string.GPC_SPA_TITLE, R.string.GPC_SPA_WELLNESS_TITLE -> it.copy(
                        bodyText = buildBodyDescription(
                                userInfoModel,
                                USER_FEATURE_SPA_CODE,
                                spaModel
                        )
                )

                R.string.GPC_GOLF_TITLE ->  it.copy(
                        bodyText = buildBodyDescription(
                                    userInfoModel,
                                    USER_FEATURE_GOLF_CODE,
                                    golfModel
                            )
                    )

                R.string.GPC_ACTIVITIES_TITLE ->  it.copy(
                        bodyText = buildBodyDescription(
                                    userInfoModel,
                                    USER_FEATURE_HOBBIES_CODE,
                                    activitiesModel
                            )
                    )

                R.string.GPC_HOBBIES_TITLE ->  it.copy(
                        bodyText = buildBodyDescription(
                                    userInfoModel,
                                    USER_FEATURE_HOBBIES_CODE,
                                    hobbiesModel
                            )
                    )

                R.string.GPC_FITNESS_TITLE ->  it.copy(
                        bodyText = buildBodyDescription(
                                    userInfoModel,
                                    USER_FEATURE_FITNESS_CODE,
                                    fitnessModel
                            )
                    )
                else -> it
            }
        }
        updateState {
            copy(list = list)
        }
    }

    private fun buildBodyDescription(
            userInfoModel: UserInfoModel,
            userSelectedFeatureCode: String,
            lookupsModel: GPCLookupsModel?
    ): String? {
        val selectedFeatureModel =
                userInfoModel.featuresByGroup?.preferencesFeatures?.find { featureModel ->
                    featureModel.feature?.code?.contains(
                            userSelectedFeatureCode,
                            ignoreCase = true
                    ) == true

                }
        var dataItemLabelList = mutableListOf<String>()
        if (selectedFeatureModel != null) {
            val isAlertType = userSelectedFeatureCode.equals("alerts", ignoreCase = true)
            val selectedFeatureModelList = selectedFeatureModel.value?.split(
                    if (isAlertType) ";" else ":"
            )
            dataItemLabelList = getLabelList(selectedFeatureModelList, lookupsModel)
        }
        return dataItemLabelList.joinToString().orNull()
    }

    private fun getLabelList(selectedFeatureModelList: List<String>?, lookupsModel: GPCLookupsModel?): MutableList<String> {
        val dataItemLabelList = mutableListOf<String>()
        selectedFeatureModelList?.forEach { selectedCode ->
            lookupsModel?.dataItem?.forEach { dataItem ->
                if (dataItem.code == selectedCode) {
                    dataItemLabelList.add(dataItem.label.orEmpty())
                }
            }
        }
        return dataItemLabelList
    }

    private fun buildLookupData(gpcLookupType: GPCViewType, userInfoModel: UserInfoModel, isGPC8FeatureEnabled: Boolean) {
        viewModelScope.launch {
            gpcLookupsRepository.loadGPCLookups(
                    gpcLookupType
            ).observeGPCLookup().filterTerminalValues().first().let {
                if (it.isSuccess) {
                    it.value()?.let { lookupList ->
                        when (gpcLookupType) {
                            GPCViewType.InterestAndHobbies -> updateInterestAndHobbiesTile(
                                    userInfoModel,
                                    lookupList,
                                    isGPC8FeatureEnabled
                            )

                            GPCViewType.FoodAndBeverage -> updateFoodAndBeverageTile(
                                    userInfoModel,
                                    lookupList,
                                    isGPC8FeatureEnabled
                            )

                            else -> {
                                // no-op
                            }
                        }
                    }
                } else {
                    sendEvent(GPCPreferencesEvent.ShowErrorEvent(it.getApiError()?.message.orEmpty()))
                }
            }
        }
    }
}
