package com.marriott.mrt.v10.features.home.view.searchhub

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_components.composables.Text
import com.marriott.mrt.bonvoy_components.extension.applyIf
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.darkTheme
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.generalDimens
import com.marriott.mrt.bonvoy_components.theme.StaticBonvoyColors
import com.marriott.mrt.v10.core.util.RewardLevelTypes.LevelDescription
import com.marriott.mrt.v10.core.util.RewardLevelTypes.getHomeHeaderBackgroundBrush
import com.marriott.mrt.v10.core.util.RewardLevelTypes.getRewardLevelDescription
import com.marriott.mrt.v10.features.home.view_model.HomeUISection

@Composable
fun HomeSearchHubLoyaltyView(
        loyaltyInfo: HomeUISection.SearchHub.LoyaltyInfo,
        titaniumOrAmbassador: Boolean,
        onHeaderLoyaltyClicked: () -> Unit
) {
    val isAmbassador =
            loyaltyInfo.currentLevelType.getRewardLevelDescription() == LevelDescription.AMBASSADOR
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .applyIf(titaniumOrAmbassador.not()) {
                background(
                    loyaltyInfo.currentLevelType.getHomeHeaderBackgroundBrush(
                        darkTheme, titaniumOrAmbassador
                    )
                )
            }
            .padding(vertical = generalDimens.space_demi_large)
            .padding(horizontal = generalDimens.space_large)
            .clickable(onClick = onHeaderLoyaltyClicked),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(Modifier.weight(1f)) {
            Text(
                    modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 16.dp)
                            .testTag("userGreeting"),
                    text = stringResource(
                            R.string.HOME_HERO_PAGE_TILE_WELCOME_MESSAGE,
                            loyaltyInfo.memberName
                    ),
                    textSize = Text.Size.X_SMALL,
                    type = Text.Type.LABEL,
                    colorType = Text.ColorType.CUSTOM(
                            StaticBonvoyColors.default_text_inverse
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
            )
            Text(
                    text = loyaltyInfo.memberLevelText ?: "",
                    textSize = Text.Size.X_SMALL,
                    type = Text.Type.BODY,
                    colorType = Text.ColorType.CUSTOM(
                            Color(0xB2FFFFFF)
                    ),
                    modifier = Modifier.padding(top = generalDimens.space_small).testTag("memberStatus")
            )
        }

        Column(horizontalAlignment = Alignment.End) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                        modifier = Modifier.size(16.dp).testTag("starIcon"),
                        painter = painterResource(R.drawable.ic_star_10),
                        tint = StaticBonvoyColors.icon_default_inverse,
                        contentDescription = null
                )
                Text(
                        text = loyaltyInfo.points,
                        textSize = Text.Size.X_SMALL,
                        type = Text.Type.LABEL,
                        colorType = Text.ColorType.CUSTOM(
                                StaticBonvoyColors.default_text_inverse
                        ),
                        modifier = Modifier.padding(start = generalDimens.space_small).testTag("points")
                )
                loyaltyInfo.fnaNumber?.let {
                    Icon(
                            modifier = Modifier
                                .padding(start = generalDimens.space_demi_large)
                                .size(16.dp)
                                .testTag("awardIcon"),
                            painter = painterResource(R.drawable.ic_free_night_award_10),
                            tint = StaticBonvoyColors.icon_default_inverse,
                            contentDescription = null,
                    )
                    Text(
                            text = it.toString(),
                            textSize = Text.Size.X_SMALL,
                            type = Text.Type.LABEL,
                            colorType = Text.ColorType.CUSTOM(
                                    StaticBonvoyColors.default_text_inverse
                            ),
                            modifier = Modifier.padding(start = generalDimens.space_small).testTag("awardsNumber")
                    )
                }
            }
            Row(
                    modifier = Modifier.padding(top = generalDimens.space_small),
                    verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                        text = if (isAmbassador) {
                            stringResource(
                                    R.string.HOME_HEADER_NIGHTS_LABEL,
                                    loyaltyInfo.totalNightsThisYear
                            )
                        } else {
                            stringResource(
                                    R.string.HOME_HEADER_TOTAL_NIGHTS_LABEL,
                                    loyaltyInfo.totalNightsThisYear, loyaltyInfo.maximumLevelNights
                            )
                        },
                        textSize = Text.Size.X_SMALL,
                        type = Text.Type.BODY,
                        colorType = Text.ColorType.CUSTOM(
                                Color(0xB2FFFFFF)
                        ),
                        modifier = Modifier.testTag("numberOfNights")
                )
                loyaltyInfo.nextMemberLevelText?.let {
                    Text(
                            text = it,
                            textSize = Text.Size.X_SMALL,
                            type = Text.Type.BODY,
                            colorType = Text.ColorType.CUSTOM(
                                    Color(0xB2FFFFFF)
                            ),
                            modifier = Modifier.padding(start = generalDimens.space_small).testTag("nextMemberLevel")
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun HomeSearchHubLoyaltyViewPreview() {
    BonvoyTheme {
        HomeSearchHubLoyaltyView(
                HomeUISection.SearchHub.LoyaltyInfo(
                        currentLevelType = "MRD",
                        memberLevelText = "尊贵金卡会员",
                        memberName = "myname is jhgjsh",
                        points = "8,923,190",
                        fnaNumber = 3,
                        totalNightsThisYear = 6,
                        maximumLevelNights = 10,
                        nextMemberLevelText = "升级银卡会员"
                ),
                titaniumOrAmbassador = false,
                onHeaderLoyaltyClicked = {}
        )
    }
}