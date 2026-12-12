package com.marriott.mrt.v10.features.loyalty.account_hub.view.headerarc

import android.graphics.Point
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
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
import com.marriott.mrt.bonvoy_components.composables.Text
import com.marriott.mrt.bonvoy_components.extension.applyIf
import com.marriott.mrt.bonvoy_components.theme.BonvoyStaticTextStyles
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.RawLoyaltyColors
import com.marriott.mrt.bonvoy_components.theme.StaticBonvoyColors
import com.marriott.mrt.bonvoy_components.theme.StaticTextDimens
import com.marriott.mrt.core.extensions.getOrDefault
import com.marriott.mrt.core.util.Common
import com.marriott.mrt.v10.core.util.RewardLevelTypes
import com.marriott.mrt.v10.core.util.RewardLevelTypes.findRewardLevelColorByCode
import com.marriott.mrt.v10.core.util.RewardLevelTypes.findRewardLevelComposeColorByCode
import com.marriott.mrt.v10.core.util.RewardLevelTypes.getAccountHubBackgroundBrush
import com.marriott.mrt.v10.core.util.RewardLevelTypes.getRewardLevelDescription
import com.marriott.mrt.v10.features.loyalty.account_hub.viewModel.MyAccountMemberRewardsMeterData
import kotlinx.coroutines.delay
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.sin

private val CHECK_MARK_SIZE = 16.dp

