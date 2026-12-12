package com.marriott.mrt.v10.features.loyalty.account_hub.profile_hub.view

import android.content.res.Configuration
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.ExperimentalMaterialApi
import androidx.compose.material.pullrefresh.PullRefreshIndicator
import androidx.compose.material.pullrefresh.pullRefresh
import androidx.compose.material.pullrefresh.rememberPullRefreshState
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.marriott.components.generic_adapter.GenericItem
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_components.composables.Card
import com.marriott.mrt.bonvoy_components.composables.Divider
import com.marriott.mrt.bonvoy_components.composables.ListLink
import com.marriott.mrt.bonvoy_components.composables.LoyaltyGradient
import com.marriott.mrt.bonvoy_components.composables.LoyaltyGradientRatio
import com.marriott.mrt.bonvoy_components.composables.PrimaryButton
import com.marriott.mrt.bonvoy_components.composables.SkeletonLoader
import com.marriott.mrt.bonvoy_components.composables.Text
import com.marriott.mrt.bonvoy_components.extension.applyIf
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.colors
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.generalDimens
import com.marriott.mrt.bonvoy_components.theme.LocalBrandColorOverrides
import com.marriott.mrt.bonvoy_components.theme.StaticBonvoyColors
import com.marriott.mrt.bonvoy_components.theme.brand.BrandColorOverrides
import com.marriott.mrt.v10.features.loyalty.account_hub.profile_hub.viewModel.ProfileHubState
import com.marriott.mrt.v10.features.loyalty.account_hub.profile_hub.viewModel.ProfileHubViewModel
import com.marriott.mrt.v10.features.loyalty.account_hub.profile_hub.viewModel.adapter_model.ProfileHubDebugMenuItem
import com.marriott.mrt.v10.features.loyalty.account_hub.profile_hub.viewModel.adapter_model.ProfileHubDebugMenuItemActions
import com.marriott.mrt.v10.features.loyalty.account_hub.profile_hub.viewModel.adapter_model.ProfileHubMemberRelationshipTileItem
import com.marriott.mrt.v10.features.loyalty.account_hub.profile_hub.viewModel.adapter_model.ProfileHubMenu
import com.marriott.mrt.v10.features.loyalty.account_hub.profile_hub.viewModel.adapter_model.ProfileHubMenuActions
import com.marriott.mrt.v10.features.loyalty.account_hub.profile_hub.viewModel.adapter_model.ProfileHubMenuTileItem
import com.marriott.mrt.v10.ui.common.recycler_view.adapter_model.SkeletonLoaderItem
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

const val ANIMATION_DURATION = 500
val PROFILE_OFFSET_MAX = 120.dp
val MENU_OFFSET_MAX = 500.dp
const val MAX_DESIGNATION_SIZE_COLLAPSED = 3
const val DESIGNATIONS_ANIMATION_DURATION = 150

@Composable
fun ProfileHubView(viewModel: ProfileHubViewModel) {
    val state by viewModel.viewState.observeAsState(viewModel.buildInitialState())

    ProfileHubViewContent(
            state,
            viewModel::navigateBack,
            viewModel::refreshProfileHubDetails,
            viewModel::onClickSequenceCompleted,
            viewModel::triggerAnimationStarted,
            viewModel::triggerAnimationEnded,
            viewModel::copyMemberNumberToClipboard,
            viewModel::navigateToMessageDialogPage
    )
}

