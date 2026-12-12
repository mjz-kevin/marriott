package com.marriott.mrt.v10.features.discovery.inspiration.merchandising_cards

import com.marriott.mrt.core.logging.TLogger
import com.marriott.mrt.v10.core.networking.dem.response.TargetTracking
import com.marriott.mrt.v10.features.discovery.inspiration.destination_cards.ViewCountGenerator
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.ZonedDateTime

data class MerchandisingCardState(
        val postDate: Long? = null,
        val tracking: TargetTracking?,
        val layoutHint: MerchandisingCardType?,
        val tag: String?, // Navigation type has no tag
        val image: String,
        val title: String,
        val subTitle: String, // can be empty
        val destination: String,
        val viewedCount: String,
        val isNew: Boolean
) {
    companion object {
        fun from(item: MerchandisingCardItem, index: Int, isNew: Boolean): MerchandisingCardState {
            return MerchandisingCardState(
                    postDate = item.parsePostDateToMilli(),
                    tracking = item.tracking,
                    layoutHint = MerchandisingCardType.from(item.layoutHint),
                    tag = item.tag,
                    image = item.image ?: "",
                    title = item.title ?: "",
                    subTitle = item.subTitle ?: "",
                    destination = item.destination ?: "",
                    viewedCount = getViewedCountForNow(item.postDate, index),
                    isNew = isNew
            )
        }

        private fun getViewedCountForNow(postDate: String?, index: Int): String {
            val postDateTime = try {
                val zonedDT = ZonedDateTime.parse(postDate)
                val zonedDTAtLocal = zonedDT.withZoneSameInstant(ZoneId.systemDefault())
                zonedDTAtLocal.toLocalDateTime()
            } catch (e: Exception) {
                TLogger.e("MerchandisingCardItem", e.localizedMessage)
                LocalDateTime.now().minusDays(1)
            }
            return ViewCountGenerator.generateViewCountAsString(postDateTime = postDateTime, index = index)
        }
    }
}

enum class MerchandisingCardType(val alias: String) {
    VERTICAL("vertical"),
    LAYERED("layered"),
    NAVIGATION("square");

    companion object {
        fun from(layoutHint: String?): MerchandisingCardType? {
            return when (layoutHint) {
                VERTICAL.alias -> VERTICAL
                LAYERED.alias -> LAYERED
                NAVIGATION.alias -> NAVIGATION
                else -> VERTICAL
            }
        }
    }
}