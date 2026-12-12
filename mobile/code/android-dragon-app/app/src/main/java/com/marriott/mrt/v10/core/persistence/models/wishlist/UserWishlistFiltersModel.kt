package com.marriott.mrt.v10.core.persistence.models.wishlist

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.marriott.mrt.v10.core.persistence.models.BaseModel
import com.marriott.mrt.v10.core.persistence.models.filter.Amenity

@Entity
data class UserWishlistFiltersModel(
        @PrimaryKey var wishlistId: String,
        val amenities: List<Amenity> = emptyList()
) : BaseModel(currentModelVersion = 1) {

    /**
     * Returns total # of selected filters.
     */
    fun getNumberOfSelectedFilters(): Int {
        return amenities.size
    }

}
