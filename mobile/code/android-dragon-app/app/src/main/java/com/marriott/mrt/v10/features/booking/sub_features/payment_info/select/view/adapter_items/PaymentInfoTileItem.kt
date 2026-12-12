package com.marriott.mrt.v10.features.booking.sub_features.payment_info.select.view.adapter_items

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.RadioButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_components.composables.Dialog
import com.marriott.mrt.bonvoy_components.composables.Text
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.colors
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.generalDimens
import com.marriott.mrt.bonvoy_components.theme.MrtPreview
import com.marriott.mrt.core.extensions.DialogSelection
import com.marriott.mrt.v10.features.booking.sub_features.payment_info.select.view_model.SelectPaymentInfoIntent
import com.marriott.mrt.v10.features.booking.sub_features.payment_info.select.view_model.SelectPaymentInfoIntentLambda

internal data class PaymentInfoTileItem(
    val id: String,
    @param:DrawableRes val typeIconResId: Int,
    val cardType: String,
    val cardNumber: String,
    val cardLabel: String?,
    val isExpired: Boolean = false,
    val isAcceptedAtProperty: Boolean = true,
    val expiringDate: String? = null,
    val hideDivider: Boolean = false,
) : SelectPaymentInfoItem {

    override fun key(index: Int): Any = id

    var isSelected by mutableStateOf(false)

    @Composable
    override fun Content(processIntent: SelectPaymentInfoIntentLambda) {
        PaymentInfoTileView(
            item = this,
            processIntent = processIntent,
        )
    }
}

@Composable
internal fun PaymentInfoTileView(
    item: PaymentInfoTileItem,
    modifier: Modifier = Modifier,
    processIntent: SelectPaymentInfoIntentLambda,
) {
    val onSelect = { processIntent(SelectPaymentInfoIntent.OnPaymentMethodSelected(item.id)) }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onSelect)
            .padding(horizontal = generalDimens.space_xlarge)
            .padding(top = generalDimens.space_demi_xlarge),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Top,
        ) {
            Image(
                painter = painterResource(id = item.typeIconResId),
                contentDescription = item.cardType,
                modifier = Modifier.size(
                    width = 22.dp,
                    height = generalDimens.space_large,
                ),
            )
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(start = generalDimens.space_medium),
            ) {
                Text(
                    text = item.cardNumber,
                    type = Text.Type.SUB_TITLE,
                    textSize = Text.Size.LARGE,
                )
                item.cardLabel?.let { label ->
                    Text(
                        text = label,
                        type = Text.Type.LABEL,
                        textSize = Text.Size.X_SMALL,
                        modifier = Modifier.padding(top = generalDimens.space_small),
                    )
                }
                if (item.isExpired) {
                    PaymentInfoErrorRow(
                        text = stringResource(R.string.CREDIT_CARD_ERROR_CARD_EXPIRED),
                        modifier = Modifier.padding(top = generalDimens.space_small),
                    )
                }
                if (!item.isAcceptedAtProperty) {
                    PaymentInfoErrorRow(
                        text = stringResource(R.string.CREDIT_CARD_ERROR_NOT_ACCEPTED_AT_PROPERTY),
                        modifier = Modifier.padding(top = generalDimens.space_small),
                    )
                }
                item.expiringDate?.let { date ->
                    PaymentInfoErrorRow(
                        text = stringResource(R.string.CREDIT_CARD_WARNING_CARD_EXPIRING, date),
                        modifier = Modifier.padding(top = generalDimens.space_small),
                    )
                }
                if (!item.isExpired) {
                    Text(
                        text = stringResource(R.string.GENERAL_EDIT),
                        type = Text.Type.BUTTON,
                        textSize = Text.Size.SMALL,
                        modifier = Modifier
                            .padding(top = generalDimens.space_small)
                            .semantics { role = Role.Button }
                            .clickable {
                                processIntent(SelectPaymentInfoIntent.OnEditPaymentMethod(item.id))
                            },
                    )
                } else {
                    TextWithDeleteDialog(
                        id = item.id,
                        processIntent = processIntent,
                    )
                }
            }
            RadioButton(
                selected = item.isSelected,
                onClick = onSelect,
                modifier = Modifier.padding(start = generalDimens.space_small),
            )
        }
        if (!item.hideDivider) {
            HorizontalDivider(
                modifier = Modifier.padding(top = generalDimens.space_large),
                thickness = generalDimens.border_width_thin,
                color = colors.divider,
            )
        }
    }
}

@Composable
private fun TextWithDeleteDialog(
    id: String,
    processIntent: SelectPaymentInfoIntentLambda,
) {
    var showDeleteDialog by remember { mutableStateOf(false) }

    Text(
        text = stringResource(R.string.CREDIT_CARD_REMOVE_ALERT_TITLE),
        type = Text.Type.BUTTON,
        textSize = Text.Size.SMALL,
        modifier = Modifier
            .padding(top = generalDimens.space_small)
            .semantics { role = Role.Button }
            .clickable { showDeleteDialog = true },
    )

    if (showDeleteDialog) {
        Dialog(
            title = stringResource(R.string.CREDIT_CARD_REMOVE_ALERT_TITLE),
            message = stringResource(R.string.CREDIT_CARD_REMOVE_THIS_CARD),
            positiveAction = stringResource(R.string.CREDIT_CARD_DELETE_BUTTON),
            negativeAction = stringResource(R.string.CANCEL_BUTTON_TITLE),
        ) { selection ->
            showDeleteDialog = false
            if (selection == DialogSelection.Positive) {
                processIntent(SelectPaymentInfoIntent.OnDeletePaymentMethod(id))
            }
        }
    }
}

@Composable
private fun PaymentInfoErrorRow(
    text: String,
    modifier: Modifier = Modifier,
) {
    Row(modifier = modifier) {
        Icon(
            painter = painterResource(R.drawable.ic_alert_10),
            contentDescription = null,
            tint = colors.errorText,
            modifier = Modifier
                .padding(end = generalDimens.space_medium)
                .size(16.dp),
        )
        Text(
            text = text,
            type = Text.Type.ERROR,
            textSize = Text.Size.X_SMALL,
        )
    }
}

@MrtPreview
@Composable
private fun PaymentInfoTileViewPreview() {
    BonvoyTheme {
        PaymentInfoTileView(
            item = PaymentInfoTileItem(
                id = "1",
                typeIconResId = R.drawable.ic_card_art_visa_10,
                cardType = "Visa",
                cardNumber = "•••• 1234",
                cardLabel = "Personal",
            ).apply { isSelected = true },
            processIntent = {},
        )
    }
}