@Composable
fun RewardsLevelArc(
    meterData: MyAccountMemberRewardsMeterData,
    bookAStayRequestVisible: Boolean,
    modifier: Modifier = Modifier,
    onAnimationHasPlayed: () -> Unit,
    onShowLevelLabels: () -> Unit = {},
    onShowMemberTierMessage: () -> Unit = {}
) {
    val density = LocalDensity.current
    val horizontalPadding = BonvoyTheme.generalDimens.space_xlarge
    val topPadding = BonvoyTheme.generalDimens.space_demi_xlarge
    val strokeWidth = BonvoyTheme.generalDimens.space_small
    val arcLayout = remember(density, horizontalPadding, topPadding, strokeWidth) {
        ArcLayout(
            paddingPx = with(density) { (CHECK_MARK_SIZE / 2).toPx() },
            horizontalPadding = horizontalPadding,
            horizontalPaddingPx = with(density) { horizontalPadding.toPx() },
            topPadding = topPadding,
            topPaddingPx = with(density) { topPadding.toPx() },
            strokeWidthPx = with(density) { strokeWidth.toPx() },
        )
    }

    var arcWidth by remember { mutableStateOf(0) }
    var checkMarkPositions by remember { mutableStateOf(listOf<CheckmarkPosition>()) }
    var checkMarkLabelPositions by remember { mutableStateOf(listOf<CheckmarkPosition>()) }
    var progressMarkerPosition by remember { mutableStateOf<CheckmarkPosition?>(null) }

    val levels =
        LocalContext.current.resources.getIntArray(R.array.reward_redesign_arc_levels).toList()
    val levelLabels =
        LocalContext.current.resources.getStringArray(R.array.reward_redesign_arc_level_labels).toList()

    val shouldAnimate = remember(meterData.hasAnimated) { !meterData.hasAnimated }
    var animationStarted by remember { mutableStateOf(!shouldAnimate) }
    var animationComplete by remember { mutableStateOf(!shouldAnimate) }
    val progressAnimation by animateFloatAsState(
        targetValue = if (animationStarted) {
            (meterData.totalNightsThisYear.toFloat() / meterData.nightsMeterMaxValue)
        } else {
            0f
        },
        label = "meter",
        animationSpec = tween(1700, 1300)
    ) {
        if (shouldAnimate && meterData.totalNightsThisYear > 0) {
            animationComplete = true
        }
    }

    val arcFillColor = meterData.currentLevelType.findRewardLevelComposeColorByCode()
    var showLevelLabels by remember { mutableStateOf(false) }
    var showMemberTierMessage by remember { mutableStateOf(false) }

    // step 2/3: animation complete, trigger callback and set `showMemberTierMessage` to true
    LaunchedEffect(animationComplete, shouldAnimate) {
        if (shouldAnimate && animationComplete) {
            onAnimationHasPlayed()
            showMemberTierMessage = true
        }
    }

    LaunchedEffect(showLevelLabels) {
        if (showLevelLabels) {
            onShowLevelLabels()
            delay(5000)
            showLevelLabels = false
        }
    }

    // step 1/3: update `animationStarted` to true to start animation
    LaunchedEffect(shouldAnimate) {
        if (shouldAnimate) {
            animationStarted = true
        }
    }

    LaunchedEffect(arcWidth, meterData) {
        checkMarkPositions = calculateCheckmarkPositions(
            (arcWidth - arcLayout.paddingPx * 4).roundToInt(),
            meterData.nightsMeterMaxValue,
            levels
        )

        checkMarkLabelPositions = calculateCheckmarkPositions(
            (arcWidth - arcLayout.paddingPx * 4 + arcLayout.horizontalPaddingPx * 1.5f).roundToInt(),
            meterData.nightsMeterMaxValue,
            levels
        )
    }

    // step 2-b/3: init progressMarkerPosition
    LaunchedEffect(arcWidth, meterData, animationComplete) {
        if (animationComplete) {
            progressMarkerPosition = calculateCheckmarkPosition(
                ((arcWidth - 4 * arcLayout.paddingPx) / 2f),
                (meterData.totalNightsThisYear.toFloat() / meterData.nightsMeterMaxValue).coerceIn(0f, 1f) * 180f
            )
        }
    }

    // step 3/3: show message
    LaunchedEffect(showMemberTierMessage) {
        if (showMemberTierMessage) {
            onShowMemberTierMessage()
            delay(5000)
            showMemberTierMessage = false
        }
    }

    Box(
        modifier
            .fillMaxWidth()
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null
            ) {
                showLevelLabels = true
            }
    ) {
        Arc(
            progress = progressAnimation,
            color = arcFillColor,
            arcLayout = arcLayout,
            modifier = Modifier
                .padding(horizontal = arcLayout.horizontalPadding)
                .padding(top = arcLayout.topPadding)
                .onSizeChanged {
                    arcWidth = it.width
                }
        )
        progressMarkerPosition?.let { marker ->
            ProgressMarker(
                meterData = meterData,
                marker = marker,
                arcLayout = arcLayout,
                arcFillColor = arcFillColor,
                onProgressMarkerClick = { showMemberTierMessage = true }
            )
        }
        checkMarkPositions.forEachIndexed { index, item ->
            CheckMark(
                item = item,
                progressAnimation = progressAnimation,
                arcLayout = arcLayout,
                arcFillColor = arcFillColor,
                progressMarkerPosition = progressMarkerPosition,
                level = levels[index],
                onCheckMarkerClick = { showMemberTierMessage = true },
            )
        }
        if (showLevelLabels) {
            checkMarkLabelPositions.forEachIndexed { index, item ->
                levelLabels.getOrNull(index)?.ifEmpty { null }?.let {
                    Box(
                        Modifier
                            .width(arcLayout.horizontalPadding)
                            .align(Alignment.TopStart)
                            .offset {
                                IntOffset(
                                    item.position.x + (arcLayout.horizontalPaddingPx * 0.25f).roundToInt(),
                                    item.position.y
                                )
                            }
                            .testTag("dotLevelInformation")
                    ) {
                        AutoSizeText(
                            it,
                            style = BonvoyStaticTextStyles.textBodyXSmall(
                                color = BonvoyTheme.colors.alternateText
                            ).copy(
                                lineHeight = StaticTextDimens.text_size_body_x_small
                            ),
                            maxLines = 2,
                            modifier = Modifier.align(Alignment.Center),
                            constraint = AutoSizeTextConstraint.Width(),
                        )
                    }
                }
            }
        }
        TotalNightsLargeTextView(
            meterData = meterData,
            progressAnimation = progressAnimation,
            arcLayout = arcLayout.copy(arcWidth = arcWidth),
            bookAStayRequestVisible = bookAStayRequestVisible,
            lottieAnimation = LottieAnimationConfig(
                shouldAnimate = shouldAnimate,
                isAnimationComplete = animationComplete,
                onDone = { animationComplete = true },
            ),
        )
        if (showMemberTierMessage && progressMarkerPosition != null && meterData.memberTierMessage != null) {
            MemberTierMessageBubble(
                meterData = meterData,
                progressMarkerPosition = progressMarkerPosition!!,
                arcWidth = arcWidth,
                arcLayout = arcLayout,
            )
        }
    }
}

