package com.marriott.mrt.v10.features.booking.sub_features.hotel_details_photos.photo.view.adapter_items

import android.content.res.Resources
import androidx.annotation.DrawableRes
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import com.marriott.mrt.R

/**
 * Carousel Item displaying swipeable images, description and position.
 */
data class PhotoListItem(
    val imageUrl: String,
    val title: String,
    val altText: String,
    val hotelName: String,
    val totalImageNumber: Int,
    val currentImageNumber: Int,
    @DrawableRes val fallbackImageRes: Int = R.drawable.ic_gray_loading,
) {
    @Composable
    fun contentDescription(): String {
        val resources = LocalContext.current.resources
        return remember(this) { buildContentDescription(resources) }
    }

    private fun buildContentDescription(resources: Resources): String {
        val imageDescription = when {
            altText.isNotEmpty() -> altText
            title.isNotEmpty() -> title
            else -> hotelName
        }

        val parts = mutableListOf(imageDescription)

        if (imageUrl.isNotEmpty()) {
            parts.add(
                resources.getString(
                    R.string.SEARCH_RESULTS_IMAGE_X_OF_Y_ADA,
                    currentImageNumber,
                    totalImageNumber,
                ),
            )
            if (currentImageNumber != totalImageNumber) {
                parts.add(resources.getString(R.string.IMAGE_GALLERY_SWIPE_TO_LOAD_MORE_ADA))
            }
        }

        return parts.joinToString()
    }
}
