package com.marriott.mrt.v10.features.loyalty.account_hub.gift_cards.redemption.view

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalMinimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_components.composables.BottomSheet
import com.marriott.mrt.bonvoy_components.composables.Checkbox
import com.marriott.mrt.bonvoy_components.composables.PrimaryButton
import com.marriott.mrt.bonvoy_components.composables.Text
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.colors
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.darkTheme
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.generalDimens
import com.marriott.mrt.bonvoy_components.theme.MrtPreview
import com.marriott.mrt.v10.features.loyalty.account_hub.gift_cards.redemption.model.RedemptionInstructionItem
import com.marriott.mrt.v10.features.loyalty.account_hub.gift_cards.redemption.viewmodel.GiftCardRedemptionIntent

@Composable
internal fun GiftCardRedemptionBottomSheet(
    dontShowAgain: Boolean,
    processIntent: (GiftCardRedemptionIntent) -> Unit,
) {
    BottomSheet {
        GiftCardRedemptionContent(
            dontShowAgain = dontShowAgain,
            processIntent = processIntent
        )
    }
}

@Composable
private fun GiftCardRedemptionContent(
    dontShowAgain: Boolean,
    processIntent: (GiftCardRedemptionIntent) -> Unit,
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f, fill = false)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = generalDimens.app_margin)
                .padding(top = generalDimens.space_large)
                .padding(bottom = generalDimens.space_demi_xlarge),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            GiftCardImage()

            Text(
                text = stringResource(R.string.USE_GIFT_CARD),
                type = Text.Type.TITLE,
                textSize = Text.Size.SMALL,
                modifier = Modifier.padding(top = generalDimens.space_xlarge),
                textAlign = TextAlign.Center
            )

            Text(
                text = stringResource(R.string.GIFT_CARD_REDEMPTION_SUBTITLE),
                type = Text.Type.BODY,
                textSize = Text.Size.MEDIUM,
                modifier = Modifier.padding(top = generalDimens.space_medium),
                textAlign = TextAlign.Center
            )

            HorizontalDivider(
                modifier = Modifier
                    .padding(top = generalDimens.space_demi_xlarge)
                    .padding(horizontal = generalDimens.space_demi_large),
                color = colors.divider,
            )

            InstructionsList(
                modifier = Modifier.padding(top = generalDimens.space_demi_xlarge),
            )

            DisclaimerBox(
                modifier = Modifier.padding(top = generalDimens.space_demi_xlarge),
            )
        }

        HorizontalDivider(color = colors.divider)

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = generalDimens.app_margin)
                .padding(top = generalDimens.card_margin_default)
                .padding(bottom = generalDimens.space_large),
        ) {
            DontShowAgainCheckbox(
                checked = dontShowAgain,
                onCheckedChanged = { checked ->
                    processIntent(GiftCardRedemptionIntent.OnDontShowAgainToggled(checked))
                }
            )

            PrimaryButton(
                label = stringResource(R.string.GIFT_CARD_REDEMPTION_CONTINUE_BUTTON),
                modifier = Modifier.padding(top = generalDimens.space_large)
            ) {
                processIntent(GiftCardRedemptionIntent.OnContinueClick)
            }
        }
    }
}

@Composable
private fun GiftCardImage() {
    val imageRes = if (darkTheme) {
        R.drawable.gift_card_illustration_dark
    } else {
        R.drawable.gift_card_illustration_light
    }
    Box(
        modifier = Modifier.fillMaxWidth(),
        contentAlignment = Alignment.Center
    ) {
        Image(
            painter = painterResource(imageRes),
            contentDescription = null,
            modifier = Modifier
                .width(230.dp)
                .height(119.dp)
        )
    }
}

@Composable
private fun InstructionsList(modifier: Modifier = Modifier) {
    val instructions = listOf(
        RedemptionInstructionItem(
            iconResId = R.drawable.ic_homes_and_villas_10,
            title = stringResource(R.string.GIFT_CARD_REDEMPTION_INSTRUCTION_1_TITLE),
            description = stringResource(R.string.GIFT_CARD_REDEMPTION_INSTRUCTION_1_DESC)
        ),
        RedemptionInstructionItem(
            iconResId = R.drawable.ic_shield_10,
            title = stringResource(R.string.GIFT_CARD_REDEMPTION_INSTRUCTION_2_TITLE),
            description = stringResource(R.string.GIFT_CARD_REDEMPTION_INSTRUCTION_2_DESC)
        ),
        RedemptionInstructionItem(
            iconResId = R.drawable.ic_ambassador_10,
            title = stringResource(R.string.GIFT_CARD_REDEMPTION_INSTRUCTION_3_TITLE),
            description = stringResource(R.string.GIFT_CARD_REDEMPTION_INSTRUCTION_3_DESC)
        )
    )

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(generalDimens.space_demi_xlarge),
    ) {
        instructions.forEach { instruction ->
            InstructionRow(instruction)
        }
    }
}

@Composable
private fun InstructionRow(instruction: RedemptionInstructionItem) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(generalDimens.space_large),
        verticalAlignment = Alignment.Top,
    ) {
        Box(
            modifier = Modifier
                .size(48.dp)
                .clip(RoundedCornerShape(generalDimens.border_radius_m))
                .background(colors.baseBackground),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                painter = painterResource(instruction.iconResId),
                tint = colors.iconDefault,
                contentDescription = null,
                modifier = Modifier.size(24.dp)
            )
        }

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(generalDimens.space_small),
        ) {
            Text(
                text = instruction.title,
                type = Text.Type.SUB_TITLE,
                textSize = Text.Size.MEDIUM
            )
            Text(
                text = instruction.description,
                type = Text.Type.BODY,
                textSize = Text.Size.SMALL
            )
        }
    }
}

@Composable
private fun DisclaimerBox(modifier: Modifier = Modifier) {
    Text(
        text = stringResource(R.string.ADD_GIFT_CARD_SUCCESS_FOOTER_INFO_LABEL),
        type = Text.Type.BODY,
        textSize = Text.Size.X_SMALL,
        modifier = modifier.fillMaxWidth(),
        textAlign = TextAlign.Center
    )
}

@Composable
private fun DontShowAgainCheckbox(
    checked: Boolean,
    onCheckedChanged: (Boolean) -> Unit,
) {
    val interactionSource = remember { MutableInteractionSource() }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = { onCheckedChanged(!checked) }
            ),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = stringResource(R.string.GIFT_CARD_REDEMPTION_DONT_SHOW_AGAIN),
            type = Text.Type.BODY,
            textSize = Text.Size.SMALL,
            modifier = Modifier.weight(1f)
        )
        CompositionLocalProvider(LocalMinimumInteractiveComponentSize provides Dp.Unspecified) {
            Checkbox(
                checked = checked,
                onCheckedChanged = onCheckedChanged
            )
        }
    }
}

@MrtPreview
@Composable
private fun GiftCardRedemptionBottomSheetUncheckedPreview() {
    BonvoyTheme {
        BottomSheet {
            GiftCardRedemptionContent(
                dontShowAgain = false,
                processIntent = {}
            )
        }
    }
}

@MrtPreview
@Composable
private fun GiftCardRedemptionBottomSheetCheckedPreview() {
    BonvoyTheme {
        BottomSheet {
            GiftCardRedemptionContent(
                dontShowAgain = true,
                processIntent = {}
            )
        }
    }
}
