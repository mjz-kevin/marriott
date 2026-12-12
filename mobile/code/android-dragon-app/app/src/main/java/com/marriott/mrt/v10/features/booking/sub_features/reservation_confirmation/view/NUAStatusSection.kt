package com.marriott.mrt.v10.features.booking.sub_features.reservation_confirmation.view

import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_components.composables.SecondaryButton
import com.marriott.mrt.bonvoy_components.composables.Text
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.colors
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.generalDimens
import com.marriott.mrt.bonvoy_components.theme.MrtPreview
import com.marriott.mrt.v10.features.trips.sub_features.nua.adapter.NUAStatusItem

/** Suite Night Award status with request or edit action. */
@Composable
internal fun NUAStatusSection(
    item: NUAStatusItem,
    onClick: () -> Unit,
) {
    NUAStatusSectionContent(
        headerText = stringResource(item.headerText),
        bodyText = stringResource(item.bodyText),
        buttonText = stringResource(item.buttonText),
        onClick = onClick,
    )
}

@Composable
private fun NUAStatusSectionContent(
    headerText: String,
    bodyText: String,
    buttonText: String,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(
                start = generalDimens.space_xlarge,
                end = generalDimens.space_xlarge,
                top = generalDimens.space_large,
            )
            .border(
                width = generalDimens.border_width_thin,
                color = colors.borderDefault,
                shape = RoundedCornerShape(generalDimens.border_radius_card_default),
            )
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = ripple(),
                onClick = onClick,
            )
            .padding(generalDimens.space_large),
        verticalAlignment = Alignment.Top,
    ) {
        Icon(
            painter = painterResource(R.drawable.ic_suite_night_awards_10),
            contentDescription = null,
            tint = colors.iconDefault,
            modifier = Modifier.padding(end = generalDimens.space_medium),
        )
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = headerText,
                type = Text.Type.SUB_TITLE,
                textSize = Text.Size.SMALL,
            )
            Text(
                text = bodyText,
                type = Text.Type.BODY,
                textSize = Text.Size.X_SMALL,
                modifier = Modifier.padding(top = generalDimens.space_small),
            )
            SecondaryButton(
                modifier = Modifier.padding(top = generalDimens.space_demi_large),
                type = SecondaryButton.Type.SMALL,
                label = buttonText,
                action = onClick,
            )
        }
    }
}

/** Sample NUA status strings for previews. */
private object NUAStatusSectionPreviewData {
    const val ELIGIBLE_HEADER = "You\u2019re Eligible for an Upgrade"
    const val ELIGIBLE_BODY = "Request to redeem your Nightly Upgrade Award for this stay."
    const val ELIGIBLE_BUTTON = "Request Nightly Upgrade Award(s)"
    const val PENDING_HEADER = "Your Upgrade is Pending"
    const val PENDING_BODY =
        "If your Nightly Upgrade Award is pending, we\u2019ll update you before your stay."
    const val PENDING_BUTTON = "Edit My Request"
}

@MrtPreview
@Composable
private fun NUAStatusSectionEligiblePreview() {
    BonvoyTheme {
        NUAStatusSectionContent(
            headerText = NUAStatusSectionPreviewData.ELIGIBLE_HEADER,
            bodyText = NUAStatusSectionPreviewData.ELIGIBLE_BODY,
            buttonText = NUAStatusSectionPreviewData.ELIGIBLE_BUTTON,
            onClick = {},
        )
    }
}

@MrtPreview
@Composable
private fun NUAStatusSectionPendingPreview() {
    BonvoyTheme {
        NUAStatusSectionContent(
            headerText = NUAStatusSectionPreviewData.PENDING_HEADER,
            bodyText = NUAStatusSectionPreviewData.PENDING_BODY,
            buttonText = NUAStatusSectionPreviewData.PENDING_BUTTON,
            onClick = {},
        )
    }
}
