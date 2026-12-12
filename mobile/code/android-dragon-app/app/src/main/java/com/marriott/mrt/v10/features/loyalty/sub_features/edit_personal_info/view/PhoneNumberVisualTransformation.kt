package com.marriott.mrt.v10.features.loyalty.sub_features.edit_personal_info.view

import android.telephony.PhoneNumberUtils
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation

class PhoneNumberVisualTransformation(private val countryIso: String) : VisualTransformation {
    override fun filter(text: AnnotatedString): TransformedText {
        val digits = text.text
        val formattedText = formatAndroidPhoneNumber(digits, countryIso)
        return TransformedText(
            text = AnnotatedString(formattedText),
            offsetMapping = createOffsetMapping(digits, formattedText),
        )
    }

    private fun createOffsetMapping(digits: String, formatted: String): OffsetMapping {
        return object : OffsetMapping {
            override fun originalToTransformed(offset: Int): Int = when {
                offset <= 0 -> 0
                offset >= digits.length -> formatted.length
                else -> originalOffsetToTransformedIndex(offset, formatted)
            }

            override fun transformedToOriginal(offset: Int): Int {
                if (offset <= 0) return 0
                return formatted
                    .take(offset.coerceIn(0, formatted.length))
                    .count(Char::isDigit)
            }
        }
    }

    fun formatAndroidPhoneNumber(digits: String, countryIso: String): String {
        if (digits.isEmpty()) return ""
        return PhoneNumberUtils.formatNumber(digits, countryIso) ?: digits
    }

    private fun originalOffsetToTransformedIndex(digitOffset: Int, formatted: String): Int {
        var digitCount = 0
        for (i in formatted.indices) {
            if (formatted[i].isDigit()) {
                digitCount++
                if (digitCount >= digitOffset) return i + 1
            }
        }
        return formatted.length
    }
}
