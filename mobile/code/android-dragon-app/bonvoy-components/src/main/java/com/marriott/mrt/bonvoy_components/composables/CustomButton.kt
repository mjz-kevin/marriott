package com.marriott.mrt.bonvoy_components.composables

import android.content.res.Configuration
import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonColors
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.colors
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.generalDimens
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.textStyles
import com.marriott.mrt.bonvoy_components.theme.StaticBonvoyColors

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CustomPrimaryButton(
    modifier: Modifier = Modifier,
    type: PrimaryButton.Type = PrimaryButton.Type.LARGE,
    label: String? = null,
    backgroundColor: Color = colors.actionBackground,
    textColor: Color = colors.defaultTextInverse,
    contentPadding: PaddingValues = ButtonDefaults.ContentPadding,
    onClick: () -> Unit
) {
    val textStyle = when (type) {
        PrimaryButton.Type.LARGE, PrimaryButton.Type.LARGE_NO_FILL -> textStyles.textButtonLargeInverse
        else -> textStyles.textButtonSmallInverse
    }.copy(color = textColor)

    Button(
        modifier = modifier,
        contentPadding = contentPadding,
        shape = CircleShape,
        colors = ButtonColors(
            containerColor = backgroundColor,
            contentColor = backgroundColor,
            disabledContainerColor = colors.actionDisabled,
            disabledContentColor = colors.actionDisabled
        ),
        onClick = onClick
    ) {
        ButtonContent(
            leftIcon = null,
            style = textStyle,
            label = label,
        )
    }
}

@Composable
fun CustomSecondaryButton(
    modifier: Modifier = Modifier,
    label: String? = null,
    enabled: Boolean = true,
    type: SecondaryButton.Type = SecondaryButton.Type.LARGE,
    textColor: Color = colors.defaultTextInverse,
    borderColor: Color? = null,
    borderWidth: Dp = generalDimens.border_width_medium,
    contentPadding: PaddingValues = ButtonDefaults.ContentPadding,
    onClick: () -> Unit,
) {
    val borderColor = borderColor ?: if (enabled) {
        colors.actionBorder
    } else {
        colors.actionBorderDisabled
    }

    val textStyle = when (type) {
        SecondaryButton.Type.LARGE -> textStyles.textButtonLarge
        else -> textStyles.textButtonSmall
    }.copy(color = textColor)

    OutlinedButton(
        modifier = modifier,
        contentPadding = contentPadding,
        border = BorderStroke(width = borderWidth, color = borderColor),
        shape = CircleShape,
        enabled = enabled,
        onClick = onClick
    ) {
        ButtonContent(
            leftIcon = null,
            style = textStyle,
            label = label,
        )
    }
}

/**
 * Internal Fun that Draws the content that appears in the center of each Primary and Secondary button.
 *
 * @param style - Style of Button Text. Defaults to textButtonSmall
 * @param leftIcon - icon to appear on the right side of the text
 * @param label - for the text button
 */
@Composable
private fun ButtonContent(
    @DrawableRes leftIcon: Int?,
    iconSize: Dp = 16.dp,
    style: TextStyle,
    label: String?,
    iconColor: Color = style.color,
    iconContentDescription: String? = null,
    isLoading: Boolean = false,
    loadingText: String? = null
) {
    var textHeight by remember { mutableStateOf(10.dp) }
    val density = LocalDensity.current

    Row(
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (isLoading) {
            CircularProgressIndicator(
                modifier = Modifier
                    .padding(end = 10.dp)
                    .size(textHeight),
                color = colors.separatorInverse,
                strokeWidth = 2.dp
            )
            loadingText?.let {
                AutoSizeText(
                    text = it,
                    style = style,
                    maxLines = 1,
                    modifier = Modifier.onSizeChanged {
                        textHeight = with(density) { it.height.toDp() }
                    }
                )
            }

        } else {
            val padding = label?.let { 4.dp } ?: 0.dp
            leftIcon?.let {
                Icon(
                    painter = painterResource(it),
                    contentDescription = iconContentDescription,
                    modifier = Modifier
                        .padding(end = padding)
                        .size(iconSize),
                    tint = iconColor
                )
            }
            label?.let {
                AutoSizeText(
                    text = it,
                    style = style,
                    maxLines = 1,
                    modifier = Modifier.onSizeChanged {
                        textHeight = with(density) { it.height.toDp() }
                    }
                )
            }
        }
    }
}

@Preview(uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun ButtonPreviewDark() {
    ButtonPreviewLight()
}

@Preview(uiMode = Configuration.UI_MODE_NIGHT_NO)
@Composable
private fun ButtonPreviewLight() {
    BonvoyTheme {
        Column(
            Modifier
                .verticalScroll(rememberScrollState())
                .fillMaxWidth()
                .background(color = colors.contentBackground),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            CustomButtonPreview()
        }
    }
}

@Composable
internal fun CustomButtonPreview() {
    Column(
        verticalArrangement = Arrangement.spacedBy(generalDimens.space_large),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        CustomPrimaryButton(
            modifier = Modifier
                .height(52.dp)
                .fillMaxWidth(),
            label = "Custom Primary Button",
            textColor = colors.defaultTextReverse,
            type = PrimaryButton.Type.LARGE,
        ) {}
        CustomPrimaryButton(
            modifier = Modifier
                .height(52.dp)
                .fillMaxWidth(),
            label = "Custom Primary Button With Fixed Color - White",
            backgroundColor = StaticBonvoyColors.action_background_inverse,
            textColor = StaticBonvoyColors.default_text_light,
            type = PrimaryButton.Type.MEDIUM,
        ) {}
        CustomPrimaryButton(
            modifier = Modifier
                .height(32.dp)
                .fillMaxWidth(),
            label = "Custom Primary Button with Fixed Color - Black",
            backgroundColor = StaticBonvoyColors.overlay_solid,
            textColor = StaticBonvoyColors.default_text_inverse,
            type = PrimaryButton.Type.SMALL,
        ) {}
        CustomSecondaryButton(
            modifier = Modifier
                .height(52.dp)
                .fillMaxWidth(),
            label = "Custom Secondary Button with Fixed Color - Black",
            borderColor = StaticBonvoyColors.overlay_solid,
            textColor = colors.defaultText,
            type = SecondaryButton.Type.SMALL,
        ) {}
    }
}
