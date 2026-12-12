package com.marriott.mrt.v10.features.booking.sub_features.group_reservations.view

import android.content.res.Configuration
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.generalDimens
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.textStyles
import com.marriott.mrt.v10.features.booking.sub_features.group_reservations.view.items.GroupReservationLandingErrorItem

@Composable
fun GroupReservationEventError(
    modifier: Modifier = Modifier,
    item: GroupReservationLandingErrorItem,
) {
    Column(
        modifier = modifier
            .padding(generalDimens.space_xlarge)
            .fillMaxWidth()
            .padding(vertical = generalDimens.space_xxlarge),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = item.errorTitle,
            style = textStyles.textBodyMedium,
        )
        Text(
            modifier = Modifier.padding(top = generalDimens.space_medium),
            text = item.errorDescription,
            style = textStyles.textBodySmallAlt,
        )
    }
}

@Preview(uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun GroupReservationEventErrorPreview() {
    BonvoyTheme {
        GroupReservationEventError(
            item = mockErrorData(),
        )
    }
}

internal fun mockErrorData() =
    GroupReservationLandingErrorItem(
        errorTitle = "活动已结束预订",
        errorDescription = "如有需要，请联系活动策划人",
        buttonTitle = "",
    )
