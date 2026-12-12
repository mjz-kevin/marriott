package com.marriott.mrt.v10.features.booking.sub_features.room_list.onepage.view

import androidx.annotation.DrawableRes
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Icon
import androidx.compose.material3.VerticalDivider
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
import com.marriott.mrt.bonvoy_components.theme.MrtPreview

private const val ICON_OFFSET = 0.8

@Composable
fun DateAndRoomGuestCard(
    dateLabel: String,
    roomGuestLabel: String,
    onDatesClick: () -> Unit,
    onRoomsGuestsClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Card(
        type = Card.Type.TYPE_9,
        modifier = modifier
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Min),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconTextChip(
                label = dateLabel,
                iconResId = R.drawable.ic_calendar_10,
                onClick = onDatesClick
            )

            VerticalDivider(
                modifier = Modifier.fillMaxHeight(),
                color = colors.cardBorderDefault
            )

            IconTextChip(
                modifier = Modifier.weight(1f),
                label = roomGuestLabel,
                iconResId = R.drawable.ic_person_10,
                overflow = TextOverflow.Ellipsis,
                onClick = onRoomsGuestsClick
            )
        }
    }
}

@Composable
private fun IconTextChip(
    modifier: Modifier = Modifier,
    label: String,
    @DrawableRes iconResId: Int,
    onClick: () -> Unit,
    overflow: TextOverflow = TextOverflow.Clip
) {
    Row(
        modifier = modifier
            .clickable {
                onClick()
            }
            .padding(BonvoyTheme.generalDimens.space_large),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Start
    ) {
        Icon(
            modifier = Modifier.size(16.dp).offset(y = ICON_OFFSET.dp),
            painter = painterResource(iconResId),
            contentDescription = null,
            tint = colors.iconDefault
        )
        Spacer(modifier = Modifier.width(BonvoyTheme.generalDimens.space_small))
        Text(
            text = label,
            type = Text.Type.BODY,
            textSize = Text.Size.SMALL,
            maxLines = 1,
            overflow = overflow,
        )
    }
}

@MrtPreview
@Composable
private fun DateAndRoomGuestCardPreview() {
    BonvoyTheme {
        Column(modifier = Modifier.width(360.dp)) {
            DateAndRoomGuestCard(
                dateLabel = "1月1日至1月2日",
                roomGuestLabel = "3间客房，3位宾客，宠物",
                onDatesClick = {},
                onRoomsGuestsClick = {}
            )
            DateAndRoomGuestCard(
                dateLabel = "1月1日至1月2日",
                roomGuestLabel = "1间客房，1位宾客",
                onDatesClick = {},
                onRoomsGuestsClick = {}
            )
            DateAndRoomGuestCard(
                dateLabel = "12月29日至12月30日",
                roomGuestLabel = "3间客房，3位宾客，宠物",
                onDatesClick = {},
                onRoomsGuestsClick = {}
            )
        }
    }
}
