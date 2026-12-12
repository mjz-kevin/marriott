package com.marriott.mrt.v10.features.booking.sub_features.reservation_confirmation.view

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_components.composables.Card
import com.marriott.mrt.bonvoy_components.composables.Text
import com.marriott.mrt.bonvoy_components.extension.shadow02
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.colors
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.generalDimens
import com.marriott.mrt.bonvoy_components.theme.MrtPreview
import com.marriott.mrt.bonvoy_components.theme.StaticButtonDimens
import com.marriott.mrt.bonvoy_components.theme.brand.brandColor
import com.marriott.mrt.v10.features.booking.sub_features.reservation_confirmation.view_model.ReservationConfirmationIntent
import com.marriott.mrt.v10.features.booking.sub_features.reservation_confirmation.view_model.ReservationConfirmationState

private const val ACTION_CARD_COUNT = 3
private const val ACTION_CARD_HEIGHT_NUMERATOR = 96
private const val ACTION_CARD_HEIGHT_DENOMINATOR = 93
private const val ACTION_ROW_PREVIEW_MIN_HEIGHT_MULTIPLIER = 3

/** Share, save-to-wishlist, and add-to-calendar action cards. */
@Composable
internal fun ActionRow(
    state: ReservationConfirmationState,
    processIntent: (ReservationConfirmationIntent) -> Unit,
) {
    ActionRowContent(
        ActionRowContentModel(
            brandCode = state.brandCode,
            shareLabel = stringResource(R.string.SHARE_SHEET_SHARE),
            favoriteIconRes = state.favoriteIconRes,
            favoriteLabel = state.favoriteIconStatus?.let { stringResource(state.favoriteIconText) },
            favoriteContentDescription = state.favoriteButtonAda,
            calendarLabel = stringResource(R.string.STAY_ADD_TO_CALENDAR_BUTTON_TITLE),
            callbacks = ActionRowCallbacks(
                onShareClick = { processIntent(ReservationConfirmationIntent.OnShareCardClicked) },
                onFavoriteClick = { processIntent(ReservationConfirmationIntent.OnSaveCardClicked) },
                onCalendarClick = {
                    processIntent(ReservationConfirmationIntent.OnAddToCalendarCardClicked)
                },
            ),
        ),
    )
}

private data class ActionRowCallbacks(
    val onShareClick: () -> Unit,
    val onFavoriteClick: () -> Unit,
    val onCalendarClick: () -> Unit,
)

private data class ActionRowContentModel(
    val brandCode: String?,
    val shareLabel: String,
    val favoriteIconRes: Int,
    val favoriteLabel: String?,
    val favoriteContentDescription: String?,
    val calendarLabel: String,
    val callbacks: ActionRowCallbacks,
)

@Composable
private fun ActionRowContent(model: ActionRowContentModel) {
    BoxWithConstraints(
        modifier = Modifier
            .fillMaxWidth()
            .padding(
                start = generalDimens.space_xlarge,
                end = generalDimens.space_xlarge,
                top = generalDimens.space_xlarge,
            ),
    ) {
        val cardDimension = (
            this.maxWidth - generalDimens.space_xlarge
            ) / ACTION_CARD_COUNT
        val height = cardDimension * ACTION_CARD_HEIGHT_NUMERATOR / ACTION_CARD_HEIGHT_DENOMINATOR
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = generalDimens.space_small),
            horizontalArrangement = Arrangement.spacedBy(generalDimens.space_large),
            verticalAlignment = Alignment.Top,
        ) {
            ActionCard(
                modifier = Modifier.height(height = height).weight(1f),
                iconRes = R.drawable.ic_share_10,
                brandCode = model.brandCode,
                label = model.shareLabel,
                labelStyle = ActionCardLabelStyle.SHARE,
                onClick = model.callbacks.onShareClick,
            )
            if (model.favoriteLabel != null) {
                ActionCard(
                    modifier = Modifier.height(height = height).weight(1f),
                    iconRes = model.favoriteIconRes,
                    brandCode = model.brandCode,
                    label = model.favoriteLabel,
                    labelStyle = ActionCardLabelStyle.FAVORITE,
                    contentDescription = model.favoriteContentDescription,
                    onClick = model.callbacks.onFavoriteClick,
                )
            }
            ActionCard(
                modifier = Modifier.height(height = height).weight(1f),
                iconRes = R.drawable.ic_add_to_calendar_10,
                brandCode = model.brandCode,
                label = model.calendarLabel,
                labelStyle = ActionCardLabelStyle.CALENDAR,
                onClick = model.callbacks.onCalendarClick,
            )
        }
    }
}

