package com.marriott.mrt.v10.features.booking.sub_features.payment_info.add_edit.view

import com.marriott.mrt.R
import com.marriott.mrt.v10.features.booking.sub_features.payment_info.add_edit.view.adapter_items.PaymentInputTileItemSkeleton
import com.marriott.mrt.v10.features.booking.sub_features.payment_info.add_edit.view_model.BookingAddEditPaymentInfoState

private const val PREVIEW_SKELETON_ITEM_COUNT = 7

internal fun previewAddModeState() = BookingAddEditPaymentInfoState(
    showSkeletonView = false,
    toolbarTitle = R.string.MANAGE_PROFILE_ADD_CARD_TITLE,
    cardTypeOptions = listOf("Visa", "Mastercard", "Discover"),
    cardPurposeOptions = listOf("Business", "Personal"),
    showSaveToggle = true,
    showScanCardButton = true,
)

/** Signed-in user with fewer than 10 saved cards. */
internal fun previewAddFromReviewReservationState() = previewAddModeState()

/** Same UI as Review Reservation entry; used when Select Payment → Add Card. */
internal fun previewAddFromSelectPaymentState() = previewAddModeState()

/**
 * Add mode when the user is signed out, or already has 10 cards on profile
 * (`showSaveToggle = false`).
 */
internal fun previewAddGuestOrMaxCardsState() = previewAddModeState().copy(
    showSaveToggle = false,
)

/** Add mode after the user enables "Save to my profile" (`shouldSaveCard = true`). */
internal fun previewAddWithSaveToProfileState() = previewAddModeState().copy(
    shouldSaveCard = true,
)

internal fun previewEditModeState() = previewAddModeState().copy(
    isEditMode = true,
    toolbarTitle = R.string.MANAGE_PROFILE_EDIT_CARD_TITLE,
    creditCardNumber = "•••• 1234",
    showScanCardButton = false,
    showSaveToggle = false,
    shouldSaveCard = true,
    isPreferred = true,
)

/** Select Payment → edit an existing saved card (`paymentMethodId` nav arg set). */
internal fun previewEditFromSelectPaymentState() = previewEditModeState()

internal fun previewSkeletonState() = BookingAddEditPaymentInfoState(
    showSkeletonView = true,
    skeletonListItems = List(PREVIEW_SKELETON_ITEM_COUNT) { PaymentInputTileItemSkeleton() },
)
