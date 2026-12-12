package com.marriott.mrt.v10.features.search.sub_features.location_input.view

import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_components.composables.Text
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme

@Composable
fun LocationAccessNotAuthorizedView(
        modifier: Modifier = Modifier,
        onLocationPermissionRequest: () -> Unit
) {
    Row(
            modifier = modifier
                    .padding(bottom = BonvoyTheme.generalDimens.space_large)
                    .border(
                            width = BonvoyTheme.generalDimens.border_width_thin,
                            color = BonvoyTheme.colors.attentionText,
                            shape = RoundedCornerShape(
                                    BonvoyTheme.generalDimens.border_radius_card_default
                            )
                    )
                    .padding(BonvoyTheme.generalDimens.space_large)
                    .fillMaxWidth()
                    .clickable {
                        onLocationPermissionRequest()
                    },
            horizontalArrangement = Arrangement.spacedBy(BonvoyTheme.generalDimens.space_demi_large)
    ) {
        Image(
                painter = painterResource(R.drawable.ic_information_10),
                contentDescription = null,
                colorFilter = ColorFilter.tint(BonvoyTheme.colors.attentionText),
                modifier = Modifier.testTag("infoIcon")
        )
        Column {
            Text(
                    text = stringResource(R.string.NOT_AUTHORIZED_LOCATION_ACCESS),
                    type = Text.Type.SUB_TITLE,
                    textSize = Text.Size.SMALL,
                    modifier = Modifier.padding(bottom = BonvoyTheme.generalDimens.space_medium)
            )
            Text(
                    text = stringResource(R.string.AUTHORIZING_LOCATION_ACCESS),
                    type = Text.Type.BUTTON,
                    textSize = Text.Size.SMALL,
                    inlineEndIcon = {
                        Image(
                                painter = painterResource(R.drawable.ic_arrow_forward_10),
                                contentDescription = null,
                                colorFilter = ColorFilter.tint(BonvoyTheme.colors.iconDefault),
                        )
                    },
                    modifier = Modifier.testTag("allowLocationAccessButton")
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun LocationAccessNotAuthorizedViewPreview() {
    BonvoyTheme {
        LocationAccessNotAuthorizedView(
                onLocationPermissionRequest = {}
        )
    }
}