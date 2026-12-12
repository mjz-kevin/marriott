package com.marriott.mrt.bonvoy_components.input

import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.FocusInteraction
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.Icon
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.unit.dp
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.textStyles
import com.marriott.mrt.bonvoy_components.theme.LocalBonvoyColors
import com.marriott.mrt.bonvoy_components.theme.LocalBonvoyGeneralDimens

const val DROPDOWN_ICON_ROTATED_ANGLE = 180f
const val DROPDOWN_ICON_ANGLE = 0f

/**
 * A customizable dropdown menu component built using [MTextInput] and [ExposedDropdownMenuBox].
 * It displays a list of options and allows the user to select one.
 *
 * This dropdown is designed to match the Figma specifications of the a-control-dropdown
 * https://www.figma.com/design/6ZjdLDIEbfhpPpWTXi3nLS/Native-App-UI-Kit?node-id=23606-65484&t=3E43OsdHBptmQ1j5-0
 *
 * @param T The type of the items in the dropdown options list.
 * @param options The list of options to display in the dropdown menu.
 * @param selectedOption The currently selected option text to display in the text input field.
 * @param onOptionSelected Callback invoked when an option is selected from the dropdown.
 * @param label The label text to display above the text input field.
 * @param dropDownMenuItem A composable function responsible for rendering each item in the dropdown list.
 * @param modifier Optional [Modifier] to be applied to the dropdown component.
 * @param enabled Controls the enabled state of the dropdown. When false, interaction is disabled.
 * @param isError Indicates if the dropdown should display an error state.
 * @param supportingText Optional helper text or error message to display below the text input field.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun <T> AComponentDropdown(
        options: List<T>,
        selectedOption: String,
        onOptionSelected: (T) -> Unit,
        label: String,
        dropDownMenuItem: @Composable (T) -> Unit,
        modifier: Modifier = Modifier,
        enabled: Boolean = true,
        isError: Boolean = false,
        supportingText: String? = null
) {
    var expanded by remember { mutableStateOf(false) }
    val interactionSource = remember { MutableInteractionSource() }
    var currentFocusInteraction by remember { mutableStateOf<FocusInteraction.Focus?>(null) }
    val colors = LocalBonvoyColors.current

    LaunchedEffect(expanded, interactionSource) {
        if (expanded) {
            if (currentFocusInteraction == null) {
                val focusInteraction = FocusInteraction.Focus()
                interactionSource.emit(focusInteraction)
                currentFocusInteraction = focusInteraction
            }
        } else {
            currentFocusInteraction?.let { interactionToUnfocus ->
                interactionSource.emit(FocusInteraction.Unfocus(interactionToUnfocus))
                currentFocusInteraction = null
            }
        }
    }

    ExposedDropdownMenuBox(
            expanded = expanded,
            onExpandedChange = {
                if (enabled) {
                    expanded = !expanded
                }
            },
            modifier = modifier,
    ) {
        MTextInput(
                value = selectedOption,
                onValueChange = { },
                readOnly = true,
                label = label,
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
                supportingText = supportingText,
                isError = isError,
                interactionSource = interactionSource,
                modifier = Modifier
                        .menuAnchor(MenuAnchorType.PrimaryEditable)
                        .fillMaxWidth(),
        )

        ExposedDropdownMenu(
                expanded = expanded && options.isNotEmpty(),
                modifier = Modifier.background(color = colors.baseBackground),
                onDismissRequest = { expanded = false }
        ) {
            options.forEach { option ->
                DropdownMenuItem(
                        text = {
                            dropDownMenuItem(option)
                        },
                        onClick = {
                            onOptionSelected(option)
                            expanded = false
                        },
                )
            }
        }
    }
}

@Composable
fun PreviewDropDownMenu() {
    val dimens = LocalBonvoyGeneralDimens.current

    var selectedBrandCode by remember { mutableStateOf("") }
    var selectedTextItem by remember { mutableStateOf("") }

    Column(
            modifier = Modifier
                    .fillMaxWidth()
                    .padding(dimens.space_large),
            verticalArrangement = Arrangement.spacedBy(dimens.space_medium)
    ) {
        AComponentDropdown(
                options = listOf("AL", "CO"),
                selectedOption = "",
                onOptionSelected = { },
                label = "Disabled Dropdown",
                dropDownMenuItem = {
                    MTextDropdownItem(it)
                },
                modifier = Modifier.fillMaxWidth(),
                enabled = false
        )

        AComponentDropdown(
                options = emptyList<String>(),
                selectedOption = "Error dropdown selection",
                onOptionSelected = { },
                label = "Error Dropdown",
                supportingText = "Some error message",
                dropDownMenuItem = {
                    MTextDropdownItem(it)
                },
                modifier = Modifier.fillMaxWidth(),
        )

        AComponentDropdown(
                options = listOf(
                        "AK", "AL", "AR", "BA", "BCNRZ", "BG", "BR", "CC", "CY", "DE", "DOHSQ",
                        "DPSUB", "EB", "EL", "ER", "ET", "FI", "FN", "FP", "GE", "HNLRR", "HV", "JW"
                ),
                selectedOption = selectedBrandCode,
                onOptionSelected = {
                    selectedBrandCode = it
                },
                label = "Select a brand code",
                dropDownMenuItem = {
                    MTextDropdownItem(it)
                },
                modifier = Modifier.fillMaxWidth(),
        )

        Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                    text = "Text Dropdown",
                    style = textStyles.textFormHintLarge,
                    modifier = Modifier.padding(end = 8.dp)
            )
            MTextDropdown(
                    options = listOf("1", "2", "3"),
                    selectedOption = selectedTextItem,
                    onOptionSelected = {
                        selectedTextItem = it
                    },
                    dropDownMenuItem = {
                        MTextDropdownItem(it)
                    },
                    modifier = Modifier.width(75.dp)
            )
        }
    }
}
