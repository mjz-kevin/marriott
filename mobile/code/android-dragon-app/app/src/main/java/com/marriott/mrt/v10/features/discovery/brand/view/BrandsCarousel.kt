package com.marriott.mrt.v10.features.discovery.brand.view

import android.content.res.Configuration
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_components.composables.OverlayButton
import com.marriott.mrt.bonvoy_components.composables.Text
import com.marriott.mrt.bonvoy_components.composables.TextButton
import com.marriott.mrt.bonvoy_components.dynamic_image.DynamicImage
import com.marriott.mrt.bonvoy_components.extension.noRippleClickable
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.colors
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.generalDimens
import com.marriott.mrt.bonvoy_components.theme.StaticBonvoyColors
import com.marriott.mrt.bonvoy_components.theme.StaticBonvoyGradientColors
import com.marriott.mrt.v10.features.discovery.brand.DiscoverBrands
import com.marriott.mrt.v10.features.ncp.view.shadow
import kotlinx.coroutines.joinAll
import kotlinx.coroutines.launch

private const val INFINITE_LIST_COUNT = Int.MAX_VALUE
const val CENTER_LOGO_WIDTH = 90
const val CENTER_LOGO_HEIGHT = 60
private const val CENTER_HORIZONTAL_PADDING = 12
const val CENTER_CARD_WIDTH = CENTER_LOGO_WIDTH + CENTER_HORIZONTAL_PADDING * 2
const val CENTER_CARD_HEIGHT = CENTER_LOGO_HEIGHT + 6 * 2
const val BOTTOM_LOGO_WIDTH = 90
const val BOTTOM_LOGO_HEIGHT = 48
const val BOTTOM_HORIZONTAL_PADDING = 6

@Suppress("LongComposableMethod")
@Composable
fun BrandsCarousel(
        brandList: List<Brand>,
        brandCategory: String,
        brandCategoryCode: String,
        showKnowBrandButton: Boolean = false,
        onKnowBrandClick: (Brand) -> Unit = {},
        onCategoryClick: (categoryCode: String, brands: List<Brand>) -> Unit = { _, _ -> },
        onBrandClick: (Brand) -> Unit = {},
) {
    if (brandList.isEmpty()) return
    val displayBrandList = brandList.filter { it.logoResId != 0 }

    val actualItemCount = displayBrandList.size
    val logoList = displayBrandList.map { it.logoResId }
    val bottomOffsetPx = with(LocalDensity.current) {
        (BOTTOM_LOGO_WIDTH + BOTTOM_HORIZONTAL_PADDING).dp.toPx()
    }
    val centerOffsetPx = with(LocalDensity.current) {
        (CENTER_LOGO_WIDTH + CENTER_HORIZONTAL_PADDING).dp.toPx()
    }

    var targetIndex by remember {
        mutableIntStateOf(
                INFINITE_LIST_COUNT / 2 - (INFINITE_LIST_COUNT / 2 % actualItemCount)
        )
    }
    val bottomListState = rememberLazyListState(initialFirstVisibleItemIndex = targetIndex)
    val centerListState = rememberLazyListState(initialFirstVisibleItemIndex = targetIndex)
    val pagerState = rememberPagerState(initialPage = targetIndex, pageCount = { INFINITE_LIST_COUNT })
    var animationAfterTap by remember { mutableStateOf(false) }

    // trigger by swipe image
    if (!animationAfterTap) {
        LaunchedEffect(pagerState.currentPageOffsetFraction, pagerState.currentPage) {
            val targetPosition: Double = pagerState.currentPage + pagerState.currentPageOffsetFraction.toDouble()
            if (!pagerState.isScrollInProgress) {
                targetIndex = pagerState.currentPage
            }
            launch {
                val offset = (targetPosition % 1 * bottomOffsetPx) // % 1 to get the decimal part
                bottomListState.scrollToItem(targetPosition.toInt(), offset.toInt())
            }
            launch {
                val offset = (targetPosition % 1 * centerOffsetPx)
                centerListState.scrollToItem(targetPosition.toInt(), offset.toInt())
            }
        }
    }

    // trigger by tap bottom logo
    LaunchedEffect(targetIndex) {
        if (targetIndex == bottomListState.firstVisibleItemIndex
            || targetIndex == centerListState.firstVisibleItemIndex
            || targetIndex == pagerState.currentPage
        ) {
            return@LaunchedEffect
        }
        animationAfterTap = true
        val job1 = launch {
            bottomListState.animateScrollToItem(targetIndex)
        }
        val job2 = launch {
            centerListState.animateScrollToItem(targetIndex)
        }
        val job3 = launch {
            pagerState.animateScrollToPage(targetIndex)
        }
        joinAll(job1, job2, job3)
        animationAfterTap = false
    }

    Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(colors.baseBackground),
            contentAlignment = Alignment.TopCenter
    ) {
        Column {
            Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(generalDimens.space_xlarge)
                        .padding(horizontal = generalDimens.space_xlarge),
                    verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                        modifier = Modifier.weight(1f),
                        text = brandCategory,
                        type = Text.Type.SUB_TITLE,
                        textSize = Text.Size.SMALL
                )
                TextButton(
                        label = stringResource(R.string.BRAND_CAROUSEL_FIND_NEARBY, brandCategory),
                        rightIcon = R.drawable.ic_arrow_forward_10,
                        modifier = Modifier.testTag("findNearbyHotelButton")
                ) {
                    onCategoryClick(brandCategoryCode, brandList)
                }
            }
            Spacer(modifier = Modifier.height(14.dp))
            InfiniteBrandLogoLazyRow(
                    modifier = Modifier.fillMaxWidth(), logoResIds = logoList, listState = bottomListState,
                    type = Type.BOTTOM
            ) {
                targetIndex = it
            }
            Spacer(modifier = Modifier.height(6.dp))
            Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(color = Color.White)
                        .aspectRatio(375f / 320f)
            ) {
                HorizontalPager(
                        state = pagerState,
                        modifier = Modifier
                                .fillMaxSize()
                ) { page ->
                    BrandContentItem(
                            brand = displayBrandList[page % actualItemCount],
                            showKnowBrandButton = showKnowBrandButton,
                            onKnowBrandClick = onKnowBrandClick,
                            onBrandClick = onBrandClick
                    )
                }
            }
        }
        Box(
                modifier = Modifier
                    .padding(top = 40.dp)
                    .height(CENTER_CARD_HEIGHT.dp)
                    .shadow(
                        offsetX = 0.dp,
                        offsetY = 4.dp,
                        blurRadius = 20.dp,
                        borderRadius = generalDimens.border_radius_m,
                        spread = 0.dp,
                        color = colors.shadow02
                    )
                    .clip(RoundedCornerShape(generalDimens.border_radius_m))
                    .background(color = colors.cardBackground),
                contentAlignment = Alignment.Center
        ) {
            InfiniteBrandLogoLazyRow(logoResIds = logoList, listState = centerListState, type = Type.CENTER)
        }
    }
}

