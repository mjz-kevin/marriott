package com.marriott.mrt.v10.features.booking.sub_features.reservation_confirmation.view_model

sealed class ReservationConfirmationIntent {

    data object OnShareCardClicked : ReservationConfirmationIntent()
    data object OnSaveCardClicked : ReservationConfirmationIntent()
    data object OnAddToCalendarCardClicked : ReservationConfirmationIntent()
    data object OnCustomBrandCompleteVerificationClicked : ReservationConfirmationIntent()
    data object OnDoneButtonClicked : ReservationConfirmationIntent()
    data object OnModifyOrCancelClicked : ReservationConfirmationIntent()
    data object OnBookAnotherRoomClicked : ReservationConfirmationIntent()
    data object OnRateDetailsClicked : ReservationConfirmationIntent()
    data object OnPrivacyRowClicked : ReservationConfirmationIntent()
    data object OnShowCancelNuaDialogRequested : ReservationConfirmationIntent()
    data object OnCancelNuaConfirm : ReservationConfirmationIntent()
    data object OnCancelNuaCancel : ReservationConfirmationIntent()
    data object OnRateSplitInfoClicked : ReservationConfirmationIntent()
}
