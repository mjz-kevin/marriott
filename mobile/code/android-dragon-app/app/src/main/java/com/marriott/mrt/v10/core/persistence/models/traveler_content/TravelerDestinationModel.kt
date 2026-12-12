package com.marriott.mrt.v10.core.persistence.models.traveler_content

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.marriott.mrt.v10.core.persistence.models.BaseModel

@Entity
data class TravelerDestinationModel(
        @PrimaryKey val name: String,
        val imageUrl: String,
        val linkUrl: String,
        val searchRadius: Double?,
        val destinationType: DestinationType,
        val latitude: Double?,
        val longitude: Double?,
        val city: String?,
        val regionCode: String?,
        val countryCode: String
) : BaseModel(currentModelVersion = 1)

enum class DestinationType(val key: String? = null) {
    CITY("CITY"),
    REGION,
    COUNTRY("COUNTRY");

    companion object {
        fun byType(type: String): DestinationType =
                DestinationType.entries.firstOrNull { type.equals(it.key, true) } ?: REGION
    }
}