@Composable
private fun InfiniteBrandLogoLazyRow(
        modifier: Modifier = Modifier,
        logoResIds: List<Int>,
        listState: LazyListState,
        type: Type,
        onItemClick: (index: Int) -> Unit = {},
) {
    val screenWidth = with(LocalDensity.current) { LocalWindowInfo.current.containerSize.width.toDp() }
    val viewWidth = when (type) {
        Type.CENTER -> CENTER_CARD_WIDTH.dp
        else -> screenWidth
    }

    val itemWidth = if (type == Type.CENTER) CENTER_LOGO_WIDTH.dp else BOTTOM_LOGO_WIDTH.dp
    val contentPadding = when (type) {
        Type.CENTER -> PaddingValues(horizontal = CENTER_HORIZONTAL_PADDING.dp)
        Type.BOTTOM -> PaddingValues(horizontal = (viewWidth - BOTTOM_LOGO_WIDTH.dp) / 2)
    }

    InfiniteBrandLogoLazyRow(
            modifier,
            logoResIds = logoResIds,
            listState = listState,
            viewWidth = viewWidth,
            itemWidth = itemWidth,
            itemHeight = if (type == Type.CENTER) CENTER_LOGO_HEIGHT.dp else BOTTOM_LOGO_HEIGHT.dp,
            horizontalPadding = if (type == Type.CENTER) CENTER_HORIZONTAL_PADDING.dp else BOTTOM_HORIZONTAL_PADDING.dp,
            contentPadding = contentPadding,
            imageTint = if (type == Type.CENTER) {
                if (BonvoyTheme.darkTheme) Color.White
                else null
            } else Color.Gray,
            onItemClick = onItemClick
    )
}

