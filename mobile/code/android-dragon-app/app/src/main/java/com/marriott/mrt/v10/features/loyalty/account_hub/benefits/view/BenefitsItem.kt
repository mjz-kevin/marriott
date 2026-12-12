package com.marriott.mrt.v10.features.loyalty.account_hub.benefits.view

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_components.composables.Card
import com.marriott.mrt.bonvoy_components.composables.Text
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.colors
import com.marriott.mrt.v10.core.util.RewardLevelTypes.LevelDescription
import com.marriott.mrt.v10.features.loyalty.account_hub.viewModel.adapter_model.AccountHubBenefitsTileItem

@Composable
fun BenefitsItem(
    item: AccountHubBenefitsTileItem,
    modifier: Modifier = Modifier,
    isUserSignedIn: Boolean = true,
    onClick: ((AccountHubBenefitsTileItem) -> Unit)? = null
) {
    val colorType = if (item.isActive) {
        Text.ColorType.DEFAULT
    } else {
        Text.ColorType.ALTERNATE
    }

    val onCardClick: (() -> Unit)? = if (isUserSignedIn) {
        { onClick?.invoke(item) }
    } else {
        null
    }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier.width(92.dp)
    ) {
        Box {
            OutlinedCircularIcon(
                modifier = Modifier
                    .align(Alignment.Center)
                    .padding(bottom = 8.dp),
                cardSize = 76.dp,
                iconResId = item.iconRes,
                tintColor = item.iconColor(),
                iconSize = 24.dp,
                cardTestTag = "benefitCard",
                iconTestTag = "benefitIcon",
                onClick = onCardClick
            )
            if (item.isSecondaryIconVisible) {
                OutlinedCircularIcon(
                    modifier = Modifier
                        .align(Alignment.TopEnd),
                    cardSize = 24.dp,
                    iconResId = R.drawable.ic_button_plus_10,
                    tintColor = item.iconColor(),
                    iconSize = 12.dp,
                    cardTestTag = "benefitCardSecondaryIcon",
                    onClick = onCardClick
                )
            }
        }
        Text(
            text = item.title,
            type = Text.Type.BODY,
            textSize = Text.Size.X_SMALL,
            colorType = colorType,
            textAlign = TextAlign.Center,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.testTag("benefitCardText")
        )
    }
}

@Composable
private fun OutlinedCircularIcon(
    modifier: Modifier = Modifier,
    cardSize: Dp,
    iconResId: Int,
    tintColor: Color,
    iconSize: Dp,
    cardTestTag: String? = null,
    iconTestTag: String? = null,
    onClick: (() -> Unit)?,
) {
    Card(
        type = Card.Type.TYPE_5,
        modifier = modifier
            .size(cardSize)
            .testTag(cardTestTag ?: ""),
        onClick = onClick
    ) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Icon(
                painterResource(iconResId),
                contentDescription = null,
                tint = tintColor,
                modifier = Modifier
                    .size(iconSize)
                    .testTag(iconTestTag ?: "")
            )
        }
    }
}

@Composable
fun AccountHubBenefitsTileItem.iconColor(): Color = if (this.isActive) {
    findRewardLevelColorByLevelDescription(this.tier)
} else {
    colors.iconDisabled
}

@Composable
private fun findRewardLevelColorByLevelDescription(
    currentLevel: String,
): Color = when (currentLevel) {
    LevelDescription.SILVER -> colors.iconSilver
    LevelDescription.GOLD -> colors.iconGold
    LevelDescription.PLATINUM -> colors.iconPlatinum
    LevelDescription.TITANIUM -> colors.iconTitanium
    LevelDescription.AMBASSADOR -> colors.iconAmbassador
    else -> colors.iconBasic
}

@Preview
@Composable
fun BenefitsItemPreviewLight() {
    BonvoyTheme {
        BenefitsItemPreview()
    }
}

@Preview(uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
fun BenefitsItemPreviewDark() {
    BenefitsItemPreviewLight()
}

@Composable
fun BenefitsItemPreview() {
    Column(
        verticalArrangement = Arrangement.spacedBy(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .background(color = colors.contentBackground)
            .padding(vertical = 20.dp, horizontal = 10.dp)
    ) {
        BenefitsItem(
            AccountHubBenefitsTileItem(
                iconRes = R.drawable.ic_alert,
                title = "Some Benefit",
                partnerPlusTitle = null,
                subTitle = "",
                tooltip = "Some Tooltip",
                ctaText = "Click",
                ctaLink = "",
                isActive = false,
                tier = "Silver",
                details = emptyList()
            )
        )
        BenefitsItem(
            AccountHubBenefitsTileItem(
                iconRes = R.drawable.ic_alert,
                title = "Some Benefit",
                partnerPlusTitle = null,
                subTitle = "",
                tooltip = "Some Tooltip",
                ctaText = "Click",
                ctaLink = "",
                isActive = false,
                tier = "Silver",
                details = emptyList(),
                isSecondaryIconVisible = true
            )
        )
    }
}