@Composable
private fun BoxScope.CheckMark(
    item: CheckmarkPosition,
    progressAnimation: Float,
    arcLayout: ArcLayout,
    arcFillColor: Color,
    progressMarkerPosition: CheckmarkPosition?,
    level: Int,
    onCheckMarkerClick: () -> Unit,
) {
    val achieved = if (progressAnimation == 0f) {
        false
    } else {
        item.angle <= progressAnimation * 180f
    }
    Box(
        Modifier
            .align(Alignment.TopStart)
            .offset {
                IntOffset(
                    item.position.x + (arcLayout.paddingPx + arcLayout.horizontalPaddingPx).roundToInt(),
                    item.position.y + arcLayout.topPaddingPx.roundToInt()
                )
            }
            .size(CHECK_MARK_SIZE)
            .background(
                if (achieved) {
                    arcFillColor
                } else {
                    BonvoyTheme.colors.progressBarGradient
                }, RoundedCornerShape(50)
            )
            .clickable(
                enabled = item.angle == progressMarkerPosition?.angle,
                onClick = onCheckMarkerClick,
            )
    ) {
        if (achieved) {
            Image(
                painterResource(R.drawable.ic_arc_check_only_10), null,
                Modifier
                    .align(Alignment.Center)
                    .size(16.dp),
                colorFilter = ColorFilter.tint(BonvoyTheme.colors.contentBackground)
            )
        } else {
            androidx.compose.material3.Text(
                text = level.toString(),
                style = BonvoyStaticTextStyles.textLabelSmall(
                    BonvoyTheme.colors.iconAlt
                ).copy(fontSize = 8.sp, lineHeight = 8.sp),
                modifier = Modifier.align(Alignment.Center)
            )
        }
    }
}

@Composable
private fun BoxScope.ProgressMarker(
    meterData: MyAccountMemberRewardsMeterData,
    marker: CheckmarkPosition,
    arcLayout: ArcLayout,
    arcFillColor: Color,
    onProgressMarkerClick: () -> Unit,
) {
    val backgroundBrush =
        if (BonvoyTheme.darkTheme) null else meterData.currentLevelType.getAccountHubBackgroundBrush()
    Box(
        Modifier
            .align(Alignment.TopStart)
            .offset {
                IntOffset(
                    marker.position.x + (arcLayout.horizontalPaddingPx + arcLayout.paddingPx * 0.5f).roundToInt(),
                    marker.position.y + (arcLayout.paddingPx * 2.5f).roundToInt()
                )
            }
            .size(24.dp)
            .clickable(onClick = onProgressMarkerClick)
            .padding(7.dp)
            .applyIf(backgroundBrush != null, elseBlock = {
                background(arcFillColor, RoundedCornerShape(50))
            }) {
                background(backgroundBrush!!, RoundedCornerShape(50))
            }
            .shadow(
                elevation = BonvoyTheme.generalDimens.shadow_04,
                ambientColor = Color.Black.copy(alpha = 0.6f),
                spotColor = Color.Black.copy(alpha = 0.6f),
                shape = RoundedCornerShape(50)
            )
    )
}

