package com.marriott.mrt.v10.features.booking.sub_features.room_list.onepage.view

import android.content.res.Configuration.UI_MODE_NIGHT_YES
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_components.composables.Divider
import com.marriott.mrt.bonvoy_components.composables.SecondaryButton
import com.marriott.mrt.bonvoy_components.composables.Text
import com.marriott.mrt.bonvoy_components.composables.TextButton
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.LocalBrandColorOverrides
import com.marriott.mrt.bonvoy_components.theme.brand.BrandColorOverrides
import com.marriott.mrt.v10.features.booking.sub_features.custom_brands.utils.CustomBrandHeaderInfo
import com.marriott.mrt.v10.features.booking.sub_features.room_list.onepage.view_model.RoomListIntent
import com.marriott.mrt.v10.features.booking.sub_features.room_list.onepage.view_model.RoomListState

private const val ROOM_LIST_BRAND_HEADER_CUSTOM_BRAND_MAX_LINES = 3
private const val ROOM_LIST_BRAND_HEADER_CUSTOM_BRAND_FONT_SCALE = 1.5F

/**
 * from  xml file  commerce_layout_room_list_brand_header
 */
@Composable
fun RoomListBrandHeader(
    modifier: Modifier = Modifier,
    state: RoomListState = RoomListState(),
    processIntent: (RoomListIntent) -> Unit,
) {
    val defaultColor = BonvoyTheme.colors.defaultTextInverse
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = BonvoyTheme.generalDimens.space_xlarge)
            .clickable(role = Role.Button) {
                processIntent(RoomListIntent.OnHotelClicked)
            }
            .semantics { contentDescription = state.hotelNameContentDescription ?: "" },
        verticalArrangement = Arrangement.Top,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        state.hotelName?.let { hotelName ->
            Text(
                text = hotelName,
                type = Text.Type.SUB_TITLE,
                textSize = Text.Size.MEDIUM,
                colorType = Text.ColorType.CUSTOM(defaultColor),
                modifier = Modifier.padding(top = BonvoyTheme.generalDimens.space_medium),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
        if (state.customBrandHeaderInfo == null) {
            TextButton(
                label = stringResource(R.string.MOBILE_KEY_SHARED_KEY_HOTEL_DETAILS_LINK),
                rightIcon = R.drawable.ic_arrow_right,
                modifier = Modifier
                    .padding(top = BonvoyTheme.generalDimens.space_large)
                    .semantics {
                        role = Role.Button
                    },
                labelColor = defaultColor
            ) {
                processIntent(RoomListIntent.OnHotelClicked)
            }
        } else {
            state.customBrandHeaderInfo.customBrandDescription?.let { description ->
                Text(
                    text = description,
                    type = Text.Type.BODY,
                    textSize = Text.Size.X_SMALL,
                    colorType = Text.ColorType.CUSTOM(defaultColor),
                    maxLines = calculateMaxLines(
                        maxLines = ROOM_LIST_BRAND_HEADER_CUSTOM_BRAND_MAX_LINES,
                        fontScale = ROOM_LIST_BRAND_HEADER_CUSTOM_BRAND_FONT_SCALE,
                        scaledMaxLines = 2
                    ),
                    modifier = Modifier.padding(top = BonvoyTheme.generalDimens.space_medium)
                )
            }
            state.customBrandHeaderInfo.customBrandButtonText?.let { label ->
                SecondaryButtonWithDefaultColor(
                    label = label,
                    processIntent = processIntent,
                )
            }
        }
    }
}

@Composable
fun SecondaryButtonWithDefaultColor(
    label: String,
    processIntent: (RoomListIntent) -> Unit,
) {
    val colorOverrides = BrandColorOverrides(
        text = BonvoyTheme.colors.defaultTextInverse
    )
    CompositionLocalProvider(
        LocalBrandColorOverrides provides colorOverrides
    ) {
        SecondaryButton(
            label = label,
            type = SecondaryButton.Type.SMALL,
            modifier = Modifier
                .padding(top = BonvoyTheme.generalDimens.space_large)
                .semantics {
                    role = Role.Button
                },
        ) {
            processIntent(RoomListIntent.OnCustomBrandsHeaderButtonClicked)
        }
    }
}

/**
 * see TextView.setMaxLinesByScale
 */
@Composable
fun calculateMaxLines(
    maxLines: Int,
    fontScale: Float,
    scaledMaxLines: Int
): Int {
    val scale = LocalDensity.current.fontScale
    return when {
        maxLines <= 0 -> 1
        scale >= fontScale && maxLines > 1 -> scaledMaxLines
        else -> maxLines
    }
}

@Preview(name = "Dark Mode", showBackground = true, uiMode = UI_MODE_NIGHT_YES)
@Composable
private fun RoomListBrandHeaderPreview() {
    BonvoyTheme {
        Column {
            RoomListBrandHeader(
                state = RoomListState(
                    hotelName = "上海国际旅游度假区万怡酒店",
                ),
                processIntent = {},
            )

            Divider(height = 8.dp)
            RoomListBrandHeader(
                state = RoomListState(
                    hotelName = "上海国际旅游度假区万怡酒店",
                    customBrandHeaderInfo = CustomBrandHeaderInfo(
                        customBrandDescription = "崭新住宿方式，精彩体验尽享",
                        customBrandButtonText = "出行须知"
                    )
                ),
                processIntent = {},
            )
        }
    }
}
