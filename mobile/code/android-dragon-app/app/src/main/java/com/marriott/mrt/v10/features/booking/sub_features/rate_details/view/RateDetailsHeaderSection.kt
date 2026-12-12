package com.marriott.mrt.v10.features.booking.sub_features.rate_details.view

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.marriott.mrt.bonvoy_components.composables.Text
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.generalDimens
import com.marriott.mrt.bonvoy_components.theme.MrtPreview
import com.marriott.mrt.v10.features.booking.sub_features.rate_details.view_model.RateDetailsHeader

@Composable
fun RateDetailsHeaderSection(
    header: RateDetailsHeader,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(bottom = generalDimens.space_demi_xlarge),
    ) {
        Text(
            text = header.hotelName,
            type = Text.Type.OVERLINE,
            textSize = Text.Size.MEDIUM,
            modifier = Modifier.padding(top = generalDimens.space_large),
        )
        if (header.rateName.isNotBlank()) {
            Text(
                text = header.rateName,
                type = Text.Type.SUB_TITLE,
                textSize = Text.Size.LARGE,
                modifier = Modifier.padding(top = generalDimens.space_large),
            )
        }
        if (header.rateDescription.isNotBlank()) {
            Text(
                text = header.rateDescription,
                type = Text.Type.BODY,
                textSize = Text.Size.SMALL,
                modifier = Modifier.padding(top = generalDimens.space_medium),
            )
        }
    }
}

@MrtPreview
@Composable
private fun RateDetailsHeaderSectionPreview() {
    BonvoyTheme {
        RateDetailsHeaderSection(
            header = RateDetailsHeader(
                hotelName = "北京 JW 万豪酒店",
                rateName = "会员价",
                rateDescription = "全额预付，不可退款，不可修改",
            ),
        )
    }
}
