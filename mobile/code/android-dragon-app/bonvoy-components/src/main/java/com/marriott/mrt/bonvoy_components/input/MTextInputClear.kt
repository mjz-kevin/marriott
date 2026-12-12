package com.marriott.mrt.bonvoy_components.input

import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import com.marriott.mrt.bonvoy_components.theme.BonvoyColors
import com.marriott.mrt.bonvoy_components.theme.LocalBonvoyColors

/**
 * A specialized [MTextInput] composable that includes a trailing icon to clear the input field's content.
 *
 * The clear icon appears only when the field contains text and is enabled. It delegates most
 * of its functionality to the base [MTextInput] composable. It also includes interaction-based
 * tinting for the clear icon.
 *
 * The [MTextInputClear] us intended to match the following Figma specification m-input
 * https://www.figma.com/design/6ZjdLDIEbfhpPpWTXi3nLS/Native-App-UI-Kit?node-id=131-12850&p=f&m=dev
 *
 * @param value The input text to be shown in the text field.
 * @param onValueChange The callback that is triggered when the input service updates the text,
 * or when the clear button is pressed.
 * @param label The label to be displayed inside or above the text field.
 * @param modifier The [Modifier] to be applied to this text field.
 * @param enabled Controls the enabled state of the text field. When `false`, the text field
 * cannot be modified, and the clear icon will not be shown.
 * @param isError Indicates if the text field's current value is in an error state.
 * @param supportingText Optional text displayed below the text field.
 * @param clearContentDescription Content description for the clear icon button. Defaults to a
 * string resource.
 */
@Composable
fun MTextInputClear(
        value: String,
        onValueChange: (String) -> Unit,
        label: String,
        modifier: Modifier = Modifier,
        enabled: Boolean = true,
        isError: Boolean = false,
        supportingText: String? = null,
        clearContentDescription: String? = null
) {
    val colors = LocalBonvoyColors.current
    val iconInteractionSource = remember { MutableInteractionSource() }

    // Determine icon tint based on interaction state
    val iconTintColor = determineIconTintColor(
            interactionSource = iconInteractionSource,
            colors = colors,
            enabled = enabled
    )

    // Show the trailing clear icon ONLY if there's text and the field is enabled
    val showClearIcon = value.isNotEmpty() && enabled

    val trailingIconView: @Composable (() -> Unit)? = if (showClearIcon) {
        {
            IconButton(
                    onClick = { onValueChange("") }, // Directly call onValueChange to clear
                    interactionSource = iconInteractionSource,
                    enabled = enabled // Ensure IconButton is disabled when TextField is
            ) {
                Icon(
                        imageVector = Icons.Filled.Cancel,
                        contentDescription = clearContentDescription,
                        tint = iconTintColor
                )
            }
        }
    } else {
        null // If not shown, rely on base TextField's default error icon if applicable
    }

    MTextInput(
            value = value,
            onValueChange = onValueChange,
            label = label,
            modifier = modifier,
            trailingIcon = trailingIconView,
            enabled = enabled,
            isError = isError,
            supportingText = supportingText,
            interactionSource = remember { MutableInteractionSource() } // Base TextField interaction
    )
}

/**
 * Determines the tint color for the clear icon based on its interaction state.
 *
 * @param interactionSource The [MutableInteractionSource] of the icon button.
 * @param colors The [BonvoyColors] theme object.
 * @param enabled Whether the corresponding text field (and thus the icon button) is enabled.
 * @return The calculated [Color] for the icon tint.
 */
@Composable
private fun determineIconTintColor(
        interactionSource: MutableInteractionSource,
        colors: BonvoyColors,
        enabled: Boolean
): Color {
    val isPressed by interactionSource.collectIsPressedAsState()
    val isHovered by interactionSource.collectIsHoveredAsState()
    val isFocused by interactionSource.collectIsFocusedAsState()

    return when {
        !enabled -> colors.iconDisabled
        isPressed -> colors.iconAlt.copy(alpha = 0.6f)
        isHovered -> colors.iconAlt.copy(alpha = 0.8f)
        isFocused -> colors.iconAlt.copy(alpha = 0.7f)
        else -> colors.iconAlt
    }
}
