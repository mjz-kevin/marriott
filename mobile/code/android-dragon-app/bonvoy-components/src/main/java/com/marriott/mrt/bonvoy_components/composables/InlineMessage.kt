package com.marriott.mrt.bonvoy_components.composables

import android.content.res.Configuration
import android.util.Log
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.InlineTextContent
import androidx.compose.foundation.text.appendInlineContent
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.Placeholder
import androidx.compose.ui.text.PlaceholderVerticalAlign
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.marriott.mrt.bonvoy_components.R
import com.marriott.mrt.bonvoy_components.extension.applyIf
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme

/**
 * A message layout with a body and the following optional components:
 * - header
 * - button below the body
 * - icon to the left of the body
 * - close button to the right of the body
 *
 * @param bodyText - text that appears in the center
 * @param modifier - optional [Modifier]
 * @param bodyStyle - text style that will be applied to the [bodyText]
 * @param bodyIcon - an icon that will be displayed in line with the text at the end of the body
 * @param headerText - text that appears above the center
 * @param headerStyle - text style that will be applied to the [headerText]
 * @param icon - icon that will be displayed to the left of the body (and header)
 * @param button - button that will be displayed below the body text
 * @param contentColor - color will be applied to [bodyText], [headerText], and the border if no [borderColor] is supplied
 * @param borderColor - color will be applied to the border
 * @param onCloseClick - triggered when the close button is clicked. The close button is only visible if this parameter is not null
 * @param onClick - triggered when the user clicks anywhere inside the InlineMessage. A ripple effect is added if this parameter is not null
 */
@Composable
fun InlineMessage(
        bodyText: String,
        modifier: Modifier = Modifier,
        bodyStyle: TextStyle = BonvoyTheme.textStyles.textBodyXSmallAlt,
        bodyIcon: @Composable (() -> Unit)? = null,
        headerText: String? = null,
        headerStyle: TextStyle = BonvoyTheme.textStyles.textSubTitleSmall,
        icon: @Composable (() -> Unit)? = null,
        button: @Composable (() -> Unit)? = null,
        contentColor: Color? = null,
        borderColor: Color? = null,
        onCloseClick: (() -> Unit)? = null,
        onClick: (() -> Unit)? = null
) {
    val inlineContentMap = remember(bodyStyle, bodyIcon) {
        if (bodyIcon != null) {
            mapOf(
                    "imageId" to InlineTextContent(
                            Placeholder(
                                    bodyStyle.fontSize, bodyStyle.fontSize,
                                    PlaceholderVerticalAlign.TextCenter
                            )
                    ) {
                        bodyIcon()
                    }
            )
        } else mapOf()
    }

    val finalBodyText = remember(bodyText, bodyIcon) {
        buildAnnotatedString {
            append(bodyText)
            if (bodyIcon != null) {
                append(" ")
                appendInlineContent("imageId")
            }
        }
    }

    Row(
            modifier
                    .fillMaxWidth()
                    .border(
                            1.dp,
                            borderColor ?: contentColor ?: BonvoyTheme.colors.borderDefault,
                            RoundedCornerShape(BonvoyTheme.generalDimens.border_radius_card_default)
                    )
                    .clickable(
                            remember { MutableInteractionSource() },
                            enabled = onClick != null,
                            indication = ripple()
                    ) { onClick?.invoke() }
                    .padding(16.dp),
    ) {
        icon?.invoke()
        Column(
                Modifier
                        .weight(1f)
                        .applyIf(icon != null) { padding(start = 16.dp) },
                horizontalAlignment = Alignment.Start,
                verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            headerText?.let {
                androidx.compose.material3.Text(
                        text = it,
                        style = headerStyle.applyColorToStyle(contentColor)
                )
            }
            androidx.compose.material3.Text(
                    text = finalBodyText,
                    style = bodyStyle.applyColorToStyle(contentColor),
                    inlineContent = inlineContentMap,
                    modifier = Modifier.testTag("errorMessage")
            )
            button?.invoke()
        }
        onCloseClick?.let {
            Icon(
                    painterResource(R.drawable.ic_clear),
                    contentDescription = null,
                    modifier = Modifier
                            .clickable { onCloseClick() }
                            .padding(16.dp)
                            .size(16.dp),
                    tint = BonvoyTheme.colors.iconDefault
            )
        }
    }
}

private fun TextStyle.applyColorToStyle(color: Color?): TextStyle {
    return color?.let {
        this.copy(it)
    } ?: this
}

@Preview
@Composable
internal fun InlineMessagePreviewLight() {
    BonvoyTheme {
        Column(
                modifier = Modifier
                        .fillMaxWidth()
                        .background(color = colors.contentBackground)
                        .verticalScroll(rememberScrollState())
        ) {
            InlineMessagePreview()
        }
    }
}

@Preview(uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
internal fun InlineMessagePreviewDark() {
    InlineMessagePreviewLight()
}

@Composable
internal fun InlineMessagePreview() {

    Column(
            verticalArrangement = Arrangement.spacedBy(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp)
    ) {
        InlineMessage(
                "Inline Message error body text",
                contentColor = BonvoyTheme.colors.errorText,
                icon = { AlertIcon(BonvoyTheme.colors.errorText) }
        )
        InlineMessage(
                "Inline Message warning body text",
                contentColor = BonvoyTheme.colors.attentionText,
                icon = { AlertIcon(BonvoyTheme.colors.attentionText) }
        )
        InlineMessage(
                "Inline Message notification body text",
                icon = { AlertIcon() }
        )
        InlineMessage(
                "Clickable Inline Message asdf asdf asdf Notification with Body Icon",
                icon = { AlertIcon() },
                bodyIcon = {
                    Image(painterResource(id = R.drawable.ic_cancel), null)
                }
        )
        InlineMessage(
                "Banner body text for the inline message view",
                headerText = "Banner Header",
                icon = { AlertIcon() },
        )
        InlineMessage(
                "Banner with button body text for the inline message view",
                headerText = "Banner Button Header",
                icon = { AlertIcon() },
                button = {
                    Row() {
                        TextButton(
                                "Button", rightIcon = R.drawable.ic_visibility_on,
                                padding = PaddingValues(
                                        start = 0.dp, end = 4.dp, top = 4.dp, bottom = 4.dp
                                )
                        ) {
                            Log.d("InlineMessage", "Text Button clicked")
                        }
                    }
                },
                onCloseClick = {
                    Log.d("InlineMessage", "Inline Message closed")
                },
                onClick = {
                    Log.d("InlineMessage", "Inline Message clicked")
                }
        )
    }
}

@Composable
private fun AlertIcon(
        color: Color = BonvoyTheme.colors.borderDefault
) {
    Image(
            painterResource(
                    id = R.drawable.ic_alert
            ),
            null,
            modifier = Modifier.size(16.dp),
            colorFilter = ColorFilter.tint(color)
    )
}