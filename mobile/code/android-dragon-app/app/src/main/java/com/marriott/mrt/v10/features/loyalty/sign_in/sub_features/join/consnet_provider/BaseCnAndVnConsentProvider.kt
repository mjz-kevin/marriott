package com.marriott.mrt.v10.features.loyalty.sign_in.sub_features.join.consnet_provider

import androidx.annotation.CallSuper
import com.marriott.components.generic_adapter.GenericItem
import com.marriott.mrt.R
import com.marriott.mrt.v10.features.loyalty.sign_in.sub_features.join.adapter_items.AgreementConsentAction
import com.marriott.mrt.v10.features.loyalty.sign_in.sub_features.join.adapter_items.TermAndConditionAction

abstract class BaseCnAndVnConsentProvider(
        var cnOrVnPrivacyStatementUrl: String,
        var cnOrVnTermsAndConditionUrl: String,
) {
    protected var joinConsentPrivacyTextColor: Int? = null
    protected var joinConsentCrossBorderTextColor: Int? = null
    protected var joinConsentPrivacyCheckboxColor: Int? = null
    protected var joinConsentCrossBorderCheckboxColor: Int? = null
    protected var joinConsentSubTitleText: Int? = null
    protected var joinConsentTermsCheckboxText: Int? = null
    protected var joinConsentCrossBorderCheckboxText: Int? = null
    protected var joinConsentPrivacyButtonText: Int? = null
    protected var joinConsentCrossBorderPrivacyButtonText: Int? = null
    protected var joinConsentPrivacySelected: Boolean = false
    protected var joinConsentCrossBorderSelected: Boolean = false

    companion object {
        const val LEFT_BOOK_TITLE_MARKS_IN_CN = "《"
        const val RIGHT_BOOK_TITLE_MARKS_IN_CN = "》"
    }

    abstract fun buildCoreRequiredConsentItemList(
            agreeConsentAction: AgreementConsentAction,
            termAndConditionAction: TermAndConditionAction
    ): List<GenericItem>

    /**
     * To agree to collect personal data
     */
    open fun onConsentPrivacySelected() {
        joinConsentPrivacySelected = joinConsentPrivacySelected.not()
        joinConsentPrivacyTextColor = getConsentTextColor(joinConsentPrivacySelected)
        joinConsentPrivacyCheckboxColor = getConsentCheckboxColor(joinConsentPrivacySelected)
    }

    /**
     * To agree to the cross-border transfer personal data
     */
    open fun onConsentCrossBorderSelected() {
        joinConsentCrossBorderSelected = joinConsentCrossBorderSelected.not()
        joinConsentCrossBorderTextColor = getConsentTextColor(
                joinConsentCrossBorderSelected
        )
        joinConsentCrossBorderCheckboxColor = getConsentCheckboxColor(
                joinConsentCrossBorderSelected
        )
    }

    /**
     * fetch the result of all core required consents are agreed.
     */
    @CallSuper
    open fun isCoreRequiredConsentSelected() = joinConsentPrivacySelected && joinConsentCrossBorderSelected

    /**
     * Update the consent style by the status of whether it is selected or not
     */
    open fun updateConsentStyle() {
        joinConsentPrivacyTextColor = getConsentTextColor(
                joinConsentPrivacySelected
        )
        joinConsentPrivacyCheckboxColor = getConsentCheckboxColor(
                joinConsentPrivacySelected
        )
        joinConsentCrossBorderTextColor = getConsentTextColor(
                joinConsentCrossBorderSelected
        )
        joinConsentCrossBorderCheckboxColor = getConsentCheckboxColor(
                joinConsentCrossBorderSelected
        )
    }

    /**
     * Update the privacy consent style when it is not selected
     */
    protected fun handleConsentPrivacyNotSelected() {
        joinConsentPrivacyTextColor = getConsentTextColor(
                joinConsentPrivacySelected
        )
        joinConsentPrivacyCheckboxColor = getConsentCheckboxColor(
                joinConsentPrivacySelected
        )
    }

    /**
     * Update the style of cross-border transfer consent when it is not selected
     */
    protected fun handleConsentCrossBorderNotSelected() {
        joinConsentCrossBorderTextColor = getConsentTextColor(
                joinConsentCrossBorderSelected
        )
        joinConsentCrossBorderCheckboxColor = getConsentCheckboxColor(
                joinConsentCrossBorderSelected
        )
    }

    protected fun getConsentTextColor(
            isConsentChecked: Boolean,
            checkedColor: Int = R.color.action_background,
    ): Int = if (isConsentChecked) {
        checkedColor
    } else {
        R.color.error_text
    }

    protected fun getConsentCheckboxColor(isConsentChecked: Boolean): Int =
            if (isConsentChecked) {
                R.color.checkbox
            } else {
                R.color.error_text
            }
}
