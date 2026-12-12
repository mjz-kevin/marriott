package com.marriott.mrt.bonvoy_components.composables

import android.annotation.SuppressLint
import android.content.res.Configuration
import android.util.Log
import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.animation.core.AnimationSpec
import androidx.compose.animation.core.AnimationState
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.DecayAnimationSpec
import androidx.compose.animation.core.animateDecay
import androidx.compose.animation.core.animateTo
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.outlined.AddCircle
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.TopAppBarScrollBehavior
import androidx.compose.material3.TopAppBarState
import androidx.compose.material3.rememberTopAppBarState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Velocity
import androidx.compose.ui.unit.dp
import androidx.constraintlayout.compose.ConstraintLayout
import androidx.constraintlayout.compose.Dimension
import com.marriott.mrt.bonvoy_components.R
import com.marriott.mrt.bonvoy_components.extension.applyIf
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.generalDimens
import kotlin.math.abs

private const val DRAG_HANDLE_WIDTH = 42
private const val DRAG_HANDLE_HEIGHT = 4
private const val DRAG_HANDLE_CORNER_RADIUS = 2

/**
 * Layout that contains a collapsible header.
 *
 * __This should be used as default if no customizations are required.__
 *
 * As the content scrolls up, the expanded title (together with [overline] and [textButton] scroll away and the collapsed title becomes visible.
 *
 * Note: The textButton is moved 4.dp to the right (to match Figma comps) compared to when passing in a custom expanded header
 *
 * @param title - will be displayed in collapsed and expanded state
 * @param onLeftIconClicked - triggered when the left icon (up, close) is clicked
 * @param leftIcon - drawable resource int for top left icon, defaults to [R.drawable.ic_arrow_back]
 * @param leftDescription - string resource int for description of top left icon, defaults to [R.string.BACK_ADA]
 * @param overline - text displayed above the title
 * @param rightActions - UI elements that are always visible to the right of the collapsed title
 * @param textButton - button to the right of the expanded title. It's only visible in the expanded state
 * @param isDialog - if true, the collapsed header gets rounded corners on top
 * @param alternativeBackground - the background changes from contentBackground to baseBackground
 * @param showDragHandle - if true, a drag handle is shown above the collapsed title row
 * @param centerCollapsedTitle - if true, the collapsed title is horizontally centered between the side actions
 * @param showDivider - if true, a divider is shown below the collapsed title row
 * @param requestExpandedContentHeightSet - when this lambda returns true, the expanded content height will be set
 * @param content - the content that is displayed below the collapsed and expanded sections
 */
@Composable
fun CollapsibleHeaderLayout(
        title: String,
        onLeftIconClicked: () -> Unit,
        @DrawableRes leftIcon: Int = R.drawable.ic_arrow_back,
        @StringRes leftDescription: Int = R.string.BACK_ADA,
        overline: String? = null,
        rightActions: @Composable (RowScope.() -> Unit)? = null,
        textButton: @Composable (() -> Unit)? = null,
        isDialog: Boolean = false,
        alternativeBackground: Boolean = false,
        showDragHandle: Boolean = false,
        centerCollapsedTitle: Boolean = false,
        showDivider: Boolean = true,
        requestExpandedContentHeightSet: () -> Boolean = { true },
        content: @Composable BoxScope.() -> Unit
) {
    CollapsibleHeaderLayout(
            title = title,
            overline = overline,
            leftAction = {
                Icon(
                        painter = painterResource(leftIcon),
                        contentDescription = stringResource(leftDescription),
                        tint = BonvoyTheme.colors.iconAction,
                        modifier = Modifier
                            .clickable {
                                onLeftIconClicked()
                            }
                            .testTag("backButton")
                )
            },
            rightActions = rightActions,
            textButton = textButton,
            isDialog = isDialog,
            alternativeBackground = alternativeBackground,
            showDragHandle = showDragHandle,
            centerCollapsedTitle = centerCollapsedTitle,
            showDivider = showDivider,
            requestExpandedContentHeightSet = requestExpandedContentHeightSet,
            content = content
    )
}

