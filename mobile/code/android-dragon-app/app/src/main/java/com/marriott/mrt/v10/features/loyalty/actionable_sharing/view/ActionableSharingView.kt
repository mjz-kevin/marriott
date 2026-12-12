package com.marriott.mrt.v10.features.loyalty.actionable_sharing.view

import android.graphics.Bitmap
import android.net.Uri
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_components.composables.Card
import com.marriott.mrt.bonvoy_components.composables.CollapsibleHeaderLayout
import com.marriott.mrt.bonvoy_components.composables.Divider
import com.marriott.mrt.bonvoy_components.composables.PrimaryButton
import com.marriott.mrt.bonvoy_components.composables.Text
import com.marriott.mrt.bonvoy_components.theme.BonvoyStaticTextStyles
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.StaticBonvoyColors
import com.marriott.mrt.bonvoy_components.theme.StaticTextDimens
import com.marriott.mrt.core.extensions.shareImageIntent
import com.marriott.mrt.v10.core.actionable_share.ActionableShareReceiver
import com.marriott.mrt.v10.core.analytics.MarriottAnalyticsConstants
import com.marriott.mrt.v10.features.loyalty.actionable_sharing.view_model.ActionableSharingState
import com.marriott.mrt.v10.features.loyalty.actionable_sharing.view_model.ActionableSharingViewModel
import kotlinx.coroutines.launch

@Composable
fun ActionableSharingView(viewModel: ActionableSharingViewModel) {
    val state by viewModel.viewState.observeAsState(viewModel.buildInitialState())
    ActionableSharingViewContent(
            state, viewModel::onShareClicked, viewModel::clearImageFileUri,
            viewModel::onCloseClicked
    )
}

