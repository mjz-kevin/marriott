package com.marriott.mrt.v10.features.booking.sub_features.upsell.room_upgrade.view

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_components.composables.Divider
import com.marriott.mrt.bonvoy_components.composables.PrimaryButton
import com.marriott.mrt.bonvoy_components.composables.SkeletonLoader
import com.marriott.mrt.bonvoy_components.composables.Text
import com.marriott.mrt.bonvoy_components.composables.TextButton
import com.marriott.mrt.bonvoy_components.dynamic_image.DynamicImage
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.colors
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.generalDimens
import com.marriott.mrt.bonvoy_components.theme.MrtPreview
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.v10.core.persistence.models.reservation.RatePrice
import com.marriott.mrt.v10.core.persistence.models.upsell.RoomUpgradeModel
import com.marriott.mrt.v10.features.booking.sub_features.upsell.room_upgrade.view_model.RoomUpgradeState
import com.marriott.mrt.v10.features.booking.sub_features.upsell.room_upgrade.view_model.adapter_model.RoomUpgradeCardActions
import com.marriott.mrt.v10.features.booking.sub_features.upsell.room_upgrade.view_model.adapter_model.RoomUpgradeCardItem
import java.util.Locale

private const val CAROUSEL_TILE_WIDTH_FRACTION = 0.83f
private const val SKELETON_TITLE_WIDTH_FRACTION = 0.35f
private const val SKELETON_LINE_PRIMARY_WIDTH_FRACTION = 0.65f
private const val SKELETON_LINE_SECONDARY_WIDTH_FRACTION = 0.25f
private const val SKELETON_PRICE_WIDTH_FRACTION = 0.3f
private const val SKELETON_BUTTON_WIDTH_FRACTION = 0.28f
private val ROOM_UPGRADE_PREVIEW_WIDTH = 393.dp

/** Upsell room upgrade carousel with loading skeleton. */
@Composable
internal fun RoomUpgradeSection(
    roomUpgradeState: RoomUpgradeState,
) {
    val showContent = roomUpgradeState.upgradeCardListItems.isNotEmpty()
    val isLoading = roomUpgradeState.isLoading

    if (!showContent && !isLoading) return

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = generalDimens.space_large),
    ) {
        Divider(
            modifier = Modifier
                .padding(horizontal = generalDimens.space_xlarge)
                .then(
                    if (showContent) Modifier.padding(top = generalDimens.space_large) else Modifier,
                ),
        )

        when {
            isLoading -> RoomUpgradeSkeleton()
            showContent -> {
                Text(
                    text = stringResource(R.string.ROOM_UPGRADE_TITLE),
                    type = Text.Type.SUB_TITLE,
                    textSize = Text.Size.MEDIUM,
                    modifier = Modifier.padding(
                        start = generalDimens.space_xlarge,
                        top = generalDimens.space_xlarge,
                    ),
                )
                RoomUpgradeCarousel(
                    upgradeCardListItems = roomUpgradeState.upgradeCardListItems,
                )
            }
        }
    }
}

@Composable
private fun RoomUpgradeCarousel(
    upgradeCardListItems: List<RoomUpgradeCardItem>,
) {
    LazyRow(
        modifier = Modifier
            .fillMaxWidth()
            .padding(
                start = generalDimens.space_xlarge,
                end = generalDimens.space_demi_xlarge,
                top = generalDimens.space_small,
            ),
        horizontalArrangement = Arrangement.spacedBy(generalDimens.space_large),
        contentPadding = PaddingValues(top = generalDimens.space_medium),
    ) {
        itemsIndexed(
            items = upgradeCardListItems,
            key = { _, item -> item.getItemId() },
        ) { index, item ->
            RoomUpgradeCard(
                item = item,
                modifier = Modifier.fillParentMaxWidth(CAROUSEL_TILE_WIDTH_FRACTION),
            )
        }
    }
}

@Composable
private fun RoomUpgradeCardContainer(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    val shape = RoundedCornerShape(generalDimens.border_radius_card_default)
    Column(
        modifier = modifier
            .clip(shape)
            .background(colors.cardBackground)
            .border(
                width = generalDimens.border_width_thin,
                color = colors.cardBorderDefault,
                shape = shape,
            ),
        horizontalAlignment = Alignment.CenterHorizontally,
        content = content,
    )
}

