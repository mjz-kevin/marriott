package com.marriott.mrt.bonvoy_components.composables

import android.content.res.Configuration
import android.util.Log
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.constraintlayout.compose.ConstraintLayout
import androidx.constraintlayout.compose.Dimension
import com.marriott.mrt.bonvoy_components.R
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme

/**
 * A layout for list links with the following optional elements:
 * - start image
 * - overline (displayed above the header)
 * - header 1 and 2
 * - badge in between header 1 and marker
 * - marker (a red dot) in between badge and header 2
 * - body (displayed below header)
 * - a divider at the bottom of the layout
 * - end image
 *
 * Header 1 and 2 are separated by badge and marker and at least a padding of 4 dp.
 * If onClick is passed in, a right arrow image is displayed at the horizontal end of the layout. If end image is passed in, that image is displayed instead of the arrow.
 *
 * @param type - specifies the size of header 1 and 2 text
 * @param modifier - optional [Modifier]
 * @param overline - text that will be displayed above the header
 * @param body - text that will be displayed below the header
 * @param header1 - first part of the header
 * @param header2 - second part of the header
 * @param badgeCounter - this number will be displayed as a badge number in between [header1] and the marker
 * @param showMarker - if true, a red dot will be displayed in between the badge and [header2]
 * @param innerPadding - extra padding that can be added on inside the layout. The ripple effect of the layout (if [onClick] is not null) will include this padding)
 * @param autosizeText - if true, [header1], [header2], [overline], and [body] will use automatically sized text.
 * @param header1MaxLines - maximum number of lines for header 1
 * @param bodyStyle - [TextStyle] for [body]
 * @param startImage - a [Composable] that will be displayed at the horizontal beginning of the layout
 * @param endImage - a [Composable] that will be displayed at the horizontal beginning end the layout
 * @param horizontalDivider - if true, 16 dp of padding and a 1 dp divider will be added at the bottom of the layout
 * @param onClick - if not null, a ripple effect is added to the layout and the passed in handler is triggered when the layout is being clicked
 */