/**
 * Layout that contains a collapsible header. As the content scrolls up, the expanded title (together with [overline] and [textButton] scroll away and the collapsed title becomes visible.
 *
 * Note: The textButton is moved 4.dp to the right (to match Figma comps) compared to when passing in a custom expanded header
 *
 * @param title - will be displayed in collapsed and expanded state
 * @param overline - text displayed above the title
 * @param leftAction - UI element that is always visible to the left of the collapsed title
 * @param rightActions - UI elements that are always visible to the right of the collapsed title
 * @param textButton - button to the right of the expanded title. It's only visible in the expanded state
 * @param isDialog - if true, the collapsed header gets rounded corners on top
 * @param alternativeBackground - the background changes from contentBackground to baseBackground
 * @param showDragHandle - if true, a drag handle is shown above the collapsed title row
 * @param centerCollapsedTitle - if true, the collapsed title is horizontally centered between the side actions
 * @param showDivider - if true, a divider is shown below the collapsed title row
 * @param requestExpandedContentHeightSet - when this lambda returns true, the expanded content height will be set
 * @param content - the content that is displayed below the collapsed and expanded sections
 */
@Composable
fun CollapsibleHeaderLayout(
        title: String,
        overline: String? = null,
        leftAction: @Composable (() -> Unit)? = null,
        rightActions: @Composable (RowScope.() -> Unit)? = null,
        textButton: @Composable (() -> Unit)? = null,
        isDialog: Boolean = false,
        alternativeBackground: Boolean = false,
        showDragHandle: Boolean = false,
        centerCollapsedTitle: Boolean = false,
        showDivider: Boolean = true,
        requestExpandedContentHeightSet: () -> Boolean = { true },
        content: @Composable BoxScope.() -> Unit
) {
    CollapsibleHeaderLayout(
            expandedContent = {
                Column {
                    overline?.let {
                        Text(
                                it, Text.Type.OVERLINE, Text.Size.MEDIUM,
                                modifier = Modifier
                                        .padding(top = 8.dp)
                                        .padding(horizontal = 32.dp)
                                        .testTag("overLineText")
                        )
                    }
                    Row(modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 32.dp, end = 28.dp)
                            .applyIf(textButton == null) {
                                padding(end = 4.dp)
                            }
                            .padding(top = if (overline != null) 8.dp else 0.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Text(
                                text = title,
                                type = Text.Type.TITLE,
                                textSize = Text.Size.SMALL,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("pageTitle")
                        )
                        textButton?.invoke()
                    }
                    Spacer(Modifier.height(16.dp))
                }
            },
            collapsedContent = {
                Text(
                        text = title,
                        type = Text.Type.SUB_TITLE,
                        textSize = Text.Size.MEDIUM,
                        modifier = Modifier.padding(vertical = 24.dp),
                        textAlign = if (centerCollapsedTitle) TextAlign.Center else TextAlign.Start,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                )
            },
            leftAction = leftAction,
            rightActions = rightActions,
            isDialog = isDialog,
            showDragHandle = showDragHandle,
            centerCollapsedTitle = centerCollapsedTitle,
            showDivider = showDivider,
            collapsedBackgroundModifier = Modifier.background(
                    if (alternativeBackground) BonvoyTheme.colors.baseBackground else BonvoyTheme.colors.contentBackground
            ),
            requestExpandedContentHeightSet = requestExpandedContentHeightSet,
            content = content
    )
}

/**
 * Layout that contains a collapsible header. As the content scrolls up, the expanded content scroll away and the collapsed content becomes visible.
 *
 * Note: The textButton is moved 4.dp to the right (to match Figma comps) compared to when passing in a custom expanded header
 *
 * @param expandedContent - content that is displayed in expanded state
 * @param collapsedContent - content that is displayed in collapsed state (after scrolling up)
 * @param leftAction - UI element that is always visible to the left of the collapsed title
 * @param rightActions - UI elements that are always visible to the right of the collapsed title
 * @param collapsedBackgroundModifier - [Modifier] that is applied to the collapsed background
 * @param showDragHandle - if true, a drag handle is shown above the collapsed title row
 * @param centerCollapsedTitle - if true, the collapsed title is horizontally centered between the side actions
 * @param showDivider - if true, a divider is shown below the collapsed title row
 * @param requestExpandedContentHeightSet - when this lambda returns true, the expanded content height will be set
 * @param content - the content that is displayed below the collapsed and expanded sections
 */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalComposeUiApi::class)
