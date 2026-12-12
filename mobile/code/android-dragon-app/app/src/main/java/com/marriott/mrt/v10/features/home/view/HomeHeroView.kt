package com.marriott.mrt.v10.features.home.view

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.constraintlayout.compose.ConstraintLayout
import androidx.constraintlayout.compose.Dimension
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_components.composables.LabelOverlay
import com.marriott.mrt.bonvoy_components.composables.OverlayButton
import com.marriott.mrt.bonvoy_components.composables.PrimaryButton
import com.marriott.mrt.bonvoy_components.composables.Text
import com.marriott.mrt.bonvoy_components.dynamic_image.DynamicImage
import com.marriott.mrt.bonvoy_components.text.HeadlineText
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.StaticBonvoyColors
import com.marriott.mrt.v10.core.persistence.models.dem.DEMContent
import com.marriott.mrt.v10.features.home.view_model.adapter_model.CategorySearchChipItem
import com.marriott.mrt.v10.features.home.view_model.adapter_model.HomeHeroTileItem

@Composable
fun HomeHeroView(
        item: HomeHeroTileItem,
        onCtaClicked: (destinationUrl: String, ctaText: String?) -> Unit,
        onCategorySearchChipClicked: (ctaText: String, destinationUrl: String, analyticsLocation: String) -> Unit
) {
    ConstraintLayout(
            Modifier
                .fillMaxWidth()
                .aspectRatio(1f)
    ) {
        val spacingXLarge = BonvoyTheme.generalDimens.space_xlarge
        val (backgroundImage, brandIcon, topGradient, bottomGradient, bottomContent) = createRefs()

        item.imageUrl?.let {
            DynamicImage(
                    it,
                    modifier = Modifier.constrainAs(backgroundImage) {
                        width = Dimension.matchParent
                        height = Dimension.matchParent
                    },
                    contentScale = ContentScale.Crop
            )
        }
        Box(
                Modifier
                    .constrainAs(topGradient) {
                        top.linkTo(parent.top)
                        bottom.linkTo(brandIcon.bottom, -spacingXLarge)
                        width = Dimension.matchParent
                        height = Dimension.fillToConstraints
                    }
                    .background(
                        Brush.verticalGradient(
                            listOf(Color.Black.copy(alpha = 0.6f), Color.Transparent)
                        )
                    )
        )
        Box(
                Modifier
                        .constrainAs(brandIcon) {
                            top.linkTo(parent.top, spacingXLarge)
                            start.linkTo(parent.start)
                            end.linkTo(parent.end)
                        }) {
            Image(
                    painterResource(R.drawable.ic_bonvoy_logo_10),
                    stringResource(R.string.MARRIOTT_BONVOY),
                    Modifier
                            .statusBarsPadding()
                            .height(40.dp)
                            .testTag("logoImage"),
                    contentScale = ContentScale.FillHeight
            )
        }
        Box(
                Modifier
                        .constrainAs(bottomGradient) {
                            width = Dimension.matchParent
                            height = Dimension.fillToConstraints
                            top.linkTo(bottomContent.top)
                            bottom.linkTo(parent.bottom)
                        }
                        .background(
                                Brush.verticalGradient(
                                        listOf(Color.Transparent, Color.Black.copy(alpha = 0.54f))
                                )
                        )
        )
        val bottomMargin = BonvoyTheme.generalDimens.space_large
        Column(
                Modifier
                        .constrainAs(bottomContent) {
                            bottom.linkTo(parent.bottom, margin = bottomMargin)
                            width = Dimension.matchParent
                            height = Dimension.wrapContent
                        }
                        .padding(BonvoyTheme.generalDimens.space_xlarge)) {
            when (item.contentType) {
                HomeHeroTileItem.HomeHeroContentType.OFFER -> HeroContentOffer(item, onCtaClicked)
                HomeHeroTileItem.HomeHeroContentType.IMAGE -> HeroContentImage(item, onCtaClicked)
                HomeHeroTileItem.HomeHeroContentType.SEARCH -> HeroContentSearch(item, onCategorySearchChipClicked)
                null -> Unit
            }
        }
    }
}

