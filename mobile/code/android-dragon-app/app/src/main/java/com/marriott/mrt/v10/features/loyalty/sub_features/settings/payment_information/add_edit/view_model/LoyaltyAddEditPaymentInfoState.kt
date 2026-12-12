package com.marriott.mrt.v10.features.loyalty.sub_features.settings.payment_information.add_edit.view_model

import androidx.annotation.StringRes
import com.marriott.mrt.v10.features.booking.sub_features.payment_info.add_edit.view.adapter_items.PaymentInputTileItemSkeleton

data class LoyaltyAddEditPaymentInfoState(
        val showSkeletonView: Boolean = true, // set to false after init complete
        val skeletonListItems: List<PaymentInputTileItemSkeleton> = emptyList(),
        val isEditMode: Boolean = false,
        @StringRes val toolbarTitle: Int? = null,
        val showScanCardButton: Boolean = true,
        val creditCardNumber: String? = null,
        @StringRes val creditCardNumberError: Int? = null,
        val cardTypeOptions: List<String> = emptyList(),
        @StringRes val cardTypeError: Int? = null,
        val expirationDate: String? = null,
        @StringRes val expirationDateError: Int? = null,
        val zipCode: String? = null,
        @StringRes val zipCodeError: Int? = null,
        val cardPurposeOptions: List<String> = emptyList(),
        @StringRes val cardPurposeError: Int? = null,
        val cardNickname: String? = null,
        val isPreferred: Boolean = false,
        val areInputsValid: Boolean = false,
        val isSaveButtonLoading: Boolean = false,
        val shouldDisplayPrimaryCardToggle: Boolean = false
)
