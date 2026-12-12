package com.marriott.mrt.v10.features.trips.sub_features.service_requests.view

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_components.composables.Card
import com.marriott.mrt.bonvoy_components.composables.CollapsibleHeaderLayout
import com.marriott.mrt.bonvoy_components.composables.Divider
import com.marriott.mrt.bonvoy_components.composables.ListLink
import com.marriott.mrt.bonvoy_components.composables.SkeletonLoader
import com.marriott.mrt.bonvoy_components.composables.Text
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.colors
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.generalDimens
import com.marriott.mrt.bonvoy_components.theme.brand.brandColor
import com.marriott.mrt.core.extensions.getOrFalse
import com.marriott.mrt.v10.features.trips.common.adapter_model.MenuListItem
import com.marriott.mrt.v10.features.trips.common.adapter_model.ServiceRequestSkeletonLoaderItem
import com.marriott.mrt.v10.features.trips.common.adapter_model.ServiceRequestsHeaderTileItem
import com.marriott.mrt.v10.features.trips.common.adapter_model.ServiceRequestsMainServiceTileItem
import com.marriott.mrt.v10.features.trips.sub_features.service_requests.view_model.ServiceRequestState
import com.marriott.mrt.v10.features.trips.sub_features.service_requests.view_model.ServiceRequestsViewModel
import com.marriott.mrt.v10.features.trips.sub_features.service_requests.view_model.adapter_model.ServiceRequestsMyRequestTileItem

@Composable
fun ServiceRequestsView(viewModel: ServiceRequestsViewModel) {
    val state by viewModel.viewState.observeAsState(initial = viewModel.buildInitialState())

    ServiceRequestsViewContent(state = state, viewModel::navigateBack)
}

@Composable
fun ServiceRequestsViewContent(state: ServiceRequestState, onBackClicked: () -> Unit) {
    val listState = rememberLazyListState()

    LaunchedEffect(state.serviceRequestItems) {
        listState.scrollToItem(0)
    }

    CollapsibleHeaderLayout(
            title = stringResource(id = R.string.SERVICE_REQUESTS_TITLE),
            onLeftIconClicked = { onBackClicked() }) {
        LazyColumn(state = listState,
                modifier = Modifier
                        .fillMaxSize()
                        .background(colors.contentBackground)
        ) {
            items(state.serviceRequestItems) { item ->
                when (item) {
                    is ServiceRequestsMainServiceTileItem -> MainServiceTileItemView(item = item)
                    is ServiceRequestsMyRequestTileItem -> MyRequestTileItemView(item)
                    is ServiceRequestSkeletonLoaderItem -> ServiceRequestsSkeletonView()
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

                    is MenuListItem -> ServiceRequestMenuListItemView(item)

                }
            }
        }
    }
}

@Composable
fun MainServiceTileItemView(item: ServiceRequestsMainServiceTileItem) {
    Card(
            type = Card.Type.TYPE_2,
            modifier = Modifier
                    .fillMaxWidth()
                    .background(colors.contentBackground)
                    .padding(horizontal = generalDimens.space_xlarge)
                    .padding(top = generalDimens.space_demi_xlarge),
            onClick = item.onItemClick
    ) {
        Row(
                Modifier
                        .height(60.dp)
                        .fillMaxWidth()
                        .padding(
                                start = 19.dp,
                                end = generalDimens.space_large
                        ),
                verticalAlignment = Alignment.CenterVertically
        ) {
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
            Text(
                    text = stringResource(id = item.titleResourceId),
                    type = Text.Type.SUB_TITLE,
                    textSize = Text.Size.LARGE,
                    modifier = Modifier.padding(start = 19.dp)
            )

        }
    }
}

@Composable
private fun MyRequestTileItemView(item: ServiceRequestsMyRequestTileItem) {
    Column(
            Modifier
                    .fillMaxWidth()
                    .padding(horizontal = generalDimens.space_xlarge)
                    .padding(top = generalDimens.space_xlarge, bottom = generalDimens.space_medium)
    ) {
        Divider()
        ListLink(
                type = ListLink.Type.LARGE,
                header1 = stringResource(id = R.string.STAY_SERVICES_REQUEST_STATUS_TITLE),
                showMarker = item.showBadgeIcon,
                horizontalDivider = true,
                endImage = {
                    Icon(
                            painterResource(id = R.drawable.ic_arrow_right_10), null
                    )
                })
        {
            item.onItemClick()
        }
    }
}

