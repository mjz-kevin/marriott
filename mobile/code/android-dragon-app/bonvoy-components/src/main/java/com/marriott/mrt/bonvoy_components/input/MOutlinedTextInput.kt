package com.marriott.mrt.bonvoy_components.input

import androidx.annotation.DrawableRes
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusState
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import com.marriott.mrt.bonvoy_components.R
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.LocalBonvoyColors
import com.marriott.mrt.bonvoy_components.theme.LocalBonvoyGeneralDimens
import com.marriott.mrt.bonvoy_components.theme.LocalBonvoyTextStyles
import com.marriott.mrt.bonvoy_components.theme.MrtPreview

private val TextFieldHeight = 56.dp // initial text field height when empty or single line
private val LargeLabelHeightApproximation = 24.dp
private val PaddingAnimationSpec = tween<Dp>(durationMillis = 300)

/**
 * A customizable text input field following Bonvoy design guidelines.
 * This overload accepts an [String] for the label with no support to style text.
 *
 * This composable provides a styled text field with support for labels that animate,
 * error states, leading/trailing icons, and supporting text. It uses Material 3
 * components internally and applies Bonvoy theming.
 *
 * The [MOutlinedTextInput] is intended to match the following Figma specifications
 * https://www.figma.com/design/6ZjdLDIEbfhpPpWTXi3nLS/Native-App-UI-Kit?node-id=38014-4615&m=dev
 *
 * @param modifier The [Modifier] to be applied to this text field.
 * @param value The input text to be shown in the text field.
 * @param onValueChange The callback that is triggered when the input service updates the text.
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
 * @param iconVerticalAlignment Will specify the vertical alignment (top / center / bottom) for both
 * the leading and trailing icons, if they are provided.
 * @param onFocusChanged Optional callback invoked when this field's focus state changes.
 * This is emitted from the underlying focusable text field (not the outer container), so it can be
 * used to implement behaviors like validate/format-on-blur or analytics.
 *
 * Usage example:
 *
 * ```
 * MOutlinedTextInput(
 *     value = value,
 *     onValueChange = { value = it },
 *     label = "Name",
 *     onFocusChanged = { focusState ->
 *         if (!focusState.isFocused) {
 *             // field lost focus (blur)
 *         }
 *     }
 * )
 * ```
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MOutlinedTextInput(
    modifier: Modifier = Modifier,
    value: String,
    onValueChange: (String) -> Unit,
    label: String = "",
    placeholder: String = "",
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
    iconVerticalAlignment: Alignment.Vertical = Alignment.CenterVertically,
    onFocusChanged: (FocusState) -> Unit = {},
) {
    MOutlinedTextInput(
        modifier = modifier,
        value = value,
        onValueChange = onValueChange,
        label = AnnotatedString(label),
        placeholder = placeholder,
        enabled = enabled,
        readOnly = readOnly,
        isError = isError,
        visualTransformation = visualTransformation,
        keyboardOptions = keyboardOptions,
        keyboardActions = keyboardActions,
        singleLine = singleLine,
        maxLines = maxLines,
        minLines = minLines,
        interactionSource = interactionSource,
        supportingText = supportingText,
        trailingIcon = trailingIcon,
        leadingIcon = leadingIcon,
        iconVerticalAlignment = iconVerticalAlignment,
        onFocusChanged = onFocusChanged,
    )
}

/**
 * A customizable text input field following Bonvoy design guidelines with support for styled labels.
 *
 * This overload accepts an [AnnotatedString] for the label parameter, allowing styled text with
 * different colors, fonts, and other text styling options.
 *
 * @param modifier The [Modifier] to be applied to this text field.
 * @param value The input text to be shown in the text field.
 * @param onValueChange The callback that is triggered when the input service updates the text.
 * @param label The styled label to be displayed inside or above the text field.
 * @param placeholder The placeholder text to be displayed when the field is empty.
 * @param enabled Controls the enabled state of the text field.
 * @param readOnly Controls the editable state of the text field.
 * @param isError Indicates if the text field's current value is in an error state.
 * @param visualTransformation Transforms the visual representation of the input value.
 * @param keyboardOptions Software keyboard options.
 * @param keyboardActions Callbacks for IME actions.
 * @param singleLine When set to true, this text field becomes a single horizontally scrolling line.
 * @param maxLines The maximum number of lines to be displayed.
 * @param minLines The minimum number of lines to be displayed.
 * @param interactionSource The [MutableInteractionSource] representing the stream of interactions.
 * @param supportingText Optional text displayed below the text field.
 * @param trailingIcon Optional composable lambda for an icon displayed at the end.
 * @param leadingIcon Optional composable lambda for an icon displayed at the beginning.
 * @param iconVerticalAlignment Vertical alignment for both the leading and trailing icons.
 * @param onFocusChanged Optional callback invoked when this field's focus state changes.
 * This callback is invoked when the underlying focusable text field gains/loses focus.
 */
