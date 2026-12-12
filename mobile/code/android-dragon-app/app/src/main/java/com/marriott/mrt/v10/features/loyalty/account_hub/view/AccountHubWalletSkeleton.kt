package com.marriott.mrt.v10.features.loyalty.account_hub.view

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.marriott.mrt.bonvoy_components.composables.Card
import com.marriott.mrt.bonvoy_components.composables.SkeletonLoader
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.colors
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.generalDimens
import com.marriott.mrt.bonvoy_components.theme.MrtPreview

private const val POINTS_LINK_CARDS_COUNT = 4

@Composable
internal fun AccountHubWalletSkeleton() {
    Row(
        modifier = Modifier.padding(
            top = generalDimens.space_xlarge,
            start = generalDimens.space_xlarge,
        ),
        horizontalArrangement = Arrangement.spacedBy(generalDimens.space_medium),
    ) {
        SkeletonLoader(
            Modifier.size(24.dp),
            cornerRadius = generalDimens.border_radius_lg,
        )

        SkeletonLoader(
            modifier = Modifier.size(width = 78.dp, height = 24.dp),
            cornerRadius = generalDimens.border_radius_lg,
        )
    }

    WalletSkeleton()

    PointsLinkCardsLazyRowSkeleton()
}

@Composable
private fun WalletSkeleton() {
    Card(
        modifier = Modifier
            .padding(top = generalDimens.space_demi_xlarge)
            .padding(horizontal = generalDimens.space_xlarge)
            .fillMaxWidth(),
        type = Card.Type.TYPE_2,
    ) {
        Row(
            modifier = Modifier
                .padding(
                    top = generalDimens.space_large,
                    start = generalDimens.space_large,
                )
                .fillMaxWidth()
                .height(8.dp),
            horizontalArrangement = Arrangement.spacedBy(generalDimens.space_medium),
        ) {
            SkeletonLoader(
                Modifier
                    .width(39.dp)
                    .fillMaxHeight(),
                cornerRadius = generalDimens.space_small,
            )

            SkeletonLoader(
                Modifier
                    .width(156.dp)
                    .fillMaxHeight(),
                cornerRadius = generalDimens.space_small,
            )
        }

        Row(
            modifier = Modifier
                .padding(top = generalDimens.space_medium)
                .padding(horizontal = generalDimens.space_large)
                .fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Bottom,
        ) {
            SkeletonLoader(
                modifier = Modifier.size(width = 78.dp, height = 24.dp),
                cornerRadius = generalDimens.border_radius_lg,
            )

            SkeletonLoader(
                modifier = Modifier.size(width = 78.dp, height = 12.dp),
                cornerRadius = generalDimens.border_radius_sm,
            )
        }

        HorizontalDivider(
            modifier = Modifier.padding(vertical = generalDimens.space_large),
            color = colors.divider,
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Min),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            RewardOrGiftCardSkeleton()

            VerticalDivider(
                modifier = Modifier.fillMaxHeight(),
                color = colors.divider,
            )

            RewardOrGiftCardSkeleton()
        }

        HorizontalDivider(
            modifier = Modifier.padding(vertical = generalDimens.space_large),
            color = colors.divider,
        )

        SkeletonLoader(
            modifier = Modifier
                .padding(bottom = generalDimens.space_large)
                .size(width = 78.dp, height = 12.dp),
            cornerRadius = generalDimens.border_radius_sm,
        )
    }
}

@Composable
private fun RowScope.RewardOrGiftCardSkeleton() {
    Column(
        modifier = Modifier
            .padding(start = generalDimens.space_large)
            .weight(1f),
        verticalArrangement = Arrangement.spacedBy(generalDimens.space_small),
    ) {
        SkeletonLoader(
            modifier = Modifier.size(width = 39.dp, height = 8.dp),
            cornerRadius = generalDimens.border_radius_m,
        )

        SkeletonLoader(
            modifier = Modifier.size(width = 39.dp, height = 24.dp),
            cornerRadius = generalDimens.border_radius_lg,
        )
    }
}

@Composable
fun PointsLinkCardsLazyRowSkeleton() {
    LazyRow(
        modifier = Modifier.padding(
            top = generalDimens.space_demi_xlarge,
            start = generalDimens.space_xlarge,
            bottom = generalDimens.space_xlarge,
        ),
        userScrollEnabled = false,
        horizontalArrangement = Arrangement.spacedBy(generalDimens.space_large),
    ) {
        items(POINTS_LINK_CARDS_COUNT) {
            Card(
                modifier = Modifier.width(151.dp),
                type = Card.Type.TYPE_2,
                customShape = RoundedCornerShape(generalDimens.border_radius_m),
            ) {
                Box(modifier = Modifier.fillMaxWidth()) {
                    SkeletonLoader(
                        modifier = Modifier
                            .padding(all = generalDimens.space_demi_large)
                            .size(40.dp)
                            .align(Alignment.TopEnd),
                        cornerRadius = 20.dp,
                    )

                    Column(
                        modifier = Modifier
                            .padding(top = 40.dp)
                            .fillMaxWidth()
                            .padding(all = generalDimens.space_demi_large),
                        verticalArrangement = Arrangement.spacedBy(generalDimens.space_small),
                    ) {
                        SkeletonLoader(
                            modifier = Modifier.size(width = 78.dp, height = 24.dp),
                            cornerRadius = generalDimens.border_radius_lg,
                        )

                        SkeletonLoader(
                            modifier = Modifier.size(width = 78.dp, height = 8.dp),
                            cornerRadius = generalDimens.border_radius_xs,
                        )
                    }
                }
            }
        }
    }
}

@MrtPreview
@Composable
private fun AccountHubWalletSkeletonPreview() {
    BonvoyTheme {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(colors.contentBackground),
        ) {
            AccountHubWalletSkeleton()
        }
    }
}
