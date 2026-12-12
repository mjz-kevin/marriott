package com.marriott.mrt.v10.features.loyalty.account_hub.view.headerarc

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.marriott.mrt.bonvoy_components.composables.Card
import com.marriott.mrt.bonvoy_components.composables.SkeletonLoader
import com.marriott.mrt.bonvoy_components.composables.Text
import com.marriott.mrt.bonvoy_components.dynamic_image.DynamicImage
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.v10.core.util.RewardLevelTypes.getRewardsTextComposeColor
import com.marriott.mrt.v10.features.loyalty.account_hub.viewModel.HeaderTile
import com.marriott.mrt.v10.features.loyalty.account_hub.viewModel.adapter_model.AccountHubDemMboxTileItem
import com.marriott.mrt.v10.features.loyalty.account_hub.viewModel.adapter_model.AccountHubEarningsTileItem

@Composable
fun HeaderTileView(tile: HeaderTile, onClick: (HeaderTile) -> Unit, modifier: Modifier = Modifier) {
    when (tile) {
        is AccountHubEarningsTileItem -> AccountHubEarningsTileView(tile, onClick, modifier)
        is AccountHubDemMboxTileItem -> AccountHubDemMboxTileItemView(tile, modifier)
    }
}

@Composable
private fun AccountHubEarningsTileView(
        tile: AccountHubEarningsTileItem,
        onClick: (HeaderTile) -> Unit, modifier: Modifier = Modifier
) {
    Card(
            Card.Type.TYPE_1, modifier.clickable { onClick(tile) }
    ) {
        Row(
                Modifier
                        .fillMaxWidth()
                        .heightIn(min = 72.dp)
                        .padding(horizontal = BonvoyTheme.generalDimens.space_large),
                verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                    Modifier
                            .padding(BonvoyTheme.generalDimens.space_large)
                            .size(56.dp)
                            .clip(RoundedCornerShape(BonvoyTheme.generalDimens.border_radius_m))
            ) {
                DynamicImage(tile.imageUrl, null, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
            }
            Column(Modifier.weight(1f)) {
                Text(
                        tile.pointsText, Text.Type.SUB_TITLE, Text.Size.MEDIUM,
                        overflow = TextOverflow.Ellipsis, maxLines = 1
                )
                Text(
                        tile.propertyName, Text.Type.BODY, Text.Size.X_SMALL,
                        colorType = Text.ColorType.ALTERNATE
                )
            }
        }
    }
}

@Composable
private fun AccountHubDemMboxTileItemView(
        tile: AccountHubDemMboxTileItem, modifier: Modifier = Modifier
) {
    Card(
            Card.Type.TYPE_9,
            modifier.clickable { tile.action(tile) }) {
        if (tile.isLoading) {
            SkeletonLoader(Modifier.height(BonvoyTheme.generalDimens.space_xxlarge).fillMaxWidth())
        } else {
            Row(
                    Modifier
                            .heightIn(min = BonvoyTheme.generalDimens.space_xxlarge)
                            .fillMaxWidth()
                            .padding(horizontal = BonvoyTheme.generalDimens.space_large),
                    verticalAlignment = Alignment.CenterVertically
            ) {
                DynamicImage(
                        tile.imageUrl, null, Modifier.size(57.dp, 36.dp),
                        tint = tile.currentLevelTypeForImageTint?.getRewardsTextComposeColor()
                )
                Text(
                        tile.headlineText ?: "", Text.Type.LABEL, Text.Size.X_SMALL,
                        colorType = Text.ColorType.ALTERNATE,
                        modifier = Modifier
                                .weight(1f)
                                .padding(start = BonvoyTheme.generalDimens.space_demi_large),
                        overflow = TextOverflow.Ellipsis,
                        maxLines = 2
                )
            }
        }
    }
}

@Preview
@Composable
private fun AccountHubEarningsTileViewPreview() {
    BonvoyTheme {
        AccountHubEarningsTileView(
                AccountHubEarningsTileItem(
                        "12500 Points earned",
                        "New York Marriott Marquis",
                        "",
                        "NYCMQ",
                        "MC",
                        ""
                ), {}
        )
    }
}

@Preview
@Composable
private fun AccountHubDemMboxTileItemViewPreview() {
    BonvoyTheme {
        AccountHubDemMboxTileItemView(AccountHubDemMboxTileItem(
                headlineText = "Receive automatic Marriott Bonvoy Silver "
        ) {})
    }
}

@Preview
@Composable
private fun AccountHubDemMboxTileItemViewPreview_loading() {
    BonvoyTheme {
        AccountHubDemMboxTileItemView(AccountHubDemMboxTileItem(
                headlineText = "Receive automatic Marriott Bonvoy Silver ",
                isLoading = true
        ) {})
    }
}