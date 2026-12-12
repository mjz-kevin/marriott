package com.marriott.mrt.bonvoy_components.demo

import android.content.res.Configuration
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.marriott.mrt.bonvoy_components.R
import com.marriott.mrt.bonvoy_components.composables.Card
import com.marriott.mrt.bonvoy_components.composables.Dialog
import com.marriott.mrt.bonvoy_components.composables.OverlayButton
import com.marriott.mrt.bonvoy_components.composables.PrimaryButton
import com.marriott.mrt.bonvoy_components.composables.SecondaryButton
import com.marriott.mrt.bonvoy_components.composables.Text
import com.marriott.mrt.bonvoy_components.composables.TextField
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.LocalBrandColorOverrides
import com.marriott.mrt.bonvoy_components.theme.brand.BrandColorOverrides
import com.marriott.mrt.bonvoy_components.theme.brand.BrandObjects
import com.marriott.mrt.bonvoy_components.theme.brand.brandColor

@Composable
fun BrandDemo() {
    var selectedBrandIndex by remember { mutableIntStateOf(-1) }
    var brandCode by remember { mutableStateOf("") }
    Column(
            modifier = Modifier
                    .fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        TextField(
                text = if (selectedBrandIndex >= 0) BrandObjects.get(
                        selectedBrandIndex
                ).name else "Select a brand code", type = TextField.Type.DROPDOWN,
                dropdownItems = BrandObjects.map { it.name },
                onDropdownItemSelected = { index, value ->
                    selectedBrandIndex = index
                    brandCode = BrandObjects.get(selectedBrandIndex).code
                },
                onValueChange = { })
        BrandOverride(brandCode = brandCode)
    }
}

@Composable
fun BrandOverride(brandCode: String) {
    val brandColors = BonvoyTheme.brandColor(brandCode = brandCode)
    var colorOverrides = BrandColorOverrides(background = brandColors.primaryButton, text = brandColors.action)
    CompositionLocalProvider(LocalBrandColorOverrides provides colorOverrides) {
        PrimaryButton(label = "Action Text on Primary Button", icon = R.drawable.ic_cancel) {}
    }
    colorOverrides = BrandColorOverrides(text = brandColors.textLink, icon = brandColors.icon)
    CompositionLocalProvider(LocalBrandColorOverrides provides colorOverrides) {
        PrimaryButton(label = "TextLink and Icon", icon = R.drawable.ic_cancel) {}
    }
    colorOverrides = BrandColorOverrides(background = brandColors.background, text = brandColors.textLink, icon = brandColors.icon)
    CompositionLocalProvider(LocalBrandColorOverrides provides colorOverrides) {
        SecondaryButton(label = "TextLink, Icon, and BG", icon = R.drawable.ic_cancel) {}
        OverlayButton(label = "Overlay TextLink, Icon, and BG", icon = R.drawable.ic_cancel) {}
        Card(type = Card.Type.TYPE_2) {
            com.marriott.mrt.bonvoy_components.composables.Text(
                    "Card Text & BG", com.marriott.mrt.bonvoy_components.composables.Text.Type.TITLE,
                    com.marriott.mrt.bonvoy_components.composables.Text.Size.SMALL,
                    modifier = Modifier.padding(40.dp)
            )
        }
        var showDialog by remember { mutableStateOf(false) }
        PrimaryButton(label = "Dialog", type = PrimaryButton.Type.SMALL) { showDialog = !showDialog }
        if (showDialog) {
            Dialog(title = "Color Overrides",
                   message = "Background, TextLink, and Icon. Note all text, including text buttons, get the text override color.",
                   positiveAction = "Confirm",
                   negativeAction = "Dismiss",
                   maxHeight = false,
                   dialogCallback = { showDialog = !showDialog }
            )
        }
        Text(text = "TextLink", type = com.marriott.mrt.bonvoy_components.composables.Text.Type.BODY, textSize = Text.Size.MEDIUM)
    }
}

@Preview(showBackground = true)
@Preview(showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
fun BrandDemoPreview() {
    BonvoyTheme {
        BrandDemo()
    }
}