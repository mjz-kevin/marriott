@file:OptIn(ExperimentalMaterial3Api::class)

package com.marriott.mrt.bonvoy_components.composables

import android.content.res.Configuration
import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonColors
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ButtonDefaults.buttonElevation
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalRippleConfiguration
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RippleConfiguration
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.marriott.mrt.bonvoy_components.extension.applyIf
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.brandColorOverrides
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.colors
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.darkTheme
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.generalDimens
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.textStyles
import com.marriott.mrt.bonvoy_components.theme.StaticBonvoyColors
import com.marriott.mrt.bonvoy_components.theme.brand.brandColor
import kotlinx.coroutines.delay

@Suppress("CyclomaticComplexMethod", "LongComposableMethod")
@Composable
fun PrimaryButton(
        modifier: Modifier = Modifier,
        label: String? = null,
        enabled: Boolean = true,
        type: PrimaryButton.Type = PrimaryButton.Type.LARGE,
        @DrawableRes icon: Int? = null,
        iconContentDescription: String? = null,
        isLoading: Boolean = false,
        loadingText: String? = null,
        inverse: Boolean = false,
        onClick: () -> Unit
) {
    val contentPadding = when (type) {
        PrimaryButton.Type.LARGE, PrimaryButton.Type.LARGE_NO_FILL -> PaddingValues(horizontal = 24.dp, vertical = 16.dp)
        PrimaryButton.Type.MEDIUM -> PaddingValues(horizontal = 24.dp, vertical = 12.dp)
        PrimaryButton.Type.SMALL -> PaddingValues(horizontal = 16.dp, vertical = 8.dp)
        else -> PaddingValues(0.dp)
    }

    val textStyle = when (type) {
        PrimaryButton.Type.LARGE, PrimaryButton.Type.LARGE_NO_FILL -> textStyles.textButtonLargeInverse
        else -> textStyles.textButtonSmallInverse
    }.let {
        it.copy(
                color = brandColorOverrides.text ?: if (inverse) {
                    StaticBonvoyColors.base_10
                } else {
                    it.color
                }
        )
    }

    val shape = when (type) {
        PrimaryButton.Type.ROUND -> CircleShape
        PrimaryButton.Type.SQUARE, PrimaryButton.Type.SQUARE_INVERSE -> RoundedCornerShape(
                generalDimens.border_radius_sm
        )

        else -> RoundedCornerShape(percent = 50)
    }

    val (contentColor, rippleColor) = when (type) {
        PrimaryButton.Type.SQUARE -> Pair(
                StaticBonvoyColors.overlay_solid, StaticBonvoyColors.overlay_solid_inverse
        )

        PrimaryButton.Type.SQUARE_INVERSE -> Pair(
                StaticBonvoyColors.overlay_solid_inverse, StaticBonvoyColors.overlay_solid
        )

        else -> if (inverse) {
            Pair(StaticBonvoyColors.base_20,StaticBonvoyColors.base_10)
        } else {
            Pair(colors.actionBackground, colors.actionBackgroundInverse)
        }
    }

    val iconColor =
            brandColorOverrides.icon ?: when (type) {
                PrimaryButton.Type.ROUND -> if (darkTheme) {
                    StaticBonvoyColors.icon_action_light
                } else {
                    StaticBonvoyColors.icon_action_dark
                }
                PrimaryButton.Type.SQUARE, PrimaryButton.Type.SQUARE_INVERSE -> colors.iconDefaultInverse
                else -> textStyle.color
            }

    val rippleConfiguration = RippleConfiguration(rippleColor)
    CompositionLocalProvider(LocalRippleConfiguration provides rippleConfiguration) {
        val resolvedContainerColor = brandColorOverrides.background ?: contentColor

        Button(
                modifier = modifier
                    .heightIn(
                        min = when (type) {
                            PrimaryButton.Type.LARGE, PrimaryButton.Type.LARGE_NO_FILL -> 24.dp
                            else -> 16.dp
                        }
                    )
                    .applyIf(type == PrimaryButton.Type.ROUND) { size(60.dp) }
                    .applyIf(
                        type in listOf(
                            PrimaryButton.Type.SQUARE, PrimaryButton.Type.SQUARE_INVERSE
                        )
                    ) { size(48.dp) }
                    .applyIf(type == PrimaryButton.Type.LARGE) { fillMaxWidth() }
                    .applyIf(type == PrimaryButton.Type.LARGE_NO_FILL) { wrapContentWidth() },
                contentPadding = contentPadding,
                elevation = if (type == PrimaryButton.Type.SQUARE) {
                    buttonElevation(defaultElevation = 48.dp)
                } else {
                    buttonElevation()
                },
                shape = shape,
                colors = ButtonColors(
                        containerColor = resolvedContainerColor,
                        contentColor = resolvedContainerColor,
                        disabledContainerColor = if (isLoading) resolvedContainerColor else colors.actionDisabled,
                        disabledContentColor = if (isLoading) resolvedContainerColor else colors.actionDisabled
                ),
                enabled = enabled,
                onClick = onClick
        ) {
            ButtonContent(
                    leftIcon = icon,
                    style = textStyle,
                    label = label,
                    iconSize = when (type) {
                        PrimaryButton.Type.MEDIUM, PrimaryButton.Type.SMALL, PrimaryButton.Type.SQUARE -> 16.dp
                        else -> 24.dp
                    },
                    iconColor = iconColor,
                    iconContentDescription = iconContentDescription,
                    isLoading = isLoading,
                    loadingText = loadingText
            )
        }
    }
}