@Composable
private fun RoomUpgradeCard(
    item: RoomUpgradeCardItem,
    modifier: Modifier
) {
    val roomDetailsHeader = stringResource(R.string.ROOM_DETAILS_HEADER)
    val cardState by item.viewState.observeAsState()
    val isProcessing = cardState?.isProcessing == true
    val roomDetailsIcon = R.drawable.ic_right_arrow_10

    RoomUpgradeCardContainer(
        modifier = modifier
            .padding(
                top = generalDimens.space_medium
            )
            .semantics { contentDescription = item.cardContentDescription },
    ) {
        RoomUpgradeCardImage(
            imageUrl = item.imageUrl,
            contentDescription = stringResource(R.string.EXPLORE_PHOTOS_TITLE),
            onImageClick = {
                item.onRoomUpgradeImageClicked()
            },
        )
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clickable {
                    item.onRoomUpgradeDetailsClicked()
                }
                .semantics { contentDescription = roomDetailsHeader },
        ) {
            Text(
                text = item.description,
                type = Text.Type.SUB_TITLE,
                textSize = Text.Size.MEDIUM,
                modifier = Modifier.padding(
                    start = generalDimens.space_large,
                    top = generalDimens.space_large,
                    end = generalDimens.space_large,
                ),
            )
            TextButton(
                label = roomDetailsHeader,
                rightIcon = roomDetailsIcon,
                modifier = Modifier.padding(
                    start = generalDimens.space_large,
                    top = generalDimens.space_medium,
                ),
                action = {
                    item.onRoomUpgradeDetailsClicked()
                },
            )
        }
        Divider(
            modifier = Modifier
                .padding(horizontal = generalDimens.space_large)
                .padding(top = generalDimens.space_large)
                .padding(
                    top = generalDimens.space_small,
                    bottom = generalDimens.space_medium,
                ),
            height = generalDimens.border_width_medium,
        )
        RoomUpgradeCardPriceRow(
            item = item,
            isProcessing = isProcessing,
        )
    }
}

@Composable
private fun RoomUpgradeCardPriceRow(
    item: RoomUpgradeCardItem,
    isProcessing: Boolean,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(enabled = !isProcessing) {
                item.onRoomUpgradeButtonClicked()
            }
            .padding(generalDimens.space_large),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Row(
            modifier = Modifier
                .weight(1f)
                .padding(end = generalDimens.space_medium)
                .padding(vertical = generalDimens.space_small),
            verticalAlignment = Alignment.Bottom,
        ) {
            Text(
                text = item.formattedRateDifference,
                type = Text.Type.PRICE,
                textSize = Text.Size.MEDIUM,
            )
            Text(
                text = item.formattedCurrencyDescription,
                type = Text.Type.LABEL,
                textSize = Text.Size.X_SMALL,
                colorType = Text.ColorType.ALTERNATE,
                modifier = Modifier.padding(start = generalDimens.space_small),
                maxLines = 1,
            )
        }
        PrimaryButton(
            modifier = Modifier
                .wrapContentWidth()
                .widthIn(max = 144.dp),
            label = stringResource(R.string.ROOM_UPGRADE_BUTTON_LABEL),
            type = PrimaryButton.Type.SMALL,
            isLoading = isProcessing,
            loadingText = stringResource(R.string.GENERAL_LOADING_BUTTON),
            onClick = { item.onRoomUpgradeButtonClicked() },
        )
    }
}

@Composable
private fun RoomUpgradeCardImage(
    imageUrl: String,
    contentDescription: String,
    onImageClick: () -> Unit,
) {
    val imageModifier = Modifier
        .fillMaxWidth()
        .height(148.dp)
        .clickable(onClick = onImageClick)

    if (LocalInspectionMode.current) {
        Image(
            painter = painterResource(R.drawable.mbop_default_01),
            contentDescription = contentDescription,
            modifier = imageModifier,
            contentScale = ContentScale.Crop,
        )
    } else {
        DynamicImage(
            url = imageUrl,
            contentDescription = contentDescription,
            modifier = imageModifier,
            errorDrawable = R.drawable.default_image_blank_10,
            contentScale = ContentScale.Crop,
        )
    }
}

