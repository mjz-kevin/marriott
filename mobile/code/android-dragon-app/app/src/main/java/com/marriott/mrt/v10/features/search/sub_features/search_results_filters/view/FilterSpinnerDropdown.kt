package com.marriott.mrt.v10.features.search.sub_features.search_results_filters.view

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.Icon
import androidx.compose.material3.MenuAnchorType
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.unit.dp
import com.marriott.mrt.bonvoy_components.composables.Text
import com.marriott.mrt.bonvoy_components.input.DROPDOWN_ICON_ANGLE
import com.marriott.mrt.bonvoy_components.input.DROPDOWN_ICON_ROTATED_ANGLE
import com.marriott.mrt.bonvoy_components.input.MTextDropdownItem
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.colors
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.generalDimens
import com.marriott.mrt.bonvoy_components.theme.MrtPreview

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun FilterSpinnerDropdown(
    label: String?,
    options: List<String>,
    selectedOption: String,
    onOptionSelected: (Int) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    var expanded by remember { mutableStateOf(false) }

    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = {
            if (enabled) {
                expanded = !expanded
            }
        },
        modifier = modifier
            .fillMaxWidth()
            .background(color = colors.cardBackground),
    ) {
        Column(
            modifier = Modifier
                .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                .fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = if (label != null) generalDimens.space_small else 0.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (label != null) {
                    Text(
                        text = label,
                        type = Text.Type.SUB_TITLE,
                        textSize = Text.Size.LARGE,
                        modifier = Modifier.weight(1f),
                    )
                }
                Text(
                    text = selectedOption,
                    type = Text.Type.BUTTON,
                    textSize = Text.Size.SMALL,
                )
                Icon(
                    imageVector = Icons.Filled.KeyboardArrowDown,
                    contentDescription = null,
                    modifier = Modifier.rotate(
                        if (expanded) DROPDOWN_ICON_ROTATED_ANGLE else DROPDOWN_ICON_ANGLE,
                    ),
                    tint = if (enabled) colors.iconDefault else colors.iconDisabled,
                )
            }
        }

        ExposedDropdownMenu(
            expanded = expanded && options.isNotEmpty(),
            modifier = Modifier.background(color = colors.contentBackground),
            onDismissRequest = { expanded = false },
        ) {
            options.forEachIndexed { index, option ->
                DropdownMenuItem(
                    modifier = Modifier.background(
                        if (option == selectedOption) {
                            colors.baseBackground
                        } else {
                            colors.contentBackground
                        },
                    ),
                    text = { MTextDropdownItem(option) },
                    onClick = {
                        onOptionSelected(index)
                        expanded = false
                    },
                )
            }
        }
    }
}

@MrtPreview
@Composable
private fun FilterSpinnerDropdownPreview() {
    BonvoyTheme {
        FilterSpinnerDropdown(
            label = "Currency",
            options = listOf("USD", "EUR", "GBP"),
            selectedOption = "USD",
            onOptionSelected = {},
        )
    }
}
