package com.marriott.mrt.v10.features.discovery.inspiration.destination_cards

import java.time.Duration
import java.time.LocalDateTime
import java.util.Locale
import kotlin.math.exp
import kotlin.math.max
import kotlin.math.roundToInt

object ViewCountGenerator {
    fun generateViewCountAsString(
            postDateTime: LocalDateTime,
            currentDateTime: LocalDateTime = LocalDateTime.now(),
            index: Int
    ): String {
        val result = (generateViewCount(postDateTime, currentDateTime, index) / 1000) * 1000
        return String.format(Locale.ROOT, "%,d+", result)
    }

    private fun generateViewCount(postDateTime: LocalDateTime, currentDateTime: LocalDateTime, index: Int): Int {
        val absoluteMinValue = 3000.0
        val initialValueForFirstItem = 6000.0
        if (!postDateTime.isBefore(currentDateTime)) return absoluteMinValue.toInt()
        if (index < 0) return initialValueForFirstItem.toInt()

        // Index influence factor (smaller index results in larger value)
        val indexFactor = 1.0 / (1.0 + index * 0.05)

        // Calculate initial value based on index
        val initialValue = initialValueForFirstItem * indexFactor

        val timeInterval = Duration.between(postDateTime, currentDateTime).seconds
        val hoursSincePost = timeInterval / 3600

        // Base growth amount
        var baseGrowth: Double = 0.0
        val expRate = 3.0

        if (hoursSincePost <= 72) {
            // Exponential growth in first 72 hours: y = e^(x) - 1
            val normalizedTime = hoursSincePost / 72.0
            baseGrowth = exp(normalizedTime * expRate) - 1 // Multiplied by 3 to amplify the growth curve
        } else {
            // Linear growth after 72 hours: y = x * k + C (where C is the connection value at 72 hours)
            val daysSincePeak = (hoursSincePost - 72) / 24.0
            val peakValue = exp(expRate) - 1 // Value at 72 hours
            val linearGrowthRate = 0.2 // Linear growth rate per day
            baseGrowth = peakValue + (daysSincePeak * linearGrowthRate)
        }

        // Calculate final result
        val result = initialValue + baseGrowth * initialValue
        return max(absoluteMinValue.toInt(), result.roundToInt())
    }
}