interface PrimaryButton {
    enum class Type {
        LARGE,
        LARGE_NO_FILL,
        MEDIUM,
        SMALL,
        ROUND,
        SQUARE,
        SQUARE_INVERSE
    }
}

@Composable
fun SecondaryButton(
        modifier: Modifier = Modifier,
        label: String? = null,
        enabled: Boolean = true,
        type: SecondaryButton.Type = SecondaryButton.Type.LARGE,
        @DrawableRes icon: Int? = null,
        iconContentDescription: String? = null,
        action: () -> Unit,
) {
    val borderColor = brandColorOverrides.text ?: if (enabled) {
        colors.actionBorder
    } else {
        colors.actionBorderDisabled
    }

    val contentPadding = when (type) {
        SecondaryButton.Type.LARGE -> PaddingValues(horizontal = 18.dp, vertical = 16.dp)
        SecondaryButton.Type.MEDIUM -> PaddingValues(horizontal = 16.dp, vertical = 14.dp)
        SecondaryButton.Type.SMALL -> PaddingValues(horizontal = 16.dp, vertical = 8.dp)
        else -> PaddingValues(0.dp)
    }

    val textStyle = when (type) {
        SecondaryButton.Type.LARGE -> textStyles.textButtonLarge
        else -> textStyles.textButtonSmall
    }.let {
        it.copy(color = brandColorOverrides.text ?: it.color)
    }

    val shape = when (type) {
        SecondaryButton.Type.ROUND -> CircleShape
        else -> RoundedCornerShape(percent = 50)
    }

    val iconSize = when (type) {
        SecondaryButton.Type.MEDIUM, SecondaryButton.Type.SMALL -> 16.dp
        else -> 24.dp
    }

    val iconColor = brandColorOverrides.icon ?: when (type) {
        SecondaryButton.Type.ROUND -> if (darkTheme) {
            StaticBonvoyColors.icon_action_dark
        } else {
            StaticBonvoyColors.icon_action_light
        }

        else -> textStyle.color
    }

    OutlinedButton(
            modifier = modifier
                .heightIn(min = iconSize)
                .applyIf(type == SecondaryButton.Type.ROUND) { size(60.dp) },
            contentPadding = contentPadding,
            border = BorderStroke(
                    width = generalDimens.border_width_medium, color = borderColor
            ),
            colors = ButtonDefaults.outlinedButtonColors().let {
                it.copy(
                        containerColor = brandColorOverrides.background ?: it.containerColor
                )
            },
            shape = shape,
            enabled = enabled,
            onClick = { action() }
    ) {
        ButtonContent(
                leftIcon = icon,
                style = textStyle,
                label = label,
                iconSize = iconSize,
                iconColor = iconColor,
                iconContentDescription = iconContentDescription
        )
    }
}

