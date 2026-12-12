package com.marriott.mrt.bonvoy_components.input

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedTextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import com.marriott.mrt.bonvoy_components.theme.LocalBonvoyColors
import com.marriott.mrt.bonvoy_components.theme.LocalBonvoyGeneralDimens

/**
 * A composable function that creates a text-based dropdown menu using [ExposedDropdownMenuBox]
 * and [OutlinedTextField]. It's styled to appear primarily as selectable text with a dropdown arrow.
 *
 * This dropdown is designed to match the Figma specifications of the m-text-dropdown
 * https://www.figma.com/design/6ZjdLDIEbfhpPpWTXi3nLS/Native-App-UI-Kit?node-id=23606-65484&t=3E43OsdHBptmQ1j5-0
 *
 * @param T The type of the items in the dropdown options list.
 * @param options The list of options to display in the dropdown menu.
 * @param selectedOption The currently selected option text to display in the text field.
 * @param onOptionSelected Callback invoked when an option is selected from the dropdown.
 * @param dropDownMenuItem A composable function responsible for rendering each item in the dropdown list.
 * @param modifier Optional [Modifier] to be applied to the dropdown component.
 * @param enabled Controls the enabled state of the dropdown. When false, interaction is disabled.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun <T> MTextDropdown(
        options: List<T>,
        selectedOption: String,
        onOptionSelected: (T) -> Unit,
        dropDownMenuItem: @Composable (T) -> Unit,
        modifier: Modifier = Modifier,
        enabled: Boolean = true,
) {
    var expanded by remember { mutableStateOf(false) }
    val colors = LocalBonvoyColors.current
    val dimens = LocalBonvoyGeneralDimens.current

    ExposedDropdownMenuBox(
            expanded = expanded,
            onExpandedChange = {
                if (enabled) {
                    expanded = !expanded
                }
            },
            modifier = modifier
                    .background(color = colors.baseBackground),
    ) {
        OutlinedTextField(
                value = selectedOption,
                onValueChange = { },
                readOnly = true,
                enabled = enabled,
                trailingIcon = {
                    Icon(
                            imageVector = Icons.Filled.KeyboardArrowDown,
                            contentDescription = null,
                            modifier = Modifier.rotate(
                                    if (expanded) DROPDOWN_ICON_ROTATED_ANGLE else DROPDOWN_ICON_ANGLE
                            ),
                            tint = if (enabled) colors.iconDefault else colors.iconDisabled
                    )
                },
                colors = ExposedDropdownMenuDefaults.outlinedTextFieldColors(
                        focusedBorderColor = colors.baseBackground,
                        unfocusedBorderColor = colors.baseBackground,
                        disabledBorderColor = colors.baseBackground,
                        errorBorderColor = colors.baseBackground,
                        focusedContainerColor = colors.baseBackground,
                        unfocusedContainerColor = colors.baseBackground,
                        disabledContainerColor = colors.baseBackground,
                        focusedTextColor = colors.defaultText,
                        unfocusedTextColor = colors.defaultText,
                        disabledTextColor = colors.iconDisabled,
                        errorTextColor = colors.errorText,
                ),
                shape = RoundedCornerShape(dimens.border_radius_sm),
                modifier = Modifier
                        .menuAnchor(MenuAnchorType.PrimaryEditable)
                        .fillMaxWidth(),
        )

        ExposedDropdownMenu(
                expanded = expanded && options.isNotEmpty(),
                modifier = Modifier.background(color = colors.contentBackground),
                onDismissRequest = { expanded = false }
        ) {
            options.forEach { option ->
                DropdownMenuItem(
                        modifier = Modifier.background(
                                if (option == selectedOption) {
                                    colors.baseBackground
                                } else {
                                    colors.contentBackground
                                }
                        ),
                        text = {
                            dropDownMenuItem(option)
                        },
                        onClick = {
                            onOptionSelected(option)
                            expanded = false
                        }
                )
            }
        }
    }
}
