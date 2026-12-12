package com.marriott.mrt.v10.features.booking.sub_features.rate_list.view

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_components.composables.Card
import com.marriott.mrt.bonvoy_components.composables.Text
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.colors
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.generalDimens
import com.marriott.mrt.bonvoy_components.theme.MrtPreview
import com.marriott.mrt.v10.features.booking.sub_features.rate_list.view.adapter_items.RateTypeSectionState
import com.marriott.mrt.v10.features.booking.sub_features.rate_list.view_model.RateListIntent

@Composable
fun RateTypeSectionListItemView(
    modifier: Modifier = Modifier,
    uiState: RateTypeSectionState,
    rateCategory: String,
    processIntent: (RateListIntent) -> Unit,
    isExpandButtonVisible: Boolean,
    onExpandButtonClick: () -> Unit,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(top = generalDimens.space_demi_xlarge)
            .padding(horizontal = generalDimens.space_large)
    ) {
        Text(
            text = rateCategory,
            type = Text.Type.BODY,
            textSize = Text.Size.SMALL,
            colorType = Text.ColorType.DEFAULT,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )
        uiState.rateCardList.forEach { rateCard ->
            Spacer(Modifier.height(generalDimens.space_medium))
            rateCard.Content(processIntent)
        }
        if (isExpandButtonVisible) {
            Spacer(Modifier.height(generalDimens.space_medium))
            Card(
                type = Card.Type.TYPE_9,
                modifier = Modifier
                    .fillMaxWidth()
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(onClick = onExpandButtonClick)
                        .padding(vertical = generalDimens.space_large)
                ) {
                    uiState.expandButtonLabel?.let {
                        Text(
                            text = it,
                            type = Text.Type.BUTTON,
                            textSize = Text.Size.SMALL,
                            colorType = Text.ColorType.DEFAULT,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    uiState.expandButtonIcon?.let {
                        Icon(
                            painter = painterResource(id = it),
                            contentDescription = null,
                            tint = colors.iconDefault,
                            modifier = Modifier
                                .padding(start = generalDimens.space_medium)
                                .size(generalDimens.space_demi_large)
                        )
                    }
                }
            }
        }
    }
}

@MrtPreview
@Composable
private fun RateTypeSectionListItemPreview() {
    BonvoyTheme {
        Column(Modifier.fillMaxWidth()) {
            RateTypeSectionListItemView(
                modifier = Modifier.fillMaxWidth(),
                uiState = RateTypeSectionState(
                    rateCardList = emptyList(),
                    isExpanded = false,
                    expandButtonIcon = R.drawable.ic_button_plus_10,
                    expandButtonLabel = "展开"
                ),
                rateCategory = "标准房价",
                processIntent = {},
                isExpandButtonVisible = true,
                onExpandButtonClick = {}
            )
            Spacer(Modifier.height(12.dp))
            RateTypeSectionListItemView(
                modifier = Modifier.fillMaxWidth(),
                uiState = RateTypeSectionState(
                    rateCardList = emptyList(),
                    isExpanded = true,
                    expandButtonIcon = R.drawable.ic_button_minus_10,
                    expandButtonLabel = "收起"
                ),
                rateCategory = "套餐房价",
                processIntent = {},
                isExpandButtonVisible = true,
                onExpandButtonClick = {}
            )
        }
    }
}
