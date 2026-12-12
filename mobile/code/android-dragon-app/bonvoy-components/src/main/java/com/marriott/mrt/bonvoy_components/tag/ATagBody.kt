package com.marriott.mrt.bonvoy_components.tag

import androidx.annotation.DrawableRes
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import com.marriott.mrt.bonvoy_components.R
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.LocalBonvoyColors
import com.marriott.mrt.bonvoy_components.theme.LocalBonvoyGeneralDimens
import com.marriott.mrt.bonvoy_components.theme.LocalBonvoyTextStyles
import com.marriott.mrt.bonvoy_components.theme.MrtPreview

private const val TextMaxLines = 1

/**
 * Private method [TagBody] defines the common body composable component of both [MTagOverlay] and [MTagSolid]
 *
 * The [TagBody] is intended to match the following Figma specifications
 * https://www.figma.com/design/6ZjdLDIEbfhpPpWTXi3nLS/Native-App-UI-Kit?node-id=18740-116760&m=dev
 *
 * @param modifier The [Modifier] to be applied to this composable.
 * @param value is the [String] parameter for the center text field.
 * @param boxShape This the [Shape] parameter for the [Surface]
 * @param boxColor is the [Color] parameter for the [Surface].
 * @param iconTint Tis the [Color] parameter for [leadingIcon].
 * @param textStyle is the [String] parameter for the [value].
 * @param leadingIcon The non-actionable icon on the left side of design.
 * @param isIconVisible is the boolean parameter which decides the visibility of [leadingIcon]
 * @param iconContentDescription is the string parameter for the text-description the icon.
 *
 */
@Composable
fun ATagBody(
    modifier: Modifier = Modifier,
    value: String,
    boxShape: Shape,
    boxColor: Color,
    iconTint: Color,
    textStyle: TextStyle,
    @DrawableRes leadingIcon: Int? = null,
    isIconVisible: Boolean,
    iconContentDescription: String? = null,
    horizonalPadding: Dp = LocalBonvoyGeneralDimens.current.space_medium,
    verticalPadding: Dp = LocalBonvoyGeneralDimens.current.space_medium
) {
    val dimens = LocalBonvoyGeneralDimens.current
    Surface(
        modifier = modifier
            .wrapContentSize(Alignment.Center),
        color = boxColor,
        shape = boxShape
    ) {
        Box(
            modifier = Modifier
                .wrapContentSize(Alignment.Center)
                .padding(
                    horizontal = horizonalPadding,
                    vertical = verticalPadding
                )
        ) {
            Row {
                AnimatedVisibility(
                    modifier = Modifier
                        .wrapContentSize()
                        .align(Alignment.CenterVertically),
                    visible = isIconVisible
                ) {
                    leadingIcon?.let {
                        Icon(
                            modifier = Modifier
                                .padding(end = dimens.space_small)
                                .size(width = dimens.tag_leading_icon_size, dimens.tag_leading_icon_size),
                            painter = painterResource(leadingIcon),
                            tint = iconTint,
                            contentDescription = iconContentDescription
                        )
                    }
                }
                Text(
                    text = value,
                    softWrap = true,
                    overflow = TextOverflow.Ellipsis,
                    maxLines = TextMaxLines,
                    style = textStyle
                )
            }
        }
    }
}

@MrtPreview
@Composable
private fun ATabBodyWithIconPreview() {
    BonvoyTheme {
        val dimens = LocalBonvoyGeneralDimens.current
        val colors = LocalBonvoyColors.current
        val textStyles = LocalBonvoyTextStyles.current

        ATagBody(
            modifier = Modifier,
            boxShape = RoundedCornerShape(size = dimens.border_radius_m),
            boxColor = colors.actionTertiary,
            textStyle = textStyles.textBodyXSmall,
            iconTint = colors.iconDefault,
            value = "Tag Body",
            leadingIcon = R.drawable.ic_tag,
            isIconVisible = true,
            iconContentDescription = "Tag",
        )
    }
}

@MrtPreview
@Composable
private fun ATabBodyWithoutIconPreview() {
    BonvoyTheme {
        val dimens = LocalBonvoyGeneralDimens.current
        val colors = LocalBonvoyColors.current
        val textStyles = LocalBonvoyTextStyles.current

        ATagBody(
            modifier = Modifier,
            boxShape = RoundedCornerShape(size = dimens.border_radius_m),
            boxColor = colors.actionTertiary,
            textStyle = textStyles.textBodyXSmall,
            iconTint = colors.iconDefault,
            value = "Tag Body",
            isIconVisible = false
        )
    }
}
