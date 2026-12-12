package com.marriott.mrt.v10.features.trips.sub_features.reservation_details.view

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.snapping.SnapPosition
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PageSize
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_components.composables.Card
import com.marriott.mrt.bonvoy_components.composables.CarouselIndicator
import com.marriott.mrt.bonvoy_components.composables.CollapsibleHeaderLayout
import com.marriott.mrt.bonvoy_components.composables.Divider
import com.marriott.mrt.bonvoy_components.composables.ExpandableText
import com.marriott.mrt.bonvoy_components.composables.InlineMessage
import com.marriott.mrt.bonvoy_components.composables.ListLink
import com.marriott.mrt.bonvoy_components.composables.SkeletonLoader
import com.marriott.mrt.bonvoy_components.composables.Text
import com.marriott.mrt.bonvoy_components.composables.TextButton
import com.marriott.mrt.bonvoy_components.dynamic_image.DynamicImage
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.colors
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.generalDimens
import com.marriott.mrt.bonvoy_components.theme.brand.brandColor
import com.marriott.mrt.v10.features.trips.common.BrandContentTileItem
import com.marriott.mrt.v10.features.trips.sub_features.reservation_details.adapter_model.ReservationDetailsBasicInfoItem
import com.marriott.mrt.v10.features.trips.sub_features.reservation_details.adapter_model.ReservationDetailsChannelRestrictionItem
import com.marriott.mrt.v10.features.trips.sub_features.reservation_details.adapter_model.ReservationDetailsLinksItemTypes
import com.marriott.mrt.v10.features.trips.sub_features.reservation_details.adapter_model.ReservationDetailsModifyCancelSectionItem
import com.marriott.mrt.v10.features.trips.sub_features.reservation_details.adapter_model.ReservationDetailsPaymentInformationListItem
import com.marriott.mrt.v10.features.trips.sub_features.reservation_details.adapter_model.ReservationDetailsRoomDetailsItem
import com.marriott.mrt.v10.features.trips.sub_features.reservation_details.view_model.ReservationDetailsState
import com.marriott.mrt.v10.features.trips.sub_features.reservation_details.view_model.ReservationDetailsViewModel
import com.marriott.mrt.v10.ui.common.recycler_view.adapter_model.RoomGalleryTileComposeItem
import com.marriott.mrt.v10.ui.common.recycler_view.adapter_model.SkeletonLoaderItem
import com.marriott.mrt.v10.ui.common.recycler_view.adapter_model.cobrand.CoBrandMarketingTileItem
import com.marriott.mrt.v10.ui.common.recycler_view.adapter_model.cobrand.CoBrandMarketingTileItemView
import com.marriott.mrt.v10.ui.common.views.MListExpandableView

@Composable
fun ReservationDetailsView(viewModel: ReservationDetailsViewModel) {
    val state by viewModel.viewState.observeAsState(initial = viewModel.buildInitialState())

    ReservationDetailsViewContent(
        state = state,
        onBackClicked = viewModel::onBackClicked,
        onGalleryImageClicked = viewModel::onGalleryImageClicked,
    )
}

@Composable
fun ReservationDetailsViewContent(
    state: ReservationDetailsState,
    onBackClicked: () -> Unit,
    onGalleryImageClicked: (RoomGalleryTileComposeItem) -> Unit,
) {
    CollapsibleHeaderLayout(
        title = stringResource(id = R.string.RESERVATION_DETAILS_TITLE),
        onLeftIconClicked = { onBackClicked() }) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(colors.contentBackground),
        ) {
            items(state.detailsList) { item ->
                when (item) {
                    is SkeletonLoaderItem -> ReservationDetailsSkeletonLoader()
                    is ReservationDetailsBasicInfoItem -> ReservationDetailsBasicInfoView(item)
                    is ReservationDetailsRoomDetailsItem -> ReservationDetailsRoomInfoView(item, onGalleryImageClicked)
                    is BrandContentTileItem -> ReservationDetailSMBView(item)
                    is CoBrandMarketingTileItem -> CoBrandMarketingTileItemView(
                        modifier = Modifier.padding(horizontal = generalDimens.space_xlarge),
                        item = item,
                        onClick = {
                            item.event(item)
                        }
                    )

                    is ReservationDetailsPaymentInformationListItem -> ReservationDetailsPaymentInfoListView(item)
                    is ReservationDetailsChannelRestrictionItem -> ReservationDetailsChannelRestrictionView(item)
                    is ReservationDetailsModifyCancelSectionItem -> ReservationDetailsCancelModifyView(item)
                    is MListExpandableView -> ReservationDetailsExpandableView(item)
                }
            }
        }
    }
}

