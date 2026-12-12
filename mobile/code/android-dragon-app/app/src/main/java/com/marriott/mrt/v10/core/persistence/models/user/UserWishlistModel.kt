package com.marriott.mrt.v10.core.persistence.models.user

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.marriott.mrt.v10.core.persistence.models.BaseModel
import java.util.Date
import java.util.Objects
import java.util.UUID

/**
 * Database table for Wishlist, contains all basic fields needed for wishlists
 * @property customerId - altCustomerId of customer
 * @property wishlistList - List of wishlist received from server
 * @property httpStatusCode - Solo purpose of this is - Property holds HTTP status code of wish list not initialized error code from UXL.
 */
@Entity
data class UserWishlistModel(
        @PrimaryKey
        val customerId: String = "",
        val httpStatusCode: Int? = null,
        val shouldConvertFavorites: Boolean = false,
        val wishlistList: List<UserWishlist>? = emptyList(),
        val pendingChanges: Boolean = false,
) : BaseModel(currentModelVersion = 1) {

    override fun hashCode(): Int {
        return Objects.hash(customerId, httpStatusCode, wishlistList, modelUpdateTime.time ?: 0L)
    }
}

data class UserWishlist(
        val wishlistId: String = UUID.randomUUID().toString(),
        // name of the wishlist
        var name: String,
        // start date of the trip ISO 8601
        var startDate: Date?,
        // end date of the trip ISO 8601
        var endDate: Date?,
        // number of rooms
        var numRooms: Int?,
        // number of guests (incl children
        var numGuests: Int?,
        //properties associated with wishlist
        var properties: List<String>?
)
