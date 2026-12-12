package com.marriott.mrt.v10.features.booking.sub_features.custom_brands.view

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_components.composables.BottomSheet
import com.marriott.mrt.bonvoy_components.composables.Divider
import com.marriott.mrt.bonvoy_components.composables.SecondaryButton
import com.marriott.mrt.bonvoy_components.composables.Text
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.generalDimens
import com.marriott.mrt.bonvoy_components.theme.brand.brandColor
import com.marriott.mrt.v10.features.booking.sub_features.custom_brands.view.adapter_items.CustomBrandInfoFeatureItem
import com.marriott.mrt.v10.features.booking.sub_features.custom_brands.view_model.CustomBrandInfoState
import com.marriott.mrt.v10.features.booking.sub_features.custom_brands.view_model.CustomBrandInfoViewModel

@Composable
fun CustomBrandInfoDialogView(viewModel: CustomBrandInfoViewModel) {
    val state by viewModel.viewState.observeAsState(initial = viewModel.buildInitialState())

    CustomBrandInfoDialogViewContent(
            state = state,
            onCloseClick = viewModel::onDismiss,
            onViewPropertyClick = viewModel::onViewPropertyDetails
    )
}

@Composable
fun CustomBrandInfoDialogViewContent(
        state: CustomBrandInfoState, onCloseClick: () -> Unit, onViewPropertyClick: () -> Unit
) {
    BottomSheet(onDismiss = onCloseClick) {
        Text(
                text = stringResource(state.headerTextResource),
                type = Text.Type.SUB_TITLE,
                textSize = Text.Size.X_LARGE,
                modifier = Modifier
                        .padding(top = 12.dp)
                        .padding(horizontal = generalDimens.space_xlarge)
                        .align(Alignment.Start)
        )
        Column(
                Modifier
                        .fillMaxWidth()
                        .padding(horizontal = generalDimens.space_xlarge)
        ) {
            Text(
                    text = stringResource(state.subheaderTextResource),
                    type = Text.Type.BODY,
                    textSize = Text.Size.SMALL,
                    modifier = Modifier
                            .padding(
                                    top = generalDimens.space_medium,
                                    bottom = generalDimens.space_demi_xlarge
                            )
                            .align(Alignment.Start)
            )
            state.brandFeatureItems.forEach { item ->
                BrandFeatureItemView(item)
            }
        }
        if (state.isButtonVisible) {
            Divider()
            SecondaryButton(
                    label = stringResource(id = R.string.CUSTOM_BRAND_INFO_BUTTON),
                    modifier = Modifier
                            .fillMaxWidth()
                            .padding(
                                    top = 20.dp,
                                    bottom = 26.dp
                            )
                            .padding(horizontal = generalDimens.space_xlarge)
            ) {
                onViewPropertyClick()
            }
        }
        else {
            Spacer(modifier = Modifier.height(generalDimens.space_demi_xlarge))
        }
    }
}

@Composable
fun BrandFeatureItemView(item: CustomBrandInfoFeatureItem) {
    Row(
            Modifier
                    .fillMaxWidth()
                    .padding(bottom = generalDimens.space_demi_xlarge),
            verticalAlignment = Alignment.Top
    ) {
        Icon(
                painter = painterResource(id = item.iconResource),
                contentDescription = null,
                tint = BonvoyTheme.brandColor(brandCode = item.brandCode).icon,
                modifier = Modifier.size(24.dp)
        )
        Text(
                text = stringResource(id = item.textResource),
                type = Text.Type.SUB_TITLE,
                textSize = Text.Size.SMALL,
                modifier = Modifier.padding(start = generalDimens.space_large)
        )
    }
}

@Preview
@Composable
fun CustomBrandInfoDialogViewPreview() {
    BonvoyTheme {
        Column {
            CustomBrandInfoDialogViewContent(
                    CustomBrandInfoState(
                            headerTextResource = R.string.SONDER_HEADER,
                            subheaderTextResource = R.string.SONDER_SUB_HEADER,
                            brandFeatureItems = listOf(
                                    CustomBrandInfoFeatureItem(
                                            R.drawable.ic_identification_10, R.string.SONDER_BODY_1, "lc"
                                    ),
                                    CustomBrandInfoFeatureItem(
                                            R.drawable.ic_free_night_certificates_10,
                                            R.string.SONDER_BODY_2,
                                            "lc"
                                    ),
                                    CustomBrandInfoFeatureItem(
                                            R.drawable.ic_room_ready_10, R.string.SONDER_BODY_3,
                                            "lc"
                                    )
                            )
                    ), {}, {})
        }
    }

}