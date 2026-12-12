package com.marriott.mrt.v10.features.loyalty.account_hub.view

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.painter.ColorPainter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_components.card.ACardType8
import com.marriott.mrt.bonvoy_components.composables.PrimaryButton
import com.marriott.mrt.bonvoy_components.composables.Text
import com.marriott.mrt.bonvoy_components.composables.TextButton
import com.marriott.mrt.bonvoy_components.dynamic_image.DynamicImage
import com.marriott.mrt.bonvoy_components.extension.shadow02
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.colors
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.generalDimens
import com.marriott.mrt.bonvoy_components.theme.MrtPreview
import com.marriott.mrt.bonvoy_components.theme.StaticBonvoyColors
import com.marriott.mrt.v10.features.loyalty.account_hub.viewModel.adapter_model.AccountHubWishlist
import com.marriott.mrt.v10.features.loyalty.account_hub.viewModel.adapter_model.WishlistHotelItem

@Composable
internal fun AccountHubWishlistView(
    item: AccountHubWishlist,
    handleIntent: (intent: AccountHubWishlistViewIntent) -> Unit = {}
) {
    Column(
        Modifier
            .background(colors.contentBackground)
            .padding(vertical = generalDimens.space_demi_xlarge),
        verticalArrangement = Arrangement.spacedBy(generalDimens.space_large)
    ) {
        Row(
            Modifier.padding(horizontal = generalDimens.space_xlarge),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_heart_outlined_wishlist_10),
                contentDescription = null,
                modifier = Modifier
                    .padding(end = generalDimens.space_medium)
                    .size(20.dp)
                    .padding(1.dp),
                tint = colors.iconDefault
            )
            Text(
                text = stringResource(R.string.MY_WISHLIST),
                type = Text.Type.SUB_TITLE,
                textSize = Text.Size.LARGE,
                maxLines = 2,
            )
            Spacer(Modifier.weight(1f))
            TextButton(
                label = stringResource(R.string.VIEW_ALL_TITLE),
                rightIcon = R.drawable.ic_forward_arrow_10,
                modifier = Modifier.testTag("viewMoreButton"),
                action = { handleIntent(AccountHubWishlistViewIntent.OnViewAllClick) }
            )
        }
        if (item.wishlist.isNotEmpty()) {
            LazyRow(
                contentPadding = PaddingValues(horizontal = generalDimens.space_xlarge),
                horizontalArrangement = Arrangement.spacedBy(generalDimens.space_large),
            ) {
                itemsIndexed(item.wishlist, key = { _, item -> item.propertyCode }) { index, wishlistItem ->
                    HotelSmallCard(
                        wishlistItem = wishlistItem,
                        index = index,
                        handleIntent = handleIntent
                    )
                }
            }
        } else {
            EmptyWishlistView(handleIntent = handleIntent)
        }
    }
}

@Composable
private fun EmptyWishlistView(
    handleIntent: (intent: AccountHubWishlistViewIntent) -> Unit = {}
) {
    val spaceLarge = generalDimens.space_large
    ACardType8(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = generalDimens.space_xlarge),
        dotWidthPx = with(LocalDensity.current) { 2.dp.toPx() }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(spaceLarge),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(spaceLarge)
        ) {
            Text(
                text = stringResource(R.string.EMPTY_WISHLIST_TIPS),
                type = Text.Type.BODY,
                textSize = Text.Size.SMALL
            )
            PrimaryButton(
                label = stringResource(R.string.WISHLIST_EMPTY_STATE_CTA_TEXT),
                type = PrimaryButton.Type.SMALL
            ) {
                handleIntent(AccountHubWishlistViewIntent.OnStartToViewClick)
            }
        }
    }
}

