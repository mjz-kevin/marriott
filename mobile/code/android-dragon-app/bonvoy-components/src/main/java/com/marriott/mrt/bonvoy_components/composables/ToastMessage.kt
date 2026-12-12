package com.marriott.mrt.bonvoy_components.composables

import android.content.res.Configuration
import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import com.marriott.mrt.bonvoy_components.R
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.colors
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.generalDimens
import com.marriott.mrt.bonvoy_components.theme.StaticBonvoyColors

@Composable
fun MessageToastView(
    modifier: Modifier = Modifier,
    message: String,
    isErrorState: Boolean = false,
    @DrawableRes iconResId: Int? = null,
    primaryButtonText: String? = null,
    secondaryButtonText: String? = null,
    onPrimaryButtonClick: (() -> Unit)? = null,
    onSecondaryButtonClick: (() -> Unit)? = null
) {
    val labelColor = if (isErrorState) StaticBonvoyColors.default_text_reverse_light else colors.toastButtonText
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clickable(false) {}
            .background(
                color = if (isErrorState) colors.messageBackgroundError else colors.messageBackground,
                shape = RoundedCornerShape(generalDimens.border_radius_m)
            )
            .padding(generalDimens.space_large),
        verticalArrangement = Arrangement.spacedBy(generalDimens.space_large)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(generalDimens.space_large)
        ) {
            if (iconResId != null) {
                Icon(
                    painter = painterResource(iconResId),
                    contentDescription = null,
                    modifier = Modifier.size(generalDimens.space_demi_xlarge),
                    tint = if (isErrorState) colors.iconActionInverse else colors.iconActionReverse
                )
            }
            Text(
                modifier = Modifier.weight(1f),
                text = message,
                type = Text.Type.BODY,
                textSize = Text.Size.SMALL,
                colorType = Text.ColorType.CUSTOM(
                    if (isErrorState) StaticBonvoyColors.default_text_reverse_light else colors.defaultTextReverse
                )
            )
            if (secondaryButtonText == null && primaryButtonText != null) {
                TextButton(label = primaryButtonText, labelColor = labelColor, action = onPrimaryButtonClick)
            }
        }
        if (primaryButtonText != null && secondaryButtonText != null) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(generalDimens.space_large, Alignment.End)
            ) {
                TextButton(label = primaryButtonText, labelColor = labelColor, action = onPrimaryButtonClick)
                TextButton(label = secondaryButtonText, labelColor = labelColor, action = onSecondaryButtonClick)
            }
        }
    }
}

@Preview
@Composable
private fun MessageToastViewPreviewLight() {
    MessageToastViewPreview()
}

@Preview(uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun MessageToastViewPreviewDark() {
    MessageToastViewPreviewLight()
}

@Composable
internal fun MessageToastViewPreview() {
    BonvoyTheme {
        Column(
            modifier = Modifier.background(colors.baseBackground),
            verticalArrangement = Arrangement.spacedBy(generalDimens.space_large)
        ) {
            MessageToastView(
                iconResId = R.drawable.ic_plus,
                message = "This is a toast message."
            )
            MessageToastView(
                iconResId = R.drawable.ic_plus,
                message = "This is a toast message.",
                primaryButtonText = "Dismiss",
            )
            MessageToastView(
                iconResId = R.drawable.ic_plus,
                message = "This is a toast message.",
                primaryButtonText = "Dismiss",
                secondaryButtonText = "Button 1"
            )
            MessageToastView(
                isErrorState = true,
                iconResId = R.drawable.ic_alert,
                message = "This is an error message.",
                primaryButtonText = "Dismiss"
            )
            MessageToastView(
                isErrorState = true,
                iconResId = R.drawable.ic_alert,
                message = "This is an error message.",
                primaryButtonText = "Dismiss",
                secondaryButtonText = "Button 1"
            )
        }
    }
}
