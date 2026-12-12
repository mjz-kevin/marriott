package com.marriott.mrt.v10.features.loyalty.account_hub.benefits.view

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_components.composables.BottomSheet
import com.marriott.mrt.bonvoy_components.composables.Divider
import com.marriott.mrt.bonvoy_components.composables.PrimaryButton
import com.marriott.mrt.bonvoy_components.composables.Text
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.generalDimens
import com.marriott.mrt.v10.features.loyalty.account_hub.benefits.view_model.AccountHubBenefitsBottomSheetViewModel
import com.marriott.mrt.v10.features.loyalty.account_hub.benefits.view_model.BenefitDetail
import com.marriott.mrt.v10.features.loyalty.account_hub.viewModel.adapter_model.AccountHubBenefitsTileItem

@Composable
fun AccountHubBenefitDialog(viewModel: AccountHubBenefitsBottomSheetViewModel) {
    val state by viewModel.viewState.observeAsState(viewModel.buildInitialState())
    state.item?.let { item ->
        AccountHubBenefitDialogContent(
            isCtaLoading = state.isCtaLoading,
            title = state.title,
            item = item,
            onCtaClicked = viewModel::onCtaClicked,
            onClose = viewModel::onCloseClicked
        )
    }
}

@Composable
fun AccountHubBenefitDialogContent(
    isCtaLoading: Boolean,
    title: String?,
    item: AccountHubBenefitsTileItem,
    onCtaClicked: () -> Unit,
    onClose: () -> Unit
) {
    BackHandler {
        onClose()
    }
    BottomSheet(onDismiss = onClose) {
        Column(
            Modifier
                .padding(horizontal = BonvoyTheme.generalDimens.space_demi_xlarge)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            BenefitHeader(item.iconRes, item.iconColor(), title = title, partnerPlusTitle = item.partnerPlusTitle)
            Text(
                text = item.subTitle,
                type = Text.Type.BODY,
                textSize = Text.Size.MEDIUM,
                modifier = Modifier
                    .padding(top = BonvoyTheme.generalDimens.space_large)
                    .testTag("bottomSheetSubTitleText"),
                textAlign = TextAlign.Center
            )
            if (item.details.isNotEmpty()) {
                BenefitDetails(item.details)
            }
            item.tooltip?.let { tooltip ->
                BenefitToolTip(tooltip)
            }
            item.disclaimerCopy?.let { disclaimer ->
                BenefitDisclaimer(disclaimer)
            }
            item.ctaText?.let { ctaText ->
                PrimaryButton(
                    label = ctaText,
                    modifier = Modifier
                        .padding(top = BonvoyTheme.generalDimens.space_demi_xlarge)
                        .testTag("bottomSheetCTA"),
                    enabled = isCtaLoading.not(),
                    isLoading = isCtaLoading,
                ) {
                    onCtaClicked()
                }
            }
            Spacer(Modifier.height(BonvoyTheme.generalDimens.space_demi_xlarge))
        }
    }
}

@Composable
private fun BenefitHeader(
    iconRes: Int,
    tintColor: Color,
    title: String?,
    partnerPlusTitle: String?,
) {
    Image(
        painter = painterResource(id = iconRes),
        contentDescription = stringResource(id = R.string.IMAGE_ROLE_ADA),
        modifier = Modifier
            .padding(top = generalDimens.space_demi_large)
            .size(40.dp)
            .testTag("bottomSheetImage"),
        colorFilter = ColorFilter.tint(tintColor)
    )
    Text(
        text = title ?: "",
        type = Text.Type.TITLE,
        textSize = Text.Size.SMALL,
        modifier = Modifier
            .padding(top = generalDimens.space_large)
            .testTag("bottomSheetTitleText"),
        textAlign = TextAlign.Center
    )
    partnerPlusTitle?.let {
        Text(
            text = it,
            type = Text.Type.BODY,
            textSize = Text.Size.MEDIUM,
            modifier = Modifier
                .padding(top = BonvoyTheme.generalDimens.space_medium)
                .testTag("bottomSheetPartnerPlusTitle"),
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun BenefitDisclaimer(disclaimer: String) {
    Divider(
        modifier = Modifier
            .padding(top = generalDimens.space_demi_xlarge)
            .fillMaxWidth()
    )
    Text(
        text = disclaimer,
        type = Text.Type.BODY,
        textSize = Text.Size.X_SMALL,
        modifier = Modifier
            .padding(top = generalDimens.space_demi_xlarge)
            .fillMaxWidth()
    )
}

@Composable
private fun BenefitDetails(details: List<BenefitDetail>) {
    if (details.size > 1) {
        HorizontalDivider(
            modifier = Modifier.padding(top = generalDimens.space_xlarge),
            thickness = 1.dp,
            color = BonvoyTheme.colors.divider
        )
    }
    Column(
        modifier = Modifier.padding(top = generalDimens.space_demi_xlarge),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        details.forEach { details ->
            BenefitDetailsItem(details)
        }
    }
}

@Composable
private fun BenefitToolTip(tooltip: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 16.dp)
            .background(
                color = BonvoyTheme.colors.baseBackground,
                shape = RoundedCornerShape(
                    generalDimens.border_radius_m
                )
            )
            .padding(generalDimens.space_large),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            painterResource(R.drawable.ic_lock_10), null,
            tint = BonvoyTheme.colors.iconAlt
        )
        Text(
            text = tooltip,
            type = Text.Type.BODY,
            textSize = Text.Size.SMALL,
            modifier = Modifier
                .padding(
                    start = generalDimens.space_medium
                )
                .testTag("statusRequired")
        )
    }
}

