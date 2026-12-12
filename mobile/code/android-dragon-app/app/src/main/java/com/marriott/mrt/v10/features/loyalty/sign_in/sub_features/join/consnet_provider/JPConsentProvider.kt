package com.marriott.mrt.v10.features.loyalty.sign_in.sub_features.join.consnet_provider

import com.marriott.components.generic_adapter.GenericItem
import com.marriott.mrt.R
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.v10.features.loyalty.sign_in.sub_features.join.adapter_items.BodyConsentItem
import com.marriott.mrt.v10.features.loyalty.sign_in.sub_features.join.adapter_items.ConditionLinkConsentItem
import com.marriott.mrt.v10.features.loyalty.sign_in.sub_features.join.adapter_items.TermAndConditionAction

class JPConsentProvider(
        private val jpTermsConditionsModalUrl: String,
        private val jpTermsConditionsUrl: String,
        private val jpPrivacyModelUrl: String,
        private val jpPrivacyMarriottGroupUrl: String,
        private val jpPPCUrl: String,
        private val yourPrivacyRightsUrl: String,
        private val contentResolver: MRTContentResolver,
        private var termsAndConditionStringRes: Int? = null,
) {

    /**
     * To build the term and condition list list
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
            if (showPrivacyRights) {
                add(
                        ConditionLinkConsentItem(
                                content = contentResolver.getString(R.string.YOUR_PRIVACY_CHOICES),
                                conditionUrl = yourPrivacyRightsUrl,
                                action = action
                        )
                )
            }
            addAll(buildJpConditionsLinkConsentItemList(action))
        }
    }

    private fun buildJpConditionsLinkConsentItemList(
            action: TermAndConditionAction
    ): List<GenericItem> {
        return listOf(
                ConditionLinkConsentItem(
                        content = contentResolver.getString(R.string.JOIN_NOW_TERMS_OF_USE),
                        conditionUrl = jpTermsConditionsModalUrl,
                        action = action
                ),
                ConditionLinkConsentItem(
                        content = contentResolver.getString(R.string.JOIN_NOW_TERMS_AND_CONDITIONS),
                        conditionUrl = jpTermsConditionsUrl,
                        action = action
                ),
                ConditionLinkConsentItem(
                        content = contentResolver.getString(R.string.JOIN_NOW_GLOBAL_PRIVACY),
                        conditionUrl = jpPrivacyModelUrl,
                        action = action
                ),
                ConditionLinkConsentItem(
                        content = contentResolver.getString(
                                R.string.CN_CONSENT_MARRIOTT_GROUP_TEXT
                        ),
                        conditionUrl = jpPrivacyMarriottGroupUrl,
                        action = action
                ),
                ConditionLinkConsentItem(
                        content = contentResolver.getString(R.string.JOIN_NOW_PPC),
                        conditionUrl = jpPPCUrl,
                        action = action
                )
        )
    }
}
