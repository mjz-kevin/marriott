package com.marriott.mrt.bonvoy_components.composables

import android.content.res.Configuration
import android.util.Log
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.selection.LocalTextSelectionColors
import androidx.compose.foundation.text.selection.TextSelectionColors
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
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
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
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
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.constraintlayout.compose.ConstraintLayout
import androidx.constraintlayout.compose.Dimension
import com.marriott.mrt.bonvoy_components.R
import com.marriott.mrt.bonvoy_components.extension.applyIf
import com.marriott.mrt.bonvoy_components.theme.BonvoyStaticTextStyles
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.colors
import kotlin.math.roundToInt

/**
 * Marriott themed TextField that supports different [TextField.Type]s.
 * TextField supports 4 different types:
 * - [TextField.Type.DEFAULT] - a normal text field
 * - [TextField.Type.CLEAR] - a normal text field with a clear button at the end that will clear it's content
 * - [TextField.Type.PASSWORD] - a text field that shows dots instead of typed characters and has a toggle to displayed between showing dots and the actual character input
 * - [TextField.Type.DROPDOWN] - a text field in which text cannot be typed but instead that can show a dropdown list if the dropdown trailing icon is clicked. The list of items to be shown in the dropdown list is provided via [dropdownItems]. When the dropdown trailing icon is clicked [onDropdownIconSelected] is triggered. When an item is selected from the dropdown list [onDropdownItemSelected] is triggered.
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
 * @param inputType - a [TextField.InputType] value that changes how the soft keyboard looks and behaves
 * @param leadingIcon - the optional leading icon to be displayed at the front of the text field container.
 * @param trailingIcon - the optional trailing icon to be displayed at the end of the text field container. If non is supplied, default icons are displayed for [TextField.Type]s [TextField.Type.CLEAR], [TextField.Type.PASSWORD], and [TextField.Type.DROPDOWN]
 * @param imeAction - Signals the keyboard what type of action should be displayed. It is not guaranteed that the keyboard will show the requested action.
 * @param dropdownItems - the list of items that should be displayed in a dropdown list IF [type] is [TextField.Type.DROPDOWN] and the user clicks on the dropdown trailing icon
 * @param onDropdownIconSelected - triggered IF [type] is [TextField.Type.DROPDOWN] and the user clicks on the dropdown trailing icon
 * @param onDropdownItemSelected - triggered IF [type] is [TextField.Type.DROPDOWN] and the user clicks on an item in the dropdown list
 */
@Deprecated("Use MenuTextField instead which provides improved dropdown menu functionality.")
@Suppress("detekt:LongComposableMethod", "detekt:CyclomaticComplexMethod")
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TextField(
    text: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    type: TextField.Type = TextField.Type.DEFAULT,
    hint: String? = null,
    error: String? = null,
    hideErrorIcon: Boolean = false,
    enabled: Boolean = true,
    singleLine: Boolean = true,
    maxLines: Int = if (singleLine) 1 else Int.MAX_VALUE,
    inputType: TextField.InputType = TextField.InputType.TEXT,
    leadingIcon: @Composable (() -> Unit)? = null,
    trailingIcon: @Composable (() -> Unit)? = null,
    imeAction: ImeAction? = null,
    keyboardActions: KeyboardActions? = null,
    dropdownItems: List<String>? = null,
    onDropdownIconSelected: (() -> Unit)? = null,
    onDropdownItemSelected: ((index: Int, value: String) -> Unit)? = null,
    onFocusChanged: (FocusState) -> Unit = {},
    visualTransformation: VisualTransformation? = null,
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
    TextField(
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
        visualTransformation = visualTransformation,
    )
}

/**
 * Marriott themed TextField that supports different [TextField.Type]s.
 * TextField supports 4 different types:
 * - [TextField.Type.DEFAULT] - a normal text field
 * - [TextField.Type.CLEAR] - a normal text field with a clear button at the end that will clear it's content
 * - [TextField.Type.PASSWORD] - a text field that shows dots instead of typed characters and has a toggle to displayed between showing dots and the actual character input
 * - [TextField.Type.DROPDOWN] - a text field in which text cannot be typed but instead that can show a dropdown list if the dropdown trailing icon is clicked. The list of items to be shown in the dropdown list is provided via [dropdownItems]. When the dropdown trailing icon is clicked [onDropdownIconSelected] is triggered. When an item is selected from the dropdown list [onDropdownItemSelected] is triggered.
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
 * @param inputType - a [TextField.InputType] value that changes how the soft keyboard looks and behaves
 * @param leadingIcon - the optional leading icon to be displayed at the front of the text field container.
 * @param trailingIcon - the optional trailing icon to be displayed at the end of the text field container. If non is supplied, default icons are displayed for [TextField.Type]s [TextField.Type.CLEAR], [TextField.Type.PASSWORD], and [TextField.Type.DROPDOWN]
 * @param imeAction - Signals the keyboard what type of action should be displayed. It is not guaranteed that the keyboard will show the requested action.
 * @param dropdownItems - the list of items that should be displayed in a dropdown list IF [type] is [TextField.Type.DROPDOWN] and the user clicks on the dropdown trailing icon
 * @param onDropdownIconSelected - triggered IF [type] is [TextField.Type.DROPDOWN] and the user clicks on the dropdown trailing icon
 * @param onDropdownItemSelected - triggered IF [type] is [TextField.Type.DROPDOWN] and the user clicks on an item in the dropdown list
 */
