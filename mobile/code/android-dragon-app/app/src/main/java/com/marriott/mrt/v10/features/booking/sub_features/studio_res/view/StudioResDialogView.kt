package com.marriott.mrt.v10.features.booking.sub_features.studio_res.view

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_components.composables.BottomSheet
import com.marriott.mrt.bonvoy_components.composables.Checkbox
import com.marriott.mrt.bonvoy_components.composables.Divider
import com.marriott.mrt.bonvoy_components.composables.PrimaryButton
import com.marriott.mrt.bonvoy_components.composables.Text
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.generalDimens
import com.marriott.mrt.v10.features.booking.adapter_model.BookingFeatureBulletTileItem
import com.marriott.mrt.v10.features.booking.sub_features.pet_policy.view.BookingFeatureBulletItemView
import com.marriott.mrt.v10.features.booking.sub_features.studio_res.view_model.StudioResState
import com.marriott.mrt.v10.features.booking.sub_features.studio_res.view_model.StudioResViewModel

@Composable
fun StudioResDialogView(viewModel: StudioResViewModel) {
    val state by viewModel.viewState.observeAsState(initial = viewModel.buildInitialState())

    StudioResDialogViewContent(
            state = state, onClickCheckbox = viewModel::onClickDoNotShowAgainCheckBox,
            onClickBack = viewModel::navigateUp
    )
}

@Composable
fun StudioResDialogViewContent(
        state: StudioResState, onClickCheckbox: () -> Unit, onClickBack: () -> Unit
) {
    BottomSheet(
            title = stringResource(id = state.headerText)
    ) {
        Column(
                Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState())
        ) {
            Text(
                    text = stringResource(id = R.string.STUDIO_RES_SUB_HEADER),
                    type = Text.Type.BODY,
                    textSize = Text.Size.SMALL,
                    modifier = Modifier
                            .padding(
                                    top = generalDimens.space_large,
                                    bottom = generalDimens.space_medium
                            )
                            .padding(horizontal = generalDimens.space_xlarge)
            )

            state.bulletItems.forEach {
                BookingFeatureBulletItemView(
                        item = it, modifier = Modifier.padding(
                        horizontal = generalDimens.space_xlarge
                )
                )
            }
        }
        Divider()
        Row(
                modifier = Modifier
                        .clickable {
                            onClickCheckbox()
                        }
                        .fillMaxWidth()
                        .padding(
                                horizontal = generalDimens.space_xlarge
                        ),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                    text = stringResource(id = R.string.STUDIO_RES_DONT_SHOW_SUB_HEADER),
                    type = Text.Type.BODY,
                    textSize = Text.Size.SMALL,
                    modifier = Modifier
                            .padding(end = generalDimens.space_large)
                            .padding(vertical = generalDimens.space_large)
            )
            Checkbox(
                    modifier = Modifier.size(generalDimens.space_large),
                    checked = state.isChecked
            ) {
                onClickCheckbox()
            }
        }
        PrimaryButton(
                label = stringResource(id = R.string.STUDIO_RES_THANKS_BUTTON),
                modifier = Modifier
                        .padding(horizontal = generalDimens.space_xlarge)
                        .padding(
                                bottom = 28.dp
                        )
        ) {
            onClickBack()
        }
    }
}

@Preview
@Composable
fun StudioResDialogPreview() {
    BonvoyTheme {
        Column {
            StudioResDialogViewContent(
                    state = StudioResState(
                            headerText = R.string.STUDIO_RES_HEADER, isChecked = false,
                            bulletItems = listOf(
                                    BookingFeatureBulletTileItem(
                                            "In-Studio kitchen: stove top and fridge included; BYO cookware, dishes and utensils"
                                    ),
                                    BookingFeatureBulletTileItem(
                                            "Front desk is only staffed during business hours; after hours check-in and assistance available after business hours"
                                    ),
                                    BookingFeatureBulletTileItem(
                                            "Weekly Housekeeping is available"
                                    ),
                                    BookingFeatureBulletTileItem(
                                            "On-site vending available for quick snacks and meals 24/7"
                                    )
                            )
                    ),
                    {},
                    {}
            )
        }
    }
}