@Composable
fun ListLink(
        modifier: Modifier = Modifier,
        type: ListLink.Type = ListLink.Type.LARGE,
        overline: String? = null,
        body: String? = null,
        header1: String? = null,
        header2: String? = null,
        badgeCounter: Int? = null,
        showMarker: Boolean = false,
        innerPadding: PaddingValues = PaddingValues(top = BonvoyTheme.generalDimens.space_large),
        autosizeText: Boolean = true,
        header1MaxLines: Int = 1,
        bodyStyle: TextStyle = BonvoyTheme.textStyles.textBodySmall,
        startImage: @Composable (() -> Unit)? = null,
        endImage: @Composable (() -> Unit)? = null,
        horizontalDivider: Boolean = false,
        showBodySkeletonLoader: Boolean = false,
        onClick: (() -> Unit)? = null
) {
    val headerSize = when (type) {
        ListLink.Type.SMALL -> Text.Size.SMALL
        ListLink.Type.MEDIUM -> Text.Size.MEDIUM
        ListLink.Type.LARGE -> Text.Size.LARGE
    }

    CompositionLocalProvider(LocalContentColor provides BonvoyTheme.colors.iconDefault) {
        ConstraintLayout(
                modifier
                        .fillMaxWidth()
                        .clickable(
                                remember { MutableInteractionSource() },
                                enabled = onClick != null,
                                indication = ripple()
                        ) { onClick?.invoke() }
                        .padding(innerPadding)
        ) {
            val (overlineRef, centerRef, startImageRef, dividerRef) = createRefs()
            startImage?.let {
                Row(Modifier.constrainAs(startImageRef) {
                    start.linkTo(parent.start)
                    top.linkTo(centerRef.top)
                    bottom.linkTo(centerRef.bottom)
                    width = Dimension.wrapContent
                }) {
                    it()
                    Box(Modifier.width(16.dp))
                }
            }
            overline?.let {
                Text(
                        it.uppercase(),
                        type = Text.Type.OVERLINE,
                        textSize = Text.Size.MEDIUM,
                        autoSizeTextConstraint = if (autosizeText) AutoSizeTextConstraint.Width() else null,
                        modifier = Modifier.constrainAs(overlineRef) {
                            start.linkTo(startImageRef.end)
                        }
                )
            }
            Row(
                    modifier = Modifier.constrainAs(centerRef) {
                        top.linkTo(overlineRef.bottom, 18.dp, 0.dp)
                        start.linkTo(startImageRef.end)
                        end.linkTo(parent.end)
                        width = Dimension.fillToConstraints
                    },
                    verticalAlignment = Alignment.CenterVertically
            ) {
                Column(
                        Modifier.weight(1f),
                        horizontalAlignment = Alignment.Start
                ) {
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        header1?.let {
                            Text(
                                    text = it,
                                    type = Text.Type.SUB_TITLE,
                                    textSize = headerSize,
                                    autoSizeTextConstraint = if (autosizeText) AutoSizeTextConstraint.Width() else null,
                                    maxLines = header1MaxLines,
                                    modifier = Modifier.testTag("rowTitle")
                            )
                        }
                        badgeCounter?.let {
                            Box(
                                    Modifier
                                            .padding(start = 8.dp)
                                            .height(24.dp)
                                            .defaultMinSize(minWidth = 24.dp)
                                            .padding(1.dp)
                                            .background(
                                                    BonvoyTheme.colors.actionBackground,
                                                    RoundedCornerShape(50)
                                            )
                                            .padding(2.dp)
                            ) {
                                androidx.compose.material3.Text(
                                        text = it.toString(),
                                        style = BonvoyTheme.textStyles.textButtonXSmallInverse,
                                        modifier = Modifier.align(Alignment.Center)
                                )
                            }
                        }
                        if (showMarker) {
                            Box(
                                    Modifier
                                            .padding(start = 8.dp, end = 4.dp)
                                            .size(10.dp)
                                            .background(
                                                    BonvoyTheme.colors.messageBackgroundError,
                                                    RoundedCornerShape(50)
                                            )
                            )
                        }
                        header2?.let {
                            Text(
                                    text = it,
                                    type = Text.Type.SUB_TITLE,
                                    textSize = headerSize,
                                    autoSizeTextConstraint = if (autosizeText) AutoSizeTextConstraint.Width() else null,
                                    maxLines = header1MaxLines
                            )
                        }
                    }
                    body?.let {
                        if (autosizeText) {
                            AutoSizeText(
                                    text = it,
                                    style = bodyStyle,
                                    modifier = Modifier.padding(
                                            top = if (type == ListLink.Type.SMALL) 4.dp else 6.dp
                                    ).testTag("autoSizeText")
                            )
                        } else {
                            androidx.compose.material3.Text(
                                    text = it,
                                    style = bodyStyle,
                                    modifier = Modifier.padding(
                                            top = if (type == ListLink.Type.SMALL) 4.dp else 6.dp
                                    ).testTag("rowDescription")
                            )
                        }
                    } ?: run {
                        if (showBodySkeletonLoader) {
                            SkeletonLoaderText(
                                    size = SkeletonSize.LARGE, length = SkeletonLength.HALF,
                                    modifier = Modifier.padding(
                                            top = if (type == ListLink.Type.SMALL) 4.dp else 6.dp
                                    )
                            )
                        }
                    }
                }
                if (onClick != null && endImage == null) {
                    Image(
                            painterResource(R.drawable.ic_arrow_right), null,
                            modifier = Modifier.padding(start = 8.dp).testTag("rowRightArrow"),
                            colorFilter = ColorFilter.tint(BonvoyTheme.colors.iconDefault)
                    )
                }
                endImage?.invoke()
            }
            if (horizontalDivider) {
                Box(
                        Modifier
                                .constrainAs(dividerRef) {
                                    top.linkTo(centerRef.bottom, 16.dp)
                                    start.linkTo(parent.start)
                                    end.linkTo(parent.end)
                                    width = Dimension.fillToConstraints
                                }
                                .height(1.dp)
                                .background(BonvoyTheme.colors.divider))
            }
        }
    }
}

