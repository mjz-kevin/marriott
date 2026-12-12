package com.marriott.mrt.v10.features.wishlist.create_wishlist.view

import android.content.res.Configuration
import androidx.annotation.ColorRes
import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.painter.ColorPainter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.airbnb.lottie.compose.LottieAnimation
import com.airbnb.lottie.compose.LottieCompositionSpec
import com.airbnb.lottie.compose.animateLottieCompositionAsState
import com.airbnb.lottie.compose.rememberLottieComposition
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_components.composables.Text
import com.marriott.mrt.bonvoy_components.dynamic_image.DynamicImage
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.generalDimens
import com.marriott.mrt.bonvoy_components.theme.StaticBonvoyColors
import com.marriott.mrt.v10.features.wishlist.adapter.WishListItem
import kotlinx.coroutines.delay

@Composable
fun WishListSaveToItemView(item: WishListItem) {
    Box(
            modifier = Modifier
                    .fillMaxWidth()
                    .alpha(item.wishlistItemAlpha())
                    .padding(horizontal = generalDimens.space_xlarge)
                    .padding(vertical = generalDimens.space_medium)
                    .clickable(enabled = item.isClickable()) {
                        item.actions?.onWishListClicked(item)
                    }) {
        Row(
                modifier = Modifier.fillMaxWidth()
        ) {
            DynamicImage(
                    url = item.imageList?.firstOrNull() ?: "",
                    loadingPainter = ColorPainter(StaticBonvoyColors.neutral_20),
                    modifier = Modifier
                            .size(56.dp)
                            .clip(RoundedCornerShape(generalDimens.border_radius_m))
                            .alpha(item.wishlistItemAlpha()),
                    contentScale = ContentScale.Crop
            )
            Column(
                    modifier = Modifier
                            .weight(1f)
                            .padding(
                                    start = generalDimens.space_large,
                                    end = generalDimens.space_small
                            )
                            .alpha(item.wishlistItemAlpha())
            ) {
                Text(
                        text = item.title ?: "",
                        type = Text.Type.SUB_TITLE,
                        textSize = Text.Size.MEDIUM,
                        modifier = Modifier.padding(top = generalDimens.space_medium)
                )
                if (item.isMaxAllowedPropertiesSavedPerWishlistReached.not()) {
                    Text(
                            text = item.propertiesSaved,
                            type = Text.Type.BODY,
                            textSize = Text.Size.X_SMALL,
                            colorType = Text.ColorType.ALTERNATE,
                            modifier = Modifier.padding(top = generalDimens.space_small)
                    )
                } else {
                    Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(top = generalDimens.space_small)
                    ) {
                        Icon(
                                painter = painterResource(R.drawable.ic_alert_10),
                                contentDescription = "",
                                tint = colorResource(R.color.neutral_40),
                                modifier = Modifier.padding(end = generalDimens.space_small)
                        )
                        Text(
                                text = R.string.WISHLIST_ERROR_PROPERTY_LIMIT,
                                type = Text.Type.BODY,
                                textSize = Text.Size.X_SMALL,
                                colorType = Text.ColorType.ALTERNATE
                        )

                    }
                }
            }
            TrailHeartIcon(item)
        }
    }
}

@Composable
fun TrailHeartIcon(item: WishListItem) {
    var animationPlayed by remember { mutableStateOf(false) }

    val composition by rememberLottieComposition(
            LottieCompositionSpec.RawRes(R.raw.heart_animation)
    )
    val animationState by animateLottieCompositionAsState(
            composition = composition,
            isPlaying = animationPlayed.not()
    )
    LaunchedEffect(animationState) {
        delay(500L)
        animationPlayed = true
    }
    if (item.selected.not()) {
        WishListItemHeartIcon(
                item.wishlistItemAlpha(), R.color.action_disabled_alternate,
                R.drawable.ic_heart_outlined_10
        )
    } else if (animationPlayed.not()) {
        LottieAnimation(
                modifier = Modifier
                        .size(24.dp)
                        .offset(y = generalDimens.space_large),
                composition = composition,
                progress = { animationState },
                contentScale = ContentScale.Crop
        )
    } else {
        WishListItemHeartIcon(
                item.wishlistItemAlpha(), R.color.icon_default,
                R.drawable.ic_heart_filled_wish_list_10
        )
    }
}

@Composable
fun WishListItemHeartIcon(alpha: Float, @ColorRes tintColor: Int, @DrawableRes heartIcon: Int) {
    Image(
            modifier = Modifier
                    .size(generalDimens.space_demi_xlarge)
                    .offset(y = generalDimens.space_large),
            alpha = alpha,
            colorFilter = ColorFilter.tint(
                    colorResource(tintColor)
            ),
            contentScale = ContentScale.Crop,
            painter = painterResource(heartIcon),
            contentDescription = stringResource(R.string.BUTTON_ADA)
    )
}

@Preview(uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun WishListSaveToItemViewPreview() {
    BonvoyTheme {
        WishListSaveToItemView(
                item = WishListItem(
                        title = "WishList1",
                        propertiesSaved = "May 2-4 \u2022 2 Guests \u2022 14 Saved",
                        propertyIds = emptyList(),
                        isMaxAllowedPropertiesSavedPerWishlistReached = false
                )
        )
    }
}