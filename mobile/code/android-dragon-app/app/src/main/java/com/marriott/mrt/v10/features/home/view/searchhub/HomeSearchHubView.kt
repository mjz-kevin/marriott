package com.marriott.mrt.v10.features.home.view.searchhub

import android.content.res.Configuration
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.paint
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_components.composables.Text
import com.marriott.mrt.bonvoy_components.composables.TextButton
import com.marriott.mrt.bonvoy_components.extension.applyIf
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.colors
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.generalDimens
import com.marriott.mrt.core.extensions.isGreaterThan
import com.marriott.mrt.v10.core.util.RewardLevelTypes.getHomeHeaderBackgroundBrush
import com.marriott.mrt.v10.features.home.view_model.HomeUISection

@SuppressWarnings("LongParameterList", "LongMethod")
@Composable
fun HomeSearchHubView(
    modifier: Modifier = Modifier,
    searchHubInfo: HomeUISection.SearchHub,
    onLoyaltyHeaderClick: () -> Unit,
    onLocationClick: () -> Unit,
    onNearbyClick: () -> Unit,
    onDateSelectClick: () -> Unit,
    onGuestInfoClick: () -> Unit,
    onSpecialRateClick: () -> Unit,
    onPointsSelectionClick: () -> Unit,
    onSearchHotelClick: () -> Unit,
    onSearchHubExpandOrCollapse: (Boolean) -> Unit,
    onDisplaySearchHubCoachTooltip: () -> Unit,
    onSearchHubCoachTooltipDisplayDone: () -> Unit,
    onJoinOrLoginClick: () -> Unit,
    isDisplaySearchHubCoachTooltip: Boolean,
    isGuest: Boolean = false,
) {
    Column(modifier = modifier) {
        if (isGuest) {
            SignOutHomeSearchHubHeader(onJoinOrLoginClick)
        }

        val levelType = searchHubInfo.loyaltyInfo?.currentLevelType
        val titaniumOrAmbassador by rememberTitaniumAndAmbassadorState(levelType)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = generalDimens.space_xlarge)
                .padding(bottom = generalDimens.space_large)
                .border(
                    width = generalDimens.border_width_thin,
                    color = colors.cardBorderDefault.copy(.2f),
                    shape = RoundedCornerShape(generalDimens.border_radius_xs)
                )
                .shadow(
                    elevation = 20.dp, ambientColor = colors.shadow02,
                    spotColor = colors.shadow02
                )
                .clip(shape = RoundedCornerShape(generalDimens.border_radius_xs))
                .applyIf(titaniumOrAmbassador, {
                    background(colors.contentBackground)
                }) {
                    background(levelType.getHomeHeaderBackgroundBrush())
                }
        ) {
            if (titaniumOrAmbassador) {
                Image(
                    modifier = Modifier
                        .fillMaxWidth()
                        .align(Alignment.BottomCenter),
                    painter = painterResource(R.drawable.bg_home_search_hub_titanium_ambassador),
                    contentDescription = null,
                    contentScale = ContentScale.Fit
                )
            }
            Column {
                searchHubInfo.loyaltyInfo?.let {
                    HomeSearchHubLoyaltyView(
                        it,
                        titaniumOrAmbassador,
                        onLoyaltyHeaderClick
                    )
                }
                HomeSearchHubContentView(
                    isGuest,
                    levelType,
                    titaniumOrAmbassador,
                    searchHubInfo.loyaltyInfo?.fnaNumber.isGreaterThan(0),
                    searchHubInfo.searchInfo,
                    onLocationClick,
                    onNearbyClick,
                    onDateSelectClick,
                    onGuestInfoClick,
                    onSpecialRateClick,
                    onPointsSelectionClick,
                    onSearchHotelClick,
                    onSearchHubExpandOrCollapse,
                    onDisplaySearchHubCoachTooltip,
                    onSearchHubCoachTooltipDisplayDone,
                    isDisplaySearchHubCoachTooltip,
                    searchHubInfo.isCollapsed,
                )
            }
        }
    }
}

@Composable
private fun SignOutHomeSearchHubHeader(onJoinOrLoginClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = generalDimens.space_xlarge)
            .padding(horizontal = generalDimens.space_large)
            .paint(painterResource(R.drawable.bg_sign_out_home_header), contentScale = ContentScale.FillBounds)
            .height(50.dp)
            .padding(horizontal = generalDimens.space_large),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        val defaultColor = BonvoyTheme.colors.defaultTextInverse
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                painter = painterResource(id = R.drawable.ic_elite_status),
                contentDescription = "elite status icon",
                tint = defaultColor
            )
            Spacer(modifier = Modifier.width(generalDimens.space_small))
            Text(
                text = stringResource(R.string.LOGIN_PAGE_JOIN_MARRIOTT_BONVOY),
                type = Text.Type.SUB_TITLE,
                colorType = Text.ColorType.CUSTOM(defaultColor),
                textSize = Text.Size.SMALL,
            )
        }

        TextButton(
            label = stringResource(R.string.LOGIN_OR_JOIN),
            rightIcon = R.drawable.ic_arrow_right,
            modifier = Modifier.testTag("joinMarriottButton"),
            padding = PaddingValues(0.dp),
            labelColor = defaultColor
        ) {
            onJoinOrLoginClick()
        }
    }
}