@Composable
fun CollapsibleHeaderLayout(
        expandedContent: @Composable () -> Unit,
        collapsedContent: @Composable () -> Unit,
        @SuppressLint("ModifierParameter") collapsedBackgroundModifier: Modifier = Modifier,
        leftAction: @Composable (() -> Unit)? = null,
        rightActions: @Composable (RowScope.() -> Unit)? = null,
        isDialog: Boolean = false,
        showDragHandle: Boolean = false,
        centerCollapsedTitle: Boolean = false,
        showDivider: Boolean = true,
        requestExpandedContentHeightSet: () -> Boolean = { true },
        content: @Composable BoxScope.() -> Unit
) {
    val scrollBehavior =
            TopAppBarDefaults.exitUntilCollapsedScrollBehavior(rememberTopAppBarState())

    Scaffold(
            modifier = Modifier
                    .applyIf(isDialog) {
                        clip(
                                RoundedCornerShape(
                                        generalDimens.space_demi_xlarge,
                                        generalDimens.space_demi_xlarge,
                                        0.dp,
                                        0.dp
                                )
                        )
                    }
                    .nestedScroll(scrollBehavior.nestedScrollConnection)
                    .semantics { testTagsAsResourceId = true },
            topBar = {
                TwoRowsTopAppBar(
                        expandedContent = expandedContent,
                        collapsedContent = collapsedContent,
                        leftAction = leftAction,
                        rightActions = rightActions,
                        scrollBehavior = scrollBehavior,
                        showDragHandle = showDragHandle,
                        centerCollapsedTitle = centerCollapsedTitle,
                        showDivider = showDivider,
                        requestExpandedContentHeightSet = requestExpandedContentHeightSet,
                        collapsedBackgroundModifier = collapsedBackgroundModifier
                )
            }
    ) { innerPadding ->
        Box(
                Modifier
                        .padding(top = innerPadding.calculateTopPadding())
                        .background(BonvoyTheme.colors.contentBackground)
                ) {
            content(this)
        }
    }
}

