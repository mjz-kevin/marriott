package com.marriott.mrt.v10.features.loyalty.sub_features.edit_personal_info.view

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.TextFieldValue
import com.marriott.mrt.bonvoy_components.composables.TextField

@Composable
fun PhoneNumberTextField(
    phone: String,
    countryIso: String,
    onPhoneChanged: (String) -> Unit,
    modifier: Modifier = Modifier,
    error: String? = null,
    testTag: String? = null,
) {
    val phoneVisualTransformation = remember(countryIso) {
        PhoneNumberVisualTransformation(countryIso)
    }
    var phoneFieldValue by remember(countryIso) {
        val digits = phone.filter(Char::isDigit)
        mutableStateOf(
            TextFieldValue(
                text = digits,
                selection = TextRange(digits.length),
            ),
        )
    }

    LaunchedEffect(phone, countryIso) {
        val digits = phone.filter(Char::isDigit)
        if (digits != phoneFieldValue.text) {
            phoneFieldValue = TextFieldValue(
                text = digits,
                selection = TextRange(digits.length),
            )
        }
    }

    TextField(
        text = phoneFieldValue,
        onValueChange = { newValue ->
            val digits = newValue.text.filter(Char::isDigit)
            val digitsBeforeCursor = newValue.text
                .take(newValue.selection.start)
                .count(Char::isDigit)
            phoneFieldValue = TextFieldValue(
                text = digits,
                selection = TextRange(digitsBeforeCursor.coerceIn(0, digits.length)),
            )
            onPhoneChanged(digits)
        },
        modifier = if (testTag != null) modifier.testTag(testTag) else modifier,
        type = TextField.Type.CLEAR,
        error = error,
        inputType = TextField.InputType.PHONE,
        imeAction = ImeAction.Next,
        visualTransformation = phoneVisualTransformation,
    )
}