@SuppressWarnings("LongComposableMethod")
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MOutlinedTextInput(
    modifier: Modifier = Modifier,
    value: String,
    onValueChange: (String) -> Unit,
    label: AnnotatedString = AnnotatedString(""),
    placeholder: String = "",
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
    iconVerticalAlignment: Alignment.Vertical = Alignment.CenterVertically,
    onFocusChanged: (FocusState) -> Unit = {},
) {
    val colors = LocalBonvoyColors.current
    val textStyles = LocalBonvoyTextStyles.current
    val isFocused by interactionSource.collectIsFocusedAsState()
    val isLabelAtTop = isFocused || value.isNotEmpty()
    val onFocusChangedUpdated by rememberUpdatedState(onFocusChanged)
    var lastIsFocused by remember { mutableStateOf<Boolean?>(null) }

    val labelTextStyle = if (isLabelAtTop) {
        textStyles.textBodyXSmallAlt
    } else {
        textStyles.textBodySmallAlt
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

    val dynamicPadding = computeDynamicPadding(
        hasLabel = label.text.isNotEmpty(),
        isLabelAtTop = isLabelAtTop,
        hasLeadingIcon = leadingIcon != null,
        hasTrailingIcon = trailingIcon != null
    )

    val labelComposable: @Composable (() -> Unit)? = if (label.text.isNotEmpty()) {
        {
            Text(text = label, style = labelTextStyle)
        }
    } else {
        null
    }

    val currentCursorColor = remember(isError, colors) {
        if (isError) colors.errorText else colors.iconAction
    }

    val currentTextColor = remember(enabled, isError, colors) {
        when {
            !enabled -> colors.alternateText
            else -> colors.defaultText
        }
    }

    // Create a stable height that prevents jumping during animation
    val stableHeightModifier = remember(singleLine, minLines, isLabelAtTop, value.isEmpty()) {
        when {
            // Single-line: always fixed height OR
            // Multi-line when empty: fixed to prevent animation jumping
            singleLine || (value.isEmpty() && minLines == 1) -> Modifier.height(TextFieldHeight)
            else ->
                Modifier // Multi-line with content: allow growth
                    .heightIn(min = TextFieldHeight)
                    .wrapContentHeight()
        }
    }

    Column(
        modifier = modifier.fillMaxWidth()
    ) {
        BasicTextField(
            modifier = Modifier
                .fillMaxWidth()
                .then(stableHeightModifier)
                .onFocusChanged { focusState ->
                    val isNowFocused = focusState.isFocused
                    if (lastIsFocused == null || lastIsFocused != isNowFocused) {
                        lastIsFocused = isNowFocused
                        onFocusChangedUpdated(focusState)
                    }
                },
            value = value,
            onValueChange = onValueChange,
            enabled = enabled,
            readOnly = readOnly,
            textStyle = textStyles.textBodySmall.copy(color = currentTextColor),
            visualTransformation = visualTransformation,
            keyboardOptions = keyboardOptions,
            keyboardActions = keyboardActions,
            interactionSource = interactionSource,
            singleLine = singleLine,
            maxLines = maxLines,
            minLines = minLines,
            cursorBrush = SolidColor(currentCursorColor),
            decorationBox = { innerTextField ->
                Box {
                    // Manual layout for icons and text field to control padding precisely
                    // This measures first and determines the size
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .zIndex(1f), // Draw on top of the outline
                        verticalAlignment = iconVerticalAlignment
                    ) {
                        leadingIcon?.invoke()

                        // Use DecorationBox for text field and label animation, but without icons
                        Box(
                            modifier = Modifier.weight(1f)
                        ) {
                            TextFieldDefaults.DecorationBox(
                                value = value,
                                innerTextField = innerTextField,
                                enabled = enabled,
                                singleLine = singleLine,
                                visualTransformation = visualTransformation,
                                interactionSource = interactionSource,
                                isError = isError,
                                label = labelComposable,
                                placeholder = @Composable {
                                    Text(
                                        style = textStyles.textBodyMediumAlt,
                                        text = placeholder
                                    )
                                },
                                leadingIcon = null, // Icon handled manually to support custom padding
                                trailingIcon = null, // Icons handled manually
                                prefix = null,
                                suffix = null,
                                supportingText = null,
                                colors = textFieldColors,
                                contentPadding = dynamicPadding,
                                container = {} // Container already rendered above
                            )
                        }

                        trailingIcon?.invoke()
                    }

                    // Custom outline container - drawn after (behind due to zIndex)
                    // Uses matchParentSize to match the Row size
                    OutlineShape(
                        modifier = Modifier.matchParentSize(),
                        isError,
                        isFocused,
                        enabled,
                    )
                }
            }
        )

        SupportingTextComponent(
            supportingText = supportingText,
            isError = isError,
            enabled = enabled,
        )
    }
}

