package com.marriott.mrt.v10.features.booking.sub_features.group_reservations.view

import android.content.res.Configuration
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_components.extension.interceptAllTouch
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.colors
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.generalDimens
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.textStyles
import com.marriott.mrt.v10.features.booking.sub_features.group_reservations.view.items.GroupReservationLandingImageHeaderItem
import com.marriott.mrt.v10.features.booking.sub_features.group_reservations.view_model.GroupReservationLandingState
import com.marriott.mrt.v10.features.booking.sub_features.group_reservations.view_model.GroupReservationViewModel

private const val TOOL_BAR_HEIGHT = 88

@Composable
fun GroupReservationScreen(
    viewModel: GroupReservationViewModel = viewModel(),
) {
    val state by viewModel.viewState.observeAsState()

    state?.run {
        GroupReservationScreenInternal(
            state = this,
            onBackClicked = viewModel::onBackClicked,
        )
    }
}

@Composable
private fun GroupReservationScreenInternal(
    state: GroupReservationLandingState,
    onBackClicked: () -> Unit,
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(color = colors.contentBackground),
    ) {
        if (state.isLoading) {
            GroupReservationLandingSkeleton()

            BackButton(
                isShowToolbar = false,
                onBackClicked = onBackClicked,
            )
        } else {
            var eventImagesIndex by remember { mutableIntStateOf(-1) }
            var eventImagesHeight by remember { mutableIntStateOf(0) }
            val offsetHeight = with(LocalDensity.current) {
                val generalDimens = generalDimens
                remember { generalDimens.space_xlarge.toPx() }
            }

            val lazyListState = rememberLazyListState()

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                state = lazyListState,
            ) {
                itemsIndexed(
                    items = state.items,
                    contentType = { _, item -> item.contentType },
                    key = { index, item -> item.key(index) }
                ) { index, item ->
                    if (item is GroupReservationLandingImageHeaderItem) {
                        eventImagesIndex = index
                        Box(
                            modifier = Modifier.onSizeChanged { eventImagesHeight = it.height },
                        ) {
                            item.Content()
                        }
                    } else {
                        item.Content()
                    }
                }
            }

            val isShowToolbar by remember(key1 = eventImagesIndex) {
                derivedStateOf {
                    when {
                        eventImagesIndex < 0 -> false
                        eventImagesHeight == 0 -> false
                        lazyListState.firstVisibleItemIndex > eventImagesIndex -> true
                        lazyListState.firstVisibleItemIndex == eventImagesIndex &&
                            lazyListState.firstVisibleItemScrollOffset >= eventImagesHeight - offsetHeight -> true

                        else -> false
                    }
                }
            }
            Header(
                title = state.eventName.orEmpty(),
                isShowToolbar = isShowToolbar,
                onBackClicked = onBackClicked,
            )
            BackButton(
                isShowToolbar = isShowToolbar,
                onBackClicked = onBackClicked,
            )
        }
    }
}

@Composable
private fun Header(
    title: String,
    isShowToolbar: Boolean,
    onBackClicked: () -> Unit,
) {
    AnimatedVisibility(
        modifier = Modifier
            .fillMaxWidth()
            .height(TOOL_BAR_HEIGHT.dp),
        visible = isShowToolbar,
        enter = slideInVertically { -it },
        exit = slideOutVertically { -it },
    ) {
        Toolbar(
            onBackClicked = onBackClicked,
            title = title,
        )
    }
}

@Composable
private fun BackButton(
    isShowToolbar: Boolean,
    onBackClicked: () -> Unit,
) {
    AnimatedVisibility(
        modifier = Modifier
            .padding(
                top = generalDimens.space_xxlarge,
                start = generalDimens.space_xlarge,
            )
            .clip(RoundedCornerShape(generalDimens.border_radius_m)),
        visible = isShowToolbar.not(),
        enter = fadeIn(),
        exit = fadeOut(),
    ) {
        Box(
            modifier = Modifier.clickable(onClick = onBackClicked),
            contentAlignment = Alignment.Center,
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .background(color = colors.overlayBlur)
                    .blur(radius = 25.dp),
            )

            Icon(
                painter = painterResource(R.drawable.ic_arrow_back_10),
                contentDescription = null,
                tint = Color.White,
            )
        }
    }
}

@Composable
private fun Toolbar(
    title: String,
    onBackClicked: () -> Unit,
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.contentBackground)
            .interceptAllTouch()
            .statusBarsPadding(),
    ) {
        IconButton(
            modifier = Modifier
                .padding(start = generalDimens.space_demi_xlarge)
                .align(Alignment.CenterStart),
            onClick = onBackClicked,
        ) {
            Icon(
                modifier = Modifier.padding(all = generalDimens.space_medium),
                painter = painterResource(R.drawable.ic_arrow_back_10),
                contentDescription = null,
                tint = colors.iconDefault,
            )
        }

        Text(
            modifier = Modifier
                .padding(horizontal = generalDimens.space_xxlarge)
                .align(Alignment.Center),
            text = title,
            style = textStyles.textSubTitleMedium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )

        HorizontalDivider(
            modifier = Modifier
                .padding(horizontal = generalDimens.space_xlarge)
                .align(Alignment.BottomCenter),
            color = colors.divider,
        )
    }
}

@Preview(uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
fun GroupReservationScreenPreview() {
    BonvoyTheme {
        GroupReservationScreenInternal(
            state = GroupReservationLandingState(
                eventName = "测试活动名称",
                items = listOf(
                    mockImageHeaderData(),
                    mockDetailsData(),
                    mockErrorData(),
                ),
                isLoading = false,
            ),
            onBackClicked = {},
        )
    }
}
