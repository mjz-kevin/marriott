package com.marriott.mrt.bonvoy_components.theme

import android.content.res.Configuration.UI_MODE_NIGHT_NO
import android.content.res.Configuration.UI_MODE_NIGHT_YES
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.LocalMinimumInteractiveComponentEnforcement
import androidx.compose.material3.LocalRippleConfiguration
import androidx.compose.material3.RippleConfiguration
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.tooling.preview.Preview
import com.marriott.mrt.bonvoy_components.theme.brand.BRAND_DARK_COLORS
import com.marriott.mrt.bonvoy_components.theme.brand.BRAND_LIGHT_COLORS
import com.marriott.mrt.bonvoy_components.theme.brand.BrandColorOverrides
import com.marriott.mrt.bonvoy_components.theme.brand.BrandColors
import com.marriott.mrt.bonvoy_components.theme.loyalty.LOYALTY_DARK_COLORS
import com.marriott.mrt.bonvoy_components.theme.loyalty.LOYALTY_LIGHT_COLORS
import com.marriott.mrt.bonvoy_components.theme.loyalty.LoyaltyColors

val LocalBonvoyColors = staticCompositionLocalOf<BonvoyColors> {
    error("Color Composition Error")
}
val LocalBrandColors = staticCompositionLocalOf<BrandColors> {
    error("Color Composition Error")
}
val LocalLoyaltyColors = staticCompositionLocalOf<LoyaltyColors> {
    error("Color Composition Error")
}
val LocalBonvoyTextStyles = staticCompositionLocalOf<BonvoyTextStyles> {
    error("Color Composition Error")
}
val LocalBonvoyGeneralDimens = staticCompositionLocalOf<StaticGeneralDimens> {
    error("Color Composition Error")
}

val LocalBonvoyTextDimens = staticCompositionLocalOf<StaticTextDimens> {
    error("Color Composition Error")
}

val LocalBonvoyButtonDimens = staticCompositionLocalOf<StaticButtonDimens> {
    error("Color Composition Error")
}

val LocalBonvoyDakrStatus = staticCompositionLocalOf<Boolean> {
    error("Dark Theme composition Error")
}

val LocalBrandColorOverrides = staticCompositionLocalOf<BrandColorOverrides> {
    error("Override Composition Error")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BonvoyTheme(
        darkTheme: Boolean = isSystemInDarkTheme(),
        content: @Composable BonvoyTheme.() -> Unit
) {
    val colors = if (darkTheme) {
        BONVOY_DARK
    } else {
        BONVOY_LIGHT
    }

    val brandColors = if (darkTheme) {
        BRAND_DARK_COLORS
    } else {
        BRAND_LIGHT_COLORS
    }

    val loyaltyColors = if (darkTheme) {
        LOYALTY_DARK_COLORS
    } else {
        LOYALTY_LIGHT_COLORS
    }

    val textStyles = if (darkTheme) {
        BONVOY_TEXT_DARK
    } else {
        BONVOY_TEXT_LIGHT
    }

    CompositionLocalProvider(
            LocalBonvoyColors provides colors,
            LocalBrandColors provides brandColors,
            LocalLoyaltyColors provides loyaltyColors,
            LocalBrandColorOverrides provides BrandColorOverrides(), // Must be set and provided in another CompositionLocalProvider within content as needed
            LocalBonvoyTextStyles provides textStyles,
            LocalBonvoyGeneralDimens provides StaticGeneralDimens,
            LocalBonvoyTextDimens provides StaticTextDimens,
            LocalBonvoyDakrStatus provides darkTheme,
            LocalMinimumInteractiveComponentEnforcement provides false, // Compose enforces min touch size for some components. This is larger than ADA requirements and as a result we are disabling
            LocalRippleConfiguration provides RippleConfiguration(color = colors.actionBackground),
            LocalIndication provides ripple(color = colors.actionBackground),
            content = { BonvoyTheme.content() }
    )
}

object BonvoyTheme {
    val colors: BonvoyColors
        @Composable
        get() = LocalBonvoyColors.current
    val brandColors: BrandColors
        @Composable
        get() = LocalBrandColors.current
    val loyaltyColors: LoyaltyColors
        @Composable
        get() = LocalLoyaltyColors.current
    val brandColorOverrides: BrandColorOverrides
        @Composable
        get() = LocalBrandColorOverrides.current
    val textStyles: BonvoyTextStyles
        @Composable
        get() = LocalBonvoyTextStyles.current
    val generalDimens: StaticGeneralDimens
        @Composable
        get() = LocalBonvoyGeneralDimens.current
    val textDimens: StaticTextDimens
        @Composable
        get() = LocalBonvoyTextDimens.current
    val darkTheme: Boolean
        @Composable
        get() = LocalBonvoyDakrStatus.current
}

@Preview(
    name = "Dark Mode",
    showBackground = true,
    uiMode = UI_MODE_NIGHT_YES,
    locale = "zh",
    backgroundColor = 0xFF303030,
)
@Preview(
    name = "Light Mode",
    showBackground = true,
    uiMode = UI_MODE_NIGHT_NO,
    locale = "zh",
    backgroundColor = 0xFFFFFFFF,
)
annotation class MrtPreview

private const val MRT_SCROLLABLE_PREVIEW_DEVICE = "spec:width=1080px,height=15000px,dpi=440"

@Preview(
    name = "Dark Mode",
    showBackground = true,
    uiMode = UI_MODE_NIGHT_YES,
    locale = "zh",
    backgroundColor = 0xFF303030,
    device = MRT_SCROLLABLE_PREVIEW_DEVICE,
)
@Preview(
    name = "Light Mode",
    showBackground = true,
    uiMode = UI_MODE_NIGHT_NO,
    locale = "zh",
    backgroundColor = 0xFFFFFFFF,
    device = MRT_SCROLLABLE_PREVIEW_DEVICE,
)
annotation class MrtScrollablePreview