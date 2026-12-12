package com.marriott.mrt.v10.features.loyalty.sub_features.kr_preference_consent.view_model

import android.content.SharedPreferences
import androidx.lifecycle.viewModelScope
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.ConsumerFeatureTypes
import com.marriott.mrt.bonvoy_api.network.LoadingState
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.core.util.StringConstants
import com.marriott.mrt.core.vm.MarriottBaseViewModel
import com.marriott.mrt.v10.core.persistence.SharedPreferenceConstants
import com.marriott.mrt.v10.core.persistence.models.config.ConfigModelKeys
import com.marriott.mrt.v10.core.persistence.models.config.getFullMobileNativeAppLink
import com.marriott.mrt.v10.core.persistence.models.user.CommunicationOptionsModel
import com.marriott.mrt.v10.core.persistence.models.user.CommunicationPreference
import com.marriott.mrt.v10.core.persistence.models.user.UserCommunicationTypes
import com.marriott.mrt.v10.core.persistence.models.user.primaryOrFirst
import com.marriott.mrt.v10.core.repositories.config.ConfigRepository
import com.marriott.mrt.v10.core.repositories.observe
import com.marriott.mrt.v10.core.repositories.user.CustomerFeatureInput
import com.marriott.mrt.v10.core.repositories.user.UserRepository
import com.marriott.mrt.v10.core.repositories.user.observeCommunicationPreferences
import com.marriott.mrt.v10.core.util.filterSuccessfulValues
import com.marriott.mrt.v10.core.util.filterTerminalValues
import com.marriott.mrt.v10.features.loyalty.account_hub.preferences.view_model.AccountHubPreferencesViewModel.Companion.REDIRECT_TO_COMMUNICATION_PREFERENCE
import com.marriott.mrt.v10.features.loyalty.account_hub.preferences.view_model.AccountHubPreferencesViewModel.Companion.REDIRECT_TO_GPC_PREFERENCE
import com.marriott.mrt.v10.features.loyalty.sub_features.communication_preferences.base.CONSENT_NO
import com.marriott.mrt.v10.features.loyalty.sub_features.communication_preferences.base.CONSENT_YES
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject
import javax.inject.Named
import kotlin.properties.Delegates

/**
 * ViewModel for KrPreferenceConsentFragment
 */
