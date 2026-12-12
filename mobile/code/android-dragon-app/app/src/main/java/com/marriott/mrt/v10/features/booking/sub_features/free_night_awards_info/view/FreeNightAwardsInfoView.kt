package com.marriott.mrt.v10.features.booking.sub_features.free_night_awards_info.view

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_components.composables.BottomSheet
import com.marriott.mrt.bonvoy_components.composables.Divider
import com.marriott.mrt.bonvoy_components.composables.SkeletonLoader
import com.marriott.mrt.bonvoy_components.composables.Text
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.colors
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.generalDimens
import com.marriott.mrt.v10.features.booking.sub_features.free_night_awards_info.view.adapter_model.FreeNightAwardInfoTileItem
import com.marriott.mrt.v10.features.booking.sub_features.free_night_awards_info.view_model.FreeNightAwardsInfoState
import com.marriott.mrt.v10.features.booking.sub_features.free_night_awards_info.view_model.FreeNightAwardsInfoViewModel

@Composable
fun FreeNightAwardsInfoView(viewModel: FreeNightAwardsInfoViewModel) {
    val state by viewModel.viewState.observeAsState(initial = viewModel.buildInitialState())

    FreeNightAwardsInfoViewContent(state = state, onCloseClick = viewModel::onBackClicked)
}

@Composable
fun FreeNightAwardsInfoViewContent(state: FreeNightAwardsInfoState, onCloseClick: () -> Unit) {
    BottomSheet(
        title = stringResource(id = R.string.REWARDS_FREE_NIGHT_AWARDS_TITLE),
        onDismiss = onCloseClick
    ) {
        Column(
            Modifier
                .verticalScroll(rememberScrollState())
                .padding(top = generalDimens.space_demi_xlarge)
                .padding(horizontal = generalDimens.space_xlarge),
            verticalArrangement = Arrangement.spacedBy(generalDimens.space_large)
        ) {
            state.infoSections?.let {
                state.infoSections.forEach { info ->
                    FreeNightAwardInfoTileItemView(info)
                }
            } ?: FreeNightAwardsSkeletonView()
            Text(
                text = stringResource(
                    R.string.REWARDS_FREE_NIGHT_AWARDS_TOP_OFF_INFO_NOTE,
                    state.fnaTopOffPoints.orEmpty()
                ),
                type = Text.Type.BODY,
                textSize = Text.Size.SMALL,
                colorType = Text.ColorType.ALTERNATE,
                modifier = Modifier.padding(bottom = 43.dp)
            )
        }
    }
}

@Composable
fun FreeNightAwardInfoTileItemView(info: FreeNightAwardInfoTileItem) {
    Row(
        Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.spacedBy(generalDimens.space_large)
    ) {
        Image(
            painter = painterResource(R.drawable.ic_free_night_certificates_10),
            contentDescription = null,
            colorFilter = ColorFilter.tint(colors.iconAction)
        )
        Column(
            modifier = Modifier
                .fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(generalDimens.space_medium),
            horizontalAlignment = Alignment.Start
        ) {
            info.awardTitle?.let {
                Text(
                    text = info.awardTitle,
                    type = Text.Type.SUB_TITLE,
                    textSize = Text.Size.MEDIUM
                )
            }
            info.expiry?.let {
                Text(
                    text = info.expiry,
                    type = Text.Type.BODY,
                    textSize = Text.Size.X_SMALL,
                    colorType = Text.ColorType.ALTERNATE
                )
            }
        }
    }
    Divider(Modifier.padding(top = 1.dp))
}

@Composable
fun FreeNightAwardsSkeletonView() {
    Row(
        Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Top
    ) {
        Image(
            painter = painterResource(R.drawable.ic_free_night_certificates_10),
            contentDescription = null,
            colorFilter = ColorFilter.tint(colors.iconAction)
        )
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = generalDimens.space_large),
            verticalArrangement = Arrangement.spacedBy(generalDimens.space_medium),
            horizontalAlignment = Alignment.Start
        ) {
            SkeletonLoader(
                Modifier
                    .fillMaxWidth(.71f)
                    .height(
                        generalDimens.space_demi_large
                    )
                    .clip(
                        RoundedCornerShape(
                            generalDimens.border_radius_card_default
                        )
                    )
            )
            SkeletonLoader(
                Modifier
                    .fillMaxWidth(.5f)
                    .height(generalDimens.space_medium)
                    .clip(
                        RoundedCornerShape(
                            generalDimens.border_radius_card_default
                        )
                    )
            )
        }
    }
    Divider(Modifier.padding(top = 1.dp))
}

@Preview
@Composable
fun FreeNightAwardsInfoViewPreview() {
    BonvoyTheme {
        Column {
            FreeNightAwardsInfoViewContent(state = FreeNightAwardsInfoState(fnaTopOffPoints = "25,000"), {})
        }
    }
}