/**
 * A [MOutlinedTextInput] that provides a default icon size and tinting for trailing and leading icons.
 *
 * @param trailingIconRes drawable resource ID for the trailing icon
 * @param trailingIconContentDescription alternate text for the trailing icon
 * @param leadingIconRes drawable resource ID for the leading icon
 * @param leadingIconContentDescription alternate text for the leading icon
 * @param onFocusChanged Optional callback invoked when this field's focus state changes.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MOutlinedTextInput(
    modifier: Modifier = Modifier,
    value: String,
    onValueChange: (String) -> Unit,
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
    iconVerticalAlignment: Alignment.Vertical = Alignment.CenterVertically,
    @DrawableRes trailingIconRes: Int? = null,
    trailingIconContentDescription: String? = null,
    @DrawableRes leadingIconRes: Int? = null,
    leadingIconContentDescription: String? = null,
    onFocusChanged: (FocusState) -> Unit = {},
) {
    val colors = LocalBonvoyColors.current
    val dimens = LocalBonvoyGeneralDimens.current

    val trailingIcon = trailingIconRes?.let {
        @Composable {
            Box(
                modifier = Modifier.padding(dimens.space_large)
            ) {
                Icon(
                    modifier = Modifier.size(dimens.space_large),
                    painter = painterResource(it),
                    contentDescription = trailingIconContentDescription,
                    tint = colors.iconDefault
                )
            }
        }
    }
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
                    modifier = Modifier.size(dimens.space_large),
                    painter = painterResource(it),
                    contentDescription = leadingIconContentDescription,
                    tint = colors.iconDefault
                )
            }
        }
    }

    MOutlinedTextInput(
        modifier = modifier,
        value = value,
        onValueChange = onValueChange,
        label = label,
        enabled = enabled,
        readOnly = readOnly,
        isError = isError,
        visualTransformation = visualTransformation,
        keyboardOptions = keyboardOptions,
        keyboardActions = keyboardActions,
        singleLine = singleLine,
        maxLines = maxLines,
        minLines = minLines,
        interactionSource = interactionSource,
        supportingText = supportingText,
        trailingIcon = trailingIcon,
        leadingIcon = leadingIcon,
        iconVerticalAlignment = iconVerticalAlignment,
        onFocusChanged = onFocusChanged,
    )
}

/**
 * Generates the rounded rectangle shape and border surrounding the TextInput.
 */