@Composable
private fun RoomUpgradeSkeleton() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = generalDimens.space_demi_xlarge),
    ) {
        SkeletonLoader(
            modifier = Modifier
                .padding(
                    start = generalDimens.space_demi_xlarge,
                    top = generalDimens.space_xlarge,
                )
                .height(generalDimens.space_large)
                .fillMaxWidth(SKELETON_TITLE_WIDTH_FRACTION),
            cornerRadius = generalDimens.border_radius_sm,
        )
        RoomUpgradeCardContainer(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    horizontal = generalDimens.space_demi_xlarge,
                    vertical = generalDimens.space_large,
                ),
        ) {
            SkeletonLoader(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(148.dp),
            )
            SkeletonLoader(
                modifier = Modifier
                    .padding(
                        start = generalDimens.space_demi_xlarge,
                        top = generalDimens.space_demi_xlarge,
                    )
                    .fillMaxWidth(SKELETON_LINE_PRIMARY_WIDTH_FRACTION)
                    .height(generalDimens.space_medium),
                cornerRadius = generalDimens.border_radius_sm,
            )
            SkeletonLoader(
                modifier = Modifier
                    .padding(
                        start = generalDimens.space_demi_xlarge,
                        top = generalDimens.space_medium,
                        bottom = generalDimens.space_demi_xlarge,
                    )
                    .fillMaxWidth(SKELETON_LINE_SECONDARY_WIDTH_FRACTION)
                    .height(generalDimens.space_medium),
                cornerRadius = generalDimens.border_radius_sm,
            )
            Divider(modifier = Modifier.padding(horizontal = generalDimens.space_demi_xlarge))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(
                        horizontal = generalDimens.space_demi_xlarge,
                        vertical = generalDimens.space_large,
                    ),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                SkeletonLoader(
                    modifier = Modifier
                        .fillMaxWidth(SKELETON_PRICE_WIDTH_FRACTION)
                        .height(generalDimens.space_medium),
                    cornerRadius = generalDimens.border_radius_sm,
                )
                SkeletonLoader(
                    modifier = Modifier
                        .height(generalDimens.space_xlarge)
                        .fillMaxWidth(SKELETON_BUTTON_WIDTH_FRACTION),
                    cornerRadius = generalDimens.border_radius_card_default,
                )
            }
        }
    }
}

//Below Mrtpreview

@MrtPreview
@Composable
private fun RoomUpgradeSection_LoadingPreview() {
    BonvoyTheme {
        RoomUpgradeSectionPreviewHost {
            RoomUpgradeSection(
                roomUpgradeState = RoomUpgradeState(isLoading = true),
            )
        }
    }
}

@MrtPreview
@Composable
private fun RoomUpgradeSection_EmptyPreview() {
    BonvoyTheme {
        RoomUpgradeSectionPreviewHost {
            RoomUpgradeSection(roomUpgradeState = RoomUpgradeState())
            Text(
                text = "RoomUpgradeSection renders nothing when not loading and no cards",
                type = Text.Type.BODY,
                textSize = Text.Size.SMALL,
                modifier = Modifier.padding(generalDimens.space_xlarge),
            )
        }
    }
}

@MrtPreview
@Composable
private fun RoomUpgradeSection_SingleCardPreview() {
    BonvoyTheme {
        RoomUpgradeSectionPreviewHost {
            RoomUpgradeSection(
                roomUpgradeState = RoomUpgradeSectionPreviewData.createSingleCardState(),
            )
        }
    }
}

@MrtPreview
@Composable
private fun RoomUpgradeSection_MultiCardPreview() {
    BonvoyTheme {
        RoomUpgradeSectionPreviewHost {
            RoomUpgradeSection(
                roomUpgradeState = RoomUpgradeSectionPreviewData.createMultiCardState(),
            )
        }
    }
}

@Composable
private fun RoomUpgradeSectionPreviewHost(
    content: @Composable () -> Unit,
) {
    Column(
        modifier = Modifier
            .width(ROOM_UPGRADE_PREVIEW_WIDTH)
            .height(520.dp)
            .background(colors.contentBackground),
    ) {
        content()
    }
}

internal object RoomUpgradeSectionPreviewData {

    private const val HOTEL_IMAGE =
        "https://cache.marriott.com/content/dam/marriott-renditions/SHATJ/shatj-exterior-0024-hor-clsc.jpg"