interface SecondaryButton {
    enum class Type {
        LARGE,
        MEDIUM,
        SMALL,
        ROUND
    }
}

@Composable
fun OverlayButton(
        modifier: Modifier = Modifier,
        round: Boolean = false,
        @DrawableRes icon: Int? = null,
        label: String? = null,
        iconContentDescription: String? = null,
        backgroundColor: Color? = null,
        action: () -> Unit,
) {
    val contentPadding = if (round) {
        PaddingValues(0.dp)
    } else {
        PaddingValues(horizontal = 16.dp, vertical = 8.dp)
    }

    val textStyle =
            (if (darkTheme) textStyles.textButtonSmall else textStyles.textButtonSmallInverse)
                    .let {
                        it.copy(color = brandColorOverrides.text ?: it.color)
                    }

    val shape = if (round) {
        CircleShape
    } else {
        RoundedCornerShape(percent = 50)
    }

    val iconColor = brandColorOverrides.icon ?: if (round) {
        StaticBonvoyColors.icon_action_dark
    } else {
        textStyle.color
    }

    Box(
            modifier = Modifier
                .heightIn(min = 16.dp)
                .applyIf(round) { size(48.dp) }
                .then(modifier)
                .clip(shape)
                .background(
                    backgroundColor ?: brandColorOverrides.background
                    ?: StaticBonvoyColors.overlay_solid
                )
                .clickable {
                    action()
                }
                .padding(contentPadding),
            Alignment.Center
    ) {
        ButtonContent(
                leftIcon = icon,
                style = textStyle,
                label = label,
                iconSize = if (round) 24.dp else 16.dp,
                iconColor = iconColor,
                iconContentDescription = iconContentDescription
        )
    }
}

@Composable
fun FloatingButton(
        modifier: Modifier = Modifier,
        round: Boolean = false,
        @DrawableRes icon: Int? = null,
        label: String? = null,
        iconContentDescription: String? = null,
        backgroundColor: Color? = null,
        action: () -> Unit,
) {
    val contentPadding = if (round) {
        PaddingValues(0.dp)
    } else {
        PaddingValues(
                horizontal = generalDimens.space_demi_xlarge,
                vertical = generalDimens.space_demi_large
        )
    }

    val textStyle = textStyles.textButtonSmall
            .let {
                it.copy(color = brandColorOverrides.text ?: it.color)
            }

    val shape = if (round) {
        CircleShape
    } else {
        RoundedCornerShape(percent = 50)
    }

    val iconColor = brandColorOverrides.icon ?: if (round) {
        StaticBonvoyColors.icon_action_dark
    } else {
        textStyle.color
    }

    Box(
            modifier = Modifier
                .heightIn(min = generalDimens.space_large)
                .applyIf(round) { size(48.dp) }
                .then(modifier)
                .shadow(
                    elevation = generalDimens.shadow_01,
                    ambientColor = colors.shadow01,
                    spotColor = colors.shadow01,
                    shape = RoundedCornerShape(generalDimens.border_radius_xs)
                )
                .clip(shape)
                .background(
                    backgroundColor ?: brandColorOverrides.background
                    ?: StaticBonvoyColors.overlay_solid
                )
                .clickable {
                    action()
                }
                .padding(contentPadding),
            Alignment.Center
    ) {
        ButtonContent(
                leftIcon = icon,
                style = textStyle,
                label = label,
                iconSize = if (round) 24.dp else 16.dp,
                iconColor = iconColor,
                iconContentDescription = iconContentDescription
        )
    }
}

@Composable
fun TextButton(
        label: String,
        modifier: Modifier = Modifier,
        @DrawableRes rightIcon: Int? = null,
        padding: PaddingValues = PaddingValues(4.dp),
        brandCode: String? = null,
        labelColor: Color? = null,
        textDecoration: TextDecoration? = null,
        action: (() -> Unit)?
) {
    Row(
            modifier = modifier
                .applyIf(action != null) { clickable { action!!() } }
                .padding(padding),
            verticalAlignment = Alignment.CenterVertically
    ) {
        val brandCodeColor = brandCode?.let { BonvoyTheme.brandColor(it).textLink }
        val textStyle = textStyles.textButtonSmall.let {
            it.copy(
                    color = labelColor ?: brandCodeColor ?: brandColorOverrides.text ?: it.color)
        }
        Text(text = label, style = textStyle, textDecoration = textDecoration, modifier = Modifier.testTag("dropDownText"))
        rightIcon?.let {
            Icon(
                    painter = painterResource(it),
                    contentDescription = null,
                    modifier = Modifier
                        .padding(start = 4.dp)
                        .size(16.dp)
                        .testTag("dropDownIcon"),
                    tint = labelColor ?: brandCodeColor ?: brandColorOverrides.icon ?: textStyle.color
            )
        }
    }
}

