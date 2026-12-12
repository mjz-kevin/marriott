package com.marriott.mrt.v10.features.common.payments

import androidx.annotation.StringRes

data class AddEditPaymentState(
        val isEditMode: Boolean = false,
        val creditCardNumber: String? = null,
        @StringRes val creditCardNumberError: Int? = null,
        val expirationDate: String? = null,
        @StringRes val expirationDateError: Int? = null,
        val cardTypeOptions: List<String> = emptyList(),
        val cardValidationInProgress: Boolean = false,
        @StringRes val cardTypeError: Int? = null,
        val cvv: String? = null,
        @StringRes val cvvError: Int? = null,
        val cardPurposeOptions: List<String> = emptyList(),
        @StringRes val cardPurposeError: Int? = null,
        val cardNickname: String? = null,
        val isPreferred: Boolean = false,
        val showScanCardButton: Boolean = true,

        // enum used to let parent VM know which view to update
        val viewState: AddEditPaymentViewStates = AddEditPaymentViewStates.NONE
)
