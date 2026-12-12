package com.marriott.mrt.v10.features.discovery.loyalty.model

import androidx.annotation.StringDef

const val TAG_TYPE_REGULAR = "regular-tag"
const val TAG_TYPE_REDEMPTION = "points-per-night-tag"
const val TAG_TYPE_AUCTION = "auction-qualifier-tag"

@StringDef(
    TAG_TYPE_REGULAR,
    TAG_TYPE_REDEMPTION,
    TAG_TYPE_AUCTION,
)
@Retention(AnnotationRetention.SOURCE)
annotation class TagType
