package com.marriott.mrt.v10.features.discovery.loyalty.model

import androidx.annotation.StringDef

const val CARD_STYLE_WHITE = "white"
const val CARD_STYLE_CORAL = "coral"
const val CARD_STYLE_BLUE = "blue"
const val CARD_STYLE_GREEN = "green"
const val CARD_STYLE_YELLOW = "yellow"

@StringDef(
    CARD_STYLE_WHITE,
    CARD_STYLE_CORAL,
    CARD_STYLE_BLUE,
    CARD_STYLE_GREEN,
    CARD_STYLE_YELLOW,
)
@Retention(AnnotationRetention.SOURCE)
annotation class MiniCardStyle
