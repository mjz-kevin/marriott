package com.marriott.mrt.bonvoy_components.composables

import android.content.res.Configuration
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.marriott.mrt.bonvoy_components.extension.applyIf
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.brandColorOverrides

/**
 * Marriott Card Layout.
 *
 * If not [onClick] or [onLongClick] is passed in, the card is disabled
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun Card(
        type: Card.Type,
        modifier: Modifier = Modifier,
        onClick: (() -> Unit)? = null,
        onLongClick: (() -> Unit)? = null,
        customShape: Shape? = null,
        customBorder: BorderStroke? = null,
        customElevation: Dp? = null,
        content: @Composable ColumnScope.() -> Unit
) {
    val shadowColor = when (type) {
        Card.Type.TYPE_2 -> BonvoyTheme.colors.shadow04
        Card.Type.TYPE_7, Card.Type.TYPE_8, Card.Type.TYPE_9, Card.Type.TYPE_10 -> null
        else -> BonvoyTheme.colors.shadow02
    }
    val shape = when (type) {
        Card.Type.TYPE_3 -> RoundedCornerShape(BonvoyTheme.generalDimens.border_radius_card_sharp)
        Card.Type.TYPE_5 -> RoundedCornerShape(50)
        Card.Type.TYPE_6, Card.Type.TYPE_7 -> RoundedCornerShape(
                BonvoyTheme.generalDimens.border_radius_card_sm
        )

        Card.Type.TYPE_8 -> CardDefaults.shape
        Card.Type.TYPE_11 -> RoundedCornerShape(
                topStart = BonvoyTheme.generalDimens.border_radius_demi_xlarge,
                topEnd = BonvoyTheme.generalDimens.border_radius_demi_xlarge,
                bottomEnd = BonvoyTheme.generalDimens.border_radius_card_sharp,
                bottomStart = BonvoyTheme.generalDimens.border_radius_card_sharp
        )

        else -> RoundedCornerShape(BonvoyTheme.generalDimens.border_radius_card_default)
    }
    val elevation = customElevation ?: when (type) {
        Card.Type.TYPE_2, Card.Type.TYPE_5 -> BonvoyTheme.generalDimens.shadow_04
        Card.Type.TYPE_7, Card.Type.TYPE_8, Card.Type.TYPE_9, Card.Type.TYPE_10 -> BonvoyTheme.generalDimens.shadow_none
        else -> BonvoyTheme.generalDimens.shadow_02
    }

    val borderWidth = when (type) {
        Card.Type.TYPE_4, Card.Type.TYPE_7, Card.Type.TYPE_8 -> null
        else -> BonvoyTheme.generalDimens.border_width_thin
    }
    val borderColor = when (type) {
        Card.Type.TYPE_9 -> BonvoyTheme.colors.borderDefault
        else -> BonvoyTheme.colors.cardBorderDefault
    }
    val alternateBorderColor = BonvoyTheme.colors.borderAlternate
    val density = LocalDensity.current
    val enabled = onClick != null || onLongClick != null

    Card(
            modifier = modifier
                    .applyIf(shadowColor != null) {
                        shadow(
                                elevation = elevation,
                                ambientColor = shadowColor!!,
                                spotColor = shadowColor,
                                shape = customShape ?: shape
                        )
                    }
                    .clip(customShape ?: shape)
                    .combinedClickable(
                        onClick = onClick ?: {},
                        onLongClick = onLongClick,
                        enabled = enabled
                    )
                    .applyIf(type == Card.Type.TYPE_8) {
                        drawBehind {
                            val dashWidth = with(density) { 4.dp.toPx() }
                            drawRoundRect(
                                    color = alternateBorderColor, style = Stroke(
                                    width = with(density) { 1.dp.toPx() },
                                    pathEffect = PathEffect.dashPathEffect(
                                            floatArrayOf(dashWidth, dashWidth), 0f
                                    )
                            ), cornerRadius = CornerRadius(dashWidth)
                            )
                        }
                    },
            shape = customShape ?: shape,
            colors = CardDefaults.cardColors().copy(
                    containerColor = brandColorOverrides.background
                            ?: BonvoyTheme.colors.cardBackground,
                    disabledContainerColor = BonvoyTheme.colors.baseBackground
            ),
            elevation = CardDefaults.cardElevation(elevation),
            border = customBorder ?: borderWidth?.let { BorderStroke(it, borderColor) },
    ) {
        Column(
                Modifier
                        .fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
        ) {
            content()
        }
    }
}

interface Card {
    enum class Type {
        TYPE_1,
        TYPE_2,
        TYPE_3,
        TYPE_4,
        TYPE_5,
        TYPE_6,
        TYPE_7,
        TYPE_8,
        TYPE_9,
        TYPE_10,
        TYPE_11
    }
}


@Preview(uiMode = Configuration.UI_MODE_NIGHT_YES, heightDp = 1600)
@Composable
internal fun CardPreviewDark() {
    CardPreviewLight()
}

@Preview(heightDp = 2000)
@Composable
internal fun CardPreviewLight() {
    BonvoyTheme {
        Column(
                modifier = Modifier
                        .fillMaxWidth()
                        .background(color = colors.contentBackground)
                        .verticalScroll(rememberScrollState())
        ) {
            CardPreview()
        }
    }
}

@Composable
internal fun CardPreview() {
    Column(
            verticalArrangement = Arrangement.spacedBy(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp)
    ) {
        Card(
                type = Card.Type.TYPE_1,
                onClick = {}
        ) {
            Text(
                    "Card Type 1", Text.Type.TITLE, Text.Size.SMALL,
                    modifier = Modifier.padding(40.dp)
            )
        }
        Card(
                type = Card.Type.TYPE_2,
                onClick = {}
        ) {
            Text(
                    "Card Type 2", Text.Type.TITLE, Text.Size.SMALL,
                    modifier = Modifier.padding(40.dp)
            )
        }
        Card(
                type = Card.Type.TYPE_3,
                onClick = {}
        ) {
            Text(
                    "Card Type 3", Text.Type.TITLE, Text.Size.SMALL,
                    modifier = Modifier.padding(40.dp)
            )
        }
        Card(
                type = Card.Type.TYPE_4,
                onClick = {}
        ) {
            Text(
                    "Card Type 4", Text.Type.TITLE, Text.Size.SMALL,
                    modifier = Modifier.padding(40.dp)
            )
        }
        Card(
                type = Card.Type.TYPE_5,
                onClick = {}
        ) {
            Text(
                    "Card Type 5", Text.Type.TITLE, Text.Size.SMALL,
                    modifier = Modifier.padding(40.dp)
            )
        }
        Card(
                type = Card.Type.TYPE_6,
                onClick = {}
        ) {
            Text(
                    "Card Type 6", Text.Type.TITLE, Text.Size.SMALL,
                    modifier = Modifier.padding(40.dp)
            )
        }
        Card(
                type = Card.Type.TYPE_7,
                onClick = {}
        ) {
            Text(
                    "Card Type 7", Text.Type.TITLE, Text.Size.SMALL,
                    modifier = Modifier.padding(40.dp)
            )
        }
        Card(
                type = Card.Type.TYPE_8,
                onClick = {}
        ) {
            Text(
                    "Card Type 8", Text.Type.TITLE, Text.Size.SMALL,
                    modifier = Modifier.padding(40.dp)
            )
        }
        Card(
                type = Card.Type.TYPE_9,
                onClick = {}
        ) {
            Text(
                    "Card Type 9", Text.Type.TITLE, Text.Size.SMALL,
                    modifier = Modifier.padding(40.dp)
            )
        }
        Card(
                type = Card.Type.TYPE_10,
                onClick = {}
        ) {
            Text(
                    "Card Type 10", Text.Type.TITLE, Text.Size.SMALL,
                    modifier = Modifier.padding(40.dp)
            )
        }
        Card(
                type = Card.Type.TYPE_11,
                onClick = {}
        ) {
            Text(
                    "Card Type 11", Text.Type.TITLE, Text.Size.SMALL,
                    modifier = Modifier.padding(40.dp)
            )
        }
    }
}