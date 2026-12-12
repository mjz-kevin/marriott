package com.marriott.mrt.v10.features.loyalty.sign_in.sub_features.join.consnet_provider

import com.apollographql.apollo3.api.Optional
import com.marriott.components.generic_adapter.GenericItem
import com.marriott.components.hyperlink.HyperlinkItem
import com.marriott.components.view_extensions.LayoutSize
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.EnrollmentCommunicationPreference
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.LookupInput
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.v10.core.util.LocaleUtils
import com.marriott.mrt.v10.features.loyalty.sign_in.sub_features.join.adapter_items.AgreementConsentAction
import com.marriott.mrt.v10.features.loyalty.sign_in.sub_features.join.adapter_items.AgreementConsentItem
import com.marriott.mrt.v10.features.loyalty.sign_in.sub_features.join.adapter_items.AgreementConsentLinkItem
import com.marriott.mrt.v10.features.loyalty.sign_in.sub_features.join.adapter_items.AgreementConsentType
import com.marriott.mrt.v10.features.loyalty.sign_in.sub_features.join.adapter_items.ComposeBodyConsentItem
import com.marriott.mrt.v10.features.loyalty.sign_in.sub_features.join.adapter_items.HeaderConsentItem
import com.marriott.mrt.v10.features.loyalty.sign_in.sub_features.join.adapter_items.TermAndConditionAction
import com.marriott.mrt.v10.features.loyalty.sign_in.sub_features.join.view_model.JoinDialogViewModel
import com.marriott.mrt.v10.ui.common.recycler_view.adapter_model.SpacingItem

