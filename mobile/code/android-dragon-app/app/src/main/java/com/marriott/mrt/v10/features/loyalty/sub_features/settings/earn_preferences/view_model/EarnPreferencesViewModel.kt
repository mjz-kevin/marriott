package com.marriott.mrt.v10.features.loyalty.sub_features.settings.earn_preferences.view_model

import androidx.lifecycle.viewModelScope
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_api.network.LoadingState
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.core.vm.MarriottBaseViewModel
import com.marriott.mrt.v10.core.persistence.models.lookup.DataItem
import com.marriott.mrt.v10.core.persistence.models.user.UserRewardsModel
import com.marriott.mrt.v10.core.repositories.lookups.LookupsRepository
import com.marriott.mrt.v10.core.repositories.lookups.observeLookup
import com.marriott.mrt.v10.core.repositories.user.UserRepository
import com.marriott.mrt.v10.core.repositories.user.observeUser
import com.marriott.mrt.v10.core.util.filterSuccessfulValues
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class EarnPreferencesViewModel @Inject constructor(
        private val contentResolver: MRTContentResolver,
        private val lookupsRepository: LookupsRepository,
        private val userRepository: UserRepository,
        analytics: EarnPreferencesAnalytics
) : MarriottBaseViewModel<EarnPreferencesState, EarnPreferencesEvents>(analytics) {

    companion object {
        private const val CURRENCY_POINTS_CODE = "HP"
        private const val CURRENCY_MILES_CODE = "MI"
        private const val ALPHANUMERIC = "^[a-zA-Z0-9]+$"
    }

    private var airLineList = emptyList<DataItem>()
    private var defaultSelectedPos = -1
    private var airLineNameList = emptyList<String>()
    private var customerId = ""
    private var selectedAirlineCode = ""

    init {
        viewModelScope.launch {
            lookupsRepository.partnerTypes.observeLookup().filterSuccessfulValues().collect {
                airLineList = it.dataItemList.filter { it.label != null }
                airLineNameList = airLineList.mapNotNull { dataItem -> dataItem.label }

                val model: UserRewardsModel = userRepository.rewards.observeUser().filterSuccessfulValues().first()
                populateData(model)
            }
        }

        viewModelScope.launch {
            lookupsRepository.currencyTypes.observeLookup().filterSuccessfulValues().collect { lookUpModel ->
                onCurrencyTypesChanged(lookUpModel.dataItemList)
            }
        }
    }

    private fun populateData(model: UserRewardsModel) {
        customerId = model.altCustomerId
        defaultSelectedPos = airLineList.indexOfFirst { it.code == model.partner?.code }
        updateState {
            copy(
                    isPointsCurrencySelected = model.preferredEarnCurrencyCode == CURRENCY_POINTS_CODE,
                    isMilesCurrencySelected = model.preferredEarnCurrencyCode == CURRENCY_MILES_CODE,
                    freqFlyNumber = model.partner?.account,
                    displayMilesEntryFields = model.preferredEarnCurrencyCode == CURRENCY_MILES_CODE,
                    displaySkeletonLoader = false,
                    airLineNameList = this@EarnPreferencesViewModel.airLineNameList
            )
        }
        selectedAirline(defaultSelectedPos, false)
    }

    override fun buildInitialState(): EarnPreferencesState = EarnPreferencesState()

    private fun onCurrencyTypesChanged(currencyTypeList: List<DataItem>) {
        val hpCurrency = currencyTypeList.first { it.code == CURRENCY_POINTS_CODE }
        val miCurrency = currencyTypeList.first { it.code == CURRENCY_MILES_CODE }

        updateState {
            copy(
                    hpCurrencyLabel = hpCurrency.label,
                    miCurrencyLabel = miCurrency.label,
                    displaySkeletonLoader = false,
            )
        }
    }

    fun onBackClicked() {
        sendEvent(EarnPreferencesEvents.NavigateBack)
    }

    private fun onUpdateSuccess() {
        sendEvent(
                EarnPreferencesEvents.ShowSuccessEvent(
                        contentResolver.getString(R.string.OTP_MANAGE_PROFILE_SUCCESS_HEADER_TEXT) + "\n" + contentResolver.getString(R.string.OTP_MANAGE_PROFILE_SUCCESS_DETAIL_TEXT)
                )
        )
    }

    /**
     * Get called when Airline partner selected from picker. and display same on Airline partner field
     */
    fun selectedAirline(selectedPos: Int?, validateUI: Boolean = true) {
        if (selectedPos == null) return

        defaultSelectedPos = selectedPos
        val airline = airLineNameList.getOrNull(selectedPos)
        selectedAirlineCode = airLineList.getOrNull(selectedPos)?.code ?: ""

        val milesAirlinesEmptyError =
                if (validateUI and airline.isNullOrEmpty() and currentState.selectedAirline.isNullOrEmpty()) {
                    contentResolver.getString(
                            R.string.INVALID_AIRLINE_PARTNER_PROGRAM_TEXT
                    )
                } else {
                    null
                }

        val airlinePartner =
                if (airline.isNullOrEmpty() and currentState.selectedAirline.isNullOrEmpty().not()) {
                    currentState.selectedAirline
                } else {
                    airline
                }

        updateState {
            copy(
                    selectedAirline = airlinePartner,
                    milesAirlinesEmptyErrorMsg = milesAirlinesEmptyError
            )
        }
    }

    /**
     * Function to watch text change for Frequent Flyer or Program Number
     * and update UI
     * @param freqNum: frequent flyer or program number
     */
    fun onFreqFlyNumberUpdated(freqNum: String) {
        updateState {
            copy(
                    freqFlyNumber = freqNum,
                    milesFeqFlyEmptyErrorMsg = null
            )
        }
    }

    /**
     * Listener for Points radio button and hides the Miles entry fields
     */
    fun onClickPointsRadioButton() {
        updateState {
            copy(
                    displayMilesEntryFields = false,
                    isPointsCurrencySelected = true,
                    isMilesCurrencySelected = false
            )
        }
    }

    /**
     * Listener for Miles radio button and show the Miles entry fields
     */
    fun onClickMilesRadioButton() {
        updateState {
            copy(
                    displayMilesEntryFields = true,
                    isPointsCurrencySelected = false,
                    isMilesCurrencySelected = true
            )
        }
    }

    /**
     * Listener for Save Preferences button. Validates input fields for Airline partner and Frequent Flyer
     */
    fun onSavePrefClicked() {
        val airlinesFieldEmptyError =
                if (currentState.selectedAirline.isNullOrEmpty()) {
                    contentResolver.getString(
                            R.string.INVALID_AIRLINE_PARTNER_PROGRAM_TEXT
                    )
                } else {
                    null
                }

        val frqFlyFieldEmptyError = with(currentState.freqFlyNumber) {
            if (this.isNullOrEmpty() || this.matches(ALPHANUMERIC.toRegex()).not()) {
                contentResolver.getString(R.string.INVALID_FREQUENT_FLYER_PROGRAM_NUMBER_TEXT)
            } else {
                null
            }
        }

        updateState {
            copy(
                    milesAirlinesEmptyErrorMsg = airlinesFieldEmptyError,
                    milesFeqFlyEmptyErrorMsg = frqFlyFieldEmptyError,
            )
        }

        if (currentState.isPointsCurrencySelected || (currentState.isMilesCurrencySelected && airlinesFieldEmptyError == null && frqFlyFieldEmptyError == null)) {
            performUpdateEarnPreferences()
        }
    }

    private fun performUpdateEarnPreferences() {
        viewModelScope.launch {
            userRepository.updateEarnPreferences(
                    customerId = customerId,
                    isHpCurrencySelected = currentState.isPointsCurrencySelected,
                    currencyDescription = getSelectedCurrencyDescription(),
                    currencyCode = getSelectedCurrencyCode(),
                    accountNumber = currentState.freqFlyNumber ?: "",
                    airLineCode = selectedAirlineCode
            ).collect {
                when (it) {
                    is LoadingState.Loading -> {
                        updateState {
                            copy(isSaveButtonLoading = true)
                        }
                    }

                    is LoadingState.Success -> {
                        updateState {
                            copy(isSaveButtonLoading = false)
                        }
                        onUpdateSuccess()
                    }

                    is LoadingState.Error -> {
                        sendEvent(EarnPreferencesEvents.ShowErrorEvent(it.error?.message))
                        updateState {
                            copy(isSaveButtonLoading = false)
                        }
                    }
                }
            }
        }
    }

    private fun getSelectedCurrencyDescription() = if (currentState.isPointsCurrencySelected) {
        contentResolver.getString(R.string.REWARDS_POINTS)
    } else {
        contentResolver.getString(R.string.REWARDS_MILES)
    }

    private fun getSelectedCurrencyCode() = if (currentState.isPointsCurrencySelected) {
        CURRENCY_POINTS_CODE
    } else {
        CURRENCY_MILES_CODE
    }
}