@Composable
private fun InfiniteBrandLogoLazyRow(
        modifier: Modifier = Modifier,
        logoResIds: List<Int>,
        listState: LazyListState,
        viewWidth: Dp,
        itemWidth: Dp,
        itemHeight: Dp,
        horizontalPadding: Dp,
        contentPadding: PaddingValues,
        imageTint: Color? = null,
        onItemClick: (index: Int) -> Unit,
) {
    LazyRow(
            state = listState,
            userScrollEnabled = false,
            modifier = modifier
                .width(viewWidth)
                .height(itemHeight),
            horizontalArrangement = Arrangement.spacedBy(horizontalPadding),
            verticalAlignment = Alignment.CenterVertically,
            contentPadding = contentPadding
    ) {
        items(INFINITE_LIST_COUNT) { index ->
            LogoItem(
                    index = index,
                    imageUrl = logoResIds[index % logoResIds.size],
                    itemWidth = itemWidth,
                    itemHeight = itemHeight,
                    imageTint = imageTint,
                    onItemClick = {
                        onItemClick(index)
                    }
            )
        }
    }
}

@Composable
private fun LogoItem(
        index: Int,
        imageUrl: Int,
        itemWidth: Dp,
        itemHeight: Dp,
        imageTint: Color? = null,
        onItemClick: (Int) -> Unit,
) {
    Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .width(itemWidth)
                .height(itemHeight)
                .noRippleClickable {
                    onItemClick(index)
                }
    ) {
        Image(
                painter = painterResource(id = imageUrl),
                contentDescription = null,
                colorFilter = if (imageTint == null) null else ColorFilter.tint(imageTint),
                modifier = Modifier.testTag("brandCarouselLogoImage")
        )
    }
}

@Composable
private fun BrandContentItem(
        brand: Brand,
        showKnowBrandButton: Boolean = false,
        onKnowBrandClick: (Brand) -> Unit = {},
        onBrandClick: (Brand) -> Unit = {}
) {
    Box(
            modifier = Modifier
                    .fillMaxSize(),
            contentAlignment = Alignment.BottomCenter
    ) {
        DynamicImage(
                url = brand.imageUrl,
                contentDescription = null,
                modifier = Modifier
                    .background(StaticBonvoyColors.nrp_icon_background)
                    .fillMaxSize(),
                contentScale = ContentScale.Crop
        )
        Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Brush.verticalGradient(StaticBonvoyGradientColors.gradient_home))
                    .padding(generalDimens.space_large)
        ) {
            Row {
                Text(
                        modifier = Modifier
                            .weight(1f)
                            .testTag("brandCardHotelName"),
                        text = brand.name,
                        type = Text.Type.SUB_TITLE,
                        textSize = Text.Size.LARGE,
                        colorType = Text.ColorType.CUSTOM(
                                StaticBonvoyColors.default_text_inverse
                        )
                )
                if (showKnowBrandButton) {
                    TextButton(
                            label = stringResource(R.string.BRAND_CAROUSEL_KNOW_BRAND),
                            rightIcon = R.drawable.ic_arrow_forward_10,
                            labelColor = StaticBonvoyColors.default_text_inverse,
                            modifier = Modifier.testTag("brandCardTextButton")
                    ) {
                        onKnowBrandClick(brand)
                    }
                }
            }
            Spacer(modifier = Modifier.height(generalDimens.space_medium))
            Text(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("brandCardDescription"),
                    text = brand.description,
                    type = Text.Type.BODY,
                    textSize = Text.Size.X_SMALL,
                    colorType = Text.ColorType.CUSTOM(
                            StaticBonvoyColors.default_text_inverse
                    )
            )
            Spacer(modifier = Modifier.height(generalDimens.space_large))
            OverlayButton(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("exploreBrandButton"),
                    label = stringResource(id = R.string.BRAND_CAROUSEL_EXPLORE_BRAND),
                    backgroundColor = StaticBonvoyColors.overlay_blur
            ) {
                if (brand.code in DiscoverBrands.NOT_SEARCHABLE_BRAND) {
                    onKnowBrandClick(brand)
                } else {
                    onBrandClick(brand)
                }
            }
        }
    }
}

enum class Type {
    BOTTOM, CENTER
}

data class Brand(
        val logoResId: Int,
        val imageResName: String,
        val name: String,
        val code: String,
        val description: String,
        val website: String? = null,
        val trackingCode: String? = null
) {
    val imageUrl = "marriott:///mobile/image/named/${imageResName}"

    val codeForTracking = trackingCode ?: code
}

@Preview(widthDp = 374, uiMode = Configuration.UI_MODE_NIGHT_NO)
@Composable
fun BrandsCarouselPreview() {
    BonvoyTheme {
        BrandsCarousel(
                brandList = DiscoverBrands.LUXURY_BRANDS,
                brandCategory = stringResource(R.string.BRANDS_LUXURY_LABEL),
                brandCategoryCode = "Lux",
                showKnowBrandButton = true
        )
    }
}