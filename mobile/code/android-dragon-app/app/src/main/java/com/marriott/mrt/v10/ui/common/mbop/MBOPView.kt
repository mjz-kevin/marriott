package com.marriott.mrt.v10.ui.common.mbop

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_components.composables.Text
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.LocalBonvoyColors
import com.marriott.mrt.bonvoy_components.theme.LocalBonvoyGeneralDimens
import com.marriott.mrt.bonvoy_components.theme.MrtPreview

@Composable
fun MBOPReminderView(
    modifier: Modifier = Modifier,
    title: String,
    dateString: String,
    nights: Int
) {
    val generalDimens = LocalBonvoyGeneralDimens.current
    Column(
        horizontalAlignment = Alignment.Start,
        modifier = modifier
            .background(
                color = LocalBonvoyColors.current.contentBackground,
            )
            .padding(
                vertical = generalDimens.space_large,
                horizontal = generalDimens.space_xlarge
            )
    ) {
        Row(
            verticalAlignment = Alignment.Top,
        ) {
            MBOPBadge()
            Spacer(Modifier.width(generalDimens.space_medium))
            Text(
                text = title,
                type = Text.Type.SUB_TITLE,
                textSize = Text.Size.SMALL,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Spacer(Modifier.height(generalDimens.space_large))
        Column(
            horizontalAlignment = Alignment.Start,
        ) {
            Row(
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = stringResource(R.string.AVAILABLE_DATE),
                    type = Text.Type.LABEL,
                    textSize = Text.Size.X_SMALL,
                )
                Text(
                    text = dateString,
                    type = Text.Type.LABEL,
                    textSize = Text.Size.X_SMALL,
                )
            }
            Spacer(Modifier.height(generalDimens.space_medium))
            Row(
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = stringResource(R.string.AT_LEAST_ACCOMMODATIONS),
                    type = Text.Type.LABEL,
                    textSize = Text.Size.X_SMALL,
                )
                Text(
                    text = "$nights ${stringResource(R.string.NIGHTS)}",
                    type = Text.Type.LABEL,
                    textSize = Text.Size.X_SMALL,
                )
            }
        }
    }
}

@MrtPreview
@Composable
private fun MBOPReminderViewPreview() {
    BonvoyTheme {
        MBOPReminderView(
            modifier = Modifier.padding(16.dp),
            title = "活动标题活动标题活动标题活动标题活动标题活动标题活动标题活动标题活动标题活动标题活动标题活动标题活动标题活动标题活动标题活动标题",
            dateString = "2025年12月30日 - 2026年12月29日",
            nights = 99,
        )
    }
}
