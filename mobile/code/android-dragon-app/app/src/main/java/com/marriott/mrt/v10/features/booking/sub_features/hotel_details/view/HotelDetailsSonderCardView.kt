package com.marriott.mrt.v10.features.booking.sub_features.hotel_details.view

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_components.composables.Text
import com.marriott.mrt.bonvoy_components.composables.TextButton
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.MrtPreview

@Composable
fun HotelDetailsSonderCardView(
        modifier: Modifier = Modifier,
        onClick: () -> Unit
) {
    Card(
            modifier = modifier,
            shape = RoundedCornerShape(BonvoyTheme.generalDimens.border_radius_card_default),
            colors = CardDefaults.cardColors().copy(
                    containerColor = BonvoyTheme.colors.cardBackground,
                    disabledContainerColor = BonvoyTheme.colors.baseBackground
            ),
            elevation = CardDefaults.cardElevation(12.dp),
            border = BorderStroke(
                    BonvoyTheme.generalDimens.border_width_thin,
                    BonvoyTheme.colors.cardBorderDefault
            )
    ) {
        Column(
                Modifier.padding(
                        horizontal = BonvoyTheme.generalDimens.space_xlarge,
                        vertical = BonvoyTheme.generalDimens.space_demi_xlarge
                ),
                verticalArrangement = Arrangement.spacedBy(BonvoyTheme.generalDimens.space_medium),
                horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                    stringResource(R.string.HOTEL_DETAILS_SONDER_HEADER), Text.Type.SUB_TITLE,
                    Text.Size.MEDIUM, textAlign = TextAlign.Center
            )
            Text(
                    stringResource(R.string.HOTEL_DETAILS_SONDER_BODY), Text.Type.LABEL,
                    Text.Size.X_SMALL, colorType = Text.ColorType.ALTERNATE, textAlign = TextAlign.Center
            )
            TextButton(stringResource(R.string.CUSTOM_BRAND_HEADER_BUTTON), rightIcon = R.drawable.ic_arrow_forward_10) {
                onClick()
            }
        }
    }
}

@MrtPreview
@Composable
private fun HotelDetailsSonderCardViewPreview() {
    BonvoyTheme {
        HotelDetailsSonderCardView {}
    }
}