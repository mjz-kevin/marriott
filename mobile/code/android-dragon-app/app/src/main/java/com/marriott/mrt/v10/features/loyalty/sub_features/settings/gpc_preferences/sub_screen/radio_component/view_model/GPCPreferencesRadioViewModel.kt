package com.marriott.mrt.v10.features.loyalty.sub_features.settings.gpc_preferences.sub_screen.radio_component.view_model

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
import com.marriott.mrt.v10.core.util.CityUtils.Companion.CHINA_COUNTRY_CODE
import com.marriott.mrt.v10.core.util.filterSuccessfulValues
import com.marriott.mrt.v10.core.util.filterTerminalValues
import com.marriott.mrt.v10.features.loyalty.sub_features.settings.gpc_preferences.base.*
import com.marriott.mrt.v10.features.loyalty.sub_features.settings.gpc_preferences.base.GPCViewType.*
import com.marriott.mrt.v10.features.loyalty.sub_features.settings.gpc_preferences.view_model.GPCPreferencesAnalytics
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

private const val FEATURE_BILLING_PREFERENCE_CODE_FAPIAO_TYPE = "FAP"

@HiltViewModel
class GPCPreferencesRadioViewModel @Inject constructor(
        private val gpcLookupsRepository: GPCLookupsRepository,
        private val userInfoRepository: UserRepository,
        private val contentResolver: MRTContentResolver,
        private val analytics: GPCPreferencesAnalytics,
        private val featureFlagRepository: FeatureFlagRepository
) : MarriottBaseViewModel<GPCPreferencesRadioItemState, GPCPreferencesRadioItemEvents>() {

    private var isGPC8FeatureEnabled: Boolean =
            FeatureFlagEntry.MRT_GPC8_FEATURE.defaultValueAsBoolean
    private var hasUserSelected: Boolean = false
    private var viewType: GPCViewType = PreferenceRadio

    private val userInfoModelCall = viewModelScope.async {
        userInfoRepository.userInfo.observeUser().filterSuccessfulValues()
    }

    private val gpcLookups: MutableList<GPCLookupsModel> by lazy { mutableListOf() }

    override fun buildInitialState() = GPCPreferencesRadioItemState()

    fun onGpcPreferencesRadioTileSelected(item: GPCPreferencesRadioItem) {
        hasUserSelected = true
        updateState {
            copy(
                    list = list.map {
                        if (item == it) {
                            it.copy(buttonSelected = true)
                        } else {
                            it.copy(buttonSelected = false)
                        }
                    }
            )
        }
    }

    /**
     * Here creating the `gridListItems` as per checking with
     * @param titleResId
     * coming from
     * @see GPCPreferencesFragment
     */
    fun buildScreenDetails(
            @StringRes titleResId: Int,
    ) {
        if (currentState.list.isNotEmpty()) {
            return
        }

        viewModelScope.launch {
            isGPC8FeatureEnabled =
                    featureFlagRepository.isFlagEnabled(FeatureFlagEntry.MRT_GPC8_FEATURE)
            viewType = when(titleResId) {
                R.string.FOLIO_DELIVERY_MENU_ITEM -> PreferenceRadioFolio
                else -> PreferenceRadio
            }

            gpcLookupsRepository.loadGPCLookups(viewType).observeGPCLookup()
                    .filterTerminalValues().first().let {
                        if (it.isSuccess) {
                            it.value()?.let { lookupList ->
                                gpcLookups.addAll(lookupList)

                                val spaAndWellnessList = lookupList.loadSpaOptions(
                                        isGPC8FeatureEnabled
                                )?.dataItem?.map { dataItems ->
                                    findSelectedItem(dataItems, USER_FEATURE_SPA_CODE)
                                }

                                val golfList = lookupList.loadGolfOptions(
                                        isGPC8FeatureEnabled
                                )?.dataItem?.map { dataItems ->
                                    findSelectedItem(dataItems, USER_FEATURE_GOLF_CODE)
                                }

                                val isChineseUser = userInfoModelCall.await()
                                        .first().addresses.firstOrNull()?.countryCode.equals(
                                                CHINA_COUNTRY_CODE
                                        )
                                val folioList =
                                        lookupList.loadFolioOptions()?.dataItem?.filter { it.code != FEATURE_BILLING_PREFERENCE_CODE_FAPIAO_TYPE || isChineseUser }
                                                ?.map { dataItems ->
                                                    findSelectedItem(
                                                            dataItems,
                                                            FEATURE_BILLING_PREFERENCE_CODE
                                                    )
                                                }

                                when (titleResId) {
                                    R.string.GPC_SPA_TITLE -> {
                                        updateState(
                                                titleResId = titleResId,
                                                subTitleResId = R.string.GPC_SPA_GPC8_SUB_TITLE,
                                                gpcPreferencesRadioItemList = spaAndWellnessList.orEmpty()
                                        )
                                    }

                                    R.string.GPC_SPA_WELLNESS_TITLE -> {
                                        updateState(
                                                titleResId = titleResId,
                                                subTitleResId = R.string.GPC_SPA_SUB_TITLE,
                                                gpcPreferencesRadioItemList = spaAndWellnessList.orEmpty()
                                        )
                                    }

                                    R.string.GPC_GOLF_TITLE -> {
                                        updateState(
                                                titleResId = titleResId,
                                                subTitleResId = R.string.GPC_GOLF_SUB_TITLE,
                                                gpcPreferencesRadioItemList = golfList.orEmpty()
                                        )
                                    }

                                    R.string.FOLIO_DELIVERY_MENU_ITEM -> {
                                        updateState(
                                                titleResId = titleResId,
                                                subTitleResId = R.string.FOLIO_DELIVERY_SUBTITLE,
                                                gpcPreferencesRadioItemList = folioList.orEmpty()
                                        )
                                    }
                                }
                            }
                        } else {
                            sendEvent(
                                    GPCPreferencesRadioItemEvents.ShowErrorEvent(
                                            it.getApiError()?.message.orEmpty()
                                    )
                            )
                        }
                    }
        }
        analytics.trackPageState(titleResId)
    }

    /**
     * On BackButton clicked to navigate back
     */
    fun onBackClicked() {
        sendEvent(GPCPreferencesRadioItemEvents.BackEvent)
    }

    /**
     * On SaveButton clicked to save the GPC Preferences
     */
    fun onSaveButtonClicked() {
        viewModelScope.launch {
            if (hasUserSelected) {
                fetchingSelectedPreference()?.also {
                    updateState { copy(isSaveButtonLoading = true) }
                    userInfoRepository.updateCustomerFeatures(
                            listOfNotNull(
                                    CustomerFeatureInput(it.second, it.first),
                                    if (viewType == PreferenceRadio) {
                                        CustomerFeatureInput(
                                                it.second, it.first.replace("_LOV", "_DESC")
                                        )
                                    } else null
                            )
                    )
                            .filterTerminalValues()
                            .first()
                            .let { loadingState ->
                                if (loadingState.isSuccess) {
                                    sendEvent(
                                            GPCPreferencesRadioItemEvents.ShowSuccessEvent(
                                                    contentResolver.getString(
                                                            R.string.OTP_MANAGE_PROFILE_SUCCESS_HEADER_TEXT
                                                    ) + "\n" + contentResolver.getString(
                                                            R.string.OTP_MANAGE_PROFILE_SUCCESS_DETAIL_TEXT
                                                    )
                                            )
                                    )
                                } else {
                                    sendEvent(
                                            GPCPreferencesRadioItemEvents.ShowErrorEvent(
                                                    loadingState.getApiError()?.message
                                            )
                                    )
                                }
                                updateState { copy(isSaveButtonLoading = false) }
                            }
                    analytics.trackSaveButtonCLick(currentState.titleResId)
                }
            } else {
                sendEvent(GPCPreferencesRadioItemEvents.BackEvent)
            }
        }
    }

    /**
     * fetching selected preferences by filtering the list using
     * @see GPCPreferencesRadioItem.buttonSelected
     */
    private fun fetchingSelectedPreference() =
            currentState.list.find { it.buttonSelected == true }
                    .let { selectedItem ->
                        when (currentState.titleResId) {
                            R.string.GPC_SPA_TITLE, R.string.GPC_SPA_WELLNESS_TITLE -> {
                                gpcLookups.loadSpaOptions(isGPC8FeatureEnabled)?.dataItem?.find {
                                    selectedItem?.labelTile.equals(it.label, ignoreCase = true)
                                }?.run {
                                    Pair(ConsumerFeatureTypes.SPA_LOV.rawValue, this.code)
                                }
                            }
                            R.string.FOLIO_DELIVERY_MENU_ITEM -> {
                                gpcLookups.loadFolioOptions()?.dataItem?.find {
                                    selectedItem?.labelTile.equals(it.label, ignoreCase = true)
                                }?.run {
                                    Pair(ConsumerFeatureTypes.BILLING_PREFERENCE.rawValue, this.code)
                                }
                            }
                            else -> {
                                gpcLookups.loadGolfOptions(isGPC8FeatureEnabled)?.dataItem?.find {
                                    selectedItem?.labelTile.equals(it.label, ignoreCase = true)
                                }?.run {
                                    Pair(ConsumerFeatureTypes.GOLF_LOV.rawValue, this.code)
                                }
                            }
                        }
                    }

    /**
     * Update the state by passing
     * @param titleResId
     * @param subTitleResId
     * @param gpcPreferencesRadioItemList
     */
    private fun updateState(
            titleResId: Int,
            subTitleResId: Int,
            gpcPreferencesRadioItemList: List<GPCPreferencesRadioItem>
    ) {
        updateState {
            copy(
                    titleResId = titleResId,
                    subTitleResId = subTitleResId,
                    list = gpcPreferencesRadioItemList
            )
        }
    }

    private suspend fun findSelectedItem(
            dataItems: DataItems, selectedCode: String
    ): GPCPreferencesRadioItem {
        val userInfoModel = userInfoModelCall.await().first()
        val radioSelected = userInfoModel.featuresByGroup?.preferencesFeatures?.find {
            it.feature?.code.equals(selectedCode)
        }.let { featureModel ->
            featureModel?.value?.split(":")?.firstOrNull { selectedCode ->
                dataItems.code.equals(selectedCode, ignoreCase = true)
            }.let {
                !it.isNullOrBlank()
            }
        }

        return GPCPreferencesRadioItem(
                labelTile = dataItems.label.getOrDefault(),
                buttonSelected = radioSelected
        )
    }
}