@Composable
private fun HeroContentOffer(
        item: HomeHeroTileItem,
        onCtaClicked: (destinationUrl: String, ctaText: String?) -> Unit
) {
    Column(
            Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(BonvoyTheme.generalDimens.space_medium)
    ) {
        item.headlineText?.let {
            HeadlineText(it)
        }
        item.callToActionText?.let {
            Row(
                    Modifier.clickable(item.destinationUrl.isNullOrEmpty().not()) {
                        onCtaClicked(item.destinationUrl!!, item.callToActionText)
                    },
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(
                            BonvoyTheme.generalDimens.space_small
                    )
            ) {
                Text(
                        it, Text.Type.SUB_TITLE, Text.Size.SMALL,
                        colorType = Text.ColorType.CUSTOM(StaticBonvoyColors.base_20),
                        modifier = Modifier.testTag("bookNowButton")
                )
                Image(
                        painterResource(R.drawable.ic_arrow_right), null,
                        Modifier.size(BonvoyTheme.generalDimens.space_large),
                        colorFilter = ColorFilter.tint(BonvoyTheme.colors.defaultTextInverse)
                )
            }
        }
        item.callToActionText2?.let { cta2 ->
            LabelOverlay(
                    cta2,
                    Modifier.clickable(item.destinationUrl2.isNullOrEmpty().not()) {
                        onCtaClicked(item.destinationUrl2!!, item.callToActionText2)
                    },
                    iconStart = CategorySearchChipItem.iconMap[item.callToActionImageName2?.lowercase()]?.let {
                        painterResource(it)
                    }
            )
        }
    }
}

