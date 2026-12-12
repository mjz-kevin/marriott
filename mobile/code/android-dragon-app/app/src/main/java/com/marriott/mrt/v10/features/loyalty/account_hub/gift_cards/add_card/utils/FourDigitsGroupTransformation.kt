package com.marriott.mrt.v10.features.loyalty.account_hub.gift_cards.add_card.utils

import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation

const val GROUPED_DIGITS_NUMBER = 4
class FourDigitsGroupTransformation : VisualTransformation {
    override fun filter(text: AnnotatedString): TransformedText {
        val rawText = text.text
        if (rawText.length <= GROUPED_DIGITS_NUMBER) {
            return TransformedText(text, OffsetMapping.Identity)
        }
        // compose display string: 4 digits + space
        val formattedText = buildString {
            for (i in rawText.indices) {
                append(rawText[i])
                // adding space every 4 digits, except last one
                if (i % GROUPED_DIGITS_NUMBER == (GROUPED_DIGITS_NUMBER - 1) && i != rawText.lastIndex) {
                    append(" ")
                }
            }
        }

        // mapping: origin <-> transformed cursor positions
        val offsetMapping = object : OffsetMapping {
            // origin pos → display pos
            override fun originalToTransformed(offset: Int): Int {
                if (offset <= GROUPED_DIGITS_NUMBER) return offset
                val spacesAdded = (offset - 1) / GROUPED_DIGITS_NUMBER
                return offset + spacesAdded
            }

            // display pos -> origin pos
            override fun transformedToOriginal(offset: Int): Int {
                if (offset <= GROUPED_DIGITS_NUMBER) return offset
                val spacesRemoved = offset / (GROUPED_DIGITS_NUMBER + 1)
                return offset - spacesRemoved
            }
        }

        return TransformedText(AnnotatedString(formattedText), offsetMapping)
    }
}
