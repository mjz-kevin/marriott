package com.marriott.mrt.v10.core.util

import com.marriott.mrt.R
import java.util.Random

/**
 * Per FSD-58953, we need to display a variety of default dining images in case of no available image instead a single default image.
 *
 * Current logic:
 *  When this (static) object is instantiated, it will create a random list of default dining image resIds, cached to memory
 *
 *  Both PropertyDiningBuilder and GQLPropertyRestaurantsBuilder will use it, when they fetch the data, calling
 *  getDefaultImage(restaurantId)
 *
 *  Since we need to have the same relation between the chosen default image and the dining place for both builders for consistence,
 *  getDefaultImage(id) will memorize the provided dining id per that place and will provide the same (or the next one, if none has been assigned already)
 *  This way we will have the same index in both situations until the app and the object has been destroyed.
 *
 */
object DiningUtils {

    // keeps the relation between the restaurantId and currently assigned default dining images. it's memory cached.
    private val imagesMap = LinkedHashMap<String, Int>()

    // keeps the index of the next image which should be taken from the list
    private var imageIndex = 0

    private val defaultImagesList: List<Int> = listOf(
            R.drawable.dining_default_1,
            R.drawable.dining_default_2,
            R.drawable.dining_default_3,
    ).shuffled(Random(System.currentTimeMillis()))

    /**
     * @param id (restaurantId)
     * returns a default dining image resource id from the defaultImagesList, related to the order of the restaurant image request
     * If it's provided already for that id, it will return the same,
     * otherwise, it will take the next one from the list (in a circular way)
     */
    fun getDefaultImage(id: String?): Int {
        if (id == null) return 0
        if (!imagesMap.containsKey(id)) {
            imagesMap[id] = getNextImageId()
        }
        return imagesMap[id]!!
    }

    private fun getNextImageId(): Int {
        val nextImageId = defaultImagesList[imageIndex]
        if (++imageIndex >= defaultImagesList.size) {
            imageIndex = 0
        }
        return nextImageId
    }

}
