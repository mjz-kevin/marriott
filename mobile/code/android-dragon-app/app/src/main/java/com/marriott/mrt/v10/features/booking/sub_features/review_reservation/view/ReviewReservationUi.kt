package com.marriott.mrt.v10.features.booking.sub_features.review_reservation.view

import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInParent
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_components.composables.PrimaryButton
import com.marriott.mrt.bonvoy_components.composables.SecondaryButton
import com.marriott.mrt.bonvoy_components.core.BaseComposeUI
import com.marriott.mrt.bonvoy_components.layouts.ContentAwareCollapsableHeaderScreen
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.colors
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.generalDimens
import com.marriott.mrt.v10.features.booking.sub_features.review_reservation.view_model.ReviewReservationIntent
import com.marriott.mrt.v10.features.booking.sub_features.review_reservation.view_model.ReviewReservationIntentLambda
import com.marriott.mrt.v10.features.booking.sub_features.review_reservation.view_model.ReviewReservationState

class ReviewReservationUi(
    private val onBottomBarHeightChanged: (Dp) -> Unit = {},
) : BaseComposeUI<ReviewReservationState, ReviewReservationIntent>() {

    @Composable
    override fun BuildUI(
        state: ReviewReservationState,
        processIntent: ReviewReservationIntentLambda,
    ) {
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = colors.contentBackground,
            bottomBar = {
                ReviewReservationActionButtons(
                    state = state,
                    processIntent = processIntent,
                    onBottomBarHeightChanged = onBottomBarHeightChanged,
                )
            },
        ) { innerPadding ->
            val contentScrollState = rememberScrollState()
            ContentAwareCollapsableHeaderScreen(
                title = stringResource(state.toolbarTitleRes),
                leftIconNavigationResource = R.drawable.ic_arrow_back_10,
                leftNavigationContentDescriptionResource = R.string.BACK_ADA,
                onNavigationClick = {
                    processIntent(ReviewReservationIntent.OnNavigateBack)
                },
                contentScrollState = contentScrollState,
            ) { headerPadding, scrollState ->
                ReviewReservationContentList(
                    state = state,
                    scrollState = scrollState,
                    headerPaddingTop = headerPadding.calculateTopPadding(),
                    processIntent = processIntent,
                    modifier = Modifier.padding(bottom = innerPadding.calculateBottomPadding()),
                )
            }
        }
    }

    @Composable
    private fun ReviewReservationContentList(
        state: ReviewReservationState,
        scrollState: ScrollState,
        headerPaddingTop: Dp,
        processIntent: (ReviewReservationIntent) -> Unit,
        modifier: Modifier = Modifier,
    ) {
        val itemOffsets = rememberSaveable { mutableMapOf<Int, Int>() }

        if (state.scrollToIndex != null) {
            LaunchedEffect(state.scrollToIndex) {
                itemOffsets[state.scrollToIndex]?.run {
                    scrollState.animateScrollTo(this)
                }
                processIntent(ReviewReservationIntent.ScrollToIndexComplete)
            }
        }

        Column(
            modifier = modifier
                .fillMaxSize()
                .background(colors.contentBackground)
                .padding(top = headerPaddingTop)
                .verticalScroll(scrollState),
        ) {
            state.contentList.forEachIndexed { index, item ->
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .onGloballyPositioned { coordinates ->
                            itemOffsets[index] = coordinates.positionInParent().y.toInt()
                        },
                ) {
                    item.Content(processIntent = processIntent)
                }
            }
        }
    }

    @Composable
    private fun ReviewReservationActionButtons(
        state: ReviewReservationState,
        processIntent: ReviewReservationIntentLambda,
        onBottomBarHeightChanged: (Dp) -> Unit,
    ) {
        val density = LocalDensity.current
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(colors.contentBackground)
                .onGloballyPositioned { coordinates ->
                    onBottomBarHeightChanged(with(density) { coordinates.size.height.toDp() })
                },
        ) {
            HorizontalDivider(
                thickness = generalDimens.border_width_thin,
                color = colors.divider,
            )

            if (!state.isModifyingReservation) {
                PrimaryButton(
                    modifier = Modifier
                        .padding(
                            horizontal = generalDimens.space_large,
                            vertical = generalDimens.space_large,
                        )
                        .fillMaxWidth()
                        .semantics {
                            contentDescription = state.bookNowContentDescription
                        },
                    label = state.bookNowButtonText,
                    isLoading = state.bookNowButtonText == null,
                    enabled = state.bookNowButtonText != null,
                    onClick = {
                        processIntent(ReviewReservationIntent.OnBookNowClicked)
                    },
                )
            } else {
                PrimaryButton(
                    modifier = Modifier
                        .padding(
                            horizontal = generalDimens.space_xlarge,
                            vertical = generalDimens.space_medium,
                        )
                        .fillMaxWidth(),
                    label = stringResource(R.string.CONFIRM_CHANGES_UPDATE_RESERVATION_BUTTON_TITLE),
                    enabled = state.bookNowButtonText != null,
                    onClick = {
                        processIntent(ReviewReservationIntent.OnBookNowClicked)
                    },
                )

                SecondaryButton(
                    modifier = Modifier
                        .padding(
                            horizontal = generalDimens.space_xlarge,
                            vertical = generalDimens.space_medium,
                        )
                        .fillMaxWidth(),
                    label = stringResource(R.string.CANCEL_BUTTON_TITLE),
                    action = {
                        processIntent(ReviewReservationIntent.OnCancelClicked)
                    },
                )
            }
        }
    }
}
