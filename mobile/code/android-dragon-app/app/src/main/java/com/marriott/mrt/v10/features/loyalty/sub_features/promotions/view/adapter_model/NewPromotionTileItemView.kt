package com.marriott.mrt.v10.features.loyalty.sub_features.promotions.view.adapter_model

import android.text.TextUtils
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.airbnb.lottie.LottieProperty
import com.airbnb.lottie.compose.LottieAnimation
import com.airbnb.lottie.compose.LottieCompositionSpec
import com.airbnb.lottie.compose.animateLottieCompositionAsState
import com.airbnb.lottie.compose.rememberLottieComposition
import com.airbnb.lottie.compose.rememberLottieDynamicProperties
import com.airbnb.lottie.compose.rememberLottieDynamicProperty
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_components.composables.AutoSizeText
import com.marriott.mrt.bonvoy_components.composables.AutoSizeTextConstraint
import com.marriott.mrt.bonvoy_components.composables.Card
import com.marriott.mrt.bonvoy_components.composables.Text
import com.marriott.mrt.bonvoy_components.dynamic_image.DynamicImage
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.generalDimens
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.textStyles
import com.marriott.mrt.bonvoy_components.theme.StaticBonvoyColors
import com.marriott.mrt.ui.common.views.AnnotatedText
import com.marriott.mrt.v10.ui.common.recycler_view.adapter_model.PromotionTileItem

