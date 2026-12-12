package com.marriott.mrt.v10.features.booking.sub_features.room_list.view

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_components.composables.Text
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.colors
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.generalDimens
import com.marriott.mrt.bonvoy_components.theme.MrtPreview
import com.marriott.mrt.v10.features.booking.sub_features.room_list.view_model.RoomListIntent

@Composable
fun RoomListTopAppBar(
    title: String?,
    modifier: Modifier = Modifier,
    processIntent: (RoomListIntent) -> Unit,
) {
    Row(
        modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .heightIn(min = 51.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            modifier = Modifier
                .clickable {
                    processIntent(RoomListIntent.OnBackClicked)
                }
                .padding(
                    horizontal = generalDimens.space_xlarge,
                    vertical = generalDimens.space_demi_xlarge
                ),
            painter = painterResource(R.drawable.ic_arrow_back_10),
            tint = colors.iconDefault,
            contentDescription = null
        )

        title?.let {
            Text(
                modifier = Modifier.weight(1f),
                textAlign = TextAlign.Start,
                text = title,
                type = Text.Type.BODY,
                textSize = Text.Size.SMALL,
                maxLines = 1,
            )
        }
    }
}

@MrtPreview
@Composable
fun MrtTopAppBarPreview() {
    BonvoyTheme {
        RoomListTopAppBar(
            title = "长沙中建万怡酒店",
            processIntent = {},
        )
    }
}
