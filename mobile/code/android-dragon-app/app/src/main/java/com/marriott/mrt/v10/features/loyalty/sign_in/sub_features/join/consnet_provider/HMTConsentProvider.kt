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
import com.marriott.mrt.v10.features.loyalty.sign_in.sub_features.join.adapter_items.BodyConsentLinkItem
import com.marriott.mrt.v10.features.loyalty.sign_in.sub_features.join.adapter_items.TermAndConditionAction
import com.marriott.mrt.v10.features.loyalty.sign_in.sub_features.join.consnet_provider.BaseCnAndVnConsentProvider.Companion.LEFT_BOOK_TITLE_MARKS_IN_CN
import com.marriott.mrt.v10.features.loyalty.sign_in.sub_features.join.consnet_provider.BaseCnAndVnConsentProvider.Companion.RIGHT_BOOK_TITLE_MARKS_IN_CN
import com.marriott.mrt.v10.features.loyalty.sign_in.sub_features.join.view_model.JoinDialogViewModel
import com.marriott.mrt.v10.ui.common.recycler_view.adapter_model.SpacingItem

// Hong kong, Macau, Taiwan
class HMTConsentProvider(
        private val termsOfUseUrl: String,
        private val termsAndConditionUrl: String,
        private val privacyStatementUrl: String,
        private val contentResolver: MRTContentResolver,
) {

    private var joinCommonPrefsTwoSelected: Boolean = false
    private var joinCommonPrefsOneSelected: Boolean = false

    /**
     * To build marketing consent item list
     */
    fun buildMarketingConsentItemList(
            agreeConsentAction: AgreementConsentAction,
            termAndConditionAction: TermAndConditionAction,
    ): List<GenericItem> {
        val consentLinkList = getConsentLinkList()
        return listOf(
                SpacingItem(width = LayoutSize.MatchParent, height = LayoutSize.DP(14f)),
                // exclusive offers
                AgreementConsentItem(
                        agreeConsentType = AgreementConsentType.CN_JOIN_RECEIVE_PERSONALIZED_INFO,
                        content = contentResolver.getString(R.string.JOIN_HMT_NOW_COMM_PREFERENCES_TITLE_1),
                        checked = joinCommonPrefsOneSelected,
                        agreeConsentAction = agreeConsentAction,
                        textColor = R.color.alternate_text,
                        showDivider = false,
                ),
                AgreementConsentLinkItem(
                        agreeConsentType = AgreementConsentType.CN_JOIN_SHARE_PERSONAL_INFO,
                        content = contentResolver.getString(R.string.JOIN_HMT_NOW_COMM_PREFERENCES_TITLE_2),
                        checked = joinCommonPrefsTwoSelected,
                        linkList = consentLinkList,
                        agreeConsentAction = agreeConsentAction,
                        termAndConditionAction = termAndConditionAction,
                        textColor = R.color.alternate_text,
                        showDivider = false,
                ),
                BodyConsentLinkItem(
                        content = contentResolver.getString(R.string.JOIN_HMT_NOW_COMM_PREFERENCES_DESC),
                        linkList = consentLinkList,
                        termAndConditionAction = termAndConditionAction,
                        textColor = R.color.alternate_text,
                ),
                SpacingItem(width = LayoutSize.MatchParent, height = LayoutSize.DP(14f)),
        )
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

    private fun getConsentLinkList(linkTextColor: Int = R.color.default_text): List<HyperlinkItem> {
        return mutableListOf<HyperlinkItem>().apply {
            var termsOfUseText = contentResolver.getString(R.string.CN_CONSENT_TERMS_OF_USE_TEXT)
            var termsAndConditionsText = contentResolver.getString(R.string.JOIN_NOW_TERMS_AND_CONDITIONS)
            var privacyStatementText = contentResolver.getString(R.string.HMT_CONSENT_PRIVACY)

            // the Device language is DE but the country selected is China
            when {
                LocaleUtils.isDELocale() -> {
                    termsAndConditionsText = "Allgemeinen Geschäftsbedingungen zum Bonusprogramm"
                }

                LocaleUtils.isChineseLocale() -> {
                    termsOfUseText = "$LEFT_BOOK_TITLE_MARKS_IN_CN$termsOfUseText$RIGHT_BOOK_TITLE_MARKS_IN_CN"
                    termsAndConditionsText =
                            "$LEFT_BOOK_TITLE_MARKS_IN_CN$termsAndConditionsText$RIGHT_BOOK_TITLE_MARKS_IN_CN"
                    privacyStatementText =
                            "$LEFT_BOOK_TITLE_MARKS_IN_CN$privacyStatementText$RIGHT_BOOK_TITLE_MARKS_IN_CN"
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
                            termsAndConditionsText,
                            termsAndConditionUrl,
                            linkTextColor,
                            customStyle = R.style.Text_Label_XSmall_Alternate
                    )
            )
            add(
                    HyperlinkItem(
                            privacyStatementText,
                            privacyStatementUrl,
                            linkTextColor,
                            customStyle = R.style.Text_Label_XSmall_Alternate
                    )
            )
        }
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
