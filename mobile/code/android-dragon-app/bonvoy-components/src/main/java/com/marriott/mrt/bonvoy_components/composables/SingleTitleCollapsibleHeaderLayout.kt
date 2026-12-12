package com.marriott.mrt.bonvoy_components.composables

import android.content.res.Configuration
import android.util.Log
import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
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
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.outlined.AddCircle
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.TopAppBarScrollBehavior
import androidx.compose.material3.rememberTopAppBarState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.constraintlayout.compose.ConstraintLayout
import androidx.constraintlayout.compose.Dimension
import com.marriott.mrt.bonvoy_components.R
import com.marriott.mrt.bonvoy_components.extension.applyIf
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme

@OptIn(ExperimentalComposeUiApi::class)
@Composable
fun SingleTitleCollapsibleHeaderLayout(
        title: String,
        onLeftIconClicked: () -> Unit,
        modifier: Modifier = Modifier,
        @DrawableRes leftIcon: Int = R.drawable.ic_arrow_back,
        @StringRes leftDescription: Int = R.string.BACK_ADA,
        rightActions: @Composable (RowScope.() -> Unit)? = null,
        backgroundBrush: Brush? = null,
        headerContent: @Composable (() -> Unit)? = null,
        content: @Composable BoxScope.() -> Unit
) {
    SingleTitleCollapsibleHeaderLayout(
            title,
            modifier.semantics { testTagsAsResourceId = true },
            {
                Icon(
                        painterResource(leftIcon),
                        stringResource(leftDescription),
                        tint = BonvoyTheme.colors.iconActionInverse,
                        modifier = Modifier.clickable {
                            onLeftIconClicked()
                        }.testTag("backButton")
                )
            },
            rightActions,
            backgroundBrush,
            headerContent,
            content
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SingleTitleCollapsibleHeaderLayout(
        title: String,
        modifier: Modifier = Modifier,
        leftAction: @Composable (() -> Unit)? = null,
        rightActions: @Composable (RowScope.() -> Unit)? = null,
        backgroundBrush: Brush? = null,
        headerContent: @Composable (() -> Unit)? = null,
        content: @Composable BoxScope.() -> Unit
) {
    val scrollBehavior = TopAppBarDefaults.enterAlwaysScrollBehavior(rememberTopAppBarState())

    Scaffold(
            modifier = modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
            topBar = {
                SingleRowTopAppBar(
                        title = title,
                        content = headerContent,
                        leftAction = leftAction,
                        rightActions = rightActions,
                        scrollBehavior = scrollBehavior,
                        backgroundBrush = backgroundBrush
                )
            }
    ) { innerPadding ->
        Box(
                Modifier.padding(top = innerPadding.calculateTopPadding())
        ) {
            Box(Modifier.fillMaxSize()) {
                content(this)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun SingleRowTopAppBar(
        title: String,
        content: @Composable (() -> Unit)? = null,
        leftAction: @Composable (() -> Unit)? = null,
        rightActions: @Composable (RowScope.() -> Unit)? = null,
        windowInsets: WindowInsets = TopAppBarDefaults.windowInsets,
        scrollBehavior: TopAppBarScrollBehavior?,
        backgroundBrush: Brush? = null
) {
    val density = LocalDensity.current
    val expandedContentHeight = 56.dp
    val expandedTitleHeight = 80.dp
    var expandedContentHeightPx: Float by remember {
        mutableFloatStateOf(
                with(density) { expandedContentHeight.toPx() })
    }
    var expandedTitleHeightPx: Float by remember {
        mutableFloatStateOf(
                with(density) { expandedTitleHeight.toPx() })
    }
    val totalExpandedHeightPx = remember(expandedContentHeightPx, expandedTitleHeightPx) {
        expandedContentHeightPx + expandedTitleHeightPx
    }
    var expandedContentHeightSet by remember { mutableStateOf(false) }
    var expandedTitleHeightSet by remember { mutableStateOf(false) }
    val paddingDemiXLargePx = with(density) { BonvoyTheme.generalDimens.space_demi_xlarge.toPx() }

    // Sets the app bar's height offset limit to hide just the bottom title area and keep top title
    // visible when collapsed.
    SideEffect {
        if (scrollBehavior?.state?.heightOffsetLimit != -totalExpandedHeightPx) {
            scrollBehavior?.state?.heightOffsetLimit = -totalExpandedHeightPx
        }
    }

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
            modifier = Modifier
                    .fillMaxWidth()
                    .then(appBarDragModifier)
    ) {
        CompositionLocalProvider(LocalContentColor provides BonvoyTheme.colors.iconActionInverse) {
            Column(
                    Modifier
                            .fillMaxWidth()
                            .background(
                                    backgroundBrush ?: Brush.linearGradient(
                                            listOf(BonvoyTheme.colors.contentBackground)
                                    )
                            )
            ) {
                Row(
                        Modifier
                                .fillMaxWidth()
                                .padding(
                                        top = 44.dp,
                                        bottom = BonvoyTheme.generalDimens.space_demi_xlarge
                                )
                                .padding(horizontal = 32.dp),
                        verticalAlignment = Alignment.CenterVertically
                ) {
                    leftAction?.invoke()
                    Box(
                            Modifier
                                    .applyIf(leftAction != null) {
                                        padding(start = 16.dp)
                                    }
                                    .applyIf(rightActions != null) {
                                        padding(end = 8.dp)
                                    }
                                    .weight(1f), contentAlignment = Alignment.CenterStart
                    ) {
                        Text(
                                title, Text.Type.TITLE, Text.Size.SMALL, Modifier.graphicsLayer {
                                    val collapseProgress = -((scrollBehavior?.state?.heightOffset
                                            ?: 0f) / totalExpandedHeightPx)
                                    val clampedProgress = collapseProgress.coerceIn(0f, 1f)

                                    val smallTitleSize = 16f
                                    val bigTitleSize = 30f
                                    val scale = 1f - (1f - smallTitleSize / bigTitleSize) * clampedProgress
                                    scaleX = scale
                                    scaleY = scale

                                    val padding = if (content != null) paddingDemiXLargePx else 0f
                                    val translationFactor = 1 + ((scrollBehavior?.state?.heightOffset
                                            ?: 0f) / totalExpandedHeightPx)
                                    translationY = (padding + expandedTitleHeightPx) * translationFactor
                                    translationX = with(density) {
                                        (if (leftAction != null) 40.dp else 0.dp).toPx() * -translationFactor
                                    }
                                },
                                colorType = if (backgroundBrush != null) Text.ColorType.INVERSE else Text.ColorType.DEFAULT
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                        rightActions?.invoke(this)
                    }
                }
                ConstraintLayout(
                        Modifier
                                .fillMaxWidth()
                                // only apply the horizontal sides of the window insets padding, since the top
                                // padding will always be applied by the layout above
                                .windowInsetsPadding(
                                        windowInsets.only(WindowInsetsSides.Horizontal)
                                )
                                .applyIf(expandedContentHeightSet, elseBlock = {
                                    height(IntrinsicSize.Min)
                                }) {
                                    height(with(density) {
                                        ((totalExpandedHeightPx + (scrollBehavior?.state?.heightOffset
                                                ?: 0f))).toDp()
                                    })
                                }
                                .clipToBounds()
                ) {
                    val (titleRowRef, contentRef) = createRefs()
                    Row(Modifier.constrainAs(titleRowRef) {
                        top.linkTo(parent.top)
                        width = Dimension.matchParent
                        height = Dimension.wrapContent
                    }) {
                        Column(
                                Modifier
                                        .fillMaxWidth()
                                        .padding(
                                                horizontal = BonvoyTheme.generalDimens.space_xlarge
                                        )
                        ) {
                            Text(title, Text.Type.TITLE, Text.Size.SMALL, Modifier
                                    .onSizeChanged {
                                        if (!expandedTitleHeightSet) {
                                            val padding =
                                                    if (content == null) paddingDemiXLargePx else 0f
                                            expandedTitleHeightPx = it.height.toFloat() + padding
                                            expandedTitleHeightSet = true
                                        }
                                    }
                                    .graphicsLayer { alpha = 0f })
                        }
                    }
                    Column(
                            Modifier
                                    .constrainAs(contentRef) {
                                        top.linkTo(titleRowRef.bottom)
                                        width = Dimension.matchParent
                                        height = Dimension.wrapContent
                                    }
                                    .onSizeChanged {
                                        if (!expandedContentHeightSet) {
                                            expandedContentHeightPx = it.height.toFloat()
                                            expandedContentHeightSet = true
                                        }
                                    }) {
                        content?.invoke()
                    }
                }
            }
        }
    }
}

@Preview
@Composable
internal fun SingleTitleCollapsibleHeaderPreviewLight() {
    BonvoyTheme {
        SingleTitleCollapsibleHeaderPreview()
    }
}

@Preview(uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
internal fun SingleTitleCollapsibleHeaderPreviewDark() {
    SingleTitleCollapsibleHeaderPreviewLight()
}

@Composable
internal fun SingleTitleCollapsibleHeaderPreview() {
    SingleTitleCollapsibleHeaderLayout(
            "Title",
            onLeftIconClicked = {
                Log.d("CollapsibleHeader", "Up Clicked")
            },
            rightActions = {
                Icon(Icons.Outlined.AddCircle, null, tint = BonvoyTheme.colors.iconAction)
                Icon(
                        Icons.Default.FavoriteBorder, null,
                        tint = BonvoyTheme.colors.iconAction
                )
            }
    ) {
        Content()
    }
}

@Composable
private fun Content() {
    LazyColumn(
            modifier = Modifier.fillMaxWidth()
    ) {
        items(40) { item ->
            Text(
                    modifier = Modifier.padding(8.dp), text = "Item $item",
                    type = Text.Type.SUB_TITLE, textSize = Text.Size.SMALL
            )
        }
    }
}