@Composable
private fun ReservationDetailsChannelRestrictionView(
    item: ReservationDetailsChannelRestrictionItem,
) {
    InlineMessage(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = generalDimens.space_xlarge)
            .padding(vertical = generalDimens.space_large),
        headerText = item.headerText,
        bodyText = item.bodyText,
        headerStyle = BonvoyTheme.textStyles.textSubTitleSmall,
        bodyStyle = BonvoyTheme.textStyles.textBodyXSmall,
        icon = {
            Icon(
                painter = painterResource(R.drawable.ic_alert_10),
                contentDescription = null,
                tint = colors.iconDefault,
                modifier = Modifier.size(generalDimens.chip_default_icon_size),
            )
        },
    )
}

@Composable
private fun ReservationDetailsExpandableView(item: MListExpandableView) {
    val vis by item.moreLessVisibility.observeAsState()
    Column(
        Modifier
            .fillMaxSize()
            .background(colorResource(id = item.colorBackground))
            .padding(
                top = dimensionResource(id = item.paddingTop),
                bottom = dimensionResource(id = item.paddingBottom),
                start = dimensionResource(id = item.paddingLeft),
                end = dimensionResource(id = item.paddingRight),
            )
    ) {
        Text(
            text = item.title,
            type = Text.Type.SUB_TITLE,
            textSize = Text.Size.LARGE,
            modifier = Modifier.padding(bottom = generalDimens.space_demi_large),
        )
        if (item.subtitle.isNullOrEmpty().not()) {
            Text(
                text = item.subtitle,
                type = Text.Type.BODY,
                textSize = Text.Size.SMALL,
                modifier = Modifier.padding(bottom = generalDimens.space_small),
            )
        }
        if (item.description.isNotEmpty()) {
            ExpandableText(
                bodyText = item.description,
                bodyStyle = BonvoyTheme.textStyles.textBodySmall,
                collapsedLineCount = item.maxLines,
                actionTextCollapsed = stringResource(id = R.string.MENU_OPTION_MORE),
                actionTextExpanded = stringResource(id = R.string.MENU_OPTION_LESS),
                actionTextStyle = BonvoyTheme.textStyles.textSubTitleSmall,
                boldUnderline = true,
            )
        }
        if (vis == true) {
            Divider(
                Modifier
                    .height(2.dp)
                    .padding(top = 2.dp),
            )
        }
    }
}

