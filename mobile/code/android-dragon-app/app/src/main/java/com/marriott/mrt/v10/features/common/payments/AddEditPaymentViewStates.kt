package com.marriott.mrt.v10.features.common.payments

/**
 * view state changes on nested vm
 *
 * NOTE: good idea to group view state changes by view component on the screen:
 * ex: CARD_TYPES is for both cardTypeError and cardTypeOptions
 */
enum class AddEditPaymentViewStates {
    CVV,
    EXPIRATION_DATE,
    CARD_NICKNAME,
    PRIMARY_CARD,
    SCAN_CARD_VISIBILITY,
    SETUP_EDIT_CARD_DATA,
    CARD_NUMBER,
    CARD_TYPES,
    CARD_PURPOSE,
    NONE
}