@Preview
@Composable
private fun HomeHeaderViewMemberLevelPreview() {
    BonvoyTheme {
        HomeSearchHubViewPreviewWrapper(
            HomeUISection.SearchHub.LoyaltyInfo(
                "MRD", memberLevelText = "尊贵金卡会员", "名字",
                points = "8,923,190",
                fnaNumber = 3, totalNightsThisYear = 6, maximumLevelNights = 10,
                nextMemberLevelText = "升级银卡会员"
            )
        )
    }
}

@Preview
@Composable
private fun HomeHeaderViewSilverLevelPreview() {
    BonvoyTheme {
        HomeSearchHubViewPreviewWrapper(
            HomeUISection.SearchHub.LoyaltyInfo(
                "SAC", memberLevelText = "尊贵金卡会员", "名字",
                points = "8,923,190",
                fnaNumber = 3, totalNightsThisYear = 6, maximumLevelNights = 10,
                nextMemberLevelText = "升级银卡会员"
            )
        )
    }
}

@Preview
@Composable
private fun HomeHeaderViewGoldLevelPreview() {
    BonvoyTheme {
        HomeSearchHubViewPreviewWrapper(
            HomeUISection.SearchHub.LoyaltyInfo(
                "GAC", memberLevelText = "尊贵金卡会员", "名字",
                points = "8,923,190",
                fnaNumber = 3, totalNightsThisYear = 6, maximumLevelNights = 10,
                nextMemberLevelText = "升级银卡会员"
            )
        )
    }
}

@Preview
@Composable
private fun HomeHeaderViewPlatinumLevelPreview() {
    BonvoyTheme {
        HomeSearchHubViewPreviewWrapper(
            HomeUISection.SearchHub.LoyaltyInfo(
                "PAC", memberLevelText = "尊贵金卡会员", "名字",
                points = "8,923,190",
                fnaNumber = 3, totalNightsThisYear = 6, maximumLevelNights = 10,
                nextMemberLevelText = "升级银卡会员"
            )
        )
    }
}

@Preview
@Composable
private fun HomeHeaderViewTitaniumLevelPreview() {
    BonvoyTheme {
        HomeSearchHubViewPreviewWrapper(
            HomeUISection.SearchHub.LoyaltyInfo(
                "PPC", memberLevelText = "尊贵金卡会员", "名字",
                points = "8,923,190",
                fnaNumber = 3, totalNightsThisYear = 6, maximumLevelNights = 10,
                nextMemberLevelText = "升级银卡会员"
            )
        )
    }
}

@Preview(uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun HomeHeaderViewAmbassadorLevelPreview() {
    BonvoyTheme {
        HomeSearchHubViewPreviewWrapper(
            HomeUISection.SearchHub.LoyaltyInfo(
                "PFS", memberLevelText = "尊贵金卡会员", "名字",
                points = "8,923,190",
                fnaNumber = 3, totalNightsThisYear = 6, maximumLevelNights = 10,
                nextMemberLevelText = "升级银卡会员"
            )
        )
    }
}

@Preview(uiMode = Configuration.UI_MODE_NIGHT_NO)
@Composable
private fun HomeHeaderViewGuestPreview() {
    BonvoyTheme {
        HomeSearchHubViewPreviewWrapper(null, isGuest = true)
    }
}


private fun generateSearchInfo(): HomeUISection.SearchHub.SearchInfo =
    HomeUISection.SearchHub.SearchInfo(
        location = "上海", startDate = "12月20日 周五", endDate = "12月23日 周五",
        flexibleDate = false, travelerDetails = "1间客房，2位宾客，宠物",
        isBookingWithPoints = false, hasSpecialRates = false
    )

@Composable
private fun HomeSearchHubViewPreviewWrapper(
    loyaltyInfo: HomeUISection.SearchHub.LoyaltyInfo?,
    isGuest: Boolean = false
) {
    HomeSearchHubView(
        searchHubInfo = HomeUISection.SearchHub(isCollapsed = true, loyaltyInfo, generateSearchInfo()),
        onLoyaltyHeaderClick = {},
        onLocationClick = {},
        onNearbyClick = {},
        onDateSelectClick = {},
        onGuestInfoClick = {},
        onSpecialRateClick = {},
        onPointsSelectionClick = {},
        onSearchHotelClick = {},
        onSearchHubExpandOrCollapse = {},
        onDisplaySearchHubCoachTooltip = {},
        onSearchHubCoachTooltipDisplayDone = {},
        onJoinOrLoginClick = {},
        isDisplaySearchHubCoachTooltip = false,
        isGuest = isGuest
    )
}
