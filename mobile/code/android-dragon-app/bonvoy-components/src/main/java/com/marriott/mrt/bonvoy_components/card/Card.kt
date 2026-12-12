package com.marriott.mrt.bonvoy_components.card

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.marriott.mrt.bonvoy_components.theme.LocalBonvoyColors
import com.marriott.mrt.bonvoy_components.theme.LocalBonvoyGeneralDimens
import com.marriott.mrt.bonvoy_components.theme.LocalBonvoyTextStyles

@Composable
fun ACardType1(
        modifier: Modifier = Modifier,
        onClick: (() -> Unit)? = null,
        content: @Composable ColumnScope.() -> Unit
) {
    val colors = LocalBonvoyColors.current
    val dimens = LocalBonvoyGeneralDimens.current

    val shape: Shape = RoundedCornerShape(dimens.border_radius_card_default)

    val onCardClick = onClick ?: {}

    ElevatedCard(
            onClick = onCardClick,
            modifier = modifier.border(
                    BorderStroke(dimens.border_width_thin, colors.cardBorderDefault),
                    shape = shape
            ),
            shape = shape,
            colors = CardDefaults.elevatedCardColors(
                    containerColor = colors.cardBackground
            ),
            elevation = CardDefaults.elevatedCardElevation(
                    defaultElevation = dimens.shadow_02,
            ),
            content = content
    )
}

@Composable
fun ACardType2(
        modifier: Modifier = Modifier,
        content: @Composable ColumnScope.() -> Unit
) {
    val dimens = LocalBonvoyGeneralDimens.current
    val shape = RoundedCornerShape(dimens.border_radius_card_default)
    val colors = LocalBonvoyColors.current

    ElevatedCard(
            modifier = modifier.border(
                    BorderStroke(dimens.border_width_thin, colors.cardBorderDefault),
                    shape = shape
            ),
            shape = shape,
            colors = CardDefaults.elevatedCardColors(
                    containerColor = colors.cardBackground
            ),
            elevation = CardDefaults.elevatedCardElevation(
                    defaultElevation = dimens.shadow_02
            ),
            content = content
    )
}

/**
 * An elevated card with sharp corners (`border_radius_card_sharp`) and moderate elevation (shadow_02).
 * Includes a thin border.
 *
 * @param modifier Modifier to be applied to this card.
 * @param content The content block defining the card's UI.
 * @see <a href="https://www.figma.com/design/6ZjdLDIEbfhpPpWTXi3nLS/Native-App-UI-Kit?node-id=844-1495&p=f&t=Dat4AD2CCynYSCoy-0">Figma Designs - Card Type 3</a>
 */
@Composable
fun ACardType3(
        modifier: Modifier = Modifier,
        content: @Composable ColumnScope.() -> Unit
) {
    val colors = LocalBonvoyColors.current
    val dimens = LocalBonvoyGeneralDimens.current
    val shape = RoundedCornerShape(dimens.border_radius_card_sharp)

    ElevatedCard(
            modifier = modifier.border(
                    BorderStroke(dimens.border_width_thin, colors.cardBorderDefault),
                    shape = shape
            ),
            shape = shape,
            colors = CardDefaults.elevatedCardColors(
                    containerColor = colors.cardBackground
            ),
            elevation = CardDefaults.elevatedCardElevation(
                    defaultElevation = dimens.shadow_02
            ),
            content = content
    )
}

/**
 * An elevated card with default rounded corners
 * This variant does *not* include an explicit border stroke modifier.
 *
 * @param modifier Modifier to be applied to this card.
 * @param content The content block defining the card's UI.
 * @see <a href="https://www.figma.com/design/6ZjdLDIEbfhpPpWTXi3nLS/Native-App-UI-Kit?node-id=844-1495&p=f&t=Dat4AD2CCynYSCoy-0">Figma Designs - Card Type 4</a>
 */
