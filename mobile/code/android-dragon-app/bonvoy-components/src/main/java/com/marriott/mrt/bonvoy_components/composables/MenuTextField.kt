package com.marriott.mrt.bonvoy_components.composables

import android.graphics.Rect
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.selection.LocalTextSelectionColors
import androidx.compose.foundation.text.selection.TextSelectionColors
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuBoxScope
import androidx.compose.material3.Icon
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.Surface
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusState
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.boundsInParent
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.lerp
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupPositionProvider
import androidx.compose.ui.window.PopupProperties
import com.marriott.mrt.bonvoy_components.R
import com.marriott.mrt.bonvoy_components.theme.BonvoyStaticTextStyles
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.colors
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.generalDimens
import com.marriott.mrt.bonvoy_components.theme.MrtPreview
import com.marriott.mrt.bonvoy_components.theme.StaticButtonDimens.size_button_default_icon
import com.marriott.mrt.bonvoy_components.theme.StaticButtonDimens.size_textfield_trailing_icon
import kotlin.math.max
import kotlin.math.roundToInt

private const val EXPANDED_ARROW_ROTATION = 180f
private const val COLLAPSED_ARROW_ROTATION = 0f
private const val NEGATIVE_TOP_MARGIN = -21
private val UNDERLINE_TOP_OFFSET = 17.dp
private val DROPDOWN_MENU_EDGE_MARGIN = 16.dp
private val DROPDOWN_MENU_CONTENT_PADDING = 8.dp
private val DROPDOWN_SCROLLBAR_WIDTH = 4.dp
private val DROPDOWN_SCROLLBAR_MIN_THUMB_HEIGHT = 24.dp
private val DROPDOWN_MENU_ITEM_HEIGHT_ESTIMATE = 48.dp
private val DROPDOWN_PREVIEW_PANEL_MAX_HEIGHT = 200.dp

/**
 * Marriott themed TextField that supports different [MenuTextField.Type]s.
 * TextField supports 4 different types:
 * - [MenuTextField.Type.DEFAULT] - a normal text field
 * - [MenuTextField.Type.CLEAR] - a normal text field with a clear button at the end that will clear it's content
 * - [MenuTextField.Type.PASSWORD] - a text field that shows dots instead of typed characters and has a toggle to displayed between showing dots and the actual character input
 * - [MenuTextField.Type.DROPDOWN] - a text field in which text cannot be typed but instead that can show a dropdown list if the dropdown trailing icon is clicked. The list of items to be shown in the dropdown list is provided via [dropdownItems]. When the dropdown trailing icon is clicked [onDropdownIconSelected] is triggered. When an item is selected from the dropdown list [onDropdownItemSelected] is triggered.
 *
 * @param text - the input String text to be shown in the text field
 * @param onValueChange - the callback that is triggered when the input service updates the text. An updated text comes as a parameter of the callback
 * @param modifier - optional Modifier for this text field.
 * @param type - type determines the TextField behavior and trailingIcon if none is supplied
 * @param hint - an optional hint that will be displayed instead of the text if no text is entered or above the entered text when text is entered
 * @param error - an optional error message that is displayed in red letters below the text field. If set, a red exclamation point trailing icon is displayed and the underline under the entered text is red.
 * @param enabled - if false, disables inputting text. A disabled text field looks the same as an enabled one
 * @param singleLine - when true, this text field becomes a single horizontally scrolling text field instead of wrapping onto multiple lines. The keyboard will be informed to not show the return key as the ImeAction. Note that maxLines parameter will be ignored as the maxLines attribute will be automatically set to 1.
 * @param maxLines- the maximum height in terms of maximum number of visible lines. It is required that 1 <= maxLines. This parameter is ignored when singleLine is true.
 * @param inputType - a [MenuTextField.InputType] value that changes how the soft keyboard looks and behaves
 * @param leadingIcon - the optional leading icon to be displayed at the front of the text field container.
 * @param trailingIcon - the optional trailing icon to be displayed at the end of the text field container. If non is supplied, default icons are displayed for [MenuTextField.Type]s [MenuTextField.Type.CLEAR], [MenuTextField.Type.PASSWORD], and [MenuTextField.Type.DROPDOWN]
 * @param imeAction - Signals the keyboard what type of action should be displayed. It is not guaranteed that the keyboard will show the requested action.
 * @param dropdownItems - the list of items that should be displayed in a dropdown list IF [type] is [MenuTextField.Type.DROPDOWN] and the user clicks on the dropdown trailing icon
 * @param onDropdownIconSelected - triggered IF [type] is [MenuTextField.Type.DROPDOWN] and the user clicks on the dropdown trailing icon
 * @param onDropdownItemSelected - triggered IF [type] is [MenuTextField.Type.DROPDOWN] and the user clicks on an item in the dropdown list
 */
