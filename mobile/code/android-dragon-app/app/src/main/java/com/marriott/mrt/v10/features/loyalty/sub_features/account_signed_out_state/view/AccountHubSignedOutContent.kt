package com.marriott.mrt.v10.features.loyalty.sub_features.account_signed_out_state.view

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_components.composables.Text
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.colors
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.generalDimens
import com.marriott.mrt.bonvoy_components.theme.MrtPreview
import com.marriott.mrt.v10.features.loyalty.sub_features.account_signed_out_state.view_model.MemberBenefitItems
import com.marriott.mrt.v10.features.loyalty.sub_features.account_signed_out_state.view_model.MyAccountSignedOutIntent
import com.marriott.mrt.v10.features.loyalty.sub_features.account_signed_out_state.view_model.MyAccountSignedOutState
import com.marriott.mrt.v10.features.loyalty.sub_features.account_signed_out_state.view_model.initSignedOutMemberLevelItems

@Composable
fun AccountHubSignedOutContent(
    state: MyAccountSignedOutState,
    processIntent: (MyAccountSignedOutIntent) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .background(
                color = colors.contentBackground,
                shape = RoundedCornerShape(
                    topStart = generalDimens.border_radius_demi_xlarge,
                    topEnd = generalDimens.border_radius_demi_xlarge,
                )
            )
    ) {
        MemberBenefits(
            memberBenefitItems = state.memberBenefitItems,
            processIntent = processIntent,
        )

        HorizontalDivider(
            thickness = generalDimens.space_medium,
            color = colors.baseBackground,
        )

        PointsTabView(
            redeemEarnItems = state.redeemEarnItems,
            processIntent = processIntent,
        )
    }
}

@Composable
private fun MemberBenefits(
    memberBenefitItems: MemberBenefitItems,
    processIntent: (MyAccountSignedOutIntent) -> Unit
) {
    Column(
        modifier = Modifier
            .padding(top = generalDimens.space_demi_xlarge)
            .fillMaxWidth()
            .padding(bottom = generalDimens.space_xlarge)
    ) {
        Text(
            modifier = Modifier
                .padding(horizontal = generalDimens.space_xlarge),
            text = stringResource(R.string.SIGNED_OUT_ACCOUNT_MEMBER_OFFER_TITLE),
            type = Text.Type.SUB_TITLE,
            textSize = Text.Size.LARGE,
        )

        // Benefits Card
        HorizontalPager(
            modifier = Modifier
                .padding(top = generalDimens.space_demi_large)
                .fillMaxWidth(),
            state = rememberPagerState(pageCount = memberBenefitItems.benefitsCardItems::size),
            beyondViewportPageCount = 1,
            contentPadding = PaddingValues(horizontal = generalDimens.space_xlarge),
            pageSpacing = generalDimens.space_large,
        ) { pageIndex ->
            MemberBenefitsCard(
                item = memberBenefitItems.benefitsCardItems[pageIndex],
                processIntent = processIntent,
            )
        }

        HorizontalDivider(
            modifier = Modifier.padding(
                vertical = generalDimens.space_demi_xlarge,
                horizontal = generalDimens.space_xlarge,
            ),
            color = colors.divider,
        )

        QuickAccessView(
            items = memberBenefitItems.quickAccessItems,
            processIntent = processIntent,
        )
    }
}

@MrtPreview
@Composable
private fun AccountHubSignedOutContentPreview() {
    BonvoyTheme {
        AccountHubSignedOutContent(
            state = MyAccountSignedOutState(
                memberBenefitItems = MemberBenefitItems(
                    benefitsCardItems = initSignedOutMemberLevelItems(),
                ),
            ),
            processIntent = {},
        )
    }
}
