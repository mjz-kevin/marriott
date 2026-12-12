package com.marriott.mrt.v10.features.booking.sub_features.group_reservations.view

import android.content.res.Configuration
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.colors
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.generalDimens
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.textStyles
import com.marriott.mrt.v10.core.persistence.models.group_reservations.GroupReservationEventLink
import com.marriott.mrt.v10.features.booking.sub_features.group_reservations.view.items.GroupReservationLandingDetailsItem

private const val MAX_DESCRIPTION_LINE_COUNT = 3

@Composable
fun GroupReservationEventDetails(
    modifier: Modifier = Modifier,
    item: GroupReservationLandingDetailsItem,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = generalDimens.space_xlarge),
    ) {
        Text(
            text = item.eventName,
            style = textStyles.textSubTitleXLarge,
        )

        item.eventStartDate?.run {
            Text(
                modifier = Modifier.padding(top = generalDimens.space_medium),
                text = this,
                style = textStyles.textBodySmallAlt,
            )
        }

        item.eventDescription?.run {
            Description(description = this)
        }

        if (item.primaryEventLink != null || item.secondaryEventLink != null) {
            Row(
                modifier = Modifier
                    .padding(top = generalDimens.space_large)
                    .fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                item.primaryEventLink?.TextLink(item.onLinkClicked)
                item.secondaryEventLink?.TextLink(item.onLinkClicked)
            }
        }

        HorizontalDivider(
            modifier = Modifier.padding(top = generalDimens.space_demi_xlarge),
            color = colors.divider,
        )
    }
}

@Composable
private fun Description(description: String) {
    var isExpand by rememberSaveable(description) { mutableStateOf(true) }
    var lineCount by rememberSaveable(description) { mutableIntStateOf(-1) }

    Text(
        modifier = Modifier.padding(top = generalDimens.space_large),
        text = description,
        style = textStyles.textBodySmall,
        overflow = TextOverflow.Ellipsis,
        maxLines = if (isExpand) Int.MAX_VALUE else MAX_DESCRIPTION_LINE_COUNT,
        onTextLayout = { layoutResult ->
            if (lineCount < 0 && layoutResult.lineCount > MAX_DESCRIPTION_LINE_COUNT) {
                lineCount = layoutResult.lineCount
                isExpand = false
            }
        }
    )

    if (lineCount > MAX_DESCRIPTION_LINE_COUNT) {
        Text(
            modifier = Modifier
                .padding(top = generalDimens.space_medium)
                .clickable { isExpand = !isExpand },
            text = stringResource(if (isExpand) R.string.SHOW_LESS else R.string.VIEW_MORE_TITLE),
            style = textStyles.textBodySmall,
            textDecoration = TextDecoration.Underline,
        )
    }
}

@Composable
private fun GroupReservationEventLink.TextLink(onLinkClicked: (url: String) -> Unit) {
    Row(
        modifier = Modifier
            .clickable { onLinkClicked(link) }
            .padding(vertical = generalDimens.space_medium),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = name,
            style = textStyles.textBodySmall,
            fontWeight = FontWeight.Medium,
        )

        Icon(
            modifier = Modifier.padding(start = generalDimens.space_small),
            painter = painterResource(R.drawable.ic_arrow_link_10),
            contentDescription = null,
            tint = colors.iconDefault,
        )
    }
}

@Preview(uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun GroupReservationEventDetailsPreview() {
    BonvoyTheme {
        GroupReservationEventDetails(
            item = mockDetailsData(),
        )
    }
}

internal fun mockDetailsData() =
    GroupReservationLandingDetailsItem(
        eventId = "",
        eventName = "test event name",
        eventStartDate = "text event start date",
        eventDescription = "test event description\ntest event description\ntest event description\ntest event description",
        primaryEventLink = GroupReservationEventLink(
            name = "test primary event link",
            link = "",
        ),
        secondaryEventLink = GroupReservationEventLink(
            name = "test secondary event link",
            link = "",
        ),
        onLinkClicked = {},
    )
