package com.marriott.components.hyperlink

import androidx.annotation.ColorRes
import androidx.annotation.StyleRes

data class HyperlinkItem(
        val linkText: String,
        val linkUrl: String,
        @ColorRes val linkColor: Int,
        val linkPosition: Int = 1,
        @StyleRes val customStyle: Int = 0 // use default typeface, if customStyle == 0
)