@Composable
fun NewPromotionTileItemView(
        tile: PromotionTileItem,
        onNewPromotionDetailsClick: (String) -> Unit,
        onRegisterNewPromotionClick: (String) -> Unit,
        modifier: Modifier = Modifier,
        showNewPromotionBadge: Boolean = false
) {
    var parentHeight by remember { mutableIntStateOf(0) }
    var parentPosition by remember { mutableIntStateOf(0) }
    val density = LocalDensity.current

    Column(modifier.fillMaxSize()) {
        Card(type = Card.Type.TYPE_1,
             modifier = Modifier
                 .fillMaxWidth()
                 .onGloballyPositioned { layoutCoordinates ->
                     // Calculate the position of the Box
                     val globalPosition = layoutCoordinates.localToRoot(Offset.Zero)
                     val size = layoutCoordinates.size
                     parentHeight = size.height
                     parentPosition = globalPosition.y.toInt()
                 },
             onClick = { onNewPromotionDetailsClick(tile.promotionId) }
        ) {
            Box(Modifier.fillMaxSize()) {
                tile.imageUrl?.let {
                    DynamicImage(
                            url = tile.imageUrl,
                            loadingDrawable = R.drawable.ic_error_promotion_landing_10,
                            contentDescription = tile.imageUrlADA,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                    )
                }
                Box(
                        Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(
                                        Color(0x00000000), Color(0xFF000000)
                                    )
                                )
                            )
                )
                Box(
                        Modifier
                            .fillMaxSize()
                            .padding(horizontal = 20.dp)
                ) {
                    Column(
                            verticalArrangement = Arrangement.Bottom,
                            modifier = Modifier.fillMaxSize()
                    ) {
                        tile.title?.let {
                            Text(
                                    text = tile.title,
                                    type = Text.Type.SUB_TITLE,
                                    textSize = Text.Size.X_LARGE,
                                    colorType = Text.ColorType.CUSTOM(StaticBonvoyColors.default_text_dark),
                                    autoSizeTextConstraint = AutoSizeTextConstraint.Height(11.sp),
                                    overflow = TextOverflow.Ellipsis,
                                    maxLines = 3,
                                    modifier = Modifier
                                        .padding(bottom = generalDimens.space_small)
                                        .testTag("newPromoTitle")
                            )
                        }
                        tile.body?.let {
                            AnnotatedText(
                                    html = tile.body,
                                    style = R.style.Text_Body_Small_Inverse,
                                    modifier = Modifier.padding(
                                            bottom = generalDimens.space_demi_large),
                                    maxLines = 2,
                                    ellipsize = TextUtils.TruncateAt.END,
                                    autoSizeMin = with(density) {
                                        dimensionResource(id = R.dimen.text_size_auto_min_size).toSp()
                                    },
                                    autoSizeMax = with(density) {
                                        dimensionResource(id = R.dimen.text_size_body_small).toSp()
                                    },
                                    autoSizeStep = with(density) {
                                        dimensionResource(id = R.dimen.text_size_auto_step_size).toSp()
                                    }
                            )
                        }
                        Row(
                                Modifier
                                    .fillMaxWidth()
                                    .padding(bottom = generalDimens.space_demi_large)
                        ) {
                            OutlinedPromotionButtonSmallInverse(
                                    modifier = Modifier
                                        .weight(.4f)
                                        .padding(
                                            end = generalDimens.space_medium
                                        )
                                        .testTag("detailsButton"),
                                    label = stringResource(
                                            id = R.string.PROMOTIONS_BUTTON_DETAILS
                                    ),
                                    onClick = {
                                        onNewPromotionDetailsClick(tile.promotionId)
                                    }
                            )
                            PrimaryPromotionButtonSmallInverse(
                                modifier = Modifier
                                    .weight(.4f)
                                    .padding(start = generalDimens.space_medium)
                                    .testTag("registerButton"),
                                label = stringResource(
                                    id = R.string.PROMOTIONS_BUTTON_REGISTER
                                ),
                                onClick = {
                                    onRegisterNewPromotionClick(tile.promotionId)
                                }
                            )
                        }
                    }
                }
                if (showNewPromotionBadge) {
                    var animationPlayed by rememberSaveable { mutableStateOf(false) }
                    val composition by rememberLottieComposition(
                            LottieCompositionSpec.RawRes(R.raw.promotions_trophy_sparkle)
                    )
                    val dynamicProperties = rememberLottieDynamicProperties(
                            rememberLottieDynamicProperty(
                                    property = LottieProperty.COLOR,
                                    value = BonvoyTheme.colors.iconDefaultInverse.toArgb(),
                                    keyPath = arrayOf(
                                            "**"
                                    )
                            )
                    )
                    val animationState by animateLottieCompositionAsState(
                            composition = composition,
                            isPlaying = !animationPlayed,
                            restartOnPlay = true
                    )

                    LaunchedEffect(animationState) {
                        if (animationState == 1f) {
                            animationPlayed = true
                        }
                    }

                    Row(
                            Modifier
                                .align(Alignment.TopStart)
                                .padding(
                                    horizontal = 20.dp,
                                    vertical = generalDimens.space_large
                                )
                                .background(
                                    StaticBonvoyColors.overlay_solid, RoundedCornerShape(
                                    generalDimens.border_radius_m
                                )
                                )
                                .padding(vertical = generalDimens.space_medium)
                                .padding(start = 6.dp, end = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                    ) {
                        LottieAnimation(
                                composition = composition,
                                contentScale = ContentScale.Crop,
                                progress = { animationState },
                                modifier = Modifier.offset(y = (-2).dp),
                                dynamicProperties = dynamicProperties
                        )
                        Text(
                                R.string.NEW_PROMOTION_LABEL, Text.Type.BODY, Text.Size.X_SMALL,
                                colorType = Text.ColorType.CUSTOM(BonvoyTheme.colors.defaultTextInverse),
                                modifier = Modifier.testTag("newPromotionLabel")
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun OutlinedPromotionButtonSmallInverse(
        label: String, modifier: Modifier = Modifier, onClick: (() -> Unit)? = null
) {
    val textStyle = textStyles.textButtonSmall.copy(color = StaticBonvoyColors.default_text_dark)
    val iconSize = 16.dp
    var textHeight by remember { mutableStateOf(10.dp) }
    val density = LocalDensity.current

    OutlinedButton(modifier = modifier.heightIn(min = iconSize),
                   contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                   border = BorderStroke(
                           width = generalDimens.border_width_medium,
                           color = StaticBonvoyColors.action_border_dark
                   ), colors = ButtonDefaults.outlinedButtonColors(),
                   shape = RoundedCornerShape(percent = 50), onClick = { onClick?.invoke() }) {
        Row(
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
        ) {
            AutoSizeText(text = label, style = textStyle, maxLines = 1,
                         modifier = Modifier.onSizeChanged {
                             textHeight = with(density) { it.height.toDp() }
                         })
        }
    }
}

@Composable
fun PrimaryPromotionButtonSmallInverse(
        label: String, modifier: Modifier = Modifier, onClick: (() -> Unit)? = null
) {
    val textStyle = textStyles.textButtonSmall.copy(color = StaticBonvoyColors.default_text_light)
    val iconSize = 16.dp
    var textHeight by remember { mutableStateOf(10.dp) }
    val density = LocalDensity.current

    Button(modifier = modifier.heightIn(min = iconSize),
           contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
           colors = ButtonDefaults.buttonColors().copy(
                   contentColor = StaticBonvoyColors.base_20,
                   containerColor = StaticBonvoyColors.base_20
           ), shape = RoundedCornerShape(percent = 50), onClick = { onClick?.invoke() }) {
        Row(
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
        ) {
            AutoSizeText(text = label, style = textStyle, maxLines = 1,
                         modifier = Modifier.onSizeChanged {
                             textHeight = with(density) { it.height.toDp() }
                         })
        }
    }
}


@Preview
@Composable
fun PromotionLandingViewPreview() {
    BonvoyTheme {
        Column(Modifier.padding(32.dp)) {
            NewPromotionTileItemView(
                tile = PromotionTileItem(
                    promotionId = "123",
                    title = "Earn 1,000 Bonus Points & 1 Bonus Elite Night Credit Each Night",
                    body = "Bonus Points? Higher Elite Status? 1,000 Times. Yes.",
                    tileDescription = "New Room Promo",
                    imageUrl = "https://cache.marriott.com/content/dam/marriott-digital/bonvoy/global/en_us/photo/other/unlimited/assets/bonvoy-q12022glopro-mbappv122446-99240.jpg",
                    itemIndex = 0,
                    totalCards = 1
                ),
                {},
                {},
                showNewPromotionBadge = true
            )
        }
    }
}