@Suppress("LongComposableMethod", "CyclomaticComplexMethod")
@OptIn(ExperimentalMaterial3Api::class, ExperimentalComposeUiApi::class)
@Composable
internal fun TwoRowsTopAppBar(
        expandedContent: @Composable () -> Unit,
        collapsedContent: @Composable () -> Unit,
        modifier: Modifier = Modifier,
        leftAction: @Composable (() -> Unit)? = null,
        rightActions: @Composable (RowScope.() -> Unit)? = null,
        collapsedBackgroundModifier: Modifier = Modifier,
        windowInsets: WindowInsets = TopAppBarDefaults.windowInsets,
        containerColor: Color = BonvoyTheme.colors.contentBackground,
        showDragHandle: Boolean = false,
        centerCollapsedTitle: Boolean = false,
        showDivider: Boolean = true,
        requestExpandedContentHeightSet: () -> Boolean = { true },
        scrollBehavior: TopAppBarScrollBehavior?
) {
    var expandedHeightPx: Float by remember { mutableStateOf(0f) }
    var expandedContentHeightSet by remember { mutableStateOf(false) }

    // Sets the app bar's height offset limit to hide just the bottom title area and keep top title
    // visible when collapsed.
    SideEffect {
        if (scrollBehavior?.state?.heightOffsetLimit != -expandedHeightPx) {
            scrollBehavior?.state?.heightOffsetLimit = -expandedHeightPx
        }
    }

    val colorTransitionFraction = scrollBehavior?.state?.collapsedFraction ?: 0f
    val topTitleAlpha = TopTitleAlphaEasing.transform(colorTransitionFraction)
    val density = LocalDensity.current

    // Set up support for resizing the top app bar when vertically dragging the bar itself.
    val appBarDragModifier = if (scrollBehavior != null && !scrollBehavior.isPinned) {
        Modifier.draggable(
                orientation = Orientation.Vertical,
                state = rememberDraggableState { delta ->
                    scrollBehavior.state.heightOffset += delta
                },
                onDragStopped = { velocity ->
                    settleAppBar(
                            scrollBehavior.state,
                            velocity,
                            scrollBehavior.flingAnimationSpec,
                            scrollBehavior.snapAnimationSpec
                    )
                }
        )
    } else {
        Modifier
    }
    Surface(
            modifier = modifier
                    .fillMaxWidth()
                    .then(appBarDragModifier), color = containerColor
    ) {
        Column(Modifier.fillMaxWidth()) {
            Column(
                    Modifier
                        .windowInsetsPadding(windowInsets)
                        .height(IntrinsicSize.Min)
                        .clipToBounds()
                        .then(collapsedBackgroundModifier),
                    horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                if (showDragHandle) {
                    Box(
                        Modifier
                            .padding(
                                top = generalDimens.space_medium
                            )
                            .size(DRAG_HANDLE_WIDTH.dp, DRAG_HANDLE_HEIGHT.dp)
                            .background(
                                color = BonvoyTheme.colors.iconAlt,
                                shape = RoundedCornerShape(DRAG_HANDLE_CORNER_RADIUS.dp)
                            )
                            .clearAndSetSemantics {}
                    )
                }
                if (centerCollapsedTitle) {
                    Box(
                        Modifier
                            .fillMaxWidth()
                            .weight(1f)
                            .padding(horizontal = generalDimens.space_xlarge)
                    ) {
                        if (leftAction != null) {
                            Box(Modifier.align(Alignment.CenterStart)) {
                                leftAction()
                            }
                        }

                        Box(
                            Modifier
                                .graphicsLayer {
                                    alpha = topTitleAlpha
                                }
                                .align(Alignment.Center)
                        ) {
                            collapsedContent()
                        }

                        if (rightActions != null) {
                            Row(
                                modifier = Modifier.align(Alignment.CenterEnd),
                                horizontalArrangement = Arrangement.spacedBy(generalDimens.space_large)
                            ) {
                                rightActions(this)
                            }
                        }
                    }
                } else {
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .weight(1f)
                            .padding(horizontal = generalDimens.space_xlarge),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (leftAction != null) {
                            Box {
                                leftAction()
                            }
                        }

                        Box(
                            Modifier
                                .graphicsLayer {
                                    alpha = topTitleAlpha
                                }
                                .weight(1f)
                                .applyIf(leftAction != null) {
                                    padding(start = generalDimens.space_medium)
                                }
                        ) {
                            collapsedContent()
                        }

                        if (rightActions != null) {
                            Row(
                                modifier = Modifier.padding(start = generalDimens.space_medium),
                                horizontalArrangement = Arrangement.spacedBy(generalDimens.space_large),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                rightActions(this)
                            }
                        }
                    }
                }
                if (showDivider) {
                    Box(
                            Modifier
                                    .fillMaxWidth()
                                    .height(1.dp)
                                    .graphicsLayer { alpha = topTitleAlpha }
                                    .background(BonvoyTheme.colors.divider)
                    )
                }
            }
            ConstraintLayout(
                    Modifier
                            .fillMaxWidth()
                            // only apply the horizontal sides of the window insets padding, since the top
                            // padding will always be applied by the layout above
                            .windowInsetsPadding(windowInsets.only(WindowInsetsSides.Horizontal))
                            .applyIf(expandedContentHeightSet, elseBlock = {
                                height(IntrinsicSize.Min)
                            }) {
                                height(with(density) {
                                    (expandedHeightPx + (scrollBehavior?.state?.heightOffset
                                            ?: 0f)).toDp()
                                })
                            }
                            .graphicsLayer { alpha = if (topTitleAlpha == 1f) 0f else 1f }
                            .clipToBounds()
            ) {
                val content = createRef()
                Box(
                        Modifier
                                .constrainAs(content) {
                                    bottom.linkTo(parent.bottom, 0.dp)
                                    width = Dimension.matchParent
                                    height = if (expandedContentHeightSet) {
                                        Dimension.value(with(density) { expandedHeightPx.toDp() })
                                    } else {
                                        Dimension.wrapContent
                                    }
                                }
                                .onSizeChanged {
                                    if (!expandedContentHeightSet) {
                                        expandedHeightPx = it.height.toFloat()
                                        if (requestExpandedContentHeightSet()) {
                                            expandedContentHeightSet = true
                                        }
                                    }
                                }) {
                    expandedContent()
                }
            }
        }
    }
}

