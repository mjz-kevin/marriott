package com.marriott.mrt.v10.features.booking.sub_features.payment_info.add_edit.view_model

import com.marriott.mrt.core.extensions.DialogSelection

sealed class BookingAddEditPaymentInfoIntent {
    data object OnBackClicked : BookingAddEditPaymentInfoIntent()
    data object OnDoneClicked : BookingAddEditPaymentInfoIntent()
    data object OnDeleteCardClicked : BookingAddEditPaymentInfoIntent()
    data class OnDeleteConfirmationSelected(val selection: DialogSelection) : BookingAddEditPaymentInfoIntent()
    data object OnScanCardClicked : BookingAddEditPaymentInfoIntent()
    data class OnCreditCardNumberChanged(val number: String) : BookingAddEditPaymentInfoIntent()
    data class OnExpirationDateChanged(val date: String) : BookingAddEditPaymentInfoIntent()
    data class OnCvvChanged(val cvv: String) : BookingAddEditPaymentInfoIntent()
    data class OnCardHolderNameChanged(val name: String) : BookingAddEditPaymentInfoIntent()
    data class OnZipCodeChanged(val zip: String) : BookingAddEditPaymentInfoIntent()
    data class OnCardNicknameChanged(val nickname: String) : BookingAddEditPaymentInfoIntent()
    data class OnCardTypeSelected(val index: Int) : BookingAddEditPaymentInfoIntent()
    data class OnCardPurposeSelected(val index: Int) : BookingAddEditPaymentInfoIntent()
    data object OnSaveCardChanged : BookingAddEditPaymentInfoIntent()
    data object OnPrimaryCardChanged : BookingAddEditPaymentInfoIntent()
}
