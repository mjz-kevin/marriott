package com.marriott.mrt.v10.features.trips.sub_features.nua.view_model

/**
 * Event Class for the NUA Modify bottom sheet. Used to deliver what the user selects.
 */
sealed class NUAModifyEvent {
    /**
     * User has chosen to cancel from bottom sheet.
     */
    object Cancel : NUAModifyEvent()

    /**
     * User has chosen to modify from bottom sheet.
     */
    object Modify : NUAModifyEvent()
}