/**
 * Copied from androidx.compose.material3.AppBar.kt
 *
 * Settles the app bar by flinging, in case the given velocity is greater than zero, and snapping
 * after the fling settles.
 */
@OptIn(ExperimentalMaterial3Api::class)
internal suspend fun settleAppBar(
        state: TopAppBarState,
        velocity: Float,
        flingAnimationSpec: DecayAnimationSpec<Float>?,
        snapAnimationSpec: AnimationSpec<Float>?
): Velocity {
    // Check if the app bar is completely collapsed/expanded. If so, no need to settle the app bar,
    // and just return Zero Velocity.
    // Note that we don't check for 0f due to float precision with the collapsedFraction
    // calculation.
    if (state.collapsedFraction < 0.01f || state.collapsedFraction == 1f) {
        return Velocity.Zero
    }
    var remainingVelocity = velocity
    // In case there is an initial velocity that was left after a previous user fling, animate to
    // continue the motion to expand or collapse the app bar.
    if (flingAnimationSpec != null && abs(velocity) > 1f) {
        var lastValue = 0f
        AnimationState(
                initialValue = 0f,
                initialVelocity = velocity,
        )
                .animateDecay(flingAnimationSpec) {
                    val delta = value - lastValue
                    val initialHeightOffset = state.heightOffset
                    state.heightOffset = initialHeightOffset + delta
                    val consumed = abs(initialHeightOffset - state.heightOffset)
                    lastValue = value
                    remainingVelocity = this.velocity
                    // avoid rounding errors and stop if anything is unconsumed
                    if (abs(delta - consumed) > 0.5f) this.cancelAnimation()
                }
    }
    // Snap if animation specs were provided.
    if (snapAnimationSpec != null) {
        if (state.heightOffset < 0 &&
            state.heightOffset > state.heightOffsetLimit
        ) {
            AnimationState(initialValue = state.heightOffset).animateTo(
                    if (state.collapsedFraction < 0.5f) {
                        0f
                    } else {
                        state.heightOffsetLimit
                    },
                    animationSpec = snapAnimationSpec
            ) { state.heightOffset = value }
        }
    }

    return Velocity(0f, remainingVelocity)
}

// Copied from androidx.compose.material3.AppBar.kt
//
// An easing function used to compute the alpha value that is applied to the top title part of a
// Medium or Large app bar.
internal val TopTitleAlphaEasing = CubicBezierEasing(.8f, 0f, .8f, .15f)

@Preview
@Composable
internal fun CollapsibleHeaderPreviewLight() {
    BonvoyTheme {
        Column(
                modifier = Modifier
                        .fillMaxWidth()
                        .background(color = colors.contentBackground)
        ) {
            CollapsibleHeaderPreview()
        }
    }
}

