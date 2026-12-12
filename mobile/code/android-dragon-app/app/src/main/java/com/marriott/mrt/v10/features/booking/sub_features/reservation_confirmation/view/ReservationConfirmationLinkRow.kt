package com.marriott.mrt.v10.features.booking.sub_features.reservation_confirmation.view

import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_components.composables.AutoSizeTextConstraint
import com.marriott.mrt.bonvoy_components.composables.Text
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.colors
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.generalDimens
import com.marriott.mrt.bonvoy_components.theme.MrtPreview
import com.marriott.mrt.bonvoy_components.theme.StaticButtonDimens

private val ARROW_ICON_SIZE = StaticButtonDimens.size_button_default_icon

@Composable
internal fun ReservationConfirmationLinkRow(
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    textSize: Text.Size = Text.Size.SMALL,
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = generalDimens.space_demi_xxlarge)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = ripple(),
                onClick = onClick,
            )
            .padding(vertical = generalDimens.space_large),
    ) {
        Text(
            text = label,
            type = Text.Type.SUB_TITLE,
            textSize = textSize,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            autoSizeTextConstraint = AutoSizeTextConstraint.Width(),
            modifier = Modifier
                .align(Alignment.CenterStart)
                .fillMaxWidth()
                .padding(end = ARROW_ICON_SIZE + generalDimens.space_medium),
        )
        Icon(
            painter = painterResource(R.drawable.ic_arrow_right_10),
            contentDescription = null,
            tint = colors.iconDefault,
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .size(ARROW_ICON_SIZE),
        )
    }
}

@MrtPreview
@Composable
private fun ReservationConfirmationLinkRowSmallPreview() {
    BonvoyTheme {
        ReservationConfirmationLinkRow(
            modifier = Modifier.padding(horizontal = generalDimens.space_xlarge),
            label = "Rate Details",
            onClick = {},
        )
    }
}

@MrtPreview
@Composable
private fun ReservationConfirmationLinkRowLargePreview() {
    BonvoyTheme {
        ReservationConfirmationLinkRow(
            modifier = Modifier.padding(horizontal = generalDimens.space_xlarge),
            label = "Privacy Policy",
            textSize = Text.Size.LARGE,
            onClick = {},
        )
    }
}

@MrtPreview
@Composable
private fun ReservationConfirmationLinkRowLongLabelPreview() {
    BonvoyTheme {
        ReservationConfirmationLinkRow(
            modifier = Modifier.padding(horizontal = generalDimens.space_xlarge),
            label = "Cancel or Modify Reservation",
            onClick = {},
        )
    }
}