@Suppress("detekt:LongComposableMethod", "detekt:CyclomaticComplexMethod")
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TextField(
    text: TextFieldValue,
    onValueChange: (TextFieldValue) -> Unit,
    modifier: Modifier = Modifier,
    type: TextField.Type = TextField.Type.DEFAULT,
    hint: String? = null,
    error: String? = null,
    hideErrorIcon: Boolean = false,
    enabled: Boolean = true,
    singleLine: Boolean = true,
    maxLines: Int = if (singleLine) 1 else Int.MAX_VALUE,
    inputType: TextField.InputType = TextField.InputType.TEXT,
    leadingIcon: @Composable (() -> Unit)? = null,
    trailingIcon: @Composable (() -> Unit)? = null,
    imeAction: ImeAction? = null,
    keyboardActions: KeyboardActions? = null,
    dropdownItems: List<String>? = null,
    onDropdownIconSelected: (() -> Unit)? = null,
    onDropdownItemSelected: ((index: Int, value: String) -> Unit)? = null,
    onFocusChanged: (FocusState) -> Unit = {},
    visualTransformation: VisualTransformation? = null,
) {
    val textStyle = BonvoyTheme.textStyles.textFormInputLarge
    val errorStyle = BonvoyTheme.textStyles.textErrorXSmall
    val textSelectionColors = TextSelectionColors(
        BonvoyTheme.colors.actionBackground,
        BonvoyTheme.colors.actionTertiary
    )
    var passwordVisible by remember { mutableStateOf(false) }
    var dropdownExpanded by remember { mutableStateOf(false) }
    var hasFocus by remember { mutableStateOf(false) }
    fun dropdownClicked() {
        onDropdownIconSelected?.invoke()
        if (!dropdownItems.isNullOrEmpty()) {
            dropdownExpanded = !dropdownExpanded
        }
    }

    val startIcon: @Composable () -> Unit = leadingIcon ?: {}
    val endIcon: @Composable () -> Unit = trailingIcon ?: {
        when (type) {
            TextField.Type.DEFAULT -> if (!error.isNullOrBlank()) {
                Icon(
                    painterResource(R.drawable.ic_alert),
                    contentDescription = null,
                    modifier = Modifier
                        .size(24.dp),
                    tint = errorStyle.color
                )
            }

            TextField.Type.PASSWORD -> Icon(
                painterResource(
                    if (passwordVisible) R.drawable.ic_visibility_off else R.drawable.ic_visibility_on
                ),
                contentDescription = null,
                modifier = Modifier
                    .size(24.dp)
                    .clickable(enabled) { passwordVisible = !passwordVisible }
                    .testTag("passwordIcon"),
                tint = BonvoyTheme.colors.iconDefault
            )

            TextField.Type.CLEAR -> when {
                !error.isNullOrBlank() -> Icon(
                    painterResource(R.drawable.ic_alert),
                    contentDescription = null,
                    modifier = Modifier
                        .size(24.dp),
                    tint = errorStyle.color
                )
                hasFocus && text.text.isNotEmpty() -> Icon(
                    painterResource(R.drawable.ic_cancel),
                    contentDescription = null,
                    modifier = Modifier
                        .size(20.dp)
                        .clickable(enabled) { onValueChange(TextFieldValue("")) },
                    tint = BonvoyTheme.colors.iconAlt
                )
            }

            TextField.Type.DROPDOWN -> Icon(
                painterResource(R.drawable.ic_dropdown_down),
                contentDescription = null,
                modifier = Modifier
                    .size(24.dp)
                    .clickable(enabled) { dropdownClicked() },
                tint = BonvoyTheme.colors.iconDefault
            )
        }
    }
    CompositionLocalProvider(LocalTextSelectionColors provides textSelectionColors) {
        val hintAnimation: Float by animateFloatAsState(
            targetValue = if (hasFocus || text.text.isNotBlank()) 1f else 0f,
            label = "hintAnimation"
        )
        val errorColor = BonvoyTheme.colors.errorText
        val alternateColor = BonvoyTheme.colors.alternateText
        val underlineColor = with(colors) {
            remember(error, hasFocus) {
                when {
                    error != null -> errorColor
                    hasFocus -> textFieldUnderlineFocused
                    else -> textFieldUnderline
                }
            }
        }
        Box(modifier) {
            ConstraintLayout(
                Modifier
                    .sizeIn(minHeight = 60.dp)
                    .defaultMinSize(TextFieldDefaults.MinWidth)
            ) {
                val (startIconRef, textFieldRef, hintRef, proxyHintRef, underlineRef, errorRef, iconRef) = createRefs()
                val bottomBarrier = createBottomBarrier(textFieldRef, proxyHintRef)
                Box(Modifier.constrainAs(startIconRef) {
                    top.run { linkTo(proxyHintRef.bottom, (-21).dp) }
                    start.linkTo(parent.start)
                    end.linkTo(textFieldRef.start)
                    width = Dimension.wrapContent
                    height = Dimension.wrapContent
                }) {
                    startIcon.invoke()
                }
                androidx.compose.material3.Text(
                    text = hint ?: "",
                    maxLines = 2,
                    style = BonvoyStaticTextStyles.textFormInputLarge(alternateColor),
                    modifier = Modifier
                        .constrainAs(proxyHintRef) {
                            top.linkTo(parent.top, 25.dp)
                            start.linkTo(startIconRef.end)
                            width = Dimension.matchParent
                        }
                        .graphicsLayer { alpha = 0f }
                )
                hint?.let {
                    androidx.compose.material3.Text(
                        text = it,
                        maxLines = 2,
                        style = lerp(
                            BonvoyStaticTextStyles.textFormInputLarge(alternateColor),
                            BonvoyStaticTextStyles.textFormLabel(alternateColor),
                            fraction = hintAnimation,
                        ).let {
                            if (error != null) {
                                it.copy(color = errorColor)
                            } else {
                                it
                            }
                        },
                        modifier = Modifier
                            .constrainAs(hintRef) {
                                top.linkTo(parent.top, 25.dp)
                                start.linkTo(startIconRef.end)
                                width = Dimension.matchParent
                            }
                            .offset {
                                IntOffset(0, (-25.dp.toPx() * hintAnimation).roundToInt())
                            }
                            .testTag("hintText")
                    )
                }
                BasicTextField(
                    value = text,
                    onValueChange = {
                        onValueChange(it)
                    },
                    modifier = Modifier
                        .constrainAs(textFieldRef) {
                            top.run { linkTo(proxyHintRef.bottom, (-21).dp) }
                            start.linkTo(startIconRef.end)
                            end.linkTo(iconRef.start, 8.dp)
                            width = Dimension.fillToConstraints
                        }
                        .onFocusChanged { focusState ->
                            hasFocus = focusState.hasFocus
                            onFocusChanged(focusState)
                        }
                        .applyIf(enabled && type == TextField.Type.DROPDOWN) {
                            clickable { dropdownClicked() }
                        }
                        .testTag("innerTextField"),
                    enabled = enabled && type != TextField.Type.DROPDOWN,
                    textStyle = textStyle,
                    cursorBrush = SolidColor(BonvoyTheme.colors.iconDecorative),
                    visualTransformation = visualTransformation ?: when {
                        type == TextField.Type.PASSWORD && !passwordVisible -> PasswordVisualTransformation()
                        inputType == TextField.InputType.PHONE_WITH_FORMAT -> PhoneVisualTransformation()
                        else -> VisualTransformation.None
                    },
                    keyboardOptions = KeyboardOptions(
                        capitalization = if (inputType in listOf(
                                TextField.InputType.TEXT_CAP_WORDS,
                                TextField.InputType.TEXT_PERSON_NAME
                            )
                        ) {
                            KeyboardCapitalization.Words
                        } else if (inputType == TextField.InputType.TEXT_CAP_CHAR) {
                            KeyboardCapitalization.Characters
                        } else {
                            KeyboardCapitalization.None
                        },
                        keyboardType = when (inputType) {
                            TextField.InputType.NUMBER_PASSWORD -> KeyboardType.NumberPassword
                            TextField.InputType.NUMBER -> KeyboardType.Number
                            TextField.InputType.TEXT_EMAIL_ADDRESS -> KeyboardType.Email
                            TextField.InputType.PHONE,
                            TextField.InputType.PHONE_WITH_FORMAT -> KeyboardType.Phone

                            TextField.InputType.PASSWORD -> KeyboardType.Password
                            else -> KeyboardType.Text
                        },
                        imeAction = imeAction ?: ImeAction.Default,

                        ),
                    keyboardActions = keyboardActions ?: KeyboardActions.Default,
                    singleLine = singleLine,
                    maxLines = maxLines,

                    )
                Box(Modifier.constrainAs(iconRef) {
                    top.linkTo(textFieldRef.top)
                    end.linkTo(parent.end)
                    width = Dimension.wrapContent
                    height = Dimension.wrapContent
                }) {
                    endIcon()
                }
                Box(
                    Modifier
                        .constrainAs(underlineRef) {
                            top.linkTo(bottomBarrier, 17.dp)
                            width = Dimension.matchParent
                            height = Dimension.value(2.dp)
                        }
                        .background(underlineColor)
                )
                if (!error.isNullOrBlank()) {
                    Row(Modifier.constrainAs(errorRef) {
                        top.linkTo(underlineRef.bottom, 6.dp)
                        width = Dimension.matchParent
                    }) {
                        if (!hideErrorIcon && type != TextField.Type.CLEAR) {
                            Icon(
                                painterResource(R.drawable.ic_alert),
                                contentDescription = null,
                                modifier = Modifier
                                    .padding(end = 4.dp)
                                    .size(16.dp),
                                tint = errorStyle.color
                            )
                        }
                        Text(error, Text.Type.ERROR, Text.Size.X_SMALL)
                    }
                }
            }

            if (type == TextField.Type.DROPDOWN && !dropdownItems.isNullOrEmpty()) {
                DropdownMenu(
                    modifier = Modifier.background(
                        color = BonvoyTheme.colors.contentBackground
                    ),
                    expanded = dropdownExpanded,
                    onDismissRequest = { dropdownExpanded = false }
                ) {
                    dropdownItems.forEachIndexed { index, item ->
                        DropdownMenuItem(
                            text = {
                                Text(
                                    item,
                                    Text.Type.FORM_INPUT,
                                    Text.Size.LARGE,
                                    modifier = Modifier
                                        .padding(
                                            horizontal = 16.dp, vertical = 8.dp
                                        )
                                        .testTag("dropDownItem")
                                )
                            },
                            onClick = {
                                dropdownExpanded = false
                                onDropdownItemSelected?.invoke(index, dropdownItems[index])
                            }
                        )
                    }
                }
            }
        }
    }
}