@Preview(uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
internal fun CollapsibleHeaderPreviewDark() {
    CollapsibleHeaderPreviewLight()
}

@Composable
internal fun CollapsibleHeaderPreview() {
    Column(Modifier.verticalScroll(rememberScrollState())) {
        Box(Modifier.height(300.dp)) {
            CollapsibleHeaderLayout(
                    "Title (with Up Button)",
                    onLeftIconClicked = {
                        Log.d("CollapsibleHeader", "Up Clicked")
                    },
                    overline = "Overline",
                    rightActions = {
                        Icon(Icons.Outlined.AddCircle, null, tint = BonvoyTheme.colors.iconAction)
                        Icon(
                                Icons.Default.FavoriteBorder, null,
                                tint = BonvoyTheme.colors.iconAction
                        )
                    },
                    textButton = {
                        TextButton(label = "Button") {
                            Log.d("CollapsibleHeader", "Text Button clicked")
                        }
                    },
                    showDragHandle = true
            ) {
                Content()
            }
        }

        Box(Modifier.height(300.dp)) {
            CollapsibleHeaderLayout(
                    "Title (with Up Button and isDialog)",
                    onLeftIconClicked = {
                        Log.d("CollapsibleHeader", "Up Clicked")
                    },
                    overline = "Overline",
                    isDialog = true,
                    rightActions = {
                        Icon(Icons.Outlined.AddCircle, null, tint = BonvoyTheme.colors.iconAction)
                        Icon(
                                Icons.Default.FavoriteBorder, null,
                                tint = BonvoyTheme.colors.iconAction
                        )
                    },
                    textButton = {
                        TextButton(label = "Button") {
                            Log.d("CollapsibleHeader", "Text Button clicked")
                        }
                    }
            ) {
                Content()
            }
        }

        Box(Modifier.height(300.dp)) {
            CollapsibleHeaderLayout(
                    "Title (with Up Button and alternative background)",
                    onLeftIconClicked = {
                        Log.d("CollapsibleHeader", "Up Clicked")
                    },
                    overline = "Overline",
                    alternativeBackground = true,
                    rightActions = {
                        Icon(Icons.Outlined.AddCircle, null, tint = BonvoyTheme.colors.iconAction)
                        Icon(
                                Icons.Default.FavoriteBorder, null,
                                tint = BonvoyTheme.colors.iconAction
                        )
                    },
                    textButton = {
                        TextButton(label = "Button") {
                            Log.d("CollapsibleHeader", "Text Button clicked")
                        }
                    }
            ) {
                Content()
            }
        }

        Box(Modifier.height(300.dp)) {
            CollapsibleHeaderLayout(
                    "Title",
                    "Overline",
                    leftAction = {
                        Icon(
                                Icons.AutoMirrored.Default.ArrowBack, null,
                                tint = BonvoyTheme.colors.iconAction
                        )
                    },
                    rightActions = {
                        Icon(Icons.Outlined.AddCircle, null, tint = BonvoyTheme.colors.iconAction)
                        Icon(
                                Icons.Default.FavoriteBorder, null,
                                tint = BonvoyTheme.colors.iconAction
                        )
                    },
                    textButton = {
                        TextButton(label = "Button") {
                            Log.d("CollapsibleHeader", "Text Button clicked")
                        }
                    }
            ) {
                Content()
            }
        }

        Box(Modifier.height(300.dp)) {
            CollapsibleHeaderLayout(
                    collapsedContent = {
                        PrimaryButton(label = "Custom Layout (Collapsed)") {}
                    },
                    expandedContent = {
                        SecondaryButton(label = "Custom Layout (Expanded)") {}
                    },
                    leftAction = {
                        Icon(
                                Icons.AutoMirrored.Default.ArrowBack, null,
                                tint = BonvoyTheme.colors.iconAction
                        )
                    },
                    rightActions = {
                        Icon(Icons.Outlined.AddCircle, null, tint = BonvoyTheme.colors.iconAction)
                        Icon(
                                Icons.Default.FavoriteBorder, null,
                                tint = BonvoyTheme.colors.iconAction
                        )
                    },
            ) {
                Content()
            }
        }
    }
}

@Composable
private fun Content() {
    LazyColumn(
            modifier = Modifier
                    .fillMaxWidth()
                    .background(BonvoyTheme.colors.contentBackground)
    ) {
        items(20) { item ->
            Text(
                    modifier = Modifier.padding(8.dp), text = "Item $item",
                    type = Text.Type.SUB_TITLE, textSize = Text.Size.SMALL
            )
        }
    }
}
