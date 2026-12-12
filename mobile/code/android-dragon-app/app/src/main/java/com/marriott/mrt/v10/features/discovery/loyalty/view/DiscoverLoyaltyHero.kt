package com.marriott.mrt.v10.features.discovery.loyalty.view

import android.os.SystemClock
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.snapping.SnapPosition
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.pager.PageSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.painter.ColorPainter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_components.composables.IndicatedInfiniteHorizontalPager
import com.marriott.mrt.bonvoy_components.composables.Text
import com.marriott.mrt.bonvoy_components.composables.TextButton
import com.marriott.mrt.bonvoy_components.dynamic_image.DynamicImage
import com.marriott.mrt.bonvoy_components.text.HeadlineText
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.StaticBonvoyColors
import com.marriott.mrt.bonvoy_components.theme.StaticBonvoyGradientColors
import com.marriott.mrt.core.util.ServerTimeManager
import com.marriott.mrt.v10.features.discovery.loyalty.DiscoverLoyaltyRepository
import com.marriott.mrt.v10.features.discovery.loyalty.model.CommonCta
import com.marriott.mrt.v10.features.discovery.loyalty.model.HeroBannerBlock
import com.marriott.mrt.v10.features.discovery.loyalty.model.RegularTagBlock
import com.marriott.mrt.v10.features.discovery.loyalty.model.toTimeUnitItems
import com.marriott.mrt.v10.features.discovery.loyalty.view_model.DiscoverLoyaltyIntent
import com.marriott.mrt.v10.features.discovery.utils.DiscoverConstants
import kotlinx.coroutines.delay

private const val LOYALTY_HERO_RATIO = 5f / 4f

@Composable
fun DiscoverLoyaltyHero(
    modifier: Modifier = Modifier,
    heroes: List<HeroBannerBlock>,
    processIntent: (DiscoverLoyaltyIntent) -> Unit
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(LOYALTY_HERO_RATIO)
    ) {
        val pageCount = heroes.size
        IndicatedInfiniteHorizontalPager(
            actualSize = pageCount,
            pageSize = PageSize.Fill,
            enableInfinite = heroes.size > 1,
            enableAutoCarousel = heroes.size > 1,
            snapPosition = SnapPosition.Start,
        ) { pageIndex ->
            val heroContent = heroes[pageIndex]
            LoyaltyHeroCard(
                heroContent = heroContent,
                position = pageIndex,
                processIntent = processIntent,
            )
        }
    }
}

@Composable
private fun LoyaltyHeroCard(
    modifier: Modifier = Modifier,
    position: Int,
    heroContent: HeroBannerBlock,
    processIntent: (DiscoverLoyaltyIntent) -> Unit
) {
    LaunchedEffect(Unit) {
        processIntent(
            DiscoverLoyaltyIntent.OnMerchandisingImpression(
                tracking = heroContent.trackings?.firstOrNull(),
                subTabPageName = null,
                position = position,
            )
        )
    }
    Box(
        modifier = modifier.clickable(heroContent.target.isNullOrEmpty().not()) {
            heroContent.target?.let { destination ->
                processIntent(
                    DiscoverLoyaltyIntent.OnMerchandisingClick(
                        tracking = heroContent.trackings?.firstOrNull(),
                        subTabPageName = null,
                        position = position,
                        url = destination,
                        title = "",
                    )
                )
            }
        }
    ) {
        DynamicImage(
            url = heroContent.image?.url.orEmpty(),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize(),
            loadingPainter = ColorPainter(StaticBonvoyColors.neutral_30)
        )
        LoyaltyHeroMainContent(
            modifier = Modifier
                .fillMaxWidth()
                .align(alignment = Alignment.BottomCenter)
                .background(Brush.verticalGradient(StaticBonvoyGradientColors.gradient_home))
                .padding(horizontal = BonvoyTheme.generalDimens.space_xlarge)
                .padding(
                    top = BonvoyTheme.generalDimens.space_xlarge,
                    bottom = BonvoyTheme.generalDimens.space_demi_xxlarge
                ),
            heroContent = heroContent,
            position = position,
            processIntent = processIntent
        )
        (heroContent.tags?.firstOrNull() as? RegularTagBlock)?.let { tag ->
            if (!tag.text.isNullOrEmpty()) {
                LoyaltyTagOverlay(
                    value = tag.text,
                    modifier = Modifier.padding(BonvoyTheme.generalDimens.space_large),
                    leadingIconUrl = tag.icon?.url
                )
            }
        }
    }
}