@Composable
private fun HotelSmallCard(
    wishlistItem: WishlistHotelItem,
    index: Int,
    handleIntent: (intent: AccountHubWishlistViewIntent) -> Unit = {},
) {
    val spaceLarge = generalDimens.space_large
    Column(
        modifier = Modifier
            .width(147.dp)
            .shadow02(borderRadius = spaceLarge)
            .background(colors.contentBackground, RoundedCornerShape(spaceLarge))
            .clip(RoundedCornerShape(spaceLarge))
            .clickable {
                handleIntent(
                    AccountHubWishlistViewIntent.OnHotelItemClick(
                        propertyCode = wishlistItem.propertyCode,
                        index = index,
                    )
                )
            }
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(120.dp)
        ) {
            if (wishlistItem.imageUrl.isNotEmpty()) {
                DynamicImage(
                    url = wishlistItem.imageUrl,
                    loadingPainter = ColorPainter(StaticBonvoyColors.neutral_30),
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .align(Alignment.BottomCenter)
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                StaticBonvoyColors.gradient_0,
                                StaticBonvoyColors.gradient_54
                            )
                        )
                    )
            )
            if (wishlistItem.brandLogoResourceId != 0) {
                Image(
                    painter = painterResource(wishlistItem.brandLogoResourceId),
                    modifier = Modifier
                        .padding(
                            start = spaceLarge,
                            bottom = spaceLarge
                        )
                        .widthIn(max = 48.dp)
                        .heightIn(max = 32.dp)
                        .align(Alignment.BottomStart),
                    contentDescription = null,
                    colorFilter = ColorFilter.tint(StaticBonvoyColors.action_background_inverse),
                    contentScale = ContentScale.Fit,
                )
            }
        }

        Text(
            text = wishlistItem.folderName,
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    start = spaceLarge,
                    top = spaceLarge,
                    end = spaceLarge
                ),
            textAlign = TextAlign.Start,
            type = Text.Type.OVERLINE,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textSize = Text.Size.MEDIUM
        )
        Text(
            text = wishlistItem.hotelName,
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    start = spaceLarge,
                    bottom = spaceLarge,
                    end = spaceLarge,
                    top = generalDimens.space_medium
                ),
            textAlign = TextAlign.Start,
            type = Text.Type.SUB_TITLE,
            maxLines = 2,
            minLines = 2,
            overflow = TextOverflow.Ellipsis,
            textSize = Text.Size.SMALL
        )
    }
}

internal sealed interface AccountHubWishlistViewIntent {
    data object OnViewAllClick : AccountHubWishlistViewIntent
    data class OnHotelItemClick(
        val propertyCode: String,
        val index: Int,
    ) : AccountHubWishlistViewIntent
    data object OnStartToViewClick : AccountHubWishlistViewIntent
}

@MrtPreview
@Composable
private fun WashListPreview() {
    BonvoyTheme {
        AccountHubWishlistView(
            item = AccountHubWishlist(
                wishlist = listOf(
                    WishlistHotelItem(
                        propertyCode = "",
                        hotelName = "上海静安瑞吉酒店",
                        imageUrl = "https://",
                        folderName = "上海，CN",
                        brandLogoResourceId = R.drawable.ic_brand_marriott_10,
                    ),
                    WishlistHotelItem(
                        propertyCode = "",
                        hotelName = "京都 Chapter 臻品之选酒店",
                        imageUrl = "https://cache.marriott" +
                            ".com/content/dam/marriott-digital/bonvoy/global/en_us/photo/other/unlimited/assets" +
                            "/bonvoy-q12022glopro-mbappv122446-99240.jpg",
                        folderName = "日本种草酒店",
                        brandLogoResourceId = R.drawable.ic_brand_ac_10,
                    ),
                    WishlistHotelItem(
                        propertyCode = "",
                        hotelName = "京都 Chapter 臻品之选酒店1",
                        imageUrl = "https://cache.marriott" +
                            ".com/content/dam/marriott-digital/bonvoy/global/en_us/photo/other/unlimited/assets" +
                            "/bonvoy-q12022glopro-mbappv122446-99240.jpg",
                        folderName = "日本种草酒店",
                        brandLogoResourceId = R.drawable.ic_brand_autograph_10,
                    ),
                )
            )
        )
    }
}

@MrtPreview
@Composable
private fun NoWashListPreview() {
    BonvoyTheme {
        AccountHubWishlistView(
            item = AccountHubWishlist(
                wishlist = listOf()
            )
        )
    }
}
