package com.marriott.mrt.v10.features.booking.sub_features.hotel_details_photos.photo_gallery.view

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.compose.ui.unit.dp
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_components.composables.Tabs
import com.marriott.mrt.bonvoy_components.dynamic_image.DynamicImage
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.MrtPreview
import com.marriott.mrt.core.extensions.indexOf
import com.marriott.mrt.v10.features.booking.sub_features.hotel_details_photos.photo_gallery.view_model.PhotoCategoryTabListItem
import com.marriott.mrt.v10.features.booking.sub_features.hotel_details_photos.photo_gallery.view_model.PhotoGalleryInfoState
import com.marriott.mrt.v10.features.booking.sub_features.hotel_details_photos.photo_gallery.view_model.PhotoGalleryListItem
import com.marriott.mrt.v10.features.booking.sub_features.hotel_details_photos.photo_gallery.view_model.PhotoGalleryViewModel

@Composable
fun PhotoGalleryView(viewModel: PhotoGalleryViewModel) {
    val state by viewModel.viewState.observeAsState(viewModel.buildInitialState())
    PhotoGalleryViewContent(
            state, viewModel::onPhotoSelected, viewModel::onTabSelected, viewModel::onBackClicked
    )
}

@OptIn(ExperimentalComposeUiApi::class)
@Composable
private fun PhotoGalleryViewContent(
        state: PhotoGalleryInfoState, onPhotoSelected: (PhotoGalleryListItem) -> Unit,
        onPageSelected: (position: Int) -> Unit,
        onUp: () -> Unit
) {
    var selectedTabIndex by remember { mutableIntStateOf(0) }
    val pagerState = rememberPagerState(initialPage = 0) { state.photoGalleryListItems.size }

    LaunchedEffect(state.initialCategory, state.photoGalleryListItems) {
        if (state.initialCategory != null) {
            state.photoGalleryListItems.indexOf { it.category == state.initialCategory }?.let {
                selectedTabIndex = it
                pagerState.scrollToPage(it)
            }
        }
    }

    LaunchedEffect(selectedTabIndex) {
        onPageSelected(selectedTabIndex)
        if (selectedTabIndex != pagerState.currentPage)
            pagerState.animateScrollToPage(selectedTabIndex)
    }

    LaunchedEffect(pagerState.currentPage) {
        if (selectedTabIndex != pagerState.currentPage) {
            selectedTabIndex = pagerState.currentPage
        }
    }

    Scaffold {
        Column(
                Modifier
                        .fillMaxSize()
                        .background(BonvoyTheme.colors.contentBackground)
                        .padding(it)
                        .semantics { testTagsAsResourceId = true }

        ) {
            Image(
                painter = painterResource(R.drawable.ic_arrow_back_10),
                contentDescription = stringResource(R.string.BACK_ADA),
                colorFilter = ColorFilter.tint(BonvoyTheme.colors.iconAction),
                modifier = Modifier
                    .clickable { onUp() }
                    .padding(
                        start = BonvoyTheme.generalDimens.space_xlarge,
                        top = BonvoyTheme.generalDimens.space_demi_xlarge,
                        bottom = BonvoyTheme.generalDimens.space_medium
                    )
                    .testTag("backButton")
            )
            Tabs(
                    state.photoGalleryListItems.map { it.category }, selectedTabIndex,
                    onTabSelected = { selectedTabIndex = it }, brandCode = state.brandCode)
            HorizontalPager(
                    pagerState, Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) { page ->
                LazyVerticalGrid(
                        GridCells.Fixed(3),
                        contentPadding = PaddingValues(2.dp),
                        horizontalArrangement = Arrangement.spacedBy(
                                BonvoyTheme.generalDimens.space_small
                        ),
                        verticalArrangement = Arrangement.spacedBy(
                                BonvoyTheme.generalDimens.space_small
                        ),
                        modifier = Modifier.fillMaxSize()
                ) {
                    items(
                            state.photoGalleryListItems.getOrNull(page)?.tabItems ?: emptyList()
                    ) {
                        DynamicImage(
                                it.imageUrl, it.imageDescription, contentScale = ContentScale.Crop,
                                loadingDrawable = R.drawable.ic_gray_loading,
                                errorDrawable = R.drawable.ic_gray_loading,
                                modifier = Modifier
                                        .aspectRatio(1.269f)
                                        .clickable { onPhotoSelected(it) }
                                        .testTag("image")
                        )
                    }
                }
            }
        }
    }
}

@MrtPreview
@Composable
private fun PhotoGalleryViewContentPreview() {
    BonvoyTheme {
        PhotoGalleryViewContent(
                PhotoGalleryInfoState(
                        photoGalleryListItems = listOf(
                                PhotoCategoryTabListItem("All", emptyList()),
                                PhotoCategoryTabListItem("Hotel View", emptyList()),
                                PhotoCategoryTabListItem("Suites", emptyList()),
                                PhotoCategoryTabListItem("Guest Rooms", emptyList()),
                                PhotoCategoryTabListItem("Services", emptyList()),
                                PhotoCategoryTabListItem("Features", emptyList()),
                                PhotoCategoryTabListItem("Dining", emptyList()),
                                PhotoCategoryTabListItem("Recreation and Fitness", emptyList()),
                        )
                ), {}, {}, {}
        )
    }
}