@Composable
private fun ReservationDetailsCancelModifyView(item: ReservationDetailsModifyCancelSectionItem) {
    Divider(Modifier.height(8.dp))
    Column(
        Modifier
            .fillMaxSize()
            .padding(horizontal = generalDimens.space_xlarge)
            .padding(bottom = generalDimens.space_large),
    ) {
        item.modifyCancelPolicyItem?.let { mcpItem ->
            val vis by mcpItem.moreLessVisibility.observeAsState()
            Column(
                Modifier
                    .fillMaxSize()
                    .background(colorResource(id = mcpItem.colorBackground))
                    .padding(
                        top = dimensionResource(id = mcpItem.paddingTop),
                        bottom = dimensionResource(id = mcpItem.paddingBottom),
                        start = dimensionResource(id = mcpItem.paddingLeft),
                        end = dimensionResource(id = mcpItem.paddingRight),
                    )
            ) {
                Text(
                    text = mcpItem.title,
                    type = Text.Type.SUB_TITLE,
                    textSize = Text.Size.LARGE,
                    modifier = Modifier.padding(bottom = generalDimens.space_demi_large)
                )
                if (mcpItem.subtitle.isNullOrEmpty().not()) {
                    Text(
                        text = mcpItem.subtitle,
                        type = Text.Type.BODY,
                        textSize = Text.Size.SMALL,
                        modifier = Modifier.padding(bottom = generalDimens.space_small)
                    )
                }
                if (mcpItem.description.isNotEmpty()) {
                    ExpandableText(
                        bodyText = mcpItem.description,
                        bodyStyle = BonvoyTheme.textStyles.textBodySmall,
                        collapsedLineCount = mcpItem.maxLines,
                        actionTextCollapsed = stringResource(id = R.string.MENU_OPTION_MORE),
                        actionTextExpanded = stringResource(id = R.string.MENU_OPTION_LESS),
                        actionTextStyle = BonvoyTheme.textStyles.textSubTitleSmall,
                        boldUnderline = true
                    )
                }
                if (vis == true) {
                    Divider(
                        Modifier
                            .height(2.dp)
                            .padding(top = 2.dp)
                    )
                }
            }
        }
        val iconTint = item.brandCode?.let { BonvoyTheme.brandColor(it).icon } ?: LocalContentColor.current
        if (item.canBookAnotherRoom) {
            ListLink(
                header1 = stringResource(id = R.string.RESERVATION_BOOK_ANOTHER_ROOM_TITLE),
                type = ListLink.Type.SMALL,
                startImage = { Icon(painter = painterResource(id = R.drawable.ic_add), null, tint = iconTint) },
                endImage = {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_arrow_right_10), null
                    )
                },
                modifier = Modifier.padding(vertical = 11.dp)
            ) {
                item.actions.onModifyCancelSectionItemClicked(
                    ReservationDetailsLinksItemTypes.BOOK_ANOTHER_ROOM
                )
            }
        }
        if (item.isModifiable) {
            if (item.canBookAnotherRoom) {
                Divider()
            }
            ListLink(
                header1 = stringResource(id = R.string.MODIFY_RESERVATION_BUTTON_TITLE),
                type = ListLink.Type.SMALL,
                innerPadding = PaddingValues(vertical = 11.dp),
                startImage = {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_edit_10),
                        contentDescription = null,
                        tint = iconTint,
                    )
                },
                endImage = {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_arrow_right_10),
                        contentDescription = null,
                    )
                }
            ) {
                item.actions.onModifyCancelSectionItemClicked(
                    ReservationDetailsLinksItemTypes.MODIFY_RESERVATION
                )
            }
        }
        if (item.isCancellable) {
            if (item.canBookAnotherRoom || item.isModifiable) {
                Divider()
            }
            ListLink(
                header1 = stringResource(id = R.string.CANCEL_RESERVATION_BUTTON_TITLE),
                type = ListLink.Type.SMALL,
                innerPadding = PaddingValues(vertical = 11.dp),
                startImage = {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_delete_10),
                        contentDescription = null,
                        tint = iconTint,
                    )
                },
                endImage = {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_arrow_right_10),
                        contentDescription = null,
                    )
                }
            ) {
                item.actions.onModifyCancelSectionItemClicked(
                    ReservationDetailsLinksItemTypes.CANCEL_RESERVATION
                )
            }
        }
    }
}

@Composable
private fun ReservationDetailsPaymentInfoListView(
    item: ReservationDetailsPaymentInformationListItem
) {
    Divider(Modifier.height(8.dp))
    Column(
        Modifier
            .fillMaxSize()
            .padding(
                horizontal = generalDimens.space_xlarge,
                vertical = generalDimens.space_xlarge,
            )
    ) {
        Text(
            text = stringResource(id = R.string.PAYMENT_INFORMATION_LABEL),
            type = Text.Type.SUB_TITLE,
            textSize = Text.Size.LARGE,
        )
        item.totalPriceItem?.let { totalPriceItem ->
            if (totalPriceItem.isDividerVisible) {
                Divider(Modifier.padding(top = generalDimens.space_large))
            }
            if (totalPriceItem.pointsBeforeDiscount.isNullOrEmpty().not()) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    Text(
                        text = totalPriceItem.pointsBeforeDiscount,
                        type = Text.Type.BODY,
                        textSize = Text.Size.SMALL,
                        colorType = Text.ColorType.ALTERNATE,
                        textDecoration = TextDecoration.LineThrough,
                        modifier = Modifier.padding(top = generalDimens.space_medium),
                    )
                }
            } else {
                Spacer(Modifier.height(generalDimens.space_large))
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(
                    text = totalPriceItem.description,
                    type = Text.Type.SUB_TITLE,
                    textSize = Text.Size.MEDIUM,
                )
                Text(
                    text = totalPriceItem.amount,
                    type = Text.Type.SUB_TITLE,
                    textSize = Text.Size.MEDIUM,
                )
            }
        }
        item.description?.let {
            Text(
                text = item.description,
                type = Text.Type.BODY,
                textSize = Text.Size.X_SMALL,
                modifier = Modifier.padding(top = 12.dp),
            )
        }
        val iconTint = item.brandCode?.let { BonvoyTheme.brandColor(it).icon } ?: LocalContentColor.current
        if (item.isSummaryDisplayed) {
            ListLink(
                type = ListLink.Type.SMALL,
                header1 = stringResource(id = R.string.STAY_FOLIO_TEXT_SUMMARY_OF_CHARGES),
                startImage = {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_list_view_alt_10),
                        contentDescription = null,
                        tint = iconTint,
                    )
                },
                endImage = {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_arrow_right_10),
                        contentDescription = null,
                        modifier = Modifier.padding(end = generalDimens.space_medium)
                    )
                },
                horizontalDivider = true
            ) {
                item.actions.onSummaryOfChargesClicked()
            }
        }
        ListLink(
            type = ListLink.Type.SMALL,
            header1 = item.cardNickname,
            startImage = {
                Icon(
                    painter = painterResource(id = R.drawable.ic_key_station_10),
                    contentDescription = null,
                    tint = iconTint,
                )
            },
            endImage = if (item.isPaymentModifiable) {
                {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_arrow_right_10),
                        contentDescription = null,
                        modifier = Modifier.padding(end = generalDimens.space_medium),
                    )
                }
            } else null,
            onClick = if (item.isPaymentModifiable) {
                item.actions::onPaymentInfoClicked
            } else null
        )
        Text(
            text = item.cardNumber,
            type = Text.Type.BODY,
            textSize = Text.Size.SMALL,
            colorType = Text.ColorType.ALTERNATE,
            modifier = Modifier.padding(start = 40.dp, top = generalDimens.space_medium),
        )
    }
}