@Suppress("detekt:LongComposableMethod", "detekt:CyclomaticComplexMethod")
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MenuTextField(
    text: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    type: MenuTextField.Type = MenuTextField.Type.DEFAULT,
    hint: String? = null,
    error: String? = null,
    hideErrorIcon: Boolean = false,
    enabled: Boolean = true,
    singleLine: Boolean = true,
    maxLines: Int = if (singleLine) 1 else Int.MAX_VALUE,
    inputType: MenuTextField.InputType = MenuTextField.InputType.TEXT,
    leadingIcon: @Composable (() -> Unit)? = null,
    trailingIcon: @Composable (() -> Unit)? = null,
    imeAction: ImeAction? = null,
    keyboardActions: KeyboardActions? = null,
    dropdownItems: List<String>? = null,
    onDropdownIconSelected: (() -> Unit)? = null,
    onDropdownItemSelected: ((index: Int, value: String) -> Unit)? = null,
    onFocusChanged: (FocusState) -> Unit = {},
) {
    var textFieldValueState by remember { mutableStateOf(TextFieldValue(text = text)) }
    val textFieldValue = textFieldValueState.copy(text = text)
    SideEffect {
        if (
            textFieldValue.selection != textFieldValueState.selection ||
            textFieldValue.composition != textFieldValueState.composition
        ) {
            textFieldValueState = textFieldValue
        }
    }
    var lastTextValue by remember(text) { mutableStateOf(text) }
    MenuTextField(
        text = textFieldValue,
        onValueChange = { newTextFieldValue ->
            textFieldValueState = newTextFieldValue
            val stringChangedSinceLstInvocation = lastTextValue != newTextFieldValue.text
            lastTextValue = newTextFieldValue.text
            if (stringChangedSinceLstInvocation) {
                onValueChange(newTextFieldValue.text)
            }
        },
        modifier = modifier,
        type = type,
        hint = hint,
        error = error,
        hideErrorIcon = hideErrorIcon,
        enabled = enabled,
        singleLine = singleLine,
        maxLines = maxLines,
        inputType = inputType,
        leadingIcon = leadingIcon,
        trailingIcon = trailingIcon,
        imeAction = imeAction,
        keyboardActions = keyboardActions,
        dropdownItems = dropdownItems,
        onDropdownIconSelected = onDropdownIconSelected,
        onDropdownItemSelected = onDropdownItemSelected,
        onFocusChanged = onFocusChanged,
    )
}

/**
 * Marriott themed TextField that supports different [MenuTextField.Type]s.
 * TextField supports 4 different types:
 * - [MenuTextField.Type.DEFAULT] - a normal text field
 * - [MenuTextField.Type.CLEAR] - a normal text field with a clear button at the end that will clear it's content
 * - [MenuTextField.Type.PASSWORD] - a text field that shows dots instead of typed characters and has a toggle to displayed between showing dots and the actual character input
 * - [MenuTextField.Type.DROPDOWN] - a text field in which text cannot be typed but instead that can show a dropdown list if the dropdown trailing icon is clicked. The list of items to be shown in the dropdown list is provided via [dropdownItems]. When the dropdown trailing icon is clicked [onDropdownIconSelected] is triggered. When an item is selected from the dropdown list [onDropdownItemSelected] is triggered.
 *
 * @param text - the input String as a TextFieldValue, allowing for cursor placement support
 * @param onValueChange - the callback that is triggered when the input service updates the text. An updated text comes as a parameter of the callback
 * @param modifier - optional Modifier for this text field.
 * @param type - type determines the TextField behavior and trailingIcon if none is supplied
 * @param hint - an optional hint that will be displayed instead of the text if no text is entered or above the entered text when text is entered
 * @param error - an optional error message that is displayed in red letters below the text field. If set, a red exclamation point trailing icon is displayed and the underline under the entered text is red.
 * @param enabled - if false, disables inputting text. A disabled text field looks the same as an enabled one
 * @param singleLine - when true, this text field becomes a single horizontally scrolling text field instead of wrapping onto multiple lines. The keyboard will be informed to not show the return key as the ImeAction. Note that maxLines parameter will be ignored as the maxLines attribute will be automatically set to 1.
 * @param maxLines- the maximum height in terms of maximum number of visible lines. It is required that 1 <= maxLines. This parameter is ignored when singleLine is true.
 * @param inputType - a [MenuTextField.InputType] value that changes how the soft keyboard looks and behaves
 * @param leadingIcon - the optional leading icon to be displayed at the front of the text field container.
 * @param trailingIcon - the optional trailing icon to be displayed at the end of the text field container. If non is supplied, default icons are displayed for [MenuTextField.Type]s [MenuTextField.Type.CLEAR], [MenuTextField.Type.PASSWORD], and [MenuTextField.Type.DROPDOWN]
 * @param imeAction - Signals the keyboard what type of action should be displayed. It is not guaranteed that the keyboard will show the requested action.
 * @param dropdownItems - the list of items that should be displayed in a dropdown list IF [type] is [MenuTextField.Type.DROPDOWN] and the user clicks on the dropdown trailing icon
 * @param onDropdownIconSelected - triggered IF [type] is [MenuTextField.Type.DROPDOWN] and the user clicks on the dropdown trailing icon
 * @param onDropdownItemSelected - triggered IF [type] is [MenuTextField.Type.DROPDOWN] and the user clicks on an item in the dropdown list
 */
