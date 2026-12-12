package com.marriott.mrt.bonvoy_components.tag

import androidx.annotation.DrawableRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.marriott.mrt.bonvoy_components.R
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.LocalBonvoyColors
import com.marriott.mrt.bonvoy_components.theme.LocalBonvoyGeneralDimens
import com.marriott.mrt.bonvoy_components.theme.LocalBonvoyTextStyles
import com.marriott.mrt.bonvoy_components.theme.MrtPreview

/**
 * A customizable Solid-Tag component following Bonvoy design guidelines. This matches the medium background
 *
 * This composable provides a styled text tag overlay with support for labels that provide information and updates,
 * It consists of (optional) leading icon and supporting text label. It uses Material 3
 * components internally and applies Bonvoy theming.
 *
 * The [MTagSolid] is intended to match the following Figma specifications
 * https://www.figma.com/design/6ZjdLDIEbfhpPpWTXi3nLS/Native-App-UI-Kit?node-id=131-12890&p=f&m=dev
 *
 * @param modifier The [Modifier] to be applied to this composable.
 * @param value is the string parameter for the center text field.
 * @param leadingIcon The non-actionable icon drawable resource ID on the left side of design.
 * @param iconContentDescription is the string parameter for the text-description the icon.
 */
@Composable
fun MTagSolid(
    modifier: Modifier = Modifier,
    value: String,
    @DrawableRes leadingIcon: Int? = null,
    iconContentDescription: String? = null
) {
    val dimens = LocalBonvoyGeneralDimens.current
    val colors = LocalBonvoyColors.current
    val textStyles = LocalBonvoyTextStyles.current

    ATagBody(
        modifier = modifier,
        boxShape = RoundedCornerShape(size = dimens.border_radius_m),
        boxColor = colors.actionTertiary,
        textStyle = textStyles.textBodyXSmall,
        iconTint = colors.iconDefault,
        value = value,
        leadingIcon = leadingIcon,
        isIconVisible = leadingIcon != null,
        iconContentDescription = iconContentDescription,
        horizonalPadding = LocalBonvoyGeneralDimens.current.space_medium,
        verticalPadding = LocalBonvoyGeneralDimens.current.space_medium
    )
}

/**
 * A customizable small version of Solid-Tag component following Bonvoy design guidelines. This matches the medium background
 *
 * This composable provides a styled text tag overlay with support for labels that provide information and updates,
 * It consists of (optional) leading icon and supporting text label. It uses Material 3
 * components internally and applies Bonvoy theming.
 *
 * The [MTagSolidSmall] is intended to match the following Figma specifications
 * https://www.figma.com/design/6ZjdLDIEbfhpPpWTXi3nLS/Native-App-UI-Kit?node-id=131-12890&p=f&m=dev
 *
 * @param modifier The [Modifier] to be applied to this composable.
 * @param value is the string parameter for the center text field.
 * @param iconContentDescription is the string parameter for the text-description the icon.
 */
@Composable
fun MTagSolidSmall(
    modifier: Modifier = Modifier,
    value: String,
    iconContentDescription: String? = null,
) {
    val dimens = LocalBonvoyGeneralDimens.current
    val colors = LocalBonvoyColors.current
    val textStyles = LocalBonvoyTextStyles.current

    ATagBody(
        modifier = modifier,
        boxShape = RoundedCornerShape(size = dimens.border_radius_xs),
        boxColor = colors.actionTertiary,
        textStyle = textStyles.textBodyXSmall,
        iconTint = colors.iconDefault,
        value = value,
        isIconVisible = false,
        iconContentDescription = iconContentDescription,
        horizonalPadding = LocalBonvoyGeneralDimens.current.space_medium,
        verticalPadding = LocalBonvoyGeneralDimens.current.space_small
    )
}