@Composable
private fun ReservationDetailSMBView(item: BrandContentTileItem) {
    val topMargin = with(LocalDensity.current) { item.marginTop.toDp() }
    Divider(Modifier.height(8.dp))
    Column(
        Modifier
            .fillMaxWidth()
            .padding(horizontal = generalDimens.space_xlarge)
    ) {
        Row(
            Modifier
                .fillMaxWidth()
                .padding(top = topMargin)
                .clickable {
                    item.action(item)
                }
        ) {
            DynamicImage(
                url = item.imageUrl,
                loadingDrawable = R.drawable.bg_shimmer_gradient,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(72.dp)
                    .clip(RoundedCornerShape(generalDimens.border_radius_m))
            )
            Column(
                Modifier.padding(
                    start = generalDimens.space_large, end = generalDimens.space_medium
                )
            ) {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = item.headlineText,
                        type = Text.Type.BUTTON,
                        textSize = Text.Size.SMALL,
                        maxLines = 1
                    )
                    Icon(
                        painter = painterResource(id = R.drawable.ic_arrow_right_10),
                        contentDescription = null,
                        modifier = Modifier.size(generalDimens.space_large)
                    )
                }
                Text(
                    text = item.bodyText,
                    type = Text.Type.BODY,
                    textSize = Text.Size.SMALL,
                    modifier = Modifier.padding(top = generalDimens.space_small)
                )
            }
        }
        Divider(Modifier.padding(top = topMargin))
    }
}

