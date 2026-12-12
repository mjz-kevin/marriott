package com.marriott.mrt.v10.features.discovery.inspiration.destination_cards

import androidx.annotation.IntegerRes
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.painter.ColorPainter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_components.composables.Card
import com.marriott.mrt.bonvoy_components.composables.LabelOverlay
import com.marriott.mrt.bonvoy_components.composables.Text
import com.marriott.mrt.bonvoy_components.dynamic_image.DynamicImage
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.colors
import com.marriott.mrt.bonvoy_components.theme.StaticBonvoyColors
import com.marriott.mrt.bonvoy_components.theme.StaticBonvoyGradientColors
import com.marriott.mrt.v10.core.networking.dem.response.TargetTracking

/**
 * Size calculation based on the design here:
 * https://www.figma.com/design/TyGj20B4M27llZGF1fMWX6/Discover-CN-App?node-id=8285-67685&t=P4ePftH2vjpsqHZR-0
 */
@Composable
fun DestinationCardView(
        stateList: List<DestinationCardState>,
        onCellClick: (Int, DestinationCellState) -> Unit,
        onCellImpression: (Int, DestinationCellState) -> Unit,
        onTagClick: (data: DestinationCardState) -> Unit,
        onImpression: (data: DestinationCardState) -> Unit,
        modifier: Modifier = Modifier,
) {
    val itemSize = stateList.size
    var currentIndex by rememberSaveable { mutableIntStateOf(0) }
    val headerHeight = BonvoyTheme.generalDimens.space_xlarge

    BoxWithConstraints {
        val tileWidth = this.maxWidth
        val extraSpacing = BonvoyTheme.generalDimens.space_large
        val tileHeight = headerHeight + tileWidth + extraSpacing

        // overall dark gradient background
        Box(
                modifier = modifier
                        .size(tileWidth, tileHeight)
                        .background(
                                Brush.horizontalGradient(
                                        listOf(
                                                Color(0xFF1D1E20),
                                                Color(0xFF3C3B3F)
                                        )
                                )
                        )
        ) {
            Crossfade(targetState = currentIndex, animationSpec = tween(durationMillis = 500)) { selectedIndex ->
                val currentItem = stateList[selectedIndex % itemSize]
                Box(modifier = Modifier.fillMaxSize()) {
                    if (currentItem.layoutHint == DestinationCardType.RIGHT_STACK) {
                        DynamicImage(
                                url = currentItem.backgroundImage ?: "",
                                contentDescription = null,
                                contentScale = ContentScale.Crop,
                                loadingPainter = ColorPainter(StaticBonvoyColors.neutral_30),
                                modifier = Modifier
                                        .fillMaxSize()
                                        .align(Alignment.Center)
                        )
                        val gradientSize =
                                (extraSpacing + headerHeight + BonvoyTheme.generalDimens.space_large) * 2
                        Box(
                                modifier = Modifier
                                        .fillMaxWidth()
                                        .height(gradientSize)
                                        .background(
                                                Brush.verticalGradient(
                                                        listOf(
                                                                StaticBonvoyColors.gradient_54,
                                                                StaticBonvoyColors.gradient_0,
                                                        )
                                                )
                                        )
                                        .align(alignment = Alignment.TopCenter)
                        )
                    }
                }

                Column(
                        modifier = Modifier.padding(BonvoyTheme.generalDimens.space_large)
                ) {
                    DestinationCardHeader(
                            cardTitle = currentItem.title ?: stringResource(R.string.DESTINATION_CARD_DEFAULT_TITLE),
                            showSwitchIcon = itemSize > 1,
                            onSwitchClick = { currentIndex++ },
                            modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(Modifier.height(BonvoyTheme.generalDimens.space_large))

                    when (currentItem.layoutHint) {
                        DestinationCardType.GRID_FOUR -> DestinationGridFourCard(
                                currentItem.cells, onCellClick, onCellImpression
                        )

                        DestinationCardType.TOP_WIDE -> DestinationTopWideCard(
                                currentItem.cells, onCellClick, onCellImpression
                        )

                        DestinationCardType.RIGHT_STACK -> DestinationRightStackCard(
                                currentItem, onCellClick, onCellImpression, onTagClick, onImpression
                        )
                        else -> {}
                    }
                }
            }

        }
    }
}

@Composable
private fun DestinationGridFourCard(
        cellStates: List<DestinationCellState>,
        onCellClick: (Int, DestinationCellState) -> Unit,
        onCellImpression: (Int, DestinationCellState) -> Unit,
        modifier: Modifier = Modifier
) {
    if (cellStates.size < 4) return
    Column(
            modifier = modifier,
            verticalArrangement = Arrangement.spacedBy(BonvoyTheme.generalDimens.space_large)
    ) {
        val itemCountPerRow = 2
        val rowCount = 2
        repeat(rowCount) { rowIndex ->
            Row(
                    horizontalArrangement = Arrangement.spacedBy(BonvoyTheme.generalDimens.space_large)
            ) {
                repeat(itemCountPerRow) { columnIndex ->
                    val index = rowIndex * itemCountPerRow + columnIndex
                    DestinationCardCell(
                            cellState = cellStates[index],
                            cellType = CellType.SQUARE,
                            onCellClick = { onCellClick(index, it) },
                            onCellImpression = { onCellImpression(index, it) },
                            modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@Composable
private fun DestinationTopWideCard(
        cellStates: List<DestinationCellState>,
        onCellClick: (Int, DestinationCellState) -> Unit,
        onCellImpression: (Int, DestinationCellState) -> Unit,
        modifier: Modifier = Modifier
) {
    if (cellStates.size < 3) return
    Column(
            modifier = modifier,
            verticalArrangement = Arrangement.spacedBy(BonvoyTheme.generalDimens.space_large)
    ) {
        // Use the first item as the top wide cell
        DestinationCardCell(
                cellState = cellStates[0],
                cellType = CellType.WIDE,
                onCellClick = { onCellClick(0, it) },
                onCellImpression = { onCellImpression(0, it) },
                modifier = Modifier.fillMaxWidth()
        )

        val itemCountPerRow = 2
        Row(
                horizontalArrangement = Arrangement.spacedBy(BonvoyTheme.generalDimens.space_large)
        ) {
            repeat(itemCountPerRow) { columnIndex ->
                DestinationCardCell(
                        cellState = cellStates[columnIndex + 1],
                        cellType = CellType.SQUARE,
                        onCellClick = { onCellClick(columnIndex + 1, it) },
                        onCellImpression = { onCellImpression(columnIndex + 1, it) },
                        modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun DestinationRightStackCard(
        cardState: DestinationCardState,
        onCellClick: (Int, DestinationCellState) -> Unit,
        onCellImpression: (Int, DestinationCellState) -> Unit,
        onTagClick: (data: DestinationCardState) -> Unit,
        onImpression: (data: DestinationCardState) -> Unit,
        modifier: Modifier = Modifier
) {
    val cellItems = cardState.cells
    if (cellItems.size < 2) return

    LaunchedEffect(Unit) {
        onImpression(cardState)
    }

    Box(modifier = modifier) {
        Column(
                verticalArrangement = Arrangement.spacedBy(BonvoyTheme.generalDimens.space_large)
        ) {
            val rowCount = 2
            repeat(rowCount) { rowIndex ->
                Row(
                        horizontalArrangement = Arrangement.spacedBy(BonvoyTheme.generalDimens.space_large)
                ) {
                    Spacer(Modifier.weight(1f))
                    DestinationCardCell(
                            cellState = cellItems[rowIndex],
                            cellType = CellType.SQUARE,
                            // for RightStack type, the first position is the background image
                            onCellClick = { onCellClick(rowIndex + 1, it) },
                            onCellImpression = { onCellImpression(rowIndex + 1, it) },
                            modifier = Modifier.weight(1f)
                    )
                }
            }
        }
        LabelOverlay(
                text = cardState.label ?: "",
                iconStart = painterResource(R.drawable.ic_location_10),
                modifier = Modifier
                        .align(Alignment.BottomStart)
                        .clickable {
                            onTagClick(cardState)
                        },
        )
    }
}

@Composable
private fun DestinationCardHeader(
        cardTitle: String,
        showSwitchIcon: Boolean,
        onSwitchClick: () -> Unit,
        modifier: Modifier = Modifier
) {
    Row(
            modifier = modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
                text = cardTitle,
                type = Text.Type.SUB_TITLE,
                textSize = Text.Size.MEDIUM,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                colorType = Text.ColorType.CUSTOM(StaticBonvoyColors.default_text_inverse),
                textAlign = TextAlign.Start,
                modifier = Modifier.weight(1f) // In case title gets too long
        )

        Spacer(Modifier.width(BonvoyTheme.generalDimens.space_medium))

        if (showSwitchIcon) {
            SwitchButton(R.string.DESTINATION_CARD_SWITCH, colors.actionBorderInverse, onSwitchClick)
        }
    }
}

@Composable
private fun SwitchButton(@IntegerRes textResId: Int, color: Color, onClick: () -> Unit) {
    Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
            modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .height(BonvoyTheme.generalDimens.space_xlarge)
                    .border(1.dp, color, RoundedCornerShape(50))
                    .clickable(onClick = onClick)
                    .padding(
                            start = BonvoyTheme.generalDimens.space_large,
                            end = BonvoyTheme.generalDimens.space_demi_large
                    )
    ) {
        Text(
                modifier = Modifier.padding(bottom = 1.dp),
                text = stringResource(textResId),
                type = Text.Type.BODY,
                textSize = Text.Size.SMALL,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                colorType = Text.ColorType.CUSTOM(color),
        )
        Spacer(Modifier.width(BonvoyTheme.generalDimens.space_small))
        Image(
                painter = painterResource(R.drawable.ic_switch),
                contentDescription = stringResource(textResId),
                colorFilter = ColorFilter.tint(
                        color
                )
        )
    }
}

@Composable
private fun DestinationCardCell(
        cellState: DestinationCellState,
        cellType: CellType,
        onCellClick: (data: DestinationCellState) -> Unit,
        onCellImpression: (data: DestinationCellState) -> Unit,
        modifier: Modifier = Modifier
) {
    LaunchedEffect(Unit) {
        onCellImpression(cellState)
    }
    Box(
            modifier = modifier
    ) {
        val ratio = when (cellType) {
            CellType.SQUARE -> 1f
            CellType.WIDE -> 343f / 163.5f
        }

        Card(
                type = Card.Type.TYPE_4,
                modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(ratio)
        ) {
            Box(Modifier
                        .fillMaxSize()
                        .clickable { onCellClick(cellState) }) {
                DynamicImage(
                        url = cellState.image.orEmpty(),
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        loadingPainter = ColorPainter(StaticBonvoyColors.neutral_30),
                        modifier = Modifier
                                .fillMaxSize()
                )

                Column(
                        modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .fillMaxWidth()
                                .background(Brush.verticalGradient(StaticBonvoyGradientColors.gradient_home))
                                .padding(BonvoyTheme.generalDimens.space_large)
                ) {
                    cellState.subTitle?.let {
                        Text(
                                text = it,
                                type = Text.Type.BODY,
                                textSize = Text.Size.X_SMALL,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                colorType = Text.ColorType.CUSTOM(StaticBonvoyColors.default_text_inverse),
                                modifier = Modifier.testTag("destinationCardSubTitle")
                        )
                    }
                    Spacer(Modifier.height(BonvoyTheme.generalDimens.space_medium))
                    Text(
                            text = cellState.title.orEmpty(),
                            type = Text.Type.SUB_TITLE,
                            textSize = Text.Size.LARGE,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            colorType = Text.ColorType.CUSTOM(StaticBonvoyColors.default_text_inverse),
                            modifier = Modifier.testTag("destinationCardTitle")
                    )
                }
            }
        }
    }
}

private enum class CellType {
    SQUARE,
    WIDE
}

@Preview(heightDp = 2000)
@Composable
private fun DestinationCardHeaderPreview() {
    val item1 = DestinationCardState(
            layoutHint = DestinationCardType.GRID_FOUR,
            title = "值得探索 Go 值得探索 Go 值得探索 Go 值得探索 Go 值得探索 Go 值得探索 Go",
            backgroundImage = "https://cache.marriott.com/content/dam/marriott-digital/hvmb/us-canada/en_us/banners/photos/unlimited/assets/pdt-CottageLake-2097811317-304392526585588.jpg",
            label = "广州探索",
            destination = "https://www.marriott.com/en-us/offers/packages/marriott-bonvoy-cowboy-carter-tour.mi",
            tracking = TargetTracking(null, null, null),
            cells = listOf(
                    DestinationCellState(
                            tracking = TargetTracking(null, null, null),
                            title = "万豪酒店",
                            subTitle = "现在就出发吧",
                            image = "https://cache.marriott.com/marriottassets/Mobile/Native_Apps/BookingOffers/Q3POIN_iOS_Hero.JPG",
                            destination = "https://www.marriott.com/en-us/offers/packages/marriott-bonvoy-cowboy-carter-tour.mi"
                    ),
                    DestinationCellState(
                            tracking = TargetTracking(null, null, null),
                            title = "喜来登酒店",
                            subTitle = "去哪儿",
                            image = "https://cache.marriott.com/is/image/marriotts7prod/pdt-Beyonce-1x1-674237159602877:Square",
                            destination = "https://www.marriott.com/en-us/offers/packages/marriott-bonvoy-cowboy-carter-tour.mi"
                    ),
                    DestinationCellState(
                            tracking = TargetTracking(null, null, null),
                            title = "万豪酒店",
                            subTitle = "九寨沟吧",
                            image = "https://cache.marriott.com/content/dam/marriott-digital/bonvoy/global/en_us/photo/other/unlimited/assets/bonvoy-q12022glopro-mbappv122446-99240.jpg",
                            destination = "https://www.marriott.com/en-us/offers/packages/marriott-bonvoy-cowboy-carter-tour.mi"
                    ),
                    DestinationCellState(
                            tracking = TargetTracking(null, null, null),
                            title = "喜来登酒店",
                            subTitle = "屋里呆",
                            image = "https://cache.marriott.com/content/dam/marriott-digital/rz/global-brand-exclusive/en_us/photo/other/unlimited/assets/resort_overview_rcgndca_00290.jpg",
                            destination = "https://www.marriott.com/en-us/offers/packages/marriott-bonvoy-cowboy-carter-tour.mi"
                    )
            )
    )

    val item2 = DestinationCardState(
            layoutHint = DestinationCardType.TOP_WIDE,
            title = null,
            backgroundImage = "https://cache.marriott.com/content/dam/marriott-digital/hvmb/us-canada/en_us/banners/photos/unlimited/assets/pdt-CottageLake-2097811317-304392526585588.jpg",
            label = "广州探索",
            destination = "https://www.marriott.com/en-us/offers/packages/marriott-bonvoy-cowboy-carter-tour.mi",
            tracking = TargetTracking(null, null, null),
            cells = listOf(
                    DestinationCellState(
                            tracking = TargetTracking(null, null, null),
                            title = "喜来登酒店",
                            subTitle = "现在就出发吧",
                            image = "https://cache.marriott.com/marriottassets/Mobile/Native_Apps/BookingOffers/Q3POIN_iOS_Hero.JPG",
                            destination = "https://www.marriott.com/en-us/offers/packages/marriott-bonvoy-cowboy-carter-tour.mi"
                    ),
                    DestinationCellState(
                            tracking = TargetTracking(null, null, null),
                            title = "万豪酒店",
                            subTitle = "去哪儿",
                            image = "https://cache.marriott.com/content/dam/marriott-digital/bonvoy/global/en_us/photo/other/unlimited/assets/bonvoy-q12022glopro-mbappv122446-99240.jpg",
                            destination = "https://www.marriott.com/en-us/offers/packages/marriott-bonvoy-cowboy-carter-tour.mi"
                    ),
                    DestinationCellState(
                            tracking = TargetTracking(null, null, null),
                            title = "万豪酒店",
                            subTitle = "sub title",
                            image = "https://cache.marriott.com/content/dam/marriott-digital/rz/global-brand-exclusive/en_us/photo/other/unlimited/assets/resort_overview_rcgndca_00290.jpg",
                            destination = "https://www.marriott.com/en-us/offers/packages/marriott-bonvoy-cowboy-carter-tour.mi"
                    )
            )
    )

    val item3 = DestinationCardState(
            layoutHint = DestinationCardType.RIGHT_STACK,
            title = "值得探索 Go",
            backgroundImage = "https://cache.marriott.com/content/dam/marriott-digital/hvmb/us-canada/en_us/banners/photos/unlimited/assets/pdt-CottageLake-2097811317-304392526585588.jpg",
            label = "广州探索",
            destination = "https://www.marriott.com/en-us/offers/packages/marriott-bonvoy-cowboy-carter-tour.mi",
            tracking = TargetTracking(null, null, null),
            cells = listOf(
                    DestinationCellState(
                            tracking = TargetTracking(null, null, null),
                            title = "万豪酒店",
                            subTitle = null,
                            image = "https://cache.marriott.com/content/dam/marriott-digital/bonvoy/global/en_us/photo/other/unlimited/assets/bonvoy-q12022glopro-mbappv122446-99240.jpg",
                            destination = "https://www.marriott.com/en-us/offers/packages/marriott-bonvoy-cowboy-carter-tour.mi"
                    ),
                    DestinationCellState(
                            tracking = TargetTracking(null, null, null),
                            title = "万豪酒店",
                            subTitle = null,
                            image = "https://cache.marriott.com/content/dam/marriott-digital/rz/global-brand-exclusive/en_us/photo/other/unlimited/assets/resort_overview_rcgndca_00290.jpg",
                            destination = "https://www.marriott.com/en-us/offers/packages/marriott-bonvoy-cowboy-carter-tour.mi"
                    )
            )
    )

    val item4 = DestinationCardState(
            layoutHint = DestinationCardType.RIGHT_STACK,
            title = null,
            backgroundImage = "https://cache.marriott.com/content/dam/marriott-digital/rz/global-brand-exclusive/en_us/photo/other/unlimited/assets/resort_overview_rcgndca_00290.jpg",
            label = "广州探索",
            destination = "https://www.marriott.com/en-us/offers/packages/marriott-bonvoy-cowboy-carter-tour.mi",
            tracking = TargetTracking(null, null, null),
            cells = listOf(
                    DestinationCellState(
                            tracking = TargetTracking(null, null, null),
                            title = "万豪酒店",
                            subTitle = null,
                            image = "https://cache.marriott.com/content/dam/marriott-digital/bonvoy/global/en_us/photo/other/unlimited/assets/bonvoy-q12022glopro-mbappv122446-99240.jpg",
                            destination = "https://www.marriott.com/en-us/offers/packages/marriott-bonvoy-cowboy-carter-tour.mi"
                    ),
                    DestinationCellState(
                            tracking = TargetTracking(null, null, null),
                            title = "万豪酒店",
                            subTitle = null,
                            image = "https://cache.marriott.com/content/dam/marriott-digital/hvmb/us-canada/en_us/banners/photos/unlimited/assets/pdt-CottageLake-2097811317-304392526585588.jpg",
                            destination = "https://www.marriott.com/en-us/offers/packages/marriott-bonvoy-cowboy-carter-tour.mi"
                    )
            )
    )

    BonvoyTheme {
        Column {
            // Gird four
            DestinationCardView(listOf(item1, item2, item3, item4), { _, _ -> }, { _, _ -> }, {}, {})

            Spacer(Modifier.height(24.dp))

            // Top wide
            DestinationCardView(listOf(item2, item3), { _, _ -> }, { _, _ -> }, {}, {})

            Spacer(Modifier.height(24.dp))

            // Right stack
            DestinationCardView(listOf(item3, item4), { _, _ -> }, { _, _ -> }, {}, {})

            Spacer(Modifier.height(24.dp))

            // Single card
            DestinationCardView(listOf(item2), { _, _ -> }, { _, _ -> }, {}, {})
        }
    }
}
