package com.marriott.mrt.bonvoy_components.composables

import android.content.res.Configuration
import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.marriott.mrt.bonvoy_components.R
import com.marriott.mrt.bonvoy_components.extension.applyIf
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.StaticBonvoyColors

@Composable
fun ExpandableText(
        bodyText: String,
        modifier: Modifier = Modifier,
        bodyStyle: TextStyle = BonvoyTheme.textStyles.textBodyMedium,
        collapsedLineCount: Int = 3,
        actionTextCollapsed: String = stringResource(R.string.SHOW_MORE),
        actionTextExpanded: String = stringResource(R.string.SHOW_LESS),
        actionTextStyle: TextStyle = BonvoyTheme.textStyles.textBodyMedium,
        actionColor: Color? = null,
        @DrawableRes actionIcon: Int? = null,
        underline: Boolean = false,
        boldUnderline: Boolean = false,
) {
    var collapsed by remember {
        mutableStateOf(true)
    }
    var longText by remember { mutableStateOf(false) }

    Column(modifier) {
        androidx.compose.material3.Text(
                text = bodyText,
                style = bodyStyle,
                maxLines = if (collapsed) collapsedLineCount else Int.MAX_VALUE,
                overflow = TextOverflow.Ellipsis,
                onTextLayout = {
                    if (it.didOverflowHeight) {
                        longText = true
                    }
                },
                modifier = Modifier.testTag("expandableText")
        )
        if (longText) {
            Row(
                    Modifier
                            .padding(top = 8.dp)
                            .clickable(
                                    remember { MutableInteractionSource() },
                                    indication = ripple()
                            ) {
                                collapsed = !collapsed
                            },
                    verticalAlignment = Alignment.CenterVertically
            ) {
                val underlineColor = StaticBonvoyColors.icon_default_light
                androidx.compose.material3.Text(
                        if (collapsed) {
                            actionTextCollapsed
                        } else {
                            actionTextExpanded
                        },
                        style = actionTextStyle.let { textStyle ->
                            actionColor?.let { color ->
                                textStyle.copy(color = color)
                            } ?: textStyle
                        },
                        textDecoration = if (underline && !boldUnderline) TextDecoration.Underline else null,
                        modifier = Modifier.applyIf(boldUnderline) {
                            drawBehind {
                                val strokeWidthPx = 2.dp.toPx()
                                val verticalOffset = size.height - 1.sp.toPx()
                                drawLine(
                                        color = actionColor ?: underlineColor,
                                        strokeWidth = strokeWidthPx,
                                        start = Offset(0f, verticalOffset),
                                        end = Offset(size.width, verticalOffset)
                                )
                            }.testTag("expandCollapseText")
                        }
                )
                actionIcon?.let {
                    Icon(
                            painterResource(it),
                            null,
                            Modifier.graphicsLayer {
                                rotationZ = if (collapsed) 0f else 180f
                            }.testTag("expandCollapseTextIcon"),
                            tint = actionColor ?: actionTextStyle.color
                    )
                }
            }
        }
    }
}


@Preview(uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
internal fun ExpandableTextPreviewDark() {
    ExpandableTextPreviewLight()
}

@Preview
@Composable
internal fun ExpandableTextPreviewLight() {
    BonvoyTheme {
        Column(
                modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp)
                        .background(color = colors.contentBackground)
                        .verticalScroll(rememberScrollState())
        ) {
            ExpandableTextPreview()
        }
    }
}

@Composable
internal fun ExpandableTextPreview() {
    Column(
            verticalArrangement = Arrangement.spacedBy(4.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.fillMaxWidth()
    ) {
        ExpandableText(
                "Something that is amazingly long so that it would wrap to multiple lines. Then the user can click on the See More button and view all the text. This then reveals a hide button so they can collapse it back down.",
                actionIcon = R.drawable.ic_dropdown_down
        )
        ExpandableText(
                "Something that is amazingly long so that it would wrap to multiple lines. Then the user can click on the See More button and view all the text. This then reveals a hide button so they can collapse it back down.",
                actionIcon = R.drawable.ic_dropdown_down,
                actionColor = BonvoyTheme.colors.errorText,
                underline = true
        )
        ExpandableText(
                "Something that is amazingly long so that it would wrap to multiple lines. Then the user can click on the See More button and view all the text. This then reveals a hide button so they can collapse it back down.",
                actionIcon = R.drawable.ic_dropdown_down,
                actionColor = BonvoyTheme.colors.errorText,
                boldUnderline = true
        )
    }
}