@Composable
private fun BoxScope.MemberTierMessageBubble(
    meterData: MyAccountMemberRewardsMeterData,
    progressMarkerPosition: CheckmarkPosition,
    arcWidth: Int,
    arcLayout: ArcLayout,
) {
    val density = LocalDensity.current
    val textMeasurer = rememberTextMeasurer()
    val textSize = remember(meterData.memberTierMessage, arcWidth) {
        textMeasurer.measure(
            meterData.memberTierMessage.orEmpty(),
            style = BonvoyStaticTextStyles.textBodyXSmall(),
            constraints = Constraints.fixedHeight(
                with(density) {
                    StaticTextDimens.line_height_body_x_small.toPx().roundToInt()
                })
        ).size
    }
    val horizontalOffset = remember(progressMarkerPosition?.angle, textSize.width) {
        val restWidth = arcWidth - progressMarkerPosition?.position?.x.getOrDefault()
        val offset = if (restWidth > textSize.width) {
            0
        } else {
            restWidth - textSize.width
        }
        min(offset, -arcLayout.paddingPx.roundToInt())
    }
    val messageBackgroundColor = StaticBonvoyColors.neutral_30.copy(alpha = 0.8f)

    Column(
        Modifier
            .align(Alignment.TopStart)
            .offset {
                IntOffset(
                    progressMarkerPosition!!.position.x + (arcLayout.horizontalPaddingPx + arcLayout.paddingPx).roundToInt(),
                    progressMarkerPosition!!.position.y - (textSize.height)
                )
            }
    ) {
        val textColor = if (RewardLevelTypes.LevelDescription.isBasicMember(
                meterData.currentLevelType.getRewardLevelDescription()
            )
        ) {
            RawLoyaltyColors.member_middle
        } else {
            colorResource(meterData.currentLevelType.findRewardLevelColorByCode(Common.UIMode.LIGHT))
        }
        Text(
            text = meterData.memberTierMessage.orEmpty(),
            type = Text.Type.BODY,
            textSize = Text.Size.X_SMALL,
            modifier = Modifier
                .offset {
                    IntOffset(horizontalOffset, 0)
                }
                .widthIn(max = with(density) { (arcWidth + arcLayout.horizontalPaddingPx).toDp() })
                .background(
                    messageBackgroundColor,
                    RoundedCornerShape(
                        BonvoyTheme.generalDimens.border_radius_m
                    )
                )
                .padding(
                    horizontal = BonvoyTheme.generalDimens.space_demi_large,
                    vertical = BonvoyTheme.generalDimens.space_medium
                ),
            colorType = Text.ColorType.CUSTOM(textColor),
            maxLines = 1,
        )
        Canvas(
            Modifier.size(
                BonvoyTheme.generalDimens.space_large,
                BonvoyTheme.generalDimens.space_medium
            )
        ) {
            val path = Path().apply {
                moveTo(0f, 0f)
                lineTo(size.width, 0f)
                lineTo(size.width / 2f, size.height)
                close()
            }
            drawPath(path, messageBackgroundColor)
        }
    }
}