/**
 * A customizable Solid-Tag component following Bonvoy design guidelines. This matches the light background
 *
 * This composable provides a styled text tag overlay with support for labels that provide information and updates,
 * It consists of (optional) leading icon and supporting text label. It uses Material 3
 * components internally and applies Bonvoy theming.
 *
 * The [MTagSolidLight] is intended to match the following Figma specifications
 * https://www.figma.com/design/6ZjdLDIEbfhpPpWTXi3nLS/Native-App-UI-Kit?node-id=131-12890&p=f&m=dev
 *
 * @param modifier The [Modifier] to be applied to this composable.
 * @param value is the string parameter for the center text field.
 * @param leadingIcon The non-actionable icon drawable resource ID on the left side of design.
 * @param iconContentDescription is the string parameter for the text-description the icon.
 */
@Composable
fun MTagSolidLight(
    modifier: Modifier = Modifier,
    value: String,
    @DrawableRes leadingIcon: Int? = null,
    iconContentDescription: String? = null,
) {
    val dimens = LocalBonvoyGeneralDimens.current
    val colors = LocalBonvoyColors.current
    val textStyles = LocalBonvoyTextStyles.current

    ATagBody(
        modifier = modifier,
        boxShape = RoundedCornerShape(size = dimens.border_radius_m),
        boxColor = colors.baseBackground,
        textStyle = textStyles.textBodyXSmall,
        iconTint = colors.iconDefault,
        value = value,
        leadingIcon = leadingIcon,
        isIconVisible = leadingIcon != null,
        iconContentDescription = iconContentDescription,
        horizonalPadding = LocalBonvoyGeneralDimens.current.space_medium,
        verticalPadding = LocalBonvoyGeneralDimens.current.space_medium
    )
}

/**
 * A customizable Solid-Tag component following Bonvoy design guidelines. This matches the dark background
 *
 * This composable provides a styled text tag overlay with support for labels that provide information and updates,
 * It consists of (optional) leading icon and supporting text label. It uses Material 3
 * components internally and applies Bonvoy theming.
 *
 * The [MTagSolidDark] is intended to match the following Figma specifications
 * https://www.figma.com/design/6ZjdLDIEbfhpPpWTXi3nLS/Native-App-UI-Kit?node-id=131-12890&p=f&m=dev
 *
 * @param modifier The [Modifier] to be applied to this composable.
 * @param value is the string parameter for the center text field.
 * @param leadingIcon The non-actionable icon drawable resource ID on the left side of design.
 * @param iconContentDescription is the string parameter for the text-description the icon.
 */
@Composable
fun MTagSolidDark(
    modifier: Modifier = Modifier,
    value: String,
    @DrawableRes leadingIcon: Int? = null,
    iconContentDescription: String? = null,
) {
    val dimens = LocalBonvoyGeneralDimens.current
    val colors = LocalBonvoyColors.current
    val textStyles = LocalBonvoyTextStyles.current

    ATagBody(
        modifier = modifier,
        boxShape = RoundedCornerShape(size = dimens.border_radius_m),
        boxColor = colors.actionBackground,
        textStyle = textStyles.textBodyXSmallInverse,
        iconTint = colors.iconActionReverse,
        value = value,
        leadingIcon = leadingIcon,
        isIconVisible = leadingIcon != null,
        iconContentDescription = iconContentDescription,
        horizonalPadding = LocalBonvoyGeneralDimens.current.space_medium,
        verticalPadding = LocalBonvoyGeneralDimens.current.space_medium
    )
}

/**
 * A customizable small version Solid-Tag component following Bonvoy design guidelines. This matches the dark background
 *
 * This composable provides a styled text tag overlay with support for labels that provide information and updates,
 * It consists of (optional) leading icon and supporting text label. It uses Material 3
 * components internally and applies Bonvoy theming.
 *
 * The [MTagSolidDarkSmall] is intended to match the following Figma specifications
 * https://www.figma.com/design/6ZjdLDIEbfhpPpWTXi3nLS/Native-App-UI-Kit?node-id=131-12890&p=f&m=dev
 *
 * @param modifier The [Modifier] to be applied to this composable.
 * @param value is the string parameter for the center text field.
 * @param iconContentDescription is the string parameter for the text-description the icon.
 */
