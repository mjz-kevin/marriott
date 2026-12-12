package com.marriott.mrt.bonvoy_components.composables

import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.marriott.mrt.bonvoy_components.R
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.colors
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.generalDimens

@Composable
fun Stepper(
        itemCount: Int,
        modifier: Modifier = Modifier,
        type: StepperType = StepperType.FLEXIBLE,
        size: StepperSize = StepperSize.LARGE,
        minusEnabled: Boolean = false,
        plusEnabled: Boolean = true,
        onMinusClick: () -> Unit,
        onPlusClick: () -> Unit
) {
    var finalModifier = modifier
    var horizontalArrangement = Arrangement.spacedBy(generalDimens.space_large)
    var iconCircleSize = generalDimens.space_xlarge
    var iconSize = 20.dp
    var textSize = Text.Size.X_LARGE

    if (type == StepperType.FIXED) {
        finalModifier = Modifier.width(118.dp)
        horizontalArrangement = Arrangement.SpaceBetween
    }

    if (size == StepperSize.SMALL) {
        iconCircleSize = generalDimens.space_demi_xlarge
        iconSize = 15.dp
        textSize = Text.Size.MEDIUM
    }

    Row(
            modifier = finalModifier,
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = horizontalArrangement
    ) {
        Box(
                Modifier
                        .size(iconCircleSize)
                        .border(width = 1.dp, color = if (minusEnabled) colors.actionBorder else colors.actionBorderDisabled, RoundedCornerShape(100))
                        .clickable(enabled = minusEnabled) {
                            onMinusClick()
                        }) {

            Icon(
                    painter = painterResource(id = R.drawable.ic_minus),
                    contentDescription = null,
                    tint = if (minusEnabled) colors.iconDefault else colors.iconDisabled,
                    modifier = Modifier
                            .size(iconSize)
                            .align(Alignment.Center)
            )
        }
        Text(
                text = itemCount.toString(), type = Text.Type.SUB_TITLE,
                textSize = Text.Size.X_LARGE, textAlign = TextAlign.Center
        )
        Box(
                Modifier
                        .size(iconCircleSize)
                        .border(width = 1.dp, color = if (plusEnabled) colors.actionBorder else colors.actionBorderDisabled, RoundedCornerShape(100))
                        .clickable(enabled = plusEnabled) {
                            onPlusClick()
                        }) {
            Icon(
                    painter = painterResource(id = R.drawable.ic_plus),
                    contentDescription = null,
                    tint = if (plusEnabled) colors.iconDefault else colors.iconDisabled,
                    modifier = Modifier.size(iconSize).align(Alignment.Center)
            )
        }

    }
}

@Preview
@Composable
fun StepperPreview() {
    BonvoyTheme {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(text = "Flexible Large",
                 type = Text.Type.LABEL,
                 textSize = Text.Size.X_SMALL)
            Stepper(
                    itemCount = 0, modifier = Modifier.width(108.dp), type = StepperType.FLEXIBLE,
                    minusEnabled = false, plusEnabled = true, onMinusClick = {}, onPlusClick = {})
            Stepper(
                    itemCount = 4, modifier = Modifier.width(108.dp), type = StepperType.FLEXIBLE,
                    minusEnabled = true, plusEnabled = true, onMinusClick = {}, onPlusClick = {})
            Stepper(
                    itemCount = 6, modifier = Modifier.width(108.dp), type = StepperType.FLEXIBLE,
                    minusEnabled = true, plusEnabled = false, onMinusClick = {}, onPlusClick = {})

            Text(text = "Flexible Small",
                 type = Text.Type.LABEL,
                 textSize = Text.Size.X_SMALL)
            Stepper(
                    itemCount = 0, modifier = Modifier.width(108.dp), type = StepperType.FLEXIBLE,
                    size = StepperSize.SMALL,
                    minusEnabled = false, plusEnabled = true, onMinusClick = {}, onPlusClick = {})
            Stepper(
                    itemCount = 4, modifier = Modifier.width(108.dp), type = StepperType.FLEXIBLE,
                    size = StepperSize.SMALL,
                    minusEnabled = true, plusEnabled = true, onMinusClick = {}, onPlusClick = {})
            Stepper(
                    itemCount = 6, modifier = Modifier.width(108.dp), type = StepperType.FLEXIBLE,
                    size = StepperSize.SMALL,
                    minusEnabled = true, plusEnabled = false, onMinusClick = {}, onPlusClick = {})

            Text(text = "Fixed Large",
                 type = Text.Type.LABEL,
                 textSize = Text.Size.X_SMALL)
            Stepper(
                    itemCount = 0, modifier = Modifier.width(108.dp), type = StepperType.FIXED,
                    minusEnabled = false, plusEnabled = true, onMinusClick = {}, onPlusClick = {})
            Stepper(
                    itemCount = 4, modifier = Modifier.width(108.dp), type = StepperType.FIXED,
                    minusEnabled = true, plusEnabled = true, onMinusClick = {}, onPlusClick = {})
            Stepper(
                    itemCount = 6, modifier = Modifier.width(108.dp), type = StepperType.FIXED,
                    minusEnabled = true, plusEnabled = false, onMinusClick = {}, onPlusClick = {})

            Text(text = "Fixed Small",
                 type = Text.Type.LABEL,
                 textSize = Text.Size.X_SMALL)
            Stepper(
                    itemCount = 0, modifier = Modifier.width(108.dp), type = StepperType.FIXED,
                    size = StepperSize.SMALL,
                    minusEnabled = false, plusEnabled = true, onMinusClick = {}, onPlusClick = {})
            Stepper(
                    itemCount = 4, modifier = Modifier.width(108.dp), type = StepperType.FIXED,
                    size = StepperSize.SMALL,
                    minusEnabled = true, plusEnabled = true, onMinusClick = {}, onPlusClick = {})
            Stepper(
                    itemCount = 6, modifier = Modifier.width(108.dp), type = StepperType.FIXED,
                    size = StepperSize.SMALL,
                    minusEnabled = true, plusEnabled = false, onMinusClick = {}, onPlusClick = {})
        }
    }
}

enum class StepperType {
    FIXED, FLEXIBLE
}

enum class StepperSize {
    SMALL, LARGE
}