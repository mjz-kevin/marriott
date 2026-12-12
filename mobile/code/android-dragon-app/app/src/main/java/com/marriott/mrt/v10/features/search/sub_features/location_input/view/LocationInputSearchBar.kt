package com.marriott.mrt.v10.features.search.sub_features.location_input.view

import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_components.composables.Text
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme

@Composable
fun LocationInputSearchBar(
        locationInput: String,
        modifier: Modifier = Modifier,
        onLocationInputChange: (String) -> Unit,
        onLocationClick: () -> Unit,
        onLocationInputClear: () -> Unit
) {
    var isFocused by remember {
        mutableStateOf(true)
    }

    Box(
            modifier = Modifier
                    .padding(
                            vertical = BonvoyTheme.generalDimens.space_large,
                    )
    ) {
        Box(
                modifier = modifier
                        .height(56.dp)
                        .border(
                                width = BonvoyTheme.generalDimens.border_width_thin,
                                color = if (isFocused) BonvoyTheme.colors.actionBorder
                                else BonvoyTheme.colors.borderAlternate,
                                shape = RoundedCornerShape(
                                        BonvoyTheme.generalDimens.border_radius_lg
                                )
                        )
                        .padding(BonvoyTheme.generalDimens.space_large),
                contentAlignment = Alignment.Center
        ) {
            LocationInputSearchBarTextField(
                    locationInput = locationInput,
                    onLocationInputChange = onLocationInputChange,
                    onLocationClick = onLocationClick,
                    onLocationInputClear = onLocationInputClear,
                    onFocusChange = { isFocused = it }
            )
        }
    }
}

@Composable
fun LocationInputSearchBarTextField(
        locationInput: String,
        onLocationInputChange: (String) -> Unit,
        onLocationClick: () -> Unit,
        onLocationInputClear: () -> Unit,
        onFocusChange: (Boolean) -> Unit
) {
    val focusRequester = remember { FocusRequester() }

    LaunchedEffect(Unit) {
        focusRequester.requestFocus()
    }
    BasicTextField(
            value = locationInput,
            onValueChange = onLocationInputChange,
            textStyle = BonvoyTheme.textStyles.textBodySmall,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text),
            singleLine = true,
            cursorBrush = SolidColor(BonvoyTheme.colors.iconDecorative),
            modifier = Modifier
                    .focusRequester(focusRequester)
                    .onFocusChanged {
                        onFocusChange(it.isFocused)
                    }.testTag("searchBarEditTextField"),
            decorationBox = { innerBox ->
                Row(
                        modifier = Modifier
                                .fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                            modifier = Modifier
                                    .weight(1f),
                            contentAlignment = Alignment.CenterStart
                    ) {
                        if (locationInput.isEmpty()) {
                            Text(
                                    text = stringResource(R.string.SEARCH_BAR_TEXT),
                                    type = Text.Type.BODY,
                                    textSize = Text.Size.SMALL,
                                    colorType = Text.ColorType.ALTERNATE,
                                    modifier = Modifier.fillMaxWidth().testTag("hintText")
                            )
                        }
                        innerBox()
                    }
                    if (locationInput.isEmpty()) {
                        Image(
                                painter = painterResource(R.drawable.ic_locate_10),
                                contentDescription = null,
                                modifier = Modifier
                                        .padding(start = BonvoyTheme.generalDimens.space_medium)
                                        .clickable { onLocationClick() }
                                        .testTag("locationIcon"),
                                colorFilter = ColorFilter.tint(BonvoyTheme.colors.iconDecorative),
                        )
                    } else {
                        Image(
                                painter = painterResource(R.drawable.ic_cancel_10),
                                contentDescription = null,
                                modifier = Modifier
                                        .padding(start = BonvoyTheme.generalDimens.space_medium)
                                        .clickable { onLocationInputClear() }
                                        .testTag("clearFieldButton"),
                                colorFilter = ColorFilter.tint(BonvoyTheme.colors.iconAlt),
                        )
                    }
                }
            }
    )
}

@Preview(showBackground = true)
@Composable
private fun LocationInputSearchBarPreview() {
    BonvoyTheme {
        LocationInputSearchBar(
                locationInput = "上海",
                onLocationInputChange = { _ -> },
                onLocationClick = { },
                onLocationInputClear = { },
        )
    }
}