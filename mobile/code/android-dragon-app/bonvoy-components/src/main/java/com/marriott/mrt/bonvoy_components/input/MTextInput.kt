package com.marriott.mrt.bonvoy_components.input

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.marriott.mrt.bonvoy_components.theme.BonvoyColors
import com.marriott.mrt.bonvoy_components.theme.BonvoyTextStyles
import com.marriott.mrt.bonvoy_components.theme.LocalBonvoyColors
import com.marriott.mrt.bonvoy_components.theme.LocalBonvoyGeneralDimens
import com.marriott.mrt.bonvoy_components.theme.LocalBonvoyTextStyles

private val IndicatorThickness = 2.dp
private val IndicatorThicknessFocused = 3.dp
private val TextFieldHeight = 56.dp
private val AnimationSpec = tween<Float>(durationMillis = 150)
private val ColorAnimationSpec = tween<Color>(durationMillis = 150)
private val PaddingAnimationSpec = tween<Dp>(durationMillis = 300)
private val TextFieldShape = RoundedCornerShape(topStart = 4.dp, topEnd = 4.dp)
private val LargeLabelHeightApproximation = 24.dp

/**
 * A customizable text input field following Bonvoy design guidelines.
 *
 * This composable provides a styled text field with support for labels that animate,
 * error states, leading/trailing icons, and supporting text. It uses Material 3
 * components internally and applies Bonvoy theming.
 *
 * The [MTextInput] is intended to match the following Figma specifications
 * https://www.figma.com/design/6ZjdLDIEbfhpPpWTXi3nLS/Native-App-UI-Kit?node-id=131-12850&p=f&m=dev
 *
 * @param value The input text to be shown in the text field.
 * @param onValueChange The callback that is triggered when the input service updates the text.
 * @param modifier The [Modifier] to be applied to this text field.
 * @param label The label to be displayed inside or above the text field.
 * @param enabled Controls the enabled state of the text field. When `false`, the text field
 * cannot be modified or focused, and has a visually disabled appearance.
 * @param readOnly Controls the editable state of the text field. When `true`, the text
 * field cannot be modified, but it can be focused and interacted with.
 * @param isError Indicates if the text field's current value is in an error state. If set
 * to true, the indicator and label will be displayed in the error color, and an error icon
 * will be shown by default if no [trailingIcon] is provided.
 * @param visualTransformation Transforms the visual representation of the input value. Useful
 * for password fields.
 * @param keyboardOptions Software keyboard options that contain configuration such as
 * [KeyboardType][androidx.compose.ui.text.input.KeyboardType] and
 * [ImeAction][androidx.compose.ui.text.input.ImeAction].
 * @param keyboardActions When the input service emits an IME action, the corresponding callback
 * is called.
 * @param singleLine When set to true, this text field becomes a single horizontally scrolling
 * line. Otherwise, it wraps text.
 * @param maxLines The maximum number of lines to be displayed. Relevant when [singleLine] is false.
 * @param minLines The minimum number of lines to be displayed. Relevant when [singleLine] is false.
 * @param interactionSource The [MutableInteractionSource] representing the stream of
 * interactions for this text field. You can create and pass your own `remember`ed instance
 * to observe interactions and customize appearance/behavior.
 * @param supportingText Optional text displayed below the text field, typically used for
 * hints or error messages.
 * @param trailingIcon Optional composable lambda for an icon displayed at the end of the text field.
 * An error icon is shown by default if [isError] is true and this is null.
 * @param leadingIcon Optional composable lambda for an icon displayed at the beginning of the
 * text field container.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MTextInput(
        value: String,
        onValueChange: (String) -> Unit,
        modifier: Modifier = Modifier,
        label: String = "",
        enabled: Boolean = true,
        readOnly: Boolean = false,
        isError: Boolean = false,
        visualTransformation: VisualTransformation = VisualTransformation.None,
        keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
        keyboardActions: KeyboardActions = KeyboardActions.Default,
        singleLine: Boolean = true,
        maxLines: Int = if (singleLine) 1 else Int.MAX_VALUE,
        minLines: Int = 1,
        interactionSource: MutableInteractionSource = remember { MutableInteractionSource() },
        supportingText: String? = null,
        trailingIcon: @Composable (() -> Unit)? = null,
        leadingIcon: @Composable (() -> Unit)? = null,
) {
    val colors = LocalBonvoyColors.current
    val textStyles = LocalBonvoyTextStyles.current
    val isFocused by interactionSource.collectIsFocusedAsState()

    val isLabelAtTop = isFocused || value.isNotEmpty()

    val labelTextStyle = if (isLabelAtTop) {
        textStyles.textFormLabel
    } else {
        textStyles.textFormHintLarge
    }

    val textFieldColors = TextFieldDefaults.colors(
            focusedTextColor = colors.defaultText,
            unfocusedTextColor = colors.defaultText,
            disabledTextColor = colors.iconDisabled,
            errorTextColor = colors.errorText,
            focusedContainerColor = Color.Transparent,
            unfocusedContainerColor = Color.Transparent,
            disabledContainerColor = Color.Transparent,
            errorContainerColor = Color.Transparent,
            focusedIndicatorColor = Color.Transparent, // Handled by custom indicator
            unfocusedIndicatorColor = Color.Transparent, // Handled by custom indicator
            disabledIndicatorColor = Color.Transparent, // Handled by custom indicator
            errorIndicatorColor = Color.Transparent, // Handled by custom indicator
            focusedLabelColor = colors.actionBackground,
            unfocusedLabelColor = colors.alternateText,
            disabledLabelColor = colors.iconDisabled.copy(alpha = 0.7f),
            errorLabelColor = colors.errorText,
            cursorColor = colors.iconAction,
            errorCursorColor = colors.errorText,
            errorSupportingTextColor = colors.errorText, // Used if passed directly to DecorationBox
    )

    val dynamicPadding = computeDynamicPadding(isLabelAtTop)

    val labelComposable: @Composable (() -> Unit)? = if (label.isNotEmpty()) {
        {
            Text(
                    text = label,
                    style = labelTextStyle,
                    modifier = Modifier.padding(bottom = 4.dp) // Adjust spacing as needed
            )
        }
    } else {
        null
    }

    val currentCursorColor = remember(isError, colors) {
        if (isError) colors.errorText else colors.iconAction
    }

    val currentTextColor = remember(enabled, isError, colors) {
        when {
            !enabled -> colors.iconDisabled
            isError -> colors.errorText
            else -> colors.defaultText
        }
    }

    val finalTrailingIcon: @Composable (() -> Unit)? = trailingIcon ?: if (isError) {
        {
            Icon(
                    imageVector = Icons.Outlined.Info,
                    contentDescription = label.ifEmpty { null }, // Provide description if label exists
                    tint = colors.errorText
            )
        }
    } else {
        null
    }

    Column(modifier = Modifier.fillMaxWidth()) {
        BasicTextField(
                value = value,
                onValueChange = onValueChange,
                modifier = modifier
                        .fillMaxWidth()
                        .height(TextFieldHeight)
                        .then(
                                Modifier.textFieldIndicator(
                                        enabled = enabled,
                                        isError = isError,
                                        isFocused = isFocused,
                                        colors = colors
                                )
                        ),
                enabled = enabled,
                readOnly = readOnly,
                textStyle = textStyles.textFormInputLarge.copy(color = currentTextColor),
                visualTransformation = visualTransformation,
                keyboardOptions = keyboardOptions,
                keyboardActions = keyboardActions,
                interactionSource = interactionSource,
                singleLine = singleLine,
                maxLines = maxLines,
                minLines = minLines,
                cursorBrush = SolidColor(currentCursorColor),
                decorationBox = { innerTextField ->
                    TextFieldDefaults.DecorationBox(
                            value = value,
                            innerTextField = innerTextField,
                            enabled = enabled,
                            singleLine = singleLine,
                            visualTransformation = visualTransformation,
                            interactionSource = interactionSource,
                            isError = isError,
                            label = labelComposable,
                            placeholder = null, // Placeholder not used with this design's animated label
                            leadingIcon = leadingIcon,
                            trailingIcon = finalTrailingIcon,
                            prefix = null,
                            suffix = null,
                            supportingText = null, // Supporting text handled separately below
                            shape = TextFieldShape,
                            colors = textFieldColors,
                            contentPadding = dynamicPadding,
                            container = { } // Container is transparent
                    )
                }
        )

        SupportingTextComponent(
                supportingText = supportingText,
                isError = isError,
                enabled = enabled,
                colors = colors,
                textStyles = textStyles
        )
    }
}

/**
 * Computes the dynamic padding for the text field content based on label state.
 * This helps center the label vertically when it's not at the top.
 *
 * @param isLabelAtTop Whether the label is currently positioned at the top.
 * @return The calculated [PaddingValues].
 */