@Composable
private fun BoxScope.TotalNightsLargeTextView(
    meterData: MyAccountMemberRewardsMeterData,
    progressAnimation: Float,
    arcLayout: ArcLayout,
    bookAStayRequestVisible: Boolean,
    lottieAnimation: LottieAnimationConfig,
) {
    if (meterData.totalNightsThisYear > 0) {
        val arcFillColor = meterData.currentLevelType.findRewardLevelComposeColorByCode()
        Text(
            text = (progressAnimation * meterData.nightsMeterMaxValue).roundToInt().toString(),
            type = Text.Type.NUMERIC,
            textSize = Text.Size.LARGE,
            modifier = Modifier
                .padding(bottom = BonvoyTheme.generalDimens.space_small)
                .align(Alignment.BottomCenter)
                .testTag("numberOfNights"),
            colorType = Text.ColorType.CUSTOM(arcFillColor)
        )
    } else {
        val composition by rememberLottieComposition(
            LottieCompositionSpec.RawRes(R.raw.moon_stars_animation)
        )
        val animationState by animateLottieCompositionAsState(
            composition = composition,
            isPlaying = lottieAnimation.shouldAnimate && !lottieAnimation.isAnimationComplete,
            restartOnPlay = true,
        )
        LaunchedEffect(animationState, lottieAnimation.shouldAnimate, lottieAnimation.isAnimationComplete) {
            if (lottieAnimation.shouldAnimate && !lottieAnimation.isAnimationComplete && animationState >= 1f) {
                lottieAnimation.onDone()
            }
        }
        val dynamicProperties = rememberLottieDynamicProperties(
            rememberLottieDynamicProperty(
                property = LottieProperty.COLOR,
                value = meterData.currentLevelType.findRewardLevelComposeColorByCode().toArgb(),
                keyPath = arrayOf(
                    "**"
                )
            )
        )
        Column(
            Modifier
                .padding(top = arcLayout.topPadding)
                .align(Alignment.Center),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            LottieAnimation(
                composition = composition,
                progress = {
                    if (!lottieAnimation.shouldAnimate) {
                        1f
                    } else {
                        animationState
                    }
                },
                contentScale = ContentScale.Crop,
                dynamicProperties = dynamicProperties,
                modifier = Modifier.testTag("animatedImage")

            )
            if (bookAStayRequestVisible) {
                val density = LocalDensity.current
                val textHorizontalPadding = BonvoyTheme.generalDimens.space_large
                val textMaxWidth = remember(
                    key1 = arcLayout.arcWidth,
                    key2 = arcLayout.paddingPx,
                    key3 = density,
                ) {
                    with(density) {
                        (arcLayout.arcWidth - arcLayout.paddingPx * 4 - textHorizontalPadding.toPx() * 2)
                            .coerceAtLeast(0f)
                            .toDp()
                    }
                }
                Text(
                    text = R.string.BOOK_A_STAY_TO_EARN,
                    type = Text.Type.BODY,
                    textSize = Text.Size.XX_SMALL,
                    colorType = Text.ColorType.ALTERNATE,
                    maxLines = 2,
                    textAlign = TextAlign.Center,
                    modifier = if (arcLayout.arcWidth > 0) {
                        Modifier.width(textMaxWidth)
                    } else {
                        Modifier
                    }.testTag("noStayText"),
                )
            }
        }
    }
}

@Composable
private fun Arc(
    progress: Float,
    color: Color,
    arcLayout: ArcLayout,
    modifier: Modifier = Modifier
) {
    val emptyColor = BonvoyTheme.colors.progressBarGradient
    val padding = arcLayout.paddingPx
    val strokeWidth = arcLayout.strokeWidthPx

    Canvas(
        modifier
            .fillMaxWidth()
            .aspectRatio(2f)
    ) {
        val width = size.width - (4 * padding)
        val height = width
        drawArc(
            color = emptyColor,
            startAngle = 180f,
            sweepAngle = 180f,
            useCenter = false,
            size = Size(width, height),
            topLeft = Offset(padding * 2, padding),
            style = Stroke(strokeWidth, cap = StrokeCap.Round)
        )
        drawArc(
            color = color,
            startAngle = 180f,
            sweepAngle = progress.coerceIn(0f, 1f) * 180f,
            useCenter = false,
            size = Size(width, height),
            topLeft = Offset(padding * 2, padding),
            style = Stroke(strokeWidth, cap = StrokeCap.Round)
        )
    }
}

private data class ArcLayout(
    val paddingPx: Float,
    val horizontalPadding: Dp,
    val horizontalPaddingPx: Float,
    val topPadding: Dp,
    val topPaddingPx: Float,
    val strokeWidthPx: Float,
    val arcWidth: Int = 0,
)