@Composable
fun ACardType4(
        modifier: Modifier = Modifier,
        content: @Composable ColumnScope.() -> Unit
) {
    val dimens = LocalBonvoyGeneralDimens.current
    val shape = RoundedCornerShape(dimens.border_radius_lg)
    val colors = LocalBonvoyColors.current

    ElevatedCard(
            modifier = modifier,
            shape = shape,
            colors = CardDefaults.elevatedCardColors(
                    containerColor = colors.cardBackground
            ),
            elevation = CardDefaults.elevatedCardElevation(
                    defaultElevation = dimens.shadow_02
            ),
            content = content
    )
}

/**
 * A fully rounded (circular/pill-shaped depending on aspect ratio) elevated card.
 * Uses 100% corner rounding, increased elevation (shadow_04), and a thin border.
 *
 * @param modifier Modifier to be applied to this card.
 * @param content The content block defining the card's UI.
 * @see <a href="https://www.figma.com/design/6ZjdLDIEbfhpPpWTXi3nLS/Native-App-UI-Kit?node-id=844-1495&p=f&t=Dat4AD2CCynYSCoy-0">Figma Designs - Card Type 5</a>
 */
@Composable
fun ACardType5(
        modifier: Modifier = Modifier,
        content: @Composable ColumnScope.() -> Unit
) {
    val colors = LocalBonvoyColors.current
    val dimens = LocalBonvoyGeneralDimens.current
    val shape: Shape = RoundedCornerShape(percent = 100)

    ElevatedCard(
            modifier = modifier.border(
                    BorderStroke(dimens.border_width_thin, colors.cardBorderDefault),
                    shape = shape
            ),
            shape = shape,
            colors = CardDefaults.elevatedCardColors(
                    containerColor = colors.cardBackground
            ),
            elevation = CardDefaults.elevatedCardElevation(
                    defaultElevation = dimens.shadow_02
            ),
            content = content
    )
}

/**
 * An elevated card featuring small rounded corners (`border_radius_card_sm`).
 * Has moderate elevation (shadow_02) and includes a thin border.
 *
 * @param modifier Modifier to be applied to this card.
 * @param content The content block defining the card's UI.
 * @see <a href="https://www.figma.com/design/6ZjdLDIEbfhpPpWTXi3nLS/Native-App-UI-Kit?node-id=844-1495&p=f&t=Dat4AD2CCynYSCoy-0">Figma Designs - Card Type 6</a>
 */
@Composable
fun ACardType6(
        modifier: Modifier = Modifier,
        content: @Composable ColumnScope.() -> Unit
) {
    val colors = LocalBonvoyColors.current
    val dimens = LocalBonvoyGeneralDimens.current
    val shape = RoundedCornerShape(dimens.border_radius_card_sm)

    ElevatedCard(
            modifier = modifier.border(
                    BorderStroke(dimens.border_width_thin, colors.cardBorderDefault),
                    shape = shape
            ),
            shape = shape,
            colors = CardDefaults.elevatedCardColors(
                    containerColor = colors.cardBackground
            ),
            elevation = CardDefaults.elevatedCardElevation(
                    defaultElevation = dimens.shadow_02
            ),
            content = content
    )
}

/**
 * A basic, non-elevated card (`shadow_none`) with small rounded corners (`border_radius_card_sm`).
 * This card does not have a visible border by default. Uses the standard `Card` composable.
 *
 * @param modifier Modifier to be applied to this card.
 * @param content The content block defining the card's UI.
 * @see <a href="https://www.figma.com/design/6ZjdLDIEbfhpPpWTXi3nLS/Native-App-UI-Kit?node-id=844-1495&p=f&t=Dat4AD2CCynYSCoy-0">Figma Designs - Card Type 7</a>
 */
@Composable
fun ACardType7(
        modifier: Modifier = Modifier,
        content: @Composable ColumnScope.() -> Unit
) {
    val colors = LocalBonvoyColors.current
    val dimens = LocalBonvoyGeneralDimens.current
    val shape = RoundedCornerShape(dimens.border_radius_card_sm)

    Card(
            modifier = modifier,
            shape = shape,
            colors = CardDefaults.cardColors(
                    containerColor = colors.cardBackground
            ),
            elevation = CardDefaults.cardElevation(
                    defaultElevation = dimens.shadow_none
            ),
            border = null,
            content = content
    )
}

private const val BORDER_DOT_RADIUS = 0.1f