@Composable
fun MTagSolidDarkSmall(
    modifier: Modifier = Modifier,
    value: String,
    iconContentDescription: String? = null,
) {
    val dimens = LocalBonvoyGeneralDimens.current
    val colors = LocalBonvoyColors.current
    val textStyles = LocalBonvoyTextStyles.current

    ATagBody(
        modifier = modifier,
        boxShape = RoundedCornerShape(size = dimens.border_radius_xs),
        boxColor = colors.actionBackground,
        textStyle = textStyles.textBodyXSmallInverse,
        iconTint = colors.iconActionReverse,
        value = value,
        isIconVisible = false,
        iconContentDescription = iconContentDescription,
        horizonalPadding = LocalBonvoyGeneralDimens.current.space_medium,
        verticalPadding = LocalBonvoyGeneralDimens.current.space_small
    )
}

/**
 * PREVIEW SCREEN
 */
@MrtPreview
@Composable
private fun PreviewMTagSolid() {
    BonvoyTheme {
        MTagSolid(
            modifier = Modifier,
            value = "Solid Tag"
        )
    }
}

@MrtPreview
@Composable
private fun PreviewMTagSolidIcon() {
    BonvoyTheme {
        MTagSolid(
            modifier = Modifier,
            value = "Solid Tag",
            leadingIcon = R.drawable.ic_tag
        )
    }
}

@MrtPreview
@Composable
private fun PreviewMTagSolidSmall() {
    BonvoyTheme {
        MTagSolidSmall(
            modifier = Modifier,
            value = "Solid Tag",
        )
    }
}

@MrtPreview
@Composable
private fun PreviewMTagSolidDark() {
    BonvoyTheme {
        MTagSolidDark(
            modifier = Modifier,
            value = "Solid Tag"
        )
    }
}

@MrtPreview
@Composable
private fun PreviewMTagSolidDarkIcon() {
    BonvoyTheme {
        MTagSolidDark(
            modifier = Modifier,
            value = "Solid Tag",
            leadingIcon = R.drawable.ic_clock
        )
    }
}

@MrtPreview
@Composable
private fun PreviewMTagSolidDarkSmall() {
    BonvoyTheme {
        MTagSolidDarkSmall(
            modifier = Modifier,
            value = "Solid Tag",
        )
    }
}

@MrtPreview
@Composable
private fun PreviewMTagSolidLight() {
    BonvoyTheme {
        MTagSolidLight(
            modifier = Modifier,
            value = "Solid Tag"
        )
    }
}

@MrtPreview
@Composable
private fun PreviewMTagSolidLightIcon() {
    BonvoyTheme {
        MTagSolidLight(
            modifier = Modifier,
            value = "Solid Tag",
            leadingIcon = R.drawable.ic_tag
        )
    }
}

@Composable
internal fun PreviewTagSolid() {
    BonvoyTheme {
        val dimens = LocalBonvoyGeneralDimens.current
        val colors = LocalBonvoyColors.current

        Column(
            modifier = Modifier
                .padding(dimens.space_large)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(dimens.space_large),
        ) {
            Text(
                text = "Light Background",
                color = colors.defaultText
            )

            PreviewMTagSolidLight()
            PreviewMTagSolidLightIcon()

            Spacer(modifier = Modifier.padding(dimens.space_small))

            Text(
                text = "Medium Background",
                color = colors.defaultText
            )

            PreviewMTagSolid()
            PreviewMTagSolidIcon()
            PreviewMTagSolidSmall()

            Spacer(modifier = Modifier.padding(dimens.space_small))

            Text(
                text = "Dark Background",
                color = colors.defaultText
            )

            PreviewMTagSolidDark()
            PreviewMTagSolidDarkIcon()
            PreviewMTagSolidDarkSmall()

        }
    }
}
