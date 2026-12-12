package com.marriott.mrt.v10.features.loyalty.sub_features.settings.payment_information.add_edit.view_model

import com.marriott.mrt.v10.features.common.payments.AddEditPaymentEvents

/**
 * To handle the events related to between LoyaltyAddEditPaymentInfoFragment and LoyaltyAddEditPaymentInfoViewModel.
 */
sealed class LoyaltyAddEditPaymentInfoEvents : AddEditPaymentEvents {
    object NavigateBack : LoyaltyAddEditPaymentInfoEvents()
    object NavigateToCameraScanCard : LoyaltyAddEditPaymentInfoEvents()
    object ShowDeleteConfirmationDialog : LoyaltyAddEditPaymentInfoEvents()
    data object ShowCameraPermissionReminder : LoyaltyAddEditPaymentInfoEvents()
    data object RequestCameraPermission : LoyaltyAddEditPaymentInfoEvents()
    data class DisplayFullScreenProgressLoader(val isVisible: Boolean) : LoyaltyAddEditPaymentInfoEvents()
    data class DisplayErrorMessage(
            val errorMessage: String,
            val navigateBack: Boolean = false
    ) : LoyaltyAddEditPaymentInfoEvents()
}
