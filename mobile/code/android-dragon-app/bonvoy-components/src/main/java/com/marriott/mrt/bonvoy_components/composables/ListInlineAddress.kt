package com.marriott.mrt.bonvoy_components.composables

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.marriott.mrt.bonvoy_components.R
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme

@Composable
fun ListInlineAddress(
        onDirectionClicked: () -> Unit,
        modifier: Modifier = Modifier,
        addressHeader1Text: String? = null,
        addressHeader2Text: String? = null,
        header1BrandCode: String? = null,
        header2BrandCode: String? = null,
        overline: String? = null,
        showDivider: Boolean = true,
        onAddressHeader2Clicked: (() -> Unit)? = null,
) {
    Column(modifier) {
        overline?.let {
            Text(
                    it.uppercase(),
                    Text.Type.OVERLINE,
                    Text.Size.MEDIUM,
                    Modifier.padding(bottom = BonvoyTheme.generalDimens.space_large).testTag("addressLabel")
            )
        }
        Row(
                Modifier.clickable { onDirectionClicked() },
                verticalAlignment = Alignment.CenterVertically
        ) {
            Column(Modifier.weight(1f)) {
                addressHeader1Text?.let {
                    Text(
                            it,
                            Text.Type.SUB_TITLE,
                            Text.Size.MEDIUM,
                            brandCode = header1BrandCode,
                            modifier = Modifier.testTag("hotelAddress")
                    )
                }
            }
            Icon(
                    painterResource(R.drawable.ic_directions_10),
                    stringResource(R.string.DIRECTION_ADA),
                    Modifier
                            .size(BonvoyTheme.generalDimens.space_demi_xlarge)
                            .testTag("directionButton"),
                    tint = BonvoyTheme.colors.defaultText
            )
        }

        addressHeader2Text?.let {
            Text(
                    it,
                    Text.Type.SUB_TITLE,
                    Text.Size.MEDIUM,
                    Modifier
                            .padding(vertical = BonvoyTheme.generalDimens.space_medium)
                            .clickable { onAddressHeader2Clicked?.invoke() }
                            .testTag("hotelPhoneNumber"),
                    brandCode = header2BrandCode
            )
        }
        if (showDivider) {
            Divider()
        }
    }
}

@Preview
@Composable
private fun ListInlineAddressPreview() {
    BonvoyTheme {
        ListInlineAddress(
                {}, addressHeader1Text = "1535 Broadway, \n New York, NY 10036",
                addressHeader2Text = "+1 (541) 753-0199", overline = "Address",
                header1BrandCode = "AK"
        )
    }
}