@Composable
private fun ServiceRequestMenuListItemView(item: MenuListItem) {
    val iconTint = item.brandCodeForIcon?.let {
        BonvoyTheme.brandColor(
                item.brandCodeForIcon
        ).icon
    } ?: colors.iconDefault
    ListLink(type = ListLink.Type.LARGE,
             header1 = item.title,
             startImage = item.iconResourceId?.let {
                 {
                     Icon(
                             painterResource(
                                     id = item.iconResourceId
                             ),
                             contentDescription = null,
                             tint = iconTint
                     )
                 }
             },
             endImage = {
                 Icon(
                         painterResource(
                                 id = item.endIconResourceId
                         ),
                         contentDescription = null,
                         tint = colors.iconDefault
                 )
             },
             horizontalDivider = item.showDividerLD.value.getOrFalse(),
             modifier = Modifier.fillMaxWidth().padding(horizontal = generalDimens.space_xlarge)
    ) {
        item.onItemClick()
    }
}

@Composable
private fun ServiceRequestsSkeletonView() {
    MainServiceTileItemSkeleton()
    ServiceHeaderTileItemSkeleton()
    repeat(4) {
        ServiceTileItemSkeleton()
    }
    ServiceHeaderTileItemSkeleton()
    repeat(7) {
        ServiceTileItemSkeleton()
    }
}

@Composable
private fun MainServiceTileItemSkeleton() {
    Card(
            type = Card.Type.TYPE_2, modifier = Modifier
            .fillMaxWidth()
            .background(colors.contentBackground)
            .padding(horizontal = generalDimens.space_xlarge)
            .padding(
                    top = generalDimens.space_xlarge,
                    bottom = generalDimens.space_small
            )
    ) {
        Row(
                Modifier
                        .height(60.dp)
                        .fillMaxWidth()
                        .padding(
                                start = generalDimens.space_large,
                                end = generalDimens.space_demi_xlarge
                        )
                        .padding(vertical = 18.dp),
                verticalAlignment = Alignment.CenterVertically
        ) {
            SkeletonLoader(
                    Modifier
                            .clip(
                                    RoundedCornerShape(
                                            generalDimens.border_radius_lg
                                    )
                            )
                            .size(generalDimens.space_demi_xlarge)

            )
            SkeletonLoader(
                    Modifier
                            .fillMaxWidth()
                            .height(generalDimens.space_medium)
                            .padding(start = generalDimens.space_large)
                            .clip(
                                    RoundedCornerShape(
                                            generalDimens.border_radius_sm
                                    )
                            )
            )
        }
    }
}

@Composable
private fun ServiceHeaderTileItemSkeleton() {
    Row(
            Modifier
                    .fillMaxWidth()
                    .background(colors.contentBackground)
                    .padding(
                            start = generalDimens.space_xlarge,
                            top = generalDimens.space_xlarge,
                            bottom = 10.dp
                    ),
            verticalAlignment = Alignment.CenterVertically
    ) {
        SkeletonLoader(
                Modifier
                        .fillMaxWidth(.45f)
                        .height(
                                generalDimens.space_medium
                        )
                        .clip(
                                RoundedCornerShape(
                                        generalDimens.border_radius_sm
                                )
                        )
        )
    }
}

@Composable
private fun ServiceTileItemSkeleton() {
    Row(
            Modifier
                    .fillMaxWidth()
                    .background(colors.contentBackground)
                    .padding(
                            start = generalDimens.space_xlarge,
                            end = generalDimens.space_xxlarge,
                            top = generalDimens.space_medium,
                            bottom = 18.dp
                    ),
            verticalAlignment = Alignment.CenterVertically
    ) {
        SkeletonLoader(
                Modifier
                        .clip(
                                RoundedCornerShape(
                                        generalDimens.border_radius_lg
                                )
                        )
                        .size(generalDimens.space_demi_xlarge)

        )
        SkeletonLoader(
                Modifier
                        .fillMaxWidth()
                        .height(generalDimens.space_medium)
                        .padding(start = generalDimens.space_large)
                        .clip(
                                RoundedCornerShape(
                                        generalDimens.border_radius_sm
                                )
                        )
        )
    }
}

@Preview
@Composable
fun ServiceRequestsViewPreview() {
    BonvoyTheme {
        Column(Modifier.fillMaxSize()) {
            ServiceRequestsViewContent(state = ServiceRequestState(), {})
        }
    }
}