package com.marriott.mrt.v10.features.loyalty.sign_in.sub_features.join.consnet_provider

import android.content.SharedPreferences
import com.apollographql.apollo3.api.Optional
import com.marriott.components.generic_adapter.GenericItem
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.EnrollmentCommunicationPreference
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.EnrollmentPrivacyConsentTypes
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.EnrollmentPrivacyConsents
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.LookupInput
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.v10.core.persistence.SharedPreferenceConstants
import com.marriott.mrt.v10.features.loyalty.sign_in.sub_features.join.adapter_items.AgreementConsentAction
import com.marriott.mrt.v10.features.loyalty.sign_in.sub_features.join.adapter_items.AgreementConsentItem
import com.marriott.mrt.v10.features.loyalty.sign_in.sub_features.join.adapter_items.AgreementConsentType
import com.marriott.mrt.v10.features.loyalty.sign_in.sub_features.join.adapter_items.BodyConsentItem
import com.marriott.mrt.v10.features.loyalty.sign_in.sub_features.join.adapter_items.HeaderConsentItem
import com.marriott.mrt.v10.features.loyalty.sign_in.sub_features.join.view_model.JoinDialogViewModel
import javax.inject.Named

class KRConsentProvider(
        private val collectionUserPersonalDataUrl: String,
        private val provisionsPersonalDataUrl: String,
        private val personalDataUseMarketingUrl: String,
        private val provisionDataUseMarketingUrl: String,
        private val provisionDataUseCrossBorderMarketingUrl: String,
        private val marketingChannelUrl: String,
        private val joinKrConsentCollectionPersonalizedUrl: String,
        private val joinKrConsentProvisionPersonalizedUrl: String,
        private val joinKrConsentProvisionCrossBorderPersonalizedUrl: String,
        private val contentResolver: MRTContentResolver,
        @Named(SharedPreferenceConstants.KoreanConsentPrefs.NAME) val koreanSharedPrefs: SharedPreferences,
) {

    private var joinKrPrefsAllSelected: Boolean = false
    private var joinKrCollectionUsageSelected: Boolean = false
    private var joinKrCrossBorderSelected: Boolean = false
    private var joinKrConsentCollectionSelected: Boolean = false
    private var joinKrConsentProvisionSelected: Boolean = false
    private var joinKrConsentCrossBorderMarketingSelected: Boolean = false
    private var joinKrConsentElectronicSelected: Boolean = false
    private var isJoinKrConsentProvisionPersonalizedSelected: Boolean = false
    private var isJoinKrConsentProvisionCrossBorderPersonalizedSelected: Boolean = false
    private var isJoinKrConsentCollectionPersonalizedSelected: Boolean = false

    /**
     * To agree all consents
     */
    fun onAllKRConsentSelected() {
        this.joinKrPrefsAllSelected = joinKrPrefsAllSelected.not()
        this.joinKrCollectionUsageSelected = joinKrPrefsAllSelected
        this.joinKrCrossBorderSelected = joinKrPrefsAllSelected
        this.joinKrConsentCollectionSelected = joinKrPrefsAllSelected
        this.joinKrConsentProvisionSelected = joinKrPrefsAllSelected
        this.joinKrConsentElectronicSelected = joinKrPrefsAllSelected
        this.isJoinKrConsentCollectionPersonalizedSelected = joinKrPrefsAllSelected
        this.isJoinKrConsentProvisionPersonalizedSelected = joinKrPrefsAllSelected
        this.joinKrConsentCrossBorderMarketingSelected = joinKrPrefsAllSelected
        this.isJoinKrConsentProvisionCrossBorderPersonalizedSelected = joinKrPrefsAllSelected
    }

    /**
     * To select consent to collect and use personal data
     */
    fun onKrPersonalDataSelected() {
        joinKrCollectionUsageSelected = joinKrCollectionUsageSelected.not()
        joinKrPrefsAllSelected = joinKrCollectionUsageSelected &&
                joinKrCrossBorderSelected &&
                joinKrConsentCollectionSelected &&
                joinKrConsentProvisionSelected &&
                joinKrConsentElectronicSelected &&
                isJoinKrConsentCollectionPersonalizedSelected &&
                isJoinKrConsentProvisionPersonalizedSelected &&
                joinKrConsentCrossBorderMarketingSelected &&
                isJoinKrConsentProvisionCrossBorderPersonalizedSelected
    }

    /**
     *To select Consent to cross-border transfer of Personal Data.
     */
    fun onKrCrossBorderSelected() {
        joinKrCrossBorderSelected = joinKrCrossBorderSelected.not()
        joinKrPrefsAllSelected = joinKrCollectionUsageSelected && joinKrCrossBorderSelected &&
                joinKrConsentCollectionSelected &&
                joinKrConsentProvisionSelected &&
                joinKrConsentElectronicSelected &&
                isJoinKrConsentCollectionPersonalizedSelected &&
                isJoinKrConsentProvisionPersonalizedSelected &&
                joinKrConsentCrossBorderMarketingSelected &&
                isJoinKrConsentProvisionCrossBorderPersonalizedSelected
    }

    /**
     * To select consent to collect and use the personal data for personalized marketing notification
     */
    fun onKrConsentCollectionSelected() {
        joinKrConsentCollectionSelected = joinKrConsentCollectionSelected.not()
        joinKrPrefsAllSelected = joinKrCollectionUsageSelected && joinKrCrossBorderSelected &&
                joinKrConsentCollectionSelected &&
                joinKrConsentProvisionSelected &&
                joinKrConsentElectronicSelected &&
                isJoinKrConsentCollectionPersonalizedSelected &&
                isJoinKrConsentProvisionPersonalizedSelected &&
                joinKrConsentCrossBorderMarketingSelected &&
                isJoinKrConsentProvisionCrossBorderPersonalizedSelected
    }

    /**
     * To select consent to provide personal data for pushing personalized marketing notification
     */
    fun onKrConsentProvisionSelected() {
        joinKrConsentProvisionSelected = joinKrConsentProvisionSelected.not()
        joinKrPrefsAllSelected = joinKrCollectionUsageSelected && joinKrCrossBorderSelected &&
                joinKrConsentCollectionSelected &&
                joinKrConsentProvisionSelected &&
                joinKrConsentElectronicSelected &&
                isJoinKrConsentCollectionPersonalizedSelected &&
                isJoinKrConsentProvisionPersonalizedSelected &&
                joinKrConsentCrossBorderMarketingSelected &&
                isJoinKrConsentProvisionCrossBorderPersonalizedSelected
    }

    /**
     * To select Consent to cross-border transfer of Personal Data for marketing purposes.
     */
    fun onKrConsentCrossBorderMarketingSelected() {
        joinKrConsentCrossBorderMarketingSelected = joinKrConsentCrossBorderMarketingSelected.not()
        joinKrPrefsAllSelected = joinKrCollectionUsageSelected && joinKrCrossBorderSelected &&
                joinKrConsentCollectionSelected &&
                joinKrConsentProvisionSelected &&
                joinKrConsentElectronicSelected &&
                isJoinKrConsentCollectionPersonalizedSelected &&
                isJoinKrConsentProvisionPersonalizedSelected &&
                joinKrConsentCrossBorderMarketingSelected &&
                isJoinKrConsentProvisionCrossBorderPersonalizedSelected
    }

    /**
     * To select consent to accept the marketing notification
     */
    fun onKrConsentElectronicSelected() {
        joinKrConsentElectronicSelected = joinKrConsentElectronicSelected.not()
        joinKrPrefsAllSelected = joinKrCollectionUsageSelected && joinKrCrossBorderSelected &&
                joinKrConsentCollectionSelected &&
                joinKrConsentProvisionSelected &&
                joinKrConsentElectronicSelected &&
                isJoinKrConsentCollectionPersonalizedSelected &&
                isJoinKrConsentProvisionPersonalizedSelected &&
                joinKrConsentCrossBorderMarketingSelected &&
                isJoinKrConsentProvisionCrossBorderPersonalizedSelected
    }

    /**
     * To select consent to collection and use of Personal Data for personalized services.
     */
    fun onKrConsentCollectionPersonalizedSelected() {
        isJoinKrConsentCollectionPersonalizedSelected = isJoinKrConsentCollectionPersonalizedSelected.not()
        joinKrPrefsAllSelected = joinKrCollectionUsageSelected && joinKrCrossBorderSelected &&
                joinKrConsentCollectionSelected &&
                joinKrConsentProvisionSelected &&
                joinKrConsentElectronicSelected &&
                isJoinKrConsentCollectionPersonalizedSelected &&
                isJoinKrConsentProvisionPersonalizedSelected &&
                joinKrConsentCrossBorderMarketingSelected &&
                isJoinKrConsentProvisionCrossBorderPersonalizedSelected
    }

    /**
     * To select Consent to provision and cross-border provision of Personal Data for personalized services.
     */
    fun onKrConsentProvisionPersonalDataPersonalizedSelected() {
        isJoinKrConsentProvisionPersonalizedSelected = isJoinKrConsentProvisionPersonalizedSelected.not()
        joinKrPrefsAllSelected = joinKrCollectionUsageSelected && joinKrCrossBorderSelected &&
                joinKrConsentCollectionSelected &&
                joinKrConsentProvisionSelected &&
                joinKrConsentElectronicSelected &&
                isJoinKrConsentCollectionPersonalizedSelected &&
                isJoinKrConsentProvisionPersonalizedSelected &&
                joinKrConsentCrossBorderMarketingSelected &&
                isJoinKrConsentProvisionCrossBorderPersonalizedSelected
    }

    /**
     * To select Consent to cross-border transfer of Personal Data for personalized services.
     */
    fun onKrConsentProvisionCrossBorderPersonalDataPersonalizedSelected() {
        isJoinKrConsentProvisionCrossBorderPersonalizedSelected = isJoinKrConsentProvisionCrossBorderPersonalizedSelected.not()
        joinKrPrefsAllSelected = joinKrCollectionUsageSelected && joinKrCrossBorderSelected &&
                joinKrConsentCollectionSelected &&
                joinKrConsentProvisionSelected &&
                joinKrConsentElectronicSelected &&
                isJoinKrConsentCollectionPersonalizedSelected &&
                isJoinKrConsentProvisionPersonalizedSelected &&
                joinKrConsentCrossBorderMarketingSelected &&
                isJoinKrConsentProvisionCrossBorderPersonalizedSelected
    }

    /**
     * Check if all required consents are agreed. if not return the resource Id of error message
     */
    fun isAllReadyToSubmit(): Int {
        val result: Int
        if ((joinKrCollectionUsageSelected && joinKrCrossBorderSelected).not()) {
            /**
             * both required check box should selected else show error msg
             */

            result = R.string.JOIN_NOW_KR_CONSENT_REQUIRED_ERROR_TEXT
        } else if ((isJoinKrConsentProvisionPersonalizedSelected or isJoinKrConsentCollectionPersonalizedSelected or isJoinKrConsentProvisionCrossBorderPersonalizedSelected) and
                (isJoinKrConsentProvisionPersonalizedSelected and isJoinKrConsentCollectionPersonalizedSelected and isJoinKrConsentProvisionCrossBorderPersonalizedSelected).not()
        ) {
            /**
             * both required check box should selected else show error msg
             */

            result = R.string.GPC_CONSENT_JOIN_ERROR_ALL_OR_NONE
        } else if ((joinKrConsentCollectionSelected or joinKrConsentProvisionSelected or joinKrConsentElectronicSelected or joinKrConsentCrossBorderMarketingSelected) and
                (joinKrConsentCollectionSelected and joinKrConsentProvisionSelected and joinKrConsentElectronicSelected and joinKrConsentCrossBorderMarketingSelected).not()
        ) {
            /**
             *Either all Optional check should be selected or non should be selected else show error msg
             */
            result = R.string.JOIN_NOW_KR_CONSENT_OPTIONAL_ERROR_TEXT
        } else {
            result = Int.MIN_VALUE
        }

        return result
    }

    /**
     * Save the value to SharePreference when all terms are accepted
     */
    fun saveIsAllTermsAccepted() {
        if (joinKrConsentCollectionSelected and joinKrConsentProvisionSelected and joinKrConsentElectronicSelected and isJoinKrConsentProvisionCrossBorderPersonalizedSelected) {
            koreanSharedPrefs.edit().putBoolean(
                    SharedPreferenceConstants.KoreanConsentPrefs.Keys.IS_ALL_TERMS_ACCEPTED,
                    true
            )?.apply()
        }
    }

    /**
     * Fetch the result of all core required consents are agreed or not
     * return true if all core required consents are agreed,
     * otherwise return false
     */
    fun isAgreeAllRequiredConsent() = joinKrCollectionUsageSelected && joinKrCrossBorderSelected

    /**
     * To build Korea consent items,
     * @param agreeConsentAction Callback when the user click the consent item
     */
    fun buildKrConsentItemList(agreeConsentAction: AgreementConsentAction): List<GenericItem> {
        return mutableListOf<GenericItem>().apply {
            // header
            add(
                    HeaderConsentItem(
                            content = contentResolver.getString(
                                    R.string.KOREAN_JOIN_MAIN_LABEL_TEXT
                            )
                    )
            )
            // agree all
            add(getKrConsentAgreeAllItem(agreeConsentAction))
            // Required consents
            addAll(getKrConsentRequiredItem(agreeConsentAction))
            // category 1: receive information relating to offers or promotions from the Marriott Group and third parties
            add(
                    BodyConsentItem(
                            content = contentResolver.getString(
                                    R.string.KOREAN_CONSENT_ALL_SUBTITLE
                            )
                    )
            )
            // Optional consents
            addAll(getKrConsentPromotionOptionalItem(agreeConsentAction))
            // category 2: receive personalized services provided by the Marriott Group based on my Personal Data.
            add(
                    BodyConsentItem(
                            content = contentResolver.getString(
                                    R.string.KOREAN_CONSENT_PERSONALIZED_SUBTITLE
                            )
                    )
            )
            // Optional consents
            addAll(getKrConsentPersonalizedServicesOptionalItem(agreeConsentAction))
        }
    }

    /**
     * To package the result of Communication Preference to a MutableList
     */
    fun getEnrollmentCommunicationPreference(): MutableList<EnrollmentCommunicationPreference> {
        val preferenceList: MutableList<EnrollmentCommunicationPreference> = arrayListOf()
        preferenceList.add(
                EnrollmentCommunicationPreference(
                        optIn = Optional.presentIfNotNull(isSubscriptionOffer()),
                        type = Optional.presentIfNotNull(
                                LookupInput(JoinDialogViewModel.SUBSCRIPTION_OFFER)
                        )
                )
        )
        preferenceList.add(
                EnrollmentCommunicationPreference(
                        optIn = Optional.presentIfNotNull(
                                (isSubscriptions3rdParty())
                        ),
                        type = Optional.presentIfNotNull(
                                LookupInput(JoinDialogViewModel.SUBSCRIPTION_OFFER_THIRD_PARTY)
                        )
                )
        )

        return preferenceList
    }

    /**
     * To package the result of privacy consents to a MutableList
     */
    fun getEnrollmentPrivacyConsent(): MutableList<EnrollmentPrivacyConsents> {
        val privacyConsentsList: MutableList<EnrollmentPrivacyConsents> = arrayListOf()
        privacyConsentsList.add(
                EnrollmentPrivacyConsents(
                        code = Optional.presentIfNotNull(
                                EnrollmentPrivacyConsentTypes.PERSONALIZED_MARKETING_CONSENT
                        ),
                        optIn = Optional.presentIfNotNull(isPersonalizedMarketingConsent())
                )
        )

        return privacyConsentsList
    }

    private fun isSubscriptionOffer() = joinKrConsentCollectionSelected &&
            joinKrConsentProvisionSelected &&
            joinKrConsentElectronicSelected &&
            isJoinKrConsentCollectionPersonalizedSelected &&
            isJoinKrConsentProvisionPersonalizedSelected &&
            joinKrConsentCrossBorderMarketingSelected &&
            isJoinKrConsentProvisionCrossBorderPersonalizedSelected

    private fun isSubscriptions3rdParty() = joinKrConsentCollectionSelected &&
            joinKrConsentProvisionSelected &&
            joinKrConsentElectronicSelected &&
            joinKrConsentCrossBorderMarketingSelected

    private fun isPersonalizedMarketingConsent() = isJoinKrConsentProvisionPersonalizedSelected &&
            isJoinKrConsentCollectionPersonalizedSelected &&
            isJoinKrConsentProvisionCrossBorderPersonalizedSelected

    private fun getKrConsentAgreeAllItem(agreeConsentAction: AgreementConsentAction): GenericItem {
        return AgreementConsentItem(
                agreeConsentType = AgreementConsentType.KOREAN_JOIN_MAIN_CONSENT_TEXT,
                content = contentResolver.getString(R.string.KOREAN_JOIN_MAIN_CONSENT_TEXT),
                checked = joinKrPrefsAllSelected,
                agreeConsentAction = agreeConsentAction
        )
    }

    private fun getKrConsentRequiredItem(
            agreeConsentAction: AgreementConsentAction
    ): List<AgreementConsentItem> {
        return listOf(
                AgreementConsentItem(
                        agreeConsentType = AgreementConsentType.KOREAN_JOIN_COLLECTION_USAGE_TEXT,
                        content = contentResolver.getString(
                                R.string.KOREAN_JOIN_COLLECTION_USAGE_TEXT
                        ),
                        checked = joinKrCollectionUsageSelected,
                        termsUrl = collectionUserPersonalDataUrl,
                        agreeConsentAction = agreeConsentAction
                ),
                AgreementConsentItem(
                        agreeConsentType = AgreementConsentType.KOREAN_JOIN_CROSS_BORDER_TEXT,
                        content = contentResolver.getString(R.string.KOREAN_JOIN_CROSS_BORDER_TEXT),
                        checked = joinKrCrossBorderSelected,
                        termsUrl = provisionsPersonalDataUrl,
                        agreeConsentAction = agreeConsentAction
                )
        )
    }

    private fun getKrConsentPromotionOptionalItem(
            agreeConsentAction: AgreementConsentAction
    ): List<GenericItem> {
        return listOf(
                AgreementConsentItem(
                        agreeConsentType = AgreementConsentType.KOREAN_CONSENT_COLLECTION_SWITCH_TEXT,
                        content = contentResolver.getString(
                                R.string.KOREAN_CONSENT_COLLECTION_SWITCH_TEXT
                        ),
                        checked = joinKrConsentCollectionSelected,
                        termsUrl = personalDataUseMarketingUrl,
                        agreeConsentAction = agreeConsentAction
                ),
                AgreementConsentItem(
                        agreeConsentType = AgreementConsentType.KOREAN_CONSENT_PROVISION_SWITCH_TEXT,
                        content = contentResolver.getString(
                                R.string.KOREAN_CONSENT_PROVISION_SWITCH_TEXT
                        ),
                        checked = joinKrConsentProvisionSelected,
                        termsUrl = provisionDataUseMarketingUrl,
                        agreeConsentAction = agreeConsentAction
                ),
                AgreementConsentItem(
                        agreeConsentType = AgreementConsentType.KOREAN_CONSENT_CROSS_BORDER_MARKETING_SWITCH_TEXT,
                        content = contentResolver.getString(
                                R.string.KOREAN_CONSENT_CROSS_BORDER_MARKETING_SWITCH_TEXT
                        ),
                        checked = joinKrConsentCrossBorderMarketingSelected,
                        termsUrl = provisionDataUseCrossBorderMarketingUrl,
                        agreeConsentAction = agreeConsentAction
                ),
                AgreementConsentItem(
                        agreeConsentType = AgreementConsentType.KOREAN_CONSENT_ELECTRONIC_SWITCH_TEXT,
                        content = contentResolver.getString(
                                R.string.KOREAN_CONSENT_ELECTRONIC_SWITCH_TEXT
                        ),
                        checked = joinKrConsentElectronicSelected,
                        termsUrl = marketingChannelUrl,
                        agreeConsentAction = agreeConsentAction
                )
        )
    }

    private fun getKrConsentPersonalizedServicesOptionalItem(
            agreeConsentAction: AgreementConsentAction
    ): List<GenericItem> {
        return listOf(
                AgreementConsentItem(
                        agreeConsentType = AgreementConsentType.KOREAN_CONSENT_COLLECTION_PERSONALIZED_SWITCH_TEXT,
                        content = contentResolver.getString(
                                R.string.KOREAN_CONSENT_COLLECTION_PERSONALIZED_SWITCH_TEXT
                        ),
                        checked = isJoinKrConsentCollectionPersonalizedSelected,
                        termsUrl = joinKrConsentCollectionPersonalizedUrl,
                        agreeConsentAction = agreeConsentAction
                ),
                AgreementConsentItem(
                        agreeConsentType = AgreementConsentType.KOREAN_CONSENT_PROVISION_PERSONALIZED_SWITCH_TEXT,
                        content = contentResolver.getString(
                                R.string.KOREAN_CONSENT_PROVISION_PERSONALIZED_SWITCH_TEXT
                        ),
                        checked = isJoinKrConsentProvisionPersonalizedSelected,
                        termsUrl = joinKrConsentProvisionPersonalizedUrl,
                        agreeConsentAction = agreeConsentAction
                ),
                AgreementConsentItem(
                        agreeConsentType = AgreementConsentType.KOREAN_CONSENT_CROSS_BORDER_PERSONAL_SWITCH_TEXT,
                        content = contentResolver.getString(
                                R.string.KOREAN_CONSENT_CROSS_BORDER_PERSONAL_SWITCH_TEXT
                        ),
                        checked = isJoinKrConsentProvisionCrossBorderPersonalizedSelected,
                        termsUrl = joinKrConsentProvisionCrossBorderPersonalizedUrl,
                        agreeConsentAction = agreeConsentAction
                )
        )
    }
}
