package com.marriott.mrt.v10.features.trips.sub_features.find_reservation.view_model

data class FindReservationDialogState(
        val confirmationNumber: String? = null,
        val firstName: String? = null,
        val lastName: String? = null,
        val checkInDisplayedDateText: String? = null,
        val checkInDateAPIText: String? = null,
        val firstNameErrorMsg: Int? = null,
        val lastNameErrorMsg: Int? = null,
        val confirmationNumberErrorMsg: Int? = null,
        val isContinueButtonLoading: Boolean = false,
        val focusRequestedFor: FocusRequestElement? = null,
        val confirmationNumberDigitsOnly: Boolean = true
)

enum class FocusRequestElement {
    FIRST_NAME_INPUT,
    LAST_NAME_INPUT,
    CONFIRMATION_NUMBER_INPUT,
}