@HiltViewModel
class KrPreferenceConsentViewModel @Inject constructor(
        private val configRepository: ConfigRepository,
        private val userRepository: UserRepository,
        private val contentResolver: MRTContentResolver,
        @Named(SharedPreferenceConstants.KoreanConsentPrefs.NAME) val koreanSharedPrefs: SharedPreferences
) : MarriottBaseViewModel<KrPreferenceConsentState, KrPreferenceConsentEvent>() {

    private var clickedTermTag: String = ""
    private var isTermChecked: Boolean = false

    private val communicationPreferences = userRepository.communicationPreferences.observeCommunicationPreferences().filterTerminalValues()

    private var communicationTypesList: List<UserCommunicationTypes>? = emptyList()

    var joinKrConsentProvisionPersonalizedUrl: String = ""
    var joinKrConsentCollectionPersonalizedUrl: String = ""
    var joinKrConsentProvisionCrossBorderPersonalizedUrl: String = ""

    private val userInfo = userRepository.userInfo.observe().filterSuccessfulValues()
    private var countryCode: String? = null

    private var navigateToDestinationName: String = ""
    private var gpcPreferenceLabelResId by Delegates.notNull<Int>()

    init {
        viewModelScope.launch {
            countryCode = userInfo.first().addresses.primaryOrFirst()?.countryCode
            communicationTypesList = communicationPreferences.first().value()?.communicationTypes
            configRepository.config().collect { configModel ->

                joinKrConsentProvisionCrossBorderPersonalizedUrl = configModel.getFullMobileNativeAppLink(
                        key = ConfigModelKeys.KEY_LINK_VIEW_TERMS_CONSENT_PROVISION_CROSS_BORDER_PERSONAL_DATA_PERSONALIZED_SERVICE_URL,
                        contentResolver = contentResolver
                )

                joinKrConsentCollectionPersonalizedUrl = configModel.getFullMobileNativeAppLink(
                        key = ConfigModelKeys.KEY_LINK_VIEW_TERMS_CONSENT_PERSONALIZED_SERVICE_URL,
                        contentResolver = contentResolver
                )

                joinKrConsentProvisionPersonalizedUrl = configModel.getFullMobileNativeAppLink(
                        key = ConfigModelKeys.KEY_LINK_VIEW_TERMS_CONSENT_PROVISION_PERSONAL_DATA_PERSONALIZED_SERVICE_URL,
                        contentResolver = contentResolver
                )

                updateState {
                    copy(
                            personalDataUseMarketingUrl = configModel.getFullMobileNativeAppLink(
                                    key = ConfigModelKeys.KEY_LINK_VIEW_TERMS_PERSONAL_DATA_USE_MARKETING_URL,
                                    contentResolver = contentResolver
                            ),
                            provisionDataUseMarketingUrl = configModel.getFullMobileNativeAppLink(
                                    key = ConfigModelKeys.KEY_LINK_VIEW_TERMS_PROVISION_DATA_USE_MARKETING_URL,
                                    contentResolver = contentResolver
                            ),
                            provisionCrossBorderDataUseMarketingUrl = configModel.getFullMobileNativeAppLink(
                                    key = ConfigModelKeys.KEY_LINK_VIEW_TERMS_CROSS_BORDER_PROVISION_DATA_USE_MARKETING_URL,
                                    contentResolver = contentResolver
                            ),
                            marketingChannelUrl = configModel.getFullMobileNativeAppLink(
                                    key = ConfigModelKeys.KEY_LINK_VIEW_TERMS_MARKETING_CHANNEL_URL,
                                    contentResolver = contentResolver
                            ),
                    )
                }
            }
        }
    }

    override fun buildInitialState(): KrPreferenceConsentState = KrPreferenceConsentState()

    fun setArgs(navigateTo: String, labelResId: Int) {
        navigateToDestinationName = navigateTo
        gpcPreferenceLabelResId = labelResId
    }

    fun onCloseClicked() = sendEvent(KrPreferenceConsentEvent.CloseEvent)

    /**
     * This function is checking both Personalized consents are deselected or not
     * And rest of consents are selected
     */
    fun isCheckPersonalisedConsentBothDeselected() = (currentState.joinKrConsentCollectionSelected && currentState.joinKrConsentProvisionSelected && currentState.joinKrConsentElectronicSelected && currentState.joinKrConsentCrossBorderProvisionSelected) &&
            (currentState.isJoinKrConsentCollectionPersonalizedSelected.not() && currentState.isJoinKrConsentProvisionPersonalizedSelected.not() && currentState.isJoinKrConsentProvisionCrossBorderPersonalizedSelected.not())

    fun performSaveConsent() {
        if (currentState.joinKrPrefsAllSelected || isCheckPersonalisedConsentBothDeselected()) {
            viewModelScope.launch {
                updateState {
                    copy(
                            isSaveKrConsentLoading = true
                    )
                }
                val communicationPreferencesResponse = userRepository.updateUserCommunicationPreferences(
                        buildCommunicationsOptionsList().orEmpty()
                ).filterTerminalValues().first()
                updateState {
                    copy(isSaveKrConsentLoading = false)
                }
                if (communicationPreferencesResponse.isSuccess) {
                    updateCustomerFeatures()
                    navigateToDestination()
                } else {
                    sendEvent(
                            KrPreferenceConsentEvent.ShowErrorEvent(
                                    communicationPreferencesResponse.getApiError().toString()
                            )
                    )
                }
            }

        } else if ((currentState.isJoinKrConsentCollectionPersonalizedSelected or currentState.isJoinKrConsentProvisionPersonalizedSelected or currentState.isJoinKrConsentProvisionCrossBorderPersonalizedSelected) and
            (currentState.isJoinKrConsentCollectionPersonalizedSelected and currentState.isJoinKrConsentProvisionPersonalizedSelected and currentState.isJoinKrConsentProvisionCrossBorderPersonalizedSelected).not()
        ) {
            /**Either all Optional check should be selected or non should be selected else show error msg
             */
            sendEvent(KrPreferenceConsentEvent.ScrollToTopEvent)
            updateState {
                copy(errorMsg = contentResolver.getString(R.string.REQUIRED_CONSENTS_INVALID_ERROR_TEXT))
            }
            return
        } else {
            sendEvent(KrPreferenceConsentEvent.ScrollToTopEvent)
            updateState {
                copy(errorMsg = contentResolver.getString(R.string.REQUIRED_CONSENTS_INVALID_ERROR_TEXT))
            }
        }
    }

    private fun navigateToDestination() {
        when (navigateToDestinationName) {
            REDIRECT_TO_COMMUNICATION_PREFERENCE -> {
                sendEvent(KrPreferenceConsentEvent.NavigateToCommunicationPreferencesEvent)
            }

            REDIRECT_TO_GPC_PREFERENCE -> {
                sendEvent(KrPreferenceConsentEvent.NavigateToGPCPreferencesEvent(gpcPreferenceLabelResId))
            }
        }
    }

    private suspend fun updateCustomerFeatures() {
        val toggleValue = currentState.isJoinKrConsentCollectionPersonalizedSelected and currentState.isJoinKrConsentProvisionPersonalizedSelected and currentState.isJoinKrConsentProvisionCrossBorderPersonalizedSelected
        val customerFeatureInputList: MutableList<CustomerFeatureInput> = ArrayList()

        /**
         * If the user resides in KR, and has opted into consents 7 & 8,
         * then following flags will be updated (personalized marketing consent = Yes, Country = KR,
         * opt out personalization = No).
         * If the user opts out, then the following flags will be updated:
         * opt-out Personalization = Yes
         * Personalized_marketing_consent = No
         * Personalized_marketing_consent.country = KR
         */
        if (countryCode.equals(StringConstants.KOREA_COUNTRY_CODE)) {
            customerFeatureInputList.add(
                    createCustomerFeatureInput(
                            ConsumerFeatureTypes.PERSONALIZED_MARKETING_CONSENT.rawValue,
                            toggleValue
                    )
            )
        }
        customerFeatureInputList.add(
                createCustomerFeatureInput(
                        ConsumerFeatureTypes.OPTED_OUT_PERSONALIZATION.rawValue,
                        toggleValue.not()
                )
        )
        customerFeatureInputList.add(
                createCustomerFeatureInput(
                        ConsumerFeatureTypes.PERSONALIZED_MARKETING_CONSENT_COUNTRY.rawValue,
                        countryCode.toString()
                )
        )

        if (customerFeatureInputList.isNotEmpty()) {
            val updateCustomerFeaturesResponse = userRepository.updateCustomerFeatures(
                    customerFeatureInputList
            ).filterTerminalValues().first()
            updateCustomerFeaturesResponse.let { loadingState ->
                when (loadingState) {
                    is LoadingState.Error -> {
                        updateState {
                            copy(
                                    isSaveKrConsentLoading = false
                            )
                        }
                        sendEvent(
                                KrPreferenceConsentEvent.ShowErrorEvent(
                                        updateCustomerFeaturesResponse.getApiError().toString()
                                )
                        )
                    }

                    is LoadingState.Loading -> {
                        updateState {
                            copy(
                                    isSaveKrConsentLoading = true
                            )
                        }
                    }

                    is LoadingState.Success -> {
                        updateState {
                            copy(
                                    isSaveKrConsentLoading = false
                            )
                        }
                    }
                }
            }
        }

    }

    /**
     * This method to be used when the value has to be Y/N based on consents checkbox
     */
    private fun createCustomerFeatureInput(
            featureType: String,
            isToggle: Boolean
    ): CustomerFeatureInput {
        return CustomerFeatureInput(
                code = featureType,
                value = if (isToggle) {
                    CONSENT_YES
                } else {
                    CONSENT_NO
                }
        )
    }

    /**
     * This method to be used when value doesn't depend on consents.
     */
    private fun createCustomerFeatureInput(
            featureType: String,
            value: String
    ): CustomerFeatureInput {
        return CustomerFeatureInput(
                code = featureType,
                value = value
        )
    }

    fun onViewTermsClicked(url: String, tag: String, isChecked: Boolean) {
        clickedTermTag = tag
        isTermChecked = isChecked
        sendEvent(KrPreferenceConsentEvent.ViewTermsEvent(url))
    }

    fun onKrConsentCollectionSelected() {
        updateState {
            copy(
                    errorMsg = "",
                    joinKrConsentCollectionSelected = currentState.joinKrConsentCollectionSelected.not(),
                    joinKrPrefsAllSelected = getKrPrefsAllSelected(
                            joinKrConsentCollectionSelected = currentState.joinKrConsentCollectionSelected.not()
                    )
            )
        }
    }

    /***
     * To select consent to cross-border transfer of Personal Data for marketing purposes services.
     */
    fun onKrConsentCrossBorderProvisionSelected() {
        updateState {
            copy(
                    errorMsg = "",
                    joinKrConsentCrossBorderProvisionSelected = currentState.joinKrConsentCrossBorderProvisionSelected.not(),
                    joinKrPrefsAllSelected = getKrPrefsAllSelected(
                            joinKrConsentCrossBorderProvisionSelected = currentState.joinKrConsentCrossBorderProvisionSelected.not()
                    )
            )
        }
    }

    fun onKrConsentProvisionSelected() {
        updateState {
            copy(
                    errorMsg = "",
                    joinKrConsentProvisionSelected = currentState.joinKrConsentProvisionSelected.not(),
                    joinKrPrefsAllSelected = getKrPrefsAllSelected(
                            joinKrConsentProvisionSelected = currentState.joinKrConsentProvisionSelected.not()
                    )
            )
        }
    }

    fun onKrConsentElectronicSelected() {
        updateState {
            copy(
                    errorMsg = "",
                    joinKrConsentElectronicSelected = currentState.joinKrConsentElectronicSelected.not(),
                    joinKrPrefsAllSelected = getKrPrefsAllSelected(
                            joinKrConsentElectronicSelected = currentState.joinKrConsentElectronicSelected.not()
                    )
            )
        }
    }

    fun onAllKRConsentSelected() {
        updateState {
            copy(
                    errorMsg = "",
                    joinKrPrefsAllSelected = currentState.joinKrPrefsAllSelected.not(),
                    joinKrConsentCollectionSelected = currentState.joinKrPrefsAllSelected.not(),
                    joinKrConsentProvisionSelected = currentState.joinKrPrefsAllSelected.not(),
                    joinKrConsentElectronicSelected = currentState.joinKrPrefsAllSelected.not(),
                    isJoinKrConsentCollectionPersonalizedSelected = currentState.joinKrPrefsAllSelected.not(),
                    isJoinKrConsentProvisionPersonalizedSelected = currentState.joinKrPrefsAllSelected.not(),
                    joinKrConsentCrossBorderProvisionSelected = currentState.joinKrPrefsAllSelected.not(),
                    isJoinKrConsentProvisionCrossBorderPersonalizedSelected = currentState.joinKrPrefsAllSelected.not()
            )
        }
    }

    /***
     * To select consent to cross-border transfer of Personal Data for personalized services.
     */
    fun onKrCollectionCrossBorderPersonalizedSelected() {
        updateState {
            copy(
                    isJoinKrConsentProvisionCrossBorderPersonalizedSelected = isJoinKrConsentProvisionCrossBorderPersonalizedSelected.not(),
                    joinKrPrefsAllSelected = getKrPrefsAllSelected(
                            isJoinKrConsentProvisionCrossBorderPersonalizedSelected = currentState.isJoinKrConsentProvisionCrossBorderPersonalizedSelected.not()
                    )
            )
        }
    }

    /**
     *  To select consent to collection and use of Personal Data for personalized services.
     */
    fun onKrCollectionPersonalizedSelected() {
        updateState {
            copy(
                    isJoinKrConsentCollectionPersonalizedSelected = isJoinKrConsentCollectionPersonalizedSelected.not(),
                    joinKrPrefsAllSelected = getKrPrefsAllSelected(
                            isJoinKrConsentCollectionPersonalizedSelected = currentState.isJoinKrConsentCollectionPersonalizedSelected.not()
                    )
            )
        }
    }

    /**
     *  To select Consent to provision and cross-border provision of Personal Data for personalized services.
     */
    fun onKrProvisionPersonalDataPersonalizedSelected() {
        updateState {
            copy(
                    isJoinKrConsentProvisionPersonalizedSelected = isJoinKrConsentProvisionPersonalizedSelected.not(),
                    joinKrPrefsAllSelected = getKrPrefsAllSelected(
                            isJoinKrConsentProvisionPersonalizedSelected = currentState.isJoinKrConsentProvisionPersonalizedSelected.not()
                    )
            )
        }
    }

    /**
     * when user click on Agree in webview checkbox will be checked.
     */
    fun onTermsAgreed() {
        if (isTermChecked.not()) {
            when (clickedTermTag) {
                contentResolver.getString(
                        R.string.KOREAN_CONSENT_COLLECTION_SWITCH_TEXT
                ) -> onKrConsentCollectionSelected()

                contentResolver.getString(
                        R.string.KOREAN_CONSENT_PROVISION_SWITCH_TEXT
                ) -> onKrConsentProvisionSelected()

                contentResolver.getString(
                        R.string.KOREAN_CONSENT_CROSS_BORDER_MARKETING_SWITCH_TEXT
                ) -> onKrConsentCrossBorderProvisionSelected()

                contentResolver.getString(
                        R.string.KOREAN_CONSENT_ELECTRONIC_SWITCH_TEXT
                ) -> onKrConsentElectronicSelected()

                contentResolver.getString(
                        R.string.KOREAN_CONSENT_COLLECTION_PERSONALIZED_SWITCH_TEXT
                ) -> onKrCollectionPersonalizedSelected()

                contentResolver.getString(
                        R.string.KOREAN_CONSENT_PROVISION_PERSONALIZED_SWITCH_TEXT
                ) -> onKrProvisionPersonalDataPersonalizedSelected()

                contentResolver.getString(
                        R.string.KOREAN_CONSENT_CROSS_BORDER_PERSONAL_SWITCH_TEXT
                ) -> onKrCollectionCrossBorderPersonalizedSelected()
            }
        }
    }

    private fun getKrPrefsAllSelected(
            joinKrConsentCollectionSelected: Boolean = currentState.joinKrConsentCollectionSelected,
            joinKrConsentCrossBorderProvisionSelected: Boolean = currentState.joinKrConsentCrossBorderProvisionSelected,
            joinKrConsentProvisionSelected: Boolean = currentState.joinKrConsentProvisionSelected,
            joinKrConsentElectronicSelected: Boolean = currentState.joinKrConsentElectronicSelected,
            isJoinKrConsentCollectionPersonalizedSelected: Boolean = currentState.isJoinKrConsentCollectionPersonalizedSelected,
            isJoinKrConsentProvisionPersonalizedSelected: Boolean = currentState.isJoinKrConsentProvisionPersonalizedSelected,
            isJoinKrConsentProvisionCrossBorderPersonalizedSelected: Boolean = currentState.isJoinKrConsentProvisionCrossBorderPersonalizedSelected,
    ): Boolean =
            joinKrConsentCollectionSelected &&
                    joinKrConsentCrossBorderProvisionSelected &&
                    joinKrConsentProvisionSelected &&
                    joinKrConsentElectronicSelected &&
                    isJoinKrConsentCollectionPersonalizedSelected &&
                    isJoinKrConsentProvisionPersonalizedSelected &&
                    isJoinKrConsentProvisionCrossBorderPersonalizedSelected

    private fun buildCommunicationsOptionsList(): List<CommunicationOptionsModel>? =
            communicationTypesList?.mapNotNull { it.toCommunicationOptionsModel() }

    private fun UserCommunicationTypes.toCommunicationOptionsModel(): CommunicationOptionsModel? {
        val methodCode = CommunicationPreference.getMethodCodeFromCommunicationTypeCode(this.code)

        return methodCode?.let {
            CommunicationOptionsModel(
                    methodCode = it,
                    typeCode = this.code,
                    subscribed = true
            )
        }
    }

}
