package com.marriott.mrt.bonvoy_components.basic

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.marriott.mrt.bonvoy_components.core.AppPreview
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.LocalBonvoyColors
import com.marriott.mrt.bonvoy_components.theme.LocalBonvoyGeneralDimens

/**
 * A composable function that creates a divider item [Divider]
 * It's styled to appear primarily as separator between any UI elements both horizontally and vertically.
 *
 * This ADivider is designed to match the Figma specifications of the a-divider
 * https://www.figma.com/design/6ZjdLDIEbfhpPpWTXi3nLS/Native-App-UI-Kit?node-id=18831-18698&m=dev
 *
 * @param modifier      - Modifier to be applied to the divider container.
 * @param isHorizontal  - boolean state : true if the the divider is to be Horizontal , false is Vertical.
 */
@Composable
fun Divider(
    modifier: Modifier = Modifier,
    isHorizontal: Boolean = false,
) {
    val dimensions = LocalBonvoyGeneralDimens.current
    val colors = LocalBonvoyColors.current

    Box(
        modifier = if (isHorizontal) {
            modifier
                .fillMaxWidth()
                .height(dimensions.divider_height)
                .background(colors.divider)
        } else {
            modifier
                .fillMaxHeight()
                .width(dimensions.divider_width)
                .background(colors.divider)
        },
        contentAlignment = Alignment.Center
    ) {
        //no content
    }
}

@AppPreview
@Preview
@Composable
private fun PreviewDivider() {
    BonvoyTheme {
        Divider(isHorizontal = true)
    }
}
