package com.marriott.mrt.v10.features.booking.sub_features.hotel_details.view

import android.content.Context
import androidx.annotation.StringRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupProperties
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_components.composables.Text
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.colors
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.generalDimens
import com.marriott.mrt.bonvoy_components.theme.MrtPreview
import com.marriott.mrt.bonvoy_components.theme.brand.brandColor
import com.marriott.mrt.v10.features.booking.sub_features.hotel_details.view_model.adapter_model.HotelDetailsRating
import kotlinx.coroutines.delay
import java.util.Locale
import kotlin.math.roundToInt

private const val TOOLTIP_DURATION = 3000L

@Composable
fun HotelDetailsBriefInfoView(
    rating: HotelDetailsRating?,
    modifier: Modifier = Modifier,
    brandCode: String? = null,
    @StringRes brandTier: Int? = null,
    openingDate: String? = null,
    roomRenovation: String? = null
) {
    val context = LocalContext.current
    var showTooltipPopup by remember { mutableStateOf(false) }
    var tooltipHeightPx by remember { mutableIntStateOf(0) }
    val density = LocalDensity.current
    val offset = with(density) { 4.dp.toPx().roundToInt() }

    val textColor = if (brandCode != null) colors.defaultText else colors.defaultTextInverse
    Row(modifier, verticalAlignment = Alignment.CenterVertically) {
        rating?.let {
            Row(
                modifier = Modifier
                    .clickable(showTooltipPopup.not()) { showTooltipPopup = true },
                verticalAlignment = Alignment.CenterVertically
            ) {
                Image(
                    painterResource(R.drawable.ic_grey_star_10),
                    null,
                    colorFilter = ColorFilter.tint(brandCode?.let {
                        BonvoyTheme.brandColor(it).textLink
                    } ?: colors.iconDefaultInverse),
                    modifier = Modifier
                        .padding(end = generalDimens.space_small)
                        .size(generalDimens.space_demi_large)
                        .testTag("starIcon")
                )
                Text(
                    remember(rating) { getRatingText(rating) },
                    Text.Type.LABEL,
                    Text.Size.X_SMALL,
                    colorType = Text.ColorType.CUSTOM(textColor),
                    modifier = Modifier.testTag("rating")
                )
                Icon(
                    painter = painterResource(id = R.drawable.ic_icp_tooltip_10),
                    contentDescription = stringResource(R.string.BUTTON_ADA),
                    tint = textColor,
                    modifier = Modifier
                        .padding(start = generalDimens.space_small)
                        .size(generalDimens.space_demi_large)
                        .testTag("infoIcon")
                )
            }
            if (showTooltipPopup) {
                Popup(
                    alignment = Alignment.BottomStart,
                    offset = IntOffset(0, offset + tooltipHeightPx),
                    onDismissRequest = { showTooltipPopup = false },
                    properties = PopupProperties(focusable = true)
                ) {
                    RateToolTipsMessageView(
                        modifier = Modifier.onSizeChanged {
                            tooltipHeightPx = it.height
                        },
                        message = stringResource(
                            R.string.HOTEL_DETAIL_RATING_TOOLTIPS_MESSAGE
                        )
                    )
                }

                LaunchedEffect(showTooltipPopup) {
                    delay(TOOLTIP_DURATION)
                    showTooltipPopup = false
                }
            }
        }

        brandTier?.let {
            rating?.let {
                ThreeDotImage()
            }
            Text(
                text = it,
                type = Text.Type.LABEL,
                textSize = Text.Size.X_SMALL,
                colorType = Text.ColorType.CUSTOM(textColor),
                overflow = TextOverflow.Ellipsis,
                maxLines = 1,
            )
        }
        val renovationYear = roomRenovation?.extractFirstYear()
        if (renovationYear != null || openingDate != null) {
            if (brandTier != null || rating != null) {
                ThreeDotImage()
            }
            val label = if (renovationYear != null) {
                getRenovationLabel(renovationYear, context)
            } else {
                getOpeningDate(openingDate, context)
            }
            Text(
                text = label,
                type = Text.Type.LABEL,
                textSize = Text.Size.X_SMALL,
                colorType = Text.ColorType.CUSTOM(textColor),
                overflow = TextOverflow.Ellipsis,
                maxLines = 1,
                modifier = Modifier.testTag("hotelDate"),
            )
        }
    }
}

@Composable
private fun ThreeDotImage() {
    Image(
        painter = painterResource(R.drawable.ic_three_dot_vertical_10),
        contentDescription = null,
        modifier = Modifier.padding(horizontal = generalDimens.space_medium)
    )
}

@Composable
private fun RateToolTipsMessageView(
    message: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .size(311.dp, 60.dp)
    ) {
        Icon(
            painterResource(R.drawable.ic_down_triangle),
            contentDescription = null,
            modifier = Modifier
                .padding(start = generalDimens.space_demi_large)
                .rotate(180f),
            tint = colors.messageBackground
        )
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(generalDimens.border_radius_m))
                .background(colors.messageBackground)
                .padding(
                    vertical = generalDimens.space_medium,
                    horizontal = generalDimens.space_demi_large
                )
        ) {
            Text(
                text = message,
                type = Text.Type.BODY,
                textSize = Text.Size.X_SMALL,
                colorType = Text.ColorType.INVERSE,
                textAlign = TextAlign.Center
            )
        }
    }
}

private fun String.extractFirstYear(): String? {
    val regex = Regex("""(?<!\d)(19|20|21)\d{2}(?!\d)""")
    return regex.find(this)?.value
}

private fun getOpeningDate(openingDate: String?, context: Context): String {
    return openingDate?.let {
        context.getString(R.string.HOTEL_OPENING_DATE, openingDate)
    } ?: ""
}

private fun getRenovationLabel(renovationYear: String, context: Context): String {
    return context.getString(R.string.HOTEL_ROOM_RENOVATION_YEAR, renovationYear)
}

private fun getRatingText(rating: HotelDetailsRating): String {
    return String.format(Locale.getDefault(), "%.1f", rating.rating)
}

@MrtPreview
@Composable
private fun HotelDetailsBriefInfoViewPreview_branded() {
    BonvoyTheme {
        HotelDetailsBriefInfoView(
            rating = HotelDetailsRating(4.5f),
            brandCode = "OX",
            brandTier = R.string.BRANDS_LUXURY_LABEL,
            openingDate = "2025-07-02"
        )
    }
}

@MrtPreview
@Composable
private fun HotelDetailsBriefInfoViewPreview() {
    BonvoyTheme {
        HotelDetailsBriefInfoView(
            rating = HotelDetailsRating(4.5f),
            brandTier = R.string.BRANDS_LUXURY_LABEL,
            openingDate = "2025-07-02"
        )
    }
}

@MrtPreview
@Composable
private fun RateToolTipsMessageViewPreview() {
    BonvoyTheme {
        RateToolTipsMessageView(
            message = stringResource(
                R.string.HOTEL_DETAIL_RATING_TOOLTIPS_MESSAGE
            )
        )
    }
}