private enum class ActionCardLabelStyle {
    SHARE,
    FAVORITE,
    CALENDAR,
}

@Composable
private fun ActionCard(
    modifier: Modifier = Modifier,
    iconRes: Int,
    brandCode: String?,
    label: String,
    labelStyle: ActionCardLabelStyle,
    onClick: () -> Unit,
    contentDescription: String? = null,
) {
    val maxLines = when (labelStyle) {
        ActionCardLabelStyle.SHARE -> 1
        ActionCardLabelStyle.FAVORITE,
        ActionCardLabelStyle.CALENDAR -> 2
    }
    val adaDescription = contentDescription ?: label

    Card(
        type = Card.Type.TYPE_1,
        modifier = modifier
            .shadow02(borderRadius = generalDimens.border_radius_card_default)
            .semantics {
                role = Role.Button
                this.contentDescription = adaDescription
            },
        onClick = onClick,
    ) {
        ActionCardContent(
            iconRes = iconRes,
            brandCode = brandCode,
            label = label,
            maxLines = maxLines,
        )
    }
}

@Composable
private fun ActionCardContent(
    iconRes: Int,
    brandCode: String?,
    label: String,
    maxLines: Int,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(
                top = generalDimens.chip_large_padding,
                start = generalDimens.space_medium,
                end = generalDimens.space_medium,
                bottom = generalDimens.space_medium,
            ),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Icon(
            painter = painterResource(iconRes),
            contentDescription = null,
            tint = brandCode?.let { BonvoyTheme.brandColor(it).icon } ?: colors.iconDefault,
            modifier = Modifier.size(StaticButtonDimens.size_button_default_icon),
        )
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = label,
                type = Text.Type.SUB_TITLE,
                textSize = Text.Size.SMALL,
                textAlign = TextAlign.Center,
                maxLines = maxLines,
                modifier = Modifier.padding(
                    start = generalDimens.space_medium,
                    end = generalDimens.space_medium,
                ),
            )
        }
    }
}

/** Chinese preview strings for locale preview. */
private object ActionRowPreviewData {
    const val SHARE = "分享"
    const val SAVED_HOTEL = "已收藏酒店"
    const val ADD_TO_CALENDAR = "添加至日历"
    const val FAVORITE_ADA = "保存酒店"
}

@Composable
private fun ActionRowPreviewHost(
    content: @Composable () -> Unit,
) {
    BonvoyTheme {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(
                    min = generalDimens.space_demi_xxlarge * ACTION_ROW_PREVIEW_MIN_HEIGHT_MULTIPLIER +
                        generalDimens.space_demi_xlarge +
                        generalDimens.space_demi_large,
                )
                .background(colors.contentBackground),
        ) {
            content()
        }
    }
}

@MrtPreview
@Composable
internal fun ActionRowThreeCardsPreview() {
    ActionRowPreviewHost {
        ActionRowContent(
            ActionRowContentModel(
                brandCode = "MC",
                shareLabel = ActionRowPreviewData.SHARE,
                favoriteIconRes = R.drawable.ic_heart_filled_10,
                favoriteLabel = ActionRowPreviewData.SAVED_HOTEL,
                favoriteContentDescription = ActionRowPreviewData.FAVORITE_ADA,
                calendarLabel = ActionRowPreviewData.ADD_TO_CALENDAR,
                callbacks = ActionRowCallbacks(
                    onShareClick = {},
                    onFavoriteClick = {},
                    onCalendarClick = {},
                ),
            ),
        )
    }
}

@MrtPreview
@Composable
internal fun ActionRowTwoCardsPreview() {
    ActionRowPreviewHost {
        ActionRowContent(
            ActionRowContentModel(
                brandCode = "MC",
                shareLabel = ActionRowPreviewData.SHARE,
                favoriteIconRes = R.drawable.ic_heart_outlined_10,
                favoriteLabel = null,
                favoriteContentDescription = null,
                calendarLabel = ActionRowPreviewData.ADD_TO_CALENDAR,
                callbacks = ActionRowCallbacks(
                    onShareClick = {},
                    onFavoriteClick = {},
                    onCalendarClick = {},
                ),
            ),
        )
    }
}
