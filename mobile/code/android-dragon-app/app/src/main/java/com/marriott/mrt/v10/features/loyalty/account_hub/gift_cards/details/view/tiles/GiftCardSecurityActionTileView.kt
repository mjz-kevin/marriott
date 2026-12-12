package com.marriott.mrt.v10.features.loyalty.account_hub.gift_cards.details.view.tiles

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.marriott.mrt.bonvoy_components.composables.Switch
import com.marriott.mrt.bonvoy_components.composables.Text
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.colors
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.generalDimens
import com.marriott.mrt.v10.features.loyalty.account_hub.gift_cards.details.model.GiftCardSecurityActionItem
import com.marriott.mrt.v10.features.loyalty.account_hub.gift_cards.details.model.GiftCardSecurityControlActionType
import com.marriott.mrt.v10.features.loyalty.account_hub.gift_cards.details.viewmodel.GiftCardDetailsIntent

@Composable
fun GiftCardSecurityActionTileView(
    action: GiftCardSecurityActionItem,
    processIntent: GiftCardDetailsIntent.() -> Unit
) {
    val showTopDivider = action.shouldDividerVisible &&
        when (action.type) {
            GiftCardSecurityControlActionType.REPORT_LOST,
            GiftCardSecurityControlActionType.REMOVE_CARD -> true
            GiftCardSecurityControlActionType.LOCK_CARD -> false
        }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(color = colors.contentBackground)
            .padding(horizontal = generalDimens.space_xlarge)
    ) {
        if (showTopDivider) {
            HorizontalDivider(
                thickness = generalDimens.border_width_thin,
                color = colors.divider
            )
        }

        if (action.isSwitchVisible) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable {
                        GiftCardDetailsIntent.OnLockSwitchChanged(!action.isSwitchChecked).processIntent()
                    },
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(generalDimens.space_large)
            ) {
                if (action.startIconResId != 0) {
                    Icon(
                        painter = painterResource(action.startIconResId),
                        contentDescription = null,
                        modifier = Modifier.size(24.dp),
                        tint = colors.iconDefault
                    )
                }

                Text(
                    text = action.title,
                    type = Text.Type.SUB_TITLE,
                    textSize = Text.Size.MEDIUM,
                    modifier = Modifier.weight(1f).padding(vertical = generalDimens.space_demi_xlarge)
                )

                Switch(
                    checked = action.isSwitchChecked,
                    onCheckedChange = { isChecked ->
                        GiftCardDetailsIntent.OnLockSwitchChanged(isChecked).processIntent()
                    }
                )
            }
        } else {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable {
                        when (action.type) {
                            GiftCardSecurityControlActionType.REPORT_LOST ->
                                GiftCardDetailsIntent.OnReportLostClick.processIntent()
                            GiftCardSecurityControlActionType.REMOVE_CARD ->
                                GiftCardDetailsIntent.OnRemoveCardClick.processIntent()
                            GiftCardSecurityControlActionType.LOCK_CARD -> {
                                // Lock is handled via the switch branch above; intentional no-op here
                            }
                        }
                    },
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(generalDimens.space_large)
            ) {
                if (action.startIconResId != 0) {
                    val iconTint = when (action.type) {
                        GiftCardSecurityControlActionType.REMOVE_CARD -> colors.messageBorderError
                        else -> colors.iconDefault
                    }
                    Icon(
                        painter = painterResource(action.startIconResId),
                        contentDescription = null,
                        modifier = Modifier.size(24.dp),
                        tint = iconTint
                    )
                }

                Text(
                    text = action.title,
                    type = Text.Type.SUB_TITLE,
                    textSize = Text.Size.MEDIUM,
                    modifier = Modifier.weight(1f).padding(vertical = generalDimens.space_demi_xlarge)
                )

                if (action.endIconResId != 0) {
                    Icon(
                        painter = painterResource(action.endIconResId),
                        contentDescription = null,
                        modifier = Modifier.size(24.dp),
                        tint = colors.iconDefault
                    )
                }
            }
        }
    }
}