@Composable
private fun computeDynamicPadding(isLabelAtTop: Boolean): PaddingValues {
    val defaultPaddingValuesWithLabel = TextFieldDefaults.contentPaddingWithLabel()
    val defaultTopPadding = defaultPaddingValuesWithLabel.calculateTopPadding()

    val centeredLabelTopPadding = remember(LargeLabelHeightApproximation, TextFieldHeight) {
        (TextFieldHeight - LargeLabelHeightApproximation) / 2
    }

    val animatedTopPadding by animateDpAsState(
            targetValue = if (isLabelAtTop) defaultTopPadding else centeredLabelTopPadding,
            animationSpec = PaddingAnimationSpec,
            label = "TextField Padding Animation"
    )

    return PaddingValues(
            top = animatedTopPadding,
            bottom = defaultPaddingValuesWithLabel.calculateBottomPadding(),
            start = 0.dp,
            end = 0.dp
    )
}

/**
 * Modifies a modifier that draws the animated bottom indicator line for the text field.
 *
 * @param enabled Whether the text field is enabled.
 * @param isError Whether the text field is in an error state.
 * @param isFocused Whether the text field is currently focused.
 * @param colors The [BonvoyColors] instance for styling.
 * @return A [Modifier] with the drawing logic.
 */
@Stable
@Composable
private fun Modifier.textFieldIndicator(
        enabled: Boolean,
        isError: Boolean,
        isFocused: Boolean,
        colors: BonvoyColors
): Modifier {
    val focusExpansionFraction by animateFloatAsState(
            targetValue = if (isFocused) 1f else 0f,
            animationSpec = AnimationSpec,
            label = "IndicatorExpansionAnimation"
    )

    val indicatorColor by animateColorAsState(
            targetValue = when {
                isError -> colors.errorText
                !enabled -> colors.iconDefault.copy(alpha = 0.38f)
                isFocused -> colors.actionBackground
                else -> colors.actionDisabled
            },
            animationSpec = ColorAnimationSpec,
            label = "IndicatorColorAnimation"
    )

    return this.drawBehind {
        val strokeWidthPx = if (isFocused) {
            IndicatorThicknessFocused.toPx()
        } else {
            IndicatorThickness.toPx()
        }
        val y = size.height - strokeWidthPx / 2 // Position at the bottom

        if (isFocused) {
            // Animate draw from center outwards only when focused
            val lineLength = size.width * focusExpansionFraction
            val startX = (size.width - lineLength) / 2f
            val endX = startX + lineLength

            drawLine(
                    color = indicatorColor,
                    start = Offset(startX, y),
                    end = Offset(endX, y),
                    strokeWidth = strokeWidthPx
            )
        } else {
            // Draw full width line when not focused or in other states
            drawLine(
                    color = indicatorColor,
                    start = Offset(0f, y),
                    end = Offset(size.width, y),
                    strokeWidth = strokeWidthPx
            )
        }
    }
}

