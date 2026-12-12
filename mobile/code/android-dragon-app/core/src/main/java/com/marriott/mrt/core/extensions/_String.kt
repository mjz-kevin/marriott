package com.marriott.mrt.core.extensions

import android.text.Html
import android.text.Html.ImageGetter
import android.text.SpannableString
import android.text.Spanned
import android.text.style.TextAppearanceSpan
import androidx.core.util.PatternsCompat
import com.marriott.mrt.core.logging.TLogger
import org.json.JSONArray
import org.json.JSONObject
import java.util.Base64
import java.util.Locale

/**
 * Utility for safe null check and default return for a String.
 *
 * Returns "" on null item.
 */
fun String?.getOrDefault(default: String? = null): String = this ?: default ?: ""

/**
 * Returns null for empty or blank strings.
 */
fun String.orNull(): String? = this.ifBlank { null }

/**
 * Utility for removing the whitespace form a String.
 */
fun String.removeWhitespace(): String = this.filter { !it.isWhitespace() }

/**
 * Utility to only pull numeric digits from a string.
 * ex. "25,000" -> "25000"
 * ex. "(532) 532-2343" -> "5325322343"
 */
fun String.toNumericDigitsOnly() = this.filter { it.isDigit() }

/**
 * Utility to determine if string is numeric
 */
fun String.isNumeric() = this.all { it.isDigit() }

/**
 * Utility for separating each character with a space.
 */
fun String.separateEachCharacter() = this.chunked(1).joinToString(separator = " ")

/**
 * Utility to return an Enum instance of type [enumClass], if found.
 * If this string does not match any of the available enum types, null is returned.
 */
inline fun <reified T : Enum<T>> String.getEnumValue(): T? {
    return try {
        enumValueOf<T>(this)
    } catch (e: IllegalArgumentException) {
        TLogger.e(T::class.simpleName, "Failed to get enum value for $this: $e")
        null
    }
}

/**
 * Returns [true] if any of the strings passed in are null or empty.
 */
fun areAnyEmpty(vararg field: String?): Boolean = field.toList().any { it.isNullOrEmpty() }

/**
 * Utility for title casing a string. Format Upper case String to Lower Case with first letter capital
 * e.g.
 * "feather pillow" -> "Feather Pillow"
 * "Hearing accessible room" -> "Hearing Accessible Room"
 *  "VINT HILL FARM" -> Vint Hill Farm
 *  "VinT hIll fArM" -> Vint Hill Farm
 *  "bengaluru" -> Bengaluru
 */
fun String?.titleCase() =
        if (isNullOrBlank()) {
            ""
        } else {
            split(" ").map { str ->
                str.lowercase().replaceFirstChar {
                    if (it.isLowerCase()) it.titlecase(Locale.getDefault()) else it.toString()
                }
            }.joinToString(" ") { it }
        }

/**
 * Processes HTML strings into displayable styled text and converts it to a spannable.
 *
 * @param htmlFlag the flag indicating the HTML rendering mode.
 * @param htmlBaseUrl the base url that needs to be appended with the href passed in the string to form complete URL.
 * @param imageGetter retrieves images from HTML <img> tags. if null, does not retrieve images
 * e.g.
 * <a href="/loyalty/terms/default.mi">www.marriott.com/loyalty/terms/default.mi</a> is string passed,
 * base url is https://www.marriott.com
 * so complete url will be  https://www.marriott.com/loyalty/terms/default.mi
 */
fun String.convertHtmlString(htmlFlag: Int, htmlBaseUrl: String, imageGetter: ImageGetter?): Spanned? {
    val string = if (htmlBaseUrl.isNotEmpty()) {
        this.replace("&quot;", "\"")
                .replace(
                        "href=\"/",
                        "href=\"$htmlBaseUrl"
                )
    } else {
        this.replace("&quot;", "\"")
    }
    return try {
        Html.fromHtml(string, htmlFlag, imageGetter, null)
    } catch (e: Exception) {
        TLogger.e("_String.convertHtmlString()", "Failed to parse HTML and convert to Spanned [$this]: $e")
        null
    }
}

/**
 * Method returns the URL if the String contains any URL otherwise NULL is returned
 */
fun String.extractUrl(): String? = split(PatternsCompat.WEB_URL.toRegex()).let {
    if (it.isEmpty()) {
        null
    } else if (it.size > 1) {
        substring(it[0].length, this.length - it[1].length).trim()
    } else {
        null
    }
}

