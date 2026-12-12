package com.marriott.mrt.v10.features.loyalty.sub_features.communication_preferences.viewmodel

import android.content.SharedPreferences
import androidx.lifecycle.viewModelScope
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.ConsumerFeatureTypes
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.core.util.AuthManager
import com.marriott.mrt.core.util.StringConstants
import com.marriott.mrt.core.vm.MarriottBaseViewModel
import com.marriott.mrt.v10.core.persistence.SharedPreferenceConstants
import com.marriott.mrt.v10.core.persistence.models.user.CommunicationOptionsModel
import com.marriott.mrt.v10.core.persistence.models.user.UserCommunicationPreferencesLanguageModel
import com.marriott.mrt.v10.core.persistence.models.user.UserInfoModel
import com.marriott.mrt.v10.core.persistence.models.user.primaryOrFirst
import com.marriott.mrt.v10.core.push_notification.base.PushNotificationRepository
import com.marriott.mrt.v10.core.repositories.user.CustomerFeatureInput
import com.marriott.mrt.v10.core.repositories.user.UserRepository
import com.marriott.mrt.v10.core.repositories.user.observeCommunicationPreferences
import com.marriott.mrt.v10.core.repositories.user.observeUser
import com.marriott.mrt.v10.core.util.DeviceUtils
import com.marriott.mrt.v10.core.util.filterSuccessfulValues
import com.marriott.mrt.v10.core.util.filterTerminalValues
import com.marriott.mrt.v10.features.loyalty.sub_features.communication_preferences.base.CONSENT_NO
import com.marriott.mrt.v10.features.loyalty.sub_features.communication_preferences.base.CONSENT_YES
import com.marriott.mrt.v10.features.loyalty.sub_features.communication_preferences.base.getOptedOutPersonalizationModel
import com.marriott.mrt.v10.features.loyalty.sub_features.communication_preferences.base.getPersonalizedAdsModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.launch
import java.util.Locale
import javax.inject.Inject
import javax.inject.Named

