package com.marriott.mrt.v10.features.common.debug.sub_features.adobe_overrides.view_model

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.adobe.marketing.mobile.Target
import com.marriott.mrt.core.vm.MarriottBaseViewModel
import com.marriott.mrt.v10.core.locale.LocaleManager
import com.marriott.mrt.v10.core.persistence.SharedPreferenceConstants
import com.marriott.mrt.v10.core.persistence.models.filter.CurrencyType
import com.marriott.mrt.v10.core.repositories.debug.DebugRepository
import com.marriott.mrt.v10.core.repositories.dem.DEMContentRepository
import com.marriott.mrt.v10.core.repositories.dem.DEMParameter
import com.marriott.mrt.v10.core.repositories.lookups.LookupsRepository
import com.marriott.mrt.v10.core.repositories.lookups.observeLookup
import com.marriott.mrt.v10.core.util.RewardLevelTypes
import com.marriott.mrt.v10.core.util.filterTerminalValues
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AdobeOverridesViewModel @Inject constructor(
        private val lookupsRepository: LookupsRepository,
        private val debugRepository: DebugRepository,
        private val demContentRepository: DEMContentRepository
) : MarriottBaseViewModel<AdobeOverridesState, AdobeOverrideEvents>() {

    override fun buildInitialState() = AdobeOverridesState()

    private var languageCodes: List<String> = emptyList()

    val memberLevelIndex = MutableLiveData<Int>().apply { value = -1 }
    val countryIndex = MutableLiveData<Int>().apply { value = -1 }
    val languageIndex = MutableLiveData<Int>().apply { value = -1 }
    val currencyIndex = MutableLiveData<Int>().apply { value = -1 }
    val ipAddressIndex = MutableLiveData<Int>().apply { value = -1 }

    val onAltIdChanged = fun(altId: String?) {
        updateState {
            copy(altCustomerId = altId)
        }
    }

    val onPropertyCodeChanged = fun(propCode: String?) {
        updateState {
            copy(propertyCode = propCode)
        }
    }

    val onRPCCodeChanged = fun(rpc: String?) {
        updateState {
            copy(rpcCode = rpc)
        }
    }

    val onOfferCodeChanged = fun(offerCode: String?) {
        updateState {
            copy(offerCode = offerCode)
        }
    }

    val onSpecialMessageChanged = fun(message: String?) {
        updateState {
            copy(specialMessage = message)
        }
    }

    val onECIDChanged = fun(ecid: String?) {
        updateState {
            copy(ecid = ecid)
        }
    }

    init {
        loadIPAddressOptions()
        loadCountryCodes()
        loadLanguageCodes()
        loadCurrencyCodes()
        loadPreSavedItems()
    }

    private fun loadCountryCodes() = viewModelScope.launch {
        lookupsRepository.sortedCountryList.observeLookup().filterTerminalValues().first().value()?.let { lookUp ->
            updateState {
                copy(countryCodes = lookUp.dataItemList.map { it.code }.sorted())
            }

            //get currently saved selection.
            debugRepository.getDEMParameterPreference(DEMParameter.Companion.Consumer.KEY_MRT_MEMBER_COUNTRY)?.let {
                countryIndex.value = currentState.countryCodes.indexOf(it)
            }
        }
    }

    private fun loadLanguageCodes() = viewModelScope.launch {
        lookupsRepository.languageTypes.observeLookup().filterTerminalValues().first().value()?.let { lookUp ->
            val filtered = lookUp.dataItemList.filter { it.label != null }
            languageCodes = filtered.map { it.code }
            updateState {
                copy(languageCodes = filtered.map { it.label ?: "" })
            }

            //get currently saved selection.
            debugRepository.getDEMParameterPreference(DEMParameter.Companion.Application.KEY_MRT_APP_LOCALE)?.let {
                languageIndex.value = languageCodes.indexOf(it.getLanguageFromLocale())
            }
        }
    }

    private fun loadCurrencyCodes() = viewModelScope.launch {
        updateState {
            copy(currencyCode = CurrencyType.getCurrencyTextOptions() as ArrayList)
        }

        //get currently saved selection.
        debugRepository.getDEMParameterPreference(DEMParameter.Companion.Cobrand.KEY_CURRENCY_CODE)?.let {
            currencyIndex.value = currentState.currencyCode.indexOf(it)
        }
    }

    private fun loadIPAddressOptions() {
        updateState {
            copy(ipAddressList = AdobeIPOverrideOptions.IP_List.keys.toList())
        }

        val selectedIPAddress = debugRepository.getDEMParameterPreference(
                SharedPreferenceConstants.DebugPrefs.Keys.DEM_IP_OVERRIDE
        )
        if (selectedIPAddress.isNullOrEmpty().not()) {
            ipAddressIndex.value = AdobeIPOverrideOptions.IP_List.values.indexOfFirst { it == selectedIPAddress }
        }
    }

    private fun loadPreSavedItems() {
        //Member Level.
        debugRepository.getDEMParameterPreference(DEMParameter.Companion.Consumer.KEY_MRT_MEMBER_LEVEL)?.let {
            memberLevelIndex.value = currentState.memberLevels.indexOf(it)
        }

        val altCustomerId = debugRepository.getDEMParameterPreference(DEMParameter.Companion.Cobrand.KEY_ALT_CUST_ID)
        val propertyCode = debugRepository.getDEMParameterPreference(DEMParameter.Companion.Reservation.KEY_MARSHA_CODE)
        val rpcCode = debugRepository.getDEMParameterPreference(DEMParameter.Companion.Cobrand.KEY_RPC_CODE)
        val offerCode = debugRepository.getDEMParameterPreference(DEMParameter.Companion.Cobrand.KEY_OFFER_CODE)
        val specialMessage = debugRepository.getDEMParameterPreference(
                DEMParameter.Companion.Cobrand.KEY_SPECIAL_MESSAGES
        )
        val ecid = debugRepository.getDEMParameterPreference(DEMParameter.Companion.Cobrand.KEY_ECID)

        updateState {
            copy(
                    altCustomerId = altCustomerId,
                    propertyCode = propertyCode,
                    rpcCode = rpcCode,
                    offerCode = offerCode,
                    specialMessage = specialMessage,
                    ecid = ecid
            )
        }
    }

    private fun clearAdobeContentCaches() {
        Target.resetExperience()
        Target.clearPrefetchCache()
        viewModelScope.launch {
            //this doesn't sign out but rather clears the database
            demContentRepository.clearData()
        }
    }

    private fun String.getLanguageFromLocale(): String {
        return substring(0, indexOf("-"))
    }

    private fun String.getCountryFromLocale(): String {
        return substring(indexOf("_") + 1)
    }

    private fun String.getMemberLevelCodeFromName(): String {
        return when (this) {
            RewardLevelTypes.LevelDescription.BASIC -> RewardLevelTypes.LevelCode.BASIC
            RewardLevelTypes.LevelDescription.SILVER -> RewardLevelTypes.LevelCode.SILVER
            RewardLevelTypes.LevelDescription.GOLD -> RewardLevelTypes.LevelCode.GOLD
            RewardLevelTypes.LevelDescription.PLATINUM,
            RewardLevelTypes.LevelDescription.TITANIUM,
            RewardLevelTypes.LevelDescription.AMBASSADOR -> RewardLevelTypes.LevelCode.PLATINUM

            else -> RewardLevelTypes.LevelCode.BASIC
        }
    }

    /**
     * Called by the databinding view to navigate the user back.
     */
    fun navigateBack() {
        sendEvent(AdobeOverrideEvents.NavigateBack)
    }

    /**
     * Called by Databinding view to reset all previously saved selections.
     */
    fun resetEverything() {
        clearAdobeContentCaches()
        //Save Selected Currency Code
        debugRepository.setDEMParameterPreference(
                DEMParameter.Companion.Cobrand.KEY_CURRENCY_CODE,
                null
        )

        //Save Locale
        debugRepository.setDEMParameterPreference(
                DEMParameter.Companion.Application.KEY_MRT_APP_LOCALE,
                null
        )

        //Save Selected Country
        debugRepository.setDEMParameterPreference(
                DEMParameter.Companion.Consumer.KEY_MRT_MEMBER_COUNTRY,
                null
        )

        //Save Member Level
        //name
        debugRepository.setDEMParameterPreference(
                DEMParameter.Companion.Consumer.KEY_MRT_MEMBER_LEVEL,
                null
        )

        //code
        debugRepository.setDEMParameterPreference(
                DEMParameter.Companion.Consumer.KEY_MRT_MEMBER_LEVEL_CODE,
                null
        )

        //alt cust id
        debugRepository.setDEMParameterPreference(
                DEMParameter.Companion.Cobrand.KEY_ALT_CUST_ID,
                null
        )

        //property code
        debugRepository.setDEMParameterPreference(
                DEMParameter.Companion.Reservation.KEY_MARSHA_CODE,
                null
        )

        //RPC Code
        debugRepository.setDEMParameterPreference(
                DEMParameter.Companion.Cobrand.KEY_RPC_CODE,
                null
        )

        //offer code
        debugRepository.setDEMParameterPreference(
                DEMParameter.Companion.Cobrand.KEY_OFFER_CODE,
                null
        )

        //special Message
        debugRepository.setDEMParameterPreference(
                DEMParameter.Companion.Cobrand.KEY_SPECIAL_MESSAGES,
                null
        )

        //ECID
        debugRepository.setDEMParameterPreference(
                DEMParameter.Companion.Cobrand.KEY_ECID,
                null
        )

        //IP Address
        debugRepository.setDEMParameterPreference(
                SharedPreferenceConstants.DebugPrefs.Keys.DEM_IP_OVERRIDE,
                null
        )

        ipAddressIndex.value = -1
        countryIndex.value = -1
        currencyIndex.value = -1
        languageIndex.value = -1
        memberLevelIndex.value = -1

        updateState {
            copy(
                    altCustomerId = null,
                    propertyCode = null,
                    rpcCode = null,
                    offerCode = null,
                    specialMessage = null,
                    ecid = null
            )
        }

        sendEvent(AdobeOverrideEvents.ShowRestartApp)
    }

    fun saveEdits() {
        clearAdobeContentCaches()

        //Save Selected Currency Code
        debugRepository.setDEMParameterPreference(
                DEMParameter.Companion.Cobrand.KEY_CURRENCY_CODE,
                currentState.currencyCode.getOrNull(currencyIndex.value ?: -1)
        )

        //Save Locale
        val selectedLanguageCode = languageCodes.getOrNull(languageIndex.value!!)
        if (selectedLanguageCode != null) {
            val countryCode = currentState.countryCodes.getOrNull(countryIndex.value!!)
                    ?: LocaleManager.INSTANCE.getApplicationLocale().toString().getCountryFromLocale()

            debugRepository.setDEMParameterPreference(
                    DEMParameter.Companion.Application.KEY_MRT_APP_LOCALE,
                    "$selectedLanguageCode-$countryCode"
            )
        }

        //Save Selected Country
        val selectedCountry = currentState.countryCodes.getOrNull(countryIndex.value!!)
        if (selectedCountry != null) {
            debugRepository.setDEMParameterPreference(
                    DEMParameter.Companion.Consumer.KEY_MRT_MEMBER_COUNTRY,
                    selectedCountry
            )
        }

        //Save Member Level
        val selectedMemberLevel = currentState.memberLevels.getOrNull(memberLevelIndex.value!!)
        if (selectedMemberLevel != null) {
            //name
            debugRepository.setDEMParameterPreference(
                    DEMParameter.Companion.Consumer.KEY_MRT_MEMBER_LEVEL,
                    selectedMemberLevel
            )

            //code
            debugRepository.setDEMParameterPreference(
                    DEMParameter.Companion.Consumer.KEY_MRT_MEMBER_LEVEL_CODE,
                    selectedMemberLevel.getMemberLevelCodeFromName()
            )
        }

        //alt cust id
        debugRepository.setDEMParameterPreference(
                DEMParameter.Companion.Cobrand.KEY_ALT_CUST_ID,
                currentState.altCustomerId
        )

        //property code
        debugRepository.setDEMParameterPreference(
                DEMParameter.Companion.Reservation.KEY_MARSHA_CODE,
                currentState.propertyCode
        )

        //RPC Code
        debugRepository.setDEMParameterPreference(
                DEMParameter.Companion.Cobrand.KEY_RPC_CODE,
                currentState.rpcCode
        )

        //offer code
        debugRepository.setDEMParameterPreference(
                DEMParameter.Companion.Cobrand.KEY_OFFER_CODE,
                currentState.offerCode
        )

        //special Message
        debugRepository.setDEMParameterPreference(
                DEMParameter.Companion.Cobrand.KEY_SPECIAL_MESSAGES,
                currentState.specialMessage
        )

        //ECID
        debugRepository.setDEMParameterPreference(
                DEMParameter.Companion.Cobrand.KEY_ECID,
                currentState.ecid
        )

        val selectedIPAddress = AdobeIPOverrideOptions.IP_List.values.toList().getOrNull(ipAddressIndex.value!!)
        if (selectedIPAddress != null) {
            //IP Address
            debugRepository.setDEMParameterPreference(
                    SharedPreferenceConstants.DebugPrefs.Keys.DEM_IP_OVERRIDE,
                    selectedIPAddress
            )
        }

        sendEvent(AdobeOverrideEvents.ShowRestartApp)
    }
}