/**
 * Extension for [toBoolean] that ensures the String is lowercase so case won't result
 * in a false value. If the String doesn't equal "true" in any case, this will return false.
 */
fun String.toBooleanIgnoreCase(): Boolean = this.lowercase().toBoolean()

/**
 * Extension for [toBooleanStrictOrNull] that ensures the String is lowercase so case won't result
 * in a null value
 */
fun String.toBooleanStrictOrNullIgnoreCase(): Boolean? = this.lowercase().toBooleanStrictOrNull()

/**
 * Returns the string if it is not null or empty, otherwise returns the result of [block].
 */
fun String?.ifNullOrEmpty(block: () -> String): String = if (this.isNullOrEmpty()) {
    block()
} else {
    this
}

/**
 * Apply TextAppearanceSpan to the substring that falls within the start & end indices
 */
fun String.formatTextAppearance(
        textAppearanceSpan: TextAppearanceSpan,
        startIndex: Int,
        endIndex: Int
): SpannableString {
    val content = SpannableString(this)
    if (this.length >= endIndex) {
        content.setSpan(
                textAppearanceSpan,
                startIndex,
                endIndex,
                Spanned.SPAN_INCLUSIVE_EXCLUSIVE
        )
    }
    return content
}

/**
 * Returns the the string stripped of any html tags within (e.g. <p>, </p>)
 */
fun String.withoutHTMLTags(): String {
    return this.replace(Regex("<[^>]*>"), "")
}

/**
 * Utility function that checks to see if the current value is null or empty, if it is it will return
 * the same value without running the block. If it is not, it will return the result of the block
 * function. Note the block function is no guaranteed to return anything
 */
inline fun String?.runIfNullOrEmpty(block: () -> String?): String? {
    return if (!isNullOrEmpty()) {
        this
    } else {
        block()
    }
}

/**
 * Utility function that returns null if the string is empty.
 */
fun String?.nullIfEmpty(): String? {
    return if (this.isNullOrEmpty()) {
        null
    } else {
        this
    }
}

/**
 * Function to decode an encoded string using Base64
 *
 * @return the decoded string
 */
fun String.base64Decode(): String? =
    try {
        val decodedBytes = Base64.getDecoder().decode(this)
        String(decodedBytes)
    } catch (e: Exception) {
        TLogger.e("_String.base64Decode()", "Failed to decode encoded string [$this]: $e")
        null
    }

/**
 * for logging mbox response
 */
fun String?.toFormattedJson(): String? {
    if (this == null) return null
    return try {
        when {
            trimStart().startsWith("{") -> JSONObject(this).toString(4)
            trimStart().startsWith("[") -> JSONArray(this).toString(4)
            else -> this
        }
    } catch (_: Exception) {
        this
    }
}

fun String.isBase64(): Boolean {
    val base64Pattern = "^([A-Za-z0-9+/]{4})*([A-Za-z0-9+/]{3}=|[A-Za-z0-9+/]{2}==)?$".toRegex()
    return base64Pattern.matches(this)
}

fun String.cleanToEnglishAndChinese(): String {
    return filter {
        it.isEnglishLetter() || it.isFullChineseCharacter()
    }
}

private fun Char.isEnglishLetter(): Boolean {
    return this in 'a'..'z' || this in 'A'..'Z'
}

private fun Char.isFullChineseCharacter(): Boolean {
    val block = Character.UnicodeBlock.of(this)
    return block == Character.UnicodeBlock.CJK_UNIFIED_IDEOGRAPHS
        || block == Character.UnicodeBlock.CJK_UNIFIED_IDEOGRAPHS_EXTENSION_A
        || block == Character.UnicodeBlock.CJK_UNIFIED_IDEOGRAPHS_EXTENSION_B
        || block == Character.UnicodeBlock.CJK_UNIFIED_IDEOGRAPHS_EXTENSION_C
        || block == Character.UnicodeBlock.CJK_UNIFIED_IDEOGRAPHS_EXTENSION_D
        || block == Character.UnicodeBlock.CJK_COMPATIBILITY_IDEOGRAPHS
        || block == Character.UnicodeBlock.CJK_COMPATIBILITY_IDEOGRAPHS_SUPPLEMENT
}

/**
 * Remove whitespace from string
 *
 * @return String with whitespace removed
 */
fun String.flatten() = this.replace("\\s".toRegex(), "")
