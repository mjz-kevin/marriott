package com.marriott.mrt.v10.features.search.sub_features.location_input.view

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_components.composables.Text
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.StaticBonvoyColors
import com.marriott.mrt.bonvoy_components.theme.StaticTextDimens
import com.marriott.mrt.bonvoy_components.theme.bonvoyFontFamily
import com.marriott.mrt.v10.features.search.sub_features.location_input.view_model.LocationInputOptionItem


@Composable
fun LocationSuggestionsView(
        items: List<LocationInputOptionItem>,
        onTileItemSelect: (LocationInputOptionItem) -> Unit
) {
    items.forEachIndexed { index, item ->
        key(item.key) {
            LocationSuggestionItem(
                    item = item,
                    onTileItemSelect = onTileItemSelect
            )
        }

        if (index != items.lastIndex) {
            Spacer(modifier = Modifier.height(BonvoyTheme.generalDimens.space_medium))
        } else {
            Spacer(modifier = Modifier.height(BonvoyTheme.generalDimens.space_xlarge))
        }
    }
}

@Composable
fun LocationSuggestionItem(
        item: LocationInputOptionItem,
        onTileItemSelect: (LocationInputOptionItem) -> Unit
) {
    Row(
            modifier = Modifier
                    .fillMaxWidth()
                    .clickable {
                        onTileItemSelect(item)
                    },
            verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
                modifier = Modifier
                        .padding(end = BonvoyTheme.generalDimens.space_large)
                        .size(48.dp)
                        .background(
                                color = BonvoyTheme.colors.actionTertiary,
                                shape = RoundedCornerShape(
                                        BonvoyTheme.generalDimens.border_radius_m
                                )
                        ),
                contentAlignment = Alignment.Center
        ) {
            Image(
                    painter = painterResource(R.drawable.ic_location_10),
                    contentDescription = null,
                    modifier = Modifier.size(16.dp).testTag("locationSuggestionLocationIcon"),
                    colorFilter = ColorFilter.tint(BonvoyTheme.colors.iconDefault),
            )
        }


        val annotatedText = buildAnnotatedString {
            val start = item.highlightIndex?.first ?: -1
            val end = item.highlightIndex?.second ?: -1
            append(item.headlineText)

            val color = if (BonvoyTheme.darkTheme) {
                StaticBonvoyColors.default_text_dark
            } else {
                StaticBonvoyColors.default_text_light
            }
            val fontSize = StaticTextDimens.text_size_subtitle_medium
            val fontFamily = bonvoyFontFamily
            val fontWeight = FontWeight.Medium

            if (start != -1 && end != -1) {
                addStyle(
                        style = SpanStyle(
                                color = color,
                                fontSize = fontSize,
                                fontFamily = fontFamily,
                                fontWeight = fontWeight
                        ), start, end
                )
            }
        }
        Text(
                text = annotatedText,
                type = Text.Type.BODY,
                textSize = Text.Size.MEDIUM,
                maxLines = 2,
                modifier = Modifier.testTag("locationSuggestion")
        )
    }
}

@Preview(showBackground = true)
@Composable
fun LocationSuggestionsViewPreview() {
    BonvoyTheme {
        LocationSuggestionItem(
                item = LocationInputOptionItem(
                        headlineText = "中国上海市浦东新区迎宾高速公路上海浦东国际机场（PVG）",
                        highlightIndex = Pair(2, 3)
                ),
                onTileItemSelect = {}
        )
    }
}