@Suppress(
    "detekt:LongComposableMethod",
    "detekt:CyclomaticComplexMethod",
    "detekt:DestructuringDeclarationWithTooManyEntries"
)
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MenuTextField(
    text: TextFieldValue,
    onValueChange: (TextFieldValue) -> Unit,
    modifier: Modifier = Modifier,
    type: MenuTextField.Type = MenuTextField.Type.DEFAULT,
    hint: String? = null,
    error: String? = null,
    hideErrorIcon: Boolean = false,
    enabled: Boolean = true,
    singleLine: Boolean = true,
    maxLines: Int = if (singleLine) 1 else Int.MAX_VALUE,
    inputType: MenuTextField.InputType = MenuTextField.InputType.TEXT,
    leadingIcon: @Composable (() -> Unit)? = null,
    trailingIcon: @Composable (() -> Unit)? = null,
    imeAction: ImeAction? = null,
    keyboardActions: KeyboardActions? = null,
    dropdownItems: List<String>? = null,
    onDropdownIconSelected: (() -> Unit)? = null,
    onDropdownItemSelected: ((index: Int, value: String) -> Unit)? = null,
    onFocusChanged: (FocusState) -> Unit = {},
) {
    val errorStyle = BonvoyTheme.textStyles.textErrorXSmall
    val textSelectionColors = TextSelectionColors(
        handleColor = colors.actionBackground,
        backgroundColor = colors.actionTertiary,
    )
    var passwordVisible by remember { mutableStateOf(false) }
    var dropdownExpanded by remember { mutableStateOf(false) }
    var hasFocus by remember { mutableStateOf(false) }

    val startIcon: @Composable () -> Unit = leadingIcon ?: {}
    val endIcon: @Composable () -> Unit = trailingIcon ?: {
        when (type) {
            MenuTextField.Type.DEFAULT -> if (!error.isNullOrBlank()) {
                Icon(
                    painterResource(R.drawable.ic_alert),
                    contentDescription = null,
                    modifier = Modifier.size(generalDimens.space_demi_xlarge),
                    tint = errorStyle.color
                )
            }

            MenuTextField.Type.PASSWORD -> Icon(
                painterResource(
                    if (passwordVisible) R.drawable.ic_visibility_off else R.drawable.ic_visibility_on
                ),
                contentDescription = null,
                modifier = Modifier
                    .size(generalDimens.space_demi_xlarge)
                    .clickable(enabled) { passwordVisible = !passwordVisible }
                    .testTag("passwordIcon"),
                tint = colors.iconDefault
            )

            MenuTextField.Type.CLEAR -> when {
                !error.isNullOrBlank() && hasFocus.not() -> {
                    Icon(
                        painterResource(R.drawable.ic_alert),
                        contentDescription = null,
                        modifier = Modifier.size(generalDimens.space_demi_xlarge),
                        tint = errorStyle.color
                    )
                }

                hasFocus && text.text.isNotEmpty() -> {
                    Icon(
                        painterResource(R.drawable.ic_cancel),
                        contentDescription = null,
                        modifier = Modifier
                            .size(size_textfield_trailing_icon)
                            .clickable(enabled) { onValueChange(TextFieldValue("")) },
                        tint = colors.iconAlt
                    )
                }
            }

            MenuTextField.Type.DROPDOWN -> {
                if (dropdownItems.isNullOrEmpty()) {
                    Icon(
                        painterResource(R.drawable.ic_dropdown_down),
                        contentDescription = null,
                        modifier = Modifier
                            .size(generalDimens.space_demi_xlarge)
                            .clickable(enabled) { onDropdownIconSelected?.invoke() },
                        tint = colors.iconDefault
                    )
                }
            }
        }
    }
    CompositionLocalProvider(LocalTextSelectionColors provides textSelectionColors) {
        val hintAnimation: Float by animateFloatAsState(
            targetValue = if (hasFocus || text.text.isNotBlank()) 1f else 0f,
            label = "hintAnimation"
        )
        val errorColor = colors.errorText
        val alternateColor = colors.alternateText
        val underlineColor = with(colors) {
            remember(
                key1 = error,
                key2 = hasFocus,
                key3 = dropdownExpanded,
            ) {
                when {
                    error != null -> errorColor
                    hasFocus || dropdownExpanded -> textFieldUnderlineFocused
                    else -> textFieldUnderline
                }
            }
        }
        val isInlineDropdown = type == MenuTextField.Type.DROPDOWN && !dropdownItems.isNullOrEmpty()
        val density = LocalDensity.current
        val view = LocalView.current
        var dropdownMenuHeightBelow by remember { mutableStateOf(0.dp) }
        var dropdownMenuHeightAbove by remember { mutableStateOf(0.dp) }
        var dropdownAnchorWidth by remember { mutableStateOf(0.dp) }
        val dropdownScrollState = rememberScrollState()
        var hintBottom by remember { mutableStateOf(0.dp) }
        var contentBottom by remember { mutableStateOf(0.dp) }
        val fieldOffset = hintBottom + NEGATIVE_TOP_MARGIN.dp
        val reservedHeight = if (contentBottom > 0.dp) contentBottom else 60.dp
        val dropdownMenuColor = colors.surfaceContainer
        Box(modifier) {
            Column(
                Modifier
                    .fillMaxWidth()
                    .defaultMinSize(TextFieldDefaults.MinWidth)
            ) {
                Box(
                    Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.TopStart,
                ) {
                    Spacer(Modifier.height(reservedHeight))
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .padding(top = 25.dp)
                            .onGloballyPositioned { coordinates ->
                                hintBottom = with(density) {
                                    coordinates.boundsInParent().bottom.toDp()
                                }
                            },
                    ) {
                        Box {
                            startIcon.invoke()
                        }
                        Box(Modifier.weight(1f)) {
                            androidx.compose.material3.Text(
                                text = hint ?: "",
                                maxLines = 2,
                                style = BonvoyStaticTextStyles.textFormInputLarge(alternateColor),
                                modifier = Modifier.graphicsLayer { alpha = 0f },
                            )
                            hint?.let { hintText ->
                                androidx.compose.material3.Text(
                                    text = hintText,
                                    maxLines = 2,
                                    style = lerp(
                                        start = BonvoyStaticTextStyles.textFormInputLarge(alternateColor),
                                        stop = BonvoyStaticTextStyles.textFormLabel(alternateColor),
                                        fraction = hintAnimation,
                                    ).let {
                                        if (error != null) {
                                            it.copy(color = errorColor)
                                        } else {
                                            it
                                        }
                                    },
                                    modifier = Modifier
                                        .offset {
                                            IntOffset(
                                                x = 0,
                                                y = (-25.dp.toPx() * hintAnimation).roundToInt(),
                                            )
                                        }
                                        .testTag("hintText")
                                )
                            }
                        }
                    }
                    if (isInlineDropdown) {
                        ExposedDropdownMenuBox(
                            expanded = dropdownExpanded,
                            onExpandedChange = { if (enabled) dropdownExpanded = it },
                            modifier = Modifier
                                .fillMaxWidth()
                                .offset(y = fieldOffset)
                                .onGloballyPositioned { coordinates ->
                                    contentBottom = with(density) {
                                        coordinates.boundsInParent().bottom.toDp()
                                    }
                                },
                        ) {
                            Column(
                                Modifier
                                    .fillMaxWidth()
                                    .menuAnchor(
                                        type = MenuAnchorType.PrimaryNotEditable,
                                        enabled = enabled,
                                    )
                                    .onGloballyPositioned { coordinates ->
                                        val bounds = coordinates.boundsInWindow()
                                        val windowBounds = Rect()
                                        view.rootView.getWindowVisibleDisplayFrame(windowBounds)
                                        val marginPx = with(density) {
                                            DROPDOWN_MENU_EDGE_MARGIN.roundToPx()
                                        }
                                        dropdownMenuHeightBelow = with(density) {
                                            (windowBounds.bottom - marginPx - bounds.bottom.roundToInt())
                                                .coerceAtLeast(0)
                                                .toDp()
                                        }
                                        dropdownMenuHeightAbove = with(density) {
                                            (bounds.top.roundToInt() - windowBounds.top - marginPx)
                                                .coerceAtLeast(0)
                                                .toDp()
                                        }
                                        dropdownAnchorWidth = with(density) {
                                            coordinates.size.width.toDp()
                                        }
                                    },
                            ) {
                                Row(Modifier.fillMaxWidth()) {
                                    Box(Modifier.weight(1f)) {
                                        TextFieldBasicTextField(
                                            text = text,
                                            onValueChange = onValueChange,
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .onFocusChanged { focusState ->
                                                    hasFocus = focusState.hasFocus
                                                    onFocusChanged(focusState)
                                                }
                                                .testTag("innerTextField"),
                                            enabled = enabled,
                                            type = type,
                                            inputType = inputType,
                                            singleLine = singleLine,
                                            maxLines = maxLines,
                                            imeAction = imeAction,
                                            passwordVisible = passwordVisible,
                                            keyboardActions = keyboardActions,
                                        )
                                    }

                                    val rotation = if (dropdownExpanded) {
                                        EXPANDED_ARROW_ROTATION
                                    } else {
                                        COLLAPSED_ARROW_ROTATION
                                    }
                                    Icon(
                                        painter = painterResource(R.drawable.ic_dropdown_down),
                                        contentDescription = null,
                                        modifier = Modifier
                                            .size(size_button_default_icon)
                                            .graphicsLayer { rotationZ = rotation },
                                        tint = colors.iconDefault
                                    )
                                }
                                Spacer(Modifier.height(UNDERLINE_TOP_OFFSET))
                                Box(
                                    Modifier
                                        .fillMaxWidth()
                                        .height(2.dp)
                                        .background(underlineColor)
                                )
                            }

                            MenuTextFieldDropdownMenu(
                                expanded = dropdownExpanded,
                                onDismissRequest = { dropdownExpanded = false },
                                layout = MenuTextFieldDropdownMenuLayout(
                                    heightBelow = dropdownMenuHeightBelow,
                                    heightAbove = dropdownMenuHeightAbove,
                                    anchorWidth = dropdownAnchorWidth,
                                    itemCount = dropdownItems.size,
                                    scrollState = dropdownScrollState,
                                    containerColor = dropdownMenuColor,
                                ),
                            ) {
                                dropdownItems.forEachIndexed { index, item ->
                                    DropdownMenuItem(
                                        modifier = Modifier.background(dropdownMenuColor),
                                        text = {
                                            Text(
                                                text = item,
                                                type = Text.Type.FORM_INPUT,
                                                textSize = Text.Size.LARGE,
                                                modifier = Modifier
                                                    .padding(
                                                        horizontal = 16.dp,
                                                        vertical = 8.dp,
                                                    )
                                                    .testTag("dropDownItem")
                                            )
                                        },
                                        onClick = {
                                            dropdownExpanded = false
                                            onDropdownItemSelected?.invoke(
                                                index,
                                                dropdownItems[index],
                                            )
                                        },
                                    )
                                }
                            }
                        }
                    } else {
                        Column(
                            Modifier
                                .fillMaxWidth()
                                .offset(y = fieldOffset)
                                .onGloballyPositioned { coordinates ->
                                    contentBottom = with(density) {
                                        coordinates.boundsInParent().bottom.toDp()
                                    }
                                },
                        ) {
                            Row(Modifier.fillMaxWidth()) {
                                TextFieldBasicTextField(
                                    text = text,
                                    onValueChange = onValueChange,
                                    modifier = Modifier
                                        .weight(1f)
                                        .onFocusChanged { focusState ->
                                            hasFocus = focusState.hasFocus
                                            onFocusChanged(focusState)
                                        }
                                        .testTag("innerTextField"),
                                    enabled = enabled,
                                    type = type,
                                    inputType = inputType,
                                    singleLine = singleLine,
                                    maxLines = maxLines,
                                    imeAction = imeAction,
                                    passwordVisible = passwordVisible,
                                    keyboardActions = keyboardActions,
                                )
                                Box(Modifier.padding(start = 8.dp)) {
                                    endIcon()
                                }
                            }
                            Spacer(Modifier.height(UNDERLINE_TOP_OFFSET))
                            Box(
                                Modifier
                                    .fillMaxWidth()
                                    .height(2.dp)
                                    .background(underlineColor)
                            )
                        }
                    }
                }
                if (!error.isNullOrBlank()) {
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .padding(top = 6.dp)
                    ) {
                        if (!hideErrorIcon) {
                            Icon(
                                painterResource(R.drawable.ic_alert),
                                contentDescription = null,
                                modifier = Modifier
                                    .padding(end = generalDimens.space_small)
                                    .size(generalDimens.space_large),
                                tint = errorStyle.color
                            )
                        }
                        Text(
                            text = error,
                            type = Text.Type.ERROR,
                            textSize = Text.Size.X_SMALL,
                        )
                    }
                }
            }
        }
    }
}