private data class LottieAnimationConfig(
    val shouldAnimate: Boolean,
    val isAnimationComplete: Boolean,
    val onDone: () -> Unit,
)

private data class CheckmarkPosition(
    val angle: Float,
    val position: Point
)

private fun calculateCheckmarkPositions(
    diameter: Int, maxValue: Int, levels: List<Int>
): List<CheckmarkPosition> {
    val radius = diameter / 2f
    return levels.filter { it <= maxValue }.map {
        val angle = (it.toFloat() / maxValue) * 180f
        calculateCheckmarkPosition(radius, angle)
    }
}

private fun calculateCheckmarkPosition(
    radius: Float, angle: Float
): CheckmarkPosition {
    val x = radius - radius * cos(Math.PI * 2 * angle / 360)
    val y = radius - radius * sin(Math.PI * 2 * angle / 360)
    return CheckmarkPosition(angle, Point(x.roundToInt(), y.roundToInt()))
}

@Preview(locale = "zh")
@Composable
fun RewardsLevelArcPreview() {
    BonvoyTheme {
        Box(
            Modifier
                .width(340.dp)
                .padding(top = 100.dp)
        ) {
            RewardsLevelArc(
                MyAccountMemberRewardsMeterData(
                    65,
                    100,
                    "GAC",
                    false,
                    true,
                    memberTierMessage = stringResource(
                        R.string.ACCOUNT_TAB_ACCOUNT_HEADER_ARC_TIER_MESSAGE_RENEWAL, 5
                    )
                ), false, Modifier, {}, {}, {}
            )
        }
    }
}

@Preview
@Composable
fun RewardsLevelArcPreviewLottieAnimation() {
    BonvoyTheme {
        Box(
            Modifier
                .width(340.dp)
                .padding(top = 100.dp)
        ) {
            RewardsLevelArc(
                MyAccountMemberRewardsMeterData(
                    0,
                    100,
                    "GAC",
                    true,
                    true,
                    memberTierMessage = stringResource(
                        R.string.ACCOUNT_TAB_ACCOUNT_HEADER_ARC_TIER_MESSAGE_RENEWAL, 5
                    )
                ), true, Modifier, {}, {}, {}
            )
        }
    }
}

@Preview
@Composable
fun RewardsLevelArcPreviewNoNights() {
    BonvoyTheme {
        Box(Modifier.width(340.dp)) {
            RewardsLevelArc(
                MyAccountMemberRewardsMeterData(
                    0,
                    75,
                    "GAC",
                    false,
                    true,
                    memberTierMessage = "Test"
                ), false, Modifier, {}, {}, {}
            )
        }
    }
}

@Preview
@Composable
fun RewardsLevelArcPreviewNoNightsNoPointsBasicMember() {
    BonvoyTheme {
        Box(Modifier.width(340.dp)) {
            RewardsLevelArc(
                MyAccountMemberRewardsMeterData(
                    0,
                    75,
                    "R",
                    false,
                    true
                ), true, Modifier, {}, {}, {}
            )
        }
    }
}

@Preview
@Composable
fun ArcPreview() {
    BonvoyTheme {
        val density = LocalDensity.current
        val horizontalPadding = BonvoyTheme.generalDimens.space_xlarge
        val topPadding = BonvoyTheme.generalDimens.space_demi_xlarge
        val strokeWidth = BonvoyTheme.generalDimens.space_small
        val arcLayout = remember(density, horizontalPadding, topPadding, strokeWidth) {
            ArcLayout(
                paddingPx = with(density) { (CHECK_MARK_SIZE / 2).toPx() },
                horizontalPadding = horizontalPadding,
                horizontalPaddingPx = with(density) { horizontalPadding.toPx() },
                topPadding = topPadding,
                topPaddingPx = with(density) { topPadding.toPx() },
                strokeWidthPx = with(density) { strokeWidth.toPx() },
            )
        }
        Box(Modifier.width(200.dp)) {
            Arc(0.4f, Color.Red, arcLayout)
        }
    }
}