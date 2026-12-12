package com.marriott.mrt.v10.features.loyalty.sub_features.member_card.view

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_api.network.LoadingState
import com.marriott.mrt.bonvoy_components.composables.BottomSheet
import com.marriott.mrt.bonvoy_components.composables.Card
import com.marriott.mrt.bonvoy_components.composables.LoyaltyGradient
import com.marriott.mrt.bonvoy_components.composables.LoyaltyGradientRatio
import com.marriott.mrt.bonvoy_components.composables.ModalBottomSheet
import com.marriott.mrt.bonvoy_components.composables.PrimaryButton
import com.marriott.mrt.bonvoy_components.composables.Text
import com.marriott.mrt.bonvoy_components.core.BaseComposeUI
import com.marriott.mrt.bonvoy_components.theme.BONVOY_LIGHT
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.colors
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.generalDimens
import com.marriott.mrt.bonvoy_components.theme.MrtPreview
import com.marriott.mrt.bonvoy_components.theme.StaticBonvoyColors
import com.marriott.mrt.core.network.image.ImageUtils
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter.CrashReporterConstants.MemberCardScreen.TRANSACTION
import com.marriott.mrt.v10.core.util.RewardLevelTypes
import com.marriott.mrt.v10.core.util.RewardLevelTypes.findRewardLevelComposeColor
import com.marriott.mrt.v10.core.util.RewardLevelTypes.levelName
import com.marriott.mrt.v10.core.util.toLoyaltyTier
import com.marriott.mrt.v10.features.loyalty.sub_features.member_card.model.MemberCardIntent
import com.marriott.mrt.v10.features.loyalty.sub_features.member_card.model.MemberCardState

internal object MemberCardUi : BaseComposeUI<MemberCardState, MemberCardIntent>() {

