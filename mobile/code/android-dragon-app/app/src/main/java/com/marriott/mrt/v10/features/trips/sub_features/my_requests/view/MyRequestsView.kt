package com.marriott.mrt.v10.features.trips.sub_features.my_requests.view

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_components.composables.CollapsibleHeaderLayout
import com.marriott.mrt.bonvoy_components.composables.Divider
import com.marriott.mrt.bonvoy_components.composables.Text
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.colors
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.generalDimens
import com.marriott.mrt.bonvoy_components.theme.brand.brandColor
import com.marriott.mrt.v10.features.trips.common.adapter_model.ServiceRequestsHeaderTileItem
import com.marriott.mrt.v10.features.trips.common.adapter_model.ServiceRequestsMainServiceTileItem
import com.marriott.mrt.v10.features.trips.sub_features.my_requests.view_model.MyRequestsState
import com.marriott.mrt.v10.features.trips.sub_features.my_requests.view_model.MyRequestsViewModel
import com.marriott.mrt.v10.features.trips.sub_features.my_requests.view_model.adapter_model.MyRequestServiceRequestTileItem
import com.marriott.mrt.v10.features.trips.sub_features.service_requests.view.MainServiceTileItemView

@Composable
fun MyRequestsView(viewModel: MyRequestsViewModel) {
    val state by viewModel.viewState.observeAsState(initial = viewModel.buildInitialState())

    MyRequestsViewContent(state, viewModel::navigateBack)
}

@Composable
fun MyRequestsViewContent(state: MyRequestsState, onClickBack: () -> Unit) {
    CollapsibleHeaderLayout(
            title = stringResource(id = R.string.STAY_SERVICES_REQUEST_STATUS_TITLE),
            onLeftIconClicked = { onClickBack() }
    ) {
        LazyColumn(
                modifier = Modifier
                        .fillMaxSize()
                        .background(colors.contentBackground)
                        .padding(bottom = generalDimens.space_demi_xlarge)
        ) {
            item {
                Text(
                        text = stringResource(id = R.string.STAY_SERVICES_REQUEST_DESC_LABEL),
                        type = Text.Type.SUB_TITLE, textSize = Text.Size.MEDIUM, modifier = Modifier
                        .padding(horizontal = generalDimens.space_xlarge)
                        .padding(
                                top = generalDimens.space_demi_xlarge,
                                bottom = generalDimens.space_medium
                        )
                )
            }
            items(state.myRequestsItem) { item ->
                when (item) {
                    is ServiceRequestsMainServiceTileItem -> MainServiceTileItemView(item = item)
                    is ServiceRequestsHeaderTileItem -> Text(
                            text = stringResource(id = item.sectionHeaderTitleText),
                            type = Text.Type.OVERLINE,
                            textSize = Text.Size.LARGE,
                            modifier = Modifier
                                    .padding(horizontal = generalDimens.space_xlarge)
                                    .padding(
                                            top = generalDimens.space_xlarge,
                                            bottom = generalDimens.space_large
                                    )
                    )

                    is MyRequestServiceRequestTileItem -> MyRequestServiceRequestItemView(
                            item = item
                    )
                }
            }
        }
    }
}

@Composable
private fun MyRequestServiceRequestItemView(item: MyRequestServiceRequestTileItem) {
    Row(
            Modifier
                    .fillMaxWidth()
                    .padding(horizontal = generalDimens.space_xlarge)
                    .padding(top = generalDimens.space_large)
    ) {
        item.iconResourceId?.let {
            val iconTint = item.brandCodeForIcon?.let {
                BonvoyTheme.brandColor(
                        item.brandCodeForIcon
                ).icon
            } ?: colors.iconDefault
            Icon(
                    painter = painterResource(id = item.iconResourceId),
                    contentDescription = null,
                    tint = iconTint
            )
        }
        Column(
                Modifier
                        .weight(1f)
                        .padding(start = 18.dp, top = 2.dp)) {
            Row(Modifier.fillMaxWidth()) {
                Text(
                        text = item.title,
                        type = Text.Type.SUB_TITLE,
                        textSize = Text.Size.LARGE,
                        modifier = Modifier.weight(1f).padding(end = 20.dp)
                )
                Text(
                        text = item.requestedDateTime,
                        type = Text.Type.BODY,
                        textSize = Text.Size.SMALL,
                        colorType = Text.ColorType.ALTERNATE,
                        maxLines = 1
                )
            }
            item.wakeUpCallDateTime?.let {
                Text(
                        text = it, type = Text.Type.BODY, textSize = Text.Size.SMALL,
                        modifier = Modifier.padding(top = generalDimens.space_small)
                )
            }
        }
    }
    Spacer(Modifier.height(18.dp))
    if (item.showDividerLD.value == true) {
        Divider()
    }
}

@Preview
@Composable
fun MyRequestsViewPreview() {
    BonvoyTheme {
        Column(Modifier.fillMaxSize()) {
            MyRequestsViewContent(state = MyRequestsState(), {})
        }
    }
}