package com.marriott.mrt.v10.features.booking.sub_features.payment_info.add_edit.view_model

import androidx.annotation.StringRes
import com.marriott.mrt.v10.features.booking.sub_features.payment_info.add_edit.view.adapter_items.PaymentInputTileItemSkeleton

data class BookingAddEditPaymentInfoState(
        val showSkeletonView: Boolean = true, // set to false after init complete
        val skeletonListItems: List<PaymentInputTileItemSkeleton> = emptyList(),
        val isEditMode: Boolean = false,
        @StringRes val toolbarTitle: Int? = null,
        val showScanCardButton: Boolean = true,
        val creditCardNumber: String? = null,
        val initialCreditCardNumber: String? = null, // Initial masked card number in edit mode (e.g., "•••• •••• •••• 1234")
        @StringRes val creditCardNumberError: Int? = null,
        val cardTypeOptions: List<String> = emptyList(),
        @StringRes val cardTypeError: Int? = null,
        val expirationDate: String? = null,
        @StringRes val expirationDateError: Int? = null,
        val zipCode: String? = null,
        val cardHolderName: String? = null,
        @StringRes val cardHolderNameError: Int? = null,
        val cvv: String? = null,
        @StringRes val cvvError: Int? = null,
        val showSaveToggle: Boolean = false, // only in add mode when user is signed in and has <10 cards
        val shouldSaveCard: Boolean = false,
        val cardPurposeOptions: List<String> = emptyList(),
        @StringRes val cardPurposeError: Int? = null,
        val cardNickname: String? = null,
        val isPreferred: Boolean = false,
        val cardTypeIndex: Int = -1,
        val cardPurposeIndex: Int = -1,
        val areInputsValid: Boolean = false,
        val isSaveButtonLoading: Boolean = false,
        val showDeleteConfirmationDialog: Boolean = false,
)
