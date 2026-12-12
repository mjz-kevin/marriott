package com.marriott.mrt.v10.features.discovery.loyalty.view

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_components.composables.ExpandableItem
import com.marriott.mrt.bonvoy_components.composables.ImageSource
import com.marriott.mrt.bonvoy_components.composables.Text
import com.marriott.mrt.bonvoy_components.composables.TextButton
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.v10.core.util.RewardLevelTypes.findRewardLevelComposeColorByCode
import com.marriott.mrt.v10.features.discovery.loyalty.model.BottomSheetItemBody
import com.marriott.mrt.v10.features.discovery.loyalty.model.CommonCta
import com.marriott.mrt.v10.features.discovery.loyalty.model.MarketingPageBottomSheetItem

@Composable
fun LoyaltyBottomSheetBody(
    item: MarketingPageBottomSheetItem,
    levelType: String?,
    expanded: Boolean,
    action: (url: String) -> Unit,
    modifier: Modifier = Modifier
) {
    ExpandableItem(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = BonvoyTheme.generalDimens.space_large),
        imageSource = item.icon?.url?.let {
            ImageSource.parse(it)
        },
        tint = levelType.findRewardLevelComposeColorByCode(),
        title = item.title.orEmpty(),
        expanded = expanded,
        expandedContent = {
            ExpandableItemBodyContent(
                body = item.body,
                callToAction = item.cta,
                action = action
            )
        }
    )
}

@Composable
private fun ExpandableItemBodyContent(
    body: BottomSheetItemBody?,
    callToAction: CommonCta? = null,
    action: (String) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = BonvoyTheme.generalDimens.space_large)
    ) {
        Text(
            modifier = Modifier.fillMaxWidth(),
            type = Text.Type.BODY,
            textSize = Text.Size.SMALL,
            text = body?.overline.orEmpty()
        )

        body?.title?.takeIf { it.isNotEmpty() }?.let { title ->
            Text(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = BonvoyTheme.generalDimens.space_large),
                type = Text.Type.SUB_TITLE,
                textSize = Text.Size.SMALL,
                text = title
            )
        }

        body?.body?.forEach { bullet ->
            Row {
                Text(
                    text = stringResource(id = R.string.GENERAL_SYMBOL_BULLET),
                    type = Text.Type.BODY,
                    textSize = Text.Size.MEDIUM,
                    modifier = Modifier
                        .wrapContentSize()
                        .padding(horizontal = BonvoyTheme.generalDimens.space_large)
                )
                Text(
                    text = bullet,
                    type = Text.Type.BODY,
                    textSize = Text.Size.MEDIUM,
                    modifier = Modifier.weight(1.0f)
                )
            }
        }

        if (!callToAction?.text.isNullOrEmpty()) {
            TextButton(
                modifier = Modifier
                    .align(Alignment.CenterHorizontally)
                    .wrapContentWidth()
                    .padding(top = BonvoyTheme.generalDimens.space_large),
                label = callToAction.text,
                rightIcon = R.drawable.ic_learn_more_24,
                padding = PaddingValues(0.dp),
                labelColor = BonvoyTheme.colors.defaultText
            ) {
                callToAction.target?.let { target ->
                    action(target)
                }
            }
        }
    }
}
