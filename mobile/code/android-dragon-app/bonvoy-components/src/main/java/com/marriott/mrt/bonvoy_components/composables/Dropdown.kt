package com.marriott.mrt.bonvoy_components.composables

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.marriott.mrt.bonvoy_components.R
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme

@Composable
fun Dropdown(
        label: String,
        dropdownItems: List<String>,
        modifier: Modifier = Modifier,
        dropdownModifier: Modifier = Modifier,
        labelColor: Color? = null,
        brandCode: String? = null,
        onDropdownItemSelected: ((index: Int, value: String) -> Unit)? = null
) {
    Box(modifier) {
        var dropdownExpanded by remember { mutableStateOf(false) }

        TextButton(
                label = label,
                rightIcon = R.drawable.ic_dropdown_down,
                labelColor = labelColor,
                brandCode = brandCode
        ) {
            dropdownExpanded = !dropdownExpanded
        }

        DropdownMenu(
                modifier = dropdownModifier.background(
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
                                                    horizontal = 16.dp,
                                                    vertical = 8.dp
                                            )
                            )
                        },
                        onClick = {
                            dropdownExpanded = false
                            onDropdownItemSelected?.invoke(index, item)
                        }
                )
            }
        }
    }
}