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
import com.marriott.mrt.v10.features.booking.sub_features.rate_details.view_model.RateDetailsInfoSection

@Composable
fun RateDetailsInfoSectionItem(
    section: RateDetailsInfoSection,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(bottom = generalDimens.space_demi_xlarge),
    ) {
        Text(
            text = section.title,
            type = Text.Type.SUB_TITLE,
            textSize = Text.Size.LARGE,
            modifier = Modifier.padding(top = generalDimens.space_demi_xlarge),
        )
        if (section.description.isNotBlank()) {
            Text(
                text = section.description,
                type = Text.Type.BODY,
                textSize = Text.Size.SMALL,
                modifier = Modifier.padding(top = generalDimens.space_medium),
            )
        }
    }
}

@MrtPreview
@Composable
private fun RateDetailsInfoSectionItemPreview() {
    BonvoyTheme {
        RateDetailsInfoSectionItem(
            section = RateDetailsInfoSection(
                title = "额外房价信息",
                description = "提前预付价不可退款，不可修改。预订成功后将立即从您的信用卡扣款。",
            ),
        )
    }
}