/**
 * Internal Fun that Draws the content that appears in the center of each Primary and Secondary button.
 *
 * @param style - Style of Button Text. Defaults to textButtonSmall
 * @param leftIcon - icon to appear on the right side of the text
 * @param label - for the text button
 */
@Composable
private fun ButtonContent(
        @DrawableRes leftIcon: Int?,
        iconSize: Dp = 16.dp,
        style: TextStyle,
        label: String?,
        iconColor: Color = style.color,
        iconContentDescription: String? = null,
        isLoading: Boolean = false,
        loadingText: String? = null
) {
    var textHeight by remember { mutableStateOf(iconSize) }
    val density = LocalDensity.current

    Row(
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
    ) {
        if (isLoading) {
            CircularProgressIndicator(
                    modifier = Modifier
                        .padding(end = 10.dp)
                        .size(textHeight),
                    color = colors.separatorInverse,
                    strokeWidth = 2.dp
            )
            loadingText?.let {
                AutoSizeText(text = it, style = style, maxLines = 1,
                             modifier = Modifier.onSizeChanged {
                                 textHeight = with(density) { it.height.toDp() }
                             })
            }

        } else {
            val padding = label?.let { 4.dp } ?: 0.dp
            leftIcon?.let {
                Icon(
                        painter = painterResource(it),
                        contentDescription = iconContentDescription,
                        modifier = Modifier
                            .padding(end = padding)
                            .size(iconSize),
                        tint = iconColor
                )
            }
            label?.let {
                AutoSizeText(text = it, style = style, maxLines = 1,
                             modifier = Modifier.onSizeChanged {
                                 textHeight = with(density) { it.height.toDp() }
                             })
            }
        }
    }
}

@Composable
fun SquareButton(
        modifier: Modifier = Modifier,
        @DrawableRes icon: Int,
        isSizeSmall: Boolean = false,
        isInverseMode: Boolean = false,
        iconContentDescription: String? = null,
        onClick: () -> Unit
) {
    val iconSize = if (isSizeSmall) 16.dp else 24.dp
    val buttonSize = if (isSizeSmall) 32.dp else 46.dp
    val iconColor = StaticBonvoyColors.icon_default_inverse
    val buttonColor = if (isInverseMode) {
        StaticBonvoyColors.overlay_solid_inverse
    } else {
        StaticBonvoyColors.overlay_solid
    }

    Box(
            modifier = modifier
                .clip(RoundedCornerShape(generalDimens.border_radius_m))
                .size(buttonSize)
                .background(buttonColor)
                .clickable { onClick() },
            contentAlignment = Alignment.Center,
    ) {
        Icon(
                painter = painterResource(icon),
                contentDescription = iconContentDescription,
                modifier = Modifier
                        .size(iconSize),
                tint = iconColor
        )
    }
}

@Preview(uiMode = Configuration.UI_MODE_NIGHT_YES, heightDp = 2000)
@Composable
private fun ButtonPreviewDark() {
    ButtonPreviewLight()
}

@Preview(uiMode = Configuration.UI_MODE_NIGHT_NO, heightDp = 2000)
@Composable
private fun ButtonPreviewLight() {
    BonvoyTheme {
        Column(
                Modifier
                    .verticalScroll(rememberScrollState())
                    .fillMaxWidth()
                    .background(color = colors.contentBackground),
                horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            ButtonPreview()
        }
    }
}

