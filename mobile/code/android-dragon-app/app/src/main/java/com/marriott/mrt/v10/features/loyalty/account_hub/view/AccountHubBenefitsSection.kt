package com.marriott.mrt.v10.features.loyalty.account_hub.view

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.v10.features.loyalty.account_hub.benefits.view.BenefitsItem
import com.marriott.mrt.v10.features.loyalty.account_hub.viewModel.adapter_model.AccountHubBenefitsTileItem

@Composable
fun AccountHubBenefitsSection(
        items: List<AccountHubBenefitsTileItem>,
        onClick: ((AccountHubBenefitsTileItem) -> Unit)? = null
) {
    BonvoyTheme {
        LazyRow(
                contentPadding = PaddingValues(horizontal = generalDimens.space_xlarge),
                horizontalArrangement = Arrangement.spacedBy(generalDimens.space_large),
                modifier = Modifier.background(colors.contentBackground).padding(bottom = generalDimens.space_xlarge)
        ) {
            items(items) {
                BenefitsItem(it, onClick = onClick)
            }
        }
    }
}