package com.marriott.mrt.v10.features.wishlist.common

object WishListAnalyticsUtils {

    /**
     * For analytics purpose this func is using for wishlist message
     */
    fun message(loc: String, result: String, type: String, reason: String): String =
            "$loc;$result;$type;$reason;;"

}