interface TextField {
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

class PhoneVisualTransformation : VisualTransformation {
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

@Preview(uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
internal fun TextFieldPreviewDark() {
    TextFieldPreviewLight()
}

@Preview
@Composable
internal fun TextFieldPreviewLight() {
    BonvoyTheme {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(color = colors.contentBackground)
                .verticalScroll(rememberScrollState())
        ) {
            TextFieldPreview()
        }
    }
}

@Composable
internal fun TextFieldPreview() {
    Column(
        verticalArrangement = Arrangement.spacedBy(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .fillMaxWidth()
            .padding(20.dp)
    ) {
        var text by remember { mutableStateOf("") }
        TextField(
            text = text,
            onValueChange = { text = it },
            hint = "Text Input"
        )
        TextField(
            text = text,
            onValueChange = { text = it },
            hint = "Dropdown",
            type = TextField.Type.DROPDOWN,
            dropdownItems = listOf(
                "Item 1", "Item 2", "Item 3", "Item 4", "Item 5", "Item 6", "Item 7"
            ),
            onDropdownItemSelected = { _, item ->
                text = item
            },
            onDropdownIconSelected = { Log.d("TextField", "Dropdown icon clicked") }
        )
        TextField(
            text = text,
            onValueChange = { text = it },
            hint = "Clear Input",
            type = TextField.Type.CLEAR,
            leadingIcon = {
                Icon(
                    painter = painterResource(id = R.drawable.ic_alert),
                    contentDescription = null, tint = colors.iconDefault,
                    modifier = Modifier.padding(end = 8.dp)
                )
            }
        )
        TextField(
            text = text,
            onValueChange = { text = it },
            hint = "Password Input",
            type = TextField.Type.PASSWORD
        )
        TextField(
            text = text,
            onValueChange = { text = it },
            hint = "Error Text Input",
            error = "Some error message"
        )
        TextField(
            text = text,
            onValueChange = { text = it },
            hint = "Disabled Text Input",
            enabled = false
        )
    }
}