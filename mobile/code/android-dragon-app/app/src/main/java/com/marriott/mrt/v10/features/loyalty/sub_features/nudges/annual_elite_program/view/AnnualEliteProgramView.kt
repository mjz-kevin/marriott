package com.marriott.mrt.v10.features.loyalty.sub_features.nudges.annual_elite_program.view

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_components.composables.Divider
import com.marriott.mrt.bonvoy_components.composables.ListLink
import com.marriott.mrt.bonvoy_components.composables.PrimaryButton
import com.marriott.mrt.bonvoy_components.composables.Text
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.colors
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.generalDimens
import com.marriott.mrt.bonvoy_components.theme.StaticBonvoyColors
import com.marriott.mrt.v10.features.loyalty.sub_features.nudges.annual_elite_program.view_model.AnnualEliteProgramState
import com.marriott.mrt.v10.features.loyalty.sub_features.nudges.annual_elite_program.view_model.AnnualEliteProgramViewModel

@Composable
fun AnnualEliteProgramView(viewModel: AnnualEliteProgramViewModel) {
    val state by viewModel.viewState.observeAsState(initial = viewModel.buildInitialState())

    AnnualEliteProgramViewContent(
            state = state, onCloseClick = viewModel::onCloseClicked,
            onPromoOffersClick = viewModel::onPromotionsAndOffersClicked,
            onCreditCardClick = viewModel::onCreditCardClicked,
            onLearnMoreClick = viewModel::onLearnMoreClicked
    )
}

@Composable
fun AnnualEliteProgramViewContent(
        state: AnnualEliteProgramState,
        onCloseClick: () -> Unit,
        onPromoOffersClick: () -> Unit,
        onCreditCardClick: () -> Unit,
        onLearnMoreClick: () -> Unit
) {
    val svgPainter = painterResource(id = state.backgroundDrawable)
    Column(
            modifier = Modifier
                    .fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(Modifier.drawBehind {
            with(svgPainter) {
                draw(size = this@drawBehind.size)
            }
        }
        ) {
            Box(
                    Modifier
                            .padding(top = generalDimens.space_medium)
                            .size(47.dp, 4.dp)
                            .align(Alignment.CenterHorizontally)
                            .background(StaticBonvoyColors.neutral_10, RoundedCornerShape(50))
            )
                Icon(
                        painterResource(
                                com.marriott.mrt.bonvoy_components.R.drawable.ic_close_10
                        ),
                        stringResource(com.marriott.mrt.bonvoy_components.R.string.CLOSE_ADA),
                        tint = StaticBonvoyColors.icon_default_dark,
                        modifier = Modifier
                                .padding(
                                        end = generalDimens.space_xlarge,
                                        top = 12.dp,
                                        bottom = generalDimens.space_large
                                )
                                .clickable { onCloseClick() }
                                .align(Alignment.End)
                )
            Column(
                    Modifier
                            .padding(horizontal = generalDimens.space_xlarge)
            ) {
                Row(
                        Modifier
                                .background(colors.overlaySolid, RoundedCornerShape(8.dp))
                                .padding(
                                        generalDimens.space_medium
                                ), verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                            painter = painterResource(id = R.drawable.ic_calendar_10),
                            contentDescription = null, tint = StaticBonvoyColors.base_20
                    )
                    Text(
                            text = stringResource(id = R.string.ANNUAL_ELITE_PROGRAM_HEADER_DATE),
                            type = Text.Type.BODY,
                            textSize = Text.Size.X_SMALL,
                            colorType = Text.ColorType.CUSTOM(StaticBonvoyColors.default_text_dark),
                            modifier = Modifier.padding(start = generalDimens.space_small)
                    )
                }
                Text(
                        text = state.title,
                        type = Text.Type.TITLE,
                        textSize = Text.Size.SMALL,
                        colorType = Text.ColorType.CUSTOM(StaticBonvoyColors.neutral_10),
                        modifier = Modifier.padding(top = generalDimens.space_large)
                )
                Text(
                        text = state.description,
                        type = Text.Type.BODY,
                        textSize = Text.Size.MEDIUM,
                        colorType = Text.ColorType.CUSTOM(StaticBonvoyColors.neutral_10),
                        modifier = Modifier.padding(
                                top = generalDimens.space_large, bottom = generalDimens.space_xlarge
                        )
                )
            }
        }
        Column(
                Modifier
                        .fillMaxWidth()
                        .background(colors.contentBackground)
        ) {
            Column(Modifier.padding(horizontal = generalDimens.space_xlarge)) {
                Text(
                        text = stringResource(id = R.string.ANNUAL_ELITE_PROGRAM_SUB_TITLE),
                        type = Text.Type.BODY,
                        textSize = Text.Size.MEDIUM,
                        modifier = Modifier.padding(top = generalDimens.space_xlarge)
                )
                ListLink(
                        type = ListLink.Type.SMALL,
                        header1 = stringResource(
                                id = R.string.ANNUAL_ELITE_PROGRAM_PROMOTIONS_TITLE
                        ),
                        modifier = Modifier.padding(vertical = generalDimens.space_large),
                        startImage = {
                            Image(
                                    painter = painterResource(id = R.drawable.ic_tag_10),
                                    contentDescription = null,
                                    colorFilter = ColorFilter.tint(colors.iconDefault)
                            )
                        },
                        onClick = onPromoOffersClick
                )
                Divider()
                ListLink(
                        type = ListLink.Type.SMALL,
                        header1 = stringResource(
                                id = R.string.ANNUAL_ELITE_PROGRAM_CREDIT_CARDS_TITLE
                        ),
                        startImage = {
                            Icon(
                                    painter = painterResource(id = R.drawable.ic_key_station_10),
                                    contentDescription = null,
                                    tint = colors.iconDefault
                            )
                        },
                        onClick = onCreditCardClick
                )
            }
            Divider(Modifier.padding(top = 48.dp))
            PrimaryButton(
                    label = stringResource(id = R.string.LEARN_MORE),
                    modifier = Modifier.padding(
                            top = generalDimens.space_demi_xlarge,
                            bottom = generalDimens.space_xlarge
                    ).padding(horizontal = generalDimens.space_xlarge)
            ) {
                onLearnMoreClick()
            }
        }
    }
}

@Preview
@Composable
fun AnnualEliteProgramViewPreview() {
    BonvoyTheme {
        Column(Modifier.background(colors.contentBackgroundInverse)) {
            AnnualEliteProgramViewContent(
                    state = AnnualEliteProgramState(
                            title = "Your 2026 Elite Status",
                            description = "Your 2025 qualifying activity, including spend, nights stayed, and bonus nights earned through a promotion, credit card, or event, will determine your 2026 status.",
                            backgroundDrawable = R.drawable.bg_annual_elite_rewards_level_member_10
                    ), {}, {}, {}, {})
        }
    }
}