package com.marriott.mrt.v10.features.loyalty.account_hub.view

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.ExperimentalMaterialApi
import androidx.compose.material.pullrefresh.PullRefreshIndicator
import androidx.compose.material.pullrefresh.pullRefresh
import androidx.compose.material.pullrefresh.rememberPullRefreshState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.constraintlayout.compose.ConstraintLayout
import androidx.constraintlayout.compose.Dimension
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_components.composables.LoyaltyGradient
import com.marriott.mrt.bonvoy_components.composables.LoyaltyGradientRatio
import com.marriott.mrt.bonvoy_components.composables.Text
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.generalDimens
import com.marriott.mrt.bonvoy_components.theme.StaticBonvoyColors
import com.marriott.mrt.v10.core.util.RewardLevelTypes.RewardsLevels
import com.marriott.mrt.v10.core.util.toLoyaltyTier
import com.marriott.mrt.v10.features.loyalty.account_hub.adapter_model.AmbassadorConciergeAgentSupportHubItem
import com.marriott.mrt.v10.features.loyalty.account_hub.view.headerarc.HeaderArcTileView
import com.marriott.mrt.v10.features.loyalty.account_hub.viewModel.AccountHubState
import com.marriott.mrt.v10.features.loyalty.account_hub.viewModel.AccountHubViewModel
import com.marriott.mrt.v10.features.loyalty.account_hub.viewModel.AmbassadorSupportInfo
import com.marriott.mrt.v10.features.loyalty.account_hub.viewModel.DesignationData
import com.marriott.mrt.v10.features.loyalty.account_hub.viewModel.MyAccountMemberRewardsMeterData
import com.marriott.mrt.v10.features.loyalty.account_hub.viewModel.adapter_model.AccountHubEarningsTileItem
import com.marriott.mrt.v10.features.loyalty.account_hub.viewModel.adapter_model.AccountHubHeaderArcTileItem
import com.marriott.mrt.v10.features.loyalty.account_hub.viewModel.adapter_model.AccountHubWalletItem
import com.marriott.mrt.v10.features.loyalty.account_hub.viewModel.adapter_model.WalletRewardsItem
import com.marriott.mrt.v10.features.loyalty.account_hub.viewModel.adapter_model.WalletRewardsItemStatus

@Composable
fun AccountHubView(viewModel: AccountHubViewModel) {
    val state by viewModel.viewState.observeAsState(viewModel.buildInitialState())

    LaunchedEffect(Unit) {
        viewModel.loadVideoForPromotion()
    }

    Box(
        Modifier
            .fillMaxSize()
            .background(color = BonvoyTheme.colors.baseBackground),
    ) {
        AccountHubViewContent(
            state = state,
            onProfileClicked = viewModel::navigateToProfileHubScreen,
            onMemberCardClicked = viewModel::navigateToMemberCardScreen,
            onEliteStatusClicked = viewModel::onEliteStatusClick,
            onNightsDetailsClicked = viewModel::onNightThisYearClick,
            onAnnualQualifyingSpendingClicked = viewModel::onInformationClick,
            onShowLevelLabels = viewModel::onShowLevelLabels,
            onShowMemberTierMessage = viewModel::onShowMemberTierMessage,
            onCloseMemberTierExpirationMessage = viewModel::closeMembershipTierExpirationMessage,
            onAnimationHasPlayed = { viewModel.updateRewardsMeterAnimatedInSharedPrefs(true) },
            onPointsExpirationDateClicked = viewModel::onPointsExpiredDateClicked,
            onPointsCarouselItemClicked = viewModel::onPointsCarouselItemClicked,
            makeSupportRequest = viewModel::makeConciergeAgentSupportRequest,
            onNewPromotionDetailsClicked = viewModel::onNewPromotionDetailsButtonClicked,
            onNavigateToWalletDetailClicked = viewModel::onNavigateToWalletDetailClicked,
            onRegisterNewPromotionClicked = viewModel::onRegisterButtonClicked,
            onRegisteredPromotionDetailsClicked = viewModel::onRegisteredPromotionButtonDetailCLicked,
            onPromotionNotInProgressButtonDetailCLicked = viewModel::onPromotionNotInProgressButtonDetailCLicked,
            onBookPromotionClicked = viewModel::onBookStayClicked,
            onViewAllPromotions = viewModel::onPromotionsViewAllClicked,
            onCoBrandOfferClicked = viewModel::navigateToCoBrandWeb,
            onAccountActivityClicked = viewModel::onAccountActivityClicked,
            onRefresh = viewModel::refreshAccountHubDetails,
            onCustomerSupportClicked = viewModel::onQuickAccessCustomerSupportClicked,
            onMyRewardsClicked = viewModel::onMyRewardsClicked,
            onGiftCardsClicked = viewModel::onGiftCardsClicked,
            onPointsAnimationPlayed = viewModel::onPointsAnimationPlayed,
            onWishlistViewAllClick = viewModel::onWishlistViewAllClick,
            onWishlistItemClick = viewModel::onWishlistItemClick,
            onStartToViewClick = viewModel::onStartToViewClick,
        )
    }
}

