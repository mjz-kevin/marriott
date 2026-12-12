package com.marriott.mrt.v10.features.wishlist.wishListDetails.view_model

import com.marriott.mrt.v10.core.persistence.models.filter.Amenity

data class WishListFilterModel(
        val selectedAmenities: List<Amenity> = emptyList()

)
