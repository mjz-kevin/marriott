package com.marriott.mrt.v10.features.loyalty.sign_in.sub_features.join.adapter_items

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.marriott.components.view_extensions.ComposableContent
import com.marriott.components.view_extensions.LayoutSize
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.v10.ui.common.recycler_view.adapter_model.BaseComposeItem

data class ComposeBodyConsentItem(
        @StringRes val textRes: Int,
) : BaseComposeItem(
        ComposableContent(width = LayoutSize.MatchParent) {
            BodyConsent(textRes)
        }
)

@Composable
fun BodyConsent(@StringRes textRes: Int) {
    BonvoyTheme {
        Row(
                modifier = Modifier
                        .padding(
                                horizontal = 32.dp,
                                vertical = 10.dp,
                        )
                        .fillMaxWidth()
        ) {
            Divider()

            Text(
                    modifier = Modifier
                            .padding(horizontal = 24.dp)
                            .wrapContentWidth(),
                    text = stringResource(textRes),
                    style = textStyles.textLabelXSmall
            )

            Divider()
        }
    }
}

@Composable
private fun RowScope.Divider() {
    HorizontalDivider(
            modifier = Modifier
                    .weight(1f)
                    .align(Alignment.CenterVertically),
            thickness = 1.dp,
            color = BonvoyTheme.colors.divider,
    )
}

@Preview(showBackground = true)
@Composable
private fun PreBodyConsent() {
    BodyConsent(R.string.CN_CONSENT_REQUIRED_CONSENTS_SUBTITLE_TEXT)
}