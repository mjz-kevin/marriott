package com.marriott.mrt.v10.features.booking.sub_features.rate_list.view

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.max
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_components.composables.Text
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.colors
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.generalDimens
import com.marriott.mrt.bonvoy_components.theme.MrtPreview
import com.marriott.mrt.v10.features.booking.sub_features.rate_list.view_model.RateListIntent

private const val BASE_MIN_TOOLBAR_HEIGHT = 51

@Composable
fun RateListTopToolbar(
    title: String?,
    recommendedHeight: Dp,
    modifier: Modifier = Modifier,
    processIntent: (RateListIntent) -> Unit,
) {
    Row(
        modifier = modifier
            .shadow(
                elevation = generalDimens.shadow_04,
                ambientColor = colors.shadow04,
                spotColor = colors.shadow04,
            )
            .background(colors.contentBackground)
            .fillMaxWidth()
            .heightIn(min = max(BASE_MIN_TOOLBAR_HEIGHT.dp, recommendedHeight))
            .statusBarsPadding()
            .padding(end = generalDimens.space_xlarge),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            modifier = Modifier
                .clickable {
                    processIntent(RateListIntent.OnBackClicked)
                }
                .padding(
                    horizontal = generalDimens.space_xlarge,
                    vertical = generalDimens.space_large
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
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@MrtPreview
@Composable
private fun RateListTopToolbarPreview() {
    BonvoyTheme {
        Column(Modifier.fillMaxWidth()) {
            RateListTopToolbar(
                title = "豪华大床房",
                recommendedHeight = 51.dp,
                processIntent = {},
            )
            Spacer(Modifier.height(8.dp))
            RateListTopToolbar(
                title = "豪华大床房, 测试title，豪华大床房, 测试title，豪华大床房, 测试title",
                recommendedHeight = 51.dp,
                processIntent = {},
            )
        }
    }
}