    fun createSingleCardState() = RoomUpgradeState(
        upgradeCardListItems = listOf(
            createCardItem(
                description = "尊贵套房，1张特大床，城市景观",
                roomType = "PRSK",
                productId = "preview-room-upgrade-1",
                index = 0,
            ).apply { this.updateProcessingState(true) },
        ),
    )

    fun createMultiCardState() = RoomUpgradeState(
        upgradeCardListItems = listOf(
            createCardItem(
                description = "尊贵套房，1张特大床，城市景观",
                roomType = "PRSK",
                productId = "preview-room-upgrade-1",
                index = 0,
            ).apply { this.updateProcessingState(false) },
            createCardItem(
                description = "行政楼层客房，1张特大床",
                roomType = "CLBK",
                productId = "preview-room-upgrade-2",
                index = 1,
            ),
            createCardItem(
                description = "行政套房，2张双人床",
                roomType = "EXSD",
                productId = "preview-room-upgrade-3",
                index = 2,
            ).apply { this.updateProcessingState(true) },
        ),
    )

    private fun createCardItem(
        description: String,
        roomType: String,
        productId: String,
        index: Int,
        contentResolver: MRTContentResolver = PreviewContentResolver,
        propertyName: String = "北京丽思卡尔顿酒店",
        rateName: String = "灵活房价",
        freeCancellationUntil: String = "2026年6月22日",
        currency: String = "CNY",
    ): RoomUpgradeCardItem {
        val previewRate = RatePrice(
            originCurrency = currency,
            localCurrency = currency,
            originValue = 425.0,
            localValue = 425.0,
        )
        val previewOriginalRate = RatePrice(
            originCurrency = currency,
            localCurrency = currency,
            originValue = 325.0,
            localValue = 325.0,
        )
        return RoomUpgradeCardItem(
            model = RoomUpgradeModel(
                imageURL = HOTEL_IMAGE,
                description = description,
                rate = previewRate,
                originalRate = previewOriginalRate,
                roomType = roomType,
                roomTypeName = description,
                productId = productId,
                propertyCode = "BJRRZ",
                propertyName = propertyName,
                rateName = rateName,
                grandTotalRate = previewRate,
                totalTaxesFeesRate = RatePrice(
                    originCurrency = currency,
                    localCurrency = currency,
                    originValue = 68.0,
                    localValue = 68.0,
                ),
                subTotalRate = previewRate,
                isMembersOnly = false,
                freeCancellationUntil = freeCancellationUntil,
                isERS = false,
                actualRoomsAvailable = null,
                numberAvailable = 3,
            ),
            contentResolver = contentResolver,
            actions = PreviewRoomUpgradeCardActions,
            cardPosition = index,
            analytics = null,
            trackingPageName = "preview",
        )
    }

    private object PreviewContentResolver : MRTContentResolver {
        override fun getString(id: Int): String = when (id) {
            R.string.ROOM_UPGRADE_BUTTON_LABEL -> "升级"
            else -> ""
        }

        override fun getString(id: Int, locale: Locale): String = getString(id)

        override fun getString(id: Int, vararg formatArgs: Any): String = when (id) {
            R.string.CURRENCY_PER_NIGHT_SHORT -> "${formatArgs.firstOrNull()}/晚"
            R.string.CURRENCY_PER_NIGHT_ADA ->
                "每晚将额外${formatArgs.getOrNull(0)} ${formatArgs.getOrNull(1)}"
            else -> getString(id)
        }

        override fun getQuantityString(id: Int, quantity: Int): String = quantity.toString()

        override fun getQuantityString(id: Int, quantity: Int, vararg formatArgs: Any): String =
            quantity.toString()

        override fun getStringArray(resourceId: Int): Array<String> = emptyArray()
    }

    private object PreviewRoomUpgradeCardActions : RoomUpgradeCardActions {
        override fun onRoomUpgradeButtonClicked(model: RoomUpgradeModel, cardPosition: Int) = Unit
        override fun onRoomUpgradeImageClicked(
            roomType: String,
            imageURL: String,
            propertyCode: String,
            propertyName: String,
        ) = Unit
        override fun onRoomUpgradeDetailsClicked(propertyCode: String, roomType: String) = Unit
    }
}