@Composable
private fun ReservationDetailsRoomInfoView(
    item: ReservationDetailsRoomDetailsItem,
    onGalleryImageClicked: (RoomGalleryTileComposeItem) -> Unit,
) {
    val pagerState = rememberPagerState(pageCount = item.galleryItems::size)
    Card(
        type = Card.Type.TYPE_1,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = generalDimens.space_xlarge)
            .padding(
                top = generalDimens.space_medium,
                bottom = generalDimens.space_xlarge,
            )
    ) {
        if (item.galleryItems.isNotEmpty()) {
            Box(Modifier.aspectRatio(2.35f)) {
                HorizontalPager(
                    state = pagerState,
                    pageSize = PageSize.Fill,
                    snapPosition = SnapPosition.Start,
                    beyondViewportPageCount = 2,
                ) { page ->
                    val galleryItem = item.galleryItems[page]
                    DynamicImage(
                        url = galleryItem.imageURL,
                        contentDescription = galleryItem.contentDescription(),
                        loadingDrawable = R.drawable.ic_gray_loading,
                        errorDrawable = R.drawable.default_image_blank_10,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxSize()
                            .clickable(onClick = { onGalleryImageClicked(galleryItem) }),
                    )
                }
                CarouselIndicator(
                    itemCount = item.galleryItems.size,
                    maximumIndicatorCount = 5,
                    pagerState = pagerState,
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = generalDimens.space_large),
                )
            }
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .clickable {
                        item.action.onRoomDetailsClicked(item.confirmationNumber)
                    },
            ) {
                item.roomDescription?.let {
                    Text(
                        text = item.roomDescription,
                        type = Text.Type.SUB_TITLE,
                        textSize = Text.Size.MEDIUM,
                        modifier = Modifier
                            .padding(horizontal = generalDimens.space_demi_xlarge)
                            .padding(top = generalDimens.space_large),
                        maxLines = 2,
                    )
                } ?: Column {
                    SkeletonLoader(
                        Modifier
                            .padding(
                                start = generalDimens.space_demi_xlarge,
                                top = generalDimens.space_large,
                            )
                            .size(200.dp, 10.dp)
                            .clip(RoundedCornerShape(generalDimens.border_radius_sm))
                    )
                    SkeletonLoader(
                        Modifier
                            .padding(
                                start = generalDimens.space_demi_xlarge,
                                top = generalDimens.space_large
                            )
                            .size(115.dp, 10.dp)
                            .clip(RoundedCornerShape(generalDimens.border_radius_sm))
                    )
                }
                TextButton(
                    label = stringResource(id = R.string.ROOM_DETAILS_HEADER),
                    rightIcon = R.drawable.ic_arrow_right_10,
                    modifier = Modifier.padding(
                        start = 20.dp,
                        top = 6.dp,
                        bottom = generalDimens.space_demi_large,
                    )
                ) {
                    item.action.onRoomDetailsClicked(item.confirmationNumber)
                }
            }
        }
    }
}

@Composable
private fun ReservationDetailsBasicInfoView(item: ReservationDetailsBasicInfoItem) {
    Column(
        Modifier
            .fillMaxSize()
            .padding(
                horizontal = generalDimens.space_xlarge,
                vertical = generalDimens.space_demi_large
            )
    ) {
        Text(
            text = stringResource(
                R.string.CONFIRMATION_NUMBER_SHORT_FORMAT, item.confirmationNumber
            ),
            type = Text.Type.OVERLINE,
            textSize = Text.Size.MEDIUM
        )
        item.hotelName?.let {
            Text(
                text = item.hotelName,
                type = Text.Type.BODY,
                textSize = Text.Size.MEDIUM,
                modifier = Modifier.padding(top = generalDimens.space_large)
            )
        } ?: SkeletonLoader(
            modifier = Modifier
                .size(200.dp, 12.dp)
                .clip(RoundedCornerShape(generalDimens.border_radius_sm))
        )
        item.dates?.let {
            Text(
                text = item.dates,
                type = Text.Type.BODY,
                textSize = Text.Size.SMALL,
                modifier = Modifier.padding(top = generalDimens.space_small)
            )
        } ?: SkeletonLoader(
            modifier = Modifier
                .size(156.dp, 8.dp)
                .clip(RoundedCornerShape(generalDimens.border_radius_sm))
        )
        item.roomAndGuests?.let {
            Text(
                text = item.roomAndGuests,
                type = Text.Type.BODY,
                textSize = Text.Size.SMALL,
                modifier = Modifier.padding(top = generalDimens.space_small)
            )
        } ?: SkeletonLoader(
            modifier = Modifier
                .size(156.dp, 8.dp)
                .clip(RoundedCornerShape(generalDimens.border_radius_sm))
        )
    }
}