@Composable
private fun HeroContentImage(
        item: HomeHeroTileItem,
        onCtaClicked: (destinationUrl: String, ctaText: String) -> Unit
) {
    item.callToActionText2?.let { cta ->
        item.headlineText?.let { headline ->
            Column(Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(
                            BonvoyTheme.generalDimens.space_large
                    ),
                    horizontalAlignment = Alignment.CenterHorizontally
            ) {
                HeadlineText(headline, Text.Size.LARGE, TextAlign.Center)
                PrimaryButton(
                        label = cta, type = PrimaryButton.Type.SMALL, inverse = true,
                        enabled = item.destinationUrl2 != null
                ) {
                    onCtaClicked(item.destinationUrl2!!, cta)
                }
            }
        } ?: run {
            Box(Modifier.fillMaxWidth()) {
                LabelOverlay(
                        cta,
                        iconStart = CategorySearchChipItem.iconMap[item.callToActionImageName2?.lowercase()]?.let {
                            painterResource(it)
                        },
                        modifier = Modifier.align(Alignment.CenterEnd).clickable(item.destinationUrl2 != null) {
                            onCtaClicked(item.destinationUrl2!!, cta)
                        }
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun HeroContentSearch(
        item: HomeHeroTileItem,
        onChipClicked: (ctaText: String, destinationUrl: String, analyticsLocation: String) -> Unit
) {
    item.headlineText?.let { headline ->
        Column(
                Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(BonvoyTheme.generalDimens.space_large),
                horizontalAlignment = Alignment.CenterHorizontally
        ) {
            HeadlineText(headline, Text.Size.LARGE, TextAlign.Center)
            FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(
                            BonvoyTheme.generalDimens.space_medium, Alignment.CenterHorizontally
                    ),
                    verticalArrangement = Arrangement.spacedBy(
                            BonvoyTheme.generalDimens.space_medium
                    ),
                    maxLines = 2
            ) {
                item.categorySearchChips.take(8).forEach {
                    OverlayButton(
                            label = it.ctaText,
                            icon = it.imageRes,
                            backgroundColor = StaticBonvoyColors.overlay_solid_inverse
                    ) {
                        onChipClicked(it.ctaText, it.destinationUrl, it.analyticsLocation)
                    }
                }
            }
        }
    }
}

@Preview
@Composable
private fun HomeHeroViewPreview_Offer_withCTA() {
    BonvoyTheme {
        HomeHeroView(
                HomeHeroTileItem(
                        "Android_HomeDiscoverHero_Dev",
                        category = "booking",
                        "",
                        "Save 20% on Bookings Now Through Sunday",
                        "Book Now",
                        null,
                        "https://buy.points.com/marketing/marriott/landing_page/index.html%22",
                        null,
                        "https://cache.marriott.com/marriottassets/Mobile/Native_Apps/BookingOffers/Q3POIN_iOS_Hero.JPG%22",
                        null,
                        "hero_OfferPlacement",
                        null,
                        emptyList(),
                        null,
                        null,
                        null,
                        {}
                ),
                { _, _ -> },
                { _, _, _ -> }
        )
    }
}

@Preview
@Composable
private fun HomeHeroViewPreview_Offer_withCTAAndLabel() {
    BonvoyTheme {
        HomeHeroView(
                HomeHeroTileItem(
                        "Android_HomeDiscoverHero_Dev",
                        category = "booking",
                        "",
                        "Save 20% on Bookings Now Through Sunday",
                        "Book Now",
                        "Bali, Indonesia",
                        "https://buy.points.com/marketing/marriott/landing_page/index.html%22",
                        "marriott://mobile?fid=SR&ct=Beijing,CN",
                        "https://cache.marriott.com/marriottassets/Mobile/Native_Apps/BookingOffers/Q3POIN_iOS_Hero.JPG%22",
                        null,
                        "hero_OfferPlacement",
                        null,
                        emptyList(),
                        null,
                        "location",
                        null,
                        {},
                ),
                { _, _ -> },
                { _, _, _ -> }
        )
    }
}

@Preview
@Composable
private fun HomeHeroViewPreview_Offer_withLabel() {
    BonvoyTheme {
        HomeHeroView(
                HomeHeroTileItem(
                        "Android_HomeDiscoverHero_Dev",
                        category = "booking",
                        "",
                        "Save 20% on Bookings Now Through Sunday",
                        null,
                        "Bali, Indonesia",
                        null,
                        "marriott://mobile?fid=SR&ct=Beijing,CN",
                        "https://cache.marriott.com/marriottassets/Mobile/Native_Apps/BookingOffers/Q3POIN_iOS_Hero.JPG%22",
                        null,
                        "hero_OfferPlacement",
                        null,
                        emptyList(),
                        null,
                        "location",
                        null,
                        {},
                ),
                { _, _ -> },
                { _, _, _ -> }
        )
    }
}

@Preview
@Composable
private fun HomeHeroViewPreview_HeroImage() {
    BonvoyTheme {
        HomeHeroView(
                HomeHeroTileItem(
                        "Android_HomeDiscoverHero_Dev",
                        category = "booking",
                        "",
                        null,
                        null,
                        "Bali, Indonesia",
                        "marriott://mobile?fid=SR&ct=Beijing,CN",
                        null,
                        "https://cache.marriott.com/marriottassets/Mobile/Native_Apps/BookingOffers/Q3POIN_iOS_Hero.JPG%22",
                        null,
                        "hero_Image",
                        null,
                        emptyList(),
                        null,
                        "location",
                        null,
                        {},
                ),
                { _, _ -> },
               { _, _, _ -> }
        )
    }
}

@Preview
@Composable
private fun HomeHeroViewPreview_HeroImageAndHeadline() {
    BonvoyTheme {
        HomeHeroView(
                HomeHeroTileItem(
                        "Android_HomeDiscoverHero_Dev",
                        category = "booking",
                        "",
                        "Save 20% on Bookings Now Through Sunday",
                        null,
                        "Bali, Indonesia",
                        "marriott://mobile?fid=SR&ct=Beijing,CN",
                        null,
                        "https://cache.marriott.com/marriottassets/Mobile/Native_Apps/BookingOffers/Q3POIN_iOS_Hero.JPG%22",
                        null,
                        "hero_ImageAndHeadline",
                        null,
                        emptyList(),
                        null,
                        "location",
                        null,
                        {},
                ),
                { _, _ -> },
                { _, _, _ -> }
        )
    }
}

@Preview
@Composable
private fun HomeHeroViewPreview_categorySearch() {
    BonvoyTheme {
        HomeHeroView(
                HomeHeroTileItem(
                        "Android_HomeDiscoverHero_Dev",
                        category = "booking",
                        "",
                        "Save 20% on Bookings Now Through Sunday",
                        null,
                        null,
                        null,
                        null,
                        "https://cache.marriott.com/marriottassets/Mobile/Native_Apps/BookingOffers/Q3POIN_iOS_Hero.JPG%22",
                        null,
                        "hero_AltSearchBottom",
                        null,
                        listOf(
                                DEMContent(
                                        callToActionText = "漫游北京",
                                        callToActionImageName = "star",
                                        destinationUrl = "marriott://mobile?fid=SR&ct=Beijing,CN"
                                ),
                                DEMContent(
                                        callToActionText = "探访上海",
                                        callToActionImageName = "beach",
                                        destinationUrl = "marriott://mobile?fid=SR&ct=Shanghai,CN"
                                ),
                                DEMContent(
                                        callToActionText = "巡游香港",
                                        callToActionImageName = "luxury",
                                        destinationUrl = "marriott://mobile?fid=SR&ct=Hongkong,CN"
                                )
                        ).let { it + it + it },
                        null,
                        null,
                        null,
                        {},
                ),
                { _, _ -> },
                { _, _, _ -> }
        )
    }
}