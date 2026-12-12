package com.marriott.mrt.bonvoy_components.tag

import androidx.annotation.DrawableRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextStyle
import com.marriott.mrt.bonvoy_components.R
import com.marriott.mrt.bonvoy_components.theme.BonvoyStaticTextStyles
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.textStyles
import com.marriott.mrt.bonvoy_components.theme.LocalBonvoyGeneralDimens
import com.marriott.mrt.bonvoy_components.theme.MrtPreview
import com.marriott.mrt.bonvoy_components.theme.StaticBonvoyColors
import com.marriott.mrt.bonvoy_components.theme.StaticBonvoyColors.base_20

/**
 * A customizable Overlay Tag component following Bonvoy design guidelines.
 *
 * This composable provides a styled text tag overlay with support for labels that provide information and updates,
 * It consists of (optional) leading icon and supporting text label. It uses Material 3
 * components internally and applies Bonvoy theming.
 *
 * The [MTagOverlay] is intended to match the following Figma specifications
 * https://www.figma.com/design/6ZjdLDIEbfhpPpWTXi3nLS/Native-App-UI-Kit?node-id=18740-116760&m=dev
 *
 * @param modifier The [Modifier] to be applied to this composable.
 * @param value is the string parameter for the center text field.
 * @param leadingIcon The non-actionable icon drawable resource ID on the left side of design.
 * @param iconContentDescription is the string parameter for the text-description the icon.
 * @param isFullCornerRadius is the boolean parameter which provides if a the overlay displays itself in fill-rounded or
 * partially rounded ( right-side only) at its edges
 * @param isIconVisible is the boolean parameter which decides the visibility of [leadingIcon].
 *
 */

@Composable
fun MTagOverlay(
    modifier: Modifier = Modifier,
    value: String,
    @DrawableRes leadingIcon: Int? = null,
    iconContentDescription: String? = null,
    isFullCornerRadius: Boolean = false,
    isIconVisible: Boolean = true,
) {
    val dimens = LocalBonvoyGeneralDimens.current
    val shapeRightRounded = RoundedCornerShape(
        topStart = dimens.border_radius_card_sharp,
        bottomStart = dimens.border_radius_card_sharp,
        topEnd = dimens.border_radius_m,
        bottomEnd = dimens.border_radius_m
    )

    val textStyle: TextStyle = BonvoyStaticTextStyles.textButtonXSmall(color = StaticBonvoyColors.default_text_dark)

    ATagBody(
        modifier = modifier,
        boxShape = if (isFullCornerRadius) {
            RoundedCornerShape(
                size = dimens.border_radius_m
            )
        } else {
            shapeRightRounded
        },
        boxColor = StaticBonvoyColors.overlay_solid,
        textStyle = textStyle,
        iconTint = base_20,
        value = value,
        leadingIcon = leadingIcon,
        isIconVisible = isIconVisible,
        iconContentDescription = iconContentDescription,
    )
}

/**
 * PREVIEW SCREEN
 */
@Composable
internal fun PreviewTagOverlay() {
    val dimens = LocalBonvoyGeneralDimens.current

    Column(
        modifier = Modifier
            .padding(dimens.space_large)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(dimens.space_large)
    ) {
        Text("Overlay Size x4", style = textStyles.textBodyXSmall)

        PreviewTagSolidOverlayWithIconFullRadius()
        PreviewTagSolidOverlayWithoutIconFullRadius()

        PreviewTagSolidOverlayWithIcon()
        PreviewTagSolidOverlayWithoutIcon()
    }
}

@MrtPreview
@Composable
private fun PreviewTagSolidOverlayWithIconFullRadius() {
    BonvoyTheme {
        MTagOverlay(
            modifier = Modifier,
            isFullCornerRadius = true,
            isIconVisible = true,
            value = "Overlay Tag",
            leadingIcon = R.drawable.ic_info
        )
    }
}

@MrtPreview
@Composable
private fun PreviewTagSolidOverlayWithoutIconFullRadius() {
    BonvoyTheme {
        MTagOverlay(
            modifier = Modifier,
            isFullCornerRadius = true,
            isIconVisible = false,
            value = "Overlay Tag",
        )
    }
}

@MrtPreview
@Composable
private fun PreviewTagSolidOverlayWithIcon() {
    BonvoyTheme {
        MTagOverlay(
            modifier = Modifier,
            isFullCornerRadius = false,
            isIconVisible = true,
            value = "Overlay Tag",
            leadingIcon = R.drawable.ic_location
        )
    }
}

@MrtPreview
@Composable
private fun PreviewTagSolidOverlayWithoutIcon() {
    BonvoyTheme {
        MTagOverlay(
            modifier = Modifier,
            isFullCornerRadius = false,
            isIconVisible = false,
            value = "Overlay Tag"
        )
    }
}
