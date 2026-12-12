package com.marriott.mrt.v10.features.loyalty.sub_features.account_signed_out_state.view

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_components.composables.Card
import com.marriott.mrt.bonvoy_components.composables.Text
import com.marriott.mrt.bonvoy_components.composables.TextButton
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.colors
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.generalDimens
import com.marriott.mrt.bonvoy_components.theme.MrtPreview
import com.marriott.mrt.v10.core.util.RewardLevelTypes.findRewardLevelComposeColor
import com.marriott.mrt.v10.features.loyalty.sub_features.account_signed_out_state.view_model.MemberBenefitsCardItem
import com.marriott.mrt.v10.features.loyalty.sub_features.account_signed_out_state.view_model.MyAccountSignedOutIntent
import com.marriott.mrt.v10.features.loyalty.sub_features.account_signed_out_state.view_model.initSignedOutMemberLevelItems

@Composable
fun MemberBenefitsCard(
    item: MemberBenefitsCardItem,
    processIntent: (MyAccountSignedOutIntent) -> Unit,
    modifier: Modifier = Modifier,
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        type = Card.Type.TYPE_1,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(brush = item.headerBackground)
                .padding(all = generalDimens.space_large),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            val defaultColor = colors.defaultTextInverse

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(generalDimens.space_small),
            ) {
                Text(
                    text = item.tierTitle,
                    type = Text.Type.SUB_TITLE,
                    colorType = Text.ColorType.CUSTOM(defaultColor),
                    textSize = Text.Size.LARGE,
                )
                Text(
                    text = stringResource(
                        id = item.tierDesc,
                        formatArgs = item.tierDescArgs.toTypedArray(),
                    ),
                    type = Text.Type.LABEL,
                    colorType = Text.ColorType.CUSTOM(defaultColor),
                    textSize = Text.Size.SMALL,
                )
            }

            Icon(
                painter = painterResource(item.memberIcon),
                contentDescription = null,
                tint = defaultColor,
            )
        }

        Box(
            modifier = Modifier
                .background(color = item.bodyBackgroundColor.copy(alpha = 0.1f))
                .padding(
                    start = generalDimens.space_large,
                    end = generalDimens.space_demi_large,
                    top = generalDimens.space_demi_large,
                    bottom = generalDimens.space_large,
                ),
        ) {
            val buttonColor = item.levelType.findRewardLevelComposeColor()

            Column(
                modifier = Modifier.padding(top = generalDimens.space_small),
                verticalArrangement = Arrangement.spacedBy(generalDimens.space_medium),
            ) {
                item.benefitItems.forEach { benefitItem ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            modifier = Modifier.size(generalDimens.chip_default_icon_size),
                            painter = painterResource(benefitItem.iconId),
                            contentDescription = null,
                            tint = buttonColor,
                        )

                        Text(
                            modifier = Modifier.padding(start = generalDimens.space_medium),
                            text = benefitItem.titleKey,
                            type = Text.Type.LABEL,
                            textSize = Text.Size.X_SMALL,
                            colorType = Text.ColorType.ALTERNATE,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }

            TextButton(
                modifier = Modifier.align(Alignment.TopEnd),
                label = stringResource(R.string.SIGNED_OUT_ACCOUNT_MORE_OFFER),
                rightIcon = R.drawable.ic_forward_arrow_10,
                labelColor = buttonColor,
                action = {
                    processIntent(MyAccountSignedOutIntent.NavigateToBenefitDetail(item.levelType))
                }
            )
        }
    }
}

@MrtPreview
@Composable
private fun MemberBenefitsCardPreview() {
    BonvoyTheme {
        LazyColumn {
            items(items = initSignedOutMemberLevelItems()) {
                MemberBenefitsCard(
                    item = it,
                    processIntent = {},
                )
            }
        }
    }
}