@Composable
private fun OutlineShape(
    modifier: Modifier = Modifier,
    isError: Boolean,
    isFocused: Boolean,
    isEnabled: Boolean
) {
    val dimens = LocalBonvoyGeneralDimens.current
    val colors = LocalBonvoyColors.current

    val borderThickness = if (isFocused) dimens.border_width_standard else dimens.border_width_thin
    val borderColor = when {
        isError -> colors.messageBorderError
        isFocused -> colors.actionBorder
        else -> colors.borderFormField
    }
    val backgroundColor = if (isEnabled) colors.contentBackground else colors.baseBackground
    val backgroundShape = RoundedCornerShape(size = dimens.border_radius_card_default)
    Box(
        modifier
            .fillMaxSize()
            .border(
                width = borderThickness,
                color = borderColor,
                shape = backgroundShape
            )
            .background(
                color = backgroundColor,
                shape = backgroundShape
            )
    )
}

/**
 * Computes the dynamic padding for the text field content based on label state.
 * This helps center the label vertically when it's not at the top.
 * When there's no label, uses balanced padding to vertically center the text cursor.
 *
 * @param hasLabel Whether the text field has a label.
 * @param isLabelAtTop Whether the label is currently positioned at the top.
 * @param hasLeadingIcon Whether the text field has a leading icon.
 * @param hasTrailingIcon Whether the text field has a trailing icon.
 * @return The calculated [PaddingValues].
 */
@Composable
private fun computeDynamicPadding(
    hasLabel: Boolean,
    isLabelAtTop: Boolean,
    hasLeadingIcon: Boolean,
    hasTrailingIcon: Boolean
): PaddingValues {
    val dimens = LocalBonvoyGeneralDimens.current

    val defaultPaddingValuesWithLabel = TextFieldDefaults.contentPaddingWithLabel()
    val defaultPaddingValuesWithoutLabel = TextFieldDefaults.contentPaddingWithoutLabel()

    val defaultTopPadding = defaultPaddingValuesWithLabel.calculateTopPadding()
    val defaultBottomPadding = defaultPaddingValuesWithLabel.calculateBottomPadding()

    val centeredLabelTopPadding = remember(LargeLabelHeightApproximation, TextFieldHeight) {
        (TextFieldHeight - LargeLabelHeightApproximation) / 2
    }

    // When there's no label, use balanced padding to center the text
    val targetTopPadding = when {
        !hasLabel -> defaultPaddingValuesWithoutLabel.calculateTopPadding()
        isLabelAtTop -> defaultTopPadding
        else -> centeredLabelTopPadding
    }

    val targetBottomPadding = when {
        !hasLabel -> defaultPaddingValuesWithoutLabel.calculateBottomPadding()
        else -> defaultBottomPadding
    }

    val animatedTopPadding by animateDpAsState(
        targetValue = targetTopPadding,
        animationSpec = PaddingAnimationSpec,
        label = "TextField Top Padding Animation"
    )

    val animatedBottomPadding by animateDpAsState(
        targetValue = targetBottomPadding,
        animationSpec = PaddingAnimationSpec,
        label = "TextField Bottom Padding Animation"
    )

    return PaddingValues(
        top = animatedTopPadding,
        bottom = animatedBottomPadding,
        start = if (hasLeadingIcon) dimens.space_none else dimens.space_large,
        end = if (hasTrailingIcon) dimens.space_none else dimens.space_large,
    )
}

/**
 * Renders the supporting text below the text field, adjusting color based on state.
 *
 * @param supportingText The text to display. If null or empty, nothing is rendered.
 * @param isError Whether the parent text field is in an error state.
 * @param enabled Whether the parent text field is enabled.
 */
@Composable
private fun SupportingTextComponent(
    supportingText: String?,
    isError: Boolean,
    enabled: Boolean,
) {
    val dimens = LocalBonvoyGeneralDimens.current
    val colors = LocalBonvoyColors.current
    val textStyles = LocalBonvoyTextStyles.current

    if (!supportingText.isNullOrEmpty()) {
        val supportTextColor = when {
            isError -> colors.errorText
            !enabled -> colors.iconDisabled.copy(alpha = 0.7f)
            else -> colors.alternateText
        }
        Spacer(modifier = Modifier.height(dimens.space_medium))

        Row {
            if (isError) {
                Icon(
                    modifier = Modifier.size(dimens.space_large),
                    painter = painterResource(R.drawable.ic_info),
                    contentDescription = null, // ignore altText for error icon
                    tint = colors.errorText
                )
            }

            Text(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = dimens.space_small),
                text = supportingText,
                color = supportTextColor,
                style = textStyles.textBodyXSmallAlt
            )
        }
    }
}

