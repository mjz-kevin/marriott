package com.marriott.components.spannable

import android.text.SpannableString
import android.text.Spanned
import android.text.style.ImageSpan
import com.marriott.components.text_view.CenterAlignedImageSpan

/**
 * Replaces all ImageSpan objects with CenterAlignedImageSpans.
 * All HTML images within a Spannable will be center aligned with the text.
 *
 * @return the spannable where all ImageSpan is replaced with CenterAlignedImageSpans
 */
fun SpannableString.replaceImageSpanWithCenterAlignedImageSpan(): SpannableString {
    val coordinates = findImageSpanCoordinates(this)

    coordinates.forEach { position ->
        this.removeSpan(position.originalSpan)
        this.setSpan(
                position.newSpan,
                position.startPos,
                position.endPos,
                Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
        )
    }

    return this
}

private fun findImageSpanCoordinates(spanned: SpannableString): List<ImageSpanCoordinates> {
    val imageSpans = spanned.getSpans(0, spanned.length, ImageSpan::class.java)

    val positions = mutableListOf<ImageSpanCoordinates>()
    for (imageSpan in imageSpans) {
        val start = spanned.getSpanStart(imageSpan)
        val end = spanned.getSpanEnd(imageSpan)
        val image = CenterAlignedImageSpan(imageSpan.drawable)

        positions.add(ImageSpanCoordinates(start, end, imageSpan, image))
    }
    return positions
}

/**
 * The coordinates of an ImageSpan within a SpannableString.
 *
 * @param startPos the start index of the ImageSpan
 * @param endPos the end index of the ImageSpan
 * @param originalSpan the ImageSpan to be replaced
 * @param newSpan the CenterAlignedImageSpan replacing [originalSpan]
 */
private data class ImageSpanCoordinates(
        val startPos: Int,
        val endPos: Int,
        val originalSpan: ImageSpan,
        val newSpan: CenterAlignedImageSpan
)
