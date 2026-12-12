package com.marriott.mrt.v10.features.loyalty.sub_features.settings.ambassador_elite_preferences.sub_menu.ambassador_service.view_model

import androidx.lifecycle.viewModelScope
import com.marriott.mrt.core.extensions.getOrDefault
import com.marriott.mrt.core.extensions.replace
import com.marriott.mrt.core.util.AuthManager
import com.marriott.mrt.core.vm.MarriottBaseViewModel
import com.marriott.mrt.v10.core.persistence.models.addDefaultModelData
import com.marriott.mrt.v10.core.persistence.models.ambassador.AmbassadorServiceModel
import com.marriott.mrt.v10.core.persistence.models.ambassador.HotelBrand
import com.marriott.mrt.v10.core.repositories.ambassador.AmbassadorPreferencesRepository
import com.marriott.mrt.v10.core.repositories.ambassador.observedAmbassadorService
import com.marriott.mrt.v10.core.repositories.config.ConfigRepository
import com.marriott.mrt.v10.core.util.filterTerminalValues
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * [AmbassadorEliteServicePageViewModel] ViewModel for the AmbassadorEliteServicePageFragment
 *
 */
@HiltViewModel
class AmbassadorEliteServicePageViewModel @Inject constructor(
        private val authManager: AuthManager,
        private val analytics: AmbassadorEliteServiceAnalytics,
        private val ambassadorPreferencesRepository: AmbassadorPreferencesRepository,
        private val configRepository: ConfigRepository
) : MarriottBaseViewModel<AmbassadorEliteServicePageState, AmbassadorEliteServicePageEvent>(analytics) {

    companion object {
        const val MAXIMUM_SELECTION_LIMIT = 3
        private const val CONTACT_SELECTION_TYPE_BOTH = "BOTH"
        private const val CONTACT_SELECTION_TYPE_PHONE = "PH"
    }

    private var servicePreferences: AmbassadorServiceModel? = null

    private val ambassadorServiceLookUps by lazy {
        ambassadorPreferencesRepository.ambassadorServiceLookUps.observedAmbassadorService()
                .filterTerminalValues()
    }

    private val ambassadorServicePreferences by lazy {
        ambassadorPreferencesRepository.ambassadorServicesPreferences.observedAmbassadorService()
                .filterTerminalValues()
    }

    init {
        populateState()
    }

    override fun buildInitialState(): AmbassadorEliteServicePageState = AmbassadorEliteServicePageState()

    fun onContactTimeItemClicked(item: AmbassadorEliteServiceContactTimeItem) {
        updateState {
            copy(
                    contactTimeList = contactTimeList.replace(
                            item, item.copy(isChecked = !item.isChecked)
                    )
            )
        }
    }

    fun onContactMethodItemClicked(item: AmbassadorEliteServiceContactMethodItem) {
        updateState {
            copy(
                    contactMethodList = contactMethodList.map {
                        it.copy(selected = it == item)
                    },
                    showContactTimes = if (!item.selected) {
                        isTypeContainsPhone(item.code)
                    } else false
            )
        }
    }

    fun onHotelBrandSelected(item: HotelBrand, isLeasure: Boolean) {
        updateState {
            if (isLeasure) {
                copy(
                        selectedLeisureHotelBrandCodeList = (
                                if (this.selectedLeisureHotelBrandCodeList.contains(item.name)) {
                                    this.selectedLeisureHotelBrandCodeList - item.name
                                } else {
                                    this.selectedLeisureHotelBrandCodeList + item.name
                                }
                                ).take(
                                MAXIMUM_SELECTION_LIMIT
                        ).toSet()
                )
            } else {
                copy(
                        selectedBusinessHotelBrandCodeList = (
                                if (this.selectedBusinessHotelBrandCodeList.contains(item.name)) {
                                    this.selectedBusinessHotelBrandCodeList - item.name
                                } else {
                                    this.selectedBusinessHotelBrandCodeList + item.name
                                }
                                ).take(
                                        MAXIMUM_SELECTION_LIMIT
                                ).toSet()
                )
            }
        }
    }

    /**
     * This save button function responsible to save the Ambassador Elite Services preferences
     */
    fun onSaveButtonItemClick() {
        if (!haveSelectionsChanged()) {
            onBackClicked()
            return
        }
        updateState { copy(isSaveButtonLoading = true) }

        servicePreferences ?: return

        viewModelScope.launch {
            val contactMethod = currentState.contactMethodList.find { it.selected }
            val contactTimes = if (isTypeContainsPhone(
                        currentState.contactMethodList.find { it.selected }?.code
                )
            ) {
                currentState.contactTimeList.filter { it.isChecked }.map {
                    AmbassadorServiceModel.ContactTime(
                            AmbassadorServiceModel.BaseServiceModel(
                                    code = it.code,
                                    value = it.label
                            )
                    )
                }
            } else emptyList()

            val updatedPreferences = servicePreferences!!.copy(
                    contactMethod = AmbassadorServiceModel.ContactMethod(
                            AmbassadorServiceModel.BaseServiceModel(
                                    code = contactMethod?.code.orEmpty(),
                                    value = contactMethod?.label.orEmpty()
                            )
                    ),
                    contactTimes = contactTimes,
                    favoriteBusinessBrands = currentState.hotelBrandList.filter { it.name in currentState.selectedBusinessHotelBrandCodeList }
                            .map {
                                AmbassadorServiceModel.BusinessBrand(
                                        AmbassadorServiceModel.BaseServiceModel(
                                                code = it.name,
                                                value = it.brandName.orEmpty()
                                        )
                                )
                            },
                    favoriteLeisureBrands = currentState.hotelBrandList.filter { it.name in currentState.selectedLeisureHotelBrandCodeList }
                            .map {
                                AmbassadorServiceModel.LeisureBrand(
                                        AmbassadorServiceModel.BaseServiceModel(
                                                code = it.name,
                                                value = it.brandName.orEmpty()
                                        )
                                )
                            }
            )
            ambassadorPreferencesRepository.updateAmbassadorServicePreferences(updatedPreferences.addDefaultModelData())
                    .filterTerminalValues().first().let {
                        if (it.isSuccess) {
                            updateState { copy(isSaveButtonLoading = false) }
                            sendEvent(AmbassadorEliteServicePageEvent.ShowSuccessEvent)
                        } else if (it.isError) {
                            sendEvent(
                                    AmbassadorEliteServicePageEvent.ShowErrorEvent(
                                            it.getApiError()?.message.orEmpty()
                                    )
                            )
                            updateState { copy(isSaveButtonLoading = false) }
                        }
                    }
            analytics.trackSaveButtonClick()
        }
    }

    /**
     * This function responsible to send an event to Navigate back
     */
    fun onBackClicked() {
        if (!haveSelectionsChanged() || currentState.showExitConfirmationDialog) {
            sendEvent(AmbassadorEliteServicePageEvent.BackEvent)
        } else {
            updateState { copy(showExitConfirmationDialog = true)}
        }
    }

    private fun haveSelectionsChanged(): Boolean {
        val contactMethodChanged =
                servicePreferences?.contactMethod?.baseServiceModel?.code != currentState.contactMethodList.find { it.selected }?.code
        val contactTimeChanged =
                servicePreferences?.contactTimes?.map { it.baseServiceModel.code } != currentState.contactTimeList.filter { it.isChecked }
                        .map { it.code }
        val orig = servicePreferences?.favoriteBusinessBrands?.map { it.baseServiceModel.code }?.toSet()
        val new = currentState.selectedBusinessHotelBrandCodeList
        val selectedBusinessHotelBrandsChanged =
                orig != new
        val selectedLeisureHotelBrandsChanged =
                servicePreferences?.favoriteLeisureBrands?.map { it.baseServiceModel.code }?.toSet() != currentState.selectedLeisureHotelBrandCodeList
        return contactMethodChanged || contactTimeChanged || selectedLeisureHotelBrandsChanged || selectedBusinessHotelBrandsChanged
    }

    private fun populateState() {
        viewModelScope.launch {
            combine(
                    ambassadorServiceLookUps, ambassadorServicePreferences
            ) { lookUps, preferences ->
                Pair(lookUps, preferences)
            }.collect { (lookUps, preferences) ->
                if (lookUps.isSuccess || preferences.isSuccess) {
                    servicePreferences = preferences.value()
                    val serviceLookUps = lookUps.value()

                    val serviceModel = (servicePreferences ?: AmbassadorServiceModel()).copy(
                            customerId = servicePreferences?.customerId?.ifEmpty { null }
                                    ?: authManager.customerIdOrEmpty
                    )

                    val contactMethodList = serviceLookUps?.contactMethodOptions?.map {
                        AmbassadorEliteServiceContactMethodItem(
                                label = it.baseLookUpsModel.label.orEmpty(),
                                code = it.baseLookUpsModel.code,
                                selected = servicePreferences?.contactMethod?.baseServiceModel?.code == it.baseLookUpsModel.code,
                        )
                    } ?: emptyList()

                    val selectedContactMethod =
                            servicePreferences?.contactMethod?.baseServiceModel?.code

                    val contactTimeList = serviceLookUps?.contactTimeOptions?.map {
                        AmbassadorEliteServiceContactTimeItem(
                                label = it.baseLookUpsModel.label.orEmpty(),
                                code = it.baseLookUpsModel.code,
                                isChecked = serviceModel.contactTimes.any { contactTime ->
                                    contactTime.baseServiceModel.code == it.baseLookUpsModel.code
                                }.getOrDefault()
                        )
                    } ?: emptyList()

                    val hotelBrandList = HotelBrand.getBrandsToDisplay(configRepository)

                    updateState {
                        copy(
                                contactMethodList = contactMethodList,
                                contactTimeList = contactTimeList,
                                hotelBrandList = hotelBrandList,
                                showContactTimes = isTypeContainsPhone(selectedContactMethod),
                                selectedBusinessHotelBrandCodeList = serviceModel.favoriteBusinessBrands.map { it.baseServiceModel.code.uppercase() }.toSet(),
                                selectedLeisureHotelBrandCodeList = serviceModel.favoriteLeisureBrands.map { it.baseServiceModel.code.uppercase() }.toSet()
                        )
                    }
                } else {
                    sendEvent(
                            AmbassadorEliteServicePageEvent.ShowErrorEvent(
                                    lookUps.getApiError()?.message.getOrDefault()
                            )
                    )
                }
            }
        }
    }

    private fun isTypeContainsPhone(code: String?): Boolean {
        return code == CONTACT_SELECTION_TYPE_PHONE || code == CONTACT_SELECTION_TYPE_BOTH
    }

}