@SuppressWarnings("LongParameterList", "CyclomaticComplexMethod", "LongComposableMethod")
@OptIn(ExperimentalMaterialApi::class, ExperimentalComposeUiApi::class)
@Composable
private fun AccountHubViewContent(
    state: AccountHubState,
    onProfileClicked: () -> Unit,
    onMemberCardClicked: () -> Unit,
    onEliteStatusClicked: () -> Unit,
    onNightsDetailsClicked: () -> Unit,
    onAnnualQualifyingSpendingClicked: () -> Unit,
    onShowLevelLabels: () -> Unit,
    onShowMemberTierMessage: () -> Unit,
    onCloseMemberTierExpirationMessage: () -> Unit,
    onAnimationHasPlayed: () -> Unit,
    onPointsExpirationDateClicked: () -> Unit,
    onPointsCarouselItemClicked: (type: PointsLinkCardItemType) -> Unit,
    makeSupportRequest: (isAmbassadorSupport: Boolean, emailOrNumber: String) -> Unit,
    onNewPromotionDetailsClicked: (String) -> Unit,
    onRegisterNewPromotionClicked: (String) -> Unit,
    onRegisteredPromotionDetailsClicked: (String) -> Unit,
    onPromotionNotInProgressButtonDetailCLicked: (String) -> Unit,
    onBookPromotionClicked: () -> Unit,
    onViewAllPromotions: () -> Unit,
    onCoBrandOfferClicked: (String?) -> Unit,
    onNavigateToWalletDetailClicked: () -> Unit,
    onAccountActivityClicked: () -> Unit,
    onRefresh: () -> Unit,
    onCustomerSupportClicked: () -> Unit,
    onMyRewardsClicked: () -> Unit,
    onGiftCardsClicked: () -> Unit,
    onPointsAnimationPlayed: () -> Unit,
    onWishlistViewAllClick: () -> Unit,
    onWishlistItemClick: (propertyCode: String, index: Int) -> Unit,
    onStartToViewClick: () -> Unit,
) {
    ConstraintLayout(
        Modifier
            .fillMaxSize()
            .semantics { testTagsAsResourceId = true },
    ) {
        val (header, content, background) = createRefs()
        val density = LocalDensity.current
        val loyaltyTier = state.memberLevel?.toLoyaltyTier()
        val cornerRadius = generalDimens.border_radius_demi_xlarge
        val largeSpace = generalDimens.space_large
        val scrollState = rememberScrollState()
        var measuredSubtitleHeightPx by remember { mutableIntStateOf(0) }
        var titleScale by remember { mutableFloatStateOf(1f) }
        var currentSubtitleHeight by remember { mutableStateOf(0.dp) }

        LaunchedEffect(measuredSubtitleHeightPx) {
            if (measuredSubtitleHeightPx > 0) {
                currentSubtitleHeight = with(density) { measuredSubtitleHeightPx.toDp() }
            }
        }

        LaunchedEffect(scrollState.value, scrollState.isScrollInProgress, measuredSubtitleHeightPx) {
            val subtitleHeightPx = measuredSubtitleHeightPx
            if (subtitleHeightPx <= 0) return@LaunchedEffect

            titleScale = (1f - (scrollState.value / subtitleHeightPx.toFloat()) * 0.2f).coerceIn(0.8f, 1f)

            currentSubtitleHeight = with(density) {
                ((1f - (scrollState.value / subtitleHeightPx.toFloat())) * subtitleHeightPx).toInt()
                    .coerceIn(0, subtitleHeightPx).toDp()
            }

            if (!scrollState.isScrollInProgress && (scrollState.value < subtitleHeightPx && scrollState.value > 0f)) {
                if (currentSubtitleHeight > with(density) { (subtitleHeightPx / 2f).toDp() }) {
                    scrollState.animateScrollTo(0)
                } else {
                    scrollState.animateScrollTo(subtitleHeightPx)
                }
            }
        }

        val backgroundModifier = Modifier.constrainAs(background) {
            top.linkTo(parent.top)
            bottom.linkTo(header.bottom, -cornerRadius - largeSpace)
            width = Dimension.matchParent
            height = Dimension.fillToConstraints
        }
        if (loyaltyTier != null) {
            LoyaltyGradient(
                tier = loyaltyTier,
                ratio = LoyaltyGradientRatio.RATIO_1_2_5,
                modifier = backgroundModifier,
            )
        } else {
            Box(
                backgroundModifier.background(BonvoyTheme.colors.baseBackground),
            )
        }
        Column(
            Modifier
                .constrainAs(header) {
                    top.linkTo(parent.top)
                    width = Dimension.matchParent
                }
                .clickable(onClick = onProfileClicked)
                .padding(top = 60.dp)
                .padding(horizontal = generalDimens.space_xlarge)
        ) {
            Row {
                Text(
                        text = state.memberName,
                        type = Text.Type.SUB_TITLE,
                        textSize = Text.Size.LARGE,
                        Modifier
                            .graphicsLayer {
                                transformOrigin = TransformOrigin(0f, 0f)
                                scaleX = titleScale
                                scaleY = titleScale
                            }
                            .weight(1f)
                            .testTag("memberName"),
                        colorType = Text.ColorType.CUSTOM(StaticBonvoyColors.neutral_10),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                )
                Image(
                    painterResource(R.drawable.ic_account),
                    stringResource(R.string.MANAGE_PROFILE),
                    Modifier
                        .size(generalDimens.space_demi_xlarge)
                        .testTag("profileImage")
                        .graphicsLayer {
                            transformOrigin = TransformOrigin(1f, 0f)
                            scaleX = titleScale
                            scaleY = titleScale
                        }
                )
                Image(
                    painterResource(R.drawable.ic_scan),
                    stringResource(R.string.MEMBER_CARD_TITLE),
                    Modifier
                        .padding(start = generalDimens.space_large)
                        .size(generalDimens.space_demi_xlarge)
                        .clickable(onClick = onMemberCardClicked)
                        .testTag("QrCodeButton")
                        .graphicsLayer {
                            transformOrigin = TransformOrigin(1f, 0f)
                            scaleX = titleScale
                            scaleY = titleScale
                        }
                )
            }
            Column(
                Modifier
                    .then(
                        if (measuredSubtitleHeightPx > 0 && scrollState.value > 0) {
                            Modifier.height(currentSubtitleHeight)
                        } else {
                            Modifier
                        }
                    )
                    .onGloballyPositioned { coordinates ->
                        if (scrollState.value == 0 && coordinates.size.height > 0) {
                            measuredSubtitleHeightPx = coordinates.size.height
                        }
                    }
            ) {
                if (state.designations.isNotEmpty()) {
                    Row(
                            Modifier
                                    .padding(top = 2.dp),
                            verticalAlignment = Alignment.CenterVertically
                    ) {
                        Image(
                            painter = painterResource(state.designations[0].designationIcon),
                            contentDescription = null,
                            modifier = Modifier
                                .padding(end = generalDimens.space_small)
                                .size(12.dp),
                            colorFilter = ColorFilter.tint(StaticBonvoyColors.neutral_10)
                        )
                        Text(
                                state.designations[0].designationTitle ?: "", Text.Type.BODY,
                                Text.Size.X_SMALL,
                                colorType = Text.ColorType.CUSTOM(StaticBonvoyColors.neutral_10)
                        )
                        if (state.designations.size == 2) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Box(
                                    Modifier
                                        .padding(horizontal = generalDimens.space_medium)
                                        .size(
                                            width = generalDimens.border_width_thin,
                                            height = generalDimens.space_demi_large,
                                        )
                                        .background(StaticBonvoyColors.neutral_30)
                                )
                                Image(
                                    painter = painterResource(state.designations[1].designationIcon),
                                    contentDescription = null,
                                    modifier = Modifier
                                        .padding(end = generalDimens.space_small)
                                        .size(12.dp),
                                    colorFilter = ColorFilter.tint(StaticBonvoyColors.neutral_10)
                                )
                                Text(
                                        state.designations[1].designationTitle ?: "",
                                        Text.Type.BODY,
                                        Text.Size.X_SMALL,
                                        colorType = Text.ColorType.CUSTOM(StaticBonvoyColors.neutral_10),
                                        overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
                state.enrollmentDateText?.let {
                    Text(
                            it,
                            Text.Type.BODY,
                            Text.Size.X_SMALL,
                            Modifier
                                .padding(top = 3.dp)
                                .testTag("enrollmentDate"),
                            colorType = Text.ColorType.CUSTOM(StaticBonvoyColors.neutral_30)
                    )
                }
            }
        }
        val refreshState = rememberPullRefreshState(state.isRefreshing, onRefresh)
        Box(
                Modifier
                    .constrainAs(content) {
                        top.linkTo(header.bottom)
                        bottom.linkTo(parent.bottom)
                        width = Dimension.matchParent
                        height = Dimension.fillToConstraints
                    }
                    .pullRefresh(refreshState, state.headerArcTile != null)
        ) {
            if (state.headerArcTile == null) {
                AccountHubSkeletonLoaderView()
            } else {
                Column(
                        Modifier
                            .fillMaxSize()
                            .verticalScroll(scrollState)
                            .testTag("accountPageScroll")
                ) {
                    Column(
                        Modifier
                            .padding(top = generalDimens.space_large)
                            .fillMaxWidth()
                            .background(
                                BonvoyTheme.colors.baseBackground,
                                RoundedCornerShape(
                                    cornerRadius, cornerRadius, 0.dp, 0.dp
                                )
                            )
                            .clip(
                                RoundedCornerShape(
                                    cornerRadius, cornerRadius, 0.dp, 0.dp
                                )
                            ),
                        verticalArrangement = Arrangement.spacedBy(
                            generalDimens.space_medium
                        )
                    ) {
                        HeaderArcTileView(
                            item = state.headerArcTile,
                            showMemberTierExpirationMessage = state.showMemberTierExpirationMessage,
                            onEliteStatusClicked = onEliteStatusClicked,
                            onNightsDetailsClicked = onNightsDetailsClicked,
                            onAnnualQualifyingSpendingClicked = onAnnualQualifyingSpendingClicked,
                            onCloseMemberTierExpirationMessage = onCloseMemberTierExpirationMessage,
                            onAnimationHasPlayed = onAnimationHasPlayed,
                            onShowLevelLabels = onShowLevelLabels,
                            onShowMemberTierMessage = onShowMemberTierMessage,
                        )
                        if (state.welcomeItems != null && !state.showWelcomeItemsLast) {
                            WelcomeTileView(state.welcomeItems)
                        }
                        state.accountHubWalletItem?.let {
                            AccountHubWalletView(
                                item = it,
                                processIntent = { intent ->
                                    when (intent) {
                                        AccountHubWalletViewIntent.OnPointsExpirationDateClicked -> onPointsExpirationDateClicked()
                                        AccountHubWalletViewIntent.OnPointsAnimationPlayed -> onPointsAnimationPlayed()
                                        is AccountHubWalletViewIntent.OnPointsCarouselItemClicked ->
                                            onPointsCarouselItemClicked(intent.type)

                                        AccountHubWalletViewIntent.OnAccountActivityClicked -> onAccountActivityClicked()
                                        AccountHubWalletViewIntent.OnNavigateToWalletDetailClicked ->
                                            onNavigateToWalletDetailClicked()

                                        is AccountHubWalletViewIntent.OnCoBrandLoyaltyOfferItemClicked ->
                                            onCoBrandOfferClicked(intent.url)

                                        AccountHubWalletViewIntent.OnGiftCardsClicked -> onGiftCardsClicked()
                                        AccountHubWalletViewIntent.OnMyRewardsClicked -> onMyRewardsClicked()
                                    }
                                }
                            )
                        }
                        state.ambassadorSupportInfo?.let {
                            AmbassadorSupportTileView(it, makeSupportRequest)
                        }
                        state.promotionInfo?.let {
                            PromotionTileView(
                                promotionInfo = it,
                                onNewPromotionDetailsClicked = onNewPromotionDetailsClicked,
                                onRegisterNewPromotionClicked = onRegisterNewPromotionClicked,
                                onRegisteredPromotionDetailsClicked = onRegisteredPromotionDetailsClicked,
                                onPromotionNotInProgressButtonDetailCLicked = onPromotionNotInProgressButtonDetailCLicked,
                                onBookClicked = onBookPromotionClicked,
                                onViewAllClicked = onViewAllPromotions,
                            )
                        }
                        state.accountHubWishlist?.let {
                            AccountHubWishlistView(
                                item = it,
                                handleIntent = { intent ->
                                    when (intent) {
                                        is AccountHubWishlistViewIntent.OnHotelItemClick -> {
                                            onWishlistItemClick(
                                                intent.propertyCode,
                                                intent.index,
                                            )
                                        }
                                        AccountHubWishlistViewIntent.OnStartToViewClick -> onStartToViewClick()
                                        AccountHubWishlistViewIntent.OnViewAllClick -> onWishlistViewAllClick()
                                    }
                                }
                            )
                        }
                        if (state.welcomeItems != null && state.showWelcomeItemsLast) {
                            WelcomeTileView(state.welcomeItems)
                        }
                        state.customerSupportPhoneNo?.let {
                            CustomerSupportView(customerSupportNo = it, onClick = onCustomerSupportClicked)
                        }
                    }
                }
                PullRefreshIndicator(
                        state.isRefreshing, refreshState, Modifier.align(Alignment.TopCenter)
                )
            }
        }
    }
}

@SuppressWarnings("Wrapping", "LongComposableMethod")
@Preview
@Composable
private fun AccountHubViewContentPreview() {
    BonvoyTheme {
        AccountHubViewContent(
            state = AccountHubState(
                memberLevel = "SLR",
                memberName = "Christine Florez",
                enrollmentDateText = "Member since 1/2023",
                designations = listOf(
                    DesignationData(
                        R.drawable.ic_lifetime_small_10, "Lifetime Silver Elite"
                    ),
                    DesignationData(R.drawable.ic_lifetime_small_10, "Residence Owner")
                ),
                headerArcTile = AccountHubHeaderArcTileItem(
                    memberLevel = "SLR",
                    memberLevelText = "Silver Elite",
                    stretchMessage = "You're Only 4 Nights Away from Ambassador Elite",
                    memberIconBackground = R.drawable.ic_member_10,
                    myAccountMemberRewardsMeterData = MyAccountMemberRewardsMeterData(
                        totalNightsThisYear = 65,
                        nightsMeterMaxValue = 100,
                        currentLevelType = "GAC",
                        hasAnimated = true,
                        isNoPointsMember = false,
                        memberTierMessage = stringResource(
                            R.string.ACCOUNT_TAB_ACCOUNT_HEADER_ARC_TIER_MESSAGE_RENEWAL,
                            5
                        )
                    ),
                    isBasicMember = true,
                    availablePoints = 10,
                    isRevenueCountVisible = true,
                    totalRevenue = 1234,
                    displayTotalRevenue = "$12.34",
                    memberTierExpirationMessage = "You haven\'t achieved the necessary nights to keep your membership level this year.",
                    headerTiles = listOf(
                        AccountHubEarningsTileItem(
                            propertyName = "Your stay at Park MGM Las Vegas 1",
                            pointsText = "123 Points Earned",
                            imageUrl = "",
                            propertyCode = "NYCMQ",
                            brandCode = "MC",
                            earnSummaryInfo = ""
                        )
                    ),
                ),
                accountHubWalletItem = AccountHubWalletItem(
                    currentPoints = 99642209,
                    previousPoints = 1000,
                    expiredDate = "Expires Aug 01, 2025",
                    showExpirationWarning = true,
                    rewardsLevel = RewardsLevels.PLATINUM,
                    shouldAnimatePoints = true,
                    rewardsItem = WalletRewardsItem(
                        total = "99",
                        status = WalletRewardsItemStatus.ExpiringSoon(0),
                    ),
                    giftCardItem = WalletRewardsItem(
                        total = "99",
                        status = WalletRewardsItemStatus.New,
                    ),
                ),
                ambassadorSupportInfo = AmbassadorSupportInfo(
                    anytimeSupportItem = AmbassadorConciergeAgentSupportHubItem(
                        title = "Tom Lewiston",
                        subtitle1 = "Personal Ambassador",
                        subtitle2 = "Test",
                        emailForAgentName = "Email Us",
                        emailToAgent = "",
                        numberForAgentName = "Call Toll-Free",
                        numberToCallAgent = ""
                    ),
                    personalSupportItem = AmbassadorConciergeAgentSupportHubItem(
                        title = "Anytime Ambassador Team",
                        subtitle1 = "Available 24/7",
                        subtitle2 = null,
                        emailForAgentName = "Email Us",
                        emailToAgent = "",
                        numberForAgentName = "Call Toll-Free",
                        numberToCallAgent = ""
                    )
                )
            ),
            onProfileClicked = {},
            onMemberCardClicked = {},
            onEliteStatusClicked = {},
            onNightsDetailsClicked = {},
            onAnnualQualifyingSpendingClicked = {},
            onShowLevelLabels = {},
            onShowMemberTierMessage = {},
            onCloseMemberTierExpirationMessage = {},
            onAnimationHasPlayed = {},
            onPointsExpirationDateClicked = {},
            onPointsCarouselItemClicked = {},
            makeSupportRequest = { _, _ -> },
            onNewPromotionDetailsClicked = {},
            onRegisterNewPromotionClicked = {},
            onRegisteredPromotionDetailsClicked = {},
            onPromotionNotInProgressButtonDetailCLicked = {},
            onBookPromotionClicked = {},
            onViewAllPromotions = {},
            onCoBrandOfferClicked = {},
            onNavigateToWalletDetailClicked = {},
            onAccountActivityClicked = {},
            onRefresh = {},
            onCustomerSupportClicked = {},
            onMyRewardsClicked = {},
            onGiftCardsClicked = {},
            onPointsAnimationPlayed = {},
            onWishlistViewAllClick = {},
            onWishlistItemClick = { _, _ -> },
            onStartToViewClick = {},
        )
    }
}