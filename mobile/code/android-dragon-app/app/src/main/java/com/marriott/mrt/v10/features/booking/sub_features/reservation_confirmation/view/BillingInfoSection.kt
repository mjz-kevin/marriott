package com.marriott.mrt.v10.features.booking.sub_features.reservation_confirmation.view

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_components.composables.Divider
import com.marriott.mrt.bonvoy_components.composables.Text
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.generalDimens
import com.marriott.mrt.bonvoy_components.theme.MrtPreview
import com.marriott.mrt.v10.features.booking.sub_features.reservation_confirmation.view_model.ReservationConfirmationState

/**
 * Mirrors XML [srcWithVisibility]: valid non-zero drawable id → visible.
 * @see com.marriott.components.view_extensions.setDrawableWithVisibility
 */
private fun isValidCardArtResId(@DrawableRes resId: Int): Boolean =
    resId != 0 && resId != Int.MIN_VALUE

/** Payment card art, masked card number, and card label. */
@Composable
internal fun BillingInfoSection(state: ReservationConfirmationState) {
    val showCardArt = isValidCardArtResId(state.cardTypeIconResId)
    val showCardNumber = !state.cardNumber.isNullOrBlank()
    val showCardLabel = !state.cardLabel.isNullOrBlank()
    val showPaymentRow = showCardArt || showCardNumber || showCardLabel

    Column {
        Text(
            text = stringResource(R.string.STAY_CHECK_IN_BILLING_INFO_TITLE),
            type = Text.Type.OVERLINE,
            textSize = Text.Size.MEDIUM,
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    horizontal = generalDimens.space_xlarge,
                    vertical = generalDimens.space_demi_xlarge,
                ),
        )
        if (showPaymentRow) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = generalDimens.space_xlarge),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (showCardArt) {
                    Image(
                        painter = painterResource(state.cardTypeIconResId),
                        contentDescription = state.cardType,
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.size(
                            width = generalDimens.space_demi_xlarge,
                            height = generalDimens.space_large,
                        ),
                    )
                }
                if (showCardNumber) {
                    Text(
                        text = state.cardNumber.orEmpty(),
                        type = Text.Type.SUB_TITLE,
                        textSize = Text.Size.LARGE,
                        modifier = Modifier.padding(
                            start = if (showCardArt) generalDimens.space_medium else generalDimens.space_none,
                        ),
                    )
                }
                if (showCardLabel) {
                    Text(
                        text = state.cardLabel.orEmpty(),
                        type = Text.Type.LABEL,
                        textSize = Text.Size.X_SMALL,
                        modifier = Modifier
                            .weight(1f)
                            .padding(start = generalDimens.space_small),
                        textAlign = TextAlign.End,
                        maxLines = 2,
                    )
                }
            }
        }
        Divider(
            modifier = Modifier.padding(
                horizontal = generalDimens.space_xlarge,
                vertical = generalDimens.space_demi_xlarge,
            ),
        )
    }
}

@MrtPreview
@Composable
private fun BillingInfoSectionPreview() {
    BonvoyTheme {
        BillingInfoSection(state = ReservationConfirmationPreviewData.billingInfoState)
    }
}

@MrtPreview
@Composable
private fun BillingInfoSectionNoLabelPreview() {
    BonvoyTheme {
        BillingInfoSection(
            state = ReservationConfirmationPreviewData.billingInfoState.copy(cardLabel = null),
        )
    }
}

@MrtPreview
@Composable
private fun BillingInfoSectionEmptyPreview() {
    BonvoyTheme {
        BillingInfoSection(state = ReservationConfirmationState())
    }
}
