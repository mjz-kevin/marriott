package com.marriott.mrt.v10.features.booking.sub_features.payment_info.add_edit.view

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.isImeVisible
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.marriott.components.view_extensions.isVisibleWithIme
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_components.composables.CollapsibleHeaderLayout
import com.marriott.mrt.bonvoy_components.composables.Dialog
import com.marriott.mrt.bonvoy_components.core.BaseComposeUI
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.colors
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.generalDimens
import com.marriott.mrt.bonvoy_components.theme.MrtPreview
import com.marriott.mrt.v10.features.booking.sub_features.payment_info.add_edit.view_model.BookingAddEditPaymentInfoIntent
import com.marriott.mrt.v10.features.booking.sub_features.payment_info.add_edit.view_model.BookingAddEditPaymentInfoState

internal object BookingAddEditPaymentInfoUi :
    BaseComposeUI<BookingAddEditPaymentInfoState, BookingAddEditPaymentInfoIntent>() {

    @Composable
    override fun BuildUI(
        state: BookingAddEditPaymentInfoState,
        processIntent: (BookingAddEditPaymentInfoIntent) -> Unit,
    ) {
        BookingAddEditPaymentInfoContent(
            state = state,
            processIntent = processIntent,
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun BookingAddEditPaymentInfoContent(
    state: BookingAddEditPaymentInfoState,
    processIntent: (BookingAddEditPaymentInfoIntent) -> Unit,
    previewImeVisible: Boolean? = null,
) {
    val isImeVisible = previewImeVisible ?: WindowInsets.isImeVisible
    val showFixedBottomBar = isVisibleWithIme(visibleWhenImeShown = false, isImeVisible = isImeVisible)
    val showScrollDoneButton = isVisibleWithIme(visibleWhenImeShown = true, isImeVisible = isImeVisible)

    CollapsibleHeaderLayout(
        title = state.toolbarTitle?.let { stringResource(it) } ?: "",
        onLeftIconClicked = { processIntent(BookingAddEditPaymentInfoIntent.OnBackClicked) },
        leftIcon = R.drawable.ic_close_10,
    ) {
        Column(
            Modifier
                .fillMaxSize()
                .background(colors.contentBackground)
                .imePadding()
                .padding(horizontal = generalDimens.space_xlarge),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Top,
        ) {
            if (!state.showSkeletonView) {
                PaymentInfoFormScrollContent(
                    state = state,
                    processIntent = processIntent,
                    showScrollDoneButton = showScrollDoneButton,
                    modifier = Modifier.weight(1f),
                )
            } else {
                PaymentInfoSkeletonContent(
                    state = state,
                    modifier = Modifier.weight(1f),
                )
            }
            if (showFixedBottomBar) {
                PaymentInfoBottomBar(
                    state = state,
                    processIntent = processIntent,
                )
            }
        }
    }

    if (state.showDeleteConfirmationDialog) {
        Dialog(
            title = stringResource(R.string.CREDIT_CARD_REMOVE_ALERT_TITLE),
            message = stringResource(R.string.CREDIT_CARD_REMOVE_THIS_CARD),
            positiveAction = stringResource(R.string.CREDIT_CARD_DELETE_BUTTON),
            negativeAction = stringResource(R.string.CANCEL_BUTTON_TITLE),
        ) { selection ->
            processIntent(BookingAddEditPaymentInfoIntent.OnDeleteConfirmationSelected(selection))
        }
    }
}

// ── Entry-point previews (BookingAddEditPaymentInfoFragment) ─────────────────
// All paths land on the same destination; mode is driven by nav args + ViewModel init.
//
// Nav graph: home_10.xml → bookingAddEditPaymentInfoFragment
//   • paymentMethodId = null  → Add mode
//   • paymentMethodId = "<id>" → Edit mode
//   • shouldNavigateBackToTrips → Add mode only; same UI, different post-save navigation

/**
 * Skeleton shown on first open while card type / purpose lookups load
 * ([BookingAddEditPaymentInfoViewModel.initializeAddEditMode]).
 *
 * How to open: any entry below — visible briefly before content renders.
 */
@MrtPreview
@Composable
private fun BookingAddEditPaymentInfoSkeletonPreview() {
    BonvoyTheme {
        BookingAddEditPaymentInfoUi.BuildUI(
            state = previewSkeletonState(),
            processIntent = {},
        )
    }
}

/**
 * Add mode — direct from Review Reservation (no saved card / add new card CTA).
 *
 * How to open:
 * Booking → Review Reservation → payment section → add new card
 * → [ReviewReservationFragment.navigateToAddPaymentInformation]
 * → action_reviewReservationFragment_to_bookingAddEditPaymentInfoFragment
 * (no `paymentMethodId` arg)
 */
@MrtPreview
@Composable
private fun BookingAddEditPaymentInfoAddFromReviewReservationPreview() {
    BonvoyTheme {
        BookingAddEditPaymentInfoUi.BuildUI(
            state = previewAddFromReviewReservationState(),
            processIntent = {},
        )
    }
}

/**
 * Add mode — from Select Payment → Add Card (standard booking flow).
 *
 * How to open:
 * Review Reservation → Select Payment → Add Card
 * → [SelectPaymentInfoFragment.navigateToAddPaymentInfo]
 * → action_selectPaymentInfoFragment_to_addEditPaymentInfoFragment
 * (`paymentMethodId` = null, `shouldNavigateBackToTrips` = false)
 */
@MrtPreview
@Composable
private fun BookingAddEditPaymentInfoAddFromSelectPaymentPreview() {
    BonvoyTheme {
        BookingAddEditPaymentInfoUi.BuildUI(
            state = previewAddFromSelectPaymentState(),
            processIntent = {},
        )
    }
}

/**
 * Add mode — from Select Payment when modifying an existing trip's payment method.
 *
 * How to open:
 * Trips → modify payment → Select Payment → Add Card
 * → [SelectPaymentInfoFragment.navigateToAddPaymentInfo] with
 * `shouldNavigateBackToTrips` = true (`paymentMethodId` still null).
 * UI matches [BookingAddEditPaymentInfoAddFromSelectPaymentPreview]; only back-stack after save differs.
 */
@MrtPreview
@Composable
private fun BookingAddEditPaymentInfoAddFromModifyTripPaymentPreview() {
    BonvoyTheme {
        BookingAddEditPaymentInfoUi.BuildUI(
            state = previewAddFromSelectPaymentState(),
            processIntent = {},
        )
    }
}

/**
 * Add mode — guest (signed out) or signed-in user with 10 cards on profile.
 *
 * How to open: same Add entry points as above when `showSaveToggle` is false
 * (unsigned user, or [MAX_PAYMENT_METHODS_ALLOWED_ON_PROFILE] reached).
 */
@MrtPreview
@Composable
private fun BookingAddEditPaymentInfoAddGuestOrMaxCardsPreview() {
    BonvoyTheme {
        BookingAddEditPaymentInfoUi.BuildUI(
            state = previewAddGuestOrMaxCardsState(),
            processIntent = {},
        )
    }
}

/**
 * Add mode — user toggled "Save to my profile" on; Purpose + Nickname fields appear.
 *
 * How to open: any Add entry → enable "Save to my profile" switch
 * → [BookingAddEditPaymentInfoViewModel.onSaveCardChanged].
 */
@MrtPreview
@Composable
private fun BookingAddEditPaymentInfoAddWithSaveToProfilePreview() {
    BonvoyTheme {
        BookingAddEditPaymentInfoUi.BuildUI(
            state = previewAddWithSaveToProfileState(),
            processIntent = {},
        )
    }
}

/**
 * Edit mode — edit an existing profile card from Select Payment.
 *
 * How to open:
 * Review Reservation → Select Payment → tap Edit on a saved card
 * → [SelectPaymentInfoFragment.navigateToEditPaymentInfo]
 * → action_selectPaymentInfoFragment_to_addEditPaymentInfoFragment
 * (`paymentMethodId` = card id)
 */
@MrtPreview
@Composable
private fun BookingAddEditPaymentInfoEditFromSelectPaymentPreview() {
    BonvoyTheme {
        BookingAddEditPaymentInfoUi.BuildUI(
            state = previewEditFromSelectPaymentState(),
            processIntent = {},
        )
    }
}

/**
 * Simulates keyboard open while entering card details (Add mode).
 *
 * Runtime: [WindowInsets.isImeVisible] drives dual Done visibility (same principle as
 * XML `visibilityWithIME`); [Modifier.imePadding] lifts content when IME is shown.
 *
 * Preview panel cannot show a real keyboard — [previewImeVisible] simulates IME open state.
 */
@MrtPreview
@Composable
private fun BookingAddEditPaymentInfoAddModeImeOpenPreview() {
    BonvoyTheme {
        BookingAddEditPaymentInfoContent(
            state = previewAddFromReviewReservationState().copy(areInputsValid = true),
            processIntent = {},
            previewImeVisible = true,
        )
    }
}
