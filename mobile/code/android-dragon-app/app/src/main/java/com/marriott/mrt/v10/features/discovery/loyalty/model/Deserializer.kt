package com.marriott.mrt.v10.features.discovery.loyalty.model

import com.google.gson.JsonDeserializationContext
import com.google.gson.JsonDeserializer
import com.google.gson.JsonElement
import java.lang.reflect.Type

class NavigationItemDeserializer : JsonDeserializer<PageNavigationBarBlockItems> {
    override fun deserialize(
        json: JsonElement?,
        typeOfT: Type?,
        context: JsonDeserializationContext?
    ): PageNavigationBarBlockItems? {
        if (json == null || !json.isJsonObject) return null

        return when (json.asJsonObject.get("blockType")?.asString) {
            "campaign-pageNavigation-item" -> {
                context?.deserialize<CampaignPageNavigationItemBlock>(
                    json,
                    CampaignPageNavigationItemBlock::class.java
                )
            }

            "marketing-pageNavigation-item" -> {
                context?.deserialize<MarketingPageNavigationItemBlock>(
                    json,
                    MarketingPageNavigationItemBlock::class.java
                )
            }

            else -> null
        }
    }
}

class CardBlockDeserializer : JsonDeserializer<CardBlock> {
    override fun deserialize(
        json: JsonElement?,
        typeOfT: Type?,
        context: JsonDeserializationContext?
    ): CardBlock? {
        if (json == null || !json.isJsonObject) return null

        return when (json.asJsonObject.get("blockType")?.asString) {
            "promotion-card" -> context?.deserialize<PromotionCardBlock>(json, PromotionCardBlock::class.java)
            "hotel-card" -> context?.deserialize<HotelCardBlock>(json, HotelCardBlock::class.java)
            "mini-card" -> context?.deserialize<MiniCardBlock>(json, MiniCardBlock::class.java)
            "vertical-card" -> context?.deserialize<VerticalCardBlock>(json, VerticalCardBlock::class.java)
            "circular-card" -> context?.deserialize<CircularCardBlock>(json, CircularCardBlock::class.java)
            "cobrand-card" -> context?.deserialize<CobrandCardBlock>(json, CobrandCardBlock::class.java)
            else -> null
        }
    }
}

class TagDeserializer : JsonDeserializer<Tag> {
    override fun deserialize(
        json: JsonElement?,
        typeOfT: Type?,
        context: JsonDeserializationContext?
    ): Tag? {
        if (json == null || !json.isJsonObject) return null

        return when (json.asJsonObject.get("blockType")?.asString) {
            "regular-tag" -> context?.deserialize<RegularTagBlock>(json, RegularTagBlock::class.java)
            "points-per-night-tag" -> context?.deserialize<PointsPerNightTagBlock>(
                json,
                PointsPerNightTagBlock::class.java
            )

            "auction-qualifier-tag" -> context?.deserialize<AuctionQualifierTagBlock>(
                json,
                AuctionQualifierTagBlock::class.java
            )

            else -> null
        }
    }
}

class TrackingBlockDeserializer : JsonDeserializer<TrackingBlock> {
    override fun deserialize(
        json: JsonElement?,
        typeOfT: Type?,
        context: JsonDeserializationContext?
    ): TrackingBlock? {
        if (json == null || !json.isJsonObject) return null

        return when (json.asJsonObject.get("blockType")?.asString) {
            "merchandise-tracking" -> context?.deserialize<MerchandiseTrackingBlock>(
                json,
                MerchandiseTrackingBlock::class.java
            )

            "page-tracking" -> context?.deserialize<PageTrackingBlock>(
                json,
                PageTrackingBlock::class.java
            )

            else -> null
        }
    }
}
