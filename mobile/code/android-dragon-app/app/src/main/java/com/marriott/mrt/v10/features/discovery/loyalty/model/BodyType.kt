package com.marriott.mrt.v10.features.discovery.loyalty.model

import androidx.annotation.StringDef

const val BODY_TYPE_PROMOTION_CARD = "promotion-card"
const val BODY_TYPE_HOTEL_CARD = "hotel-card"
const val BODY_TYPE_MINI_CARD = "mini-card"
const val BODY_TYPE_VERTICAL_CARD = "vertical-card"
const val BODY_TYPE_CIRCULAR_CARD = "circular-card"
const val BODY_TYPE_COBRAND_CARD = "cobrand-card"

@StringDef(
    BODY_TYPE_PROMOTION_CARD,
    BODY_TYPE_HOTEL_CARD,
    BODY_TYPE_MINI_CARD,
    BODY_TYPE_VERTICAL_CARD,
    BODY_TYPE_CIRCULAR_CARD,
    BODY_TYPE_COBRAND_CARD,
)
@Retention(AnnotationRetention.SOURCE)
annotation class BodyType