@Composable
private fun ActionableSharingViewContent(
        state: ActionableSharingState, onShareClicked: (Bitmap) -> Unit,
        clearImageFileUri: () -> Unit, onClose: () -> Unit
) {
    CollapsibleHeaderLayout(
            title = stringResource(R.string.SHARE_ACHIEVEMENTS_TITLE), isDialog = true,
            onLeftIconClicked = {
                onClose()
            }, leftIcon = R.drawable.ic_close_10
    ) {
        val customTextStyle =
                BonvoyStaticTextStyles.textSubTitleXLarge(StaticBonvoyColors.default_text_dark)
                        .copy(fontSize = StaticTextDimens.text_size_subtitle_large)
        val context = LocalContext.current
        val coroutineScope = rememberCoroutineScope()
        val graphicsLayer = rememberGraphicsLayer()

        LaunchedEffect(state.imageFileUri) {
            if (state.imageFileUri != null) {
                val screenshotUri = Uri.parse(state.imageFileUri.toString())
                context.shareImageIntent(
                        intentType = state.intentType,
                        screenshotUri = screenshotUri,
                        subject = state.subject,
                        text = state.text,
                        chooserTitle = state.chooserTitle,
                        pageName = ActionableSharingViewModel.PAGE_NAME,
                        description = ActionableSharingViewModel.DESCRIPTION,
                        location = MarriottAnalyticsConstants.Common.Value.LOC_FOOTER,
                        broadcastReceiver = ActionableShareReceiver()
                )
                clearImageFileUri()
            }
        }

        Column(
                Modifier
                        .fillMaxSize()
                        .background(BonvoyTheme.colors.contentBackground)
        ) {
            Column(
                    Modifier
                            .weight(1f)
                            .verticalScroll(rememberScrollState()),
                    horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                        stringResource(R.string.SHARE_ACHIEVEMENTS_ACCOUNT_DETAILS_BODY_TITLE),
                        Text.Type.BODY, Text.Size.SMALL,
                        Modifier
                                .padding(top = BonvoyTheme.generalDimens.space_demi_xlarge)
                                .padding(horizontal = BonvoyTheme.generalDimens.space_xlarge)
                                .testTag("shareAchievementsDescription")
                )
                Card(
                        Card.Type.TYPE_4,
                        Modifier
                                .padding(top = BonvoyTheme.generalDimens.space_demi_xlarge)
                                .size(328.dp, 228.dp)
                                .drawWithContent {
                                    graphicsLayer.record { this@drawWithContent.drawContent() }
                                    drawLayer(graphicsLayer)
                                }
                ) {
                    Box(Modifier.height(IntrinsicSize.Min)) {
                        state.rewardLevelCard?.let {
                            Image(
                                    painterResource(it), null,
                                    modifier = Modifier
                                            .fillMaxSize()
                            )
                        }
                        Row(Modifier.fillMaxSize()) {
                            Column(
                                    Modifier
                                            .fillMaxHeight()
                                            .weight(1f)
                                            .padding(
                                                    top = 20.dp,
                                                    start = BonvoyTheme.generalDimens.space_demi_xlarge
                                            )
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Image(
                                            painterResource(R.drawable.ic_ico_elitestatus_10), null,
                                            colorFilter = ColorFilter.tint(
                                                    BonvoyTheme.colors.iconDefaultInverse
                                            )
                                    )
                                    Text(
                                            state.rewardsLevelName ?: "", Text.Type.LABEL,
                                            Text.Size.X_SMALL,
                                            Modifier.padding(
                                                    start = BonvoyTheme.generalDimens.space_small
                                            ).testTag("statusLevel"),
                                            colorType = Text.ColorType.CUSTOM(
                                                    StaticBonvoyColors.base_20
                                            )
                                    )
                                }
                                Text(
                                        stringResource(
                                                R.string.REWARDS_FREE_NIGHT_CERTIFICATES_TOTAL_POINTS
                                        ), Text.Type.OVERLINE, Text.Size.MEDIUM,
                                        Modifier.padding(top = 28.dp),
                                        colorType = Text.ColorType.CUSTOM(
                                                StaticBonvoyColors.default_text_dark
                                        ),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                )
                                androidx.compose.material3.Text(
                                        state.totalPoints ?: "-",
                                        style = customTextStyle,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.testTag("totalPoints")
                                )
                                Spacer(Modifier.weight(1f))
                                Text(
                                        stringResource(R.string.REWARDS_LOYALTY_YEARS_TITLE),
                                        Text.Type.OVERLINE, Text.Size.MEDIUM,
                                        colorType = Text.ColorType.CUSTOM(
                                                StaticBonvoyColors.default_text_dark
                                        ),
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                )
                                androidx.compose.material3.Text(
                                        state.totalYears ?: "-",
                                        style = customTextStyle,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.padding(
                                                top = 20.dp,
                                                bottom = BonvoyTheme.generalDimens.space_large,
                                                end = BonvoyTheme.generalDimens.space_small
                                        ).testTag("totalYears")
                                )
                            }
                            Column(
                                    Modifier
                                            .weight(1f)
                                            .padding(start = BonvoyTheme.generalDimens.space_small)
                            ) {
                                Text(
                                        stringResource(
                                                R.string.REWARDS_FREE_NIGHT_CERTIFICATES_NIGHTS_THIS_YEAR
                                        ), Text.Type.OVERLINE, Text.Size.MEDIUM,
                                        Modifier.padding(top = 72.dp),
                                        colorType = Text.ColorType.CUSTOM(
                                                StaticBonvoyColors.default_text_dark
                                        ),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                )
                                androidx.compose.material3.Text(
                                        state.nightsThisYear ?: "-",
                                        style = customTextStyle,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.testTag("numberOfNightsThisYear")
                                )
                                Spacer(Modifier.weight(1f))
                                Text(
                                        stringResource(R.string.REWARDS_LIFETIME_NIGHTS_TITLE),
                                        Text.Type.OVERLINE, Text.Size.MEDIUM,
                                        Modifier.padding(
                                                top = BonvoyTheme.generalDimens.space_xlarge
                                        ),
                                        colorType = Text.ColorType.CUSTOM(
                                                StaticBonvoyColors.default_text_dark
                                        ),
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                )
                                androidx.compose.material3.Text(
                                        state.lifetimeNights ?: "-",
                                        style = customTextStyle,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.padding(
                                                top = 20.dp,
                                                bottom = BonvoyTheme.generalDimens.space_large,
                                                end = BonvoyTheme.generalDimens.space_small
                                        ).testTag("totalLifetimeNights")
                                )
                            }
                        }
                    }
                }
            }
            Divider()
            PrimaryButton(
                    Modifier
                            .padding(
                                    top = BonvoyTheme.generalDimens.space_large,
                                    bottom = BonvoyTheme.generalDimens.space_demi_xlarge
                            )
                            .padding(horizontal = BonvoyTheme.generalDimens.space_xlarge)
                            .testTag("shareButton"),
                    label = stringResource(R.string.SHARE_SHEET_SHARE)
            ) {
                coroutineScope.launch {
                    val bitmap = graphicsLayer.toImageBitmap()
                    onShareClicked(bitmap.asAndroidBitmap())
                }
            }
        }
    }
}

@Preview
@Composable
private fun ActionableSharingViewContentPreview() {
    BonvoyTheme {
        ActionableSharingViewContent(ActionableSharingState(
                "Platinum Elite",
                rewardLevelCard = R.drawable.ic_account_sharing_card_basic_10,
                totalPoints = "99,704,999",
                totalYears = "1"
        ), {}, {}, {})
    }
}