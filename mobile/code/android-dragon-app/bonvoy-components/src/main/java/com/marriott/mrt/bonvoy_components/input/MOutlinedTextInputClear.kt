package com.marriott.mrt.bonvoy_components.input

import androidx.annotation.DrawableRes
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.input.VisualTransformation
import com.marriott.mrt.bonvoy_components.R
import com.marriott.mrt.bonvoy_components.extension.clickableIfNotNull
import com.marriott.mrt.bonvoy_components.theme.BonvoyColors
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.LocalBonvoyColors
import com.marriott.mrt.bonvoy_components.theme.LocalBonvoyGeneralDimens
import com.marriott.mrt.bonvoy_components.theme.MrtPreview
import com.marriott.mrt.bonvoy_components.theme.StaticButtonDimens

/**
 * A specialized [MOutlinedTextInput] composable that includes a trailing icon to clear the input field's content.
 * This overload accepts an [String] for the label with no support to style text.
 *
 * The clear icon appears only when the field contains text and is enabled. It delegates most
 * of its functionality to the base [MOutlinedTextInput] composable. It also includes interaction-based
 * tinting for the clear icon.
 *
 * The [MOutlinedTextInputClear] us intended to match the following Figma specification m-input
 * https://www.figma.com/design/6ZjdLDIEbfhpPpWTXi3nLS/Native-App-UI-Kit?node-id=38015-4720&m=dev
 *
 * @param modifier The [Modifier] to be applied to this text field.
 * @param value The input text to be shown in the text field.
 * @param onValueChange The callback that is triggered when the input service updates the text,
 * or when the clear button is pressed.
 * @param label The label to be displayed inside or above the text field.
 * @param enabled Controls the enabled state of the text field. When `false`, the text field
 * cannot be modified, and the clear icon will not be shown.
 * @param isError Indicates if the text field's current value is in an error state.
 * @param visualTransformation Transforms the visual representation of the input value. Useful
 * for password fields.
 * @param keyboardOptions Software keyboard options that contain configuration such as
 * [KeyboardType][androidx.compose.ui.text.input.KeyboardType] and
 * [ImeAction][androidx.compose.ui.text.input.ImeAction].
 * @param keyboardActions When the input service emits an IME action, the corresponding callback
 * is called.
 * @param supportingText Optional text displayed below the text field.
 * @param interactionSource The [MutableInteractionSource] representing the stream of
 * interactions for this text field. You can create and pass your own `remember`ed instance
 * @param clearContentDescription Content description for the clear icon button. Defaults to a
 * @param leadingIcon Optional composable lambda for an icon displayed at the beginning of the
 *  text field container.
 */
@Composable
fun MOutlinedTextInputClear(
    modifier: Modifier = Modifier,
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    leadingIcon: @Composable (() -> Unit)? = null,
    enabled: Boolean = true,
    isError: Boolean = false,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
    supportingText: String? = null,
    interactionSource: MutableInteractionSource = remember { MutableInteractionSource() },
    clearContentDescription: String? = null,
) {
    MOutlinedTextInputClear(
        modifier = modifier,
        value = value,
        onValueChange = onValueChange,
        label = AnnotatedString(label),
        leadingIcon = leadingIcon,
        clearContentDescription = clearContentDescription,
        enabled = enabled,
        isError = isError,
        supportingText = supportingText,
        interactionSource = interactionSource,
        visualTransformation = visualTransformation,
        keyboardActions = keyboardActions,
        keyboardOptions = keyboardOptions
    )
}