/**
 * A container styled with a custom dashed border using `drawBehind`.
 * Features extra-small rounded corners (`border_radius_xs`) and uses the alternate border color.
 * Note: This uses a Box container and the content lambda is `@Composable () -> Unit`.
 *
 * @param modifier Modifier to be applied to the Box container.
 * @param content The content block defining the UI inside the dashed border.
 * @see <a href="https://www.figma.com/design/6ZjdLDIEbfhpPpWTXi3nLS/Native-App-UI-Kit?node-id=844-1495&p=f&t=Dat4AD2CCynYSCoy-0">Figma Designs - Card Type 8</a>
 */
@Composable
fun ACardType8(
    modifier: Modifier = Modifier,
    dotWidthPx: Float = BORDER_DOT_RADIUS,
    content: @Composable () -> Unit
) {
    val colors = LocalBonvoyColors.current
    val generalDims = LocalBonvoyGeneralDimens.current

    val strokeWidth = generalDims.border_width_thin
    val cornerRadiusDp = generalDims.border_radius_xs
    val gapWidthDp = generalDims.space_small
    val borderColor = colors.borderAlternate

    Box(
            modifier = modifier
                    .drawBehind { // Use drawBehind for custom border
                        val strokeWidthPx = strokeWidth.toPx()
                        val cornerRadiusPx = cornerRadiusDp.toPx()
                        val gapWidthPx = gapWidthDp.toPx()

                        // Create the dashed line effect
                        val pathEffect = PathEffect.dashPathEffect(
                            intervals = floatArrayOf(dotWidthPx, gapWidthPx),
                            phase = 0f
                        )

                        // Draw the dotted rounded rectangle border
                        drawRoundRect(
                                color = borderColor,
                                topLeft = androidx.compose.ui.geometry.Offset(
                                        x = strokeWidthPx / 2,
                                        y = strokeWidthPx / 2
                                ),
                                size = androidx.compose.ui.geometry.Size(
                                        width = size.width - strokeWidthPx,
                                        height = size.height - strokeWidthPx
                                ),
                                cornerRadius = CornerRadius(cornerRadiusPx),
                                style = Stroke(
                                        width = strokeWidthPx,
                                        pathEffect = pathEffect
                                )
                        )
                    }
    ) {
        content()
    }
}

/**
 * An outlined card (`OutlinedCard`) with no elevation (`shadow_none`) and default rounded corners.
 * Uses the `borderDefault` color for its outline.
 *
 * @param modifier Modifier to be applied to this card.
 * @param content The content block defining the card's UI.
 * @see <a href="https://www.figma.com/design/6ZjdLDIEbfhpPpWTXi3nLS/Native-App-UI-Kit?node-id=844-1495&p=f&t=Dat4AD2CCynYSCoy-0">Figma Designs - Card Type 9</a>
 */
@Composable
fun ACardType9(
        modifier: Modifier = Modifier,
        content: @Composable ColumnScope.() -> Unit
) {
    val colors = LocalBonvoyColors.current
    val dimens = LocalBonvoyGeneralDimens.current
    val shape = RoundedCornerShape(dimens.border_radius_card_default)

    OutlinedCard(
            modifier = modifier,
            shape = shape,
            colors = CardDefaults.outlinedCardColors(
                    containerColor = colors.cardBackground
            ),
            elevation = CardDefaults.outlinedCardElevation(
                    defaultElevation = dimens.shadow_none
            ),
            border = BorderStroke(dimens.border_width_thin, colors.borderDefault),
            content = content
    )
}

/**
 * An outlined card (`OutlinedCard`) similar to Type 9, but specifically using the `cardBorderDefault`
 * color for its outline. It also has no elevation and default rounded corners.
 *
 * @param modifier Modifier to be applied to this card.
 * @param content The content block defining the card's UI.
 * @see <a href="https://www.figma.com/design/6ZjdLDIEbfhpPpWTXi3nLS/Native-App-UI-Kit?node-id=844-1495&p=f&t=Dat4AD2CCynYSCoy-0">Figma Designs - Card Type 10</a>
 */