private data class MenuTextFieldDropdownMenuLayout(
    val heightBelow: Dp,
    val heightAbove: Dp,
    val anchorWidth: Dp,
    val itemCount: Int,
    val scrollState: ScrollState,
    val containerColor: Color,
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ExposedDropdownMenuBoxScope.MenuTextFieldDropdownMenu(
    expanded: Boolean,
    onDismissRequest: () -> Unit,
    layout: MenuTextFieldDropdownMenuLayout,
    content: @Composable () -> Unit,
) {
    if (!expanded) return

    val density = LocalDensity.current
    val topWindowInsets = WindowInsets.statusBars.getTop(density)
    val estimatedContentHeight = estimateDropdownContentHeight(layout.itemCount)
    val (maxAvailableHeight, opensBelow) = computeDropdownMenuPlacement(
        heightBelow = layout.heightBelow,
        heightAbove = layout.heightAbove,
        estimatedContentHeight = estimatedContentHeight,
    )
    if (maxAvailableHeight <= 0.dp) return

    val edgeMarginPx = with(density) { DROPDOWN_MENU_EDGE_MARGIN.roundToPx() }
    val popupPositionProvider = remember(topWindowInsets, opensBelow, edgeMarginPx) {
        MenuTextFieldDropdownMenuPositionProvider(
            topWindowInsets = topWindowInsets,
            opensBelow = opensBelow,
            edgeMarginPx = edgeMarginPx,
        )
    }

    val surfaceHeightModifier = if (maxAvailableHeight > 0.dp) {
        Modifier
            .heightIn(max = maxAvailableHeight)
            .wrapContentHeight()
    } else {
        Modifier
    }

    Popup(
        onDismissRequest = onDismissRequest,
        popupPositionProvider = popupPositionProvider,
        properties = PopupProperties(focusable = true),
    ) {
        Surface(
            modifier = Modifier
                .then(if (layout.anchorWidth > 0.dp) Modifier.width(layout.anchorWidth) else Modifier)
                .then(surfaceHeightModifier),
            color = layout.containerColor,
            shadowElevation = 4.dp,
            tonalElevation = 0.dp,
        ) {
            Box(Modifier.fillMaxWidth()) {
                Column(
                    Modifier
                        .fillMaxWidth()
                        .verticalScroll(layout.scrollState)
                        .padding(
                            start = DROPDOWN_MENU_CONTENT_PADDING,
                            top = DROPDOWN_MENU_CONTENT_PADDING,
                            end = DROPDOWN_MENU_CONTENT_PADDING + DROPDOWN_SCROLLBAR_WIDTH,
                            bottom = DROPDOWN_MENU_CONTENT_PADDING,
                        ),
                ) {
                    content()
                }
                if (layout.scrollState.maxValue > 0) {
                    DropdownScrollbar(
                        scrollState = layout.scrollState,
                        modifier = Modifier
                            .align(Alignment.CenterEnd)
                            .fillMaxHeight()
                            .width(DROPDOWN_SCROLLBAR_WIDTH),
                    )
                }
            }
        }
    }
}

private fun estimateDropdownContentHeight(itemCount: Int): Dp {
    val itemsHeight = DROPDOWN_MENU_ITEM_HEIGHT_ESTIMATE * itemCount
    val paddingHeight = DROPDOWN_MENU_CONTENT_PADDING * 2
    val itemTextPadding = 16.dp * itemCount
    return itemsHeight + paddingHeight + itemTextPadding
}

private fun computeDropdownMenuPlacement(
    heightBelow: Dp,
    heightAbove: Dp,
    estimatedContentHeight: Dp,
): Pair<Dp, Boolean> {
    return when {
        heightBelow >= estimatedContentHeight -> heightBelow to true
        heightAbove >= estimatedContentHeight -> heightAbove to false
        heightBelow >= heightAbove && heightBelow > 0.dp -> heightBelow to true
        heightAbove > 0.dp -> heightAbove to false
        heightBelow > 0.dp -> heightBelow to true
        else -> 0.dp to true
    }
}

private class MenuTextFieldDropdownMenuPositionProvider(
    private val topWindowInsets: Int,
    private val opensBelow: Boolean,
    private val edgeMarginPx: Int,
) : PopupPositionProvider {
    override fun calculatePosition(
        anchorBounds: IntRect,
        windowSize: IntSize,
        layoutDirection: LayoutDirection,
        popupContentSize: IntSize,
    ): IntOffset {
        val adjustedWindowSize = IntSize(
            windowSize.width,
            windowSize.height + topWindowInsets,
        )

        var x = anchorBounds.left
        if (x + popupContentSize.width > adjustedWindowSize.width) {
            x = adjustedWindowSize.width - popupContentSize.width
        }
        x = x.coerceAtLeast(0)

        var y = if (opensBelow) {
            anchorBounds.bottom
        } else {
            anchorBounds.top - popupContentSize.height
        }
        y = y.coerceAtLeast(edgeMarginPx)

        return IntOffset(x, y)
    }
}

@Composable
private fun DropdownScrollbar(
    scrollState: ScrollState,
    modifier: Modifier = Modifier,
    thumbColor: Color = colors.dividerAlternate,
) {
    val density = LocalDensity.current
    val minThumbHeightPx = with(density) { DROPDOWN_SCROLLBAR_MIN_THUMB_HEIGHT.roundToPx() }

    Canvas(modifier = modifier.fillMaxSize()) {
        if (scrollState.maxValue <= 0) return@Canvas

        val viewportHeight = size.height
        val contentHeight = viewportHeight + scrollState.maxValue
        val thumbHeight = max(
            minThumbHeightPx.toFloat(),
            viewportHeight * (viewportHeight / contentHeight),
        )
        val scrollRange = scrollState.maxValue.toFloat()
        val thumbOffset = if (scrollRange > 0f) {
            (scrollState.value / scrollRange) * (viewportHeight - thumbHeight)
        } else {
            0f
        }

        drawRoundRect(
            color = thumbColor,
            topLeft = Offset(x = 0f, y = thumbOffset),
            size = Size(width = size.width, height = thumbHeight),
            cornerRadius = CornerRadius(size.width / 2f, size.width / 2f),
        )
    }
}

/**
 * Internal BasicTextField composable for TextField component.
 *
 * @param text the input String as a TextFieldValue
 * @param onValueChange the callback that is triggered when the input service updates the text
 * @param modifier modifier for the BasicTextField
 * @param enabled if false, disables inputting text
 * @param type type determines the TextField behavior and visualTransformation
 * @param inputType a [MenuTextField.InputType] value that changes how the soft keyboard looks and behaves
 * @param singleLine when true, this text field becomes a single horizontally scrolling text field
 * @param maxLines the maximum height in terms of maximum number of visible lines
 * @param passwordVisible whether password is visible (for PASSWORD type)
 */
@Suppress("LongParameterList")
@Composable
private fun TextFieldBasicTextField(
    text: TextFieldValue,
    onValueChange: (TextFieldValue) -> Unit,
    modifier: Modifier,
    enabled: Boolean,
    type: MenuTextField.Type,
    inputType: MenuTextField.InputType,
    singleLine: Boolean,
    maxLines: Int,
    passwordVisible: Boolean,
    imeAction: ImeAction?,
    keyboardActions: KeyboardActions?
) {
    val textStyle = BonvoyTheme.textStyles.textFormInputLarge
    BasicTextField(
        value = text,
        onValueChange = onValueChange,
        modifier = modifier,
        enabled = enabled && type != MenuTextField.Type.DROPDOWN,
        textStyle = textStyle,
        cursorBrush = SolidColor(colors.iconDecorative),
        visualTransformation = when {
            type == MenuTextField.Type.PASSWORD && !passwordVisible -> PasswordVisualTransformation()
            inputType == MenuTextField.InputType.PHONE_WITH_FORMAT -> MenuPhoneVisualTransformation()
            else -> VisualTransformation.None
        },
        keyboardOptions = KeyboardOptions(
            capitalization = when (inputType) {
                in listOf(
                    MenuTextField.InputType.TEXT_CAP_WORDS,
                    MenuTextField.InputType.TEXT_PERSON_NAME,
                ) -> {
                    KeyboardCapitalization.Words
                }

                MenuTextField.InputType.TEXT_CAP_CHAR -> {
                    KeyboardCapitalization.Characters
                }

                else -> {
                    KeyboardCapitalization.None
                }
            },
            keyboardType = when (inputType) {
                MenuTextField.InputType.NUMBER_PASSWORD -> KeyboardType.NumberPassword
                MenuTextField.InputType.NUMBER -> KeyboardType.Number
                MenuTextField.InputType.TEXT_EMAIL_ADDRESS -> KeyboardType.Email
                MenuTextField.InputType.PHONE,
                MenuTextField.InputType.PHONE_WITH_FORMAT -> KeyboardType.Phone

                MenuTextField.InputType.PASSWORD -> KeyboardType.Password
                else -> KeyboardType.Text
            },
            imeAction = imeAction ?: ImeAction.Default,
        ),
        keyboardActions = keyboardActions ?: KeyboardActions.Default,
        singleLine = singleLine,
        maxLines = maxLines,
    )
}

interface MenuTextField {
    enum class Type {
        DEFAULT,
        PASSWORD,
        CLEAR,
        DROPDOWN
    }

    enum class InputType {
        TEXT,
        TEXT_CAP_WORDS,
        TEXT_CAP_CHAR,
        TEXT_EMAIL_ADDRESS,
        TEXT_PERSON_NAME,
        NUMBER,
        NUMBER_PASSWORD,
        PHONE,
        PHONE_WITH_FORMAT,
        PASSWORD
    }
}

@MrtPreview
@Composable
private fun MenuTextFieldPreview() {
    BonvoyTheme {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(color = colors.contentBackground)
                .verticalScroll(rememberScrollState())
        ) {
            MenuTextFieldPreviewContent()
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@MrtPreview
@Composable
private fun MenuTextFieldDropdownPanelPreview() {
    val dropdownItems = listOf("住宅地址", "公司地址")
    BonvoyTheme {
        val dropdownMenuColor = colors.surfaceContainer
        val previewScrollState = rememberScrollState()
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(color = colors.contentBackground)
                .padding(20.dp),
        ) {
            MenuTextField(
                text = "住宅地址",
                onValueChange = {},
                hint = "地址类型",
                type = MenuTextField.Type.DROPDOWN,
                dropdownItems = dropdownItems,
            )
            Box(
                Modifier
                    .fillMaxWidth()
                    .background(dropdownMenuColor)
                    .heightIn(max = DROPDOWN_PREVIEW_PANEL_MAX_HEIGHT),
            ) {
                Column(
                    Modifier
                        .fillMaxWidth()
                        .verticalScroll(previewScrollState)
                        .padding(
                            start = DROPDOWN_MENU_CONTENT_PADDING,
                            top = DROPDOWN_MENU_CONTENT_PADDING,
                            end = DROPDOWN_MENU_CONTENT_PADDING + DROPDOWN_SCROLLBAR_WIDTH,
                            bottom = DROPDOWN_MENU_CONTENT_PADDING,
                        ),
                ) {
                    dropdownItems.forEach { item ->
                        DropdownMenuItem(
                            modifier = Modifier.background(dropdownMenuColor),
                            text = {
                                Text(
                                    text = item,
                                    type = Text.Type.FORM_INPUT,
                                    textSize = Text.Size.LARGE,
                                    modifier = Modifier.padding(
                                        horizontal = 16.dp,
                                        vertical = 8.dp,
                                    ),
                                )
                            },
                            onClick = {},
                        )
                    }
                }
                if (previewScrollState.maxValue > 0) {
                    DropdownScrollbar(
                        scrollState = previewScrollState,
                        modifier = Modifier
                            .align(Alignment.CenterEnd)
                            .fillMaxHeight()
                            .width(DROPDOWN_SCROLLBAR_WIDTH),
                    )
                }
            }
        }
    }
}

@Composable
private fun MenuTextFieldPreviewContent() {
    Column(
        verticalArrangement = Arrangement.spacedBy(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .fillMaxWidth()
            .padding(20.dp)
    ) {
        var text by remember { mutableStateOf("") }
        MenuTextField(
            text = text,
            onValueChange = { text = it },
            hint = "Text Input",
        )
        MenuTextField(
            text = text,
            onValueChange = { text = it },
            hint = "Dropdown",
            type = MenuTextField.Type.DROPDOWN,
            dropdownItems = listOf(
                "Item 1",
                "Item 2",
                "Item 3",
                "Item 4",
                "Item 5",
                "Item 6",
                "Item 7",
            ),
            onDropdownItemSelected = { _, item ->
                text = item
            },
        )
        MenuTextField(
            text = text,
            onValueChange = { text = it },
            hint = "Clear Input",
            type = MenuTextField.Type.CLEAR,
            leadingIcon = {
                Icon(
                    painter = painterResource(id = R.drawable.ic_alert),
                    contentDescription = null,
                    tint = colors.iconDefault,
                    modifier = Modifier.padding(end = 8.dp),
                )
            },
        )
        MenuTextField(
            text = text,
            onValueChange = { text = it },
            hint = "Password Input",
            type = MenuTextField.Type.PASSWORD,
        )
        MenuTextField(
            text = text,
            onValueChange = { text = it },
            hint = "Error Text Input",
            error = "Some error message",
        )
        MenuTextField(
            text = text,
            onValueChange = { text = it },
            hint = "Disabled Text Input",
            enabled = false,
        )
    }
}

class MenuPhoneVisualTransformation : VisualTransformation {
    override fun filter(
        text: AnnotatedString
    ): TransformedText {
        val originalText = text.text
        val formattedText = formatPhoneNumber(originalText)

        return TransformedText(
            text = AnnotatedString(formattedText),
            offsetMapping = createOffsetMapping(originalText, formattedText)
        )
    }

    private fun createOffsetMapping(
        originalText: String,
        formattedText: String
    ): OffsetMapping {
        return object : OffsetMapping {
            override fun originalToTransformed(offset: Int): Int {
                val substring = originalText.take(offset)
                return formatPhoneNumber(substring).length
            }

            override fun transformedToOriginal(offset: Int): Int {
                var count = 0
                var originalOffset = 0
                for (char in formattedText.take(offset)) {
                    if (char in originalText) {
                        originalOffset++
                    }
                    count++
                }
                return originalOffset.coerceIn(0, originalText.length)
            }
        }
    }

    @Suppress("MagicNumber")
    private fun formatPhoneNumber(input: String): String {
        return when {
            input.length <= 3 -> input
            input.length <= 7 -> "${input.take(3)}-${input.drop(3)}"
            else -> "(${input.take(3)}) ${input.substring(3, 6)}-${input.drop(6)}"
        }
    }
}
