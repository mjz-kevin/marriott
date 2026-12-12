package com.marriott.mrt.v10.features.booking.sub_features.hotel_details_amenities.common.view

import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_components.composables.CollapsibleHeaderLayout
import com.marriott.mrt.bonvoy_components.composables.SecondaryButton
import com.marriott.mrt.bonvoy_components.composables.SkeletonLoader
import com.marriott.mrt.bonvoy_components.composables.SkeletonLoaderCustom
import com.marriott.mrt.bonvoy_components.composables.Text
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme

@Composable
fun AmenitiesView(
        @StringRes titleRes: Int, isLoading: Boolean,
        onUp: () -> Unit,
        useCardSkeletonLoader: Boolean = false,
        content: @Composable ColumnScope.() -> Unit
) {
    CollapsibleHeaderLayout(stringResource(titleRes), onLeftIconClicked = onUp) {
        Column(
                Modifier
                        .fillMaxSize()
                        .background(BonvoyTheme.colors.contentBackground)
                        .padding(horizontal = BonvoyTheme.generalDimens.space_xlarge)
        ) {
            if (isLoading) {
                if (useCardSkeletonLoader) {
                    CardSkeletonLoader()
                } else {
                    RowSkeletonLoader()
                }
            } else {
                content()
            }
        }
    }
}

@Composable
private fun RowSkeletonLoader() {
    repeat(3) {
        SkeletonLoaderCustom(
                Modifier
                        .height(BonvoyTheme.generalDimens.space_large)
                        .fillMaxWidth(0.7f)
        )
        SkeletonLoaderCustom(
                Modifier
                        .padding(top = BonvoyTheme.generalDimens.space_medium)
                        .height(10.dp)
                        .fillMaxWidth()
        )
        Spacer(Modifier.height(48.dp))
    }
}

@Composable
private fun CardSkeletonLoader() {
    Text(R.string.HOTEL_INFO_DINING_AT_THIS_HOTEL, Text.Type.OVERLINE, Text.Size.MEDIUM)
    SkeletonLoader(
            Modifier
                    .padding(vertical = BonvoyTheme.generalDimens.space_large)
                    .fillMaxWidth()
                    .height(300.dp),
            cornerRadius = BonvoyTheme.generalDimens.border_radius_lg
    )
    Text(
            R.string.HOTEL_INFO_DINING_NEARBY, Text.Type.OVERLINE, Text.Size.MEDIUM,
            Modifier.padding(top = BonvoyTheme.generalDimens.space_xlarge)
    )
    SkeletonLoader(
            Modifier
                    .padding(vertical = BonvoyTheme.generalDimens.space_large)
                    .fillMaxWidth()
                    .height(300.dp),
            cornerRadius = BonvoyTheme.generalDimens.border_radius_lg
    )
}

@Composable
fun RetryView(onRetryClicked: () -> Unit) {
    Column(
            Modifier
                    .padding(top = 80.dp),
            horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
                R.string.HOTEL_AMENITIES_RETRY_MESSAGE, Text.Type.BODY, Text.Size.MEDIUM,
                textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth()
        )
        SecondaryButton(
                label = stringResource(R.string.HOTEL_AMENITIES_RETRY_BUTTON_LABEL),
                type = SecondaryButton.Type.SMALL,
                modifier = Modifier.padding(top = BonvoyTheme.generalDimens.space_demi_xlarge)
        ) { onRetryClicked() }
    }
}

@Preview
@Composable
private fun AmenitiesViewPreview_Row() {
    BonvoyTheme {
        AmenitiesView(R.string.HOUSEKEEPING_TITLE, true, {}) { }
    }
}

@Preview
@Composable
private fun AmenitiesViewPreview_Card() {
    BonvoyTheme {
        AmenitiesView(R.string.HOUSEKEEPING_TITLE, true, {}, true) { }
    }
}