package com.marriott.mrt.v10.features.wishlist.create_wishlist.view

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.painter.ColorPainter
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.rememberNestedScrollInteropConnection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_components.composables.Divider
import com.marriott.mrt.bonvoy_components.composables.Text
import com.marriott.mrt.bonvoy_components.composables.TextField
import com.marriott.mrt.bonvoy_components.dynamic_image.DynamicImage
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.colors
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.generalDimens
import com.marriott.mrt.bonvoy_components.theme.StaticBonvoyColors
import com.marriott.mrt.v10.core.persistence.models.wishlist.WishListMode
import com.marriott.mrt.v10.features.wishlist.create_wishlist.view_model.CreateWishListState
import com.marriott.mrt.v10.features.wishlist.create_wishlist.view_model.CreateWishListViewModel

@Composable
fun CreateWishListView(viewModel: CreateWishListViewModel) {
    val state by viewModel.viewState.observeAsState(viewModel.buildInitialState())
    CreateWishListBottomSheet(
            state,
            viewModel::onClickCreateNewWishList,
            viewModel.wishlistName,
            viewModel::onBackButtonClicked,
            viewModel::onClickRightButton
    )
}

@OptIn(ExperimentalComposeUiApi::class)
@Composable
fun CreateWishListBottomSheet(
        state: CreateWishListState,
        onClickCreateNewWishList: () -> Unit,
        wishlistName: (String) -> Unit,
        onBackButtonClicked: () -> Unit,
        onClickRightButton: () -> Unit
) {
    Column(
            modifier = Modifier
                    .fillMaxWidth()
                    .background(
                            colors.contentBackground, RoundedCornerShape(
                            generalDimens.border_radius_demi_xlarge,
                            generalDimens.border_radius_demi_xlarge
                    )
                    ).semantics { testTagsAsResourceId = true },
            horizontalAlignment = Alignment.CenterHorizontally
    ) {
        CreateWishListViewTitle(
                state = state,
                onBackNavigation = onBackButtonClicked,
                onSave = onClickRightButton
        )
        CreateWishListViewContent(
                state = state,
                onClickCreateNewWishList = onClickCreateNewWishList,
                wishlistName = wishlistName
        )
    }
}

@Composable
fun CreateWishListViewTitle(
        state: CreateWishListState,
        onBackNavigation: () -> Unit,
        onSave: () -> Unit,
) {
    Column(Modifier.fillMaxWidth()) {
        Box(
                Modifier
                        .padding(top = generalDimens.space_medium)
                        .size(47.dp, 4.dp)
                        .align(Alignment.CenterHorizontally)
                        .background(colors.iconAlt, RoundedCornerShape(50))
                        .testTag("grabBar")
        )
        Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier
                        .fillMaxWidth()
                        .height(generalDimens.space_xxlarge)
        ) {
            Icon(
                    painter = painterResource(R.drawable.ic_arrow_back_10),
                    contentDescription = stringResource(R.string.CLOSE_ADA),
                    tint = colors.iconDefault,
                    modifier = Modifier
                            .alpha(if (state.wishListMode == WishListMode.EDIT) 1f else 0f)
                            .padding(
                                    start = generalDimens.space_xlarge,
                                    end = generalDimens.space_large
                            )
                            .clickable(
                                    enabled = state.wishListMode == WishListMode.EDIT
                            ) { onBackNavigation() }
                            .testTag("closeButton")
            )

            state.titleId?.let {
                Text(
                        text = state.titleId,
                        type = Text.Type.SUB_TITLE,
                        textSize = Text.Size.MEDIUM,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                                .padding(top = generalDimens.space_large, bottom = 19.dp)
                                .weight(1f)
                                .testTag("bottomSheetTitle")
                                .semantics { heading() }
                )
            }
            Box(
                    modifier = Modifier.padding(
                            start = generalDimens.space_large, end = generalDimens.space_xlarge
                    )
            ) {
                if (state.isLoading.not() && state.rightButtonTextId != null) {
                    Text(
                            text = state.rightButtonTextId,
                            type = Text.Type.SUB_TITLE,
                            textSize = Text.Size.SMALL,
                            modifier = Modifier
                                    .clickable(role = Role.Button) {
                                        onSave()
                                    }.testTag("saveButton")
                    )
                }
                if (state.isLoading) {
                    CircularProgressIndicator(
                            color = StaticBonvoyColors.neutral_40,
                            strokeWidth = 2.dp,
                            modifier = Modifier
                                    .padding(2.dp)
                                    .size(20.dp)
                    )
                }
            }
        }
    }
    Divider()
}

