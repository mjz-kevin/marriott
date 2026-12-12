package com.marriott.mrt.v10.features.discovery.utils

enum class DiscoverTab(val value: String, val index: Int) {
    Inspiration("ins", 0),
    Loyalty("loy", 1),
    Brand("br", 2);

    companion object {
        fun fromIndex(index: Int): DiscoverTab {
            return entries.find { it.index == index } ?: Inspiration
        }

        fun fromValue(value: String): DiscoverTab {
            return entries.find { it.value == value } ?: Inspiration
        }
    }
}