@SuppressWarnings("LongComposableMethod", "UnusedPrivateProperty")
@Composable
internal fun PreviewOutlinedTextInput() {
    val dimens = LocalBonvoyGeneralDimens.current
    val colors = LocalBonvoyColors.current

    var standardText by remember { mutableStateOf("Initial Value") }
    var multiLineText by remember {
        mutableStateOf(
            "This multi-line input has no label and a maximum number of 7 lines. When I exceed that I will scroll. I'm running out of space...."
        )
    }
    var buttonText by remember { mutableStateOf("") }
    var iconAndButtonText by remember { mutableStateOf("With Icon and Button") }
    var clearText by remember { mutableStateOf("Clear Me") }
    var passwordText by remember { mutableStateOf("password123") }
    var errorText by remember { mutableStateOf("") }
    var supportText by remember { mutableStateOf("With Supporting Text") }
    var iconText by remember { mutableStateOf("With Icon") }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = dimens.space_xlarge, vertical = dimens.space_xlarge)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(dimens.space_medium)
    ) {
        MOutlinedTextInput(
            modifier = Modifier.fillMaxWidth(),
            value = "",
            onValueChange = { },
            label = "Empty Input",
        )

        MOutlinedTextInput(
            modifier = Modifier.fillMaxWidth(),
            value = standardText,
            onValueChange = { standardText = it },
            label = "Standard Input"
        )

        MOutlinedTextInput(
            modifier = Modifier.fillMaxWidth(),
            value = multiLineText,
            onValueChange = { multiLineText = it },
            label = "",
            placeholder = "Ask anything...",
            minLines = 2,
            singleLine = false,
            maxLines = 7,
            iconVerticalAlignment = Alignment.Bottom,
            trailingIcon = @Composable {
                Box(
                    modifier = Modifier.padding(dimens.space_demi_large)
                ) {
                    Icon(
                        modifier = Modifier.size(dimens.space_demi_xlarge),
                        painter = painterResource(R.drawable.ic_send),
                        contentDescription = "Send",
                        tint = if (multiLineText.isEmpty()) colors.navDisabledText else colors.iconDefault
                    )
                }
            }
        )

        MOutlinedTextInput(
            modifier = Modifier.fillMaxWidth(),
            value = supportText,
            onValueChange = { supportText = it },
            label = "Input With Support",
            supportingText = "This is helpful supporting text."
        )

        MOutlinedTextInput(
            modifier = Modifier.fillMaxWidth(),
            value = iconText,
            onValueChange = { iconText = it },
            label = "Input with Leading Icon",
            leadingIconRes = R.drawable.ic_location
        )

        MOutlinedTextInput(
            modifier = Modifier.fillMaxWidth(),
            value = errorText,
            onValueChange = { errorText = it },
            label = "Error State Input",
            isError = true,
            supportingText = "This field has an error."
        )

        MOutlinedTextInput(
            modifier = Modifier.fillMaxWidth(),
            value = "Read Only Text",
            onValueChange = {},
            label = "Read Only Input",
            readOnly = true
        )

        MOutlinedTextInput(
            modifier = Modifier.fillMaxWidth(),
            value = "Disabled Text Input",
            onValueChange = {},
            label = "Disabled Input",
            enabled = false
        )

        MOutlinedTextInput(
            modifier = Modifier.fillMaxWidth(),
            value = "",
            onValueChange = {},
            label = "Empty Disabled Input",
            enabled = false
        )

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            MOutlinedTextInput(
                modifier = Modifier.weight(1f),
                value = "Half Input",
                onValueChange = { },
                label = "Half Input",
            )
            MOutlinedTextInput(
                modifier = Modifier.weight(1f),
                value = "Half Input",
                onValueChange = { },
                label = "Half Input",
            )
        }
    }
}

@MrtPreview
@Composable
private fun OutlinedTextInputTest() {
    BonvoyTheme {
        PreviewOutlinedTextInput()
    }
}