class CNConsentProvider(
        cnOrVnPrivacyStatementUrl: String,
        cnOrVnTermsAndConditionUrl: String,
        private val termsOfUseUrl: String,
        private val contentResolver: MRTContentResolver,
) : BaseCnAndVnConsentProvider(
        cnOrVnPrivacyStatementUrl,
        cnOrVnTermsAndConditionUrl
) {
    private var joinCommonPrefsOneSelected: Boolean = false
    private var joinCommonPrefsTwoSelected: Boolean = false

    private var joinConsentAgreeAll: Int? = null

    private var joinConsentSensitiveDataCheckboxText: Int? = null
    private var joinConsentThirdPartyCheckboxText: Int? = null

    private var joinConsentSensitiveDataSelected: Boolean = false
    private var joinConsentThirdPartySelected: Boolean = false

    private var joinConsentSensitiveDataCheckboxColor: Int? = null

    private var joinConsentThirdPartyCheckboxColor: Int? = null

    /**
     * To build marketing consent item list
     */
    fun buildMarketingConsentItemList(
            agreeConsentAction: AgreementConsentAction,
            termAndConditionAction: TermAndConditionAction,
    ): List<GenericItem> {
        return listOf(
                // header
                ComposeBodyConsentItem(R.string.JOIN_CN_NOW_COMM_PREFERENCES_TITLE),
                // exclusive offers
                AgreementConsentItem(
                        agreeConsentType = AgreementConsentType.CN_JOIN_RECEIVE_PERSONALIZED_INFO,
                        content = contentResolver.getString(R.string.JOIN_CN_NOW_COMM_PREFERENCES_TITLE_1),
                        checked = joinCommonPrefsOneSelected,
                        agreeConsentAction = agreeConsentAction,
                        textColor = R.color.alternate_text,
                        showDivider = false,
                ),
                AgreementConsentLinkItem(
                        agreeConsentType = AgreementConsentType.CN_JOIN_SHARE_PERSONAL_INFO,
                        showDivider = false,
                        content = contentResolver.getString(R.string.JOIN_CN_NOW_COMM_PREFERENCES_TITLE_2),
                        checked = joinCommonPrefsTwoSelected,
                        linkList = getConsentLinkList(),
                        agreeConsentAction = agreeConsentAction,
                        termAndConditionAction = termAndConditionAction,
                        textColor = R.color.alternate_text,
                ),
                SpacingItem(height = LayoutSize.DP(14f)),
        )
    }

    /**
     * To build the core required consent item list
     * @param agreeConsentAction Callback when click the link on agreement consent item
     * @param termAndConditionAction Callback when click the link on term and condition item
     */
    override fun buildCoreRequiredConsentItemList(
            agreeConsentAction: AgreementConsentAction,
            termAndConditionAction: TermAndConditionAction,
    ): List<GenericItem> {
        return mutableListOf<GenericItem>().apply {
            // header
            add(
                    HeaderConsentItem(
                            content = contentResolver.getString(R.string.CN_CONSENT_REQUIRED_CONSENTS_TEXT),
                            textColor = R.color.alternate_text,
                    )
            )

            // agree all
            joinConsentAgreeAll?.let {
                add(
                        AgreementConsentItem(
                                agreeConsentType = AgreementConsentType.ALL,
                                showDivider = false,
                                content = contentResolver.getString(it),
                                checked = isAllConsentsSelected(),
                                agreeConsentAction = agreeConsentAction,
                                textColor = R.color.default_text,
                                checkBoxColor = R.color.checkbox,
                                textStyle = R.style.Text_SubTitle_Small,
                                textSize = R.dimen.text_size_body_small,
                        )
                )
            }

            // title
            joinConsentSubTitleText?.let {
                add(ComposeBodyConsentItem(it))
            }
            // agree processing my personal information
            joinConsentTermsCheckboxText?.let {
                add(
                        AgreementConsentLinkItem(
                                agreeConsentType = AgreementConsentType.CN_AND_VN_JOIN_PROCESSING_MY_PERSONAL_INFO,
                                showDivider = false,
                                content = contentResolver.getString(it),
                                linkList = getConsentLinkList(),
                                checked = joinConsentPrivacySelected,
                                agreeConsentAction = agreeConsentAction,
                                termAndConditionAction = termAndConditionAction,
                                textColor = joinConsentPrivacyTextColor ?: R.color.alternate_text,
                                checkBoxColor = joinConsentPrivacyCheckboxColor ?: R.color.checkbox,
                        )
                )
            }
            // agree provide my personal information cross border
            joinConsentCrossBorderCheckboxText?.let {
                add(
                        AgreementConsentItem(
                                agreeConsentType = AgreementConsentType.CN_AND_VN_JOIN_PROVIDE_MY_PERSONAL_INFO_CROSS_BORDER,
                                showDivider = false,
                                content = contentResolver.getString(it),
                                checked = joinConsentCrossBorderSelected,
                                agreeConsentAction = agreeConsentAction,
                                textColor = joinConsentCrossBorderTextColor ?: R.color.alternate_text,
                                checkBoxColor = joinConsentCrossBorderCheckboxColor ?: R.color.checkbox
                        )
                )
            }

            joinConsentSensitiveDataCheckboxText?.let {
                add(
                        AgreementConsentItem(
                                agreeConsentType = AgreementConsentType.CN_JOIN_PROVIDE_MY_PERSONAL_INFO_SENSITIVE_DATA,
                                showDivider = false,
                                content = contentResolver.getString(it),
                                checked = joinConsentSensitiveDataSelected,
                                agreeConsentAction = agreeConsentAction,
                                textColor = R.color.alternate_text,
                                checkBoxColor = joinConsentSensitiveDataCheckboxColor ?: R.color.checkbox,
                        )
                )
            }

            joinConsentThirdPartyCheckboxText?.let {
                add(
                        AgreementConsentItem(
                                agreeConsentType = AgreementConsentType.CN_JOIN_PROVIDE_MY_PERSONAL_INFO_THIRD_PARTY,
                                showDivider = false,
                                content = contentResolver.getString(it),
                                checked = joinConsentThirdPartySelected,
                                agreeConsentAction = agreeConsentAction,
                                textColor = R.color.alternate_text,
                                checkBoxColor = joinConsentThirdPartyCheckboxColor ?: R.color.checkbox,
                        )
                )
            }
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
     * Display the consent text
     */
    fun displayConsentText() {
        joinConsentAgreeAll = R.string.CN_CONSENT_REQUIRED_CONSENTS_AGREE_ALL
        joinConsentSubTitleText = R.string.CN_CONSENT_REQUIRED_CONSENTS_SUBTITLE_TEXT
        joinConsentTermsCheckboxText = R.string.JOIN_NOW_CN_CONSENT_TERMS_SWITCH_TEXT
        joinConsentPrivacyButtonText = R.string.CN_CONSENT_PRIVACY_STATEMENT_TEXT
        joinConsentCrossBorderCheckboxText = R.string.JOIN_NOW_CN_CONSENT_CROSS_BORDER_SWITCH_TEXT
        joinConsentCrossBorderPrivacyButtonText = R.string.CN_CONSENT_PRIVACY_STATEMENT_TEXT

        joinConsentSensitiveDataCheckboxText = R.string.JOIN_NOW_CN_CONSENT_SENSITIVE_DATA_SWITCH_TEXT
        joinConsentThirdPartyCheckboxText = R.string.JOIN_NOW_CN_CONSENT_THIRD_PARTY_SWITCH_TEXT
    }

    private fun getConsentLinkList(linkTextColor: Int = R.color.default_text): List<HyperlinkItem> {
        return mutableListOf<HyperlinkItem>().apply {
            var termsOfUseText = contentResolver.getString(R.string.CN_CONSENT_TERMS_OF_USE_TEXT)
            var termsAndConditions = contentResolver.getString(R.string.JOIN_NOW_CN_TERMS_AND_CONDITIONS)
            var privacyStatementText: String? = null
            joinConsentPrivacyButtonText?.let {
                privacyStatementText = contentResolver.getString(it)
            }
            // the Device language is DE but the country selected is China
            when {
                LocaleUtils.isDELocale() -> {
                    termsAndConditions = "Allgemeinen Geschäftsbedingungen zum Bonusprogramm"
                }

                LocaleUtils.isChineseLocale() -> {
                    termsOfUseText = "$LEFT_BOOK_TITLE_MARKS_IN_CN$termsOfUseText$RIGHT_BOOK_TITLE_MARKS_IN_CN"
                    termsAndConditions = "$LEFT_BOOK_TITLE_MARKS_IN_CN$termsAndConditions$RIGHT_BOOK_TITLE_MARKS_IN_CN"
                    if (privacyStatementText?.isNotEmpty() == true) {
                        privacyStatementText =
                                "$LEFT_BOOK_TITLE_MARKS_IN_CN$privacyStatementText$RIGHT_BOOK_TITLE_MARKS_IN_CN"
                    }
                }
            }
            add(
                    HyperlinkItem(
                            termsOfUseText,
                            termsOfUseUrl,
                            linkTextColor,
                            customStyle = R.style.Text_Label_XSmall_Alternate
                    )
            )
            add(
                    HyperlinkItem(
                            termsAndConditions,
                            cnOrVnTermsAndConditionUrl,
                            linkTextColor,
                            customStyle = R.style.Text_Label_XSmall_Alternate
                    )
            )
            privacyStatementText?.let {
                add(
                        HyperlinkItem(
                                it,
                                cnOrVnPrivacyStatementUrl,
                                linkTextColor,
                                customStyle = R.style.Text_Label_XSmall_Alternate
                        )
                )
            }
        }
    }

    override fun isCoreRequiredConsentSelected(): Boolean {
        return super.isCoreRequiredConsentSelected() && joinConsentSensitiveDataSelected && joinConsentThirdPartySelected
    }

    private fun isAllConsentsSelected() =
            isCoreRequiredConsentSelected() && joinCommonPrefsOneSelected && joinCommonPrefsTwoSelected

    override fun updateConsentStyle() {
        updateJoinConsentPrivacyColors(true)
        updateJoinConsentCrossBorderColors(true)
        updateJoinConsentSensitiveDataColors(true)
        updateJoinConsentThirdPartyColors(true)
    }

    override fun onConsentPrivacySelected() {
        joinConsentPrivacySelected = joinConsentPrivacySelected.not()
        updateJoinConsentPrivacyColors()
    }

    private fun updateJoinConsentPrivacyColors(isJoinClicked: Boolean = false) {
        joinConsentPrivacyCheckboxColor =
                if (isJoinClicked) getConsentCheckboxColor(joinConsentPrivacySelected)
                else null
    }

    override fun onConsentCrossBorderSelected() {
        joinConsentCrossBorderSelected = joinConsentCrossBorderSelected.not()
        updateJoinConsentCrossBorderColors()
    }

    private fun updateJoinConsentCrossBorderColors(isJoinClicked: Boolean = false) {
        joinConsentCrossBorderCheckboxColor =
                if (isJoinClicked) getConsentCheckboxColor(joinConsentCrossBorderSelected)
                else null
    }

    fun onConsentSensitiveDataSelected() {
        joinConsentSensitiveDataSelected = joinConsentSensitiveDataSelected.not()
        updateJoinConsentSensitiveDataColors()
    }

    private fun updateJoinConsentSensitiveDataColors(isJoinClicked: Boolean = false) {
        joinConsentSensitiveDataCheckboxColor =
                if (isJoinClicked) getConsentCheckboxColor(joinConsentSensitiveDataSelected)
                else null
    }

    fun onConsentThirdPartySelected() {
        joinConsentThirdPartySelected = joinConsentThirdPartySelected.not()
        updateJoinConsentThirdPartyColors()
    }

    private fun updateJoinConsentThirdPartyColors(isJoinClicked: Boolean = false) {
        joinConsentThirdPartyCheckboxColor =
                if (isJoinClicked) getConsentCheckboxColor(joinConsentThirdPartySelected)
                else null
    }

    fun onAgreeAllClicked() {
        // if consents are not all selected, reset all statuses to false, then they will be changed to true in following functions.
        if (!isAllConsentsSelected()) {
            joinConsentPrivacySelected = false
            joinConsentCrossBorderSelected = false
            joinConsentSensitiveDataSelected = false
            joinConsentThirdPartySelected = false

            joinCommonPrefsOneSelected = false
            joinCommonPrefsTwoSelected = false
        }

        onConsentPrivacySelected()
        onConsentCrossBorderSelected()
        onConsentSensitiveDataSelected()
        onConsentThirdPartySelected()

        onCommonPrefsOneSelected()
        onCommonPrefsTwoSelected()
    }

    fun getEnrollmentCommunicationPreferenceList(): MutableList<EnrollmentCommunicationPreference> =
            mutableListOf<EnrollmentCommunicationPreference>().apply {
                add(
                        EnrollmentCommunicationPreference(
                                optIn = Optional.presentIfNotNull(joinCommonPrefsOneSelected),
                                type = Optional.presentIfNotNull(LookupInput(JoinDialogViewModel.SUBSCRIPTION_OFFER))
                        )
                )
                add(
                        EnrollmentCommunicationPreference(
                                optIn = Optional.presentIfNotNull(joinCommonPrefsTwoSelected),
                                type = Optional.presentIfNotNull(
                                        LookupInput(JoinDialogViewModel.SUBSCRIPTION_OFFER_THIRD_PARTY)
                                )
                        )
                )
            }
}