/**
 * Renders the supporting text below the text field, adjusting color based on state.
 *
 * @param supportingText The text to display. If null or empty, nothing is rendered.
 * @param isError Whether the parent text field is in an error state.
 * @param enabled Whether the parent text field is enabled.
 * @param colors The [BonvoyColors] for styling.
 * @param textStyles The [BonvoyTextStyles] for styling.
 */
@Composable
private fun SupportingTextComponent(
        supportingText: String?,
        isError: Boolean,
        enabled: Boolean,
        colors: BonvoyColors,
        textStyles: BonvoyTextStyles
) {
    if (!supportingText.isNullOrEmpty()) {
        val supportTextColor = when {
            isError -> colors.errorText
            !enabled -> colors.iconDisabled.copy(alpha = 0.7f)
            else -> colors.alternateText
        }
        Spacer(modifier = Modifier.height(4.dp))

        Text(
                text = supportingText,
                color = supportTextColor,
                style = textStyles.textLabelXSmall,
                modifier = Modifier
                        .fillMaxWidth()
        )
    }
}

@Composable
fun PreviewTextInput() {
    val dimens = LocalBonvoyGeneralDimens.current

    var standardText by remember { mutableStateOf("Initial Value") }
    var clearText by remember { mutableStateOf("Clear Me") }
    var passwordText by remember { mutableStateOf("password123") }
    var errorText by remember { mutableStateOf("") }
    var supportText by remember { mutableStateOf("With Supporting Text") }

    Column(
            modifier = Modifier
                    .fillMaxWidth()
                    .padding(dimens.space_medium),
            verticalArrangement = Arrangement.spacedBy(dimens.space_medium)
    ) {
        MTextInput(
                value = standardText,
                onValueChange = { standardText = it },
                label = "Standard Input",
                modifier = Modifier.fillMaxWidth()
        )

        MTextInput(
                value = supportText,
                onValueChange = { supportText = it },
                label = "Input With Support",
                supportingText = "This is helpful supporting text.",
                modifier = Modifier.fillMaxWidth()
        )

        MTextInputClear(
                value = clearText,
                onValueChange = { clearText = it },
                label = "Clearable Input",
                modifier = Modifier.fillMaxWidth()
        )

        MTextInputPassword(
                value = passwordText,
                onValueChange = { passwordText = it },
                label = "Password Input",
                modifier = Modifier.fillMaxWidth()
        )

        MTextInput(
                value = errorText,
                onValueChange = { errorText = it },
                label = "Error State Input",
                isError = true,
                supportingText = "This field has an error.",
                modifier = Modifier.fillMaxWidth()
        )

        MTextInput(
                value = "Read Only Text",
                onValueChange = {},
                label = "Read Only Input",
                readOnly = true,
                modifier = Modifier.fillMaxWidth()
        )

        MTextInput(
                value = "Disabled Text Input",
                onValueChange = {},
                label = "Disabled Input",
                enabled = false,
                modifier = Modifier.fillMaxWidth()
        )

        MTextInput(
                value = "",
                onValueChange = {},
                label = "Empty Disabled Input",
                enabled = false,
                modifier = Modifier.fillMaxWidth()
        )
    }
}