@Composable
private fun ReservationDetailsSkeletonLoader() {
    Column(
        Modifier
            .fillMaxSize()
            .padding(
                vertical = generalDimens.space_large,
                horizontal = generalDimens.space_xlarge
            )
    ) {
        Row(
            Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Start
        ) {
            SkeletonLoader(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(generalDimens.border_radius_xs))
            )
            SkeletonLoader(
                modifier = Modifier
                    .padding(
                        start = generalDimens.space_large,
                        top = generalDimens.space_medium
                    )
                    .size(156.dp, 8.dp)
                    .clip(RoundedCornerShape(generalDimens.border_radius_xs))
            )
        }
        SkeletonLoader(
            modifier = Modifier
                .padding(top = 35.dp)
                .size(78.dp, 8.dp)
                .clip(RoundedCornerShape(generalDimens.border_radius_xs))
        )
        SkeletonLoader(
            modifier = Modifier
                .padding(top = 28.dp)
                .size(156.dp, 8.dp)
                .clip(RoundedCornerShape(generalDimens.border_radius_xs))
        )
        Divider(Modifier.padding(top = 27.dp))
        SkeletonLoader(
            modifier = Modifier
                .padding(top = 20.dp)
                .size(78.dp, 8.dp)
                .clip(RoundedCornerShape(generalDimens.border_radius_xs))
        )
        SkeletonLoader(
            modifier = Modifier
                .padding(top = 28.dp)
                .size(156.dp, 8.dp)
                .clip(RoundedCornerShape(generalDimens.border_radius_xs))
        )
        SkeletonLoader(
            modifier = Modifier
                .padding(top = 34.dp)
                .size(156.dp, 8.dp)
                .clip(RoundedCornerShape(generalDimens.border_radius_xs))
        )
        SkeletonLoader(
            modifier = Modifier
                .padding(top = 34.dp)
                .size(156.dp, 8.dp)
                .clip(RoundedCornerShape(generalDimens.border_radius_xs))
        )
        Divider(Modifier.padding(top = 26.dp))
        SkeletonLoader(
            modifier = Modifier
                .padding(top = 23.dp)
                .size(233.dp, 8.dp)
                .clip(RoundedCornerShape(generalDimens.border_radius_xs))
        )
        SkeletonLoader(
            modifier = Modifier
                .padding(top = 20.dp)
                .size(156.dp, 8.dp)
                .clip(RoundedCornerShape(generalDimens.border_radius_xs))
        )
        SkeletonLoader(
            modifier = Modifier
                .padding(top = 12.dp)
                .size(156.dp, 8.dp)
                .clip(RoundedCornerShape(generalDimens.border_radius_xs))
        )
        SkeletonLoader(
            modifier = Modifier
                .padding(top = 12.dp)
                .size(156.dp, 8.dp)
                .clip(RoundedCornerShape(generalDimens.border_radius_xs))
        )
        Divider(Modifier.padding(top = 24.dp))
        SkeletonLoader(
            modifier = Modifier
                .padding(top = 24.dp)
                .size(233.dp, 8.dp)
                .clip(RoundedCornerShape(generalDimens.border_radius_xs))
        )
        SkeletonLoader(
            modifier = Modifier
                .padding(top = 20.dp)
                .size(156.dp, 8.dp)
                .clip(RoundedCornerShape(generalDimens.border_radius_xs))
        )
        SkeletonLoader(
            modifier = Modifier
                .padding(top = 12.dp)
                .size(156.dp, 8.dp)
                .clip(RoundedCornerShape(generalDimens.border_radius_xs))
        )
        SkeletonLoader(
            modifier = Modifier
                .padding(top = 12.dp)
                .size(156.dp, 8.dp)
                .clip(RoundedCornerShape(generalDimens.border_radius_xs))
        )
        Divider(Modifier.padding(top = 24.dp))
        SkeletonLoader(
            modifier = Modifier
                .padding(top = 24.dp)
                .size(233.dp, 8.dp)
                .clip(RoundedCornerShape(generalDimens.border_radius_xs))
        )
        SkeletonLoader(
            modifier = Modifier
                .padding(top = 20.dp)
                .size(156.dp, 8.dp)
                .clip(RoundedCornerShape(generalDimens.border_radius_xs))
        )
        SkeletonLoader(
            modifier = Modifier
                .padding(top = 12.dp)
                .size(156.dp, 8.dp)
                .clip(RoundedCornerShape(generalDimens.border_radius_xs))
        )
        SkeletonLoader(
            modifier = Modifier
                .padding(top = 12.dp)
                .size(156.dp, 8.dp)
                .clip(RoundedCornerShape(generalDimens.border_radius_xs))
        )
        Divider(Modifier.padding(top = 24.dp))
    }
}

@Preview
@Composable
fun ReservationDetailsViewPreview() {
    BonvoyTheme {
        Column(Modifier.fillMaxSize()) {
            ReservationDetailsViewContent(
                state = ReservationDetailsState(
                    detailsList = listOf(
                        SkeletonLoaderItem(
                            R.layout.trips_item_reservation_details_view_10
                        )
                    )
                ),
                onBackClicked = {},
                onGalleryImageClicked = {},
            )
        }
    }
}