@OptIn(ExperimentalMaterialApi::class, ExperimentalFoundationApi::class,
       ExperimentalComposeUiApi::class
)
@Composable
fun ProfileHubViewContent(
        state: ProfileHubState,
        navigateBack: () -> Unit,
        onPullRefresh: () -> Unit,
        onClickSequenceComplete: () -> Unit,
        onAnimationStart: () -> Unit,
        onAnimationEnd: () -> Unit,
        copyMemberNumberToClipboard: (String) -> Unit,
        onICPIconClick: () -> Unit
) {
    // PullToRefresh Variables
    val refreshScope = rememberCoroutineScope()
    var refreshing by remember { mutableStateOf(state.isRefreshing) }
    LaunchedEffect(state.isRefreshing) {
        refreshing = state.isRefreshing
    }
    val refreshState =
            rememberPullRefreshState(refreshing, { refreshScope.launch { onPullRefresh() } })

    // Animation Variables
    var initialMenuOffset by remember { mutableStateOf(0.dp) }
    var initialProfileOffset by remember { mutableStateOf(PROFILE_OFFSET_MAX) }
    var targetMenuOffset by remember { mutableStateOf(0.dp) }
    var targetProfileOffset by remember { mutableStateOf(0.dp) }
    var initialAlpha by remember { mutableStateOf(0f) }
    var targetAlpha by remember { mutableStateOf(1f) }

    // Height of the box above menu items
    var profileSectionHeight: Dp? by remember { mutableStateOf(null) }

    var triggerAnimation by remember { mutableStateOf(false) }
    // Needed to handle animating in reverse after returning from sub screen
    var useAnimatedValues by remember { mutableStateOf(false) }
    var profileSizeChangeIncrement by remember { mutableStateOf(0) }

    // state.shouldAnimate is maintained by the fragment to only animate on first entering screen
    LaunchedEffect(state.shouldAnimate, triggerAnimation, profileSizeChangeIncrement) {
        if (state.shouldAnimate) {
            initialMenuOffset = 0.dp
            targetMenuOffset = profileSectionHeight ?: MENU_OFFSET_MAX
            initialProfileOffset = PROFILE_OFFSET_MAX
            targetProfileOffset = 0.dp
            initialAlpha = 0f
            targetAlpha = 1f
            if (triggerAnimation) {
                onAnimationStart()
                delay(ANIMATION_DURATION.toLong())
                onAnimationEnd()
            }
        } else if (!triggerAnimation) {
            initialMenuOffset = profileSectionHeight ?: MENU_OFFSET_MAX
            targetMenuOffset = 0.dp
            initialProfileOffset = 0.dp
            targetProfileOffset = PROFILE_OFFSET_MAX
            initialAlpha = 1f
            targetAlpha = 0f
        }
    }

    val animatedMenuOffset by animateDpAsState(
            targetValue = if (triggerAnimation || useAnimatedValues) targetMenuOffset else initialMenuOffset,
            animationSpec = tween(durationMillis = ANIMATION_DURATION, easing = LinearEasing)
    )

    val animatedProfileOffset by animateDpAsState(
            targetValue = if (triggerAnimation || useAnimatedValues) targetProfileOffset else initialProfileOffset,
            animationSpec = tween(durationMillis = ANIMATION_DURATION, easing = LinearEasing)
    )

    val animatedAlpha by animateFloatAsState(
            targetValue = if (triggerAnimation || useAnimatedValues) targetAlpha else initialAlpha,
            animationSpec = tween(
                    durationMillis = ANIMATION_DURATION, easing = LinearOutSlowInEasing
            )
    )

    LaunchedEffect(profileSectionHeight) {
        if (profileSectionHeight != null && profileSectionHeight!!.value > 0 && state.shouldAnimate) {
            triggerAnimation = true
            profileSizeChangeIncrement++
        }
    }

    val coroutineScope = rememberCoroutineScope()
    val density = LocalDensity.current

    ClickSequenceView(onCompletion = onClickSequenceComplete) {
        Box(Modifier.pullRefresh(refreshState)) {
            Column(
                    Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                            .semantics { testTagsAsResourceId = true }
                            .testTag("profileHubScroll")
            ) {
                Box(Modifier.fillMaxSize()) {
                    Box(
                            Modifier
                                    .height(800.dp)
                                    .fillMaxWidth()
                                    .align(Alignment.TopCenter)
                                    .applyIf(state.isLoadingData) {
                                        background(StaticBonvoyColors.neutral_10)
                                }
                    ) {
                        if (!state.isLoadingData) {
                            LoyaltyGradient(
                                    tier = state.loyaltyTier,
                                    ratio = LoyaltyGradientRatio.RATIO_1_2_5,
                                    modifier = Modifier.fillMaxSize(),
                            )
                        }
                    }
                    Box(
                            Modifier
                                    .fillMaxWidth()
                                    .padding(top = generalDimens.space_xxlarge)
                    ) {
                        Column(Modifier.fillMaxWidth()) {
                            Box(Modifier.fillMaxSize()) {
                                Column(
                                        Modifier
                                                .padding(horizontal = generalDimens.space_xlarge)
                                                .padding(bottom = generalDimens.space_large)
                                                .onGloballyPositioned { coordinates ->
                                                    // Measure height of the first box
                                                    val heightPx = coordinates.size.height
                                                    profileSectionHeight =
                                                            with(density) { heightPx.toDp() }
                                                }) {
                                    // Close
                                    Icon(
                                            painter = painterResource(R.drawable.ic_close_10),
                                            contentDescription = stringResource(R.string.CLOSE_ADA),
                                            tint = colorResource(id = state.closeTintColor),
                                            modifier = Modifier
                                                    .align(Alignment.End)
                                                    .clickable {
                                                        onAnimationStart()
                                                        triggerAnimation = !triggerAnimation
                                                        useAnimatedValues = true
                                                        coroutineScope.launch {
                                                            delay(ANIMATION_DURATION.toLong())
                                                            navigateBack()
                                                        }
                                                    }
                                                    .testTag("close")
                                    )
                                    // Profile Icon
                                    Box(
                                            Modifier
                                                    .fillMaxWidth()
                                                    .padding(
                                                            top = generalDimens.space_large
                                                    )
                                                    .align(Alignment.CenterHorizontally)
                                                    .testTag("profileIcon")
                                    ) {
                                        if (state.isLoadingData) {
                                            SkeletonLoader(
                                                    Modifier
                                                            .size(44.dp)
                                                            .align(Alignment.Center)
                                                            .clip(RoundedCornerShape(22.dp))
                                            )
                                        } else {
                                            Box(
                                                    Modifier
                                                            .fillMaxWidth()
                                                            .offset {
                                                                if (state.shouldAnimate || useAnimatedValues) IntOffset(
                                                                        x = 0,
                                                                        y = animatedProfileOffset.toPx()
                                                                                .toInt()
                                                                ) else IntOffset.Zero
                                                            }
                                                            .alpha(if (state.shouldAnimate || useAnimatedValues) animatedAlpha else 1f)
                                            ) {
                                                Image(
                                                        modifier = Modifier
                                                                .size(44.dp)
                                                                .align(Alignment.Center),
                                                        painter = painterResource(
                                                                id = R.drawable.ic_profile_member_background_10
                                                        ), contentDescription = ""
                                                )
                                                Image(
                                                        modifier = Modifier
                                                                .align(Alignment.Center)
                                                                .testTag("eliteStatus"),
                                                        painter = painterResource(
                                                                id = R.drawable.ic_ico_elitestatus_10
                                                        ),
                                                        contentDescription = "",
                                                        colorFilter = state.iconTintColor?.let {
                                                            ColorFilter.tint(colorResource(it))
                                                        }
                                                )
                                                state.lifetimeStatusBadgeDrawable?.let {
                                                    if (it != Int.MIN_VALUE) {
                                                        Image(
                                                                modifier = Modifier
                                                                        .padding(
                                                                                start = generalDimens.space_xlarge,
                                                                                top = generalDimens.space_xlarge
                                                                        )
                                                                        .align(Alignment.Center),
                                                                painter = painterResource(
                                                                        id = it
                                                                ),
                                                                contentDescription = null
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }
                                    // Profile Info/Skeleton
                                    if (state.isLoadingData) {
                                        Column(
                                                Modifier.fillMaxWidth(),
                                                horizontalAlignment = Alignment.CenterHorizontally
                                        ) {
                                            SkeletonLoader(
                                                    Modifier
                                                            .padding(
                                                                    top = generalDimens.space_large
                                                            )
                                                            .size(233.dp, 24.dp)
                                                            .clip(
                                                                    RoundedCornerShape(
                                                                            generalDimens.border_radius_card_default
                                                                    )
                                                            )
                                            )
                                            SkeletonLoader(
                                                    Modifier
                                                            .padding(
                                                                    top = generalDimens.space_small
                                                            )
                                                            .size(156.dp, 12.dp)
                                                            .clip(
                                                                    RoundedCornerShape(
                                                                            generalDimens.border_radius_card_default
                                                                    )
                                                            )
                                            )
                                            SkeletonLoader(
                                                    Modifier
                                                            .padding(
                                                                    top = generalDimens.space_small,
                                                                    bottom = generalDimens.space_large
                                                            )
                                                            .size(78.dp, 12.dp)
                                                            .clip(
                                                                    RoundedCornerShape(
                                                                            generalDimens.border_radius_card_default
                                                                    )
                                                            )
                                            )
                                        }
                                    } else {
                                        Column(
                                                Modifier
                                                        .fillMaxWidth()
                                                        .offset {
                                                            if (state.shouldAnimate || useAnimatedValues) IntOffset(
                                                                    x = 0,
                                                                    y = animatedProfileOffset.toPx()
                                                                            .toInt()
                                                            ) else IntOffset.Zero
                                                        }
                                                        .alpha(if (state.shouldAnimate || useAnimatedValues) animatedAlpha else 1f)
                                        ) {
                                            Text(
                                                    modifier = Modifier
                                                            .fillMaxWidth()
                                                            .padding(
                                                                    top = generalDimens.space_large
                                                            )
                                                            .testTag("memberName"),
                                                    text = state.memberName ?: "",
                                                    type = Text.Type.TITLE,
                                                    textSize = Text.Size.SMALL,
                                                    overflow = TextOverflow.Ellipsis,
                                                    textAlign = TextAlign.Center,
                                                    colorType = Text.ColorType.CUSTOM(
                                                            StaticBonvoyColors.base_20
                                                    )
                                            )
                                            Text(
                                                    modifier = Modifier
                                                            .fillMaxWidth()
                                                            .padding(
                                                                    top = generalDimens.space_small
                                                            )
                                                            .testTag("memberJoinDate"),
                                                    text = state.memberSinceText ?: "",
                                                    type = Text.Type.BODY,
                                                    textSize = Text.Size.SMALL,
                                                    overflow = TextOverflow.Ellipsis,
                                                    textAlign = TextAlign.Center,
                                                    colorType = Text.ColorType.CUSTOM(
                                                            StaticBonvoyColors.base_20
                                                    )
                                            )
                                            if (state.memberNumber.isNullOrEmpty().not()) {
                                                Row(
                                                        modifier = Modifier
                                                                .fillMaxWidth()
                                                                .padding(
                                                                        top = generalDimens.space_small,
                                                                        bottom = generalDimens.space_large
                                                                ),
                                                        horizontalArrangement = Arrangement.Center,
                                                        verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    Text(
                                                            modifier = Modifier
                                                                    .wrapContentSize()
                                                                    .applyIf(
                                                                            state.memberNumberAda != null
                                                                    ) {
                                                                        semantics {
                                                                            contentDescription =
                                                                                    state.memberNumberAda!!
                                                                        }
                                                                    }
                                                                            .testTag("accountNumber"),
                                                            text = state.memberNumber,
                                                            type = Text.Type.BODY,
                                                            textSize = Text.Size.SMALL,
                                                            overflow = TextOverflow.Ellipsis,
                                                            textAlign = TextAlign.Center,
                                                            colorType = Text.ColorType.CUSTOM(
                                                                    StaticBonvoyColors.base_20
                                                            ),
                                                    )
                                                    Box(
                                                            modifier = Modifier
                                                                    .padding(
                                                                            start = generalDimens.space_small
                                                                    )
                                                                    .clickable {
                                                                        copyMemberNumberToClipboard(
                                                                                state.memberNumber
                                                                        )
                                                                    }.testTag("copyNumberIcon"),
                                                            contentAlignment = Alignment.Center
                                                    ) {
                                                        Icon(
                                                                modifier = Modifier
                                                                        .size(
                                                                                generalDimens.space_demi_large
                                                                        ),
                                                                painter = painterResource(
                                                                        id = R.drawable.ic_copy
                                                                ),
                                                                contentDescription = null,
                                                                tint = colors.iconDefaultInverse,
                                                        )
                                                    }
                                                }
                                            }
                                            DesignationSection(state)
                                        }
                                    }
                                }
                                // Profile Menu Items Card
                                Box(
                                        Modifier
                                                .fillMaxSize()
                                                .offset {
                                                    if (state.shouldAnimate || useAnimatedValues) IntOffset(
                                                            x = 0,
                                                            y = animatedMenuOffset.toPx().toInt()
                                                    ) else if (profileSectionHeight != null) IntOffset(
                                                            x = 0, y = profileSectionHeight!!.toPx()
                                                            .toInt()
                                                    ) else IntOffset.Zero
                                                }
                                                .padding(top = generalDimens.space_xlarge)
                                ) {
                                    ProfileHubMenuItemsCardView(
                                            state.profileHubMenuItems, profileSectionHeight
                                    )
                                }
                            }
                            ProfileHubICPInfoView(
                                    modifier = Modifier.padding(
                                            horizontal = generalDimens.space_xlarge
                                    ),
                                    appVersion = state.appVersion,
                                    onICPIconClick = onICPIconClick
                            )
                        }
                    }
                }
            }
            PullRefreshIndicator(refreshing, refreshState, Modifier.align(Alignment.TopCenter))
        }
    }
}

@Composable
private fun DesignationSection(state: ProfileHubState) {
    var expanded by remember(state.memberRelationships) { mutableStateOf(false) }
    val displayDesignationList = if (expanded) {
        state.memberRelationships
    } else {
        state.memberRelationships.take(MAX_DESIGNATION_SIZE_COLLAPSED)
    }
    Column {
        Column(modifier = Modifier.animateContentSize(tween(DESIGNATIONS_ANIMATION_DURATION))) {
            displayDesignationList.forEachIndexed() { index, relationship ->
                MemberRelationshipItemView(
                    state.isLoadingData,
                    relationship as ProfileHubMemberRelationshipTileItem,
                    index == 0,
                    state.memberRelationships.size <= MAX_DESIGNATION_SIZE_COLLAPSED && index == state.memberRelationships.size - 1
                )
            }
        }

        if (state.memberRelationships.size > MAX_DESIGNATION_SIZE_COLLAPSED) {
            DesignationCollapsableHandlerView(
                loading = state.isLoadingData,
                expanded = expanded,
                onClick = {
                    expanded = !expanded
                }
            )
        }
    }
}

@Composable
private fun DesignationCollapsableHandlerView(
    loading: Boolean,
    expanded: Boolean,
    onClick: () -> Unit,
) {
    val boxShape = RoundedCornerShape(bottomStart = 14.dp, bottomEnd = 14.dp)
    Row(
        Modifier
            .fillMaxWidth()
            .height(35.dp)
            .applyIf(!loading) {
                background(Color(0x33000000), shape = boxShape)
            }
            .padding(
                horizontal = generalDimens.space_large,
                vertical = generalDimens.space_medium
            )
            .clickable(onClick = onClick),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Spacer(Modifier.weight(1f))
        Text(
            text = stringResource(
                if (expanded) {
                    R.string.QRV_DESIGNATION_LIST_COLLAPSE
                } else {
                    R.string.QRV_DESIGNATION_LIST_SEE_ALL
                }
            ),
            type = Text.Type.BODY,
            textSize = Text.Size.X_SMALL,
            colorType = Text.ColorType.CUSTOM(StaticBonvoyColors.base_20),
        )
        Icon(
            painter = painterResource(
                if (expanded) {
                    R.drawable.ic_dropdown_up_10
                } else {
                    R.drawable.ic_dropdown_down_10
                }
            ),
            contentDescription = null,
            tint = StaticBonvoyColors.base_20,
            modifier = Modifier.size(16.dp)
        )
        Spacer(Modifier.weight(1f))
    }
}

@Composable
private fun ProfileHubICPInfoView(
        modifier: Modifier,
        appVersion: String,
        onICPIconClick: () -> Unit
) {
    Column(
            modifier = modifier
    ) {
        Text(
                modifier = Modifier.padding(
                        bottom = generalDimens.space_medium
                ),
                text = appVersion,
                type = Text.Type.BODY,
                textSize = Text.Size.X_SMALL,
                colorType = Text.ColorType.ALTERNATE
        )
        Row(
                modifier = Modifier.padding(
                        bottom = generalDimens.space_medium
                ),
                verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                    text = stringResource(R.string.PROFILE_HUB_ICP_INFO),
                    type = Text.Type.LABEL,
                    textSize = Text.Size.SMALL
            )
            Box(
                    modifier = Modifier
                            .clickable { onICPIconClick() }
                            .padding(horizontal = dimensionResource(R.dimen.space_medium))
            ) {
                Icon(
                        painter = painterResource(id = R.drawable.ic_icp_tooltip_10),
                        contentDescription = stringResource(R.string.BUTTON_ADA),
                        tint = colors.alternateTextInverse,
                        modifier = Modifier.testTag("disclaimerButton")
                )
            }
        }

        Text(
                modifier = Modifier.padding(
                        bottom = generalDimens.space_demi_xlarge
                ).testTag("licenseDisclosure"),
                text = stringResource(
                        id = R.string.SETTINGS_PAGE_DISCLOSURE_LABEL
                ),
                type = Text.Type.BODY,
                textSize = Text.Size.X_SMALL,
                colorType = Text.ColorType.ALTERNATE
        )
    }
}

@SuppressWarnings("LongMethod")
@Composable
private fun MemberRelationshipItemView(
    loading: Boolean,
    relationship: ProfileHubMemberRelationshipTileItem,
    isFirstRelationship: Boolean,
    isLastItem: Boolean
) {
    val boxShape = when {
        isFirstRelationship && isLastItem -> RoundedCornerShape(14.dp)
        isFirstRelationship -> RoundedCornerShape(topStart = 14.dp, topEnd = 14.dp)
        isLastItem -> RoundedCornerShape(bottomStart = 14.dp, bottomEnd = 14.dp)
        else -> RectangleShape
    }

    Row(
            Modifier
                    .fillMaxWidth()
                    .applyIf(!loading) {
                        background(Color(0x33000000), shape = boxShape)
                    }
                    .padding(
                            horizontal = generalDimens.space_large,
                            vertical = generalDimens.space_medium
                    )
                    .clickable(
                            enabled = relationship.totalNightsVisibility && relationship.actions != null
                    ) { relationship.setLifetimeStatusItemClick() }
                    .semantics { contentDescription = relationship.contentDescription },
            verticalAlignment = Alignment.CenterVertically
    ) {
        if (relationship.relationshipText.isNullOrEmpty().not()) {
            Icon(
                    painter = painterResource(id = relationship.relationshipImage),
                    contentDescription = null,
                    tint = StaticBonvoyColors.base_20,
                    modifier = Modifier
                            .padding(8.dp)
                            .size(generalDimens.space_large)
                            .testTag("lifetimeIcon")
            )
            Text(
                    text = relationship.relationshipText, type = Text.Type.BODY,
                    textSize = Text.Size.X_SMALL,
                    colorType = Text.ColorType.CUSTOM(StaticBonvoyColors.base_20),
                    modifier = Modifier
                            .weight(1f)
                            .testTag("lifetimeProgress")
            )
            Text(
                    text = relationship.totalNights, type = Text.Type.LABEL,
                    textSize = Text.Size.X_SMALL,
                    colorType = Text.ColorType.CUSTOM(StaticBonvoyColors.base_20),
                    modifier = Modifier.testTag("nightsCount")

            )
            if (relationship.totalNightsVisibility) {
                Icon(
                        painter = painterResource(R.drawable.ic_arrow_right_10),
                        contentDescription = null,
                        modifier = Modifier
                                .size(generalDimens.space_large)
                                .padding(start = 4.dp),
                        tint = StaticBonvoyColors.base_20
                )
            }
        }
    }
    if (relationship.dividerVisibility && !isLastItem) {
        Divider(
                Modifier
                        .alpha(.1f)
        )
    }
}

@Composable
private fun ProfileHubMenuItemsCardView(items: List<GenericItem>, addedBottomPadding: Dp?) {
    Card(
            modifier = Modifier.fillMaxSize(),
            type = Card.Type.TYPE_11
    ) {
        Column(
                Modifier
                        .fillMaxSize()
                        .padding(generalDimens.space_xlarge),
                horizontalAlignment = Alignment.CenterHorizontally
        ) {
            items.forEach { item ->
                when (item) {
                    is ProfileHubMenuTileItem -> ProfileHubMenuItemView(item)
                    is ProfileHubDebugMenuItem -> {
                        val colorOverrides = BrandColorOverrides(
                                background = colorResource(item.backgroundColor)
                        )
                        CompositionLocalProvider(
                                LocalBrandColorOverrides provides colorOverrides
                        ) {
                            PrimaryButton(
                                    modifier = Modifier.padding(
                                            top = generalDimens.space_large,
                                            bottom = generalDimens.space_xlarge
                                    ),
                                    label = stringResource(item.buttonText)
                            ) {
                                item.actions.onDebugMenuItemClicked()
                            }
                        }
                    }

                    is SkeletonLoaderItem -> ProfileHubMenuSkeletonView()
                }
            }
            if (addedBottomPadding != null) {
                Spacer(Modifier.height(addedBottomPadding))
            }
        }
    }
}

@Composable
private fun ProfileHubMenuItemView(item: ProfileHubMenuTileItem) {
    Column(
            Modifier.fillMaxWidth()
    ) {
        item.categoryTitle?.let {
            Text(
                    modifier = Modifier
                            .padding(
                                    top = dimensionResource(id = item.topMargin),
                                    bottom = generalDimens.space_medium
                            )
                            .testTag("sectionTitle"),
                    text = stringResource(item.categoryTitle),
                    type = Text.Type.OVERLINE,
                    textSize = Text.Size.SMALL,
                    colorType = Text.ColorType.INVERSE
            )
        }
        ListLink(
                header1 = item.menuTitle?.let { stringResource(it) },
                startImage = if (item.menuStartIcon != Int.MIN_VALUE) {
                    {
                        Icon(
                                painter = painterResource(id = item.menuStartIcon),
                                contentDescription = null,
                                tint = colors.iconDefault,
                                modifier = Modifier.testTag("listLinkIcon")
                        )
                    }
                } else null,
                endImage = {
                    Icon(
                            painter = painterResource(id = R.drawable.ic_arrow_right_10),
                            contentDescription = null,
                            tint = colors.iconDefault
                    )
                },
                bodyStyle = BonvoyTheme.textStyles.textSubTitleLarge.copy(
                        color = colors.defaultText
                ),
                autosizeText = false,
                horizontalDivider = item.isDividerVisible
        ) {
            item.actions.onMenuClicked(item.profileHubMenu)
        }
        if (!item.isDividerVisible) {
            Spacer(Modifier.height(generalDimens.space_large))
        }
    }
}

@Composable
private fun ProfileHubMenuSkeletonView() {
    Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.Start) {
        ProfileHubMenuSkeletonSectionView(3)
        ProfileHubMenuSkeletonSectionView(5, Modifier.padding(top = 50.dp))
    }
}

@Composable
private fun ProfileHubMenuSkeletonSectionView(sectionCount: Int, modifier: Modifier = Modifier) {
    SkeletonLoader(
            modifier
                    .padding(top = 6.dp, bottom = 12.dp, end = 100.dp)
                    .size(78.dp, 12.dp)
                    .clip(
                            RoundedCornerShape(generalDimens.space_large)
                    )
    )
    for (counter in 1..sectionCount) {
        ProfileHubMenuSkeletonSectionRowView()
        if (counter != sectionCount) {
            Divider(Modifier.padding(top = generalDimens.space_large))
        }
    }
}

@Composable
private fun ProfileHubMenuSkeletonSectionRowView() {
    Row(
            Modifier
                    .fillMaxWidth()
                    .padding(top = generalDimens.space_large),
            horizontalArrangement = Arrangement.SpaceBetween
    ) {
        SkeletonLoader(
                Modifier
                        .height(30.dp)
                        .weight(.70f)
                        .clip(
                                RoundedCornerShape(generalDimens.space_large)
                        )
        )
        SkeletonLoader(
                Modifier
                        .height(30.dp)
                        .padding(start = 50.dp)
                        .weight(.30f)
                        .clip(RoundedCornerShape(generalDimens.space_large))
        )
    }
}

@Preview(uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
fun ProfileHubViewContentPreview() {
    BonvoyTheme {
        ProfileHubViewContent(
                ProfileHubState(
                        memberName = "John Suarez",
                        memberSinceText = "Member Since 2024",
                        isLoadingData = false,
                        memberRelationships = listOf(
                                ProfileHubMemberRelationshipTileItem(
                                        relationshipImage = R.drawable.ic_my_accounts_hotel_owner_10,
                                        relationshipText = "Hotel Owner",
                                        contentDescription = "Hotel Owner"
                                ),
                                ProfileHubMemberRelationshipTileItem(
                                        relationshipImage = R.drawable.ic_lifetime_small_10,
                                        relationshipText = "Lifetime Progress",
                                        totalNights = "12 Nights",
                                        totalNightsVisibility = true,
                                        contentDescription = ""
                                )
                        ),
                        profileHubMenuItems = listOf(
                                ProfileHubDebugMenuItem(
                                        buttonText = R.string.debug_app_name,
                                        backgroundColor = R.color.accent_10,
                                        actions = object : ProfileHubDebugMenuItemActions {
                                            override fun onDebugMenuItemClicked() {
                                                //
                                            }
                                        }
                                ),
                                ProfileHubMenuTileItem(
                                        categoryTitle = R.string.PROFILE_HUB_MY_PROFILE,
                                        menuTitle = R.string.PERSONAL_INFORMATION_LABEL,
                                        menuStartIcon = R.drawable.ic_person_10,
                                        profileHubMenu = ProfileHubMenu.PERSONAL_INFO,
                                        actions = object : ProfileHubMenuActions {
                                            override fun onMenuClicked(
                                                    profileHubMenu: ProfileHubMenu
                                            ) {
                                                //
                                            }
                                        }),
                                ProfileHubMenuTileItem(
                                        menuTitle = R.string.PROFILE_HUB_PREFERENCES,
                                        isDividerVisible = false,
                                        profileHubMenu = ProfileHubMenu.PREFERENCES,
                                        actions = object : ProfileHubMenuActions {
                                            override fun onMenuClicked(
                                                    profileHubMenu: ProfileHubMenu
                                            ) {
                                                //
                                            }
                                        }),
                                ProfileHubMenuTileItem(
                                        categoryTitle = R.string.PROFILE_HUB_SETTINGS,
                                        menuTitle = R.string.PROFILE_HUB_PAYMENT_METHODS,
                                        topMargin = R.dimen.space_xlarge,
                                        isDividerVisible = false,
                                        profileHubMenu = ProfileHubMenu.PREFERENCES,
                                        actions = object : ProfileHubMenuActions {
                                            override fun onMenuClicked(
                                                    profileHubMenu: ProfileHubMenu
                                            ) {
                                                //
                                            }
                                        })
                        ),
                        appVersion = "1.0.0",
                ), {}, {}, {}, {}, {}, {}, {})
    }
}
