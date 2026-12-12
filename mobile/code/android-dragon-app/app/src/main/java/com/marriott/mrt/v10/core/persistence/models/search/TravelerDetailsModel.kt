package com.marriott.mrt.v10.core.persistence.models.search

/**
 * Model used to gather traveler details data as the user navigates along the booking path.
 *
 * @param numberOfRooms total number of rooms added for the reservation
 * @param numberOfGuests total number of guests and children added for the reservation
 * @param childAges list of child ages
 * @param isSearchingWithPets boolean to determine if user is searching with pets
 */
data class TravelerDetailsModel(
        val numberOfRooms: Int = 1,
        val numberOfGuests: Int = 1,
        val childAges: List<Int> = emptyList(),
        val isSearchingWithPets: Boolean = false
) {
    /**
     * @return true if the user is searching for just ONE room for the reservation
     */
    fun isSingleRoom(): Boolean = numberOfRooms == 1

    /**
     * @return true if the user is booking more than one room for the reservation
     */
    fun isMultiRoom(): Boolean = numberOfRooms > 1
}
