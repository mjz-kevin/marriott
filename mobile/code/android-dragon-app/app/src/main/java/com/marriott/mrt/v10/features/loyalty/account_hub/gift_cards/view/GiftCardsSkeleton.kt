package com.marriott.mrt.v10.features.loyalty.account_hub.gift_cards.view

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.HorizontalDivider
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.marriott.mrt.bonvoy_components.composables.Card
import com.marriott.mrt.bonvoy_components.composables.SkeletonLength
import com.marriott.mrt.bonvoy_components.composables.SkeletonLoader
import com.marriott.mrt.bonvoy_components.composables.SkeletonLoaderCustom
import com.marriott.mrt.bonvoy_components.composables.SkeletonLoaderText
import com.marriott.mrt.bonvoy_components.composables.SkeletonSize
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.colors
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.generalDimens
import com.marriott.mrt.bonvoy_components.theme.MrtPreview

/**
 * A generic header tile composable for the Gift Cards FAQ section.
 * Renders a label text with an optional trailing icon in a clickable row.
 *
 * @param modifier Optional [Modifier] applied to the root layout.
 */
@Composable
internal fun GiftCardsSkeleton(
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .background(color = colors.contentBackground)
            .fillMaxSize(),
    ) {
        SkeletonLoaderCustom(
            modifier = Modifier
                .size(width = 338.dp, height = 212.dp)
                .padding(top = generalDimens.space_large)
                .align(Alignment.CenterHorizontally),
        )

        SkeletonLoaderText(
            modifier = Modifier
                .padding(vertical = generalDimens.space_large)
                .align(Alignment.CenterHorizontally),
            size = SkeletonSize.MEDIUM,
            length = SkeletonLength.HALF
        )

        PurchaseCardSkeleton()

        HorizontalDivider(
            thickness = generalDimens.space_medium,
            color = colors.baseBackground,
        )

        FAQSkeleton()

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .background(color = colors.baseBackground)
        )
    }
}

@Composable
private fun PurchaseCardSkeleton() {
    Card(
        type = Card.Type.TYPE_1,
        modifier = Modifier
            .fillMaxWidth()
            .padding(
                top = generalDimens.space_large,
                bottom = generalDimens.space_demi_xlarge
            )
            .padding(horizontal = generalDimens.space_xlarge)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(PURCHASE_GIFT_CARD_HEIGHT.dp),
        ) {
            SkeletonLoader(
                modifier = Modifier
                    .fillMaxHeight()
                    .fillMaxWidth(PURCHASE_GIFT_CARD_IMAGE_RATIO),
            )

            Column(
                modifier = Modifier
                    .fillMaxHeight()
                    .padding(
                        horizontal = generalDimens.space_large,
                    ),
                verticalArrangement = Arrangement.Center,
            ) {
                SkeletonLoaderText(
                    size = SkeletonSize.MEDIUM,
                    length = SkeletonLength.THREE_QUARTERS
                )

                SkeletonLoaderText(
                    modifier = Modifier.padding(vertical = generalDimens.space_medium),
                    size = SkeletonSize.SMALL,
                    length = SkeletonLength.FULL
                )

                SkeletonLoaderText(
                    size = SkeletonSize.SMALL,
                    length = SkeletonLength.FULL
                )
            }
        }
    }
}

@Composable
private fun FAQSkeleton() {
    SkeletonLoaderText(
        modifier = Modifier
            .padding(
                start = generalDimens.space_xlarge,
                top = generalDimens.space_demi_xlarge
            ),
        size = SkeletonSize.LARGE,
        length = SkeletonLength.QUARTER
    )

    SkeletonLoaderText(
        modifier = Modifier.padding(
            start = generalDimens.space_xlarge,
            top = generalDimens.space_xlarge
        ),
        size = SkeletonSize.MEDIUM,
        length = SkeletonLength.THREE_QUARTERS
    )

    HorizontalDivider(
        modifier = Modifier
            .padding(
                horizontal = generalDimens.space_xlarge,
                vertical = generalDimens.space_large
            ),
        thickness = generalDimens.border_width_thin,
        color = colors.divider,
    )

    SkeletonLoaderText(
        modifier = Modifier.padding(start = generalDimens.space_xlarge),
        size = SkeletonSize.MEDIUM,
        length = SkeletonLength.THREE_QUARTERS
    )

    HorizontalDivider(
        modifier = Modifier
            .padding(
                horizontal = generalDimens.space_xlarge,
                vertical = generalDimens.space_large
            ),
        thickness = generalDimens.border_width_thin,
        color = colors.divider,
    )

    SkeletonLoaderText(
        modifier = Modifier.padding(start = generalDimens.space_xlarge),
        size = SkeletonSize.MEDIUM,
        length = SkeletonLength.THREE_QUARTERS
    )

    HorizontalDivider(
        modifier = Modifier
            .padding(
                horizontal = generalDimens.space_xlarge,
                vertical = generalDimens.space_large
            ),
        thickness = generalDimens.border_width_thin,
        color = colors.divider,
    )

    SkeletonLoaderText(
        modifier = Modifier
            .padding(
                start = generalDimens.space_xlarge,
                bottom = generalDimens.space_demi_xlarge
            ),
        size = SkeletonSize.MEDIUM,
        length = SkeletonLength.THREE_QUARTERS
    )
}

@MrtPreview
@Composable
private fun GiftCardsSkeletonPreview() {
    BonvoyTheme {
        GiftCardsSkeleton()
    }
}
