package com.marriott.mrt.v10.features.loyalty.sign_in.sub_features.join.consnet_provider

import com.apollographql.apollo3.api.Optional
import com.marriott.components.generic_adapter.GenericItem
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.EnrollmentCommunicationPreference
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.LookupInput
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.v10.features.loyalty.sign_in.sub_features.join.adapter_items.AgreementConsentAction
import com.marriott.mrt.v10.features.loyalty.sign_in.sub_features.join.adapter_items.AgreementConsentItem
import com.marriott.mrt.v10.features.loyalty.sign_in.sub_features.join.adapter_items.AgreementConsentType
import com.marriott.mrt.v10.features.loyalty.sign_in.sub_features.join.adapter_items.BodyConsentItem
import com.marriott.mrt.v10.features.loyalty.sign_in.sub_features.join.adapter_items.ConditionLinkConsentItem
import com.marriott.mrt.v10.features.loyalty.sign_in.sub_features.join.adapter_items.TermAndConditionAction
import com.marriott.mrt.v10.features.loyalty.sign_in.sub_features.join.view_model.JoinDialogViewModel
import java.util.Locale

data class CommonConsentProvider(
        var privacyUrl: String,
        private val californiaNoticeAndFinancialIncentivesUrl: String,
        private val yourPrivacyRightsUrl: String,
        private val termsOfUseUrl: String,
        private val contentResolver: MRTContentResolver,
        private var termsAndConditionStringRes: Int? = null,
        private var joinPrivacyStatement: Int? = null,
        var californiaNoticeAndFinancialIncentivesButtonText: Int? = null
) {

    private var joinCommPreferencesTitleRes1: Int =
            R.string.JOIN_NOW_COMM_PREFERENCES_TITLE_1 // APEC Marketing Consent Expanded by the US FSD-73528
    private var joinCommPreferencesTitleRes2: Int =
            R.string.JOIN_NOW_COMM_PREFERENCES_TITLE_2 // APEC Marketing Consent Expanded by the US FSD-73528
    private var joinCommonPrefsOneSelected: Boolean =
            false // The default value is used to show the checkbox de-selected by default
    private var joinCommonPrefsTwoSelected: Boolean =
            false // The default value is used to show the checkbox de-selected by default

    /**
     * to build common consent item list
     * @param isUSLocale The device locale is USA
     * @param agreeConsentAction Callback when click the link on agreement consent item
     */
    fun buildCommonConsentItemList(
            isUSLocale: Boolean,
            agreeConsentAction: AgreementConsentAction
    ): List<GenericItem> {
        return mutableListOf<GenericItem>().apply {
            add(
                    AgreementConsentItem(
                            agreeConsentType = AgreementConsentType.COMMON_CONSENT_PREFS_ONE_SELECTED,
                            content = contentResolver.getString(
                                    joinCommPreferencesTitleRes1
                            ),
                            checked = joinCommonPrefsOneSelected,
                            agreeConsentAction = agreeConsentAction
                    )
            )
            if (!isUSLocale) {
                add(
                        AgreementConsentItem(
                                agreeConsentType = AgreementConsentType.COMMON_CONSENT_PREFS_TWO_SELECTED,
                                content = contentResolver.getString(
                                        joinCommPreferencesTitleRes2
                                ),
                                checked = joinCommonPrefsTwoSelected,
                                agreeConsentAction = agreeConsentAction
                        )
                )
            }
        }
    }

    /**
     * To build the common terms and condition item list
     * @param showPrivacyRights show the privacy rights
     * @param action Callback when click the link on term and condition item
     */
    fun buildCommonTermsAndConditionItemList(
            showPrivacyRights: Boolean,
            action: TermAndConditionAction
    ): List<GenericItem> {
        return mutableListOf<GenericItem>().apply {
            // body
            termsAndConditionStringRes?.let {
                add(
                        BodyConsentItem(
                                contentResolver.getString(it),
                                false,
                                R.style.Text_Label_XSmall
                        )
                )
            }
            addAll(buildCommonConsentConditionsItemList(action))

            if (showPrivacyRights) {
                add(
                        ConditionLinkConsentItem(
                                content = contentResolver.getString(R.string.YOUR_PRIVACY_CHOICES),
                                conditionUrl = yourPrivacyRightsUrl,
                                action = action
                        )
                )
            }
            californiaNoticeAndFinancialIncentivesButtonText?.let {
                add(
                        ConditionLinkConsentItem(
                                content = contentResolver.getString(it),
                                conditionUrl = californiaNoticeAndFinancialIncentivesUrl,
                                action = action
                        )
                )
            }
        }
    }

    /**
     * Display the common preference text by if the device Locale is Asia Pacific
     * @param isAsiaPacificLocal The device Locale is Asia Pacific
     */
    fun displayCommonPreferenceText(isAsiaPacificLocal: Boolean) {
        if (isAsiaPacificLocal) {
            joinCommPreferencesTitleRes1 = R.string.JOIN_NOW_ASIA_PACIFIC_PREFERENCES_TITLE_1
            joinCommPreferencesTitleRes2 = R.string.JOIN_NOW_ASIA_PACIFIC_PREFERENCES_TITLE_2
        } else {
            joinCommPreferencesTitleRes1 = R.string.JOIN_NOW_COMM_PREFERENCES_TITLE_1
            joinCommPreferencesTitleRes2 = R.string.JOIN_NOW_COMM_PREFERENCES_TITLE_2
        }
    }

    /**
     * Display the different text of terms and condition via the country code is Korea or not
     * @param isKRCompliance The country code is Korea
     */
    fun displayTermsAndCondition(isKRCompliance: Boolean) {
        when {
            isKRCompliance -> {
                termsAndConditionStringRes = R.string.JOIN_NOW_TERMS_CONDITIONS_KR_TITLE
                joinPrivacyStatement = R.string.JOIN_NOW_KR_TERMS_AND_CONDITIONS
            }

            else -> {
                termsAndConditionStringRes = R.string.JOIN_NOW_TERMS_CONDITIONS_TITLE
                joinPrivacyStatement = R.string.JOIN_NOW_PRIVACY_STATEMENT
            }
        }
    }

    /**
     * To package the result of Communication Preference to a MutableList
     * @param countryCode country code String
     * @return the list of common communication preferences (MICON & TPCON consents)
     */
    fun getEnrollmentCommunicationPreferenceList(
            countryCode: String
    ): MutableList<EnrollmentCommunicationPreference> =
            mutableListOf<EnrollmentCommunicationPreference>().apply {
                add(
                        EnrollmentCommunicationPreference(
                                optIn = Optional.presentIfNotNull(
                                        joinCommonPrefsOneSelected
                                ),
                                type = Optional.presentIfNotNull(
                                        LookupInput(JoinDialogViewModel.SUBSCRIPTION_OFFER)
                                )
                        )
                )
                if (countryCode != Locale.US.country) {
                    add(
                            EnrollmentCommunicationPreference(
                                    optIn = Optional.presentIfNotNull(
                                            joinCommonPrefsTwoSelected
                                    ),
                                    type = Optional.presentIfNotNull(
                                            LookupInput(
                                                    JoinDialogViewModel.SUBSCRIPTION_OFFER_THIRD_PARTY
                                            )
                                    )
                            )
                    )
                }
            }

    /**
     * To change the status of first common preference consent
     */
    fun onCommonPrefsOneSelected() {
        joinCommonPrefsOneSelected = joinCommonPrefsOneSelected.not()
    }

    /**
     * To change the status of second common preference consent
     */
    fun onCommonPrefsTwoSelected() {
        joinCommonPrefsTwoSelected = joinCommonPrefsTwoSelected.not()
    }

    /**
     * To update Marriott and Third Party consent pre-selection states
     * @param countryCode country code String
     */
    fun updateCommonConsentPrefsPreSelection(countryCode: String) {
        if (countryCode == Locale.US.country) {
            joinCommonPrefsOneSelected = true
        } else {
            joinCommonPrefsOneSelected = false
            joinCommonPrefsTwoSelected = false
        }
    }

    private fun buildCommonConsentConditionsItemList(
            action: TermAndConditionAction
    ): List<GenericItem> {
        return mutableListOf<GenericItem>().apply {
            add(
                    ConditionLinkConsentItem(
                            content = contentResolver.getString(R.string.JOIN_NOW_TERMS_OF_USE),
                            conditionUrl = termsOfUseUrl,
                            action = action
                    )
            )
            joinPrivacyStatement?.let {
                add(
                        ConditionLinkConsentItem(
                                content = contentResolver.getString(it),
                                conditionUrl = privacyUrl,
                                action = action
                        )
                )
            }
        }
    }
}
