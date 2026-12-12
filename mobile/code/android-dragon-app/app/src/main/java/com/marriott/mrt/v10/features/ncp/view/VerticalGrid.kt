package com.marriott.mrt.v10.features.ncp.view

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Non-lazy loading vertical grid components
 */
@Composable
fun <T> VerticalGrid(
        items: List<T>,
        columns: Int,
        contentPadding: Dp = 0.dp,
        horizontalSpacing: Dp = 0.dp,
        verticalSpacing: Dp = 0.dp,
        content: @Composable (item: T) -> Unit
) {
    // Calculate how many rows are needed
    val rowCount = (items.size + columns - 1) / columns
    Column(
            modifier = Modifier
                    .fillMaxWidth()
                    .padding(contentPadding),
            verticalArrangement = Arrangement.spacedBy(verticalSpacing)
    ) {
        // Create by each row
        for (rowIndex in 0 until rowCount) {
            Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(horizontalSpacing)
            ) {
                // Each column of each row
                for (columnIndex in 0 until columns) {
                    // Calculate the item index corresponding to the current location
                    val itemIndex = rowIndex * columns + columnIndex

                    if (itemIndex < items.size) {
                        // Each item occupies the same width
                        Box(
                                modifier = Modifier.weight(1f),
                                contentAlignment = Alignment.Center
                        ) {
                            content(items[itemIndex])
                        }
                    } else {
                        // Fill in the blank space of the last line
                        Box(modifier = Modifier.weight(1f))
                    }
                }
            }
        }
    }
}