@HiltViewModel
class CommunicationPreferencesViewModel @Inject constructor(
        val mrtContentResolver: MRTContentResolver,
        val userRepository: UserRepository,
        val authManager: AuthManager,
        private val pushNotificationRepository: PushNotificationRepository,
        private val analytics: CommunicationPreferencesAnalytics,
        @Named(SharedPreferenceConstants.NotificationPrefs.NAME)
        private val notificationPreferences: SharedPreferences,
) : MarriottBaseViewModel<CommunicationPreferencesViewState, CommunicationPreferencesViewModelEvent>(
        analytics
) {

    companion object {

        private const val UNITED_STATES_COUNTRY_CODE = "US"

        const val NO_DESCRIPTION_SWITCH = -1
        const val STAY_NOTIFICATION = "STAY_NOTIFICATION"
        const val MARRIOTT_GROUP_OFFERS_MARKETING = "MARRIOTT_GROUP_OFFERS_MARKETING"
        const val AUTHORIZED_LICENSE = "AUTHORIZED_LICENSE"
        const val SHARE_YOUR_OPINION = "SHARE_YOUR_OPINION"
    }

    private val communicationSwitchDisplayOrder = listOf(
            CommunicationSwitchOption.STAY_NOTIFICATION_SMS,
            CommunicationSwitchOption.MGOM_EMAIL,
            CommunicationSwitchOption.MGOM_SMS,
            CommunicationSwitchOption.MGOM_POSTAL_MAIL,
            CommunicationSwitchOption.AUTHORIZED_LICENSES_OFFER_MARKETING,
            CommunicationSwitchOption.OPINION
    )

    override fun buildInitialState() = CommunicationPreferencesViewState()

    private val userInfo = userRepository.userInfo.observeUser()
            .filterSuccessfulValues()

    private val communicationPreferences =
            userRepository.communicationPreferences.observeCommunicationPreferences()
                    .filterSuccessfulValues()

    private var countryCode: String? = null
    private var pendingNotificationRequest: String? = null

    init {
        viewModelScope.launch {
            combine(
                    communicationPreferences,
                    userInfo,
                    ::Pair
            ).collect { pair ->
                // Implementation note: Communication preferences and preferred language currently
                // come from two separate APIs. Communication preferences comes from GraphQL API
                // and preferred language from GraphQL API. At some point hopefully both will be
                // available from GraphQL so then we can then combine the two into one request,
                // so that we wouldn't need to do all of this combining and mapping.
                val communicationPreferencesModel = pair.first
                val userInfo = pair.second
                val availableLanguages = communicationPreferencesModel.availableLanguages
                val preferredLanguageCode = userInfo.preferredLanguageCode
                val primaryAddress = userInfo.addresses.primaryOrFirst()
                countryCode = primaryAddress?.countryCode
                var preferredLanguage = UserCommunicationPreferencesLanguageModel(
                        code = preferredLanguageCode,
                        name = availableLanguages.firstOrNull { it.code == preferredLanguageCode }?.name
                                ?: ""
                )

                /**
                 *  If preferred language is empty then make the preferred language as English
                 */
                if (preferredLanguage.code.isEmpty()) {
                    val code  = "en"
                    val name = availableLanguages.firstOrNull { code == it.code }?.name ?: "English"
                    preferredLanguage = UserCommunicationPreferencesLanguageModel(code = code, name = name)
                }

                updateState {
                    copy(
                            availableLanguages = availableLanguages,
                            preferredLanguage = preferredLanguage,
                            communicationPreferencesSectionList = repositoryModelToCommunicationPreferencesSwitchItems(
                                    userInfo
                            )
                    )
                }
                pushNotificationRepository.setStayPushValue(userInfo.isNotificationSubscribed)
            }
        }
    }

    fun onOptedOutPersonalizationSwitchChange(
            isOptedOut: Boolean,
            subType: CommunicationPreferencesSwitchItem.OptOutType
    ) {
        viewModelScope.launch {
            showFullScreenProgressLoader()

            val input = when (subType) {
                CommunicationPreferencesSwitchItem.OptOutType.STAY_EXPERIENCE -> getPersonalizedStayExperienceFeatureRequest(isOptedOut)
                CommunicationPreferencesSwitchItem.OptOutType.ADS_ON -> getInterestBasedAdsFeatureRequest(isOptedOut)
            }

            val customerFeatures = listOf(
                    input
            )
            userRepository.updateCustomerFeatures(customerFeatures)
                    .filterTerminalValues()
                    .firstOrNull()
                    ?.let {
                        if (it.isError) {
                            handleError(
                                    mrtContentResolver.getString(
                                            R.string.API_ERROR_API_IS_DOWN_MESSAGE
                                    )
                            )
                        } else {
                            hideFullScreenProgressLoader()
                        }
                    }
        }
    }

    fun onCommunicationPreferencesSwitchChange(
            isChecked: Boolean,
            item: CommunicationPreferencesSwitchItem
    ) {
        when (item.type) {
            is CommunicationPreferencesSwitchItem.Type.CommunicationOptions -> onCommunicationsSwitchChange(
                    isChecked, item.type.commOptionModel
            )

            is CommunicationPreferencesSwitchItem.Type.OptOut -> onOptedOutPersonalizationSwitchChange(
                    isChecked,
                    item.type.subType
            )

            is CommunicationPreferencesSwitchItem.Type.PushNotification -> onCommunicationsPushSwitchChange(
                    isChecked, item.type.pushSource
            )
        }
    }

    /**
     * Returns the request body for Personalized Stay Experience.
     *
     * The value set to [isChecked] is inverted because the API representation of Personalized Stay Experience is inverted.
     *
     * If a user opts into Personalized Stay Experience ([isChecked] = true), then the API expects false (or N) as the request value.
     *
     * If a user opts out of Personalized Stay Experience ([isChecked] = false), the the API expects true (or Y) as the request value.
     *
     * @param isChecked the boolean state
     * @return the request body for Personalized Stay Experience
     */
    private fun getPersonalizedStayExperienceFeatureRequest(isChecked: Boolean) = createCustomerFeatureInput(
            featureType = ConsumerFeatureTypes.OPTED_OUT_PERSONALIZATION.rawValue,
            isToggle = isChecked.not()
    )

    /**
     * Returns the request body for Interest Based Ads.
     *
     * @param isChecked the boolean state
     * @return the request body for Interest Based Ads
     */
    private fun getInterestBasedAdsFeatureRequest(isChecked: Boolean) = createCustomerFeatureInput(
            featureType = ConsumerFeatureTypes.ALLOW_TARGETED_ADVERTISING.rawValue,
            isToggle = isChecked
    )

    fun onCommunicationsPushSwitchChange(isChecked: Boolean, pushSource: String) {
        // Implementation note: We're handling Push notification for Stay notification and MARRIOTT_GROUP_OFFERS_MARKETING
        viewModelScope.launch {
            if (pushSource.isPreferenceEnabled() != isChecked) {
                //update LD with selection.
                pushSource.setPushNotificationPreferenceItemSelection(isChecked)

                if (isChecked) {
                    pendingNotificationRequest = pushSource
                    sendEvent(CommunicationPreferencesViewModelEvent.RequestNotificationPermission)
                } else {
                    if (pushSource == STAY_NOTIFICATION) {
                        updateState { copy(showTripNotificationDialog = true) }
                    } else {
                        marketingPushRegister(false)
                    }
                }
            }
        }
    }

    fun onCommunicationsSwitchChange(
            isChecked: Boolean,
            commOptionModel: CommunicationOptionsModel
    ) {
        // Implementation note: We're making two network requests here, one for updating
        // communication preferences, and another one for updating customer feature.

        if (commOptionModel.subscribed != isChecked) {
            val updatedCommunicationOptionModelList: MutableList<CommunicationOptionsModel> =
                    ArrayList()
            commOptionModel.subscribed = isChecked
            updatedCommunicationOptionModelList.add(commOptionModel)
            val items = currentState.communicationPreferencesSectionList.flatMap { it.list }
                    .mapNotNull { (it.type as? CommunicationPreferencesSwitchItem.Type.CommunicationOptions)?.commOptionModel }

            val featuresByGroupList = createCustomerFeatureInputList(items)
            val updateCustomerFeaturesFlow = userRepository.updateCustomerFeatures(
                    featuresByGroupList
            ).filterTerminalValues()
            val updateCommunicationPreferencesFlow =
                    userRepository.updateUserCommunicationPreferences(
                            updatedCommunicationOptionModelList
                    ).filterTerminalValues()
            viewModelScope.launch {
                showFullScreenProgressLoader()
                combine(
                        updateCommunicationPreferencesFlow,
                        updateCustomerFeaturesFlow,
                        ::Pair
                ).collect {
                    if (it.first.isError || it.second.isError) {
                        handleError(
                                mrtContentResolver.getString(R.string.API_ERROR_API_IS_DOWN_MESSAGE)
                        )
                    } else {
                        hideFullScreenProgressLoader()
                    }
                }
            }
        }
    }

    fun onBackButtonClicked() {
        sendEvent(CommunicationPreferencesViewModelEvent.NavigateBack)
    }

    fun onUserSelectedNewPreferredLanguage(language: UserCommunicationPreferencesLanguageModel) {
        val preferredLanguageCode = language.code
        viewModelScope.launch {
            sendEvent(CommunicationPreferencesViewModelEvent.DisplayFullScreenProgressLoader(true))
            userRepository.updatePreferredLanguage(
                    preferredLanguageCode
            ).filterTerminalValues().collect { loadingState ->
                if (loadingState.isSuccess) {
                    updateState {
                        copy(
                                preferredLanguage = language,
                                selectedLanguage = language.name
                        )
                    }
                    sendEvent(
                            CommunicationPreferencesViewModelEvent.DisplayFullScreenProgressLoader(
                                    false
                            )
                    )
                } else {
                    handleError(
                            mrtContentResolver.getString(R.string.API_ERROR_API_IS_DOWN_MESSAGE)
                    )
                }
            }
        }
    }

    /**
     * Called by Fragment after the user has granted/declined permissions
     */
    fun notificationPermissionReceived(notificationPermissionGranted: Boolean) {
        if (!notificationPermissionGranted) {
            //flip toggle back to false, they didn't grant the permission
            if (pendingNotificationRequest == STAY_NOTIFICATION) {
                STAY_NOTIFICATION.setPushNotificationPreferenceItemSelection(false)
            } else {
                MARRIOTT_GROUP_OFFERS_MARKETING.setPushNotificationPreferenceItemSelection(false)
            }
        } else {
            if (pendingNotificationRequest == STAY_NOTIFICATION) {
                stayPushRegister(true)//always true from this flow
            } else {
                marketingPushRegister(true)//always true from this flow
            }
        }
        //reset the request thats pending
        pendingNotificationRequest = null
    }

    /**
     * If Push notification permission is denied permanently send event to display App Settings.
     */
    fun permissionDeniedPermanently() {
        updateState { copy(showNavigateToAppSettingsDialog = true) }
    }

    fun dismissNavigateToAppSettingsDialog() {
        updateState { copy(showNavigateToAppSettingsDialog = false) }
    }

    fun disableTripNotifications() {
        analytics.trackPreventNotificationOptOut(true)
        stayPushRegister(false)
        updateState { copy(showTripNotificationDialog = false) }
    }

    fun resetTripsNotificationToggle() {
        analytics.trackPreventNotificationOptOut(false)
        STAY_NOTIFICATION.setPushNotificationPreferenceItemSelection(true)
        updateState { copy(showTripNotificationDialog = false) }
    }

    private fun hideFullScreenProgressLoader() {
        sendEvent(CommunicationPreferencesViewModelEvent.DisplayFullScreenProgressLoader(false))
    }

    private fun showFullScreenProgressLoader() {
        sendEvent(CommunicationPreferencesViewModelEvent.DisplayFullScreenProgressLoader(true))
    }

    private fun handleError(errorMessage: String) {
        sendEvent(CommunicationPreferencesViewModelEvent.DisplayFullScreenProgressLoader(false))
        sendEvent(CommunicationPreferencesViewModelEvent.DisplayError(errorMessage))
    }

    /**
     * Create Features by Group Input list
     */
    private fun createCustomerFeatureInputList(
            items: List<CommunicationOptionsModel>
    ): List<CustomerFeatureInput> {
        val customerFeatureInputList: MutableList<CustomerFeatureInput> = ArrayList()

        val newToggleValue = items.find {
            it.methodCode.equals(
                    COMMUNICATION_PREFERENCE_METHOD_CODE_PS,
                    false
            )
        }?.subscribed == true
        if (countryCode.equals(StringConstants.KOREA_COUNTRY_CODE)) {
            /**
             * If the user resides in KR, and has already opted into consents 7 & 8,
             * then the toggle will be on (personalized marketing consent = Yes, Country = KR,
             * opt out personalization = No).
             * If the user opts out, then the following flags will be updated:
             * opt-out Personalization = Yes
             * Personalized_marketing_consent = No
             * Personalized_marketing_consent.country = KR
             */
            customerFeatureInputList.add(
                    createCustomerFeatureInput(
                            ConsumerFeatureTypes.PERSONALIZED_MARKETING_CONSENT.rawValue,
                            newToggleValue
                    )
            )
        }
        customerFeatureInputList.add(
                createCustomerFeatureInput(
                        ConsumerFeatureTypes.OPTED_OUT_PERSONALIZATION.rawValue,
                        newToggleValue.not()
                )
        )
        customerFeatureInputList.add(
                createCustomerFeatureInput(
                        ConsumerFeatureTypes.PERSONALIZED_MARKETING_CONSENT_COUNTRY.rawValue,
                        countryCode.toString()
                )
        )
        return customerFeatureInputList
    }

    /**
     * This method to be used when the value has to be Y/N based on toggle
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
     * This method to be used when value doesn't depend on toggle.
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

    /**
     * To display in Recyclerview,added three sections(Stay Notification,Marriott Group Offers and Marketing,Authorized Licensees Offers and Marketing
     * & Share your opinion) with Header,Communication option switches and Push switches and after that added language prefs.
     */
    private fun repositoryModelToCommunicationPreferencesSwitchItems(
            userInfoModel: UserInfoModel
    ): List<CommunicationPreferencesSection> {
        val emptyHeaderSectionItemsList = mutableListOf<CommunicationPreferencesSwitchItem>()

        if (countryCode != StringConstants.UNITED_STATES_COUNTRY_CODE) {
            emptyHeaderSectionItemsList.addAll(
                    getCommunicationSwitchesList(userInfoModel, AUTHORIZED_LICENSE)
            )

            userInfoModel.getPersonalizedAdsModel()?.let {
                emptyHeaderSectionItemsList.add(
                        CommunicationPreferencesSwitchItem(
                                CommunicationPreferencesSwitchItem.Type.OptOut(CommunicationPreferencesSwitchItem.OptOutType.ADS_ON),
                                mrtContentResolver.getString(
                                        R.string.COMMUNICATION_PREFERENCES_ADS_ON_PERSONALISATION_TITLE
                                ),
                                mrtContentResolver.getString(
                                        R.string.COMMUNICATION_PREFERENCES_ADS_ON_PERSONALISATION_SUBTITLE
                                ),
                                null,
                                it.value == CONSENT_YES
                        )
                )
            }
        }
        emptyHeaderSectionItemsList.addAll(
                getCommunicationSwitchesList(userInfoModel, SHARE_YOUR_OPINION)
        )

        userInfoModel.getOptedOutPersonalizationModel()?.let {
            emptyHeaderSectionItemsList.add(
                    CommunicationPreferencesSwitchItem(
                            CommunicationPreferencesSwitchItem.Type.OptOut(CommunicationPreferencesSwitchItem.OptOutType.STAY_EXPERIENCE),
                            mrtContentResolver.getString(
                                    R.string.COMMUNICATION_PREFERENCES_TOGGLE_OPTED_OUT_PERSONALISATION_TITLE
                            ),
                            mrtContentResolver.getString(
                                    R.string.COMMUNICATION_PREFERENCES_TOGGLE_OPTED_OUT_PERSONALISATION_SUBTITLE
                            ),
                            null,
                            it.value == CONSENT_NO
                    )
            )
        }

        return listOf(
                CommunicationPreferencesSection(
                        R.string.COMMUNICATION_PREFERENCES_SECTION_GROUP_TRIP_NOTIFICATIONS,
                        R.string.COMMUNICATION_PREFERENCES_STAY_NOTIFICATIONS_SECTION_TITLE,
                        getCommunicationSwitchesList(
                                userInfoModel, STAY_NOTIFICATION
                        ) + CommunicationPreferencesSwitchItem(
                                CommunicationPreferencesSwitchItem.Type.PushNotification(
                                        STAY_NOTIFICATION
                                ),
                                mrtContentResolver.getString(
                                        R.string.COMMUNICATION_PREFERENCES_PUSH_NOTIFICATION
                                ),
                                null,
                                STAY_NOTIFICATION,
                                userInfoModel.isNotificationSubscribed
                        )
                ),
                CommunicationPreferencesSection(
                        R.string.COMMUNICATION_PREFERENCES_GROUP_OFFERS_AND_MARKETING_TITLE,
                        R.string.COMMUNICATION_PREFERENCES_MARKETING_SECTION_TITLE,
                        getCommunicationSwitchesList(
                                userInfoModel, MARRIOTT_GROUP_OFFERS_MARKETING
                        ) + CommunicationPreferencesSwitchItem(
                                CommunicationPreferencesSwitchItem.Type.PushNotification(
                                        MARRIOTT_GROUP_OFFERS_MARKETING
                                ),
                                mrtContentResolver.getString(
                                        R.string.COMMUNICATION_PREFERENCES_PUSH_NOTIFICATION
                                ),
                                null,
                                MARRIOTT_GROUP_OFFERS_MARKETING,
                                notificationPreferences.getBoolean(
                                        SharedPreferenceConstants.NotificationPrefs.Keys.getMarketingPushNotificationStatusKey(
                                                authManager.customerIdOrEmpty
                                        ),
                                        false
                                )
                        )
                ),
                CommunicationPreferencesSection(
                        null,
                        null,
                        emptyHeaderSectionItemsList
                )
        )
    }

    /**
     * To get communication preferences switches list except push switch
     */
    private fun getCommunicationSwitchesList(
            userInfoModel: UserInfoModel,
            switchSection: String
    ): MutableList<CommunicationPreferencesSwitchItem> {
        val commSwitchesList: MutableList<CommunicationPreferencesSwitchItem> = ArrayList()

        communicationSwitchesDisplayOrder(userInfoModel).forEach { commOptionModel ->
            CommunicationSwitchOption.getTitle(
                    commOptionModel.typeCode,
                    commOptionModel.methodCode,
                    switchSection
            )?.let { title ->
                commOptionModel.label = mrtContentResolver.getString(title)
            }
            CommunicationSwitchOption.getDescription(
                    commOptionModel.typeCode,
                    commOptionModel.methodCode,
                    switchSection
            )?.let { description ->
                if (description == NO_DESCRIPTION_SWITCH) {
                    commOptionModel.typeDescription = ""
                } else {
                    if (commOptionModel.typeCode == COMMUNICATION_PREFERENCE_TYPE_CODE_PRTNR && shouldDisplayCnPreference(
                                userInfoModel
                        )
                    ) {
                        commOptionModel.typeDescription = mrtContentResolver.getString(
                                R.string.CN_COMMUNICATION_PREFERENCES_TOGGLE_OFFERS_SUBTITLE
                        )
                    } else {
                        commOptionModel.typeDescription = mrtContentResolver.getString(description)
                    }
                }
                commSwitchesList.add(
                        CommunicationPreferencesSwitchItem(
                                CommunicationPreferencesSwitchItem.Type.CommunicationOptions(
                                        commOptionModel
                                ), commOptionModel.label,
                                commOptionModel.typeDescription, switchSection,
                                commOptionModel.subscribed
                        )
                )
            }
        }
        return commSwitchesList
    }

    private fun shouldDisplayCnPreference(userInfoModel: UserInfoModel) =
        userInfoModel.addresses.isEmpty() || userInfoModel.addresses.primaryOrFirst()?.countryCode == Locale.CHINA.country

    private fun communicationSwitchesDisplayOrder(
            userInfoModel: UserInfoModel
    ): List<CommunicationOptionsModel> {
        val orderDisplayOptions: MutableList<CommunicationOptionsModel> = ArrayList()
        communicationSwitchDisplayOrder.forEach { order ->
            userInfoModel.communicationOptions?.filter { commOption ->
                order.methodCode.equals(commOption.methodCode) && order.typeCode.equals(
                        commOption.typeCode
                )
            }?.let {
                orderDisplayOptions.addAll(it)
            }
        }
        return orderDisplayOptions
    }

    private fun marketingPushRegister(enabled: Boolean) = viewModelScope.launch {
        sendEvent(CommunicationPreferencesViewModelEvent.DisplayFullScreenProgressLoader(true))
        if (pushNotificationRepository.initialize(
                    authManager.customerIdOrEmpty,
                    stayPushValue = STAY_NOTIFICATION.isPreferenceEnabled(),
                    marketingOptIn = enabled
            )
        ) {
            userRepository.toggleOffersPush(
                    isOffersSubscribed = enabled,
                    customerId = authManager.customerIdOrEmpty
            )
        }
        sendEvent(CommunicationPreferencesViewModelEvent.DisplayFullScreenProgressLoader(false))

        analytics.trackMarketingPushNotificationToggle()
    }

    private fun stayPushRegister(enabled: Boolean) = viewModelScope.launch {
        sendEvent(CommunicationPreferencesViewModelEvent.DisplayFullScreenProgressLoader(true))
        if (pushNotificationRepository.initialize(
                    authManager.customerIdOrEmpty,
                    stayPushValue = enabled,
                    marketingOptIn = MARRIOTT_GROUP_OFFERS_MARKETING.isPreferenceEnabled()
            )
        ) {
            userRepository.toggleStayPush(
                    stayPushInd = enabled,
                    deviceId = DeviceUtils.Application.getDeviceId(),
                    guestServiceId = pushNotificationRepository.getGuestServiceId()
            ).filterTerminalValues().first()
        }
        sendEvent(CommunicationPreferencesViewModelEvent.DisplayFullScreenProgressLoader(false))

        analytics.trackStayPushNotificationToggle()
    }

    private fun String.isPreferenceEnabled(): Boolean = getPreferenceItem()?.selected == true

    private fun String.getPreferenceItem(): CommunicationPreferencesSwitchItem? {
        return currentState.communicationPreferencesSectionList
                .flatMap { it.list }
                .find { (it.type as? CommunicationPreferencesSwitchItem.Type.PushNotification)?.pushSource == this }
    }

    private fun String.setPushNotificationPreferenceItemSelection(selected: Boolean) {
        updateState {
            copy(
                    communicationPreferencesSectionList = communicationPreferencesSectionList.map { section ->
                        if (section.list.any { (it.type as? CommunicationPreferencesSwitchItem.Type.PushNotification)?.pushSource == this@setPushNotificationPreferenceItemSelection }) {
                            section.copy(
                                    list = section.list.map { item ->
                                        if ((item.type as? CommunicationPreferencesSwitchItem.Type.PushNotification)?.pushSource == this@setPushNotificationPreferenceItemSelection) {
                                            item.copy(
                                                    selected = selected
                                            )
                                        } else item
                                    }
                            )
                        } else section
                    }
            )
        }
    }

}
