package com.marriott.mrt.v10.features.booking.sub_features.hotel_details.view

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_components.composables.Text
import com.marriott.mrt.bonvoy_components.composables.TextButton
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.MrtPreview

@Composable
fun HotelDetailsSectionHeader(
        title: String,
        modifier: Modifier = Modifier,
        onViewAllClicked: (() -> Unit)? = null
) {
    Row(
            modifier
                    .padding(
                            top = BonvoyTheme.generalDimens.space_demi_xlarge,
                            bottom = BonvoyTheme.generalDimens.space_large
                    )
                    .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
                title, Text.Type.SUB_TITLE,
                Text.Size.LARGE, overflow = TextOverflow.Ellipsis,
                modifier = Modifier
                        .weight(1f)
                        .padding(
                                end = BonvoyTheme.generalDimens.space_small
                        )
        )
        onViewAllClicked?.let {
            TextButton(
                    stringResource(R.string.VIEW_ALL_TITLE),
                    rightIcon = R.drawable.ic_arrow_forward_10,
                    modifier = Modifier.testTag("viewAllButton")
            ) {
                it()
            }
        }
    }
}

@MrtPreview
@Composable
private fun HotelDetailsSectionHeaderPreview() {
    BonvoyTheme {
        HotelDetailsSectionHeader("Gallery") {}
    }
}