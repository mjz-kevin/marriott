package com.marriott.mrt.bonvoy_components.composables

import android.content.res.Configuration
import android.util.Log
import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.marriott.mrt.bonvoy_components.R
import com.marriott.mrt.bonvoy_components.extension.applyIf
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.colors
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.generalDimens
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.textStyles

/**
 * A Marriott-themed Chip intended for filter and sort type functionality
 * with the ability to show a counter value along with start and end
 * icons, and customizable text when chip is in an activated or selected
 * state.
 *
 * @param label the default text displayed. Also used to describe click action for accessibility
 * @param modifier optional [Modifier]
 * @param activatedText optional text to display when the chip is considered selected or active
 * @param counter optional value to display in a badge if > 0
 * @param showBorder whether the chip border is shown
 * @param startIcon optional [DrawableRes] to display on the left side of the chip. Primarily
 * intended to show a temporary state
 * @param startIconDescription optional description of the [startIcon] for accessibility
 * @param endIcon optional [DrawableRes] to display on the right side of the chip. Primarily
 * intended to show a static action available
 * @param onClick optional function triggered when user clicks on the chip
 */
@OptIn(ExperimentalComposeUiApi::class)
@Composable
fun ChipFilter(
    label: String,
    labelColor: Color = Color.Unspecified,
    modifier: Modifier = Modifier,
    activatedText: String? = null,
    counter: Int? = null,
    applied: Boolean = false,
    dropdownType: Boolean = false,
    borderColor: Color? = null,
    onClick: (() -> Unit)? = null
) {
    var chipFilterDescription by remember { mutableStateOf("") }
    val actualCounter = counter?.takeIf { it > 0 }
    val isInactive = activatedText == null && actualCounter == null && !applied

    LaunchedEffect(actualCounter, activatedText, label) {
        val descriptionList = mutableListOf<String>()
        actualCounter?.let {
            descriptionList.add(actualCounter.toString())
        }
        activatedText?.let {
            if (it != label) {
                descriptionList.add(it)
            }
        }
        descriptionList.add(label)
        chipFilterDescription = descriptionList.joinToString()
    }

    Row(
        modifier = modifier
            .semantics { testTagsAsResourceId = true }
            .height(generalDimens.space_xlarge)
            .background(
                color = if (isInactive) {
                    colors.contentBackground
                } else {
                    colors.actionTertiary
                },
                shape = RoundedCornerShape(generalDimens.border_radius_sm)
            )
            .clipToBounds()
            .border(
                BorderStroke(
                    width = generalDimens.border_width_thin,
                    color = borderColor ?: if (isInactive) {
                        colors.borderDefault
                    } else {
                        colors.actionBorder
                    }
                ),
                shape = RoundedCornerShape(generalDimens.border_radius_sm)
            )
            .applyIf(onClick != null) {
                clickable(
                    role = Role.Button,
                    interactionSource = remember { MutableInteractionSource() },
                    indication = ripple(),
                    onClickLabel = label
                ) {
                    onClick?.invoke()
                }
            }
            .padding(start = generalDimens.space_small, end = generalDimens.space_medium)
            .semantics(mergeDescendants = true) {}
            .clearAndSetSemantics {
                contentDescription = chipFilterDescription
            },
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (applied) {
            Spacer(Modifier.width(generalDimens.space_medium))
        }
        actualCounter?.let {
            Box(
                modifier = Modifier
                    .padding(end = generalDimens.space_small)
                    .size(22.dp)
                    .background(color = colors.actionBackground, shape = CircleShape)
                    .align(Alignment.CenterVertically)
            ) {
                androidx.compose.material3.Text(
                    modifier = Modifier.align(Alignment.Center),
                    text = counter.toString(),
                    style = textStyles.textLabelXSmall.copy(
                        color = colors.defaultTextReverse
                    ),
                )
            }
        }
        androidx.compose.material3.Text(
            text = activatedText ?: label, style = textStyles.textButtonSmall, color = labelColor,
            modifier = Modifier
                .applyIf(actualCounter == null && !applied) {
                    padding(
                        start = generalDimens.space_medium
                    ).testTag("chipFilterText")
                }
                .applyIf(!dropdownType) { padding(end = 2.dp) }
        )
        if (dropdownType) {
            Icon(
                modifier = Modifier.size(20.dp),
                painter = painterResource(R.drawable.ic_dropdown_down),
                contentDescription = null,
                tint = colors.iconDefault
            )
        }

    }
}

@Preview
@Composable
internal fun ChipFilterPreviewLight() {
    BonvoyTheme {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(color = colors.contentBackground)
                .verticalScroll(rememberScrollState())
        ) {
            ChipFilterPreview()
        }
    }
}

@Preview(uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
internal fun ChilFilterPreviewDark() {
    ChipFilterPreviewLight()
}

@Composable
internal fun ChipFilterPreview() {
    Column(
        verticalArrangement = Arrangement.spacedBy(10.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 20.dp)
    ) {
        Text("Bordered ChipFilters", type = Text.Type.LABEL, textSize = Text.Size.SMALL)
        ChipFilter(label = "Filter") { Log.d("ChipFilter", "ChipFilter clicked") }
        ChipFilter(label = "Filter", counter = 2)
        ChipFilter(label = "Filter", counter = 2, dropdownType = true) { Log.d("ChipFilter", "ChipFilter clicked") }
        ChipFilter(label = "Filter", dropdownType = true) { Log.d("ChipFilter", "ChipFilter clicked") }
        ChipFilter(
            label = "Filter", activatedText = "Filter",
            dropdownType = true
        ) { Log.d("ChipFilter", "ChipFilter clicked") }
        ChipFilter(
            label = "Filter", activatedText = "Filter",
            applied = true, dropdownType = true
        ) { Log.d("ChipFilter", "ChipFilter clicked") }

        ChipFilter(
            label = "优选预付",
            labelColor = colors.successText
        )
        ChipFilter(
            label = "优选预付",
            applied = true,
            labelColor = colors.successText,
            borderColor = colors.iconActionSuccess
        )
    }
}