/**
 * A specialized [MOutlinedTextInput] composable that includes a trailing icon to clear the input field's content.
 * This overload accepts an [AnnotatedString] for the label to support styled text.
 *
 * @param modifier The [Modifier] to be applied to this text field.
 * @param value The input text to be shown in the text field.
 * @param onValueChange The callback that is triggered when the input service updates the text,
 * or when the clear button is pressed.
 * @param label The styled label to be displayed inside or above the text field.
 * @param leadingIcon Optional composable lambda for an icon displayed at the beginning of the
 *  text field container.
 * @param enabled Controls the enabled state of the text field. When `false`, the text field
 * cannot be modified, and the clear icon will not be shown.
 * @param isError Indicates if the text field's current value is in an error state.
 * @param visualTransformation Transforms the visual representation of the input value. Useful
 * for password fields.
 * @param keyboardOptions Software keyboard options that contain configuration such as
 * [KeyboardType][androidx.compose.ui.text.input.KeyboardType] and
 * [ImeAction][androidx.compose.ui.text.input.ImeAction].
 * @param keyboardActions When the input service emits an IME action, the corresponding callback
 * is called.
 * @param supportingText Optional text displayed below the text field.
 * @param interactionSource The [MutableInteractionSource] representing the stream of
 * interactions for this text field. You can create and pass your own `remember`ed instance
 * @param clearContentDescription Content description for the clear icon button.
 */
@Composable
fun MOutlinedTextInputClear(
    modifier: Modifier = Modifier,
    value: String,
    onValueChange: (String) -> Unit,
    label: AnnotatedString,
    leadingIcon: @Composable (() -> Unit)? = null,
    enabled: Boolean = true,
    isError: Boolean = false,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
    supportingText: String? = null,
    interactionSource: MutableInteractionSource = remember { MutableInteractionSource() },
    clearContentDescription: String? = null,
) {
    val colors = LocalBonvoyColors.current
    val dimens = LocalBonvoyGeneralDimens.current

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
            Box(
                modifier = Modifier
                    .padding(dimens.space_large)
                    .clickableIfNotNull { onValueChange("") }
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_cancel),
                    contentDescription = clearContentDescription,
                    tint = iconTintColor,
                    modifier = Modifier.size(StaticButtonDimens.size_button_small_icon)
                )
            }
        }
    } else {
        null // If not shown, rely on base TextField's default error icon if applicable
    }

    MOutlinedTextInput(
        modifier = modifier,
        value = value,
        onValueChange = onValueChange,
        label = label,
        leadingIcon = leadingIcon,
        trailingIcon = trailingIconView,
        enabled = enabled,
        isError = isError,
        supportingText = supportingText,
        interactionSource = interactionSource,
        visualTransformation = visualTransformation,
        keyboardActions = keyboardActions,
        keyboardOptions = keyboardOptions
    )
}

@Composable
fun MOutlinedTextInputClear(
    modifier: Modifier = Modifier,
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    enabled: Boolean = true,
    isError: Boolean = false,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
    supportingText: String? = null,
    interactionSource: MutableInteractionSource = remember { MutableInteractionSource() },
    clearContentDescription: String? = null,
    @DrawableRes leadingIconRes: Int? = null,
    leadingIconContentDescription: String? = null,
) {
    val colors = LocalBonvoyColors.current
    val dimens = LocalBonvoyGeneralDimens.current

    val leadingIcon = leadingIconRes?.let {
        @Composable {
            Box(
                modifier = Modifier
                    .padding(
                        PaddingValues(
                            start = dimens.space_large,
                            end = dimens.space_medium,
                            top = dimens.space_large,
                            bottom = dimens.space_large
                        )
                    )
            ) {
                Icon(
                    painter = painterResource(it),
                    contentDescription = leadingIconContentDescription,
                    modifier = Modifier.size(dimens.space_large),
                    tint = colors.iconDefault
                )
            }
        }
    }

    MOutlinedTextInputClear(
        modifier = modifier,
        value = value,
        onValueChange = onValueChange,
        label = label,
        leadingIcon = leadingIcon,
        clearContentDescription = clearContentDescription,
        enabled = enabled,
        isError = isError,
        supportingText = supportingText,
        interactionSource = interactionSource,
        visualTransformation = visualTransformation,
        keyboardActions = keyboardActions,
        keyboardOptions = keyboardOptions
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

@MrtPreview
@Composable
private fun OutlinedTextInputClearTest() {
    BonvoyTheme {
        var clearText by remember { mutableStateOf("Clear Me") }

        MOutlinedTextInputClear(
            modifier = Modifier.fillMaxWidth(),
            value = clearText,
            onValueChange = { clearText = it },
            label = "Clearable Input",
        )
    }
}
