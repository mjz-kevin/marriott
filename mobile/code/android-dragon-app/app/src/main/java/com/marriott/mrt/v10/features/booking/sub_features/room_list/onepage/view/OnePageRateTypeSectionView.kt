package com.marriott.mrt.v10.features.booking.sub_features.room_list.onepage.view

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_components.composables.Text
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.colors
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.generalDimens
import com.marriott.mrt.bonvoy_components.theme.MrtPreview
import com.marriott.mrt.v10.features.booking.sub_features.room_list.onepage.view.adapter_items.OnePageRateCardItem
import com.marriott.mrt.v10.features.booking.sub_features.room_list.onepage.view.adapter_items.OnePageRateTypeSectionState
import com.marriott.mrt.v10.features.booking.sub_features.room_list.onepage.view_model.RoomListIntent

@Composable
fun OnePageRateTypeSectionView(
    uiState: OnePageRateTypeSectionState,
    sectionTitle: String,
    processIntent: (RoomListIntent) -> Unit,
    onExpandButtonClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(vertical = generalDimens.space_demi_large)
        ) {
            Box(
                modifier = Modifier
                    .width(generalDimens.space_large)
                    .padding(end = generalDimens.space_medium)
            ) {
                HorizontalDivider(color = colors.divider)
            }

            Text(
                text = sectionTitle,
                type = Text.Type.OVERLINE,
                textSize = Text.Size.MEDIUM,
                colorType = Text.ColorType.CUSTOM(colors.alternateText),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            HorizontalDivider(
                modifier = Modifier.padding(start = generalDimens.space_medium),
                color = colors.divider
            )
        }

        var isFirstRateCard = true
        uiState.rateCardList.forEach { rateCard ->

            if (rateCard is OnePageRateCardItem) {
                if (!isFirstRateCard) {
                    HorizontalDivider(
                        color = colors.divider,
                        modifier = Modifier.padding(
                            horizontal = generalDimens.space_large,
                            vertical = generalDimens.space_large
                        )
                    )
                }
                isFirstRateCard = false
            }
            rateCard.Content(processIntent)
        }

        // expand button row
        if (uiState.isExpandButtonVisible) {
            Spacer(Modifier.height(generalDimens.space_medium))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onExpandButtonClick)
                    .padding(vertical = generalDimens.space_medium)
            ) {
                uiState.expandButtonLabel?.let {
                    Text(
                        text = it,
                        type = Text.Type.BUTTON,
                        textSize = Text.Size.SMALL,
                        colorType = Text.ColorType.DEFAULT,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                uiState.expandButtonIcon?.let {
                    Icon(
                        painter = painterResource(id = it),
                        contentDescription = null,
                        tint = colors.iconDefault,
                        modifier = Modifier.size(generalDimens.space_large)
                    )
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
            OnePageRateTypeSectionView(
                modifier = Modifier.fillMaxWidth(),
                uiState = OnePageRateTypeSectionState(
                    rateCardList = emptyList(),
                    isExpandButtonVisible = true,
                    expandButtonIcon = R.drawable.ic_dropdown_down_10,
                    expandButtonLabel = "查看更多3个套餐房价"
                ),
                sectionTitle = "标准房价 标准房价 标准房价 标准房价 标准房价 标准房价 标准房价",
                processIntent = {},
                onExpandButtonClick = {}
            )
            Spacer(Modifier.height(12.dp))
            OnePageRateTypeSectionView(
                modifier = Modifier.fillMaxWidth(),
                uiState = OnePageRateTypeSectionState(
                    rateCardList = emptyList(),
                    isExpandButtonVisible = false,
                    expandButtonIcon = null,
                    expandButtonLabel = null,
                ),
                sectionTitle = "套餐房价",
                processIntent = {},
                onExpandButtonClick = {}
            )
        }
    }
}