    @OptIn(ExperimentalMaterial3Api::class)
    @Composable
    override fun BuildUI(
        state: MemberCardState,
        processIntent: (MemberCardIntent) -> Unit,
    ) {
        BonvoyTheme(darkTheme = true) {
            ModalBottomSheet(
                title = stringResource(R.string.MY_QR_CODE),
                showTitleDivider = false,
                backgroundLayer = {
                    LoyaltyGradient(
                        tier = remember(state.level) { state.level.toLoyaltyTier() },
                        ratio = LoyaltyGradientRatio.RATIO_1_2_5,
                        modifier = Modifier.fillMaxSize(),
                    )
                },
                onDismiss = { processIntent(MemberCardIntent.NavigateBack) },
                footerContent = {
                    FooterButton(
                        state = state,
                        onClick = it,
                    )
                },
            ) {
                MemberCardView(
                    state = state,
                    processIntent = processIntent,
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun FooterButton(
    state: MemberCardState,
    onClick: () -> Unit,
) {
    Box(
        modifier = Modifier
            .background(color = state.level.findRewardLevelComposeColor(colors = BONVOY_LIGHT))
            .navigationBarsPadding()
    ) {
        HorizontalDivider(color = Color.White.copy(alpha = 0.2f))

        PrimaryButton(
            modifier = Modifier.padding(
                vertical = generalDimens.space_large,
                horizontal = generalDimens.space_xlarge,
            ),
            label = stringResource(R.string.DONE_BUTTON_TITLE),
            onClick = onClick,
        )
    }
}

@Composable
private fun ColumnScope.MemberCardView(
    state: MemberCardState,
    processIntent: (MemberCardIntent) -> Unit,
) {
    BonvoyTheme(darkTheme = false) {
        CardContent(state)

        Text(
            modifier = Modifier
                .padding(top = generalDimens.space_demi_xlarge)
                .padding(horizontal = generalDimens.space_demi_xlarge)
                .align(Alignment.CenterHorizontally),
            text = R.string.QR_CODE_HINT_3,
            type = Text.Type.BODY,
            textSize = Text.Size.X_SMALL,
            colorType = Text.ColorType.CUSTOM(Color.White.copy(alpha = 0.75f)),
        )

        Row(
            modifier = Modifier
                .padding(
                    top = generalDimens.space_large,
                    bottom = generalDimens.space_demi_xlarge,
                )
                .align(Alignment.CenterHorizontally),
            horizontalArrangement = Arrangement.spacedBy(generalDimens.space_demi_xlarge),
        ) {
            Text(
                modifier = Modifier.clickable {
                    processIntent(MemberCardIntent.NavigateToFAQ)
                },
                text = R.string.QR_CODE_TO_FAQ,
                type = Text.Type.BODY,
                textSize = Text.Size.X_SMALL,
                colorType = Text.ColorType.INVERSE,
                textDecoration = TextDecoration.Underline,
            )

            Text(
                modifier = Modifier.clickable {
                    processIntent(MemberCardIntent.NavigateToBenefitsDetail(level = state.level))
                },
                text = R.string.QR_CODE_BENEFIT_DETAIL,
                type = Text.Type.BODY,
                textSize = Text.Size.X_SMALL,
                colorType = Text.ColorType.INVERSE,
                textDecoration = TextDecoration.Underline,
            )
        }
    }
}

@Composable
private fun CardContent(state: MemberCardState) {
    Card(
        modifier = Modifier.padding(horizontal = generalDimens.space_xlarge),
        type = Card.Type.TYPE_2,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = generalDimens.space_large)
                .padding(horizontal = generalDimens.space_large),
            verticalArrangement = Arrangement.spacedBy(generalDimens.space_small),
        ) {
            Text(
                text = state.memberName,
                type = Text.Type.SUB_TITLE,
                textSize = Text.Size.MEDIUM,
            )

            Text(
                text = state.level.levelName,
                type = Text.Type.SUB_TITLE,
                textSize = Text.Size.MEDIUM,
            )

            Text(
                text = state.memberRewardNumber,
                type = Text.Type.SUB_TITLE,
                textSize = Text.Size.MEDIUM,
                colorType = Text.ColorType.ALTERNATE,
            )
        }

        HorizontalDivider(
            modifier = Modifier.padding(vertical = generalDimens.space_large),
            color = colors.divider,
        )

        QrCode(state)

        Text(
            modifier = Modifier
                .padding(top = generalDimens.space_large)
                .padding(horizontal = generalDimens.space_demi_xlarge),
            text = R.string.QR_CODE_HINT_1,
            type = Text.Type.SUB_TITLE,
            textSize = Text.Size.MEDIUM,
            colorType = Text.ColorType.ALTERNATE,
        )

        Text(
            modifier = Modifier
                .padding(
                    top = generalDimens.space_small,
                    bottom = generalDimens.space_demi_xlarge,
                )
                .padding(horizontal = generalDimens.space_demi_xlarge),
            text = R.string.QR_CODE_HINT_2,
            type = Text.Type.BODY,
            textSize = Text.Size.X_SMALL,
            colorType = Text.ColorType.ALTERNATE,
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
private fun QrCode(state: MemberCardState) {
    val qrCodeSize = 185.dp

    Box(modifier = Modifier.size(qrCodeSize)) {
        val bitmapState = rememberQrCodeBitmap(
            qrData = state.qrCodeData,
            size = with(LocalDensity.current) { qrCodeSize.roundToPx() },
        )

        when (bitmapState) {
            is LoadingState.Loading ->
                CircularProgressIndicator(
                    modifier = Modifier.align(Alignment.Center),
                    color = state.level.findRewardLevelComposeColor(),
                )

            is LoadingState.Success ->
                Image(
                    modifier = Modifier
                        .fillMaxSize()
                        .testTag("qrCode"),
                    bitmap = bitmapState.value,
                    contentDescription = stringResource(id = R.string.MEMBER_CARD_QR_CODE_DESCRIPTION),
                )

            is LoadingState.Error ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(StaticBonvoyColors.action_disabled_light),
                )
        }
    }
}

@Composable
private fun rememberQrCodeBitmap(
    qrData: String?,
    size: Int,
) = produceState(
    initialValue = LoadingState.Loading(),
    key1 = qrData,
    key2 = size,
) {
    if (qrData != null) {
        value = LoadingState.Loading()

        val bitmap = ImageUtils.generateBitmap(
            data = qrData,
            width = size,
            height = size
        )?.asImageBitmap()

        value = if (bitmap != null) {
            CrashReporter.endTransaction(TRANSACTION)

            LoadingState.Success(bitmap)
        } else {
            CrashReporter.failTransaction(
                tag = TRANSACTION,
                reason = "QRBitmap is null",
                properties = mapOf(
                    "qrData" to qrData,
                    "qrCodeWidth" to size,
                    "qrCodeHeight" to size,
                ),
            )

            LoadingState.Error()
        }
    }
}.value

@MrtPreview
@Composable
private fun MemberCardViewPreview() {
    BonvoyTheme(darkTheme = true) {
        Column(modifier = Modifier.height(IntrinsicSize.Min)) {
            val state = remember {
                MemberCardState(
                    memberName = "旅 享家",
                    memberRewardNumber = "526832100",
                    level = RewardLevelTypes.RewardsLevels.entries.random(),
                )
            }

            BottomSheet(
                title = stringResource(R.string.MY_QR_CODE),
                showTitleDivider = false,
                backgroundLayer = {
                    LoyaltyGradient(
                        tier = remember(state.level) { state.level.toLoyaltyTier() },
                        ratio = LoyaltyGradientRatio.RATIO_1_2_5,
                        modifier = Modifier.fillMaxSize(),
                    )
                },
            ) {
                MemberCardView(
                    state = state,
                    processIntent = {},
                )
            }

            FooterButton(
                state = state,
                onClick = {},
            )
        }
    }
}
