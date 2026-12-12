package com.marriott.mrt.bonvoy_components.input

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import com.marriott.mrt.bonvoy_components.theme.LocalBonvoyColors

/**
 * A specialized [MTextInput] composable for password input.
 *
 * It includes a trailing icon to toggle password visibility and automatically applies
 * the appropriate [VisualTransformation]. It delegates most of its functionality
 * to the base [MTextInput] composable.
 *
 * The [MTextInputPassword] us intended to match the following Figma specifications
 * https://www.figma.com/design/6ZjdLDIEbfhpPpWTXi3nLS/Native-App-UI-Kit?node-id=131-12850&p=f&m=dev
 *
 * @param value The input password text to be shown in the text field.
 * @param onValueChange The callback that is triggered when the input service updates the text.
 * @param label The label to be displayed inside or above the text field.
 * @param modifier The [Modifier] to be applied to this text field.
 * @param enabled Controls the enabled state of the text field.
 * @param isError Indicates if the text field's current value is in an error state.
 * @param supportingText Optional text displayed below the text field.
 * @param showPasswordContentDescription Content description for the visibility icon when the password
 * is visible (usually describes the action to hide). Defaults to a string resource.
 * @param hidePasswordContentDescription Content description for the visibility icon when the password
 * is hidden (usually describes the action to show). Defaults to a string resource.
 */
@Composable
fun MTextInputPassword(
        value: String,
        onValueChange: (String) -> Unit,
        label: String,
        modifier: Modifier = Modifier,
        enabled: Boolean = true,
        isError: Boolean = false,
        supportingText: String? = null,
        showPasswordContentDescription: String? = null,
        hidePasswordContentDescription: String? = null,
) {
    var passwordVisible by remember { mutableStateOf(false) }
    val colors = LocalBonvoyColors.current

    val icon = if (passwordVisible) Icons.Outlined.VisibilityOff else Icons.Outlined.Visibility
    val contentDescription =
            if (passwordVisible) hidePasswordContentDescription else showPasswordContentDescription
    val transformation =
            if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation()

    MTextInput(
            value = value,
            onValueChange = onValueChange,
            modifier = modifier,
            label = label,
            enabled = enabled,
            isError = isError,
            supportingText = supportingText,
            visualTransformation = transformation,
            // Ensure the keyboard type is set for password fields
            keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(
                    keyboardType = KeyboardType.Password
            ),
            trailingIcon = {
                IconButton(onClick = { passwordVisible = !passwordVisible }) {
                    Icon(
                            imageVector = icon,
                            contentDescription = contentDescription,
                            tint = colors.iconAlt
                    )
                }
            }
    )
}
