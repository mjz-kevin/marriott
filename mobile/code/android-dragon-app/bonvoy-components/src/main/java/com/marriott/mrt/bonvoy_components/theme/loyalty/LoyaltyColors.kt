package com.marriott.mrt.bonvoy_components.theme.loyalty

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.darkTheme
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.loyaltyColors

/**
 * Loyalty role colors.
 *
 * Figma: https://www.figma.com/design/6ZjdLDIEbfhpPpWTXi3nLS/Native-App-UI-Kit?node-id=54137-26247&t=5CrW5ohqTbJtbI1T-4
 */
data class LoyaltyColors(
    val member: LoyaltyColorPack = LoyaltyColorPack(
        solid = RawLoyaltyColors.member_solid,
        gradient = LoyaltyGradient(
            dark = RawLoyaltyColors.member_dark,
            middle = RawLoyaltyColors.member_middle,
            light = RawLoyaltyColors.member_light
        )
    ),
    val silver: LoyaltyColorPack = LoyaltyColorPack(
        solid = RawLoyaltyColors.silver_solid,
        gradient = LoyaltyGradient(
            dark = RawLoyaltyColors.silver_dark,
            middle = RawLoyaltyColors.silver_middle,
            light = RawLoyaltyColors.silver_light
        )
    ),
    val gold: LoyaltyColorPack = LoyaltyColorPack(
        solid = RawLoyaltyColors.gold_solid,
        gradient = LoyaltyGradient(
            dark = RawLoyaltyColors.gold_dark,
            middle = RawLoyaltyColors.gold_middle,
            light = RawLoyaltyColors.gold_light
        )
    ),
    val platinum: LoyaltyColorPack = LoyaltyColorPack(
        solid = RawLoyaltyColors.platinum_solid,
        gradient = LoyaltyGradient(
            dark = RawLoyaltyColors.platinum_dark,
            middle = RawLoyaltyColors.platinum_middle,
            light = RawLoyaltyColors.platinum_light
        )
    ),
    val titanium: LoyaltyColorPack = LoyaltyColorPack(
        solid = RawLoyaltyColors.titanium_solid,
        gradient = LoyaltyGradient(
            dark = RawLoyaltyColors.titanium_dark,
            middle = RawLoyaltyColors.titanium_middle,
            light = RawLoyaltyColors.titanium_light
        )
    ),
    val ambassador: LoyaltyColorPack = LoyaltyColorPack(
        solid = RawLoyaltyColors.ambassador_solid,
        gradient = LoyaltyGradient(
            dark = RawLoyaltyColors.ambassador_dark,
            middle = RawLoyaltyColors.ambassador_middle,
            light = RawLoyaltyColors.ambassador_light
        )
    )
)

data class LoyaltyColorPack(
    val solid: Color,
    val gradient: LoyaltyGradient
)

data class LoyaltyGradient(
    val dark: Color,
    val middle: Color,
    val light: Color
) {
    val colors: List<Color> = listOf(dark, middle, light)
}

internal val LOYALTY_LIGHT_COLORS by lazy {
    LoyaltyColors()
}

internal val LOYALTY_DARK_COLORS by lazy {
    LoyaltyColors(
        member = LoyaltyColorPack(
            solid = RawLoyaltyColors.member_light,
            gradient = LoyaltyGradient(
                dark = RawLoyaltyColors.member_dark,
                middle = RawLoyaltyColors.member_middle,
                light = RawLoyaltyColors.member_light
            )
        ),
        silver = LoyaltyColorPack(
            solid = RawLoyaltyColors.silver_light,
            gradient = LoyaltyGradient(
                dark = RawLoyaltyColors.silver_dark,
                middle = RawLoyaltyColors.silver_middle,
                light = RawLoyaltyColors.silver_light
            )
        ),
        gold = LoyaltyColorPack(
            solid = RawLoyaltyColors.gold_light,
            gradient = LoyaltyGradient(
                dark = RawLoyaltyColors.gold_dark,
                middle = RawLoyaltyColors.gold_middle,
                light = RawLoyaltyColors.gold_light
            )
        ),
        platinum = LoyaltyColorPack(
            solid = RawLoyaltyColors.platinum_light,
            gradient = LoyaltyGradient(
                dark = RawLoyaltyColors.platinum_dark,
                middle = RawLoyaltyColors.platinum_middle,
                light = RawLoyaltyColors.platinum_light
            )
        ),
        titanium = LoyaltyColorPack(
            solid = RawLoyaltyColors.titanium_solid_alt,
            gradient = LoyaltyGradient(
                dark = RawLoyaltyColors.titanium_dark,
                middle = RawLoyaltyColors.titanium_middle,
                light = RawLoyaltyColors.titanium_light
            )
        ),
        ambassador = LoyaltyColorPack(
            solid = RawLoyaltyColors.ambassador_light,
            gradient = LoyaltyGradient(
                dark = RawLoyaltyColors.ambassador_dark,
                middle = RawLoyaltyColors.ambassador_middle,
                light = RawLoyaltyColors.ambassador_light
            )
        )
    )
}

@Composable
fun loyaltyColor(levelCodeType: String): LoyaltyColorPack {
    return loyaltyColors.loyaltyColor(levelCodeType = levelCodeType, darkTheme = darkTheme)
}

@Composable
fun LoyaltyColors.loyaltyColor(
    levelCodeType: String,
    darkTheme: Boolean = isSystemInDarkTheme()
) = remember((levelCodeType + darkTheme.toString())) {
    when (levelCodeType) {
        in LoyaltyConstants.AMBASSADOR_CODES -> ambassador
        in LoyaltyConstants.TITANIUM_CODES -> titanium
        in LoyaltyConstants.PLATINUM_CODES -> platinum
        in LoyaltyConstants.GOLD_CODES -> gold
        in LoyaltyConstants.SILVER_CODES -> silver
        in LoyaltyConstants.BASIC_CODES -> member
        else -> member
    }
}

/**
 * Bonvoy Loyalty colors that are static. Place colors here when you are
 * defining the raw color resource or don't want the color associate
 * with the definition to shift between light and dark mode.
 */
object RawLoyaltyColors {
    // Basic
    val member_solid = Color(0xFFB94600)
    val member_light = Color(0xFFFF965F)
    val member_middle = Color(0xFFC05721)
    val member_dark = Color(0xFFA4451D)

    // Silver
    val silver_solid = Color(0xFF70758D)
    val silver_light = Color(0xFF99A3CF)
    val silver_middle = Color(0xFF70758D)
    val silver_dark = Color(0xFF575B6E)

    // Gold
    val gold_solid = Color(0xFF8C6F49)
    val gold_light = Color(0xFFDFB47D)
    val gold_middle = Color(0xFF87673E)
    val gold_dark = Color(0xFF6F4818)

    // Platinum
    val platinum_solid = Color(0xFF5E5F61)
    val platinum_light = Color(0xFFA9A5A5)
    val platinum_middle = Color(0xFF606267)
    val platinum_dark = Color(0xFF43454A)

    // Titanium
    val titanium_solid = Color(0xFF554749)
    val titanium_solid_alt = Color(0xFF8D7474)
    val titanium_light = Color(0xFF635154)
    val titanium_middle = Color(0xFF431E2E)
    val titanium_dark = Color(0xFF29141D)

    // Ambassador
    val ambassador_solid = Color(0xFF1C1C1C)
    val ambassador_light = Color(0xFF7D7C83)
    val ambassador_middle = Color(0xFF3C3B3F)
    val ambassador_dark = Color(0xFF1D1E20)
}