@Composable
fun CreateWishListViewContent(
        state: CreateWishListState,
        onClickCreateNewWishList: () -> Unit,
        wishlistName: (String) -> Unit
) {

    Column(
            modifier = Modifier
                    .fillMaxWidth()
                    .nestedScroll(rememberNestedScrollInteropConnection())
    ) {
        Column {
            if (state.wishListMode == WishListMode.VIEW) {
                LazyColumn(
                        contentPadding = PaddingValues(
                                top = generalDimens.space_demi_xlarge,
                                bottom = generalDimens.space_xlarge
                        ),
                        modifier = Modifier
                                .fillMaxWidth()
                ) {
                    item {
                        Column(modifier = Modifier.padding(bottom = generalDimens.space_medium)) {
                            if (state.shouldDisplayNewWishlistLayout) {
                                Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(start = generalDimens.space_xlarge)
                                                .clickable(role = Role.Button) {
                                                    onClickCreateNewWishList()
                                                }
                                ) {
                                    Image(
                                            modifier = Modifier
                                                    .size(56.dp)
                                                    .border(
                                                            width = generalDimens.border_width_thin,
                                                            color = colors.cardBorderDefault,
                                                            shape = RoundedCornerShape(
                                                                    generalDimens.border_radius_m
                                                            )
                                                    ),
                                            colorFilter = ColorFilter.tint(colors.iconAction),
                                            contentScale = ContentScale.Inside,
                                            painter = painterResource(R.drawable.ic_button_plus_10),
                                            contentDescription = stringResource(
                                                    R.string.WISHLIST_CREATE_NEW_WISHLIST_TITLE
                                            )
                                    )
                                    Text(
                                            text = stringResource(
                                                    R.string.WISHLIST_CREATE_NEW_WISHLIST_TITLE
                                            ),
                                            type = Text.Type.SUB_TITLE,
                                            textSize = Text.Size.MEDIUM,
                                            modifier = Modifier
                                                    .padding(start = generalDimens.space_large)
                                    )
                                }
                            }
                            if (state.isMaxLimitReached) {
                                Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(
                                                        horizontal = generalDimens.space_xlarge,
                                                        vertical = generalDimens.space_medium
                                                )

                                ) {
                                    Icon(
                                            painter = painterResource(R.drawable.ic_alert_10),
                                            contentDescription = null,
                                            modifier = Modifier.size(generalDimens.space_demi_xlarge),
                                            tint = StaticBonvoyColors.neutral_40
                                    )
                                    Spacer(modifier = Modifier.width(generalDimens.space_small))
                                    Text(
                                            text = stringResource(
                                                    R.string.WISHLIST_ERROR_WISHLIST_LIMIT
                                            ),
                                            type = Text.Type.LABEL,
                                            textSize = Text.Size.X_SMALL,
                                            modifier = Modifier.fillMaxWidth()
                                    )
                                }
                            }
                        }
                    }
                    items(state.wishListItems) {
                        WishListSaveToItemView(it)
                    }
                }
            } else {
                Row(
                        modifier = Modifier
                                .padding(horizontal = generalDimens.space_xlarge)
                                .padding(bottom = 77.dp)
                ) {
                    DynamicImage(
                            url = state.newWishlistImageURL,
                            modifier = Modifier
                                    .padding(top = generalDimens.space_xlarge)
                                    .size(80.dp)
                                    .clip(RoundedCornerShape(generalDimens.border_radius_m))
                                    .testTag("bottomSheetImage"),
                            loadingPainter = ColorPainter(StaticBonvoyColors.neutral_20),
                            errorPainter = ColorPainter(StaticBonvoyColors.neutral_20),
                            contentScale = ContentScale.Crop
                    )

                    val context = LocalContext.current
                    TextField(
                            text = state.wishlistName,
                            type = TextField.Type.CLEAR,
                            modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(
                                            start = generalDimens.space_large,
                                            top = generalDimens.space_xlarge
                                    )
                                    .align(Alignment.CenterVertically)
                                    .clickable(enabled = !state.isLoading) {}
                                    .focusable(enabled = !state.isLoading)
                                    .semantics {
                                        contentDescription = context.getString(
                                                R.string.WISHLIST_ADA_CREATE_NEW_WISHLIST_NAME_CONTENT_DESCRIPTION
                                        )
                                    }
                                    .testTag("bottomSheetTextField"),
                            hint = stringResource(R.string.CREATE_YOUR_WISHLIST_TITLE_HINT),
                            error = state.wishListNameError,
                            onValueChange = { value ->
                                wishlistName(value)
                            }
                    )
                }
            }
        }
    }
}

@Preview
@Composable
private fun CreateWishListViewContentPreview() {
    BonvoyTheme {
        Column {
            CreateWishListBottomSheet(
                    state = CreateWishListState(
                            titleId = R.string.WISHLIST_SAVE_TO_TITLE,
                            rightButtonTextId = R.string.GENERAL_SAVE_BUTTON,
                            isLoading = false,
                            wishListMode = WishListMode.VIEW,
                            wishlistMaximumCount = 3
                    ), {}, {}, {}) { }
            CreateWishListBottomSheet(
                    state = CreateWishListState(
                            titleId = R.string.WISHLIST_SAVE_TO_TITLE,
                            rightButtonTextId = R.string.GENERAL_SAVE_BUTTON,
                            isLoading = false,
                            wishListMode = WishListMode.EDIT,
                            wishlistMaximumCount = 3
                    ), {}, {}, {}) { }
            CreateWishListBottomSheet(
                    state = CreateWishListState(
                            titleId = R.string.WISHLIST_SAVE_TO_TITLE,
                            rightButtonTextId = R.string.GENERAL_SAVE_BUTTON,
                            isLoading = true,
                            wishListMode = WishListMode.VIEW,
                            wishlistMaximumCount = 3
                    ), {}, {}, {}) { }
        }
    }
}