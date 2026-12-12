package com.marriott.mrt.v10.features.loyalty.account_hub.gift_cards.details.view

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.marriott.mrt.bonvoy_components.composables.SkeletonLength
import com.marriott.mrt.bonvoy_components.composables.SkeletonLoaderText
import com.marriott.mrt.bonvoy_components.composables.SkeletonSize
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.generalDimens
import com.marriott.mrt.bonvoy_components.theme.MrtPreview

@Composable
internal fun GiftCardDetailsTransactionSkeleton() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = generalDimens.space_xlarge),
    ) {
        SkeletonLoaderText(
            modifier = Modifier
                .padding(
                    top = generalDimens.space_demi_xlarge,
                    bottom = generalDimens.space_large
                ),
            size = SkeletonSize.MEDIUM,
            length = SkeletonLength.HALF
        )

        Row(
            modifier = Modifier
                .fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            SkeletonLoaderText(
                modifier = Modifier.padding(
                    top = generalDimens.space_demi_large
                ),
                size = SkeletonSize.MEDIUM,
                length = SkeletonLength.QUARTER
            )

            SkeletonLoaderText(
                modifier = Modifier.padding(
                    top = generalDimens.space_demi_large
                ),
                size = SkeletonSize.MEDIUM,
                length = SkeletonLength.QUARTER
            )
        }

        SkeletonLoaderText(
            modifier = Modifier
                .padding(
                    top = generalDimens.space_small
                ),
            size = SkeletonSize.SMALL,
            length = SkeletonLength.HALF
        )
    }
}

@MrtPreview
@Composable
private fun GiftCardDetailsTransactionSkeletonPreview() {
    BonvoyTheme {
        GiftCardDetailsTransactionSkeleton()
    }
}
