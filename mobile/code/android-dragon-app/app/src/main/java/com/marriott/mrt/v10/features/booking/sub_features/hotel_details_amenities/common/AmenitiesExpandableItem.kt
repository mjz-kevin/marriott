package com.marriott.mrt.v10.features.booking.sub_features.hotel_details_amenities.common

data class AmenitiesExpandableItem(
        val featureTitleText: String,
        val items: List<Item>
) {
    sealed class Item {
        data class SubHeader(val header: String) : Item()
        data class BulletItem(val text: String) : Item()
        data class Text(val text: String, val url: String? = null) : Item()
        data class ContactItem(
                val title: String?, val websiteUrl: String?, val phoneNumber: String?,
                val brandCode: String?
        ) : Item()
    }
}
