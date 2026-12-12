package com.marriott.mrt.bonvoy_components.input

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.marriott.mrt.bonvoy_components.theme.LocalBonvoyTextStyles

/**
 * A composable function designed to render a simple text item within a dropdown menu.
 * It typically serves as the content for a [DropdownMenuItem].
 *
 * @param item The string text to display for this dropdown item.
 */
@Composable
fun MTextDropdownItem(item: String) {
    Text(
            modifier = Modifier.fillMaxSize(),
            text = item,
            style = LocalBonvoyTextStyles.current.textBodyMedium
    )
}
