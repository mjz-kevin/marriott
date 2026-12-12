package com.marriott.mrt.v10.features.loyalty.sub_features.edit_personal_info.view

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.marriott.mrt.bonvoy_components.composables.TextField

@Composable
fun PhoneNumberRow(
    countryCode: String,
    onCountryCodeClick: () -> Unit,
    countryCodeTestTag: String,
    modifier: Modifier = Modifier,
    phoneField: @Composable (Modifier) -> Unit,
) {
    Row(modifier = modifier) {
        TextField(
            modifier = Modifier
                .width(100.dp)
                .alignByBaseline()
                .testTag(countryCodeTestTag),
            type = TextField.Type.DROPDOWN,
            text = countryCode,
            onValueChange = {},
            dropdownItems = null,
            onDropdownIconSelected = onCountryCodeClick,
        )
        phoneField(
            Modifier
                .padding(start = 10.dp)
                .weight(1f)
                .alignByBaseline(),
        )
    }
}