@Composable
fun ACardType10(
        modifier: Modifier = Modifier,
        content: @Composable ColumnScope.() -> Unit
) {
    val colors = LocalBonvoyColors.current
    val dimens = LocalBonvoyGeneralDimens.current
    val shape = RoundedCornerShape(dimens.border_radius_card_default)

    OutlinedCard(
            modifier = modifier,
            shape = shape,
            colors = CardDefaults.outlinedCardColors(
                    containerColor = colors.cardBackground
            ),
            elevation = CardDefaults.outlinedCardElevation(
                    defaultElevation = dimens.shadow_none
            ),
            border = BorderStroke(dimens.border_width_thin, colors.cardBorderDefault),
            content = content
    )
}

@Preview
@Suppress("LongMethod")
@Composable
fun PreviewCards() {
    val scrollState = rememberScrollState() // Create scroll state
    val textStyles = LocalBonvoyTextStyles.current

    Column(
            modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(scrollState)
                    .padding(20.dp)
    ) {
        ACardType1(
                modifier = Modifier
                        .fillMaxWidth()
                        .height(200.dp)
                        .padding(20.dp)
        ) {
            CenteredContent {
                Text(
                        style = textStyles.textTitleSmall,
                        text = "Card Type 1"
                )
            }
        }
        ACardType2(
                modifier = Modifier
                        .fillMaxWidth()
                        .height(200.dp)
                        .padding(20.dp)
        ) {
            CenteredContent {
                Text(
                        style = textStyles.textTitleSmall,
                        text = "Card Type 2"
                )
            }
        }
        ACardType3(
                modifier = Modifier
                        .fillMaxWidth()
                        .height(200.dp)
                        .padding(20.dp)
        ) {
            CenteredContent {
                Text(
                        style = textStyles.textTitleSmall,
                        text = "Card Type 3"
                )
            }
        }
        ACardType4(
                modifier = Modifier
                        .fillMaxWidth()
                        .height(200.dp)
                        .padding(20.dp)
        ) {
            CenteredContent {
                Text(
                        style = textStyles.textTitleSmall,
                        text = "Card Type 4"
                )
            }
        }
        ACardType5(
                modifier = Modifier
                        .width(200.dp)
                        .height(200.dp)
                        .padding(20.dp)
        ) {
            CenteredContent {
                Text(
                        style = textStyles.textTitleSmall,
                        text = "5"
                )
            }
        }
        ACardType6(
                modifier = Modifier
                        .fillMaxWidth()
                        .height(200.dp)
                        .padding(20.dp)
        ) {
            CenteredContent {
                Text(
                        style = textStyles.textTitleSmall,
                        text = "Card Type 6"
                )
            }
        }
        ACardType7(
                modifier = Modifier
                        .fillMaxWidth()
                        .height(200.dp)
                        .padding(20.dp)
        ) {
            CenteredContent {
                Text(
                        style = textStyles.textTitleSmall,
                        text = "Card Type 7"
                )
            }
        }
        ACardType8(
                modifier = Modifier
                        .fillMaxWidth()
                        .height(200.dp)
                        .padding(20.dp)
        ) {
            CenteredContent {
                Text(
                        style = textStyles.textTitleSmall,
                        text = "Card Type 8"
                )
            }
        }
        ACardType9(
                modifier = Modifier
                        .fillMaxWidth()
                        .height(200.dp)
                        .padding(20.dp)
        ) {
            CenteredContent {
                Text(
                        style = textStyles.textTitleSmall,
                        text = "Card Type 9"
                )
            }
        }
        ACardType10(
                modifier = Modifier
                        .fillMaxWidth()
                        .height(200.dp)
                        .padding(20.dp)
        ) {
            CenteredContent {
                Text(
                        style = textStyles.textTitleSmall,
                        text = "Card Type 10"
                )
            }
        }
        Skeleton(
                modifier = Modifier
                        .fillMaxWidth()
                        .height(200.dp)
                        .padding(20.dp)
        )

        Spacer(modifier = Modifier.height(50.dp))
    }
}

@Composable
fun CenteredContent(
        content: @Composable () -> Unit
) {
    Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
    ) {
        content()
    }
}