@Composable
internal fun ButtonPreview() {
    var isProgressButtonLoading by remember { mutableStateOf(false) }

    LaunchedEffect(isProgressButtonLoading) {
        if (isProgressButtonLoading) {
            delay(3000)
            isProgressButtonLoading = false
        }
    }

    Column(
            verticalArrangement = Arrangement.spacedBy(generalDimens.space_large),
            horizontalAlignment = Alignment.CenterHorizontally
    ) {
        FloatingButton(
                label = "Floating Button",
                backgroundColor = colors.contentBackground
        ) {}
        TextButton(label = "Button Text", textDecoration = TextDecoration.Underline) {}
        PrimaryButton(label = "Button Primary Large") {}
        PrimaryButton(label = "Button Primary Disable", enabled = false) {}
        PrimaryButton(label = "Button Primary Medium", type = PrimaryButton.Type.MEDIUM) {}
        PrimaryButton(
                label = "Button Primary Medium Disabled", type = PrimaryButton.Type.MEDIUM,
                enabled = false
        ) {}
        PrimaryButton(
                label = "Button Primary Medium Icon", type = PrimaryButton.Type.MEDIUM,
                icon = android.R.drawable.ic_input_add
        ) {}
        PrimaryButton(
                label = "Button Primary Medium Disabled Icon",
                type = PrimaryButton.Type.MEDIUM,
                icon = android.R.drawable.ic_input_add,
                enabled = false
        ) {
        }
        PrimaryButton(label = "Button Primary Small", type = PrimaryButton.Type.SMALL) {}
        PrimaryButton(
                label = "Button Primary Small Disabled", type = PrimaryButton.Type.SMALL,
                enabled = false
        ) {}
        PrimaryButton(
                label = "Button Primary Small Icon", type = PrimaryButton.Type.SMALL,
                icon = android.R.drawable.ic_input_add
        ) {}
        PrimaryButton(
                label = "Button Primary Small Disabled Icon",
                type = PrimaryButton.Type.SMALL,
                icon = android.R.drawable.ic_input_add,
                enabled = false
        ) {
        }
        PrimaryButton(
            label = "Loading Disabled",
            loadingText = "Loading Disabled",
            enabled = false,
            isLoading = true,
            onClick = {},
        )
        SecondaryButton(label = "Button Secondary Large") {}
        SecondaryButton(label = "Button Secondary Small", type = SecondaryButton.Type.SMALL) {}
        SecondaryButton(
                label = "Button Secondary Small Icon",
                icon = android.R.drawable.ic_input_add,
                type = SecondaryButton.Type.SMALL
        ) {}
        TextButton(label = "Button Text") {}
        TextButton(label = "Button Text", rightIcon = android.R.drawable.ic_input_add) {}
        PrimaryButton(
                label = "Progress Button", loadingText = "Loading...",
                isLoading = isProgressButtonLoading
        ) {
            isProgressButtonLoading = true
        }
        PrimaryButton(
                label = "Small Progress Button", loadingText = "Loading...",
                isLoading = isProgressButtonLoading, type = PrimaryButton.Type.SMALL
        ) {
            isProgressButtonLoading = true
        }
        // Icon Buttons
        PrimaryButton(
                icon = android.R.drawable.ic_input_add, iconContentDescription = "Demo",
                type = PrimaryButton.Type.ROUND
        ) {}
        SecondaryButton(
                icon = android.R.drawable.ic_input_add, iconContentDescription = "Demo",
                type = SecondaryButton.Type.ROUND
        ) {}
        PrimaryButton(
                icon = android.R.drawable.ic_input_add, iconContentDescription = "Demo",
                type = PrimaryButton.Type.SQUARE
        ) {}
        PrimaryButton(
                icon = android.R.drawable.ic_input_add, iconContentDescription = "Demo",
                type = PrimaryButton.Type.SQUARE_INVERSE
        ) {}
        OverlayButton(label = "Button Overlay") {}
        OverlayButton(label = "Button Overlay Icon", icon = android.R.drawable.ic_input_add) {}
        OverlayButton(
                round = true, icon = android.R.drawable.ic_input_add,
                iconContentDescription = "Demo"
        ) {}
        SquareButton(
                isSizeSmall = true,
                icon = android.R.drawable.ic_input_add,
                iconContentDescription = "Demo",
                isInverseMode = false,
        ) {}
    }
}