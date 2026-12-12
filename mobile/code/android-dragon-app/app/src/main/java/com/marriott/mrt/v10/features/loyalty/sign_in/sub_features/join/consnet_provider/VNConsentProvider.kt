package com.marriott.mrt.v10.features.loyalty.sign_in.sub_features.join.consnet_provider

import com.marriott.components.generic_adapter.GenericItem
import com.marriott.mrt.R
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.v10.features.loyalty.sign_in.sub_features.join.adapter_items.AgreementConsentAction
import com.marriott.mrt.v10.features.loyalty.sign_in.sub_features.join.adapter_items.AgreementConsentItem
import com.marriott.mrt.v10.features.loyalty.sign_in.sub_features.join.adapter_items.AgreementConsentType
import com.marriott.mrt.v10.features.loyalty.sign_in.sub_features.join.adapter_items.BodyConsentItem
import com.marriott.mrt.v10.features.loyalty.sign_in.sub_features.join.adapter_items.HeaderConsentItem
import com.marriott.mrt.v10.features.loyalty.sign_in.sub_features.join.adapter_items.TermAndConditionAction
import com.marriott.mrt.v10.features.loyalty.sign_in.sub_features.join.adapter_items.TermLinkConsentItem

open class VNConsentProvider(
        cnOrVnPrivacyStatementUrl: String,
        cnOrVnTermsAndConditionUrl: String,
        private val termsOfUseUrl: String,
        private val contentResolver: MRTContentResolver,
) : BaseCnAndVnConsentProvider(
        cnOrVnPrivacyStatementUrl,
        cnOrVnTermsAndConditionUrl
) {

    /**
     * Check whether all of the core required consents are agreed,
     * if not, display reminder by red style
     */
    fun isCoreRequiredSelected() = if (isCoreRequiredConsentSelected()) {
        true
    } else {
        if (joinConsentPrivacySelected.not()) {
            handlePrivacyNotSelected()
        } else if (joinConsentCrossBorderSelected.not()) {
            handleCrossBorderNotSelected()
        } else {
            handlePrivacyAndCrossBorderNotSelected()
        }
        false
    }

    /**
     * To build the core required consent item list
     * @param agreeConsentAction Callback when click the link on agreement consent item
     * @param termAndConditionAction Callback when click the link on term and condition item
     */
    override fun buildCoreRequiredConsentItemList(
            agreeConsentAction: AgreementConsentAction,
            termAndConditionAction: TermAndConditionAction
    ): List<GenericItem> {
        return mutableListOf<GenericItem>().apply {
            // header
            add(
                    HeaderConsentItem(
                            contentResolver.getString(R.string.CN_CONSENT_REQUIRED_CONSENTS_TEXT),
                            bgColor = R.color.card_border_default
                    )
            )
            // title
            joinConsentSubTitleText?.let {
                add(
                        BodyConsentItem(
                                contentResolver.getString(it),
                                false,
                                bgColor = R.color.card_border_default
                        )
                )
            }
            // agree processing my personal information
            joinConsentTermsCheckboxText?.let {
                add(
                        AgreementConsentItem(
                                agreeConsentType = AgreementConsentType.CN_AND_VN_JOIN_PROCESSING_MY_PERSONAL_INFO,
                                showDivider = false,
                                content = contentResolver.getString(it),
                                checked = joinConsentPrivacySelected,
                                agreeConsentAction = agreeConsentAction,
                                bgColor = R.color.card_border_default,
                                textColor = joinConsentPrivacyTextColor
                                        ?: R.color.default_text,
                                checkBoxColor = joinConsentPrivacyCheckboxColor
                                        ?: R.color.checkbox
                        )
                )
            }
            // terms
            addAll(buildCnAndVnConsentTermsItemList(termAndConditionAction))
            // agree provide my personal information cross border
            joinConsentCrossBorderCheckboxText?.let {
                add(
                        AgreementConsentItem(
                                agreeConsentType = AgreementConsentType.CN_AND_VN_JOIN_PROVIDE_MY_PERSONAL_INFO_CROSS_BORDER,
                                showDivider = false,
                                content = contentResolver.getString(it),
                                checked = joinConsentCrossBorderSelected,
                                agreeConsentAction = agreeConsentAction,
                                bgColor = R.color.card_border_default,
                                textColor = joinConsentCrossBorderTextColor
                                        ?: R.color.default_text,
                                checkBoxColor = joinConsentCrossBorderCheckboxColor
                                        ?: R.color.checkbox
                        )
                )
            }
        }
    }

    /**
     * Display the consent text
     */
    fun displayConsentText() {
        joinConsentSubTitleText = R.string.JOIN_NOW_VN_CONSENT_REQUIRED_CONSENTS_SUBTITLE_TEXT
        joinConsentTermsCheckboxText = R.string.JOIN_NOW_VN_CONSENT_PERSONAL_DATA_TERMS_TEXT
        joinConsentPrivacyButtonText = R.string.JOIN_NOW_GLOBAL_PRIVACY
        joinConsentCrossBorderCheckboxText = R.string.JOIN_NOW_VN_CONSENT_CROSS_BORDER_SWITCH_TEXT
        joinConsentCrossBorderPrivacyButtonText = R.string.JOIN_NOW_GLOBAL_PRIVACY
    }

    private fun handlePrivacyAndCrossBorderNotSelected() {
        handlePrivacyNotSelected()
        handleCrossBorderNotSelected()
    }

    private fun handlePrivacyNotSelected() {
        if (joinConsentPrivacySelected.not()) {
            handleConsentPrivacyNotSelected()
        }
    }

    private fun handleCrossBorderNotSelected() {
        if (joinConsentCrossBorderSelected.not()) {
            handleConsentCrossBorderNotSelected()
        }
    }

    private fun buildCnAndVnConsentTermsItemList(
            termAndConditionAction: TermAndConditionAction
    ): List<GenericItem> {
        return mutableListOf<GenericItem>().apply {
            add(
                    TermLinkConsentItem(
                            content = contentResolver.getString(
                                    R.string.CN_CONSENT_TERMS_OF_USE_TEXT
                            ),
                            termsUrl = termsOfUseUrl,
                            action = termAndConditionAction,
                            bgColor = R.color.card_border_default
                    )
            )
            add(
                    TermLinkConsentItem(
                            content = contentResolver.getString(
                                    R.string.JOIN_NOW_CN_TERMS_AND_CONDITIONS
                            ),
                            termsUrl = cnOrVnTermsAndConditionUrl,
                            action = termAndConditionAction,
                            bgColor = R.color.card_border_default
                    )
            )
            joinConsentPrivacyButtonText?.let {
                add(
                        TermLinkConsentItem(
                                content = contentResolver.getString(it),
                                termsUrl = cnOrVnPrivacyStatementUrl,
                                action = termAndConditionAction,
                                bgColor = R.color.card_border_default
                        )
                )
            }
        }
    }
}
