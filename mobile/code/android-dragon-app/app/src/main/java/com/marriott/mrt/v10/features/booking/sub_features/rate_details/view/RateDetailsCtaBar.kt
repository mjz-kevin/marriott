package com.marriott.mrt.v10.features.booking.sub_features.rate_details.view

import android.view.View
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.HorizontalDivider
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_components.composables.PrimaryButton
import com.marriott.mrt.bonvoy_components.composables.SkeletonLoader
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.colors
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.generalDimens
import com.marriott.mrt.bonvoy_components.theme.MrtPreview
import com.marriott.mrt.v10.features.booking.sub_features.rate_details.view_model.RateDetailsIntent
import com.marriott.mrt.v10.features.booking.sub_features.rate_details.view_model.RateDetailsState

private const val PRICE_SECTION_WEIGHT = 0.6f
private const val BUTTON_SECTION_WEIGHT = 0.4f

@Composable
fun RateDetailsCtaBar(
    state: RateDetailsState,
    processIntent: (RateDetailsIntent) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.fillMaxWidth()) {
        HorizontalDivider(
            modifier = Modifier.fillMaxWidth(),
            thickness = generalDimens.border_width_thin,
            color = colors.divider,
        )

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .defaultMinSize(minHeight = 132.dp),
        ) {
            SnackbarAnchorView(modifier = Modifier.matchParentSize())

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top,
            ) {
                Box(
                    modifier = Modifier
                        .weight(PRICE_SECTION_WEIGHT)
                        .padding(start = generalDimens.space_xlarge),
                ) {
                    if (state.isLoading) {
                        Column(
                            modifier = Modifier.padding(
                                top = generalDimens.space_demi_xlarge,
                                bottom = generalDimens.space_xlarge,
                            ),
                        ) {
                            SkeletonLoader(
                                modifier = Modifier
                                    .width(44.dp)
                                    .height(generalDimens.space_medium),
                                cornerRadius = generalDimens.border_radius_card_default,
                            )
                            SkeletonLoader(
                                modifier = Modifier
                                    .padding(top = 12.dp)
                                    .width(96.dp)
                                    .height(generalDimens.space_medium),
                                cornerRadius = generalDimens.border_radius_card_default,
                            )
                        }
                    } else {
                        RateDetailsPriceSection(
                            state = state,
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                }

                PrimaryButton(
                    modifier = Modifier
                        .weight(BUTTON_SECTION_WEIGHT)
                        .padding(
                            top = generalDimens.space_large,
                            end = generalDimens.space_xlarge,
                            bottom = generalDimens.space_demi_xlarge,
                        ),
                    label = stringResource(R.string.RATE_SELECT_TITLE),
                    enabled = !state.isLoading,
                    onClick = { processIntent(RateDetailsIntent.OnRateSelected) },
                )
            }
        }
    }
}

@Composable
private fun SnackbarAnchorView(modifier: Modifier = Modifier) {
    val anchorTag = stringResource(R.string.tag_snackbar_anchor)
    AndroidView(
        modifier = modifier,
        factory = { context ->
            View(context).apply {
                tag = anchorTag
                importantForAccessibility = View.IMPORTANT_FOR_ACCESSIBILITY_NO
            }
        },
        update = { view ->
            view.tag = anchorTag
        },
    )
}

@MrtPreview
@Composable
private fun RateDetailsCtaBarPreview() {
    BonvoyTheme {
        RateDetailsCtaBar(
            state = RateDetailsState(
                date = "7 月 23-24 日 (1 晚)",
                primaryRate = "549",
                primaryRateLabel = "美元/晚",
                feeDescription = "含税费和服务费",
                isBookingCTAVisible = true,
                isLoading = false,
                rateSectionAda = "房价区域",
            ),
            processIntent = {},
        )
    }
}

@MrtPreview
@Composable
private fun RateDetailsCtaBarLoadingPreview() {
    BonvoyTheme {
        RateDetailsCtaBar(
            state = RateDetailsState(
                isBookingCTAVisible = true,
                isLoading = true,
            ),
            processIntent = {},
        )
    }
}