@Composable
private fun LoyaltyHeroMainContent(
    modifier: Modifier = Modifier,
    heroContent: HeroBannerBlock,
    position: Int,
    processIntent: (DiscoverLoyaltyIntent) -> Unit
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(BonvoyTheme.generalDimens.space_small)
    ) {
        LoyaltyHeroCountdownCard(heroContent)
        LoyaltyHeroLabels(
            title = heroContent.title,
            subTitle = heroContent.body,
            callToAction = heroContent.cta,
            action = {
                heroContent.cta?.let { callToAction ->
                    processIntent(
                        DiscoverLoyaltyIntent.OnMerchandisingClick(
                            tracking = heroContent.trackings?.firstOrNull(),
                            subTabPageName = null,
                            position = position,
                            url = callToAction.target.orEmpty(),
                            title = callToAction.text.orEmpty()
                        )
                    )
                }
            }
        )
    }
}

@Composable
private fun LoyaltyHeroCountdownCard(heroContent: HeroBannerBlock) {
    val deadlineMillis = ServerTimeManager.calculateDeadlineMills(heroContent.endDateTimeMills)
    var remainingMillis by remember { mutableLongStateOf(0L) }
    val isCountdownAvailable = deadlineMillis != null && deadlineMillis > 0L
    if (isCountdownAvailable) {
        LaunchedEffect(deadlineMillis) {
            var currentRemaining = deadlineMillis - SystemClock.elapsedRealtime()
            while (currentRemaining > DiscoverConstants.MINIMUM_COUNTDOWN_MILLS) {
                remainingMillis = currentRemaining
                delay(DiscoverConstants.COUNTDOWN_INTERVAL_TEN_SECONDS)
                currentRemaining = deadlineMillis - SystemClock.elapsedRealtime()
            }
            remainingMillis = 0
        }
    }
    remainingMillis.toTimeUnitItems(
        DiscoverConstants.MINIMUM_COUNTDOWN_MILLS,
        DiscoverConstants.MAXIMUM_COUNTDOWN_DAYS
    )?.let { timeUnitItems ->
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(BonvoyTheme.generalDimens.space_small)
        ) {
            timeUnitItems.forEach {
                CountdownCard(modifier = Modifier.weight(1f), timeUnitItem = it)
            }
        }
    }
}

@Composable
private fun LoyaltyHeroLabels(
    title: String? = null,
    subTitle: String? = null,
    callToAction: CommonCta? = null,
    action: (() -> Unit)? = null
) {
    title?.let { title ->
        HeadlineText(text = title)
    }
    subTitle?.let { subTitle ->
        Text(
            text = subTitle,
            type = Text.Type.BODY,
            textSize = Text.Size.SMALL,
            colorType = Text.ColorType.CUSTOM(StaticBonvoyColors.base_20),
        )
    }
    callToAction?.text?.takeIf { it.trim().isNotEmpty() }?.let { text ->
        TextButton(
            label = text,
            rightIcon = R.drawable.ic_right_arrow_10,
            labelColor = BonvoyTheme.colors.defaultTextInverse,
            padding = PaddingValues(0.dp),
            action = action
        )
    }
}

@Preview
@Composable
fun DiscoverLoyaltyHeroPreview() {
    val heroes = DiscoverLoyaltyRepository
        .loadFallbackContent(LocalContext.current)?.loyaltyPage?.carousel?.items.orEmpty()
    BonvoyTheme {
        DiscoverLoyaltyHero(heroes = heroes, processIntent = {})
    }
}