private const val BENEFIT_DETAIL_LEFT_CONTENT_WEIGHT = 3f
private const val BENEFIT_DETAIL_RIGHT_CONTENT_WEIGHT = 2f

@Composable
private fun BenefitDetailsItem(item: BenefitDetail) {
    Row(verticalAlignment = Alignment.Top) {
        Row(
            modifier = Modifier.weight(BENEFIT_DETAIL_LEFT_CONTENT_WEIGHT),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                painter = painterResource(
                    if (item.isCompleted) {
                        R.drawable.ic_success_check_10
                    } else {
                        R.drawable.ic_lock_10
                    }
                ),
                contentDescription = null,
                tint = if (item.isCompleted) {
                    BonvoyTheme.colors.iconDefault
                } else {
                    BonvoyTheme.colors.iconAlt
                },
                modifier = Modifier.size(15.dp)
            )
            Text(
                text = stringResource(id = item.title),
                type = Text.Type.BODY,
                textSize = Text.Size.SMALL,
                modifier = Modifier
                    .padding(start = BonvoyTheme.generalDimens.space_medium)
                    .testTag("statusLabel"),
                colorType = if (item.isCompleted) Text.ColorType.DEFAULT else Text.ColorType.ALTERNATE
            )
        }
        Text(
            text = stringResource(id = item.subtitle),
            type = Text.Type.BODY,
            textSize = Text.Size.SMALL,
            textAlign = TextAlign.End,
            modifier = Modifier
                .weight(BENEFIT_DETAIL_RIGHT_CONTENT_WEIGHT)
                .padding(start = BonvoyTheme.generalDimens.space_medium)
                .testTag("statusBenefit"),
            colorType = if (item.isCompleted) Text.ColorType.DEFAULT else Text.ColorType.ALTERNATE
        )
    }
}

@Preview
@Composable
private fun AccountHubBenefitsDialogPreview1() {
    BonvoyTheme {
        AccountHubBenefitDialogContent(
            isCtaLoading = false,
            title = "Guaranteed Welcome Gift",
            item = AccountHubBenefitsTileItem(
                iconRes = R.drawable.ic_open_gift_10,
                title = "Guaranteed Welcome Gift",
                partnerPlusTitle = "+ Marriott Bonvoy Partner Benefit",
                subTitle = "Receive a special gift upon arrival at participating hotels. Gifts vary by brand and region.",
                tooltip = null,
                ctaText = "More Details",
                ctaLink = "",
                isActive = true,
                tier = "Platinum",
                details = listOf(
                    BenefitDetail(
                        title = R.string.ABOUT_REWARDS_BENEFITS_REWARDS_GOLD_ELITE_MEMBER_TITLE_MI,
                        subtitle = R.string.BENEFITS_TITLE_25BONUS_POINTS,
                        isCompleted = true
                    ),
                    BenefitDetail(
                        R.string.ABOUT_REWARDS_BENEFITS_REWARDS_PLATINUM_ELITE_MEMBER_TITLE_MI,
                        R.string.BENEFITS_TITLE_50BONUS_POINTS,
                        false
                    )
                )
            ),
            onCtaClicked = {},
            onClose = {}
        )
    }
}

@Preview
@Composable
private fun AccountHubBenefitsDialogPreview2() {
    BonvoyTheme {
        AccountHubBenefitDialogContent(
            isCtaLoading = false,
            title = "Guaranteed Welcome Gift",
            item = AccountHubBenefitsTileItem(
                iconRes = R.drawable.ic_open_gift_10,
                title = "Guaranteed Welcome Gift",
                partnerPlusTitle = "+ Marriott Bonvoy Partner Benefit",
                subTitle = "Receive a special gift upon arrival at participating hotels. Gifts vary by brand and region.",
                tooltip = "Platinum Elite members and above",
                ctaText = "More Details",
                ctaLink = "",
                isActive = true,
                tier = "Platinum",
                details = emptyList()
            ),
            onCtaClicked = {},
            onClose = {}
        )
    }
}