interface ListLink {
    enum class Type {
        SMALL,
        MEDIUM,
        LARGE
    }
}

@Preview
@Composable
internal fun ListLinkPreviewLight() {
    BonvoyTheme {
        Column(
                modifier = Modifier
                        .fillMaxWidth()
                        .background(color = colors.contentBackground)
                        .verticalScroll(rememberScrollState())
        ) {
            ListLinkPreview()
        }
    }
}

@Preview(uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
internal fun ListLinkPreviewDark() {
    ListLinkPreviewLight()
}

@Composable
internal fun ListLinkPreview() {
    val image = @androidx.compose.runtime.Composable {
        Image(painterResource(R.drawable.ic_alert), null, colorFilter = ColorFilter.tint(BonvoyTheme.colors.iconDefault))
    }

    Column(
            verticalArrangement = Arrangement.spacedBy(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 20.dp)
    ) {
        ListLink(
                header1 = "Long Beach ,",
                header2 = "USA"
        )
        ListLink(
                header1 = "Current Location",
                startImage = image
        )
        ListLink(
                header1 = "Call Restaurant (Type 3)",
                type = ListLink.Type.SMALL,
                endImage = image
        )
        ListLink(
                header1 = "Free Breakfast (Type 4)",
                onClick = {
                    Log.d("ListLink", "ListLink clicked")
                },
                horizontalDivider = true
        )
        ListLink(
                header1 = "Premium King, 1 King (Type 5)",
                overline = "Room Type",
                onClick = {
                    Log.d("ListLink", "ListLink clicked")
                },
                horizontalDivider = true
        )
        ListLink(
                header1 = "Member support (Type 6)",
                body = "USA & Canada (800) 675-756",
                onClick = {
                    Log.d("ListLink", "ListLink clicked")
                },
                endImage = image,
                horizontalDivider = true
        )
        ListLink(
                header1 = "Suite Nights (Type 7)",
                overline = "Awards",
                badgeCounter = 3,
                onClick = {
                    Log.d("ListLink", "ListLink clicked")
                },
                horizontalDivider = true
        )
        ListLink(
                header1 = "Titanium Elite (Type 8)",
                body = "Stay 75 nights/year.",
                bodyStyle = BonvoyTheme.textStyles.textBodySmall.copy(
                        color = BonvoyTheme.colors.alternateText
                ),
                horizontalDivider = true,
                onClick = {
                    Log.d("ListLink", "ListLink clicked")
                }
        )
        ListLink(
                header1 = "Fitness (Type 8A)",
                startImage = image,
                horizontalDivider = true,
                onClick = {
                    Log.d("ListLink", "ListLink clicked")
                }
        )
        ListLink(
                header1 = "+1 (646) 640-3830 (Type 8B)",
                type = ListLink.Type.SMALL,
                startImage = image,
                endImage = {},
                onClick = {
                    Log.d("ListLink", "ListLink clicked")
                }
        )
        ListLink(
                header1 = "Call Restaurant (Type 8B)",
                type = ListLink.Type.SMALL,
                startImage = image,
                onClick = {
                    Log.d("ListLink", "ListLink clicked")
                }
        )
        ListLink(
                header1 = "+Hello World (Type 8C)",
                type = ListLink.Type.MEDIUM,
                startImage = image,
                horizontalDivider = true,
                onClick = {
                    Log.d("ListLink", "ListLink clicked")
                }
        )
        ListLink(
                header1 = "My Requests",
                showMarker = true,
                horizontalDivider = true,
                onClick = {
                    Log.d("ListLink", "ListLink clicked")
                }
        )
        ListLink(
                header1 = "Header One",
                header2 = "Header Two",
                body = "Body",
                overline = "Overline",
                badgeCounter = 3,
                showMarker = true,
                startImage = image,
                onClick = {
                    Log.d("ListLink", "ListLink clicked")
                }
        )
    }
}